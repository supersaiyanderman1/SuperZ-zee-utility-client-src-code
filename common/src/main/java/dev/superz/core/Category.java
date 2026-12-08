package dev.superz.core;

/** The module groups used by the SuperZ ClickGUI. */
public enum Category {
    COMBAT("Combat", 0xFFFF5242),
    MOVEMENT("Movement", 0xFF59D6FF),
    WORLD("World", 0xFFB0FF5A),
    RENDER("Render & Visuals", 0xFFD5A4FF),
    PLAYER("Player & Building", 0xFF80FF74),
    MISC("Misc & Exploits", 0xFFFFB02E);

    private final String title;
    private final int color;

    Category(String title, int color) {
        this.title = title;
        this.color = color;
    }

    public String title() {
        return title;
    }

    public int color() {
        return color;
    }
}
