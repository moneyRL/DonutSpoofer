package com.donutspoofer.mixin;

import com.donutspoofer.SpooferConfig;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemModelManager.class)
public class ItemRendererMixin {

    @ModifyVariable(
        method = "update",
        at = @At("HEAD"),
        argsOnly = true
    )
    private ItemStack spoofElytraModel(ItemStack stack) {
        if (SpooferConfig.fakeElytra && stack.isOf(Items.COPPER_CHESTPLATE)) {
            // Return a fake Elytra stack so the game fetches the Elytra model
            return new ItemStack(Items.ELYTRA);
        }
        return stack;
    }
}
