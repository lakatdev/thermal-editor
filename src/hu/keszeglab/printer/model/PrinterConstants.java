package hu.keszeglab.printer.model;

public final class PrinterConstants {
    private PrinterConstants() {}

    public static final double PAPER_WIDTH_MM = 58.0;
    public static final double PRINT_WIDTH_MM = 48.0;
    public static final int DOTS_PER_MM = 8;
    public static final int PRINT_WIDTH_DOTS = 384;
    public static final int PAPER_WIDTH_DOTS = (int)(PAPER_WIDTH_MM * DOTS_PER_MM);
    public static final int MARGIN_DOTS = (PAPER_WIDTH_DOTS - PRINT_WIDTH_DOTS) / 2;
    public static final double DOT_SIZE_MM = 0.125;

    public static final int FONT_A_WIDTH = 12;
    public static final int FONT_A_HEIGHT = 24;
    public static final int FONT_A_CHARS_PER_LINE = PRINT_WIDTH_DOTS / FONT_A_WIDTH;

    public static final int FONT_B_WIDTH = 9;
    public static final int FONT_B_HEIGHT = 17;
    public static final int FONT_B_CHARS_PER_LINE = PRINT_WIDTH_DOTS / FONT_B_WIDTH;

    public static final int CHINESE_FONT_WIDTH = 24;
    public static final int CHINESE_FONT_HEIGHT = 24;
    public static final int CHINESE_CHARS_PER_LINE = PRINT_WIDTH_DOTS / CHINESE_FONT_WIDTH; 

    public static final int DEFAULT_LINE_SPACING_UNITS = 30;
    public static final double DEFAULT_LINE_SPACING_MM = DEFAULT_LINE_SPACING_UNITS * DOT_SIZE_MM;
    public static final int DEFAULT_LINE_SPACING_DOTS = DEFAULT_LINE_SPACING_UNITS;

    public static final int DEFAULT_BARCODE_HEIGHT = 162;
    public static final int DEFAULT_BARCODE_WIDTH_MODULE = 3;

    public static final int DEFAULT_CHAR_SPACING = 0;

    public static final int DEFAULT_ZOOM = 1;
}
