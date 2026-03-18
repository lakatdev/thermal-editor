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
        int h = img.getHeight() * w / img.getWidth();

        BufferedImage scaled = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        var g = scaled.createGraphics();
        g.drawImage(img, 0, 0, w, h, null);
        g.dispose();

        this.image = applyFloydSteinbergDithering(scaled);
        this.widthDots = w;
        this.heightDots = h;
    }

    private BufferedImage applyFloydSteinbergDithering(BufferedImage source) {
        int w = source.getWidth();
        int h = source.getHeight();
        
        int[][] pixels = new int[w][h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = source.getRGB(x, y);
                int r = (argb >> 16) & 0xFF;
                int g = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                int a = (argb >> 24) & 0xFF;
                
                if (a < 128) {
                    pixels[x][y] = 255;
                } else {
                    pixels[x][y] = (int)(r * 0.299 + g * 0.587 + b * 0.114);
                }
            }
        }

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int oldPixel = pixels[x][y];
                int newPixel = oldPixel < 128 ? 0 : 255;
                pixels[x][y] = newPixel;
                
                int quantError = oldPixel - newPixel;
                
                if (x + 1 < w) {
                    pixels[x + 1][y] = Math.max(0, Math.min(255, pixels[x + 1][y] + quantError * 7 / 16));
                }
                if (x - 1 >= 0 && y + 1 < h) {
                    pixels[x - 1][y + 1] = Math.max(0, Math.min(255, pixels[x - 1][y + 1] + quantError * 3 / 16));
                }
                if (y + 1 < h) {
                    pixels[x][y + 1] = Math.max(0, Math.min(255, pixels[x][y + 1] + quantError * 5 / 16));
                }
                if (x + 1 < w && y + 1 < h) {
                    pixels[x + 1][y + 1] = Math.max(0, Math.min(255, pixels[x + 1][y + 1] + quantError * 1 / 16));
                }
            }
        }

        BufferedImage dest = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_BINARY);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int p = pixels[x][y];
                int rgb = (p == 0) ? 0xFF000000 : 0xFFFFFFFF;
                dest.setRGB(x, y, rgb);
            }
        }
        return dest;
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
