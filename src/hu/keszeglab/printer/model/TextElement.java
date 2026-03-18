package hu.keszeglab.printer.model;

public class TextElement extends DocumentElement {

    private String text;
    private TextFormat format;

    public TextElement() {
        this("", new TextFormat());
    }

    public TextElement(String text, TextFormat format) {
        this.text = text;
        this.format = format;
    }

    @Override
    public ElementType getType() {
        return ElementType.TEXT;
    }

    @Override
    public int getHeightDots() {
        if (text.isEmpty()) {
            return format.getEffectiveCharHeight() + format.getLineSpacing();
        }
        int charsPerLine = format.getCharsPerLine();
        if (charsPerLine <= 0) charsPerLine = 1;

        int totalLines = 0;
        String[] lines = text.split("\n", -1);
        for (String line : lines) {
            if (line.isEmpty()) {
                totalLines++;
            } else {
                totalLines += (line.length() + charsPerLine - 1) / charsPerLine;
            }
        }
        if (totalLines == 0) totalLines = 1;

        int lineH = format.getEffectiveCharHeight() + format.getLineSpacing();
        return totalLines * lineH;
    }

    public String[] getWrappedLines() {
        int charsPerLine = format.getCharsPerLine();
        if (charsPerLine <= 0) charsPerLine = 1;

        String[] rawLines = text.split("\n", -1);
        java.util.List<String> result = new java.util.ArrayList<>();

        for (String line : rawLines) {
            if (line.isEmpty()) {
                result.add("");
            } else {
                int pos = 0;
                while (pos < line.length()) {
                    int end = Math.min(pos + charsPerLine, line.length());
                    result.add(line.substring(pos, end));
                    pos = end;
                }
            }
        }

        if (result.isEmpty()) {
            result.add("");
        }
        return result.toArray(new String[0]);
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public TextFormat getFormat() { return format; }
    public void setFormat(TextFormat format) { this.format = format; }

    @Override
    public String toDebugString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== TEXT ELEMENT ===\n");
        sb.append("Format: ").append(format).append("\n");
        sb.append("CharsPerLine: ").append(format.getCharsPerLine()).append("\n");
        sb.append("Height: ").append(getHeightDots()).append(" dots\n");
        sb.append("Content: \"").append(text.replace("\n", "\\n")).append("\"\n");
        String[] wrapped = getWrappedLines();
        sb.append("Wrapped lines (").append(wrapped.length).append("):\n");
        for (int i = 0; i < wrapped.length; i++) {
            sb.append("  [").append(i).append("] \"").append(wrapped[i]).append("\"\n");
        }
        return sb.toString();
    }
}
