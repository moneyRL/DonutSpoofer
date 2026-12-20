package com.donutspoofer.mixin;

import com.donutspoofer.SpooferConfig;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {

    @Inject(method = "canGlide", at = @At("HEAD"), cancellable = true)
    private void spoofCanGlide(CallbackInfoReturnable<Boolean> cir) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        if (SpooferConfig.fakeElytra
                && self.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.COPPER_CHESTPLATE)) {
            cir.setReturnValue(true);
        }
    }
}
