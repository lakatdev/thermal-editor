package hu.keszeglab.printer.render;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public final class FontData {

    private FontData() {}
    public static final int FONT_A_W = 12;
    public static final int FONT_A_H = 24;
    public static final int FONT_B_W = 9;
    public static final int FONT_B_H = 17;

    private static final Map<Character, boolean[][]> fontACache = new HashMap<>();
    private static final Map<Character, boolean[][]> fontBCache = new HashMap<>();

    private static final Font FONT_A = new Font(Font.MONOSPACED, Font.PLAIN, 18);
    private static final Font FONT_B = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    static {
        for (char c = 32; c <= 126; c++) {
            fontACache.put(c, generateGlyph(c, FONT_A_W, FONT_A_H, FONT_A));
            fontBCache.put(c, generateGlyph(c, FONT_B_W, FONT_B_H, FONT_B));
        }
    }

    public static boolean[][] getFontABitmap(char c) {
        boolean[][] cached = fontACache.get(c);
        if (cached != null) {
            return cached;
        }
        boolean[][] placeholder = filledRect(FONT_A_W, FONT_A_H);
        fontACache.put(c, placeholder);
        return placeholder;
    }

    public static boolean[][] getFontBBitmap(char c) {
        boolean[][] cached = fontBCache.get(c);
        if (cached != null) {
            return cached;
        }
        boolean[][] placeholder = filledRect(FONT_B_W, FONT_B_H);
        fontBCache.put(c, placeholder);
        return placeholder;
    }

    private static boolean[][] generateGlyph(char c, int width, int height, Font font) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_BINARY);
        Graphics2D g = img.createGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, width, height);

            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                               RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,
                               RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
            g.setRenderingHint(RenderingHints.KEY_RENDERING,
                               RenderingHints.VALUE_RENDER_SPEED);

            g.setFont(font);
            g.setColor(Color.BLACK);

            FontMetrics fm = g.getFontMetrics();
            int charWidth  = fm.charWidth(c);
            int x = (width - charWidth) / 2;
            int y = fm.getAscent() + (height - fm.getHeight()) / 2;

            g.drawString(String.valueOf(c), x, y);
        } finally {
            g.dispose();
        }

        boolean[][] bitmap = new boolean[height][width];
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                int rgb = img.getRGB(col, row) & 0x00FFFFFF;
                bitmap[row][col] = (rgb < 0x808080);
            }
        }
        return bitmap;
    }

    private static boolean[][] filledRect(int width, int height) {
        boolean[][] rect = new boolean[height][width];
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                rect[row][col] = true;
            }
        }
        return rect;
    }
}
