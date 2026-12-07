package dev.superz.bridge;

import dev.superz.SuperZ;
import dev.superz.core.Module;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import java.util.HashMap;
import java.util.Map;

/**
 * Registers every SuperZ module into Meteor Client when Meteor is installed.
 * Meteor's ClickGUI, HUD and settings are then reused for free; toggles are
 * synchronized in both directions.
 */
public final class SuperZBridgeAddon extends MeteorAddon {
    private final Map<String, SuperZModule> mapped = new HashMap<>();

    @Override
    public void onInitialize() {
        for (Module module : SuperZ.MODULES.all()) {
            SuperZModule bridge = new SuperZModule(module);
            mapped.put(module.id(), bridge);
            Modules.get().add(bridge);
        }
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            for (SuperZModule bridge : mapped.values()) {
                boolean active = bridge.source().enabled();
                if (active != bridge.isActive()) {
                    if (active) bridge.enable();
                    else bridge.disable();
                }
            }
        });
        System.out.println("[SuperZ] Meteor bridge registered " + mapped.size() + " modules");
    }

    @Override
    public String getPackage() {
        return "dev.superz.bridge";
    }
}
