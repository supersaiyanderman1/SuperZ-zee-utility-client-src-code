package dev.superz.core;

import static dev.superz.core.Category.*;
import static dev.superz.core.Module.Status.*;
import static dev.superz.core.Setting.*;

import java.util.ArrayList;
import java.util.List;

/**
 * The full SuperZ module catalogue. 0.1 ships the registry, settings, ClickGUI and
 * a working core; behaviour is rolled out module by module in later builds.
 */
public final class Catalog {
    private Catalog() { }

    public static void populate(ModuleManager manager) {
        combat(manager);
        movement(manager);
        render(manager);
        player(manager);
        misc(manager);
    }

    private static void add(ModuleManager manager, Category category, Module.Status status,
                            String id, String name, String description, Setting... settings) {
        List<Setting> all = new ArrayList<>(List.of(settings));
        all.add(text("custom_name", "Custom name", "").group("General"));
        all.add(number("test_range", "Range", 16.0, 1.0, 128.0, 1.0).group("TEST OPTIONS").test());
        all.add(number("test_delay", "Delay (ms)", 100.0, 0.0, 1000.0, 10.0).group("TEST OPTIONS").test());
        all.add(toggle("test_silent", "Silent", false).group("TEST OPTIONS").test());
        all.add(toggle("test_render", "Render", true).group("TEST OPTIONS").test());
        all.add(mode("test_mode", "Mode", "Normal", "Strict", "Silent").group("TEST OPTIONS").test());
        all.add(toggle("test_notify", "Notify", false).group("TEST OPTIONS").test());
        all.add(number("test_ticks", "Ticks", 5.0, 1.0, 40.0, 1.0).group("TEST OPTIONS").test());
        all.add(text("test_text", "Custom text", "").group("TEST OPTIONS").test());
        manager.add(new Module(id, name, description, category, status, all.toArray(Setting[]::new)));
    }

    private static void combat(ModuleManager m) {
        add(m, COMBAT, LIVE, "auto_crystal", "AutoCrystal", "Place and break crystals automatically.",
                number("target_range", "Target range", 6.0, 1.0, 16.0, 0.5),
                number("place_delay", "Place delay (ms)", 120, 0, 1000, 20),
                mode("rotation", "Rotation", "Normal", "Strict", "None"));
        add(m, COMBAT, LIVE, "legacy_crystal", "LegacyCrystal", "Old-style crystal placement logic.",
                number("delay", "Delay (ms)", 150, 0, 1000, 10));
        add(m, COMBAT, LIVE, "anchor_aura", "AnchorAura (Anchor AA)", "Anchor-based aura routine.",
                number("range", "Range", 5.0, 1.0, 12.0, 0.5));
        add(m, COMBAT, LIVE, "bed_aura", "BedAura", "Automated bed placement and breaking.",
                number("range", "Range", 5.0, 1.0, 12.0, 0.5));
        add(m, COMBAT, LIVE, "aura", "Aura (KillAura / Mace)", "Attack nearby targets, including mace hits.",
                number("range", "Range", 3.5, 1.0, 6.0, 0.25),
                toggle("mace", "Mace mode", false));
        add(m, COMBAT, TEST, "criticals", "Criticals", "Force critical attack packets.",
                mode("mode", "Mode", "Packet", "Jump", "MiniJump"));
        add(m, COMBAT, LIVE, "feet_place", "FeetPlace (Surround)", "Surround your feet with obsidian.",
                mode("block", "Block", "Obsidian", "Anvil", "Ender Chest"));
        add(m, COMBAT, LIVE, "auto_armor", "AutoArmor", "Equip the best available armor.",
                number("delay", "Delay (ms)", 100, 0, 1000, 20));
        add(m, COMBAT, LIVE, "auto_totem", "AutoTotem", "Keep a totem in the offhand.",
                number("health", "HP threshold", 18.0, 4.0, 20.0, 1.0));
        add(m, COMBAT, LIVE, "offhand", "Offhand", "Manage offhand items automatically.",
                mode("item", "Item", "Totem", "Shield", "Crystal", "Gapple"));
        add(m, COMBAT, LIVE, "hole_fill", "HoleFill", "Fill nearby holes with blocks.",
                number("radius", "Radius", 4.0, 1.0, 12.0, 1.0));
        add(m, COMBAT, TEST, "self_trap", "SelfTrap", "Surround yourself with obsidian.",
                number("radius", "Radius", 2.0, 1.0, 4.0, 1.0),
                number("height", "Height", 2.0, 1.0, 4.0, 1.0),
                mode("block", "Block", "Obsidian", "Anvil", "Ender Chest"),
                toggle("roof", "Roof", true), toggle("floor", "Floor", false));
        add(m, COMBAT, LIVE, "auto_trap", "AutoTrap", "Trap nearby targets with blocks.",
                number("range", "Range", 5.0, 1.0, 12.0, 0.5));
        add(m, COMBAT, TEST, "auto_web", "AutoWeb", "Web trapped targets.",
                number("range", "Range", 4.0, 1.0, 10.0, 0.5));
        add(m, COMBAT, TEST, "burrow", "Burrow", "Burrow into a block for defense.",
                mode("block", "Block", "Obsidian", "Anvil", "Cobweb"));
        add(m, COMBAT, TEST, "piston_crystal", "PistonCrystal", "Crystal damage through pistons.",
                number("delay", "Delay (ms)", 200, 0, 1000, 20));
        add(m, COMBAT, LIVE, "bow_spam", "BowSpam", "Rapid bow shooting.",
                number("delay", "Delay (ms)", 100, 0, 1000, 20));
        add(m, COMBAT, LIVE, "auto_exp", "AutoEXP", "Automatically use experience bottles.");
        add(m, COMBAT, TEST, "quiver", "Quiver", "Quick bow/arrow swapping.",
                mode("slot", "Slot", "Offhand", "Hotbar"));
        add(m, COMBAT, LIVE, "trigger", "Trigger", "Attack when crosshair passes an entity.",
                number("delay", "Delay (ms)", 80, 0, 1000, 10));
        add(m, COMBAT, LIVE, "reach", "Reach", "Extended interaction reach.",
                number("reach", "Reach", 3.0, 2.5, 8.0, 0.25));
        add(m, COMBAT, LIVE, "hitboxes", "Hitboxes", "Expanded entity hitboxes.",
                number("expand", "Expansion", 0.1, 0.0, 1.0, 0.05));
    }

    private static void movement(ModuleManager m) {
        add(m, MOVEMENT, LIVE, "boat_fly", "BoatFly", "Fly while riding a boat.",
                number("speed", "Speed", 1.5, 0.1, 10.0, 0.1));
        add(m, MOVEMENT, LIVE, "fly", "Fly", "Creative-style flight.",
                number("speed", "Speed", 1.0, 0.1, 10.0, 0.1));
        add(m, MOVEMENT, LIVE, "strafe", "Strafe", "Strafe movement with Safe/Strict modes.",
                mode("mode", "Mode", "Strict", "Safe", "Silent"),
                number("speed", "Speed", 1.0, 0.1, 5.0, 0.1));
        add(m, MOVEMENT, LIVE, "speed", "Speed", "Boost horizontal movement speed.",
                mode("mode", "Mode", "NCP", "AAC", "Strafe"),
                number("speed", "Speed", 1.2, 0.1, 5.0, 0.1));
        add(m, MOVEMENT, LIVE, "step", "Step", "Step up full blocks.",
                number("height", "Height", 1.0, 0.5, 3.0, 0.5));
        add(m, MOVEMENT, LIVE, "reverse_step", "ReverseStep", "Fast downward stepping.",
                number("amount", "Amount", 1.0, 0.1, 5.0, 0.1));
        add(m, MOVEMENT, LIVE, "velocity", "Velocity", "Reduce knockback taken.",
                mode("mode", "Mode", "Cancel", "Reduce", "Custom"),
                number("horizontal", "Horizontal", 0.5, 0.0, 2.0, 0.05));
        add(m, MOVEMENT, LIVE, "no_slow", "NoSlow", "Ignore slow-down from blocks and items.",
                toggle("items", "Items", true), toggle("blocks", "Blocks", true));
        add(m, MOVEMENT, LIVE, "sprint", "Sprint", "Keep sprinting while moving forward.",
                toggle("only_forward", "Forward only", true));
        add(m, MOVEMENT, LIVE, "jesus", "Jesus", "Walk across water surfaces.");
        add(m, MOVEMENT, TEST, "elytra_fly", "ElytraFly", "Gives you more control over your elytra.",
                mode("mode", "Mode", "Vanilla").group("General"),
                toggle("auto_take_off", "Auto Take Off", false).group("General"),
                number("fall_multiplier", "Fall Multiplier", 0.01, 0.0, 1.0, 0.001).group("General"),
                number("horizontal_speed", "Horizontal Speed", 1.941, 0.1, 10.0, 0.01).group("General"),
                number("vertical_speed", "Vertical Speed", 1.42, 0.1, 10.0, 0.01).group("General"),
                number("acceleration", "Acceleration", 0.5, 0.0, 5.0, 0.05).group("General"),
                toggle("stop_in_water", "Stop In Water", true).group("General"),
                toggle("no_unloaded_chunks", "No Unloaded Chunks", true).group("General"),
                toggle("auto_hover", "Auto Hover", true).group("General"),
                toggle("no_crash", "No Crash", true).group("General"),
                toggle("insta_drop", "Insta Drop", false).group("General"),
                toggle("elytra_replace", "Elytra Replace", false).group("Inventory"),
                mode("chest_swap", "Chest Swap", "Never", "On Ground", "Always").group("Inventory"),
                toggle("replenish_fireworks", "Replenish Fireworks", false).group("Inventory"),
                toggle("auto_pilot", "Auto Pilot", false).group("Autopilot"));
        add(m, MOVEMENT, TEST, "packet_fly", "PacketFly", "Packet-based flight.",
                mode("mode", "Mode", "Normal", "Down", "Up"));
        add(m, MOVEMENT, TEST, "phase", "Phase", "Pass through blocks.",
                mode("mode", "Mode", "Vanilla", "Clip", "Noclip"));
        add(m, MOVEMENT, TEST, "clip", "Clip", "Clip through walls.");
        add(m, WORLD, LIVE, "scaffold", "Scaffold", "Automatic bridging.",
                mode("mode", "Mode", "Normal", "Telly", "Safe"),
                number("range", "Range", 1.0, 1.0, 5.0, 1.0));
        add(m, MOVEMENT, TEST, "safe_walk", "SafeWalk", "Stop walking off edges.",
                toggle("only_air", "Only over air", true));
        add(m, MOVEMENT, LIVE, "long_jump", "LongJump", "Extended jump distance.",
                number("boost", "Boost", 1.5, 1.0, 5.0, 0.1));
        add(m, MOVEMENT, LIVE, "high_jump", "HighJump", "Increased jump height.",
                number("height", "Height", 2.0, 1.0, 5.0, 0.5));
        add(m, MOVEMENT, LIVE, "fast_fall", "FastFall", "Increase falling speed.",
                number("multiplier", "Multiplier", 2.0, 1.0, 10.0, 0.5));
        add(m, MOVEMENT, LIVE, "inventory_move", "InventoryMove", "Move while inventory is open.",
                mode("mode", "Mode", "Normal", "Silent"));
        add(m, MOVEMENT, LIVE, "anti_levitation", "AntiLevitation", "Cancel levitation effects.");
    }

    private static void render(ModuleManager m) {
        add(m, WORLD, TEST, "storage_esp", "StorageESP", "Highlight containers with custom colour and 2D/3D boxes.",
                number("range", "Range", 64.0, 8.0, 256.0, 8.0),
                mode("color", "Color", "Orange", "Blue", "Green", "Red", "Purple", "White"),
                mode("dimension", "Dimension", "3D", "2D"),
                toggle("chests", "Chests", true), toggle("barrels", "Barrels", true),
                toggle("shulkers", "Shulkers", true), toggle("hoppers", "Hoppers", true),
                toggle("dispensers", "Dispensers", true));
        add(m, WORLD, TEST, "block_esp", "BlockESP", "Highlight custom block names with 2D/3D boxes.",
                text("block", "Block name", ""),
                number("range", "Range", 64.0, 8.0, 256.0, 8.0),
                mode("color", "Color", "Purple", "Orange", "Blue", "Green", "Red", "White"),
                mode("dimension", "Dimension", "3D", "2D"));
        add(m, RENDER, TEST, "esp", "ESP", "Highlight entities only (players, mobs, crystals).",
                toggle("players", "Players", true), toggle("storage", "Storage", true),
                toggle("spawners", "Spawners", true), number("range", "Range", 64.0, 8.0, 256.0, 8.0));
        add(m, RENDER, TEST, "name_tags", "NameTags", "Player name tags with extra info.",
                toggle("health", "Health", true), toggle("distance", "Distance", true));
        add(m, WORLD, LIVE, "hole_esp", "HoleESP", "Mark nearby holes.");
        add(m, RENDER, TEST, "tracers", "Tracers", "Lines to tracked entities.",
                number("range", "Range", 64.0, 8.0, 256.0, 8.0));
        add(m, RENDER, TEST, "chams", "Chams", "See entities through walls.");
        add(m, RENDER, LIVE, "fullbright", "Fullbright", "Maximum brightness regardless of world light.",
                number("gamma", "Gamma", 1.0, 0.0, 1.0, 0.05),
                toggle("lightmap", "Force lightmap", true));
        add(m, RENDER, TEST, "no_render", "NoRender", "Hide selected world effects.",
                toggle("fire", "Fire", true), toggle("potion", "Potion particles", true));
        add(m, RENDER, TEST, "freecam", "Freecam", "Detach the camera from your body.",
                number("speed", "Speed", 1.0, 0.1, 10.0, 0.1));
        add(m, RENDER, TEST, "free_look", "FreeLook", "Look around without moving your body.");
        add(m, RENDER, PLANNED, "view_model", "ViewModel", "Change item render position.",
                number("x", "X", 0.0, -2.0, 2.0, 0.1), number("y", "Y", 0.0, -2.0, 2.0, 0.1));
        add(m, RENDER, TEST, "hand_animations", "HandAnimations", "Custom hand swing animations.",
                mode("mode", "Mode", "Smooth", "Old", "None"));
        add(m, RENDER, TEST, "block_highlight", "BlockHighlight", "Custom block outline rendering.",
                mode("mode", "Mode", "Normal", "Flat", "Glow"));
        add(m, RENDER, TEST, "break_esp", "BreakESP (CityESP)", "Show blocks being broken by others.");
        add(m, RENDER, TEST, "crystal_chams", "CrystalChams", "Highlight end crystals.");
        add(m, RENDER, TEST, "pop_chams", "PopChams", "Visual effect for crystal pops.");
        add(m, RENDER, TEST, "trajectories", "Trajectories", "Show projectile flight paths.");
        add(m, WORLD, LIVE, "search", "Search", "Highlight chosen blocks nearby.",
                mode("block", "Block", "Diamond Ore", "Ancient Debris", "Chest"));
        add(m, RENDER, PLANNED, "xray", "Xray", "See selected ores through stone.");
        add(m, WORLD, TEST, "ambience", "Ambience", "Control sky, fog and weather.",
                toggle("sky", "Sky", true), toggle("fog", "Fog", false), toggle("weather", "Weather", true));
        add(m, RENDER, PLANNED, "aspect_ratio", "AspectRatio", "Override the display aspect ratio.",
                number("ratio", "Ratio", 1.7778, 0.5, 4.0, 0.1));
        add(m, RENDER, TEST, "zoom", "Zoom", "Hold the zoom key to zoom in.",
                number("fov", "Zoom FOV", 20.0, 5.0, 70.0, 5.0));
        add(m, RENDER, LIVE, "trails", "Trails", "Draw movement trails.",
                number("length", "Length", 20.0, 2.0, 100.0, 2.0));
        add(m, RENDER, TEST, "particles", "Particles", "Custom visual particles.",
                mode("type", "Type", "Rainbow", "Spark", "None"));
    }

    private static void player(ModuleManager m) {
        add(m, WORLD, LIVE, "auto_mine", "AutoMine (SpeedMine / PacketMine)", "Automated mining.",
                mode("mode", "Mode", "Packet", "Speed", "Normal"));
        add(m, PLAYER, TEST, "fast_place", "FastPlace", "Place blocks quickly, including non-interactive blocks.",
                number("delay", "Delay", 0.0, 0.0, 5.0, 1.0),
                mode("blocks", "Blocks", "All", "Non-interactive", "Interactive"),
                toggle("interactive", "Interactive blocks", true).group("Interactive"));
        add(m, WORLD, LIVE, "fast_break", "FastBreak", "Speed up block breaking.",
                number("multiplier", "Multiplier", 2.0, 1.0, 10.0, 0.5));
        add(m, PLAYER, LIVE, "multi_task", "MultiTask", "Place and break at the same time.");
        add(m, PLAYER, LIVE, "no_fall", "NoFall", "Negate fall damage.",
                mode("mode", "Mode", "Packet", "NoGround", "Jump"));
        add(m, PLAYER, TEST, "anti_hunger", "AntiHunger", "Reduce hunger drain while sprinting.",
                toggle("on_ground", "On ground", true));
        add(m, PLAYER, LIVE, "auto_eat", "AutoEat", "Eat when hunger is low.",
                number("hunger", "Hunger", 14.0, 4.0, 20.0, 1.0));
        add(m, PLAYER, LIVE, "replenish", "Replenish (Refill)", "Refill stacks in your hotbar.",
                toggle("food", "Food", true), toggle("blocks", "Blocks", true));
        add(m, PLAYER, TEST, "auto_tool", "AutoTool", "Switch to the best tool for a block.",
                mode("mode", "Mode", "Auto", "Fastest", "Silk Touch"),
                toggle("shears", "Use shears", true));
        add(m, PLAYER, LIVE, "chest_stealer", "ChestStealer", "Quickly take items from containers.",
                number("delay", "Delay (ms)", 50, 0, 500, 10));
        add(m, PLAYER, LIVE, "inventory_cleaner", "InventoryCleaner", "Drop unwanted items.",
                toggle("trash", "Trash items", true));
        add(m, PLAYER, LIVE, "auto_respawn", "AutoRespawn", "Respawn immediately after death.",
                number("delay", "Delay (ms)", 250, 0, 2000, 50));
        add(m, PLAYER, LIVE, "auto_log", "AutoLog", "Disconnect at low health or high lag.",
                number("health", "HP threshold", 6.0, 2.0, 20.0, 1.0),
                toggle("on_lag", "On high ping", false));
        add(m, PLAYER, TEST, "fake_player", "FakePlayer", "Spawn a client-side fake player.",
                mode("mode", "Mode", "Copy", "Custom"));
        add(m, PLAYER, LIVE, "middle_click", "MiddleClick", "Pearl, friend or EXP on middle click.",
                mode("action", "Action", "Pearl", "Friend", "EXP"));
        add(m, PLAYER, TEST, "anti_aim", "AntiAim", "Spin or pitch your view to avoid aimbots.",
                mode("mode", "Mode", "Spin", "Pitch", "Jitter"),
                number("speed", "Speed", 5.0, 0.5, 30.0, 0.5));
    }

    private static void misc(ModuleManager m) {
        add(m, MISC, TEST, "hud_text", "HudText", "Custom text lines on the HUD.",
                text("line_1", "Line 1", ""), text("line_2", "Line 2", ""),
                text("line_3", "Line 3", ""), toggle("enabled", "Show lines", true),
                mode("color", "Color", "White", "Orange", "Purple", "Green", "Blue"));
        add(m, MISC, LIVE, "click_gui", "ClickGUI", "Open the SuperZ module menu (Right Shift).");
        add(m, MISC, LIVE, "hud_editor", "HudEditor", "Move and resize HUD widgets.",
                toggle("grid_snap", "Snap to grid", true));
        add(m, MISC, LIVE, "colors", "Colors", "Dragon Ball theme customization.",
                mode("theme", "Theme", "Super Saiyan", "Super Saiyan Blue", "Ultra Instinct", "Kaioken", "Scouter", "Destroyer"));
        add(m, MISC, LIVE, "notifications", "Notifications", "Show module toggle messages.",
                number("duration", "Duration (ms)", 2200, 500, 6000, 100));
        add(m, MISC, TEST, "capes", "Capes", "Procedural colour cape behind players.",
                mode("cape", "Cape", "Super Saiyan", "Super Saiyan Blue", "Ultra Instinct", "None"),
                toggle("self", "Self only", false));
        add(m, MISC, PLANNED, "discord_rpc", "DiscordRPC", "Show SuperZ status in Discord.");
        add(m, MISC, PLANNED, "ping_spoof", "PingSpoof", "Delay or spoof server ping.",
                number("delay", "Delay (ms)", 100, 0, 2000, 50));
        add(m, MISC, TEST, "timer", "Timer", "Change the game tick rate.",
                number("speed", "Speed", 1.0, 0.1, 5.0, 0.1));
        add(m, MISC, PLANNED, "blink", "Blink", "Hold and release packets in a burst.",
                number("delay", "Delay (ms)", 200, 0, 2000, 50));
        add(m, MISC, PLANNED, "xcarry", "XCarry", "Use the crafting slots as storage.");
        add(m, MISC, TEST, "portal_godmode", "PortalGodMode", "Avoid portal damage.");
        add(m, MISC, LIVE, "anti_afk", "AntiAFK", "Periodically move so you stay active.",
                number("interval", "Interval (s)", 30.0, 2.0, 300.0, 2.0),
                toggle("jump", "Jump", true), toggle("swing", "Swing", true));
        add(m, MISC, LIVE, "spammer", "Spammer", "Send chat messages on a timer.",
                number("delay", "Delay (s)", 10.0, 1.0, 120.0, 1.0),
                mode("mode", "Mode", "Normal", "Bypass"));
        add(m, MISC, TEST, "chat_suffix", "ChatSuffix", "Append a custom text line to outgoing chat.",
                text("suffix_text", "Suffix text", ""));
        add(m, MISC, TEST, "visual_range", "VisualRange", "Render distant entities.",
                number("range", "Range", 256.0, 64.0, 1024.0, 32.0));
        add(m, MISC, TEST, "sound_effects", "SoundEffects", "Add sounds for client events.",
                toggle("toggle", "Toggle sound", true));
        add(m, MISC, PLANNED, "auto_reconnect", "AutoReconnect", "Rejoin after disconnects.",
                number("delay", "Delay (s)", 5.0, 1.0, 60.0, 1.0));
        add(m, MISC, PLANNED, "packet_logger", "PacketLogger", "Log incoming and outgoing packets.",
                toggle("incoming", "Incoming", true), toggle("outgoing", "Outgoing", false));
    }
}
