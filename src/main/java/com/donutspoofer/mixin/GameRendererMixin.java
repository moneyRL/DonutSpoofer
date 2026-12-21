package com.donutspoofer.mixin;

import com.donutspoofer.SpooferConfig;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    @ModifyVariable(method = "getBasicProjectionMatrix", at = @At("HEAD"), argsOnly = true)
    private float overrideCustomFov(float fovDegrees) {
        if (SpooferConfig.customFov) {
            return SpooferConfig.customFovValue;
        }
        return fovDegrees;
    }

    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void applyHorizontalStretch(float fovDegrees, CallbackInfoReturnable<Matrix4f> cir) {
        if (SpooferConfig.customFov && SpooferConfig.customFovStretch > 1.001f) {
            Matrix4f mat = new Matrix4f(cir.getReturnValue());
            // Scales horizontal projection so the view gets that wide stretched PvP/TikTok look
            mat.scale(SpooferConfig.customFovStretch, 1.0f, 1.0f);
            cir.setReturnValue(mat);
        }
    }
}
