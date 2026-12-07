package dev.superz.ui;

/** Dragon Ball themed palettes. Sigils are drawn as text so no assets are required. */
public enum Theme {
    SUPER_SAIYAN("Super Saiyan", 0xFFFFB02E, 0xFFFF6A00, 0xFF15100A, "SS"),
    SUPER_SAIYAN_BLUE("Super Saiyan Blue", 0xFF59D6FF, 0xFF286BFF, 0xFF07121D, "SB"),
    ULTRA_INSTINCT("Ultra Instinct", 0xFFE8F2FF, 0xFF9CAFC8, 0xFF10151D, "UI"),
    KAIOKEN("Kaioken", 0xFFFF5252, 0xFF8D101B, 0xFF19090B, "KK"),
    SCOUTER("Scouter", 0xFF80FF74, 0xFF1A9D6E, 0xFF07150F, "SC"),
    DESTROYER("Destroyer", 0xFFD5A4FF, 0xFF813CE5, 0xFF130B1E, "GOD"),
    UTILITY("Utility (Low End)", 0xFFB8C6D6, 0xFF4C5D70, 0xFF0C1118, "SZ");

    private final String label;
    private final int primary;
    private final int secondary;
    private final int panel;
    private final String sigil;

    Theme(String label, int primary, int secondary, int panel, String sigil) {
        this.label = label;
        this.primary = primary;
        this.secondary = secondary;
        this.panel = panel;
        this.sigil = sigil;
    }

    public String label() { return label; }
    public int primary() { return primary; }
    public int secondary() { return secondary; }
    public int panel() { return panel; }
    public String sigil() { return sigil; }

    public Theme next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public static Theme byName(String name) {
        for (Theme theme : values()) {
            if (theme.name().equalsIgnoreCase(name)) return theme;
        }
        return SUPER_SAIYAN;
    }
}
