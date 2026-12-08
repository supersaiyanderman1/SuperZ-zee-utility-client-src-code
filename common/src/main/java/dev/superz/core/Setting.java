package dev.superz.core;

import java.util.List;
import java.util.Locale;

/** One settings row. Supports numbers, toggles, modes, custom text and test-only placeholders. */
public final class Setting {
    public enum Type { NUMBER, BOOLEAN, MODE, TEXT }

    private final String id;
    private final String label;
    private final Type type;
    private final double min;
    private final double max;
    private final double step;
    private final List<String> modes;
    private String group = "General";
    private boolean testOnly;

    private double number;
    private final double defaultNumber;
    private boolean flag;
    private final boolean defaultFlag;
    private int mode;
    private final int defaultMode;
    private String text = "";
    private final String defaultText;

    private Setting(String id, String label, Type type, double number, boolean flag,
                    double min, double max, double step, List<String> modes, int mode, String text) {
        this.id = id;
        this.label = label;
        this.type = type;
        this.number = number;
        this.defaultNumber = number;
        this.flag = flag;
        this.defaultFlag = flag;
        this.min = min;
        this.max = max;
        this.step = step;
        this.modes = modes;
        this.mode = mode;
        this.defaultMode = mode;
        this.text = text;
        this.defaultText = text;
    }

    public static Setting number(String id, String label, double value, double min, double max, double step) {
        return new Setting(id, label, Type.NUMBER, value, false, min, max, step, List.of(), 0, "");
    }

    public static Setting toggle(String id, String label, boolean value) {
        return new Setting(id, label, Type.BOOLEAN, 0, value, 0, 1, 1, List.of(), 0, "");
    }

    public static Setting mode(String id, String label, String... options) {
        return new Setting(id, label, Type.MODE, 0, false, 0, 1, 1, List.of(options), 0, "");
    }

    public static Setting text(String id, String label, String value) {
        return new Setting(id, label, Type.TEXT, 0, false, 0, 1, 1, List.of(), 0, value);
    }

    /** Marks a setting as a placeholder: shown but not wired to behaviour yet. */
    public Setting test() {
        testOnly = true;
        return this;
    }

    public Setting group(String value) {
        group = value;
        return this;
    }

    public String id() { return id; }
    public String label() { return label; }
    public Type type() { return type; }
    public List<String> modes() { return modes; }
    public String group() { return group; }
    public boolean testOnly() { return testOnly; }

    public double number() { return number; }
    public boolean flag() { return flag; }
    public int mode() { return mode; }
    public String text() { return text; }
    public double min() { return min; }
    public double max() { return max; }
    public double step() { return step; }

    public void setNumber(double value) {
        if (!Double.isFinite(value)) return;
        number = Math.max(min, Math.min(max, value));
    }

    public void setFlag(boolean value) { flag = value; }

    public void setMode(int value) {
        if (!modes.isEmpty()) mode = Math.floorMod(value, modes.size());
    }

    public void setText(String value) {
        if (value != null) text = value;
    }

    public void reset() {
        number = defaultNumber;
        flag = defaultFlag;
        mode = defaultMode;
        text = defaultText;
    }

    public void adjust(int direction) {
        switch (type) {
            case NUMBER -> {
                double next = number + step * direction;
                double snapped = Math.round(next / step) * step;
                number = Math.max(min, Math.min(max, snapped));
            }
            case BOOLEAN -> flag = !flag;
            case MODE -> setMode(mode + direction);
            case TEXT -> { /* edited via the text field */ }
        }
    }

    public String display() {
        return switch (type) {
            case NUMBER -> step >= 1 ? Long.toString(Math.round(number))
                    : String.format(Locale.ROOT, "%." + decimals(step) + "f", number);
            case BOOLEAN -> flag ? "ON" : "OFF";
            case MODE -> modes.isEmpty() ? "-" : modes.get(mode);
            case TEXT -> text.isEmpty() ? "..." : text;
        };
    }

    private static int decimals(double step) {
        if (step >= 1) return 0;
        if (step >= 0.1) return 2;
        if (step >= 0.01) return 3;
        return 4;
    }
}
