package com.donutspoofer.mixin;

import com.donutspoofer.SpooferConfig;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin {

    @ModifyVariable(
        method = "renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;IILnet/minecraft/client/render/model/BakedModel;)V",
        at = @At("HEAD"),
        argsOnly = true
    )
    private ItemStack spoofElytraModel(ItemStack stack) {
        if (SpooferConfig.fakeElytra && stack.isOf(Items.COPPER_CHESTPLATE)) {
            // Return a fake Elytra stack so the game renders the Elytra model instead
            return new ItemStack(Items.ELYTRA);
        }
        return stack;
    }
}
