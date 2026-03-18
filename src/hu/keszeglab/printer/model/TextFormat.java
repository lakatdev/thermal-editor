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

    public enum CodePage {
        CP437(0, "CP437 [U.S.A., Standard Europe]"),
        KATAKANA(1, "Katakana"),
        CP850(2, "CP850 [Multilingual]"),
        CP860(3, "CP860 [Portuguese]"),
        CP863(4, "CP863 [Canadian-French]"),
        CP865(5, "CP865 [Nordic]"),
        WCP1251(6, "WCP1251 [Cyrillic]"),
        CP866(7, "CP866 Cyrillic #2"),
        MIK(8, "MIK [Cyrillic/Bulgarian]"),
        CP755(9, "CP755 [East Europe, Latvian 2]"),
        IRAN(10, "Iran"),
        CP862(15, "CP862 [Hebrew]"),
        WCP1252(16, "WCP1252 Latin I"),
        WCP1253(17, "WCP1253 [Greek]"),
        CP852(18, "CP852 [Latina 2]"),
        CP858(19, "CP858 Multilingual Latin I+Euro"),
        IRAN2(20, "Iran II"),
        LATVIAN(21, "Latvian"),
        CP864(22, "CP864 [Arabic]"),
        ISO_8859_1(23, "ISO-8859-1 [West Europe]"),
        CP737(24, "CP737 [Greek]"),
        WCP1257(25, "WCP1257 [Baltic]"),
        THAI(26, "Thai"),
        CP720(27, "CP720 [Arabic]"),
        CP855(28, "CP855"),
        CP857(29, "CP857 [Turkish]"),
        WCP1250(30, "WCP1250 [Central Europe]"),
        CP775(31, "CP775"),
        WCP1254(32, "WCP1254 [Turkish]"),
        WCP1255(33, "WCP1255 [Hebrew]"),
        WCP1256(34, "WCP1256 [Arabic]"),
        WCP1258(35, "WCP1258 [Vietnam]"),
        ISO_8859_2(36, "ISO-8859-2 [Latin 2]"),
        ISO_8859_3(37, "ISO-8859-3 [Latin 3]"),
        ISO_8859_4(38, "ISO-8859-4 [Baltic]"),
        ISO_8859_5(39, "ISO-8859-5 [Cyrillic]"),
        ISO_8859_6(40, "ISO-8859-6 [Arabic]"),
        ISO_8859_7(41, "ISO-8859-7 [Greek]"),
        ISO_8859_8(42, "ISO-8859-8 [Hebrew]"),
        ISO_8859_9(43, "ISO-8859-9 [Turkish]"),
        ISO_8859_15(44, "ISO-8859-15 [Latin 3]"),
        THAI2(45, "Thai2"),
        CP856(46, "CP856"),
        CP874(47, "Cp874");

        public final int id;
        public final String displayName;

        CodePage(int id, String displayName) {
            this.id = id;
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private Font font = Font.FONT_A;
    private Justification justification = Justification.LEFT;
    private CodePage codePage = CodePage.CP437;
    private boolean bold = false;
    private boolean underline = false;
    private int underlineThickness = 1;
    private boolean doubleWidth = false;
    private boolean doubleHeight = false;
    private int widthScale = 1;
    private int heightScale = 1;
    private boolean reverse = false;
    private boolean upsideDown = false;
    private boolean rotated90 = false;
    private int charSpacing = PrinterConstants.DEFAULT_CHAR_SPACING;
    private int lineSpacing = PrinterConstants.DEFAULT_LINE_SPACING_DOTS;

    public TextFormat() {}

    public Font getFont() { return font; }
    public Justification getJustification() { return justification; }
    public CodePage getCodePage() { return codePage; }
    public boolean isBold() { return bold; }
    public boolean isUnderline() { return underline; }
    public int getUnderlineThickness() { return underlineThickness; }
    public boolean isDoubleWidth() { return doubleWidth; }
    public boolean isDoubleHeight() { return doubleHeight; }
    public int getWidthScale() { return widthScale; }
    public int getHeightScale() { return heightScale; }
    public boolean isReverse() { return reverse; }
    public boolean isUpsideDown() { return upsideDown; }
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
    public TextFormat setCodePage(CodePage cp) { this.codePage = cp; return this; }
    public TextFormat setBold(boolean bold) { this.bold = bold; return this; }
    public TextFormat setUnderline(boolean underline) { this.underline = underline; return this; }
    public TextFormat setUnderlineThickness(int t) { this.underlineThickness = Math.max(1, Math.min(2, t)); return this; }
    public TextFormat setDoubleWidth(boolean dw) { this.doubleWidth = dw; return this; }
    public TextFormat setDoubleHeight(boolean dh) { this.doubleHeight = dh; return this; }
    public TextFormat setWidthScale(int s) { this.widthScale = Math.max(1, Math.min(8, s)); return this; }
    public TextFormat setHeightScale(int s) { this.heightScale = Math.max(1, Math.min(8, s)); return this; }
    public TextFormat setReverse(boolean r) { this.reverse = r; return this; }
    public TextFormat setUpsideDown(boolean u) { this.upsideDown = u; return this; }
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
        sb.append(", codePage=").append(codePage.displayName);
        if (bold) sb.append(", BOLD");
        if (underline) sb.append(", UNDERLINE(").append(underlineThickness).append("px)");
        if (doubleWidth) sb.append(", 2xW");
        if (doubleHeight) sb.append(", 2xH");
        if (widthScale > 1) sb.append(", wScale=").append(widthScale);
        if (heightScale > 1) sb.append(", hScale=").append(heightScale);
        if (reverse) sb.append(", REVERSE");
        if (upsideDown) sb.append(", UPSIDE-DOWN");
        if (rotated90) sb.append(", ROT90");
        if (charSpacing > 0) sb.append(", charSpacing=").append(charSpacing);
        sb.append(", lineSpacing=").append(lineSpacing);
        sb.append("}");
        return sb.toString();
    }
}
