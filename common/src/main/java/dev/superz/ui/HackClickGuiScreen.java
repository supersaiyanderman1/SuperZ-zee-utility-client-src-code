package dev.superz.ui;

import dev.superz.SuperZ;
import dev.superz.config.Config;
import dev.superz.core.Category;
import dev.superz.core.Module;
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

/** Mio-client inspired "Hack" ClickGUI: dense sidebar layout, fully customizable. */
public final class HackClickGuiScreen extends Screen {
    private static final int[] ACCENTS = {
            0xFFFF5242, 0xFFFFB02E, 0xFF59D6FF, 0xFF80FF74, 0xFFD5A4FF, 0xFFFFFFFF
    };
    private static final int[] PANELS = {
            0xFF0B0D12, 0xFF10151D, 0xFF15100A, 0xFF07121D, 0xFF130B1E
    };

    private int selected = 0; // 0..4 categories, 5 = themes
    private String search = "";
    private boolean searchFocused;
    private int scroll;
    private int panelX, panelY, panelW, panelH, sidebarW, contentX, contentY, contentW;
    private List<Module> visible = List.of();
    private int filterRevision = -1;
    private int filterSelected = -1;
    private String filterSearch = "";

    public HackClickGuiScreen() {
        super(Text.literal("SuperZ Hack GUI"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        int accent = Config.hackAccent;
        int panel = withAlpha(Config.hackPanel, Config.hackOpacity);
        context.fill(0, 0, width, height, 0xD405070B);

        // Render in virtual space so SCALE changes the whole layout and text size.
        float scale = scale();
        int virtualW = Math.max(320, (int) Math.ceil(width / scale));
        int virtualH = Math.max(240, (int) Math.ceil(height / scale));
        mouseX = (int) (mouseX / scale);
        mouseY = (int) (mouseY / scale);
        context.getMatrices().pushMatrix();
        context.getMatrices().scale(scale, scale);
        panelX = 10;
        panelY = 10;
        panelW = virtualW - 20;
        panelH = virtualH - 20;
        sidebarW = Math.min(Config.hackSidebarWidth, panelW / 3);
        contentX = panelX + sidebarW + 10;
        contentY = panelY + 70;
        contentW = panelW - sidebarW - 20;

        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, panel);
        context.fill(panelX, panelY, panelX + panelW, panelY + 2, accent);
        context.drawText(client.textRenderer, Config.hackTitle, panelX + 10, panelY + 10, accent, false);
        context.drawText(client.textRenderer, "HACK GUI  /  MIO STYLE  /  0.1",
                panelX + 10, panelY + 24, 0xFF8E9BAB, false);
        context.drawText(client.textRenderer, "RIGHT SHIFT TO CLOSE  ·  ESC",
                panelX + panelW - 186, panelY + 16, 0xFF8E9BAB, false);

        context.fill(panelX + 8, panelY + 42, panelX + panelW - 8, panelY + 64, 0xAA0A1018);
        String label = searchFocused ? "> " + search + "_" : "SEARCH  " + (search.isEmpty() ? "modules" : search);
        context.drawText(client.textRenderer, label, panelX + 16, panelY + 49,
                searchFocused ? accent : 0xFF8E9BAB, false);

        int sidebarY = contentY;
        Category[] categories = Category.values();
        for (int i = 0; i <= categories.length; i++) {
            String text = i == categories.length ? "Themes" : categories[i].title();
            int color = i == categories.length ? accent : (Config.hackCategoryColors ? categories[i].color() : accent);
            boolean active = selected == i;
            context.fill(panelX + 8, sidebarY, panelX + sidebarW, sidebarY + 24,
                    active ? withAlpha(color, 80) : 0xAA10161F);
            if (active) context.fill(panelX + 8, sidebarY, panelX + 11, sidebarY + 24, color);
            context.drawText(client.textRenderer, text, panelX + 16, sidebarY + 7,
                    active ? color : 0xFFD1D9E3, false);
            sidebarY += 28;
        }

        if (selected == categories.length) {
            renderThemeControls(context, client, mouseX, mouseY);
        } else {
            renderModules(context, client, categories[selected].title(), mouseX, mouseY);
        }

        int footerY = panelY + panelH - 34;
        context.fill(panelX + 8, footerY, panelX + panelW - 8, footerY + 24, 0xAA10161F);
        footerButton(context, client, panelX + 16, footerY, 110, "STYLE  HACK", accent, mouseX, mouseY);
        footerButton(context, client, panelX + 134, footerY, 110,
                "SCALE  " + String.format(Locale.ROOT, "%.2f", Config.guiScale), accent, mouseX, mouseY);
        footerButton(context, client, panelX + 252, footerY, 130, "OPACITY  " + Config.hackOpacity, accent, mouseX, mouseY);
        footerButton(context, client, panelX + panelW - 106, footerY, 90, "SAVE", accent, mouseX, mouseY);
        context.getMatrices().popMatrix();
        super.render(context, mouseX, mouseY, delta);
    }

    private static float scale() {
        return (float) Config.guiScale;
    }

    private void renderModules(DrawContext context, MinecraftClient client, String title,
                               int mouseX, int mouseY) {
        int accent = Config.hackAccent;
        List<Module> modules = filtered();
        int rowH = Config.hackRowHeight;
        int capacity = Math.max(1, (panelH - 130) / rowH);
        scroll = Math.max(0, Math.min(scroll, Math.max(0, modules.size() - capacity)));
        context.drawText(client.textRenderer, title.toUpperCase(Locale.ROOT) + "  " + modules.size(),
                contentX, contentY - 14, 0xFF82909F, false);
        for (int i = 0; i < Math.min(capacity, modules.size() - scroll); i++) {
            Module module = modules.get(i + scroll);
            int y = contentY + i * rowH;
            boolean hover = mouseX >= contentX && mouseX <= contentX + contentW
                    && mouseY >= y && mouseY <= y + rowH - 2;
            context.fill(contentX, y, contentX + contentW, y + rowH - 2,
                    hover ? 0xCC131E2A : 0x99101822);
            if (module.enabled()) context.fill(contentX, y, contentX + 2, y + rowH - 2, accent);
            context.drawText(client.textRenderer, module.enabled() ? "ON" : "OFF",
                    contentX + 7, y + (rowH - 8) / 2, module.enabled() ? accent : 0xFF74818F, false);
            context.drawText(client.textRenderer, module.name(), contentX + 40, y + 4,
                    module.enabled() ? accent : 0xFFE3E9F0, false);
            if (!Config.hackCompact) {
                context.drawText(client.textRenderer, module.description(), contentX + 40,
                        y + Math.min(rowH - 12, 14), 0xFF91A0B0, false);
            }
            String status = switch (module.status()) {
                case LIVE -> "LIVE";
                case TEST -> "TEST";
                case PLANNED -> "PLANNED";
            };
            context.drawText(client.textRenderer, status, contentX + contentW - 52, y + 4,
                    module.status() == Module.Status.LIVE ? 0xFF80FF74 :
                            module.status() == Module.Status.TEST ? 0xFFFFB02E : 0xFF82909F, false);
            if (!module.settings().isEmpty()) {
                dev.superz.core.Setting setting = module.settings().get(0);
                int cx = contentX + contentW - 150;
                context.drawText(client.textRenderer, setting.display(), cx + 28, y + 4, 0xFFE7EDF5, false);
                context.drawText(client.textRenderer, "-", cx + 8, y + 4, accent, false);
                context.drawText(client.textRenderer, "+", cx + 120, y + 4, accent, false);
            }
        }
    }

    private void renderThemeControls(DrawContext context, MinecraftClient client, int mouseX, int mouseY) {
        int accent = Config.hackAccent;
        int sy = contentY;
        row(context, client, sy, "TITLE       " + Config.hackTitle, accent);
        sy += 30;
        row(context, client, sy, "ACCENT      " + hex(Config.hackAccent), accent);
        sy += 30;
        row(context, client, sy, "PANEL       " + hex(Config.hackPanel), accent);
        sy += 30;
        row(context, client, sy, "OPACITY     " + Config.hackOpacity, accent);
        sy += 30;
        row(context, client, sy, "ROW HEIGHT  " + Config.hackRowHeight, accent);
        sy += 30;
        row(context, client, sy, "SIDEBAR     " + Config.hackSidebarWidth, accent);
        sy += 30;
        row(context, client, sy, "COMPACT     " + (Config.hackCompact ? "ON" : "OFF"), accent);
        sy += 30;
        row(context, client, sy, "CATEGORY FX " + (Config.hackCategoryColors ? "ON" : "OFF"), accent);
        sy += 30;
        row(context, client, sy, "RESET       defaults", accent);
        sy += 30;
        row(context, client, sy, "OPEN SZ THEMES TAB", accent);
    }

    private void row(DrawContext context, MinecraftClient client, int y, String label, int accent) {
        boolean hover = false; // handled by click bounds
        context.fill(contentX, y, contentX + contentW, y + 24, hover ? 0xCC131E2A : 0x99101822);
        context.fill(contentX, y, contentX + 2, y + 24, accent);
        context.drawText(client.textRenderer, label, contentX + 10, y + 7, 0xFFE3E9F0, false);
    }

    private void footerButton(DrawContext context, MinecraftClient client, int x, int y, int w,
                              String label, int accent, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + 24;
        context.fill(x, y, x + w, y + 24, hover ? withAlpha(accent, 70) : 0xAA10161F);
        context.drawText(client.textRenderer, label, x + 8, y + 7,
                hover ? accent : 0xFFD5DDE7, false);
    }

    private List<Module> filtered() {
        int revision = SuperZ.MODULES.revision();
        if (filterRevision == revision && filterSelected == selected && filterSearch.equals(search)) {
            return visible;
        }
        Category[] categories = Category.values();
        Category category = categories[Math.min(selected, categories.length - 1)];
        String needle = search.toLowerCase(Locale.ROOT).trim();
        List<Module> result = new ArrayList<>();
        for (Module module : SuperZ.MODULES.in(category)) {
            if (!needle.isEmpty()
                    && !module.name().toLowerCase(Locale.ROOT).contains(needle)
                    && !module.description().toLowerCase(Locale.ROOT).contains(needle)) continue;
            result.add(module);
        }
        visible = result;
        filterRevision = revision;
        filterSelected = selected;
        filterSearch = search;
        return visible;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        float scale = scale();
        double mx = click.x() / scale;
        double my = click.y() / scale;
        Category[] categories = Category.values();
        int sidebarY = contentY;
        for (int i = 0; i <= categories.length; i++) {
            if (inside(mx, my, panelX + 8, sidebarY, sidebarW - 8, 24)) {
                selected = i;
                scroll = 0;
                return true;
            }
            sidebarY += 28;
        }
        if (inside(mx, my, panelX + 8, panelY + 42, panelW - 16, 22)) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;

        if (selected == categories.length) {
            return clickThemeControls(mx, my);
        }

        List<Module> modules = filtered();
        int rowH = Config.hackRowHeight;
        int capacity = Math.max(1, (panelH - 130) / rowH);
        for (int i = 0; i < Math.min(capacity, modules.size() - scroll); i++) {
            Module module = modules.get(i + scroll);
            int y = contentY + i * rowH;
            if (!inside(mx, my, contentX, y, contentW, rowH - 2)) continue;
            if (click.button() == 1) {
                MinecraftClient.getInstance().setScreen(new ModuleSettingsScreen(module, this));
                return true;
            }
            if (!module.settings().isEmpty()) {
                dev.superz.core.Setting setting = module.settings().get(0);
                int cx = contentX + contentW - 150;
                if (inside(mx, my, cx, y, 20, rowH - 2)) setting.adjust(-1);
                else if (inside(mx, my, cx + 112, y, 20, rowH - 2)) setting.adjust(1);
                else module.toggle();
            } else {
                module.toggle();
            }
            Config.save();
            return true;
        }

        int footerY = panelY + panelH - 34;
        if (inside(mx, my, panelX + 16, footerY, 110, 24)) {
            Config.guiStyle = GuiStyle.SUPERZ;
            MinecraftClient.getInstance().setScreen(new ClickGuiScreen());
            Config.save();
            return true;
        }
        if (inside(mx, my, panelX + 134, footerY, 110, 24)) {
            Config.cycleGuiScale();
            Config.save();
            return true;
        }
        if (inside(mx, my, panelX + 252, footerY, 130, 24)) {
            Config.hackOpacity = Config.hackOpacity >= 255 ? 144 : Math.min(255, Config.hackOpacity + 24);
            Config.save();
            return true;
        }
        if (inside(mx, my, panelX + panelW - 106, footerY, 90, 24)) {
            Config.save();
            return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    private boolean clickThemeControls(double mx, double my) {
        int sy = contentY;
        if (rowClick(mx, my, sy)) {
            searchFocused = true;
            return true;
        }
        sy += 30;
        if (rowClick(mx, my, sy)) {
            Config.hackAccent = ACCENTS[(indexOf(ACCENTS, Config.hackAccent) + 1) % ACCENTS.length];
            Config.save();
            return true;
        }
        sy += 30;
        if (rowClick(mx, my, sy)) {
            Config.hackPanel = PANELS[(indexOf(PANELS, Config.hackPanel) + 1) % PANELS.length];
            Config.save();
            return true;
        }
        sy += 30;
        if (rowClick(mx, my, sy)) {
            Config.hackOpacity = Config.hackOpacity >= 255 ? 144 : Math.min(255, Config.hackOpacity + 24);
            Config.save();
            return true;
        }
        sy += 30;
        if (rowClick(mx, my, sy)) {
            Config.hackRowHeight = Config.hackRowHeight >= 38 ? 18 : Config.hackRowHeight + 4;
            Config.save();
            return true;
        }
        sy += 30;
        if (rowClick(mx, my, sy)) {
            Config.hackSidebarWidth = Config.hackSidebarWidth >= 180 ? 90 : Config.hackSidebarWidth + 30;
            Config.save();
            return true;
        }
        sy += 30;
        if (rowClick(mx, my, sy)) {
            Config.hackCompact = !Config.hackCompact;
            Config.save();
            return true;
        }
        sy += 30;
        if (rowClick(mx, my, sy)) {
            Config.hackCategoryColors = !Config.hackCategoryColors;
            Config.save();
            return true;
        }
        sy += 30;
        if (rowClick(mx, my, sy)) {
            Config.hackAccent = 0xFFFF5242;
            Config.hackPanel = 0xFF0B0D12;
            Config.hackOpacity = 226;
            Config.hackRowHeight = 26;
            Config.hackSidebarWidth = 132;
            Config.hackCompact = true;
            Config.hackTitle = "SUPERZ HACK";
            Config.hackCategoryColors = true;
            Config.save();
            return true;
        }
        sy += 30;
        if (rowClick(mx, my, sy)) {
            Config.save();
            ClickGuiScreen.openThemes();
            MinecraftClient.getInstance().setScreen(new ClickGuiScreen());
            return true;
        }
        return false;
    }

    private boolean rowClick(double mx, double my, int y) {
        return inside(mx, my, contentX, y, contentW, 24);
    }

    private static int indexOf(int[] values, int value) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == value) return i;
        }
        return 0;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (!searchFocused) return super.charTyped(input);
        if (input.isValidChar() && input.asString().matches("[a-zA-Z0-9 _\\-]")) {
            search += input.asString();
            scroll = 0;
            return true;
        }
        return super.charTyped(input);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (searchFocused && key == 259) {
            if (!search.isEmpty()) search = search.substring(0, search.length() - 1);
            return true;
        }
        if (key == 256) {
            Config.save();
            MinecraftClient.getInstance().setScreen(null);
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

    private static String hex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0x00FFFFFF);
    }
}
