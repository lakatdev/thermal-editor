package hu.keszeglab.printer.render;

import hu.keszeglab.printer.model.TextFormat;

import java.awt.*;
import java.awt.image.BufferedImage;

public class BitmapFont {

    private BitmapFont() {}

    public static int drawChar(Graphics2D g, char c, int x, int y, TextFormat format) {
        boolean[][] glyph = getGlyph(c, format.getFont());
        if (glyph == null) return 0;

        int baseW = format.getFont().width;
        int baseH = format.getFont().height;

        int scaleW = format.isDoubleWidth() ? 2 : 1;
        scaleW *= format.getWidthScale();
        int scaleH = format.isDoubleHeight() ? 2 : 1;
        scaleH *= format.getHeightScale();

        int effW = baseW * scaleW;
        int effH = baseH * scaleH;

        boolean[][] boldGlyph = null;
        if (format.isBold()) {
            boldGlyph = new boolean[baseH][baseW];
            for (int row = 0; row < baseH; row++) {
                for (int col = 0; col < baseW; col++) {
                    boldGlyph[row][col] = glyph[row][col];
                    if (col > 0 && glyph[row][col - 1]) {
                        boldGlyph[row][col] = true;
                    }
                }
            }
        }
        boolean[][] srcGlyph = boldGlyph != null ? boldGlyph : glyph;

        if (format.isUpsideDown()) {
            boolean[][] flipped = new boolean[baseH][baseW];
            for (int row = 0; row < baseH; row++) {
                for (int col = 0; col < baseW; col++) {
                    flipped[row][col] = srcGlyph[baseH - 1 - row][baseW - 1 - col];
                }
            }
            srcGlyph = flipped;
        }

        Color fg = format.isReverse() ? Color.WHITE : Color.BLACK;
        Color bg = format.isReverse() ? Color.BLACK : null;

        if (bg != null) {
            g.setColor(bg);
            g.fillRect(x, y, effW + format.getEffectiveCharSpacing(), effH);
        }

        g.setColor(fg);
        for (int row = 0; row < baseH; row++) {
            for (int col = 0; col < baseW; col++) {
                if (srcGlyph[row][col]) {
                    g.fillRect(x + col * scaleW, y + row * scaleH, scaleW, scaleH);
                }
            }
        }

        if (format.isUnderline() && !format.isReverse()) {
            g.setColor(Color.BLACK);
            int ulY = y + effH - 1;
            int thickness = format.getUnderlineThickness();
            g.fillRect(x, ulY, effW + format.getEffectiveCharSpacing(), thickness);
        }

        if (format.isStrikethrough()) {
            g.setColor(format.isReverse() ? Color.WHITE : Color.BLACK);
            int stY = y + effH / 2;
            g.fillRect(x, stY, effW, 1 * scaleH);
        }

        return effW + format.getEffectiveCharSpacing();
    }

    public static int measureString(String text, TextFormat format) {
        int charW = format.getEffectiveCharWidth();
        return text.length() * charW;
    }

    private static boolean[][] getGlyph(char c, TextFormat.Font font) {
        return switch (font) {
            case FONT_A -> FontData.getFontABitmap(c);
            case FONT_B -> FontData.getFontBBitmap(c);
        };
    }
}
