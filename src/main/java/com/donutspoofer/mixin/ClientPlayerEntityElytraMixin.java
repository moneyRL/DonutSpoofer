package com.donutspoofer.mixin;

import com.donutspoofer.SpooferConfig;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityElytraMixin {

    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void lumen$tryStartFakeElytra(CallbackInfo ci) {
        if (!SpooferConfig.fakeElytra) return;

        ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;
        if (self.isOnGround()) return;
        if (self.isGliding()) return;

        if (self.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.COPPER_CHESTPLATE)
                || self.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)) {
            self.tryToStartFallFlying();
        }
    }
}
