package hu.keszeglab.printer.ui;

import hu.keszeglab.printer.model.*;
import hu.keszeglab.printer.render.PaperRenderer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

public class PaperPanel extends JPanel implements Scrollable {

    private Document document;
    private int zoom;
    private int selectedIndex = -1;
    private int hoverIndex = -1;

    private Runnable onSelectionChanged;
    private static final Color BACKGROUND_COLOR = new Color(96, 96, 96);
    private static final Color PAPER_SHADOW_COLOR = new Color(60, 60, 60, 80);
    private static final Color MARGIN_COLOR = new Color(245, 240, 235);
    private static final Color MARGIN_LINE_COLOR = new Color(200, 200, 220, 120);
    private static final int PAPER_PADDING = 20;

    public PaperPanel(Document document, int zoom) {
        this.document = document;
        this.zoom = zoom;
        setBackground(BACKGROUND_COLOR);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e);
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                handleHover(e);
            }
        });
    }

    public void setDocument(Document document) {
        this.document = document;
        this.selectedIndex = -1;
        this.hoverIndex = -1;
        revalidate();
        repaint();
    }

    public Document getDocument() {
        return document;
    }

    public void setZoom(int zoom) {
        this.zoom = Math.max(1, Math.min(6, zoom));
        revalidate();
        repaint();
    }

    public int getZoom() {
        return zoom;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setSelectedIndex(int index) {
        this.selectedIndex = index;
        repaint();
        if (onSelectionChanged != null) {
            onSelectionChanged.run();
        }
    }

    public DocumentElement getSelectedElement() {
        if (selectedIndex >= 0 && selectedIndex < document.getElementCount()) {
            return document.getElement(selectedIndex);
        }
        return null;
    }

    public void setOnSelectionChanged(Runnable listener) {
        this.onSelectionChanged = listener;
    }

    public void scrollToElement(int index) {
        if (index < 0 || index >= document.getElementCount()) return;
        int y = PaperRenderer.getElementY(document, index) * zoom + PAPER_PADDING;
        int h = document.getElement(index).getHeightDots() * zoom;
        scrollRectToVisible(new Rectangle(0, y, 1, h));
    }

    private int getFullPaperPixelWidth() {
        return PrinterConstants.PAPER_WIDTH_DOTS * zoom;
    }

    private int getPrintAreaPixelWidth() {
        return PrinterConstants.PRINT_WIDTH_DOTS * zoom;
    }

    private int getMarginPixelWidth() {
        return PrinterConstants.MARGIN_DOTS * zoom;
    }

    private int getPaperPixelHeight() {
        return document.getPaperLengthDots() * zoom;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(
                getFullPaperPixelWidth() + PAPER_PADDING * 2,
                getPaperPixelHeight() + PAPER_PADDING * 2
        );
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();

        int fullPaperW = getFullPaperPixelWidth();
        int printAreaW = getPrintAreaPixelWidth();
        int marginW = getMarginPixelWidth();
        int paperH = getPaperPixelHeight();

        int visibleWidth = getVisibleRect().width;
        int paperX = Math.max(PAPER_PADDING, (visibleWidth - fullPaperW) / 2);
        int paperY = PAPER_PADDING;

        int printAreaX = paperX + marginW;

        g2.setColor(PAPER_SHADOW_COLOR);
        g2.fillRect(paperX + 3, paperY + 3, fullPaperW, paperH);

        g2.setColor(Color.WHITE);
        g2.fillRect(paperX, paperY, fullPaperW, paperH);

        g2.setColor(MARGIN_COLOR);
        g2.fillRect(paperX, paperY, marginW, paperH);                          
        g2.fillRect(paperX + marginW + printAreaW, paperY, marginW, paperH);  

        g2.setColor(MARGIN_LINE_COLOR);
        g2.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10, new float[]{3, 3}, 0));
        g2.drawLine(printAreaX, paperY, printAreaX, paperY + paperH);        
        g2.drawLine(printAreaX + printAreaW, paperY, printAreaX + printAreaW, paperY + paperH);
        g2.setStroke(new BasicStroke(1));

        BufferedImage buffer = new BufferedImage(
                PrinterConstants.PRINT_WIDTH_DOTS,
                document.getPaperLengthDots(),
                BufferedImage.TYPE_INT_RGB
        );
        Graphics2D bg = buffer.createGraphics();
        bg.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);

        PaperRenderer.render(bg, document, PrinterConstants.PRINT_WIDTH_DOTS,
                document.getPaperLengthDots(), selectedIndex, hoverIndex);
        bg.dispose();

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.drawImage(buffer, printAreaX, paperY, printAreaW, paperH, null);

        g2.setColor(new Color(180, 180, 180));
        g2.drawRect(paperX - 1, paperY - 1, fullPaperW + 1, paperH + 1);

        g2.setColor(new Color(150, 150, 150));
        g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 9));
        for (int mm = 0; mm <= document.getPaperLengthDots() / PrinterConstants.DOTS_PER_MM; mm += 5) {
            int tickY = paperY + mm * PrinterConstants.DOTS_PER_MM * zoom;
            int tickLen = (mm % 10 == 0) ? 8 : 4;
            g2.drawLine(paperX - tickLen - 2, tickY, paperX - 2, tickY);
            if (mm % 10 == 0) {
                g2.drawString(mm + "", paperX - 28, tickY + 3);
            }
        }

        g2.setColor(new Color(150, 150, 150));
        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 9));
        String leftLabel = "5mm";
        String centerLabel = "48mm";
        String rightLabel = "5mm";
        int labelY = paperY - 5;
        g2.drawString(leftLabel, paperX + marginW / 2 - 8, labelY);
        g2.drawString(centerLabel, printAreaX + printAreaW / 2 - 10, labelY);
        g2.drawString(rightLabel, printAreaX + printAreaW + marginW / 2 - 8, labelY);

        g2.dispose();
    }


    private void handleClick(MouseEvent e) {
        int dotY = screenYToDotY(e.getY());
        int idx = PaperRenderer.getElementAtY(document, dotY);
        setSelectedIndex(idx);
    }

    private void handleHover(MouseEvent e) {
        int dotY = screenYToDotY(e.getY());
        int idx = PaperRenderer.getElementAtY(document, dotY);
        if (idx != hoverIndex) {
            hoverIndex = idx;
            repaint();
        }
    }

    private int screenYToDotY(int screenY) {
        int paperY = PAPER_PADDING;
        return (screenY - paperY) / zoom;
    }

    public Dimension getPreferredScrollableViewportSize() {
        return new Dimension(
                Math.min(getFullPaperPixelWidth() + PAPER_PADDING * 2, 900),
                600
        );
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return 20 * zoom;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return orientation == SwingConstants.VERTICAL ? visibleRect.height - 40 : visibleRect.width - 40;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        if (getParent() instanceof JViewport) {
            return getParent().getWidth() > getPreferredSize().width;
        }
        return false;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }

    public void refreshDocument() {
        revalidate();
        repaint();
    }
}
