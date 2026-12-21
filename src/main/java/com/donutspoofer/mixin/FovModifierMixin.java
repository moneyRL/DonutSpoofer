package com.donutspoofer.mixin;

import com.donutspoofer.SpooferConfig;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class FovModifierMixin {

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void onGetFov(Camera camera, float tickProgress, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        if (!SpooferConfig.customFovEnabled) return;

        float base = SpooferConfig.customFovValue;
        float extraZoomOut = Math.max(0.0f, base - 70.0f) * (SpooferConfig.fovStretch * 0.45f);
        cir.setReturnValue(Math.min(179.0f, base + extraZoomOut));
    }
}
