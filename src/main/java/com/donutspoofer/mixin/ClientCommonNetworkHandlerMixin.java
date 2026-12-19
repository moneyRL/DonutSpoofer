package com.donutspoofer.mixin;

import com.donutspoofer.FakeElytraManager;
import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientCommonNetworkHandler.class)
public class ClientCommonNetworkHandlerMixin {

    @Inject(method = "sendPacket", at = @At("HEAD"), cancellable = true)
    private void cancelMovementWhileFakeGliding(Packet<?> packet, CallbackInfo ci) {
        if (!FakeElytraManager.isFakeGliding()) return;

        if (packet instanceof PlayerMoveC2SPacket) {
            ci.cancel();
            return;
        }

        if (packet instanceof ClientCommandC2SPacket cmd) {
            if (cmd.getMode() == ClientCommandC2SPacket.Mode.START_FALL_FLYING) {
                ci.cancel();
            }
            return;
        }

        if (packet instanceof PlayerInteractItemC2SPacket) {
            ci.cancel();
        }
    }
}
