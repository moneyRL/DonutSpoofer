package com.donutspoofer.mixin;

import com.donutspoofer.PlayerBalanceTracker;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatHud.class)
public class ChatHudMixin {

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;)V", at = @At("HEAD"), require = 0)
    private void onAddMessage(Text message, CallbackInfo ci) {
        if (message != null) {
            PlayerBalanceTracker.updateFromChat(Formatting.strip(message.getString()));
        }
    }

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/SignedMessage;Lnet/minecraft/network/message/MessageType$Parameters;I)V", at = @At("HEAD"), require = 0)
    private void onAddMessageFull(Text message, Object signedMessage, Object params, int ticks, CallbackInfo ci) {
        if (message != null) {
            PlayerBalanceTracker.updateFromChat(Formatting.strip(message.getString()));
        }
    }
}
