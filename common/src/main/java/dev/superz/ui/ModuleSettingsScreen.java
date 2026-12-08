package dev.superz.ui;

import dev.superz.SuperZ;
import dev.superz.config.Config;
import dev.superz.core.Module;
import dev.superz.core.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Meteor-style settings panel: grouped sliders, checkboxes, dropdowns and text fields. */
public final class ModuleSettingsScreen extends Screen {
    private static final int ROW_H = 32;
    private static final int HEADER_H = 22;

    private final Module module;
    private final Screen parent;
    private final List<Row> rows = new ArrayList<>();
    private final Map<String, Integer> groupOrder = new LinkedHashMap<>();

    private int scroll;
    private int panelX, panelY, panelW, panelH, listX, listY, listW, listH;
    private boolean binding;
    private Setting textEditing;

    private record Row(String group, Setting setting, int y, int h) { }

    public ModuleSettingsScreen(Module module, Screen parent) {
        super(Text.literal(module.name()));
        this.module = module;
        this.parent = parent;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        int accent = Config.guiStyle == GuiStyle.HACK ? Config.hackAccent : Config.theme.primary();
        context.fill(0, 0, width, height, 0xC405070B);

        panelW = Math.min(width - 30, 700);
        panelH = Math.min(height - 30, 560);
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        context.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xE50B0D12);
        context.fill(panelX, panelY, panelX + panelW, panelY + 34, accent);
        context.fill(panelX, panelY + panelH - 92, panelX + panelW, panelY + panelH - 1, 0xE510141B);

        context.drawText(client.textRenderer, module.favorite() ? "★" : "☆", panelX + 10, panelY + 10,
                0xFFFFD54A, false);
        context.drawText(client.textRenderer, module.name(), panelX + 34, panelY + 10, 0xFFFFFFFF, false);
        context.drawText(client.textRenderer, "▼", panelX + panelW - 20, panelY + 10, 0xFFFFFFFF, false);

        listX = panelX + 6;
        listY = panelY + 40;
        listW = panelW - 12;
        listH = panelH - 136;
        layoutRows();
        int maxScroll = Math.max(0, rows.size() * ROW_H + groupOrder.size() * HEADER_H - listH);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        context.enableScissor(listX, listY, listX + listW, listY + listH);
        int y = listY - scroll;
        String lastGroup = null;
        for (Row row : rows) {
            if (!row.group().equals(lastGroup)) {
                lastGroup = row.group();
                if (y + HEADER_H > listY - 30 && y < listY + listH) {
                    drawGroup(context, client, y, lastGroup, accent);
                }
                y += HEADER_H;
            }
            if (y + ROW_H > listY - 30 && y < listY + listH) {
                drawRow(context, client, row.setting(), y, accent, mouseX, mouseY);
            }
            y += ROW_H;
        }
        context.disableScissor();

        int bindY = panelY + panelH - 86;
        context.fill(listX, bindY, listX + listW, bindY + 26, 0xFF151B24);
        String bindLabel = binding ? "> PRESS A KEY..." : "Bind: " + keyName(module.bind());
        context.drawText(client.textRenderer, bindLabel, listX + 10, bindY + 8,
                binding ? accent : 0xFFE3E9F0, false);
        checkbox(context, listX + 300, bindY + 5, module.toggleOnRelease(), accent);
        context.drawText(client.textRenderer, "Toggle on bind release", listX + 326, bindY + 8, 0xFFD5DDE7, false);
        checkbox(context, listX + 522, bindY + 5, module.chatFeedback(), accent);
        context.drawText(client.textRenderer, "Chat Feedback", listX + 548, bindY + 8, 0xFFD5DDE7, false);

        int footerY = panelY + panelH - 46;
        footerButton(context, client, listX, footerY, 100, "BACK", accent, mouseX, mouseY);
        footerButton(context, client, listX + 108, footerY, 100, "SAVE", accent, mouseX, mouseY);
        footerButton(context, client, listX + 216, footerY, 100, "RESET", accent, mouseX, mouseY);
        context.drawText(client.textRenderer, "CLICK A SLIDER · TYPE IN TEXT FIELDS · ESC TO CLOSE",
                listX + 330, footerY + 8, 0xFF8493A3, false);
        super.render(context, mouseX, mouseY, delta);
    }

    private void layoutRows() {
        rows.clear();
        groupOrder.clear();
        for (Setting setting : module.settings()) groupOrder.putIfAbsent(setting.group(), 0);
        for (Setting setting : module.settings()) rows.add(new Row(setting.group(), setting, 0, ROW_H));
    }

    private void drawGroup(DrawContext context, MinecraftClient client, int y, String group, int accent) {
        int cx = listX + listW / 2;
        int labelW = client.textRenderer.getWidth(group) + 16;
        context.fill(listX, y + 10, cx - labelW / 2, y + 11, 0xFF3A414B);
        context.fill(cx + labelW / 2, y + 10, listX + listW, y + 11, 0xFF3A414B);
        context.drawText(client.textRenderer, group, cx - client.textRenderer.getWidth(group) / 2, y + 3,
                group.equals("TEST OPTIONS") ? 0xFFFFB02E : accent, false);
    }

    private void drawRow(DrawContext context, MinecraftClient client, Setting setting, int y,
                         int accent, int mouseX, int mouseY) {
        boolean hover = mouseX >= listX && mouseX <= listX + listW && mouseY >= y && mouseY <= y + ROW_H - 2;
        context.fill(listX, y, listX + listW, y + ROW_H - 2, hover ? 0xFF1B222C : 0xFF121820);
        int labelColor = setting.testOnly() ? 0xFF9AA6B3 : 0xFFE7EDF5;
        String label = setting.label() + (setting.testOnly() ? "  (TEST)" : "");
        context.drawText(client.textRenderer, label, listX + 10, y + 10, labelColor, false);

        int right = listX + listW - 34;
        switch (setting.type()) {
            case BOOLEAN -> checkbox(context, right - 8, y + 7, setting.flag(), accent);
            case NUMBER -> {
                String value = setting.display();
                int boxW = Math.max(42, client.textRenderer.getWidth(value) + 14);
                int boxX = right - 92;
                context.fill(boxX, y + 6, boxX + boxW, y + 26, 0xFF222B36);
                context.drawText(client.textRenderer, value, boxX + 6, y + 11, 0xFFFFFFFF, false);
                int trackX = boxX + boxW + 8;
                int trackW = Math.max(10, right - trackX);
                context.fill(trackX, y + 14, right, y + 17, 0xFF39434E);
                double ratio = (setting.number() - setting.min()) / (setting.max() - setting.min());
                int fillX = trackX + (int) Math.round(ratio * trackW);
                context.fill(trackX, y + 14, fillX, y + 17, accent);
                context.fill(fillX - 3, y + 10, fillX + 3, y + 21, accent);
            }
            case MODE -> {
                int boxW = Math.max(70, client.textRenderer.getWidth(setting.display()) + 30);
                int boxX = right - boxW;
                context.fill(boxX, y + 6, boxX + boxW, y + 26, 0xFF222B36);
                context.drawText(client.textRenderer, setting.display(), boxX + 7, y + 11, 0xFFFFFFFF, false);
                context.drawText(client.textRenderer, "▼", boxX + boxW - 16, y + 11, accent, false);
            }
            case TEXT -> {
                String value = setting.text();
                String shown = textEditing == setting ? value + "_" : (value.isEmpty() ? "..." : value);
                context.fill(right - 150, y + 6, right, y + 26,
                        textEditing == setting ? 0xFF2A3340 : 0xFF222B36);
                String clipped = shown;
                while (client.textRenderer.getWidth(clipped) > 142 && clipped.length() > 1) {
                    clipped = clipped.substring(clipped.length() - 2);
                }
                context.drawText(client.textRenderer, clipped, right - 144, y + 11, 0xFFFFFFFF, false);
            }
        }
        context.drawText(client.textRenderer, "R", listX + listW - 22, y + 10, 0xFF8493A3, false);
    }

    private static void drawGroupHeaderPlaceholder() { }

    private static void checkbox(DrawContext context, int x, int y, boolean checked, int accent) {
        context.fill(x, y, x + 16, y + 16, 0xFF202833);
        if (checked) {
            context.fill(x + 2, y + 2, x + 14, y + 14, accent);
            context.fill(x + 4, y + 7, x + 7, y + 12, 0xFF0B0D12);
            context.fill(x + 7, y + 10, x + 12, y + 6, 0xFF0B0D12);
        }
    }

    private void footerButton(DrawContext context, MinecraftClient client, int x, int y, int w,
                              String label, int accent, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + 24;
        context.fill(x, y, x + w, y + 24, hover ? withAlpha(accent, 80) : 0xFF1B222C);
        context.drawText(client.textRenderer, label, x + 10, y + 8, hover ? accent : 0xFFE3E9F0, false);
    }

    private void rowBounds(int index) {
        // Rows are laid out top-down; compute y from group headers seen so far.
    }

    private int rowY(int index) {
        int y = listY - scroll;
        String group = null;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            if (!row.group().equals(group)) {
                group = row.group();
                y += HEADER_H;
            }
            if (i == index) return y;
            y += ROW_H;
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mx = click.x();
        double my = click.y();
        MinecraftClient client = MinecraftClient.getInstance();

        if (click.button() == 1) {
            close();
            return true;
        }
        if (binding) {
            binding = false;
            return true;
        }

        int bindY = panelY + panelH - 86;
        if (inside(mx, my, listX, bindY, 280, 26)) {
            binding = true;
            textEditing = null;
            return true;
        }
        if (inside(mx, my, listX + 300, bindY + 5, 16, 16)) {
            module.setToggleOnRelease(!module.toggleOnRelease());
            Config.save();
            return true;
        }
        if (inside(mx, my, listX + 522, bindY + 5, 16, 16)) {
            module.setChatFeedback(!module.chatFeedback());
            Config.save();
            return true;
        }

        int right = listX + listW - 34;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int y = rowY(i);
            if (y < listY || y > listY + listH || !inside(mx, my, listX, y, listW, ROW_H - 2)) continue;
            Setting setting = row.setting();
            if (inside(mx, my, listX + listW - 26, y, 20, ROW_H - 2)) {
                setting.reset();
                Config.save();
                return true;
            }
            switch (setting.type()) {
                case BOOLEAN -> setting.adjust(1);
                case MODE -> setting.adjust(1);
                case NUMBER -> {
                    int boxW = Math.max(42, client.textRenderer.getWidth(setting.display()) + 14);
                    int boxX = right - 92;
                    if (inside(mx, my, boxX, y, boxW, 20)) {
                        setting.adjust(mx < boxX + boxW / 2.0 ? -1 : 1);
                    } else {
                        int trackX = boxX + boxW + 8;
                        int trackW = Math.max(10, right - trackX);
                        double ratio = Math.max(0, Math.min(1, (mx - trackX) / trackW));
                        setting.setNumber(setting.min() + ratio * (setting.max() - setting.min()));
                    }
                }
                case TEXT -> {
                    textEditing = setting;
                    binding = false;
                    return true;
                }
            }
            Config.save();
            return true;
        }

        int footerY = panelY + panelH - 46;
        if (inside(mx, my, listX, footerY, 100, 24)) {
            close();
            return true;
        }
        if (inside(mx, my, listX + 108, footerY, 100, 24)) {
            Config.save();
            SuperZ.NOTIFICATIONS.add(module.name() + " saved", Config.theme.primary());
            return true;
        }
        if (inside(mx, my, listX + 216, footerY, 100, 24)) {
            for (Setting setting : module.settings()) setting.reset();
            Config.save();
            SuperZ.NOTIFICATIONS.add(module.name() + " reset", Config.theme.primary());
            return true;
        }
        textEditing = null;
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (textEditing != null && input.isValidChar()) {
            String value = input.asString();
            if (value.matches("[\\x20-\\x7E]") && textEditing.text().length() < 64) {
                textEditing.setText(textEditing.text() + value);
                Config.save();
                return true;
            }
        }
        return super.charTyped(input);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.key();
        if (binding) {
            binding = false;
            if (key != GLFW.GLFW_KEY_ESCAPE) {
                module.setBind(key);
                Config.save();
                SuperZ.NOTIFICATIONS.add(module.name() + " bound to " + keyName(key), Config.theme.primary());
            }
            return true;
        }
        if (textEditing != null && key == GLFW.GLFW_KEY_BACKSPACE) {
            String value = textEditing.text();
            if (!value.isEmpty()) textEditing.setText(value.substring(0, value.length() - 1));
            Config.save();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        scroll -= (int) Math.signum(vertical) * 24;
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
        return name == null || name.isEmpty() ? "KEY " + key : name.toUpperCase(Locale.ROOT);
    }

    private static boolean inside(double x, double y, int left, int top, int w, int h) {
        return x >= left && x >= 0 && x <= left + w && y >= top && y <= top + h;
    }

    private static int withAlpha(int rgb, int alpha) {
        return ((Math.max(0, Math.min(255, alpha)) & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }
}
