package com.donutspoofer.mixin;

import com.donutspoofer.SpooferConfig;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin {

    @ModifyVariable(
        method = "renderItem(Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/render/model/json/ModelTransformationMode;IILnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
        at = @At("HEAD"),
        argsOnly = true
    )
    private ItemStack spoofElytraModel(ItemStack stack) {
        if (SpooferConfig.fakeElytra && stack.isOf(Items.COPPER_CHESTPLATE)) {
            ItemStack elytra = new ItemStack(Items.ELYTRA);
            elytra.addEnchantment(Enchantments.UNBREAKING, 3);
            elytra.addEnchantment(Enchantments.MENDING, 1);
            return elytra;
        }
        return stack;
    }
}
