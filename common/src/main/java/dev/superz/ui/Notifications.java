package dev.superz.ui;

import dev.superz.SuperZ;
import dev.superz.config.Config;
import dev.superz.core.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Short-lived toasts for module toggles and client events. */
public final class Notifications {
    private record Toast(String text, int color, long expires) { }

    private final List<Toast> toasts = new ArrayList<>();

    public void add(String text, int color) {
        Module admin = SuperZ.MODULES.find("notifications");
        long duration = admin == null ? 2200 : (long) admin.number("duration", 2200.0);
        toasts.add(new Toast(text, color, System.currentTimeMillis() + duration));
        if (toasts.size() > 6) toasts.remove(0);
    }

    public void render(DrawContext context) {
        long now = System.currentTimeMillis();
        Iterator<Toast> iterator = toasts.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().expires() <= now) iterator.remove();
        }
        if (toasts.isEmpty()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        Theme theme = Config.theme;
        int y = 12;
        for (Toast toast : toasts) {
            int width = client.textRenderer.getWidth(toast.text()) + 22;
            int x = context.getScaledWindowWidth() - width - 12;
            context.fill(x, y, x + width, y + 20,
                    Config.lowEnd ? 0xFF0C1118 : withAlpha(theme.panel(), 220));
            context.fill(x, y, x + (Config.lowEnd ? 2 : 3), y + 20, toast.color());
            GuiText.draw(context, client.textRenderer, toast.text(), x + 9, y + 6, 0xFFFFFFFF, false);
            y += 24;
        }
    }

    private static int withAlpha(int rgb, int alpha) {
        return ((alpha & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }
}
