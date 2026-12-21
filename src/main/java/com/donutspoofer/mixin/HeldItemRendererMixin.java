package com.donutspoofer.mixin;

import com.donutspoofer.SpooferConfig;
import com.donutspoofer.ui.PhantomVisuals;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {

    @Inject(method = "renderFirstPersonItem", at = @At("TAIL"))
    private void onRenderFirstPersonItemTail(
        AbstractClientPlayerEntity player,
        float tickDelta,
        float pitch,
        Hand hand,
        float swingProgress,
        ItemStack item,
        float equipProgress,
        MatrixStack matrices,
        OrderedRenderCommandQueue queue,
        int light,
        CallbackInfo ci
    ) {
        if (hand != Hand.MAIN_HAND || player.getMainArm() != Arm.RIGHT) return;

        VertexConsumerProvider consumers = MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();

        if (SpooferConfig.butterflyKnife && (item.isEmpty() || SpooferConfig.butterflyAlwaysShow)) {
            PhantomVisuals.renderFirstPersonButterflyKnife(matrices, consumers, tickDelta);
        }

        if (SpooferConfig.handAura) {
            PhantomVisuals.renderFirstPersonHandAura(matrices, consumers);
        }
    }
}
