package com.donutspoofer.mixin;

import com.donutspoofer.SpooferConfig;
import com.donutspoofer.ui.CustomSkinRenderer;
import com.donutspoofer.ui.PhantomVisuals;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {

    @Inject(
        method = "renderFirstPersonItem",
        at = @At("HEAD"),
        cancellable = true
    )
    private void onRenderFirstPersonItem(
        AbstractClientPlayerEntity player,
        float tickProgress,
        float pitch,
        Hand hand,
        float swingProgress,
        ItemStack stack,
        float equipProgress,
        MatrixStack matrices,
        OrderedRenderCommandQueue commandQueue,
        int light,
        CallbackInfo ci
    ) {
        if (hand != Hand.MAIN_HAND) return;

        VertexConsumerProvider.Immediate vertexConsumers =
            MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();

        if (SpooferConfig.customSkin && stack.isIn(ItemTags.SWORDS)) {
            CustomSkinRenderer.renderFirstPersonBat(matrices, vertexConsumers, swingProgress, equipProgress, light);
            if (SpooferConfig.handAura) {
                PhantomVisuals.renderFirstPersonHandAura(matrices, vertexConsumers);
            }
            ci.cancel();
            return;
        }

        if (SpooferConfig.butterflyKnife) {
            if (SpooferConfig.butterflyAlwaysShow || PhantomVisuals.getSpinProgress() >= 0.0f) {
                PhantomVisuals.renderFirstPersonButterflyKnife(matrices, vertexConsumers, tickProgress);
                if (SpooferConfig.handAura) {
                    PhantomVisuals.renderFirstPersonHandAura(matrices, vertexConsumers);
                }
                ci.cancel();
                return;
            }
        }

        if (SpooferConfig.handAura) {
            PhantomVisuals.renderFirstPersonHandAura(matrices, vertexConsumers);
        }
    }

    @Inject(
        method = "renderArmHoldingItem",
        at = @At("HEAD"),
        cancellable = true
    )
    private void onRenderEmptyHand(
        MatrixStack matrices,
        OrderedRenderCommandQueue commandQueue,
        int light,
        float equipProgress,
        float swingProgress,
        Arm arm,
        CallbackInfo ci
    ) {
        if (arm != Arm.RIGHT) return;

        VertexConsumerProvider.Immediate vertexConsumers =
            MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();

        if (SpooferConfig.butterflyKnife && (SpooferConfig.butterflyAlwaysShow || PhantomVisuals.getSpinProgress() >= 0.0f)) {
            PhantomVisuals.renderFirstPersonButterflyKnife(matrices, vertexConsumers, 0.0f);
            if (SpooferConfig.handAura) {
                PhantomVisuals.renderFirstPersonHandAura(matrices, vertexConsumers);
            }
            ci.cancel();
            return;
        }

        if (SpooferConfig.handAura) {
            PhantomVisuals.renderFirstPersonHandAura(matrices, vertexConsumers);
        }
    }
}
