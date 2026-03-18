package hu.keszeglab.printer.render;

import hu.keszeglab.printer.model.*;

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
            String line = lines[lineIdx];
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

        int barcodeWidth = calculateBarPatternWidth(el);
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
        renderBarcodeBars(g2, el, barX, barY, barcodeWidth, barcodeHeight);

        barY += barcodeHeight;

        if (el.getHriPosition() == BarcodeElement.HriPosition.BELOW ||
            el.getHriPosition() == BarcodeElement.HriPosition.BOTH) {
            drawSimpleText(g2, el.getData(), barX, barY + 2, barcodeWidth);
        }
    }

    private static int calculateBarPatternWidth(BarcodeElement el) {
        String data = el.getData();
        if (data.isEmpty()) {
            return el.getEstimatedWidthDots();
        }
        int module = el.getWidthModule();
        int typeSeed = el.getBarcodeType().ordinal();
        int pos = 0;
        int maxWidth = PrinterConstants.PRINT_WIDTH_DOTS;

        int guardBars = 1 + (typeSeed % 3);
        for (int gb = 0; gb < guardBars && pos < maxWidth - module * 4; gb++) {
            pos += module * 2;
        }

        for (int i = 0; i < data.length() && pos < maxWidth - module * 4; i++) {
            char c = data.charAt(i);
            int mixed = c + typeSeed * 7;
            int narrowBars = (mixed % 3) + 1;
            int wideBars = ((mixed >> 2) % 2) + 1;

            for (int b = 0; b < narrowBars && pos < maxWidth - module * 4; b++) {
                pos += module * 2;
            }
            for (int b = 0; b < wideBars && pos < maxWidth - module * 4; b++) {
                pos += module * 3;
            }
        }

        for (int gb = 0; gb < guardBars && pos < maxWidth; gb++) {
            pos += module * 2;
        }

        return Math.min(pos, maxWidth);
    }

    private static void renderBarcodeBars(Graphics2D g2, BarcodeElement el,
                                           int x, int y, int width, int height) {
        g2.setColor(Color.BLACK);
        String data = el.getData();
        if (data.isEmpty()) {
            g2.drawRect(x, y, width, height);
            return;
        }

        int module = el.getWidthModule();
        int typeSeed = el.getBarcodeType().ordinal();
        int maxWidth = PrinterConstants.PRINT_WIDTH_DOTS;
        int pos = x;

        int guardBars = 1 + (typeSeed % 3);
        for (int gb = 0; gb < guardBars && (pos - x) < maxWidth - module * 4; gb++) {
            g2.fillRect(pos, y, module, height);
            pos += module * 2;
        }

        for (int i = 0; i < data.length() && (pos - x) < maxWidth - module * 4; i++) {
            char c = data.charAt(i);
            int mixed = c + typeSeed * 7;
            int narrowBars = (mixed % 3) + 1;
            int wideBars = ((mixed >> 2) % 2) + 1;

            for (int b = 0; b < narrowBars && (pos - x) < maxWidth - module * 4; b++) {
                g2.fillRect(pos, y, module, height);
                pos += module * 2;
            }
            for (int b = 0; b < wideBars && (pos - x) < maxWidth - module * 4; b++) {
                g2.fillRect(pos, y, module * 2, height);
                pos += module * 3;
            }
        }

        for (int gb = 0; gb < guardBars && (pos - x) < maxWidth; gb++) {
            g2.fillRect(pos, y, module, height);
            pos += module * 2;
        }
    }

    private static void drawSimpleText(Graphics2D g2, String text, int x, int y, int areaWidth) {
        TextFormat fmt = new TextFormat();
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
