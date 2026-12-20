package com.donutspoofer.mixin;

import com.donutspoofer.ui.NanoVGRenderer;
import net.minecraft.client.util.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Window.class)
public class WindowSwapMixin {

    @Inject(method = "swapBuffers", at = @At("HEAD"))
    private void lumen$drawNanoVgLast(CallbackInfo ci) {
        NanoVGRenderer.flush();
    }
}
