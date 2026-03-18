package hu.keszeglab.printer.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Document {

    private final List<DocumentElement> elements = new ArrayList<>();
    private boolean fixedLength = false;
    private int fixedLengthDots = 800;

    public Document() {}

    public List<DocumentElement> getElements() {
        return Collections.unmodifiableList(elements);
    }

    public int getElementCount() {
        return elements.size();
    }

    public DocumentElement getElement(int index) {
        return elements.get(index);
    }

    public void addElement(DocumentElement element) {
        elements.add(element);
    }

    public void insertElement(int index, DocumentElement element) {
        elements.add(index, element);
    }

    public void removeElement(int index) {
        if (index >= 0 && index < elements.size()) {
            elements.remove(index);
        }
    }

    public void removeElement(DocumentElement element) {
        elements.remove(element);
    }

    public void moveElementUp(int index) {
        if (index > 0 && index < elements.size()) {
            Collections.swap(elements, index, index - 1);
        }
    }

    public void moveElementDown(int index) {
        if (index >= 0 && index < elements.size() - 1) {
            Collections.swap(elements, index, index + 1);
        }
    }

    public int indexOf(DocumentElement element) {
        return elements.indexOf(element);
    }

    public boolean isFixedLength() {
        return fixedLength;
    }

    public void setFixedLength(boolean fixed) {
        this.fixedLength = fixed;
    }

    public int getFixedLengthDots() {
        return fixedLengthDots;
    }

    public void setFixedLengthDots(int dots) {
        this.fixedLengthDots = Math.max(1, dots);
    }

    public int getContentHeightDots() {
        int total = 0;
        for (DocumentElement el : elements) {
            total += el.getHeightDots();
        }
        return total;
    }

    public int getPaperLengthDots() {
        if (fixedLength) {
            return fixedLengthDots;
        }
        return Math.max(getContentHeightDots() + 80, 200);
    }

    public String toDebugString() {
        StringBuilder sb = new StringBuilder();
        sb.append("========== DOCUMENT DEBUG ==========\n");
        sb.append("Elements: ").append(elements.size()).append("\n");
        sb.append("Content height: ").append(getContentHeightDots()).append(" dots (")
          .append(String.format("%.2f", getContentHeightDots() * PrinterConstants.DOT_SIZE_MM))
          .append(" mm)\n");
        sb.append("Paper length: ").append(getPaperLengthDots()).append(" dots (")
          .append(fixedLength ? "FIXED" : "DYNAMIC").append(")\n");
        sb.append("====================================\n\n");

        for (int i = 0; i < elements.size(); i++) {
            sb.append("[").append(i).append("] ");
            sb.append(elements.get(i).toDebugString());
            sb.append("\n");
        }
        sb.append("========== END DOCUMENT ==========\n");
        return sb.toString();
    }
}
