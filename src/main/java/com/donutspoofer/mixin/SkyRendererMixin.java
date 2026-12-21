package com.donutspoofer.mixin;

import com.donutspoofer.SpooferConfig;
import com.donutspoofer.ui.PhantomVisuals;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.state.SkyRenderState;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public abstract class SkyRendererMixin {

    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
    private void onRenderSky(
        SkyRenderState state,
        Matrix4f modelViewMatrix,
        float tickProgress,
        Camera camera,
        boolean thickFog,
        Runnable fogCallback,
        CallbackInfo ci
    ) {
        if (!SpooferConfig.customSky) return;
        if (fogCallback != null) fogCallback.run();
        PhantomVisuals.renderCustomSkyInSkyPass(camera);
        ci.cancel();
    }
}
