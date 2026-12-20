package com.donutspoofer.mixin;

import com.donutspoofer.FakeElytraManager;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityElytraMixin {

    @Unique
    private int lumen$tickCounter = 0;

    @Unique
    private boolean lumen$lastGliding = false;

    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void lumen$debugFlightState(CallbackInfo ci) {
        ClientPlayerEntity self = (ClientPlayerEntity) (Object) this;

        boolean gliding = self.isGliding();
        if (gliding != lumen$lastGliding) {
            System.out.println("[Lumen] gliding changed to " + gliding
                    + " (fakeGliding=" + FakeElytraManager.isFakeGliding() + ")");
            lumen$lastGliding = gliding;
        }

        lumen$tickCounter++;
        if (lumen$tickCounter % 100 != 0) return;

        ItemStack chest = self.getEquippedStack(EquipmentSlot.CHEST);
        System.out.println("[Lumen] flight state: fakeElytraEnabled=" + SpooferConfig.fakeElytra
                + " chestIsElytra=" + chest.isOf(Items.ELYTRA)
                + " chestIsCopper=" + chest.isOf(Items.COPPER_CHESTPLATE)
                + " onGround=" + self.isOnGround()
                + " gliding=" + gliding
                + " fakeGliding=" + FakeElytraManager.isFakeGliding()
                + " velY=" + self.getVelocity().y);
    }
}
