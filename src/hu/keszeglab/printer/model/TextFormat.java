package hu.keszeglab.printer.model;

public class TextFormat implements Cloneable {

    public enum Font {
        FONT_A(PrinterConstants.FONT_A_WIDTH, PrinterConstants.FONT_A_HEIGHT, "Font A (12x24)"),
        FONT_B(PrinterConstants.FONT_B_WIDTH, PrinterConstants.FONT_B_HEIGHT, "Font B (9x17)");

        public final int width;
        public final int height;
        public final String displayName;

        Font(int width, int height, String displayName) {
            this.width = width;
            this.height = height;
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    public enum Justification {
        LEFT("Left"),
        CENTER("Center"),
        RIGHT("Right");

        public final String displayName;

        Justification(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private Font font = Font.FONT_A;
    private Justification justification = Justification.LEFT;
    private boolean bold = false;
    private boolean underline = false;
    private int underlineThickness = 1;
    private boolean doubleWidth = false;
    private boolean doubleHeight = false;
    private int widthScale = 1;
    private int heightScale = 1;
    private boolean reverse = false;
    private boolean upsideDown = false;
    private boolean strikethrough = false;
    private boolean rotated90 = false;
    private int charSpacing = PrinterConstants.DEFAULT_CHAR_SPACING;
    private int lineSpacing = PrinterConstants.DEFAULT_LINE_SPACING_DOTS;

    public TextFormat() {}

    public Font getFont() { return font; }
    public Justification getJustification() { return justification; }
    public boolean isBold() { return bold; }
    public boolean isUnderline() { return underline; }
    public int getUnderlineThickness() { return underlineThickness; }
    public boolean isDoubleWidth() { return doubleWidth; }
    public boolean isDoubleHeight() { return doubleHeight; }
    public int getWidthScale() { return widthScale; }
    public int getHeightScale() { return heightScale; }
    public boolean isReverse() { return reverse; }
    public boolean isUpsideDown() { return upsideDown; }
    public boolean isStrikethrough() { return strikethrough; }
    public boolean isRotated90() { return rotated90; }
    public int getCharSpacing() { return charSpacing; }
    public int getLineSpacing() { return lineSpacing; }

    public int getEffectiveCharWidth() {
        int w = font.width;
        if (doubleWidth) w *= 2;
        w *= widthScale;
        return w + getEffectiveCharSpacing();
    }

    public int getEffectiveCharHeight() {
        int h = font.height;
        if (doubleHeight) h *= 2;
        h *= heightScale;
        return h;
    }

    public int getEffectiveCharSpacing() {
        int s = charSpacing;
        if (doubleWidth) s *= 2;
        s *= widthScale;
        return s;
    }

    public int getCharsPerLine() {
        int charW = getEffectiveCharWidth();
        if (charW <= 0) return 1;
        return PrinterConstants.PRINT_WIDTH_DOTS / charW;
    }

    public TextFormat setFont(Font font) { this.font = font; return this; }
    public TextFormat setJustification(Justification j) { this.justification = j; return this; }
    public TextFormat setBold(boolean bold) { this.bold = bold; return this; }
    public TextFormat setUnderline(boolean underline) { this.underline = underline; return this; }
    public TextFormat setUnderlineThickness(int t) { this.underlineThickness = Math.max(1, Math.min(2, t)); return this; }
    public TextFormat setDoubleWidth(boolean dw) { this.doubleWidth = dw; return this; }
    public TextFormat setDoubleHeight(boolean dh) { this.doubleHeight = dh; return this; }
    public TextFormat setWidthScale(int s) { this.widthScale = Math.max(1, Math.min(8, s)); return this; }
    public TextFormat setHeightScale(int s) { this.heightScale = Math.max(1, Math.min(8, s)); return this; }
    public TextFormat setReverse(boolean r) { this.reverse = r; return this; }
    public TextFormat setUpsideDown(boolean u) { this.upsideDown = u; return this; }
    public TextFormat setStrikethrough(boolean s) { this.strikethrough = s; return this; }
    public TextFormat setRotated90(boolean r) { this.rotated90 = r; return this; }
    public TextFormat setCharSpacing(int s) { this.charSpacing = Math.max(0, s); return this; }
    public TextFormat setLineSpacing(int s) { this.lineSpacing = Math.max(0, s); return this; }

    @Override
    public TextFormat clone() {
        try {
            return (TextFormat) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("TextFormat{font=").append(font.displayName);
        sb.append(", justify=").append(justification);
        if (bold) sb.append(", BOLD");
        if (underline) sb.append(", UNDERLINE(").append(underlineThickness).append("px)");
        if (doubleWidth) sb.append(", 2xW");
        if (doubleHeight) sb.append(", 2xH");
        if (widthScale > 1) sb.append(", wScale=").append(widthScale);
        if (heightScale > 1) sb.append(", hScale=").append(heightScale);
        if (reverse) sb.append(", REVERSE");
        if (upsideDown) sb.append(", UPSIDE-DOWN");
        if (strikethrough) sb.append(", STRIKETHROUGH");
        if (rotated90) sb.append(", ROT90");
        if (charSpacing > 0) sb.append(", charSpacing=").append(charSpacing);
        sb.append(", lineSpacing=").append(lineSpacing);
        sb.append("}");
        return sb.toString();
    }
}
