package dev.superz.ui;

import dev.superz.SuperZ;
import dev.superz.config.Config;
import dev.superz.core.Category;
import dev.superz.core.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.Comparator;
import java.util.List;

/** SZ-branded HUD. Caches its module list and text; flat layout in low-end mode. */
public final class HudRenderer {
    private static List<Module> sortedCache = List.of();
    private static int cachedRevision = -1;

    private HudRenderer() { }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        Theme theme = Config.theme;
        if (Config.showInfo && client.player != null) drawInfo(context, client, theme);
        if (Config.arraylist) drawArrayList(context, client, theme);
        if (isEspActive()) EspRenderer.render(context);
        CapeRenderer.render(context);
        drawCustomText(context, client, theme);
        if (enabled("block_highlight") || enabled("break_esp")) EspRenderer.renderBlockHighlight(context);
        if (enabled("trajectories")) EffectRenderer.renderTrajectory(context);
        EffectRenderer.render(context);
        SuperZ.NOTIFICATIONS.render(context);
    }

    private static void drawCustomText(DrawContext context, MinecraftClient client, Theme theme) {
        Module module = SuperZ.MODULES.find("hud_text");
        if (module == null || !module.enabled() || !module.flag("enabled", true)) return;
        String[] lines = {
                module.text("line_1", ""), module.text("line_2", ""), module.text("line_3", "")
        };
        int color = switch (module.mode("color", "White")) {
            case "Orange" -> 0xFFFFB02E;
            case "Purple" -> 0xFFD5A4FF;
            case "Green" -> 0xFF80FF74;
            case "Blue" -> 0xFF59D6FF;
            default -> 0xFFFFFFFF;
        };
        int x = 8;
        int y = context.getScaledWindowHeight() - 52;
        for (String line : lines) {
            if (line.isBlank()) continue;
            GuiText.draw(context, client.textRenderer, line, x, y, color, false);
            y -= 14;
        }
    }

    private static boolean isEspActive() {
        return anyEnabled("esp", "tracers", "name_tags", "chams", "crystal_chams", "pop_chams")
                && MinecraftClient.getInstance().player != null
                && MinecraftClient.getInstance().world != null;
    }

    private static boolean anyEnabled(String... ids) {
        for (String id : ids) {
            Module module = SuperZ.MODULES.find(id);
            if (module != null && module.enabled()) return true;
        }
        return false;
    }

    private static boolean enabled(String id) {
        Module module = SuperZ.MODULES.find(id);
        return module != null && module.enabled();
    }

    private static void drawInfo(DrawContext context, MinecraftClient client, Theme theme) {
        int x = 8;
        int y = 8;
        int line = 15;
        if (!Config.lowEnd) {
            int width = Math.max(client.textRenderer.getWidth("FPS  " + HudSnapshot.fps),
                    client.textRenderer.getWidth("XYZ  " + HudSnapshot.coordinates)) + 18;
            context.fill(x, y, x + width, y + 52, withAlpha(theme.panel(), Config.opacity));
            context.fill(x, y, x + 3, y + 52, theme.primary());
        }
        GuiText.draw(context, client.textRenderer, "FPS  " + HudSnapshot.fps, x + 8, y + 4, theme.primary(), false);
        GuiText.draw(context, client.textRenderer, "XYZ  " + HudSnapshot.coordinates, x + 8, y + 4 + line, 0xFFFFFFFF, false);
        GuiText.draw(context, client.textRenderer, "SPD  " + HudSnapshot.speed, x + 8, y + 4 + line * 2, 0xFFC7D2DF, false);
    }

    private static void drawArrayList(DrawContext context, MinecraftClient client, Theme theme) {
        List<Module> enabled = sorted(client);
        if (enabled.isEmpty()) return;
        int x = Config.listX < 0 ? context.getScaledWindowWidth() - 196 : Config.listX;
        int y = Config.listY;
        if (!Config.lowEnd) {
            int headerWidth = client.textRenderer.getWidth("SZ  SUPERZ") + 20;
            context.fill(x, y, x + headerWidth, y + 18, withAlpha(theme.panel(), Config.opacity));
            context.fill(x, y, x + headerWidth, y + 2, theme.secondary());
        }
        GuiText.draw(context, client.textRenderer, "SZ", x + 4, y + 3, theme.primary(), false);
        GuiText.draw(context, client.textRenderer, "SUPERZ", x + 24, y + 3, 0xFFFFFFFF, false);
        y += 20;

        int row = 0;
        for (Module module : enabled) {
            String label = module.displayName();
            int color = 0xFFFFFFFF;
            if (!Config.lowEnd) {
                int rowWidth = client.textRenderer.getWidth(label) + 18;
                context.fill(x, y, x + rowWidth, y + 15, withAlpha(theme.panel(), Config.opacity - 24));
                context.fill(x, y, x + 2, y + 15, categoryColor(module.category(), theme));
            }
            GuiText.draw(context, client.textRenderer, label, x + 6, y + 3, color, false);
            y += Config.lowEnd ? 12 : 16;
            if (++row > 24) break;
        }
    }

    private static List<Module> sorted(MinecraftClient client) {
        int revision = SuperZ.MODULES.revision();
        if (cachedRevision == revision) return sortedCache;
        sortedCache = SuperZ.MODULES.enabled().stream()
                .sorted(Comparator.comparingInt((Module module) ->
                        client.textRenderer.getWidth(module.displayName())).reversed())
                .toList();
        cachedRevision = revision;
        return sortedCache;
    }

    private static int categoryColor(Category category, Theme theme) {
        return switch (category) {
            case COMBAT -> 0xFFFF5242;
            case MOVEMENT -> theme.primary();
            case WORLD -> 0xFFB0FF5A;
            case RENDER -> 0xFFD5A4FF;
            case PLAYER -> 0xFF80FF74;
            case MISC -> 0xFFFFB02E;
        };
    }

    private static int withAlpha(int rgb, int alpha) {
        return ((Math.max(0, Math.min(255, alpha)) & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }
}
