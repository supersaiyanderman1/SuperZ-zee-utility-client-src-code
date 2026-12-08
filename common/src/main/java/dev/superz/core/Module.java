package dev.superz.core;

import java.util.ArrayList;
import java.util.List;

/** A module entry. 0.1 marks behaviour as LIVE, TEST or PLANNED. */
public final class Module {
    public enum Status { LIVE, TEST, PLANNED }

    private final String id;
    private final String name;
    private final String description;
    private final Category category;
    private final Status status;
    private final List<Setting> settings = new ArrayList<>();
    private boolean enabled;
    private int bind = -1;
    private boolean toggleOnRelease;
    private boolean chatFeedback = true;
    private boolean favorite;

    public Module(String id, String name, String description, Category category, Status status, Setting... settings) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.status = status;
        this.settings.addAll(List.of(settings));
    }

    public String id() { return id; }
    public String name() { return name; }

    /** Custom name typed by the user in the module settings; falls back to the real name. */
    public String displayName() {
        Setting custom = setting("custom_name");
        return custom == null || custom.text().isBlank() ? name : custom.text();
    }
    public String description() { return description; }
    public Category category() { return category; }
    public Status status() { return status; }
    public List<Setting> settings() { return settings; }
    public boolean enabled() { return enabled; }
    public int bind() { return bind; }
    public boolean toggleOnRelease() { return toggleOnRelease; }
    public boolean chatFeedback() { return chatFeedback; }
    public boolean favorite() { return favorite; }

    public void setToggleOnRelease(boolean value) { toggleOnRelease = value; }
    public void setChatFeedback(boolean value) { chatFeedback = value; }
    public void setFavorite(boolean value) { favorite = value; }

    public void setBind(int key) { bind = key; }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (dev.superz.SuperZ.MODULES != null) dev.superz.SuperZ.MODULES.markDirty();
        if (value) Runtime.onEnable(this);
        else Runtime.onDisable(this);
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public Setting setting(String settingId) {
        for (Setting setting : settings) {
            if (setting.id().equals(settingId)) return setting;
        }
        return null;
    }

    public double number(String settingId, double fallback) {
        Setting setting = setting(settingId);
        return setting == null ? fallback : setting.number();
    }

    public boolean flag(String settingId, boolean fallback) {
        Setting setting = setting(settingId);
        return setting == null ? fallback : setting.flag();
    }

    public String text(String settingId, String fallback) {
        Setting setting = setting(settingId);
        return setting == null ? fallback : setting.text();
    }

    public String mode(String settingId, String fallback) {
        Setting setting = setting(settingId);
        if (setting == null || setting.modes().isEmpty()) return fallback;
        return setting.modes().get(setting.mode());
    }
}
