package dev.superz.core;

import java.util.List;
import java.util.Locale;

/** One settings row. Test builds use numeric sliders, booleans and mode cycling. */
public final class Setting {
    public enum Type { NUMBER, BOOLEAN, MODE }

    private final String id;
    private final String label;
    private final Type type;
    private final double min;
    private final double max;
    private final double step;
    private final List<String> modes;
    private double number;
    private boolean flag;
    private int mode;

    private Setting(String id, String label, Type type, double number, boolean flag,
                    double min, double max, double step, List<String> modes, int mode) {
        this.id = id;
        this.label = label;
        this.type = type;
        this.number = number;
        this.flag = flag;
        this.min = min;
        this.max = max;
        this.step = step;
        this.modes = modes;
        this.mode = mode;
    }

    public static Setting number(String id, String label, double value, double min, double max, double step) {
        return new Setting(id, label, Type.NUMBER, value, false, min, max, step, List.of(), 0);
    }

    public static Setting toggle(String id, String label, boolean value) {
        return new Setting(id, label, Type.BOOLEAN, 0, value, 0, 1, 1, List.of(), 0);
    }

    public static Setting mode(String id, String label, String... options) {
        return new Setting(id, label, Type.MODE, 0, false, 0, 1, 1, List.of(options), 0);
    }

    public String id() { return id; }
    public String label() { return label; }
    public Type type() { return type; }
    public List<String> modes() { return modes; }

    public double number() { return number; }
    public boolean flag() { return flag; }
    public int mode() { return mode; }

    public void setNumber(double value) {
        if (!Double.isFinite(value)) return;
        number = Math.max(min, Math.min(max, value));
    }

    public void setFlag(boolean value) { flag = value; }

    public void setMode(int value) {
        if (!modes.isEmpty()) mode = Math.floorMod(value, modes.size());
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
        }
    }

    public String display() {
        return switch (type) {
            case NUMBER -> step >= 1 ? Long.toString(Math.round(number))
                    : String.format(Locale.ROOT, "%.1f", number);
            case BOOLEAN -> flag ? "ON" : "OFF";
            case MODE -> modes.isEmpty() ? "-" : modes.get(mode);
        };
    }
}
