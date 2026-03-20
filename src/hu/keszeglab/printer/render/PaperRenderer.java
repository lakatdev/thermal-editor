package hu.keszeglab.printer.render;

import hu.keszeglab.printer.model.*;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;

import java.awt.*;
import java.awt.image.BufferedImage;

public class PaperRenderer {

    private static final Color PAPER_COLOR = Color.WHITE;
    private static final Color ELEMENT_SELECTION_COLOR = new Color(0, 120, 215, 60);
    private static final Color ELEMENT_HOVER_COLOR = new Color(0, 120, 215, 30);
    private static final Color ELEMENT_BORDER_COLOR = new Color(0, 120, 215, 120);

    private PaperRenderer() {}

    public static void render(Graphics2D g2, Document doc, int paperWidth, int paperHeight,
                               int selectedIndex, int hoverIndex) {
        g2.setColor(PAPER_COLOR);
        g2.fillRect(0, 0, paperWidth, paperHeight);

        int y = 0;
        for (int i = 0; i < doc.getElementCount(); i++) {
            DocumentElement el = doc.getElement(i);
            int elHeight = el.getHeightDots();

            if (i == selectedIndex) {
                g2.setColor(ELEMENT_SELECTION_COLOR);
                g2.fillRect(0, y, paperWidth, elHeight);
                g2.setColor(ELEMENT_BORDER_COLOR);
                g2.drawRect(0, y, paperWidth - 1, elHeight - 1);
            } else if (i == hoverIndex) {
                g2.setColor(ELEMENT_HOVER_COLOR);
                g2.fillRect(0, y, paperWidth, elHeight);
            }

            renderElement(g2, el, 0, y, paperWidth);

            y += elHeight;
        }

        if (y < paperHeight) {
            g2.setColor(new Color(200, 200, 200));
            g2.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10, new float[]{4, 4}, 0));
            g2.drawLine(0, y, paperWidth, y);
            g2.setStroke(new BasicStroke(1));
        }
    }

    private static void renderElement(Graphics2D g2, DocumentElement el, int x, int y, int paperWidth) {
        switch (el.getType()) {
            case TEXT -> renderText(g2, (TextElement) el, x, y, paperWidth);
            case IMAGE -> renderImage(g2, (ImageElement) el, x, y, paperWidth);
            case BARCODE -> renderBarcode(g2, (BarcodeElement) el, x, y, paperWidth);
            case FEED -> {} 
        }
    }

    private static void renderText(Graphics2D g2, TextElement el, int x, int y, int paperWidth) {
        TextFormat fmt = el.getFormat();
        String[] lines = el.getWrappedLines();

        int lineH = fmt.getEffectiveCharHeight() + fmt.getLineSpacing();

        for (int lineIdx = 0; lineIdx < lines.length; lineIdx++) {
            String rawLine = lines[lineIdx];
            String line = BidiUtils.processText(rawLine, fmt.getCodePage());
            
            int lineY = y + lineIdx * lineH;

            int linePixelWidth = BitmapFont.measureString(line, fmt);

            int startX;
            switch (fmt.getJustification()) {
                case CENTER -> startX = x + (paperWidth - linePixelWidth) / 2;
                case RIGHT -> startX = x + paperWidth - linePixelWidth;
                default -> startX = x;
            }

            int charX = startX;
            for (int ci = 0; ci < line.length(); ci++) {
                int advance = BitmapFont.drawChar(g2, line.charAt(ci), charX, lineY, fmt);
                charX += advance;
            }
        }
    }

    private static void renderImage(Graphics2D g2, ImageElement el, int x, int y, int paperWidth) {
        BufferedImage img = el.getImage();
        if (img == null) return;

        int imgX = x + (paperWidth - el.getWidthDots()) / 2;
        g2.drawImage(img, imgX, y, el.getWidthDots(), el.getHeightDots(), null);
    }

    private static void renderBarcode(Graphics2D g2, BarcodeElement el, int x, int y, int paperWidth) {
        int barcodeHeight = el.getBarcodeHeight();

        BitMatrix bitMatrix = null;
        try {
            bitMatrix = generateBarcodeMatrix(el);
        } catch (Exception ex) {
            g2.setColor(Color.RED);
            g2.drawRect(x, y, paperWidth - 1, barcodeHeight - 1);
            g2.drawLine(x, y, x + paperWidth, y + barcodeHeight);
            g2.drawLine(x, y + barcodeHeight, x + paperWidth, y);
            
            g2.setColor(Color.BLACK);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
            String err = "Invalid data for " + el.getBarcodeType().displayName;
            FontMetrics fm = g2.getFontMetrics();
            int errW = fm.stringWidth(err);
            g2.drawString(err, x + (paperWidth - errW) / 2, y + barcodeHeight / 2);
            return;
        }

        int barcodeWidth = bitMatrix.getWidth() * el.getWidthModule();
        
        int barX;
        switch (el.getJustification()) {
            case CENTER -> barX = x + (paperWidth - barcodeWidth) / 2;
            case RIGHT -> barX = x + paperWidth - barcodeWidth;
            default -> barX = x;
        }
        int barY = y;

        if (el.getHriPosition() == BarcodeElement.HriPosition.ABOVE ||
            el.getHriPosition() == BarcodeElement.HriPosition.BOTH) {
            drawSimpleText(g2, el.getData(), barX, barY, barcodeWidth);
            barY += PrinterConstants.FONT_A_HEIGHT + 2;
        }

        g2.setColor(Color.BLACK);
        int module = el.getWidthModule();
        for (int i = 0; i < bitMatrix.getWidth(); i++) {
            if (bitMatrix.get(i, 0)) {
                g2.fillRect(barX + i * module, barY, module, barcodeHeight);
            }
        }

        barY += barcodeHeight;

        if (el.getHriPosition() == BarcodeElement.HriPosition.BELOW ||
            el.getHriPosition() == BarcodeElement.HriPosition.BOTH) {
            drawSimpleText(g2, el.getData(), barX, barY + 2, barcodeWidth);
        }
    }

    private static BitMatrix generateBarcodeMatrix(BarcodeElement el) throws WriterException {
        BarcodeFormat format = switch (el.getBarcodeType()) {
            case UPC_A -> BarcodeFormat.UPC_A;
            case UPC_E -> BarcodeFormat.UPC_E;
            case EAN13 -> BarcodeFormat.EAN_13;
            case EAN8 -> BarcodeFormat.EAN_8;
            case CODE39 -> BarcodeFormat.CODE_39;
            case ITF -> BarcodeFormat.ITF;
            case CODABAR -> BarcodeFormat.CODABAR;
            case CODE93 -> BarcodeFormat.CODE_93;
            case CODE128 -> BarcodeFormat.CODE_128;
            default -> BarcodeFormat.CODE_128;
        };

        String data = el.getData();
        if (data == null || data.isEmpty()) {
            data = switch (el.getBarcodeType()) {
                case UPC_A -> "01234567890";
                case UPC_E -> "0123456";
                case EAN13 -> "123456789012";
                case EAN8 -> "1234567";
                case ITF -> "123456";
                case CODABAR -> "A12345B";
                default -> "12345";
            };
        }
        
        return new MultiFormatWriter().encode(data, format, 0, 1);
    }

    private static void drawSimpleText(Graphics2D g2, String rawText, int x, int y, int areaWidth) {
        TextFormat fmt = new TextFormat();
        String text = BidiUtils.processText(rawText, fmt.getCodePage());
        int textWidth = BitmapFont.measureString(text, fmt);
        int startX = x + (areaWidth - textWidth) / 2;
        int charX = startX;
        for (int i = 0; i < text.length(); i++) {
            int advance = BitmapFont.drawChar(g2, text.charAt(i), charX, y, fmt);
            charX += advance;
        }
    }

    public static int getElementY(Document doc, int elementIndex) {
        int y = 0;
        for (int i = 0; i < elementIndex && i < doc.getElementCount(); i++) {
            y += doc.getElement(i).getHeightDots();
        }
        return y;
    }

    public static int getElementAtY(Document doc, int yDots) {
        int y = 0;
        for (int i = 0; i < doc.getElementCount(); i++) {
            int h = doc.getElement(i).getHeightDots();
            if (yDots >= y && yDots < y + h) {
                return i;
            }
            y += h;
        }
        return -1;
    }
}
