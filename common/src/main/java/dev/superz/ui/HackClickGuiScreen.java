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
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Column-based ClickGUI modelled on Meteor/Mio: one category per column, dense module lists. */
public final class HackClickGuiScreen extends Screen {
    private static final Category[] ORDER = {
            Category.COMBAT, Category.PLAYER, Category.MOVEMENT,
            Category.RENDER, Category.WORLD, Category.MISC
    };
    private static final int HEADER_H = 24;
    private static final int[] ACCENTS = {
            0xFFFF5242, 0xFFFFB02E, 0xFF59D6FF, 0xFF80FF74, 0xFFD5A4FF, 0xFFFFFFFF
    };
    private static final int[] PANELS = {
            0xFF0B0D12, 0xFF10151D, 0xFF15100A, 0xFF07121D, 0xFF130B1E
    };

    private String search = "";
    private boolean searchFocused;
    private boolean themesOpen;
    private int themeTextEditing;
    private int scroll;
    private int colW;
    private int rowH;
    private int capacity;
    private int listY;
    private final List<Module>[] columns = new List[ORDER.length];
    private int filterRevision = -1;
    private String filterSearch = "";

    public HackClickGuiScreen() {
        super(Text.literal("SuperZ Hack GUI"));
        refresh();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        int accent = Config.hackAccent;
        context.fill(0, 0, width, height, 0xA404060B);

        refresh();
        colW = width / (ORDER.length + 1);
        rowH = Math.max(18, Math.min(28, Config.hackRowHeight));
        listY = HEADER_H + 58;
        capacity = Math.max(1, (height - listY - 44) / rowH);
        scroll = Math.max(0, Math.min(scroll, Math.max(0, capacity - 1)));

        for (int i = 0; i < ORDER.length; i++) {
            int x = i * colW;
            context.fill(x, 0, x + colW, height, withAlpha(Config.hackPanel, Math.max(120, Config.hackOpacity)));
            context.fill(x, 0, x + colW, HEADER_H, accent);
            context.fill(x, HEADER_H, x + colW, HEADER_H + 2, 0xFF1A1F27);
            String title = ORDER[i].title();
            GuiText.drawFitted(context, client.textRenderer, title, x + 6, 7, colW - 26, 0xFFFFFFFF);
            GuiText.draw(context, client.textRenderer, "▼", x + colW - 14, 7, 0xFFFFFFFF, false);
            renderColumn(context, client, i, x, mouseX, mouseY);
        }

        int searchX = ORDER.length * colW;
        context.fill(searchX, 0, width, height, withAlpha(Config.hackPanel, Math.max(120, Config.hackOpacity)));
        context.fill(searchX, 0, width, HEADER_H, accent);
        GuiText.drawFitted(context, client.textRenderer, Config.hackHeaderText,
                searchX + 6, 7, width - searchX - 26, 0xFFFFFFFF);
        GuiText.draw(context, client.textRenderer, "▼", width - 14, 7, 0xFFFFFFFF, false);
        context.fill(searchX + 8, HEADER_H + 8, width - 8, HEADER_H + 30, 0xFF141A22);
        String label = searchFocused ? "> " + search + "_" : (search.isEmpty() ? "search modules" : search);
        GuiText.draw(context, client.textRenderer, label, searchX + 14, HEADER_H + 15,
                searchFocused ? accent : 0xFF8493A3, false);

        int footerY = height - 38;
        context.fill(0, footerY, width, height, 0xE5080B11);
        footerButton(context, client, 8, footerY + 6, 110, "STYLE  HACK", accent, mouseX, mouseY);
        footerButton(context, client, 126, footerY + 6, 110,
                "ROW  " + Config.hackRowHeight, accent, mouseX, mouseY);
        footerButton(context, client, 244, footerY + 6, 90,
                themesOpen ? "CLOSE THEMES" : "THEMES", accent, mouseX, mouseY);
        footerButton(context, client, width - 98, footerY + 6, 90, "SAVE", accent, mouseX, mouseY);

        if (themesOpen) renderThemes(context, client, mouseX, mouseY);
        super.render(context, mouseX, mouseY, delta);
    }

    private void renderColumn(DrawContext context, MinecraftClient client, int index, int x,
                              int mouseX, int mouseY) {
        List<Module> modules = columns[index];
        for (int i = 0; i < Math.min(capacity, modules.size()); i++) {
            Module module = modules.get(i);
            int y = listY + i * rowH;
            boolean hover = mouseX >= x && mouseX < x + colW && mouseY >= y && mouseY < y + rowH - 2;
            boolean active = module.enabled();
            if (hover || active) {
                context.fill(x + 2, y, x + colW - 2, y + rowH - 2, hover ? 0x5527303C : (active ? 0x331A2029 : 0x00000000));
                context.fill(x + 2, y, x + 4, y + rowH - 2, active ? Config.hackAccent : 0x668B96A3);
            }
            String name = module.displayName();
            int nameW = Math.min(colW - 14, client.textRenderer.getWidth(name));
            GuiText.drawFitted(context, client.textRenderer, name,
                    x + (colW - nameW) / 2, y + (rowH - 8) / 2, colW - 14,
                    active ? Config.hackAccent : (hover ? 0xFFFFFFFF : 0xFFE1E6ED));
        }
    }

    private void renderThemes(DrawContext context, MinecraftClient client, int mouseX, int mouseY) {
        int w = Math.min(width - 40, 460);
        int h = Math.min(height - 100, 400);
        int x = (width - w) / 2;
        int y = (height - h) / 2;
        context.fill(x, y, x + w, y + h, 0xF50C0F16);
        context.fill(x, y, x + w, y + 2, Config.hackAccent);
        String[] labels = {
                "TITLE       " + Config.hackTitle,
                "ACCENT      " + hex(Config.hackAccent),
                "PANEL       " + hex(Config.hackPanel),
                "OPACITY     " + Config.hackOpacity,
                "ROW HEIGHT  " + Config.hackRowHeight,
                "CATEGORY FX " + (Config.hackCategoryColors ? "ON" : "OFF"),
                "FONT        " + Config.fontMode,
                "HEADER TEXT " + Config.hackHeaderText,
                "FOOTER TEXT " + Config.hackFooterText,
                "RESET       defaults"
        };
        for (int i = 0; i < labels.length; i++) {
            int ry = y + 24 + i * 30;
            boolean hover = mouseX >= x + 10 && mouseX <= x + w - 10 && mouseY >= ry && mouseY <= ry + 24;
            context.fill(x + 10, ry, x + w - 10, ry + 24, hover ? 0xFF222B36 : 0xFF141A22);
            GuiText.draw(context, client.textRenderer, labels[i], x + 20, ry + 8, 0xFFE3E9F0, false);
        }
    }

    private void refresh() {
        int revision = SuperZ.MODULES.revision();
        if (filterRevision == revision && filterSearch.equals(search)) return;
        for (int i = 0; i < ORDER.length; i++) {
            List<Module> result = new ArrayList<>();
            String needle = search.toLowerCase(Locale.ROOT).trim();
            for (Module module : SuperZ.MODULES.in(ORDER[i])) {
                if (!needle.isEmpty() && !module.displayName().toLowerCase(Locale.ROOT).contains(needle)
                        && !module.description().toLowerCase(Locale.ROOT).contains(needle)) continue;
                result.add(module);
            }
            columns[i] = result;
        }
        filterRevision = revision;
        filterSearch = search;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mx = click.x();
        double my = click.y();
        if (themesOpen) {
            themeTextEditing = 0;
            int w = Math.min(width - 40, 460);
            int h = Math.min(height - 100, 400);
            int x = (width - w) / 2;
            int y = (height - h) / 2;
            for (int i = 0; i < 10; i++) {
                int ry = y + 24 + i * 30;
                if (mx < x + 10 || mx > x + w - 10 || my < ry || my > ry + 24) continue;
                switch (i) {
                    case 0 -> searchFocused = true;
                    case 1 -> Config.hackAccent = ACCENTS[(indexOf(ACCENTS, Config.hackAccent) + 1) % ACCENTS.length];
                    case 2 -> Config.hackPanel = PANELS[(indexOf(PANELS, Config.hackPanel) + 1) % PANELS.length];
                    case 3 -> Config.hackOpacity = Config.hackOpacity >= 255 ? 144 : Math.min(255, Config.hackOpacity + 24);
                    case 4 -> Config.hackRowHeight = Config.hackRowHeight >= 38 ? 18 : Config.hackRowHeight + 4;
                    case 5 -> Config.hackCategoryColors = !Config.hackCategoryColors;
                    case 6 -> GuiText.cycleFont();
                    case 7 -> themeTextEditing = 1;
                    case 8 -> themeTextEditing = 2;
                    case 9 -> {
                        Config.hackAccent = 0xFFFF5242;
                        Config.hackPanel = 0xFF0B0D12;
                        Config.hackOpacity = 226;
                        Config.hackRowHeight = 22;
                        Config.hackTitle = "SUPERZ HACK";
                        Config.hackCategoryColors = true;
                        Config.hackHeaderText = "SUPERZ HACK";
                        Config.hackFooterText = "RIGHT SHIFT TO CLOSE  ·  ESC";
                        Config.fontMode = "Default";
                    }
                }
                Config.save();
                return true;
            }
            if (my >= y && my <= y + h) return true;
        }

        int searchX = ORDER.length * colW;
        if (mx >= searchX + 8 && mx <= width - 8 && my >= HEADER_H + 8 && my <= HEADER_H + 30) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;

        if (my >= listY && my < height - 44) {
            int column = (int) (mx / colW);
            if (column >= 0 && column < ORDER.length) {
                int row = (int) ((my - listY) / rowH) + scroll;
                List<Module> modules = columns[column];
                if (row >= 0 && row < modules.size()) {
                    Module module = modules.get(row);
                    if (click.button() == 1) {
                        MinecraftClient.getInstance().setScreen(new ModuleSettingsScreen(module, this));
                    } else {
                        module.toggle();
                        Config.save();
                    }
                    return true;
                }
            }
        }

        int footerY = height - 38;
        if (my >= footerY + 6 && my <= footerY + 30) {
            if (mx >= 8 && mx <= 118) {
                Config.guiStyle = GuiStyle.SUPERZ;
                MinecraftClient.getInstance().setScreen(new ClickGuiScreen());
                Config.save();
                return true;
            }
            if (mx >= 126 && mx <= 236) {
                Config.hackRowHeight = Config.hackRowHeight >= 38 ? 18 : Config.hackRowHeight + 4;
                Config.save();
                return true;
            }
            if (mx >= 244 && mx <= 334) {
                themesOpen = !themesOpen;
                return true;
            }
            if (mx >= width - 98 && mx <= width - 8) {
                Config.save();
                return true;
            }
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll = Math.max(0, scroll - (int) Math.signum(vertical));
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (themeTextEditing != 0 && input.isValidChar()) {
            String value = input.asString();
            if (!value.matches("[\\x20-\\x7E]")) return super.charTyped(input);
            if (themeTextEditing == 1 && Config.hackHeaderText.length() < 40) {
                Config.hackHeaderText += value;
            } else if (themeTextEditing == 2 && Config.hackFooterText.length() < 64) {
                Config.hackFooterText += value;
            }
            Config.save();
            return true;
        }
        if (!searchFocused || !input.isValidChar()) return super.charTyped(input);
        String value = input.asString();
        if (value.matches("[a-zA-Z0-9 _\\-]") && search.length() < 48) {
            search += value;
            scroll = 0;
            return true;
        }
        return super.charTyped(input);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (themeTextEditing != 0 && key == GLFW.GLFW_KEY_BACKSPACE) {
            if (themeTextEditing == 1 && !Config.hackHeaderText.isEmpty()) {
                Config.hackHeaderText = Config.hackHeaderText.substring(0, Config.hackHeaderText.length() - 1);
            } else if (themeTextEditing == 2 && !Config.hackFooterText.isEmpty()) {
                Config.hackFooterText = Config.hackFooterText.substring(0, Config.hackFooterText.length() - 1);
            }
            Config.save();
            return true;
        }
        if (searchFocused && key == GLFW.GLFW_KEY_BACKSPACE) {
            if (!search.isEmpty()) search = search.substring(0, search.length() - 1);
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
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

    private static void footerButton(DrawContext context, MinecraftClient client, int x, int y, int w,
                                     String label, int accent, double mouseX, double mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + 24;
        context.fill(x, y, x + w, y + 24, hover ? withAlpha(accent, 80) : 0xFF141A22);
        GuiText.draw(context, client.textRenderer, label, x + 8, y + 8, hover ? accent : 0xFFE3E9F0, false);
    }

    private static int indexOf(int[] values, int value) {
        for (int i = 0; i < values.length; i++) if (values[i] == value) return i;
        return 0;
    }

    private static int withAlpha(int rgb, int alpha) {
        return ((Math.max(0, Math.min(255, alpha)) & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }

    private static String hex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0x00FFFFFF);
    }
}
