package dev.superz;

import dev.superz.config.Config;
import dev.superz.core.Module;
import dev.superz.core.ModuleManager;
import dev.superz.core.Runtime;
import dev.superz.ui.ClickGuiScreen;
import dev.superz.ui.EffectRenderer;
import dev.superz.ui.EspRenderer;
import dev.superz.ui.GuiStyle;
import dev.superz.ui.HackClickGuiScreen;
import dev.superz.ui.HudRenderer;
import dev.superz.ui.HudSnapshot;
import dev.superz.ui.Notifications;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

/** SuperZ Beta 0.7 — SZ / Dragon Ball themed Fabric anarchy client. */
public final class SuperZ implements ClientModInitializer {
    public static final String VERSION = "0.7.0-beta";
    public static final ModuleManager MODULES = new ModuleManager();
    public static final Notifications NOTIFICATIONS = new Notifications();

    private static boolean guiKeyDown;
    private static int snapshotTick;
    private static final Map<String, Boolean> BOUND_DOWN = new HashMap<>();

    @Override
    public void onInitializeClient() {
        Config.load();
        HudRenderCallback.EVENT.register((context, tickCounter) -> HudRenderer.render(context));
        ClientTickEvents.END_CLIENT_TICK.register(SuperZ::tick);
        System.out.println("[SuperZ] " + VERSION + " loaded · " + MODULES.count() + " modules registered");
    }

    private static void tick(MinecraftClient client) {
        handleBinds(client);
        boolean down = InputUtil.isKeyPressed(client.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
        if (down && !guiKeyDown && client.currentScreen == null) {
            client.setScreen(Config.guiStyle == GuiStyle.HACK
                    ? new HackClickGuiScreen() : new ClickGuiScreen());
        }
        guiKeyDown = down;
        if (++snapshotTick >= 5) {
            snapshotTick = 0;
            HudSnapshot.update(client);
            if (anyEspEnabled()) EspRenderer.snapshot(client);
            EffectRenderer.tick(client);
        }
        Runtime.tick(client);
    }

    private static boolean anyEspEnabled() {
        return MODULES.find("esp") != null && MODULES.find("esp").enabled()
                || MODULES.find("tracers") != null && MODULES.find("tracers").enabled()
                || MODULES.find("name_tags") != null && MODULES.find("name_tags").enabled()
                || MODULES.find("hole_esp") != null && MODULES.find("hole_esp").enabled()
                || MODULES.find("search") != null && MODULES.find("search").enabled()
                || MODULES.find("chams") != null && MODULES.find("chams").enabled()
                || MODULES.find("crystal_chams") != null && MODULES.find("crystal_chams").enabled()
                || MODULES.find("pop_chams") != null && MODULES.find("pop_chams").enabled()
                || MODULES.find("block_highlight") != null && MODULES.find("block_highlight").enabled()
                || MODULES.find("break_esp") != null && MODULES.find("break_esp").enabled()
                || MODULES.find("storage_esp") != null && MODULES.find("storage_esp").enabled()
                || MODULES.find("block_esp") != null && MODULES.find("block_esp").enabled()
                || MODULES.find("capes") != null && MODULES.find("capes").enabled();
    }

    private static void handleBinds(MinecraftClient client) {
        for (Module module : MODULES.all()) {
            int key = module.bind();
            if (key < 0) continue;
            boolean pressed = InputUtil.isKeyPressed(client.getWindow(), key)
                    && client.currentScreen == null;
            boolean was = BOUND_DOWN.getOrDefault(module.id(), false);
            if (pressed && !was) {
                if (module.toggleOnRelease()) {
                    // Toggled on key release below.
                } else {
                    module.toggle();
                }
            }
            if (!pressed && was && module.toggleOnRelease()) {
                module.toggle();
            }
            BOUND_DOWN.put(module.id(), pressed);
        }
    }

    public static Module module(String id) {
        return MODULES.find(id);
    }
}
