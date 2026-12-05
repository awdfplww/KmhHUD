package org.devineru.kmhhud.config;

public enum HudPosition {
    CENTER("По центру"),
    TOP_LEFT("Слева сверху"),
    TOP_RIGHT("Справа сверху"),
    BOTTOM_LEFT("Слева снизу"),
    BOTTOM_RIGHT("Справа снизу");

    private final String label;

    HudPosition(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public HudPosition next() {
        HudPosition[] values = values();
        return values[(this.ordinal() + 1) % values.length];
    }
}