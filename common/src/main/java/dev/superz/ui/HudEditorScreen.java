package dev.superz.ui;

import dev.superz.SuperZ;
import dev.superz.config.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

/** Drag the arraylist preview and toggle HUD widgets. */
public final class HudEditorScreen extends Screen {
    private final Screen parent;
    private boolean dragging;
    private int offsetX, offsetY;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("SuperZ HUD Editor"));
        this.parent = parent;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        Theme theme = Config.theme;
        boolean flat = Config.lowEnd;
        context.fill(0, 0, width, height, flat ? 0xFF04080D : 0x7804080D);
        context.fill(14, 14, width - 14, height - 14, flat ? 0xFF0C1118 : 0xAA0B111A);
        context.fill(14, 14, width - 14, 17, theme.primary());
        GuiText.draw(context, client.textRenderer, "HUD EDITOR", 28, 28, theme.primary(), false);
        context.drawText(client.textRenderer,
                "Drag the SZ panel to reposition · click INFO/LIST to toggle · +/− changes opacity",
                28, 44, 0xFFACB7C5, false);

        int x = Config.listX;
        int y = Config.listY;
        if (x < 0) x = width - 200;
        int count = Math.min(6, SuperZ.MODULES.enabled().size());
        int boxH = 20 + Math.max(1, count) * 17;
        context.fill(x, y, x + 180, y + boxH,
                flat ? 0xFF0C1118 : withAlpha(theme.panel(), Config.opacity));
        context.fill(x, y, x + 180, y + 2, theme.secondary());
        GuiText.draw(context, client.textRenderer, "SZ  SUPERZ", x + 6, y + 5, theme.primary(), false);
        for (int i = 0; i < count; i++) {
            GuiText.draw(context, client.textRenderer, "+  " + SuperZ.MODULES.enabled().get(i).name(),
                    x + 6, y + 23 + i * 17, 0xFFFFFFFF, false);
        }

        int footerY = height - 60;
        drawButton(context, client, 28, footerY, 110, Config.showInfo ? "INFO  ON" : "INFO  OFF", theme, mouseX, mouseY);
        drawButton(context, client, 146, footerY, 110, Config.arraylist ? "LIST  ON" : "LIST  OFF", theme, mouseX, mouseY);
        drawButton(context, client, 264, footerY, 110, "OPACITY  -", theme, mouseX, mouseY);
        drawButton(context, client, 382, footerY, 110, "OPACITY  +", theme, mouseX, mouseY);
        drawButton(context, client, 500, footerY, 110, flat ? "LOW END  ON" : "LOW END  OFF", theme, mouseX, mouseY);
        drawButton(context, client, 618, footerY, 110, flat ? "THEME  LOCKED" : "THEME  " + theme.label(), theme, mouseX, mouseY);
        drawButton(context, client, width - 138, footerY, 110, "DONE", theme, mouseX, mouseY);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawButton(DrawContext context, MinecraftClient client, int x, int y, int w,
                            String label, Theme theme, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + 24;
        context.fill(x, y, x + w, y + 24, hover ? withAlpha(theme.primary(), 66) : 0xAA101923);
        GuiText.draw(context, client.textRenderer, label, x + 7, y + 7, hover ? theme.primary() : 0xFFD5DDE7, false);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        double mx = click.x();
        double my = click.y();
        int x = Config.listX < 0 ? width - 200 : Config.listX;
        int y = Config.listY;
        if (mx >= x && mx <= x + 180 && my >= y && my <= y + 120) {
            dragging = true;
            offsetX = (int) mx - x;
            offsetY = (int) my - y;
            return true;
        }
        int footerY = height - 60;
        if (inside(mx, my, 28, footerY, 110, 24)) Config.showInfo = !Config.showInfo;
        else if (inside(mx, my, 146, footerY, 110, 24)) Config.arraylist = !Config.arraylist;
        else if (inside(mx, my, 264, footerY, 110, 24)) Config.opacity = Math.max(96, Config.opacity - 16);
        else if (inside(mx, my, 382, footerY, 110, 24)) Config.opacity = Math.min(255, Config.opacity + 16);
        else if (inside(mx, my, 500, footerY, 110, 24)) Config.setLowEnd(!Config.lowEnd);
        else if (inside(mx, my, 618, footerY, 110, 24)) Config.cycleTheme();
        else if (inside(mx, my, width - 138, footerY, 110, 24)) {
            close();
            return true;
        } else return super.mouseClicked(click, doubleClick);
        Config.save();
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (!dragging) return super.mouseDragged(click, deltaX, deltaY);
        Config.listX = Math.max(0, (int) click.x() - offsetX);
        Config.listY = Math.max(0, (int) click.y() - offsetY);
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (!dragging) return super.mouseReleased(click);
        dragging = false;
        Config.listX = Math.round(Config.listX / 8.0f) * 8;
        Config.listY = Math.round(Config.listY / 8.0f) * 8;
        Config.save();
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == 256) {
            close();
            return true;
        }
        return super.keyPressed(input);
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

    private static boolean inside(double x, double y, int left, int top, int w, int h) {
        return x >= left && x <= left + w && y >= top && y <= top + h;
    }

    private static int withAlpha(int rgb, int alpha) {
        return ((Math.max(0, Math.min(255, alpha)) & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }
}
