package com.donutspoofer.mixin;

import com.donutspoofer.SpooferConfig;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInventory.class)
public class PlayerInventoryMixin {

    @Inject(method = "getArmorStack", at = @At("RETURN"), cancellable = true)
    private void spoofChestArmorHud(int slot, CallbackInfoReturnable<ItemStack> cir) {
        if (!SpooferConfig.fakeElytra) return;
        if (slot != 2) return; // 2 = chest slot

        ItemStack stack = cir.getReturnValue();
        if (stack != null && stack.isOf(Items.COPPER_CHESTPLATE)) {
            ItemStack elytra = new ItemStack(Items.ELYTRA);
            elytra.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
            cir.setReturnValue(elytra);
        }
    }
}
