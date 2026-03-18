package hu.keszeglab.printer.model;

public abstract class DocumentElement {

    public enum ElementType {
        TEXT("Text"),
        IMAGE("Image"),
        BARCODE("Barcode"),
        FEED("Feed / Spacing");

        public final String displayName;

        ElementType(String displayName) {
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    public abstract ElementType getType();
    public abstract int getHeightDots();
    public abstract String toDebugString();

    @Override
    public String toString() {
        return getType().displayName;
    }
}
