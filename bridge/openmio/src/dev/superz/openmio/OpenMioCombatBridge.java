package dev.superz.openmio;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Bridges SuperZ combat toggles into OpenMio 1.21.1's real combat modules.
 *
 * <p>This class deliberately uses reflection only: it has no compile-time
 * dependency on Minecraft or OpenMio, so it can be compiled against any
 * Minecraft version and loaded on 1.21.1 where OpenMio is installed.</p>
 */
public final class OpenMioCombatBridge implements ClientModInitializer {
    private static final Map<String, String[]> COMBAT = new LinkedHashMap<>();
    private static final Map<String, Object> MODULES = new LinkedHashMap<>();

    static {
        add("auto_crystal", "AutoCrystal", "Place and break crystals automatically.");
        add("legacy_crystal", "LegacyCrystal", "Old-style crystal placement logic.");
        add("anchor_aura", "AnchorAura", "Anchor-based aura routine.");
        add("bed_aura", "BedAura", "Automated bed placement and breaking.");
        add("aura", "Aura", "Attack nearby targets.");
        add("criticals", "Criticals", "Force critical attack packets.");
        add("feet_place", "FeetPlace", "Surround your feet with obsidian.");
        add("auto_armor", "AutoArmor", "Equip the best available armor.");
        add("auto_totem", "Totems", "Keep a totem in the offhand.");
        add("offhand", "Offhand", "Manage offhand items automatically.");
        add("hole_fill", "HoleFill", "Fill nearby holes with blocks.");
        add("self_trap", "SelfTrap", "Trap yourself for crystal PvP.");
        add("auto_trap", "FishTrap", "Trap nearby targets with blocks.");
        add("auto_web", "WebAura", "Web trapped targets.");
        add("bow_spam", "AutoBowRelease", "Rapid bow shooting.");
        add("auto_exp", "AutoExp", "Automatically use experience bottles.");
        add("quiver", "Arrows", "Quick bow and arrow swapping.");
        add("trigger", "Trigger", "Attack when crosshair passes an entity.");
        add("reach", "Range", "Extended interaction reach.");
        add("hitboxes", "HitboxDesync", "Expanded entity hitboxes.");
        add("anchor_aa", "AnchorAura", "Anchor AA alias.");
        add("piston_crystal", "AutoCrystal", "Crystal damage through pistons.");
    }

    private static void add(String id, String openMioClass, String description) {
        COMBAT.put(id, new String[]{openMioClass, description});
    }

    @Override
    public void onInitializeClient() {
        if (!FabricLoader.getInstance().isModLoaded("mio")) {
            log("OpenMio not detected - bridge inactive.");
            return;
        }
        try {
            attach();
            log("Attached to OpenMio: " + MODULES.size() + " combat modules branded.");
            registerTickSync();
        } catch (Throwable throwable) {
            System.err.println("[SuperZ/OpenMio] Bridge failed: " + throwable);
            throwable.printStackTrace(System.err);
        }
    }

    private static void attach() throws Exception {
        Class<?> helper = Class.forName("me.mioclient.BaritoneHelper_3");
        Object manager = helper.getField("keyPearlSearchHelper4").get(null);
        Field registryField = field(manager.getClass(), "registry");
        registryField.setAccessible(true);
        Collection<?> registry = (Collection<?>) registryField.get(manager);

        for (Object module : registry) {
            String simple = module.getClass().getSimpleName();
            for (Map.Entry<String, String[]> entry : COMBAT.entrySet()) {
                if (!entry.getValue()[0].equals(simple)) continue;
                MODULES.putIfAbsent(entry.getKey(), module);
                brand(module, entry.getKey(), entry.getValue()[1]);
            }
        }
    }

    private static void brand(Object module, String id, String description) throws Exception {
        try {
            Method setDescription = module.getClass().getMethod("setDescription", String.class);
            setDescription.invoke(module, "SZ | " + description);
        } catch (NoSuchMethodException ignored) {
            // OpenMio mappings changed; the toggle bridge still works.
        }
        Field aliases = field(module.getClass(), "aliases");
        if (aliases != null) {
            aliases.setAccessible(true);
            Object value = aliases.get(module);
            if (value instanceof String[] array && array.length > 0) {
                array[array.length - 1] = "sz_" + id;
            }
        }
    }

    /** Registers a client-tick listener reflectively so enable() runs on the game thread. */
    private static void registerTickSync() throws Exception {
        Class<?> callback = Class.forName(
                "net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents$EndTick");
        Object listener = java.lang.reflect.Proxy.newProxyInstance(
                callback.getClassLoader(), new Class<?>[]{callback},
                (proxy, method, args) -> {
                    sync();
                    return null;
                });
        Object event = Class.forName(
                "net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents")
                .getField("END_CLIENT_TICK").get(null);
        event.getClass().getMethod("register", Object.class).invoke(event, listener);
    }

    private static long lastModified = -1;

    private static void sync() {
        Path config = FabricLoader.getInstance().getConfigDir().resolve("superz-0.1.json");
        try {
            if (!Files.isRegularFile(config)) return;
            long modified = Files.getLastModifiedTime(config).toMillis();
            if (modified == lastModified) return;
            lastModified = modified;
            String json = Files.readString(config, StandardCharsets.UTF_8);
            for (Map.Entry<String, Object> entry : MODULES.entrySet()) {
                boolean wanted = enabled(json, entry.getKey());
                Object module = entry.getValue();
                Method isToggled = module.getClass().getMethod("isToggled");
                boolean current = (Boolean) isToggled.invoke(module);
                if (wanted == current) continue;
                String method = wanted ? "enable" : "disable";
                module.getClass().getMethod(method).invoke(module);
            }
        } catch (Throwable throwable) {
            System.err.println("[SuperZ/OpenMio] Sync error: " + throwable);
        }
    }

    private static boolean enabled(String json, String id) {
        return Pattern.compile("\"" + Pattern.quote(id) + "\"\\s*:\\s*\\{\\s*\"enabled\"\\s*:\\s*true")
                .matcher(json).find();
    }

    private static Field field(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // try superclass
            }
        }
        return null;
    }

    private static void log(String message) {
        System.out.println("[SuperZ/OpenMio] " + message);
    }
}
