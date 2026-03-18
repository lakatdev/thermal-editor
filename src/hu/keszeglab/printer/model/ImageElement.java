package hu.keszeglab.printer.model;

import java.awt.image.BufferedImage;

public class ImageElement extends DocumentElement {

    private BufferedImage image;
    private int widthDots;
    private int heightDots;

    public ImageElement() {
        this(PrinterConstants.PRINT_WIDTH_DOTS, 100);
    }

    public ImageElement(int widthDots, int heightDots) {
        this.widthDots = Math.min(widthDots, PrinterConstants.PRINT_WIDTH_DOTS);
        this.heightDots = heightDots;
        this.image = new BufferedImage(this.widthDots, this.heightDots, BufferedImage.TYPE_BYTE_BINARY);
        var g = this.image.createGraphics();
        g.setColor(java.awt.Color.WHITE);
        g.fillRect(0, 0, this.widthDots, this.heightDots);
        g.dispose();
    }

    @Override
    public ElementType getType() {
        return ElementType.IMAGE;
    }

    @Override
    public int getHeightDots() {
        return heightDots;
    }

    public BufferedImage getImage() { return image; }

    public void setImage(BufferedImage img) {
        int w = Math.min(img.getWidth(), PrinterConstants.PRINT_WIDTH_DOTS);
        int h = img.getHeight();
        this.image = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_BINARY);
        var g = this.image.createGraphics();
        g.drawImage(img, 0, 0, w, h, null);
        g.dispose();
        this.widthDots = w;
        this.heightDots = h;
    }

    public int getWidthDots() { return widthDots; }

    @Override
    public String toDebugString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== IMAGE ELEMENT ===\n");
        sb.append("Size: ").append(widthDots).append("x").append(heightDots).append(" dots\n");
        sb.append("Size (mm): ").append(widthDots * PrinterConstants.DOT_SIZE_MM)
          .append("x").append(heightDots * PrinterConstants.DOT_SIZE_MM).append(" mm\n");
        return sb.toString();
    }
}
