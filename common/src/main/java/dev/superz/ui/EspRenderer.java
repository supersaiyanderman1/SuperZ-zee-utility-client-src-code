package dev.superz.ui;

import dev.superz.SuperZ;
import dev.superz.config.Config;
import dev.superz.core.Module;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

/**
 * Flat, shader-free ESP in the style of a utility client: outline boxes, optional
 * fill, tracers and name tags. Targets are snapshotted at 4 Hz, not every frame.
 */
public final class EspRenderer {
    private record Target(String name, Box box, int color, boolean flat) {
        Target(String name, Box box, int color) { this(name, box, color, false); }
    }
    private record Point(float x, float y) { }

    private static final int MAX_TARGETS = 64;
    private static List<Target> targets = List.of();

    private EspRenderer() { }

    /** Refresh the target list; called from the client tick at 4 Hz. */
    public static void snapshot(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            targets = List.of();
            return;
        }
        Module esp = SuperZ.MODULES.find("esp");
        boolean espOn = esp != null && esp.enabled();
        boolean players = espOn && esp.flag("players", true);
        double range = espOn ? esp.number("range", 64.0) : 64.0;
        Vec3d eye = new Vec3d(client.player.getX(), client.player.getY(), client.player.getZ());
        List<Target> next = new ArrayList<>();

        for (Entity entity : client.world.getEntities()) {
            if (next.size() >= MAX_TARGETS) break;
            if (entity == client.player || !entity.isAlive()) continue;
            Vec3d entityPos = new Vec3d(entity.getX(), entity.getY(), entity.getZ());
            if (entityPos.distanceTo(eye) > range) continue;
            if (entity instanceof PlayerEntity) {
                if (players) next.add(new Target(entity.getName().getString(),
                        entity.getBoundingBox(), 0xFFFF5242));
            }
        }

        Module crystalChams = SuperZ.MODULES.find("crystal_chams");
        Module popChams = SuperZ.MODULES.find("pop_chams");
        if ((crystalChams != null && crystalChams.enabled())
                || (popChams != null && popChams.enabled())) {
            for (Entity entity : client.world.getEntities()) {
                if (!(entity instanceof EndCrystalEntity)) continue;
                if (entityPosDistance(entity, eye) > range) continue;
                next.add(new Target("crystal", entity.getBoundingBox(),
                        popChams != null && popChams.enabled() ? 0xFFFF6A00 : 0xFF59D6FF));
            }
        }

        Module storageEsp = SuperZ.MODULES.find("storage_esp");
        if (storageEsp != null && storageEsp.enabled()) {
            int color = colorFor(storageEsp.mode("color", "Orange"));
            boolean flat = storageEsp.mode("dimension", "3D").equals("2D");
            double storageRange = Math.min(256.0, storageEsp.number("range", 64.0));
            for (BlockEntity blockEntity : client.world.getBlockEntities()) {
                if (next.size() >= MAX_TARGETS) break;
                if (blockEntity.getPos().getSquaredDistance(eye) > storageRange * storageRange) continue;
                String name = blockEntity.getClass().getSimpleName();
                boolean include = (name.contains("Chest") && storageEsp.flag("chests", true))
                        || (name.contains("Barrel") && storageEsp.flag("barrels", true))
                        || (name.contains("Shulker") && storageEsp.flag("shulkers", true))
                        || (name.contains("Hopper") && storageEsp.flag("hoppers", true))
                        || (name.contains("Dispenser") && storageEsp.flag("dispensers", true));
                if (include) next.add(new Target("storage", new Box(blockEntity.getPos()), color, flat));
            }
        }

        Module blockEsp = SuperZ.MODULES.find("block_esp");
        if (blockEsp != null && blockEsp.enabled()) {
            String wanted = blockEsp.text("block", "").trim().replace(" ", "").toLowerCase();
            int color = colorFor(blockEsp.mode("color", "Purple"));
            boolean flat = blockEsp.mode("dimension", "3D").equals("2D");
            int rangeBlocks = (int) Math.min(128.0, blockEsp.number("range", 64.0));
            int px = (int) eye.x, py = (int) eye.y, pz = (int) eye.z;
            if (!wanted.isEmpty()) {
                for (int dx = -rangeBlocks; dx <= rangeBlocks && next.size() < MAX_TARGETS; dx++) {
                    for (int dy = -8; dy <= 8 && next.size() < MAX_TARGETS; dy++) {
                        for (int dz = -rangeBlocks; dz <= rangeBlocks && next.size() < MAX_TARGETS; dz++) {
                            BlockPos pos = new BlockPos(px + dx, py + dy, pz + dz);
                            String block = client.world.getBlockState(pos).getBlock().getName().getString()
                                    .replace(" ", "").toLowerCase();
                            if (block.contains(wanted)) {
                                next.add(new Target("block", new Box(pos), color, flat));
                            }
                        }
                    }
                }
            }
        }

        Module holeEsp = SuperZ.MODULES.find("hole_esp");
        if (holeEsp != null && holeEsp.enabled()) {
            int px = (int) eye.x, py = (int) eye.y, pz = (int) eye.z;
            for (int dx = -5; dx <= 5 && next.size() < MAX_TARGETS; dx++) {
                for (int dz = -5; dz <= 5 && next.size() < MAX_TARGETS; dz++) {
                    BlockPos pos = new BlockPos(px + dx, py - 1, pz + dz);
                    if (client.world.getBlockState(pos).isAir()
                            && !client.world.getBlockState(pos.down()).isAir()) {
                        next.add(new Target("hole", new Box(pos), 0xFF59D6FF));
                    }
                }
            }
        }

        Module search = SuperZ.MODULES.find("search");
        if (search != null && search.enabled()) {
            String wanted = search.mode("block", "Diamond Ore").replace(" ", "").toLowerCase();
            int px = (int) eye.x, py = (int) eye.y, pz = (int) eye.z;
            for (int dx = -12; dx <= 12 && next.size() < MAX_TARGETS; dx++) {
                for (int dy = -4; dy <= 4 && next.size() < MAX_TARGETS; dy++) {
                    for (int dz = -12; dz <= 12 && next.size() < MAX_TARGETS; dz++) {
                        BlockPos pos = new BlockPos(px + dx, py + dy, pz + dz);
                        String block = client.world.getBlockState(pos).getBlock().getName().getString()
                                .replace(" ", "").toLowerCase();
                        if (block.contains(wanted)) next.add(new Target("search", new Box(pos), 0xFFD5A4FF));
                    }
                }
            }
        }
        targets = List.copyOf(next);
    }

    public static void render(DrawContext context) {
        if (targets.isEmpty()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        Camera camera = client.gameRenderer.getCamera();
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        Module nameTags = SuperZ.MODULES.find("name_tags");
        Module tracers = SuperZ.MODULES.find("tracers");
        boolean showNames = nameTags != null && nameTags.enabled();
        boolean showTracers = tracers != null && tracers.enabled();
        int drawn = 0;

        for (Target target : targets) {
            if (drawn++ >= 32) break;
            if (target.flat()) {
                Vec3d center = target.box().getCenter();
                float[] point = EspRenderer.project(center, width, height);
                if (point == null) continue;
                int size = Math.max(6, Math.min(26,
                        (int) (260 / Math.max(1.0, center.distanceTo(client.gameRenderer.getCamera().getCameraPos())))));
                int x = (int) point[0] - size / 2;
                int y = (int) point[1] - size / 2;
                outline(context, x, y, size, size, target.color());
                if (showTracers && drawn <= 16) {
                    line(context, width / 2, height - 8, (int) point[0], (int) point[1], target.color());
                }
                continue;
            }
            float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE;
            float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
            boolean visible = false;
            Point center = null;
            for (int i = 0; i < 8; i++) {
                Vec3d corner = new Vec3d(
                        (i & 1) == 0 ? target.box().minX : target.box().maxX,
                        (i & 2) == 0 ? target.box().minY : target.box().maxY,
                        (i & 4) == 0 ? target.box().minZ : target.box().maxZ);
                Point point = project(corner, camera, client, width, height);
                if (point == null) continue;
                visible = true;
                minX = Math.min(minX, point.x());
                minY = Math.min(minY, point.y());
                maxX = Math.max(maxX, point.x());
                maxY = Math.max(maxY, point.y());
                center = point;
            }
            if (!visible || center == null) continue;
            if (maxX < -40 || minX > width + 40 || maxY < -40 || minY > height + 40) continue;

            int x = (int) minX;
            int y = (int) minY;
            int w = Math.max(2, (int) (maxX - minX));
            int h = Math.max(2, (int) (maxY - minY));
            boolean chams = isOn("chams") && !target.name().equals("storage")
                    && !target.name().equals("spawner") && !target.name().equals("hole")
                    && !target.name().equals("search");
            boolean crystalFill = target.name().equals("crystal")
                    && (isOn("crystal_chams") || isOn("pop_chams"));
            if (!Config.lowEnd && (chams || crystalFill)) {
                context.fill(x, y, x + w, y + h, withAlpha(target.color(), 70));
            }
            outline(context, x, y, w, h, target.color());
            if (showNames && !target.name().equals("storage") && !target.name().equals("spawner")) {
                GuiText.draw(context, client.textRenderer, target.name(), x, y - 12, 0xFFFFFFFF, false);
            }
            if (showTracers && drawn <= (Config.lowEnd ? 8 : 16)) {
                line(context, width / 2, height - 8, (int) center.x(), (int) center.y(), target.color());
            }
        }
    }

    private static int colorFor(String name) {
        return switch (name) {
            case "Blue" -> 0xFF59D6FF;
            case "Green" -> 0xFF80FF74;
            case "Red" -> 0xFFFF5242;
            case "Purple" -> 0xFFD5A4FF;
            case "White" -> 0xFFFFFFFF;
            default -> 0xFFFFB02E;
        };
    }

    private static boolean isOn(String id) {
        Module module = SuperZ.MODULES.find(id);
        return module != null && module.enabled();
    }

    private static double entityPosDistance(Entity entity, Vec3d eye) {
        return new Vec3d(entity.getX(), entity.getY(), entity.getZ()).distanceTo(eye);
    }

    /** Draws the crosshair block outline (BlockHighlight / BreakESP). */
    public static void renderBlockHighlight(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !(client.crosshairTarget instanceof BlockHitResult hit)) return;
        Box box = new Box(hit.getBlockPos());
        int width = context.getScaledWindowWidth();
        int height = context.getScaledWindowHeight();
        Module breakEsp = SuperZ.MODULES.find("break_esp");
        int color = breakEsp != null && breakEsp.enabled()
                && client.interactionManager.getBlockBreakingProgress() > 0 ? 0xFFFF5242 : 0xFF59D6FF;
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (int i = 0; i < 8; i++) {
            Vec3d corner = new Vec3d(
                    (i & 1) == 0 ? box.minX : box.maxX,
                    (i & 2) == 0 ? box.minY : box.maxY,
                    (i & 4) == 0 ? box.minZ : box.maxZ);
            float[] point = project(corner, width, height);
            if (point == null) continue;
            minX = Math.min(minX, point[0]);
            minY = Math.min(minY, point[1]);
            maxX = Math.max(maxX, point[0]);
            maxY = Math.max(maxY, point[1]);
        }
        if (maxX < minX) return;
        int x = (int) minX, y = (int) minY;
        int w = Math.max(2, (int) (maxX - minX)), h = Math.max(2, (int) (maxY - minY));
        outline(context, x, y, w, h, color);
    }

    private static void outline(DrawContext context, int x, int y, int w, int h, int color) {
        int t = 1;
        context.fill(x, y, x + w, y + t, color);
        context.fill(x, y + h - t, x + w, y + h, color);
        context.fill(x, y, x + t, y + h, color);
        context.fill(x + w - t, y, x + w, y + h, color);
    }

    private static void line(DrawContext context, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;
        int guard = 0;
        while (guard++ < 256) {
            context.fill(x0, y0, x0 + 2, y0 + 2, withAlpha(color, Config.lowEnd ? 255 : 150));
            if (x0 == x1 && y0 == y1) break;
            int e2 = err * 2;
            if (e2 > -dy) { err -= dy; x0 += sx; }
            if (e2 < dx) { err += dx; y0 += sy; }
        }
    }

    /** Public projection helper used by the trail/particle renderer. */
    public static float[] project(Vec3d position, int width, int height) {
        MinecraftClient client = MinecraftClient.getInstance();
        Point point = project(position, client.gameRenderer.getCamera(), client, width, height);
        return point == null ? null : new float[]{point.x(), point.y()};
    }

    private static Point project(Vec3d position, Camera camera, MinecraftClient client, int width, int height) {
        Vec3d delta = position.subtract(camera.getCameraPos());
        double yaw = Math.toRadians(camera.getYaw());
        double pitch = Math.toRadians(camera.getPitch());
        double sy = Math.sin(yaw), cy = Math.cos(yaw);
        double sp = Math.sin(pitch), cp = Math.cos(pitch);

        // Forward (-sin(yaw)*cos(pitch), -sin(pitch), cos(yaw)*cos(pitch)).
        double forward = -delta.x * sy * cp - delta.y * sp + delta.z * cy * cp;
        if (forward <= 0.1) return null;
        double right = -delta.x * cy - delta.z * sy;
        double up = -delta.x * sy * sp + delta.y * cp + delta.z * cy * sp;

        double fov = client.options.getFov().getValue();
        double scale = (height * 0.5) / Math.tan(Math.toRadians(fov * 0.5));
        return new Point((float) (width * 0.5 + right / forward * scale),
                (float) (height * 0.5 - up / forward * scale));
    }

    private static int withAlpha(int rgb, int alpha) {
        return ((Math.max(0, Math.min(255, alpha)) & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }
}
