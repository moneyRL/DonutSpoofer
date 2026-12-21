package com.donutspoofer.mixin;

import com.donutspoofer.ui.LumenLoadingRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SplashTextRenderer;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    @Shadow private SplashTextRenderer splashText;

    protected TitleScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("RETURN"))
    private void onInit(CallbackInfo ci) {
        this.splashText = new SplashTextRenderer(Text.literal("Phantom Client"));

        // Hide the clickable "Copyright Mojang AB. Do not distribute!" button widget
        for (Element child : this.children()) {
            if (child instanceof ClickableWidget widget && !(widget instanceof PressableWidget)) {
                widget.visible = false;
                widget.active = false;
            }
        }
    }

    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void onRenderBackground(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        LumenLoadingRenderer.renderMenuBackground(context, this.width, this.height, false);
        ci.cancel();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void onRenderTail(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        // Cover vanilla bottom version/mod-count text cleanly with a custom Phantom Client badge
        MinecraftClient client = MinecraftClient.getInstance();
        String watermark = "Phantom Client 1.21.11";
        context.drawTextWithShadow(client.textRenderer, watermark, 8, this.height - 14, 0xFF9BE4FF);
    }
}
