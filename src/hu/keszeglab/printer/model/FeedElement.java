package hu.keszeglab.printer.model;

public class FeedElement extends DocumentElement {

    private int dots;

    public FeedElement() {
        this(PrinterConstants.DEFAULT_LINE_SPACING_DOTS);
    }

    public FeedElement(int dots) {
        this.dots = Math.max(1, dots);
    }

    @Override
    public ElementType getType() {
        return ElementType.FEED;
    }

    @Override
    public int getHeightDots() {
        return dots;
    }

    public int getDots() { return dots; }
    public void setDots(int dots) { this.dots = Math.max(1, dots); }

    public double getMillimeters() {
        return dots * PrinterConstants.DOT_SIZE_MM;
    }

    public void setMillimeters(double mm) {
        this.dots = Math.max(1, (int) Math.round(mm / PrinterConstants.DOT_SIZE_MM));
    }

    @Override
    public String toDebugString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== FEED ELEMENT ===\n");
        sb.append("Feed: ").append(dots).append(" dots (")
          .append(String.format("%.2f", getMillimeters())).append(" mm)\n");
        return sb.toString();
    }
}
