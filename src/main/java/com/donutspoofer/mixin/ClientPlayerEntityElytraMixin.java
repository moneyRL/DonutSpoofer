package com.donutspoofer.mixin;

import com.donutspoofer.SpooferConfig;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityElytraMixin {

    @Inject(
        method = "tickMovement",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/entity/EquipmentSlot;CHEST:Lnet/minecraft/entity/EquipmentSlot;"
        ),
        slice = @Slice(
            from = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;isClimbing()Z"),
            to = @At(value = "INVOKE", target = "Lnet/minecraft/client/network/ClientPlayerEntity;checkFallFlying()Z")
        ),
        allow = 1
    )
    private void lumen$forceCheckFallFlying(CallbackInfo ci) {
        if (!SpooferConfig.fakeElytra) return;

        ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
        if (self.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.COPPER_CHESTPLATE)
                || self.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
            self.checkFallFlying();
        }
    }
}
