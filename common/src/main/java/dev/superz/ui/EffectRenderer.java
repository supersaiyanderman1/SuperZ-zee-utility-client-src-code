package dev.superz.ui;

import dev.superz.SuperZ;
import dev.superz.config.Config;
import dev.superz.core.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;
import java.util.Deque;

/** Flat screen-space trails and particles. No shaders, no world render hooks. */
public final class EffectRenderer {
    private static final Deque<Vec3d> TRAIL = new ArrayDeque<>();
    private static long lastParticle;

    private EffectRenderer() { }

    public static void tick(MinecraftClient client) {
        Module trails = SuperZ.MODULES.find("trails");
        Module particles = SuperZ.MODULES.find("particles");
        if (client.player == null) return;
        Vec3d pos = new Vec3d(client.player.getX(), client.player.getY() + 0.4, client.player.getZ());
        if (trails != null && trails.enabled()) {
            TRAIL.addLast(pos);
            int length = (int) trails.number("length", 20.0);
            while (TRAIL.size() > length) TRAIL.removeFirst();
        } else if (!TRAIL.isEmpty()) {
            TRAIL.clear();
        }
        if (particles != null && particles.enabled() && System.currentTimeMillis() - lastParticle > 120) {
            lastParticle = System.currentTimeMillis();
            TRAIL.addLast(pos.add(new Vec3d(
                    (Math.random() - 0.5) * 0.4, Math.random() * 0.3, (Math.random() - 0.5) * 0.4)));
        }
    }

    public static void render(DrawContext context) {
        if (TRAIL.size() < 2) return;
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        float[] previous = null;
        int color = Config.theme.primary();
        for (Vec3d pos : TRAIL) {
            float[] point = EspRenderer.project(pos, width, height);
            if (point == null) { previous = null; continue; }
            if (previous != null) {
                line(context, (int) previous[0], (int) previous[1], (int) point[0], (int) point[1], color);
            }
            if (isParticleMode()) {
                context.fill((int) point[0] - 1, (int) point[1] - 1,
                        (int) point[0] + 1, (int) point[1] + 1, color);
            }
            previous = point;
        }
    }

    /** Simple predicted projectile arc, drawn as a flat line in screen space. */
    public static void renderTrajectory(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;
        Vec3d look = client.player.getRotationVec(1.0f);
        Vec3d pos = new Vec3d(client.player.getX(), client.player.getY() + 1.6, client.player.getZ());
        double vx = look.x * 1.0, vy = look.y * 1.0 + 0.3, vz = look.z * 1.0;
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        int color = Config.theme.primary();
        float[] previous = null;
        for (int i = 0; i < 60; i++) {
            pos = pos.add(vx, vy, vz);
            vy -= 0.05;
            if (client.world.getBlockState(new net.minecraft.util.math.BlockPos(
                    (int) pos.x, (int) pos.y, (int) pos.z)).isAir()) break;
            float[] point = EspRenderer.project(pos, width, height);
            if (point == null) break;
            if (previous != null) {
                line(context, (int) previous[0], (int) previous[1], (int) point[0], (int) point[1], color);
            }
            previous = point;
        }
    }

    private static boolean isParticleMode() {
        Module particles = SuperZ.MODULES.find("particles");
        return particles != null && particles.enabled()
                && !particles.mode("type", "Rainbow").equals("None");
    }

    private static void line(DrawContext context, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0), dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1;
        int err = dx - dy, guard = 0;
        while (guard++ < 128) {
            context.fill(x0, y0, x0 + 1, y0 + 1, color);
            if (x0 == x1 && y0 == y1) break;
            int e2 = err * 2;
            if (e2 > -dy) { err -= dy; x0 += sx; }
            if (e2 < dx) { err += dx; y0 += sy; }
        }
    }
}
