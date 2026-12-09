package dev.bedvisuals.core;

public enum Category {
    VISUALS("Visuals"),
    COSMETICS("Cosmetics"),
    HUD("HUD"),
    WORLD("World");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return this.displayName;
    }
}
