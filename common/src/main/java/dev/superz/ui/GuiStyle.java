package dev.superz.ui;

/** Selectable ClickGUI layouts. HACK is the dense Mio-client style. */
public enum GuiStyle {
    SUPERZ("SuperZ", "Original SZ / Dragon Ball panel"),
    HACK("Hack", "Mio-style dense utility panel");

    private final String label;
    private final String description;

    GuiStyle(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String label() { return label; }
    public String description() { return description; }

    public static GuiStyle byName(String name) {
        for (GuiStyle style : values()) {
            if (style.name().equalsIgnoreCase(name)) return style;
        }
        return SUPERZ;
    }
}
