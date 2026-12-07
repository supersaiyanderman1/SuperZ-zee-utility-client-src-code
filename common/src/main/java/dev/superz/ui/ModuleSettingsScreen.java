package dev.superz.ui;

import dev.superz.SuperZ;
import dev.superz.config.Config;
import dev.superz.core.Module;
import dev.superz.core.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * Full settings panel for one module. Open it by right-clicking a module in either
 * ClickGUI style; the compact rows in the list only expose the first setting.
 */
public final class ModuleSettingsScreen extends Screen {
    private static final int ROW_H = 38;

    private final Module module;
    private final Screen parent;
    private int scroll;
    private int panelX, panelY, panelW, panelH;
    private boolean binding;

    public ModuleSettingsScreen(Module module, Screen parent) {
        super(Text.literal("SuperZ Settings"));
        this.module = module;
        this.parent = parent;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        Theme theme = Config.theme;
        boolean flat = Config.lowEnd;
        context.fill(0, 0, width, height, flat ? 0xFF04080D : 0x9904080D);

        panelW = Math.min(width - 28, 620);
        panelH = Math.min(height - 28, 460);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;

        context.fill(panelX, panelY, panelX + panelW, panelY + panelH,
                flat ? 0xFF0C1118 : withAlpha(theme.panel(), Config.opacity));
        context.fill(panelX, panelY, panelX + panelW, panelY + 2, theme.primary());
        context.drawText(client.textRenderer, theme.primary() + "  SETTINGS", panelX + 20, panelY + 14,
                theme.primary(), false);
        context.drawText(client.textRenderer, module.name(), panelX + 20, panelY + 32, 0xFFFFFFFF, false);
        context.drawText(client.textRenderer, module.status().name() + "  ·  " +
                        (module.enabled() ? "ENABLED" : "DISABLED"), panelX + panelW - 118, panelY + 22,
                module.enabled() ? theme.primary() : 0xFF9BA8B8, false);

        List<Setting> settings = module.settings();
        int listX = panelX + 20;
        int listY = panelY + 62;
        int listW = panelW - 40;
        int capacity = Math.max(1, (panelH - 146) / ROW_H);
        scroll = Math.max(0, Math.min(scroll, Math.max(0, settings.size() - capacity)));

        if (settings.isEmpty()) {
            context.drawText(client.textRenderer, "This module has no configurable settings.",
                    listX + 4, listY + 8, 0xFF9BA8B8, false);
        } else {
            for (int i = 0; i < Math.min(capacity, settings.size() - scroll); i++) {
                Setting setting = settings.get(i + scroll);
                int y = listY + i * ROW_H;
                boolean hover = mouseX >= listX && mouseX <= listX + listW && mouseY >= y && mouseY <= y + ROW_H - 3;
                context.fill(listX, y, listX + listW, y + ROW_H - 3,
                        hover ? 0xCC131E2A : (flat ? 0xFF10161F : 0x99101822));
                context.drawText(client.textRenderer, setting.label(), listX + 10, y + 11,
                        setting.type() == Setting.Type.BOOLEAN && setting.flag()
                                ? theme.primary() : 0xFFE3E9F0, false);

                int valueX = listX + listW - 130;
                int minusX = valueX - 28;
                int plusX = valueX + 100;
                if (!flat) {
                    context.fill(minusX, y + 6, minusX + 20, y + 29, 0xFF202B37);
                    context.fill(plusX, y + 6, plusX + 20, y + 29, 0xFF202B37);
                }
                context.drawText(client.textRenderer, "-", minusX + 6, y + 12, theme.primary(), false);
                context.drawText(client.textRenderer, "+", plusX + 6, y + 12, theme.primary(), false);
                context.drawText(client.textRenderer, setting.display(), valueX, y + 12, 0xFFFFFFFF, false);
            }
            if (settings.size() > capacity) {
                context.drawText(client.textRenderer,
                        (scroll + 1) + "-" + Math.min(settings.size(), scroll + capacity)
                                + " of " + settings.size() + "  ·  scroll to browse",
                        listX, listY + capacity * ROW_H + 2, 0xFF8694A3, false);
            }
        }

        int bindY = panelY + panelH - 76;
        context.fill(listX, bindY, listX + listW, bindY + 24, 0xAA10161F);
        String bindLabel = binding ? "> PRESS A KEY..." : "BIND  " + keyName(module.bind());
        context.drawText(client.textRenderer, bindLabel, listX + 10, bindY + 7,
                binding ? theme.primary() : 0xFFD5DDE7, false);

        int footerY = panelY + panelH - 42;
        footerButton(context, client, listX, footerY, 110, "BACK", theme, mouseX, mouseY);
        footerButton(context, client, listX + 118, footerY, 110, "SAVE", theme, mouseX, mouseY);
        context.drawText(client.textRenderer, "RIGHT CLICK / ESC TO CLOSE", panelX + panelW - 210,
                footerY + 7, 0xFF8E9BAB, false);
        super.render(context, mouseX, mouseY, delta);
    }

    private void footerButton(DrawContext context, MinecraftClient client, int x, int y, int w,
                              String label, Theme theme, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + 24;
        context.fill(x, y, x + w, y + 24, hover ? withAlpha(theme.primary(), 66) : 0xAA101923);
        context.drawText(client.textRenderer, label, x + 8, y + 7,
                hover ? theme.primary() : 0xFFD5DDE7, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mx = click.x();
        double my = click.y();
        if (click.button() == 1) {
            close();
            return true;
        }
        if (binding) {
            binding = false;
            return true;
        }

        List<Setting> settings = module.settings();
        int listX = panelX + 20;
        int listY = panelY + 62;
        int listW = panelW - 40;
        int capacity = Math.max(1, (panelH - 146) / ROW_H);
        for (int i = 0; i < Math.min(capacity, settings.size() - scroll); i++) {
            Setting setting = settings.get(i + scroll);
            int y = listY + i * ROW_H;
            if (!inside(mx, my, listX, y, listW, ROW_H - 3)) continue;
            int valueX = listX + listW - 130;
            if (setting.type() == Setting.Type.BOOLEAN) {
                setting.adjust(1);
            } else if (inside(mx, my, valueX - 28, y + 6, 20, 23)) {
                setting.adjust(-1);
            } else if (inside(mx, my, valueX + 100, y + 6, 20, 23)) {
                setting.adjust(1);
            } else if (setting.type() == Setting.Type.MODE) {
                setting.adjust(1);
            }
            Config.save();
            return true;
        }

        int bindY = panelY + panelH - 76;
        if (inside(mx, my, listX, bindY, listW, 24)) {
            binding = true;
            return true;
        }
        int footerY = panelY + panelH - 42;
        if (inside(mx, my, listX, footerY, 110, 24)) {
            close();
            return true;
        }
        if (inside(mx, my, listX + 118, footerY, 110, 24)) {
            Config.save();
            SuperZ.NOTIFICATIONS.add(module.name() + " saved", Config.theme.primary());
            return true;
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (binding) {
            binding = false;
            if (key != 256) {
                module.setBind(key);
                Config.save();
                SuperZ.NOTIFICATIONS.add(module.name() + " bound to " + keyName(key),
                        Config.theme.primary());
            }
            return true;
        }
        if (key == 256) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical);
        return true;
    }

    @Override
    public void close() {
        Config.save();
        MinecraftClient.getInstance().setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static String keyName(int key) {
        if (key < 0) return "NONE";
        String name = GLFW.glfwGetKeyName(key, 0);
        return name == null || name.isEmpty() ? "KEY " + key : name.toUpperCase(java.util.Locale.ROOT);
    }

    private static boolean inside(double x, double y, int left, int top, int w, int h) {
        return x >= left && x <= left + w && y >= top && y <= top + h;
    }

    private static int withAlpha(int rgb, int alpha) {
        return ((Math.max(0, Math.min(255, alpha)) & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }
}
