package dev.superz.mixin;

import dev.superz.ui.CustomMainMenuScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the vanilla title screen with the SuperZ launch intro, so the game opens
 * on a big glowing "SUPERZ" title instead of the Mojang main menu.
 */
@Mixin(MinecraftClient.class)
public abstract class SuperZMinecraftClientMixin {

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void superz$onSetScreen(Screen screen, CallbackInfo ci) {
        if (screen == null) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null) {
                ci.cancel();
                client.currentScreen = new CustomMainMenuScreen();
            }
        }
    }
}
