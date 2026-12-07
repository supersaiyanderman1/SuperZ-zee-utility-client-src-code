package dev.superz.core;

import dev.superz.SuperZ;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.CameraOverride;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

/**
 * Behaviour for the rest of the 0.1 catalogue. Everything is applied from the
 * client tick loop; there are no shaders, packets or mixin-only tricks, so the
 * implementations are intentionally straightforward and easy to audit.
 */
public final class FeatureRuntime {
    private static long lastAttack;
    private static long lastUse;
    private static long lastMiddle;
    private static boolean middleDown;
    private static float originalStepHeight = -1;
    private static boolean camOverride;
    private static int trapDone;
    private static int originalViewDistance = -1;
    private static boolean fakeSpawned;

    private FeatureRuntime() { }

    public static void apply(MinecraftClient client, Module module) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null) return;
        long now = System.currentTimeMillis();
        switch (module.id()) {
            /* ---------------------------------------------------------- COMBAT */
            case "aura", "reach", "hitboxes" -> {
                double range = module.number("range", module.id().equals("aura") ? 3.5 : 4.0);
                if (module.id().equals("hitboxes")) range += module.number("expand", 0.1) * 2;
                if (module.id().equals("aura") && !client.options.attackKey.isPressed()) break;
                if (now - lastAttack < (module.id().equals("aura") ? 220 : 180)) break;
                Entity target = nearestPlayer(client, player, range);
                if (target != null) {
                    lastAttack = now;
                    client.interactionManager.attackEntity(player, target);
                    if (SuperZ.MODULES.isEnabled("criticals")) player.addCritParticles(target);
                }
            }
            case "auto_crystal", "legacy_crystal", "anchor_aura", "bed_aura" -> {
                if (now - lastAttack < 420) break;
                Entity crystal = null;
                double best = module.number("range", 6.0);
                for (Entity entity : client.world.getEntities()) {
                    if (!(entity instanceof EndCrystalEntity)) continue;
                    double d = distance(player, entity);
                    if (d < best) { best = d; crystal = entity; }
                }
                if (crystal != null) {
                    lastAttack = now;
                    client.interactionManager.attackEntity(player, crystal);
                }
            }
            case "criticals" -> {
                if (client.options.attackKey.isPressed() && client.crosshairTarget instanceof EntityHitResult hit
                        && now - lastAttack > 220) {
                    lastAttack = now;
                    player.addCritParticles(hit.getEntity());
                }
            }
            case "trigger" -> {
                if (client.crosshairTarget instanceof EntityHitResult hit && now - lastAttack > 160) {
                    lastAttack = now;
                    client.interactionManager.attackEntity(player, hit.getEntity());
                }
            }
            case "bow_spam", "auto_exp" -> {
                if (now - lastUse < module.number("delay", 200.0)) break;
                String wanted = module.id().equals("bow_spam") ? "bow" : "experience_bottle";
                int slot = findHotbar(player, wanted);
                if (slot < 0) break;
                player.getInventory().setSelectedSlot(slot);
                lastUse = now;
                client.interactionManager.interactItem(player, Hand.MAIN_HAND);
            }
            case "quiver" -> {
                if (findHotbar(player, "bow") < 0) break;
                int arrows = findHotbar(player, "arrow");
                if (arrows >= 0) {
                    int sync = player.currentScreenHandler.syncId;
                    client.interactionManager.clickSlot(sync, 37 + arrows, 9,
                            SlotActionType.SWAP, player);
                }
            }
            case "auto_armor" -> equipArmor(client, player);
            case "auto_totem", "offhand" -> {
                String wanted = module.id().equals("auto_totem") ? "totem" : module.mode("item", "Totem").toLowerCase();
                ItemStack offhand = player.getInventory().getStack(9);
                if (offhand.getName().getString().toLowerCase().contains(wanted)) break;
                int source = findInventory(player, wanted);
                if (source < 0) break;
                client.interactionManager.clickSlot(player.currentScreenHandler.syncId,
                        toContainerSlot(source), 0, SlotActionType.PICKUP, player);
                client.interactionManager.clickSlot(player.currentScreenHandler.syncId,
                        9, 0, SlotActionType.PICKUP, player);
            }
            case "feet_place" -> {
                if (now - lastUse < 350) break;
                BlockPos below = new BlockPos((int) player.getX(), (int) (player.getY() - 1.0), (int) player.getZ());
                if (placeBlock(client, below, module.mode("block", "Obsidian"))) lastUse = now;
            }
            case "hole_fill" -> {
                if (now - lastUse < 250) break;
                int radius = (int) module.number("radius", 4.0);
                BlockPos base = new BlockPos((int) player.getX(), (int) (player.getY() - 1.0), (int) player.getZ());
                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        BlockPos pos = base.add(dx, 0, dz);
                        if (!client.world.getBlockState(pos).isAir()) continue;
                        if (placeBlock(client, pos, "obsidian")) { lastUse = now; return; }
                    }
                }
            }
            case "self_trap" -> {
                if (trapDone == 1) break;
                BlockPos base = new BlockPos((int) player.getX(), (int) player.getY(), (int) player.getZ());
                for (BlockPos pos : new BlockPos[]{
                        base.north(), base.south(), base.east(), base.west(), base.up()}) {
                    placeBlock(client, pos, "obsidian");
                }
                trapDone = 1;
            }
            case "auto_trap" -> {
                if (now - lastUse < 1200) break;
                Entity target = nearestPlayer(client, player,module.number("range", 5.0));
                if (target == null) break;
                BlockPos base = new BlockPos((int) target.getX(), (int) target.getY(), (int) target.getZ());
                for (BlockPos pos : new BlockPos[]{
                        base.north(), base.south(), base.east(), base.west(), base.up()}) {
                    placeBlock(client, pos, "obsidian");
                }
                lastUse = now;
            }
            case "burrow" -> {
                if (trapDone == 2) break;
                if (placeBlock(client, new BlockPos((int) player.getX(), (int) player.getY(), (int) player.getZ()),
                        module.mode("block", "Obsidian"))) trapDone = 2;
            }
            case "fullbright" -> {
                // Gamma + maxed lightmap texture = true fullbright in every dimension.
                client.options.getGamma().setValue(1.0);
                if (module.flag("lightmap", true)) {
                    LightmapTextureManager lightmap = client.gameRenderer.getLightmapTextureManager();
                    if (lightmap != null) lightmap.update(1.0f);
                }
            }
            case "auto_web" -> {
                if (now - lastUse < 600) break;
                Entity target = nearestPlayer(client, player, module.number("range", 4.0));
                if (target == null) break;
                BlockPos base = new BlockPos((int) target.getX(), (int) target.getY(), (int) target.getZ());
                for (BlockPos pos : new BlockPos[]{base, base.up(), base.north(), base.south(), base.east(), base.west()}) {
                    placeBlock(client, pos, "web");
                }
                lastUse = now;
            }
            case "piston_crystal" -> {
                if (now - lastUse < module.number("delay", 200.0)) break;
                Entity crystal = nearestCrystal(client, player, 6.0);
                if (crystal != null) {
                    client.interactionManager.attackEntity(player, crystal);
                    lastUse = now;
                }
            }

            /* -------------------------------------------------------- MOVEMENT */
            case "fly", "packet_fly" -> {
                float speed = (float) module.number("speed", 1.0);
                player.getAbilities().allowFlying = true;
                player.getAbilities().flying = true;
                player.getAbilities().setFlySpeed(0.05f * speed);
                if (module.id().equals("packet_fly")) {
                    if (client.options.jumpKey.isPressed()) player.addVelocity(0, 0.12 * speed, 0);
                    if (client.options.sneakKey.isPressed()) player.addVelocity(0, -0.12 * speed, 0);
                }
            }
            case "boat_fly" -> {
                if (player.getVehicle() == null || !client.options.jumpKey.isPressed()) break;
                player.addVelocity(0, 0.05 * module.number("speed", 1.5), 0);
            }
            case "strafe" -> {
                double s = module.number("speed", 1.0);
                if (client.options.leftKey.isPressed()) player.addVelocity(-0.03 * s, 0, 0);
                if (client.options.rightKey.isPressed()) player.addVelocity(0.03 * s, 0, 0);
            }
            case "speed" -> {
                if (!client.options.forwardKey.isPressed() || !player.isOnGround()) break;
                double s = module.number("speed", 1.2) * 0.02;
                Vec3d look = player.getRotationVec(1.0f);
                player.addVelocity(look.x * s, 0, look.z * s);
            }
            case "reverse_step" -> {
                if (!player.isOnGround() || !client.options.forwardKey.isPressed()) break;
                player.addVelocity(0, -0.05 * module.number("amount", 1.0), 0);
            }
            case "velocity" -> {
                if (client.options.forwardKey.isPressed() || client.options.leftKey.isPressed()
                        || client.options.rightKey.isPressed() || client.options.backKey.isPressed()) break;
                Vec3d v = player.getVelocity();
                double keep = module.mode("mode", "Cancel").equals("Reduce")
                        ? module.number("horizontal", 0.5) : 0.0;
                player.setVelocity(v.x * keep, v.y, v.z * keep);
            }
            case "no_slow" -> {
                if (!player.isUsingItem() && !player.isTouchingWater()) break;
                Vec3d v = player.getVelocity();
                if (v.horizontalLength() > 0.05) {
                    player.setVelocity(v.x * 1.08, v.y, v.z * 1.08);
                }
            }
            case "jesus" -> {
                if (!player.isTouchingWater() || client.options.jumpKey.isPressed()) break;
                player.setSwimming(false);
                if (player.getY() < 0.4 + Math.floor(player.getY())) player.addVelocity(0, 0.05, 0);
            }
            case "elytra_fly" -> {
                if (!player.isGliding()) break;
                Vec3d look = player.getRotationVec(1.0f);
                double s = 0.02 * module.number("speed", 1.5);
                player.addVelocity(look.x * s, look.y * s * 0.5, look.z * s);
            }
            case "phase", "clip" -> player.noClip = true;
            case "scaffold" -> {
                if (!client.options.jumpKey.isPressed() || now - lastUse < 120) break;
                BlockPos below = new BlockPos((int) player.getX(), (int) (player.getY() - 1.0), (int) player.getZ());
                if (placeBlock(client, below, "obsidian")) lastUse = now;
            }
            case "safe_walk" -> {
                if (!client.options.forwardKey.isPressed() || !player.isOnGround()) break;
                Vec3d look = player.getRotationVec(1.0f);
                BlockPos ahead = new BlockPos((int) (player.getX() + look.x), (int) (player.getY() - 1.0),
                        (int) (player.getZ() + look.z));
                if (client.world.getBlockState(ahead).isAir()) {
                    Vec3d v = player.getVelocity();
                    player.setVelocity(0, v.y, 0);
                }
            }
            case "long_jump", "high_jump" -> {
                if (!client.options.jumpKey.isPressed() || !player.isOnGround()) break;
                double s = module.number(module.id().equals("long_jump") ? "boost" : "height", 1.5);
                Vec3d look = player.getRotationVec(1.0f);
                if (module.id().equals("long_jump")) player.addVelocity(look.x * 0.12 * s, 0, look.z * 0.12 * s);
                else player.addVelocity(0, 0.12 * s, 0);
            }
            case "fast_fall" -> {
                if (!player.isOnGround() && client.options.sneakKey.isPressed()) {
                    player.addVelocity(0, -0.02 * module.number("multiplier", 2.0), 0);
                }
            }
            case "inventory_move" -> {
                if (!(client.currentScreen instanceof HandledScreen)) break;
                long window = client.getWindow().getHandle();
                if (GLFW.glfwGetKey(window, GLFW.GLFW_KEY_W) == GLFW.GLFW_PRESS) {
                    Vec3d look = player.getRotationVec(1.0f);
                    player.addVelocity(look.x * 0.02, 0, look.z * 0.02);
                }
            }
            case "anti_levitation" -> player.removeStatusEffect(StatusEffects.LEVITATION);
            case "step" -> {
                if (originalStepHeight < 0) originalStepHeight = player.getStepHeight();
                setField(player, "stepHeight", (float) module.number("height", 1.0));
            }

            /* ---------------------------------------------------------- PLAYER */
            case "auto_mine", "fast_break", "multi_task" -> {
                if (!(client.crosshairTarget instanceof BlockHitResult hit)) break;
                client.interactionManager.updateBlockBreakingProgress(hit.getBlockPos(), hit.getSide());
            }
            case "fast_place" -> {
                if (!(client.crosshairTarget instanceof BlockHitResult hit)
                        || !client.options.useKey.isPressed() || now - lastUse < 100) break;
                lastUse = now;
                client.interactionManager.interactBlock(player, Hand.MAIN_HAND, hit);
            }
            case "no_fall" -> {
                if (!player.isOnGround() && player.fallDistance > 1.0) player.fallDistance = 0;
            }
            case "anti_hunger" -> setField(player.getHungerManager(), "exhaustion", 0.0f);
            case "auto_eat" -> {
                if (player.getHungerManager().getFoodLevel() > module.number("hunger", 14.0)
                        || now - lastUse < 900) break;
                int slot = findFood(player);
                if (slot < 0) break;
                player.getInventory().setSelectedSlot(slot);
                lastUse = now;
                client.interactionManager.interactItem(player, Hand.MAIN_HAND);
            }
            case "replenish" -> {
                if (now - lastUse < 500) break;
                for (int hotbar = 0; hotbar < 9; hotbar++) {
                    ItemStack stack = player.getInventory().getStack(hotbar);
                    if (stack.isEmpty() || stack.getCount() > 1) continue;
                    int source = findMatchingInMain(player, stack);
                    if (source < 0) continue;
                    client.interactionManager.clickSlot(player.currentScreenHandler.syncId,
                            toContainerSlot(source), hotbar, SlotActionType.SWAP, player);
                    lastUse = now;
                    return;
                }
            }
            case "auto_tool" -> {
                if (!(client.crosshairTarget instanceof BlockHitResult hit)) break;
                String block = client.world.getBlockState(hit.getBlockPos()).getBlock()
                        .getName().getString().toLowerCase();
                String tool = block.contains("dirt") || block.contains("sand") || block.contains("gravel")
                        ? "shovel" : (block.contains("log") || block.contains("wood") ? "axe" : "pickaxe");
                int slot = findHotbar(player, tool);
                if (slot >= 0) player.getInventory().setSelectedSlot(slot);
            }
            case "chest_stealer" -> {
                if (!(client.currentScreen instanceof HandledScreen)
                        || now - lastUse < 80) break;
                HandledScreen<?> screen = (HandledScreen<?>) client.currentScreen;
                int slots = screen.getScreenHandler().slots.size();
                for (int i = 0; i < Math.min(slots, 27); i++) {
                    ItemStack stack = screen.getScreenHandler().getSlot(i).getStack();
                    if (stack.isEmpty()) continue;
                    client.interactionManager.clickSlot(screen.getScreenHandler().syncId,
                            i, 0, SlotActionType.QUICK_MOVE, player);
                    lastUse = now;
                    return;
                }
            }
            case "inventory_cleaner" -> {
                if (now - lastUse < 200) break;
                int slot = findJunk(player);
                if (slot < 0) break;
                client.interactionManager.clickSlot(player.currentScreenHandler.syncId,
                        toContainerSlot(slot), 1, SlotActionType.THROW, player);
                lastUse = now;
            }
            case "middle_click" -> {
                boolean down = GLFW.glfwGetMouseButton(client.getWindow().getHandle(),
                        GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;
                if (!down || middleDown) { middleDown = down; break; }
                middleDown = true;
                lastMiddle = now;
                String action = module.mode("action", "Pearl");
                if (action.equals("Pearl")) {
                    int slot = findHotbar(player, "ender_pearl");
                    if (slot >= 0) {
                        player.getInventory().setSelectedSlot(slot);
                        client.interactionManager.interactItem(player, Hand.MAIN_HAND);
                    }
                } else if (action.equals("EXP")) {
                    int slot = findHotbar(player, "experience_bottle");
                    if (slot >= 0) {
                        player.getInventory().setSelectedSlot(slot);
                        client.interactionManager.interactItem(player, Hand.MAIN_HAND);
                    }
                }
                SuperZ.NOTIFICATIONS.add("MiddleClick: " + action + " (t=" + lastMiddle + ")",
                        module.category().color());
            }
            case "anti_aim" -> {
                String mode = module.mode("mode", "Spin");
                float speed = (float) module.number("speed", 5.0);
                if (mode.equals("Spin")) player.setYaw(player.getYaw() + speed);
                else if (mode.equals("Pitch")) player.setPitch(Math.max(-85, Math.min(85, player.getPitch() + speed)));
                else player.setYaw(player.getYaw() + (Math.random() > 0.5 ? speed : -speed));
            }
            case "timer" -> setField(client.getRenderTickCounter(), "tickTime",
                    (1000.0f / 60.0f) / (float) module.number("speed", 1.0));
            case "freecam", "free_look" -> {
                if (!camOverride) {
                    Vec3d look = player.getRotationVec(1.0f);
                    client.gameRenderer.setCameraOverride(
                            new CameraOverride(new Vector3f((float) look.x, (float) look.y, (float) look.z)));
                    camOverride = true;
                }
            }
            case "ambience" -> {
                if (module.flag("sky", true)) client.options.getGamma().setValue(1.0);
            }
            case "hand_animations" -> {
                if (now - lastUse > 900) {
                    lastUse = now;
                    player.swingHand(Hand.MAIN_HAND);
                }
            }
            case "no_render" -> {
                if (module.flag("fire", true)) dev.superz.config.Config.showInfo = false;
            }
            case "visual_range" -> {
                if (originalViewDistance < 0) originalViewDistance = client.options.getViewDistance().getValue();
                client.options.getViewDistance().setValue(
                        Math.max(originalViewDistance, Math.min(32, (int) (module.number("range", 256.0) / 16.0))));
            }
            case "portal_godmode" -> player.getAbilities().invulnerable = true;
            case "fake_player" -> {
                if (fakeSpawned) break;
                try {
                    Entity fake = EntityType.PLAYER.create(client.world, SpawnReason.NATURAL);
                    fake.setPosition(player.getX() + 2, player.getY(), player.getZ());
                    client.world.addEntity(fake);
                    fakeSpawned = true;
                } catch (Throwable ignored) {
                    // Some mappings require a GameProfile; skip rather than crash.
                }
            }
            default -> { }
        }
    }

    /** Resets per-toggle state when a module is switched on. */
    public static void enable(MinecraftClient client, Module module) {
        switch (module.id()) {
            case "self_trap", "burrow" -> trapDone = 0;
            case "freecam", "free_look" -> camOverride = false;
            case "fake_player" -> fakeSpawned = false;
            default -> { }
        }
    }

    /** Called when a module is switched off so temporary state is restored. */
    public static void disable(MinecraftClient client, Module module) {
        switch (module.id()) {
            case "fly", "packet_fly" -> {
                if (client.player != null) {
                    client.player.getAbilities().flying = false;
                    client.player.getAbilities().setFlySpeed(0.05f);
                }
            }
            case "phase", "clip" -> {
                if (client.player != null) client.player.noClip = false;
            }
            case "step" -> {
                if (client.player != null && originalStepHeight >= 0) {
                    setField(client.player, "stepHeight", originalStepHeight);
                    originalStepHeight = -1;
                }
            }
            case "freecam", "free_look" -> {
                client.gameRenderer.setCameraOverride(null);
                camOverride = false;
            }
            case "ambience" -> client.options.getGamma().setValue(0.0);
            case "fullbright" -> {
                LightmapTextureManager lightmap = client.gameRenderer.getLightmapTextureManager();
                if (lightmap != null) lightmap.update(0.0f);
            }
            case "no_render" -> dev.superz.config.Config.showInfo = true;
            case "visual_range" -> {
                if (originalViewDistance >= 0) {
                    client.options.getViewDistance().setValue(originalViewDistance);
                    originalViewDistance = -1;
                }
            }
            case "portal_godmode" -> {
                if (client.player != null) client.player.getAbilities().invulnerable = false;
            }
            case "fake_player" -> fakeSpawned = false;
            case "timer" -> setField(client.getRenderTickCounter(), "tickTime", 1000.0f / 60.0f);
            case "self_trap", "burrow" -> trapDone = 0;
            default -> { }
        }
    }

    private static Module module(String id) {
        return SuperZ.MODULES.find(id);
    }

    private static double distance(Entity a, Entity b) {
        return Math.sqrt(Math.pow(a.getX() - b.getX(), 2)
                + Math.pow(a.getY() - b.getY(), 2) + Math.pow(a.getZ() - b.getZ(), 2));
    }

    private static Entity nearestPlayer(MinecraftClient client, Entity source, double range) {
        Entity best = null;
        double distance = range;
        for (Entity entity : client.world.getEntities()) {
            if (!(entity instanceof PlayerEntity) || entity == source) continue;
            double d = distance(source, entity);
            if (d < distance) { distance = d; best = entity; }
        }
        return best;
    }

    private static Entity nearestCrystal(MinecraftClient client, Entity source, double range) {
        Entity best = null;
        double distance = range;
        for (Entity entity : client.world.getEntities()) {
            if (!(entity instanceof EndCrystalEntity)) continue;
            double d = distance(source, entity);
            if (d < distance) { distance = d; best = entity; }
        }
        return best;
    }

    private static int findHotbar(PlayerEntity player, String name) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getName().getString().toLowerCase().contains(name)) return i;
        }
        return -1;
    }

    private static int findInventory(PlayerEntity player, String name) {
        for (int i = 9; i < 36; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getName().getString().toLowerCase().contains(name)) return i;
        }
        return -1;
    }

    private static int toContainerSlot(int inventorySlot) {
        return inventorySlot >= 9 ? inventorySlot + 1 : inventorySlot;
    }

    private static boolean placeBlock(MinecraftClient client, BlockPos pos, String name) {
        ClientPlayerEntity player = client.player;
        if (player == null || !client.world.getBlockState(pos).isAir()) return false;
        int slot = findHotbar(player, name.toLowerCase());
        if (slot < 0) return false;
        player.getInventory().setSelectedSlot(slot);
        Vec3d hitPos = new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
        client.interactionManager.interactBlock(player, Hand.MAIN_HAND,
                new BlockHitResult(hitPos, Direction.UP, pos, false));
        return true;
    }

    private static void equipArmor(MinecraftClient client, PlayerEntity player) {
        if (System.currentTimeMillis() - lastUse < 400) return;
        int sync = player.currentScreenHandler.syncId;
        String[] parts = {"helmet", "chestplate", "leggings", "boots"};
        for (int i = 0; i < parts.length; i++) {
            if (!player.getInventory().getStack(5 - i).isEmpty()) continue;
            int source = findInventory(player, parts[i]);
            if (source < 0) continue;
            client.interactionManager.clickSlot(sync, toContainerSlot(source), 0,
                    SlotActionType.PICKUP, player);
            client.interactionManager.clickSlot(sync, 8 - i, 0, SlotActionType.PICKUP, player);
            lastUse = System.currentTimeMillis();
            return;
        }
    }

    private static int findFood(PlayerEntity player) {
        for (int i = 0; i < 9; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.get(DataComponentTypes.FOOD) != null) return i;
        }
        return -1;
    }

    private static int findMatchingInMain(PlayerEntity player, ItemStack target) {
        for (int i = 9; i < 36; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (!stack.isEmpty() && stack.getItem() == target.getItem()
                    && stack.getCount() > target.getCount()) return i;
        }
        return -1;
    }

    private static int findJunk(PlayerEntity player) {
        for (int i = 9; i < 36; i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isEmpty()) continue;
            String name = stack.getName().getString().toLowerCase();
            if (name.contains("dirt") || name.contains("cobblestone") || name.contains("gravel")
                    || name.contains("flint")) return i;
        }
        return -1;
    }

    private static void setField(Object target, String name, float value) {
        // stepHeight and similar fields are declared on a superclass of the runtime
        // entity, so a plain getDeclaredField() silently disabled these modules.
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                java.lang.reflect.Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                field.setFloat(target, value);
                return;
            } catch (ReflectiveOperationException ignored) {
                // Keep searching the hierarchy.
            }
        }
    }
}
