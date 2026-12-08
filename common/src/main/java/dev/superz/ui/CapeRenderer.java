package dev.superz.ui;

import dev.superz.SuperZ;
import dev.superz.core.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;


/** Procedural colour capes drawn as flat screen-space trapezoids behind players. */
public final class CapeRenderer {
    private CapeRenderer() { }

    public static void render(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;
        Module capes = SuperZ.MODULES.find("capes");
        if (capes == null || !capes.enabled()) return;
        String mode = capes.mode("cape", "Super Saiyan");
        if (mode.equals("None")) return;
        int color = switch (mode) {
            case "Super Saiyan Blue" -> 0xFF59D6FF;
            case "Ultra Instinct" -> 0xFFFFFFFF;
            default -> 0xFFFFB02E;
        };
        boolean selfOnly = capes.flag("self", false);
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        Iterable<Entity> entities = client.world.getEntities();
        for (Entity entity : entities) {
            if (!(entity instanceof PlayerEntity)) continue;
            if (entity == client.player && selfOnly) continue;
            if (entity.distanceTo(client.player) > 96.0) continue;

            Vec3d pos = new Vec3d(entity.getX(), entity.getY() + 0.6, entity.getZ());
            float[] center = EspRenderer.project(pos, width, height);
            float[] head = EspRenderer.project(pos.add(0, 0.8, 0), width, height);
            float[] feet = EspRenderer.project(pos.add(0, -1.0, 0), width, height);
            if (center == null || head == null || feet == null) continue;
            int top = (int) head[1];
            int bottom = (int) feet[1];
            int capeHeight = Math.max(8, Math.min(48, bottom - top));
            int baseWidth = Math.max(6, Math.min(22, Math.abs((int) (feet[0] - head[0])) + 8));
            int cx = (int) center[0];
            for (int i = 0; i < capeHeight; i += 2) {
                int half = baseWidth / 2 + i / 8;
                int alpha = 190 - i * 2;
                int strip = ((Math.max(0, alpha) & 0xFF) << 24) | (color & 0x00FFFFFF);
                context.fill(cx - half, top + i, cx + half, top + i + 2, strip);
            }
        }
    }
}
