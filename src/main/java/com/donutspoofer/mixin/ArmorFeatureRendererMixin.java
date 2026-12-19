package com.donutspoofer.mixin;

import com.donutspoofer.SpooferConfig;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmorFeatureRenderer.class)
public class ArmorFeatureRendererMixin {

    @Inject(method = "renderArmor", at = @At("HEAD"), cancellable = true)
    private void cancelCopperArmor(MatrixStack matrices, OrderedRenderCommandQueue queue,
                                   ItemStack stack, EquipmentSlot slot, int light,
                                   BipedEntityRenderState state, CallbackInfo ci) {
        if (!SpooferConfig.fakeElytra) return;
        if (slot != EquipmentSlot.CHEST) return;
        if (stack.isOf(Items.COPPER_CHESTPLATE) || stack.isOf(Items.ELYTRA)) {
            ci.cancel();
        }
    }
}
