package dev.superz.ui;

import dev.superz.config.Config;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Text drawing with selectable font style and automatic fit-to-width for module names. */
public final class GuiText {
    private static final StyleSpriteSource.Font ALT_FONT =
            new StyleSpriteSource.Font(Identifier.of("minecraft", "alt"));

    private GuiText() { }

    public static void draw(DrawContext context, TextRenderer renderer, String value,
                            int x, int y, int color, boolean shadow) {
        switch (Config.fontMode) {
            case "ALT" -> {
                Text text = Text.literal(value).styled(style -> style.withFont(ALT_FONT));
                context.drawText(renderer, text, x, y, color, shadow);
            }
            case "BOLD" -> {
                context.drawText(renderer, value, x, y, color, shadow);
                context.drawText(renderer, value, x + 1, y, color, shadow);
            }
            case "SMALL" -> {
                context.getMatrices().pushMatrix();
                context.getMatrices().translate(x, y);
                context.getMatrices().scale(0.85f, 0.85f);
                context.drawText(renderer, value, 0, 0, color, shadow);
                context.getMatrices().popMatrix();
            }
            default -> context.drawText(renderer, value, x, y, color, shadow);
        }
    }

    /** Draws text scaled down just enough to fit maxWidth, never truncating it. */
    public static void drawFitted(DrawContext context, TextRenderer renderer, String value,
                                  int x, int y, int maxWidth, int color) {
        int width = renderer.getWidth(value);
        if (width <= maxWidth) {
            draw(context, renderer, value, x, y, color, false);
            return;
        }
        float scale = Math.max(0.45f, (float) maxWidth / Math.max(1, width));
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(x, y);
        context.getMatrices().scale(scale, scale);
        if (Config.fontMode.equals("ALT")) {
            Text text = Text.literal(value).styled(style -> style.withFont(ALT_FONT));
            context.drawText(renderer, text, 0, 0, color, false);
        } else {
            context.drawText(renderer, value, 0, 0, color, false);
        }
        context.getMatrices().popMatrix();
    }

    public static void cycleFont() {
        Config.fontMode = switch (Config.fontMode) {
            case "ALT" -> "BOLD";
            case "BOLD" -> "SMALL";
            case "SMALL" -> "Default";
            default -> "ALT";
        };
    }
}
