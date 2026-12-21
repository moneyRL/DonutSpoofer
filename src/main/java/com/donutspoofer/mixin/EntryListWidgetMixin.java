package com.donutspoofer.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.EntryListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntryListWidget.class)
public abstract class EntryListWidgetMixin {

    @Inject(method = "drawMenuListBackground", at = @At("HEAD"), cancellable = true)
    private void onDrawListBg(DrawContext context, CallbackInfo ci) {
        if (MinecraftClient.getInstance().world == null) {
            ci.cancel();
        }
    }

    @Inject(method = "drawHeaderAndFooterSeparators", at = @At("HEAD"), cancellable = true)
    private void onDrawSeparators(DrawContext context, CallbackInfo ci) {
        if (MinecraftClient.getInstance().world == null) {
            ci.cancel();
        }
    }
}

