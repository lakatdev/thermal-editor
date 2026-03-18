package hu.keszeglab.printer.model;

public class BarcodeElement extends DocumentElement {

    public enum BarcodeType {
        UPC_A("UPC-A"),
        UPC_E("UPC-E"),
        EAN13("EAN-13"),
        EAN8("EAN-8"),
        CODE39("CODE 39"),
        ITF("ITF"),
        CODABAR("CODABAR"),
        CODE93("CODE 93"),
        CODE128("CODE 128");

        public final String displayName;

        BarcodeType(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    public enum HriPosition {
        NONE("None"),
        ABOVE("Above"),
        BELOW("Below"),
        BOTH("Both");

        public final String displayName;

        HriPosition(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private BarcodeType type = BarcodeType.CODE128;
    private String data = "";
    private int height = PrinterConstants.DEFAULT_BARCODE_HEIGHT;
    private int widthModule = PrinterConstants.DEFAULT_BARCODE_WIDTH_MODULE; // 2-6
    private HriPosition hriPosition = HriPosition.BELOW;
    private TextFormat.Justification justification = TextFormat.Justification.CENTER;

    public BarcodeElement() {}

    public BarcodeElement(BarcodeType type, String data) {
        this.type = type;
        this.data = data;
    }

    @Override
    public ElementType getType() {
        return ElementType.BARCODE;
    }

    @Override
    public int getHeightDots() {
        int h = height;
        if (hriPosition == HriPosition.ABOVE || hriPosition == HriPosition.BOTH) {
            h += PrinterConstants.FONT_A_HEIGHT + 2;
        }
        if (hriPosition == HriPosition.BELOW || hriPosition == HriPosition.BOTH) {
            h += PrinterConstants.FONT_A_HEIGHT + 2;
        }
        return h;
    }

    public int getEstimatedWidthDots() {
        int modules = data.length() * 11 + 35;
        return Math.min(modules * widthModule, PrinterConstants.PRINT_WIDTH_DOTS);
    }

    public BarcodeType getBarcodeType() { return type; }
    public void setBarcodeType(BarcodeType type) { this.type = type; }
    public String getData() { return data; }
    public void setData(String data) { this.data = data; }
    public int getBarcodeHeight() { return height; }
    public void setBarcodeHeight(int h) { this.height = Math.max(1, Math.min(255, h)); }
    public int getWidthModule() { return widthModule; }
    public void setWidthModule(int m) { this.widthModule = Math.max(2, Math.min(6, m)); }
    public HriPosition getHriPosition() { return hriPosition; }
    public void setHriPosition(HriPosition p) { this.hriPosition = p; }
    public TextFormat.Justification getJustification() { return justification; }
    public void setJustification(TextFormat.Justification j) { this.justification = j; }

    @Override
    public String toDebugString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== BARCODE ELEMENT ===\n");
        sb.append("Type: ").append(type.displayName).append("\n");
        sb.append("Data: \"").append(data).append("\"\n");
        sb.append("Height: ").append(height).append(" dots\n");
        sb.append("Width module: ").append(widthModule).append("\n");
        sb.append("HRI position: ").append(hriPosition).append("\n");
        sb.append("Justification: ").append(justification).append("\n");
        sb.append("Estimated width: ").append(getEstimatedWidthDots()).append(" dots\n");
        sb.append("Total height: ").append(getHeightDots()).append(" dots\n");
        return sb.toString();
    }
}
