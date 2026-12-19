package com.donutspoofer.mixin;

import com.donutspoofer.SpooferConfig;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {

    @Inject(method = "updateRenderState", at = @At("TAIL"))
    private void spoofChestRender(PlayerLikeEntity entity, PlayerEntityRenderState state, float tickDelta, CallbackInfo ci) {
        if (SpooferConfig.fakeElytra && state.equippedChestStack != null
                && state.equippedChestStack.isOf(Items.COPPER_CHESTPLATE)) {
            ItemStack elytra = new ItemStack(Items.ELYTRA);
            elytra.set(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
            state.equippedChestStack = elytra;
        }
    }
}
