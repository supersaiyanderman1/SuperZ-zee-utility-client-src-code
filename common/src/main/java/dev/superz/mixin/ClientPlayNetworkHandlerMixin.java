package dev.superz.mixin;

import dev.superz.config.Config;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Appends the user-configured chat suffix to outgoing chat messages. */
@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {

    @ModifyVariable(method = "sendChatMessage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private String superz$appendChatSuffix(String message) {
        if (!Config.chatSuffixEnabled || Config.chatSuffix.isBlank()) return message;
        return message + " " + Config.chatSuffix.trim();
    }
}
