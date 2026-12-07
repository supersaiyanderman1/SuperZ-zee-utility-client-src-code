package dev.superz.ui;

import net.minecraft.client.MinecraftClient;

import java.util.Locale;

/** HUD text refreshed at 4 Hz so rendering never formats strings per frame. */
public final class HudSnapshot {
    public static String fps = "0";
    public static String coordinates = "0.0  0.0  0.0";
    public static String speed = "0.00";

    private HudSnapshot() { }

    public static void update(MinecraftClient client) {
        if (client.player == null) return;
        fps = Integer.toString(client.getCurrentFps());
        coordinates = String.format(Locale.ROOT, "%.1f  %.1f  %.1f",
                client.player.getX(), client.player.getY(), client.player.getZ());
        speed = String.format(Locale.ROOT, "%.2f", client.player.getVelocity().horizontalLength() * 20.0);
    }
}
