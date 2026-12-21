package com.donutspoofer.mixin;

import com.donutspoofer.SpooferConfig;
import com.donutspoofer.ui.PhantomVisuals;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Keyboard.class)
public abstract class KeyboardMixin {

    @Inject(method = "onKey", at = @At("HEAD"))
    private void onKeyPress(long window, int action, KeyInput input, CallbackInfo ci) {
        if (action != GLFW.GLFW_PRESS) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.currentScreen != null || mc.player == null) return;

        if (SpooferConfig.butterflyKnife && SpooferConfig.butterflySpinKey > 0 && input.key() == SpooferConfig.butterflySpinKey) {
            PhantomVisuals.triggerButterflySpin();
        }
    }
}
