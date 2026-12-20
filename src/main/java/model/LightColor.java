package model;

public enum LightColor {
    GREEN(true),
    ORANGE(false),
    RED(false);

    private final boolean allowsEntry;

    LightColor(boolean allowsEntry) {
        this.allowsEntry = allowsEntry;
    }

    public boolean allowsEntry() {
        return allowsEntry;
    }
}
