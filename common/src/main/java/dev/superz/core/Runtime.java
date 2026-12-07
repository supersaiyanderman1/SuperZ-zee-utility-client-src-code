package dev.superz.core;

import dev.superz.SuperZ;
import dev.superz.config.Config;
import dev.superz.ui.ClickGuiScreen;
import dev.superz.ui.HudEditorScreen;
import dev.superz.ui.Notifications;
import dev.superz.ui.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

/** Applies behaviour for the modules marked LIVE in the 0.1 catalogue. */
public final class Runtime {
    private static double originalGamma = -1;
    private static int originalFov = -1;
    private static boolean silent;
    private static long lastAfk = 0;
    private static long lastSpam = 0;
    private static long deathSeen = 0;

    private Runtime() { }

    /** Suppresses side effects while saved module states are restored at startup. */
    public static void setSilent(boolean value) {
        silent = value;
    }

    public static void onEnable(Module module) {
        if (silent) return;
        MinecraftClient client = MinecraftClient.getInstance();
        switch (module.id()) {
            case "click_gui" -> {
                if (client.currentScreen == null) {
                    client.setScreen(Config.guiStyle == dev.superz.ui.GuiStyle.HACK
                            ? new dev.superz.ui.HackClickGuiScreen() : new ClickGuiScreen());
                }
            }
            case "hud_editor" -> {
                if (client.currentScreen == null) client.setScreen(new HudEditorScreen(null));
            }
            case "fullbright" -> {
                if (originalGamma < 0) originalGamma = client.options.getGamma().getValue();
            }
            case "zoom" -> {
                if (originalFov < 0) originalFov = client.options.getFov().getValue();
            }
            case "colors" -> applyTheme(module);
            default -> { }
        }
        FeatureRuntime.enable(client, module);
        Module sounds = SuperZ.MODULES.find("sound_effects");
        if (sounds != null && sounds.enabled() && sounds.flag("toggle", true) && client.player != null) {
            client.player.playSound(net.minecraft.sound.SoundEvents.UI_BUTTON_CLICK.value(), 0.6f, 1.0f);
        }
        if (SuperZ.NOTIFICATIONS != null && !module.id().equals("click_gui")) {
            SuperZ.NOTIFICATIONS.add(module.name() + " enabled", module.category().color());
        }
    }

    public static void onDisable(Module module) {
        if (silent) return;
        MinecraftClient client = MinecraftClient.getInstance();
        switch (module.id()) {
            case "fullbright" -> {
                if (originalGamma >= 0) {
                    client.options.getGamma().setValue(originalGamma);
                    originalGamma = -1;
                }
            }
            case "zoom" -> {
                if (originalFov >= 0) {
                    client.options.getFov().setValue(originalFov);
                    originalFov = -1;
                }
            }
            default -> { }
        }
        FeatureRuntime.disable(client, module);
        if (SuperZ.NOTIFICATIONS != null && !module.id().equals("click_gui")) {
            SuperZ.NOTIFICATIONS.add(module.name() + " disabled", 0xFF9BA8B8);
        }
    }

    public static void tick(MinecraftClient client) {
        long now = System.currentTimeMillis();
        for (Module module : SuperZ.MODULES.enabled()) {
            switch (module.id()) {
                case "sprint" -> {
                    if (client.player != null && client.currentScreen == null
                            && client.options.forwardKey.isPressed()
                            && !client.player.isSprinting()) {
                        client.player.setSprinting(true);
                    }
                }
                case "fullbright" -> {
                    double gamma = module.number("gamma", 1.0);
                    if (Math.abs(client.options.getGamma().getValue() - gamma) > 1e-3) {
                        client.options.getGamma().setValue(gamma);
                    }
                }
                case "zoom" -> {
                    int fov = (int) module.number("fov", 20.0);
                    if (client.options.getFov().getValue() != fov) {
                        client.options.getFov().setValue(fov);
                    }
                }
                case "colors" -> applyTheme(module);
                case "anti_afk" -> {
                    long interval = (long) (module.number("interval", 30.0) * 1000L);
                    if (client.player != null && client.currentScreen == null && now - lastAfk >= interval) {
                        lastAfk = now;
                        if (module.flag("swing", true)) client.player.swingHand(Hand.MAIN_HAND);
                        if (module.flag("jump", true)) client.player.input.jump();
                    }
                }
                case "spammer" -> {
                    long delay = (long) (module.number("delay", 10.0) * 1000L);
                    if (client.player != null && client.getNetworkHandler() != null && now - lastSpam >= delay) {
                        lastSpam = now;
                        client.getNetworkHandler().sendChatMessage("SuperZ | Power up!");
                    }
                }
                case "auto_respawn" -> {
                    if (client.currentScreen instanceof DeathScreen) {
                        if (deathSeen == 0) deathSeen = now;
                        if (now - deathSeen >= (long) module.number("delay", 250.0) && client.player != null) {
                            client.player.requestRespawn();
                            deathSeen = 0;
                        }
                    } else {
                        deathSeen = 0;
                    }
                }
                case "auto_log" -> {
                    if (client.player != null && client.getNetworkHandler() != null
                            && client.player.getHealth() <= module.number("health", 6.0)) {
                        client.getNetworkHandler().getConnection()
                                .disconnect(Text.literal("[SuperZ] AutoLog triggered"));
                    }
                }
                default -> { }
            }
            FeatureRuntime.apply(client, module);
        }
    }

    private static void applyTheme(Module module) {
        String selected = module.mode("theme", "Super Saiyan");
        for (Theme theme : Theme.values()) {
            if (theme.label().equalsIgnoreCase(selected)) {
                Config.theme = theme;
                return;
            }
        }
    }
}
