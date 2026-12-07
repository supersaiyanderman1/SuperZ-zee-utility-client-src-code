package dev.superz.ui;

import dev.superz.SuperZ;
import dev.superz.config.Config;
import dev.superz.core.Category;
import dev.superz.core.Module;
import dev.superz.core.Setting;
import dev.superz.ui.GuiStyle;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The SZ ClickGUI. The filtered module list is cached and only rebuilt when the
 * category, search text or module revision changes. Low-end mode uses a flat,
 * static layout with no decorative animation or blending.
 */
public final class ClickGuiScreen extends Screen {
    private Category category = Category.COMBAT;
    private String search = "";
    private boolean searchFocused;
    private boolean themesTab;
    private boolean titleFocused;
    private static boolean openThemesNext;

    public static void openThemes() {
        openThemesNext = true;
    }
    private int scroll;
    private int panelX, panelY, panelW, panelH;
    private List<Module> visible = List.of();
    private int filterRevision = -1;
    private Category filterCategory = null;
    private String filterSearch = "";

    public ClickGuiScreen() {
        super(Text.literal("SuperZ ClickGUI"));
        themesTab = openThemesNext;
        openThemesNext = false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        Theme theme = Config.theme;
        boolean flat = Config.lowEnd;
        context.fill(0, 0, width, height, flat ? 0xFF04080D : 0x9904080D);

        // Scale the whole GUI, not just its bounding box. The old code multiplied
        // the panel size by guiScale and then clamped it to the window, so on a
        // normal 960x540 GUI space the SCALE button did nothing above ~1.0.
        float scale = scale();
        int virtualW = Math.max(320, (int) Math.ceil(width / scale));
        int virtualH = Math.max(240, (int) Math.ceil(height / scale));
        mouseX = (int) (mouseX / scale);
        mouseY = (int) (mouseY / scale);
        context.getMatrices().pushMatrix();
        context.getMatrices().scale(scale, scale);
        panelW = Math.min(virtualW - 28, 960);
        panelH = Math.min(virtualH - 28, 580);
        panelX = (virtualW - panelW) / 2;
        panelY = (virtualH - panelH) / 2;

        context.fill(panelX, panelY, panelX + panelW, panelY + panelH,
                flat ? 0xFF0C1118 : withAlpha(theme.panel(), Config.opacity));
        if (!flat) {
            int stripes = 24;
            for (int i = 0; i < stripes; i++) {
                context.fill(panelX + i * panelW / stripes, panelY,
                        panelX + (i + 1) * panelW / stripes, panelY + 3,
                        blend(theme.primary(), theme.secondary(), i / (float) (stripes - 1)));
            }
            context.fill(panelX, panelY + 3, panelX + 210, panelY + panelH, withAlpha(theme.secondary(), 28));
        } else {
            context.fill(panelX, panelY, panelX + panelW, panelY + 2, theme.secondary());
        }

        context.drawText(client.textRenderer, theme.sigil(), panelX + 20, panelY + 18, theme.primary(), false);
        context.drawText(client.textRenderer, "SUPERZ", panelX + 48, panelY + 18, 0xFFFFFFFF, false);
        context.drawText(client.textRenderer, flat ? "UTILITY / LOW END" : "ANARCHY CLIENT  /  0.1 TEST",
                panelX + 130, panelY + 19, 0xFFAAB7C6, false);
        context.drawText(client.textRenderer, "100 MODULES  ·  RIGHT SHIFT  ·  ESC",
                panelX + panelW - 232, panelY + 19, 0xFF9BA8B8, false);

        int tabX = panelX + 22;
        int tabY = panelY + 52;
        for (Category item : Category.values()) {
            int tabW = client.textRenderer.getWidth(item.title()) + 18;
            boolean active = item == category;
            if (!flat || active) {
                context.fill(tabX, tabY, tabX + tabW, tabY + 22,
                        active ? withAlpha(flat ? theme.primary() : item.color(), flat ? 70 : 70) : 0xAA101721);
                if (active) context.fill(tabX, tabY + 20, tabX + tabW, tabY + 22, item.color());
            }
            context.drawText(client.textRenderer, item.title(), tabX + 9, tabY + 6,
                    active ? (flat ? theme.primary() : item.color()) : 0xFFD1D9E3, false);
            tabX += tabW + 6;
        }
        int themesW = client.textRenderer.getWidth("Themes") + 18;
        context.fill(tabX, tabY, tabX + themesW, tabY + 22,
                themesTab ? withAlpha(theme.primary(), 70) : 0xAA101721);
        if (themesTab) context.fill(tabX, tabY + 20, tabX + themesW, tabY + 22, theme.primary());
        context.drawText(client.textRenderer, "Themes", tabX + 9, tabY + 6,
                themesTab ? theme.primary() : 0xFFD1D9E3, false);

        int contentX = panelX + 22;
        int contentY = panelY + 92;
        int contentW = panelW - 44;
        if (!flat) context.fill(contentX, contentY, contentX + contentW, contentY + 26, 0xAA0A1018);
        String searchLabel = searchFocused ? "> " + search + "_" : "SEARCH  " + (search.isEmpty() ? "modules" : search);
        context.drawText(client.textRenderer, searchLabel, contentX + 9, contentY + 8,
                searchFocused ? theme.primary() : 0xFF8E9BAB, false);

        if (themesTab) {
            renderThemes(context, client, contentX, contentY + 34, contentW, mouseX, mouseY);
        } else {
        List<Module> modules = filtered();
        int rowY = contentY + 34;
        int rowH = 46;
        int capacity = Math.max(1, (panelY + panelH - rowY - 92) / rowH);
        scroll = Math.max(0, Math.min(scroll, Math.max(0, modules.size() - capacity)));
        if (modules.isEmpty()) {
            context.drawText(client.textRenderer, "No modules found. Try a different search.",
                    contentX + 4, rowY + 8, 0xFF9BA8B8, false);
        } else {
            for (int i = 0; i < Math.min(capacity, modules.size() - scroll); i++) {
                Module module = modules.get(i + scroll);
                int y = rowY + i * rowH;
                boolean hovered = !flat && mouseX >= contentX && mouseX <= contentX + contentW
                        && mouseY >= y && mouseY <= y + 42;
                if (!flat) {
                    context.fill(contentX, y, contentX + contentW, y + 42, hovered ? 0xCC131E2A : 0x99101822);
                } else if (module.enabled()) {
                    context.fill(contentX, y, contentX + 2, y + 42, theme.primary());
                }
                int switchColor = module.enabled() ? theme.primary() : 0xFF485462;
                if (!flat) context.fill(contentX + 8, y + 11, contentX + 26, y + 30, withAlpha(switchColor, 210));
                context.drawText(client.textRenderer, module.enabled() ? "ON" : "OFF",
                        contentX + (flat ? 8 : 11), y + 16, switchColor, false);
                context.drawText(client.textRenderer, module.name(), contentX + 36, y + 6,
                        module.enabled() ? theme.primary() : 0xFFE3E9F0, false);
                context.drawText(client.textRenderer, module.description(), contentX + 36, y + 22, 0xFF91A0B0, false);
                String status = switch (module.status()) {
                    case LIVE -> "LIVE";
                    case TEST -> "TEST";
                    case PLANNED -> "PLANNED";
                };
                context.drawText(client.textRenderer, status, contentX + contentW - 56, y + 7,
                        module.status() == Module.Status.LIVE ? 0xFF80FF74 :
                                module.status() == Module.Status.TEST ? 0xFFFFB02E : 0xFF82909F, false);
                if (!module.settings().isEmpty()) {
                    Setting setting = module.settings().get(0);
                    int cx = contentX + contentW - 130;
                    context.drawText(client.textRenderer, setting.label(), cx, y + 21, 0xFF8492A1, false);
                    if (!flat) {
                        context.fill(cx + 70, y + 20, cx + 88, y + 36, 0xFF202B37);
                        context.fill(cx + 108, y + 20, cx + 126, y + 36, 0xFF202B37);
                    }
                    context.drawText(client.textRenderer, "-", cx + 76, y + 24, theme.primary(), false);
                    context.drawText(client.textRenderer, "+", cx + 114, y + 24, theme.primary(), false);
                    context.drawText(client.textRenderer, setting.display(), cx + 90, y + 24, 0xFFE7EDF5, false);
                }
            }
            if (modules.size() > capacity) {
                context.drawText(client.textRenderer, (scroll + 1) + "-" + Math.min(modules.size(), scroll + capacity)
                                + " of " + modules.size() + "  ·  scroll to browse",
                        contentX, rowY + capacity * rowH + 2, 0xFF8694A3, false);
            }
        }
        }

        int footerY = panelY + panelH - 52;
        int bx = contentX;
        bx = button(context, client, bx, footerY, 150, "THEME  " + theme.label(), theme, mouseX, mouseY, flat, 0);
        bx = button(context, client, bx, footerY, 90, "SCALE  " + String.format(Locale.ROOT, "%.2f", Config.guiScale), theme, mouseX, mouseY, flat, 1);
        bx = button(context, client, bx, footerY, 98, "OPACITY  " + Config.opacity, theme, mouseX, mouseY, flat, 2);
        bx = button(context, client, bx, footerY, 76, Config.arraylist ? "LIST  ON" : "LIST  OFF", theme, mouseX, mouseY, flat, 3);
        bx = button(context, client, bx, footerY, 76, Config.showInfo ? "INFO  ON" : "INFO  OFF", theme, mouseX, mouseY, flat, 4);
        bx = button(context, client, bx, footerY, 96, Config.lowEnd ? "LOW END  ON" : "LOW END  OFF", theme, mouseX, mouseY, flat, 5);
        bx = button(context, client, bx, footerY, 106, "HUD EDITOR", theme, mouseX, mouseY, flat, 6);
        button(context, client, panelX + panelW - 92, footerY, 80, "SAVE", theme, mouseX, mouseY, flat, 7);
        context.drawText(client.textRenderer, "RIGHT CLICK A MODULE FOR SETTINGS  ·  saves to config/superz-0.1.json",
                contentX, panelY + panelH - 18, 0xFF718092, false);
        context.getMatrices().popMatrix();
        super.render(context, mouseX, mouseY, delta);
    }

    /** The full GUI is rendered in a virtual space of window / scale pixels. */
    private static float scale() {
        return (float) Config.guiScale;
    }

    private int button(DrawContext context, MinecraftClient client, int x, int y, int w, String label,
                       Theme theme, int mouseX, int mouseY, boolean flat, int index) {
        boolean hover = !flat && mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + 24;
        if (!flat) {
            context.fill(x, y, x + w, y + 24, hover ? withAlpha(theme.primary(), 66) : 0xAA101923);
        } else {
            context.fill(x, y + 22, x + w, y + 24, theme.secondary());
        }
        context.drawText(client.textRenderer, label, x + 7, y + 7, hover ? theme.primary() : 0xFFD5DDE7, false);
        return x + w + 6;
    }

    private static final int[] ACCENTS = {
            0xFFFF5242, 0xFFFFB02E, 0xFF59D6FF, 0xFF80FF74, 0xFFD5A4FF, 0xFFFFFFFF
    };
    private static final int[] PANELS = {
            0xFF0B0D12, 0xFF10151D, 0xFF15100A, 0xFF07121D, 0xFF130B1E
    };

    private void renderThemes(DrawContext context, MinecraftClient client, int x, int y,
                              int width, int mouseX, int mouseY) {
        Theme theme = Config.theme;
        int sy = y;
        context.drawText(client.textRenderer, "GUI STYLE", x, sy, theme.primary(), false);
        sy += 16;
        int bx = x;
        bx = themeButton(context, client, bx, sy, 118, "SUPERZ",
                Config.guiStyle == GuiStyle.SUPERZ, mouseX, mouseY);
        themeButton(context, client, bx, sy, 118, "HACK",
                Config.guiStyle == GuiStyle.HACK, mouseX, mouseY);
        sy += 34;

        bx = x;
        themeButton(context, client, bx, sy, 240, "COLOR  " + theme.label(),
                false, mouseX, mouseY);
        sy += 34;

        context.drawText(client.textRenderer, "HACK / MIO CUSTOMIZATION", x, sy, theme.primary(), false);
        sy += 18;
        bx = x;
        bx = themeButton(context, client, bx, sy, 126, "ACCENT", false, mouseX, mouseY);
        bx = themeButton(context, client, bx, sy, 126, "PANEL", false, mouseX, mouseY);
        themeButton(context, client, bx, sy, 126, "OPACITY  " + Config.hackOpacity,
                false, mouseX, mouseY);
        sy += 32;

        bx = x;
        bx = themeButton(context, client, bx, sy, 126, "ROW  " + Config.hackRowHeight,
                false, mouseX, mouseY);
        bx = themeButton(context, client, bx, sy, 126, "SIDEBAR  " + Config.hackSidebarWidth,
                false, mouseX, mouseY);
        themeButton(context, client, bx, sy, 126,
                "COMPACT  " + (Config.hackCompact ? "ON" : "OFF"), false, mouseX, mouseY);
        sy += 32;

        bx = x;
        bx = themeButton(context, client, bx, sy, 170,
                "CATEGORY FX  " + (Config.hackCategoryColors ? "ON" : "OFF"), false, mouseX, mouseY);
        themeButton(context, client, bx, sy, 130, "RESET HACK", false, mouseX, mouseY);
        sy += 32;

        String title = titleFocused ? "> " + Config.hackTitle + "_" : "TITLE  " + Config.hackTitle;
        themeButton(context, client, x, sy, Math.min(width, 280), title, titleFocused, mouseX, mouseY);
    }

    private int themeButton(DrawContext context, MinecraftClient client, int x, int y, int w,
                            String label, boolean selected, int mouseX, int mouseY) {
        Theme theme = Config.theme;
        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + 24;
        context.fill(x, y, x + w, y + 24,
                selected ? withAlpha(theme.primary(), 90) : (hover ? 0xCC1B2733 : 0xAA101923));
        context.fill(x, y + 22, x + w, y + 24, selected ? theme.primary() : theme.secondary());
        context.drawText(client.textRenderer, label, x + 7, y + 7,
                selected ? theme.primary() : 0xFFD5DDE7, false);
        return x + w + 8;
    }

    private boolean clickThemes(double mx, double my, int x, int y) {
        int sy = y;
        sy += 16;
        int bx = x;
        if (inside(mx, my, bx, sy, 118, 24)) {
            Config.guiStyle = GuiStyle.SUPERZ;
            Config.save();
            return true;
        }
        bx += 126;
        if (inside(mx, my, bx, sy, 118, 24)) {
            Config.guiStyle = GuiStyle.HACK;
            Config.save();
            MinecraftClient.getInstance().setScreen(new HackClickGuiScreen());
            return true;
        }
        sy += 34;
        if (inside(mx, my, x, sy, 240, 24)) {
            Config.cycleTheme();
            Config.save();
            return true;
        }
        sy += 34 + 18;
        bx = x;
        if (inside(mx, my, bx, sy, 126, 24)) {
            cycleAccent();
            Config.save();
            return true;
        }
        bx += 134;
        if (inside(mx, my, bx, sy, 126, 24)) {
            Config.hackPanel = PANELS[(indexOf(PANELS, Config.hackPanel) + 1) % PANELS.length];
            Config.save();
            return true;
        }
        bx += 134;
        if (inside(mx, my, bx, sy, 126, 24)) {
            Config.hackOpacity = Config.hackOpacity >= 255 ? 144 : Math.min(255, Config.hackOpacity + 24);
            Config.save();
            return true;
        }
        sy += 32;
        bx = x;
        if (inside(mx, my, bx, sy, 126, 24)) {
            Config.hackRowHeight = Config.hackRowHeight >= 38 ? 18 : Config.hackRowHeight + 4;
            Config.save();
            return true;
        }
        bx += 134;
        if (inside(mx, my, bx, sy, 126, 24)) {
            Config.hackSidebarWidth = Config.hackSidebarWidth >= 180 ? 90 : Config.hackSidebarWidth + 30;
            Config.save();
            return true;
        }
        bx += 134;
        if (inside(mx, my, bx, sy, 126, 24)) {
            Config.hackCompact = !Config.hackCompact;
            Config.save();
            return true;
        }
        sy += 32;
        bx = x;
        if (inside(mx, my, bx, sy, 170, 24)) {
            Config.hackCategoryColors = !Config.hackCategoryColors;
            Config.save();
            return true;
        }
        bx += 178;
        if (inside(mx, my, bx, sy, 130, 24)) {
            resetHack();
            Config.save();
            return true;
        }
        sy += 32;
        if (inside(mx, my, x, sy, 280, 24)) {
            titleFocused = true;
            return true;
        }
        titleFocused = false;
        return false;
    }

    private static void cycleAccent() {
        Config.hackAccent = ACCENTS[(indexOf(ACCENTS, Config.hackAccent) + 1) % ACCENTS.length];
    }

    private static int indexOf(int[] values, int value) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == value) return i;
        }
        return 0;
    }

    private static void resetHack() {
        Config.hackAccent = 0xFFFF5242;
        Config.hackPanel = 0xFF0B0D12;
        Config.hackOpacity = 226;
        Config.hackRowHeight = 26;
        Config.hackSidebarWidth = 132;
        Config.hackCompact = true;
        Config.hackTitle = "SUPERZ HACK";
        Config.hackCategoryColors = true;
    }

    private List<Module> filtered() {
        int revision = SuperZ.MODULES.revision();
        if (filterRevision == revision && filterCategory == category && filterSearch.equals(search)) {
            return visible;
        }
        String needle = search.toLowerCase(Locale.ROOT).trim();
        List<Module> result = new ArrayList<>();
        for (Module module : SuperZ.MODULES.all()) {
            if (module.category() != category) continue;
            if (!needle.isEmpty()
                    && !module.name().toLowerCase(Locale.ROOT).contains(needle)
                    && !module.description().toLowerCase(Locale.ROOT).contains(needle)) continue;
            result.add(module);
        }
        visible = result;
        filterRevision = revision;
        filterCategory = category;
        filterSearch = search;
        return visible;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        MinecraftClient client = MinecraftClient.getInstance();
        float scale = scale();
        double mx = click.x() / scale;
        double my = click.y() / scale;
        int tabX = panelX + 22;
        for (Category item : Category.values()) {
            int tabW = client.textRenderer.getWidth(item.title()) + 18;
            if (inside(mx, my, tabX, panelY + 52, tabW, 22)) {
                category = item;
                scroll = 0;
                themesTab = false;
                searchFocused = false;
                return true;
            }
            tabX += tabW + 6;
        }
        int themesW = client.textRenderer.getWidth("Themes") + 18;
        if (inside(mx, my, tabX, panelY + 52, themesW, 22)) {
            themesTab = true;
            searchFocused = false;
            titleFocused = false;
            return true;
        }

        int contentX = panelX + 22;
        int contentY = panelY + 92;
        int contentW = panelW - 44;
        if (themesTab) {
            return clickThemes(mx, my, contentX, contentY + 34);
        }
        if (inside(mx, my, contentX, contentY, contentW, 26)) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;
        int rowY = contentY + 34;
        int rowH = 46;
        int capacity = Math.max(1, (panelY + panelH - rowY - 92) / rowH);
        List<Module> modules = filtered();
        for (int i = 0; i < Math.min(capacity, modules.size() - scroll); i++) {
            Module module = modules.get(i + scroll);
            int y = rowY + i * rowH;
            if (!inside(mx, my, contentX, y, contentW, 42)) continue;
            if (click.button() == 1) {
                client.setScreen(new ModuleSettingsScreen(module, this));
                return true;
            }
            if (!module.settings().isEmpty()) {
                Setting setting = module.settings().get(0);
                int cx = contentX + contentW - 130;
                if (inside(mx, my, cx + 70, y + 20, 18, 16)) setting.adjust(-1);
                else if (inside(mx, my, cx + 108, y + 20, 18, 16)) setting.adjust(1);
                else module.toggle();
            } else {
                module.toggle();
            }
            Config.save();
            return true;
        }

        int footerY = panelY + panelH - 52;
        int bx = contentX;
        if (inside(mx, my, bx, footerY, 150, 24)) Config.cycleTheme();
        bx += 156;
        if (inside(mx, my, bx, footerY, 90, 24)) { Config.cycleGuiScale(); Config.save(); }
        bx += 96;
        if (inside(mx, my, bx, footerY, 98, 24)) Config.opacity = Config.opacity >= 255 ? 144 : Math.min(255, Config.opacity + 24);
        bx += 104;
        if (inside(mx, my, bx, footerY, 76, 24)) Config.arraylist = !Config.arraylist;
        bx += 82;
        if (inside(mx, my, bx, footerY, 76, 24)) Config.showInfo = !Config.showInfo;
        bx += 82;
        if (inside(mx, my, bx, footerY, 96, 24)) Config.setLowEnd(!Config.lowEnd);
        bx += 102;
        if (inside(mx, my, bx, footerY, 106, 24)) {
            client.setScreen(new HudEditorScreen(this));
            Config.save();
            return true;
        }
        if (inside(mx, my, panelX + panelW - 92, footerY, 80, 24)) {
            Config.save();
            SuperZ.NOTIFICATIONS.add("Config saved", Config.theme.primary());
            return true;
        }
        if (mx >= contentX && mx <= contentX + contentW && my >= footerY && my <= footerY + 24) {
            Config.save();
            return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (titleFocused) {
            if (input.codepoint() == 259) {
                if (!Config.hackTitle.isEmpty()) {
                    Config.hackTitle = Config.hackTitle.substring(0, Config.hackTitle.length() - 1);
                }
                return true;
            }
            if (input.isValidChar() && Config.hackTitle.length() < 24) {
                Config.hackTitle += input.asString();
                return true;
            }
            return true;
        }
        if (!searchFocused) return super.charTyped(input);
        if (input.isValidChar()) {
            String text = input.asString();
            if (text.matches("[a-zA-Z0-9 _\\-]")) {
                search += text;
                scroll = 0;
                return true;
            }
        }
        return super.charTyped(input);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (titleFocused && key == 259) {
            if (!Config.hackTitle.isEmpty()) {
                Config.hackTitle = Config.hackTitle.substring(0, Config.hackTitle.length() - 1);
            }
            return true;
        }
        if (searchFocused && key == 259) {
            if (!search.isEmpty()) search = search.substring(0, search.length() - 1);
            return true;
        }
        if (key == 256) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void close() {
        Config.save();
        MinecraftClient.getInstance().setScreen(null);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static boolean inside(double x, double y, int left, int top, int w, int h) {
        return x >= left && x <= left + w && y >= top && y <= top + h;
    }

    private static int withAlpha(int rgb, int alpha) {
        return ((Math.max(0, Math.min(255, alpha)) & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }

    private static int blend(int first, int second, float amount) {
        int r = (int) (((first >> 16 & 255) * (1 - amount)) + ((second >> 16 & 255) * amount));
        int g = (int) (((first >> 8 & 255) * (1 - amount)) + ((second >> 8 & 255) * amount));
        int b = (int) (((first & 255) * (1 - amount)) + ((second & 255) * amount));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
