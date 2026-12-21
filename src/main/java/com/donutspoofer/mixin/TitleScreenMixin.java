package com.donutspoofer.mixin;

import com.donutspoofer.ui.LumenLoadingRenderer;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SplashTextRenderer;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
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

        for (Element child : this.children()) {
            if (child instanceof ClickableWidget widget && widget.getMessage().getString().contains("Mojang")) {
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

    @Redirect(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;III)V"
        )
    )
    private void hideBottomVersionString(DrawContext context, TextRenderer textRenderer, String text, int x, int y, int color) {
        // Suppresses "Minecraft 1.21.11/Fabric (90 Mods)" cleanly; keep or remove the line below if you want zero bottom text
        context.drawTextWithShadow(textRenderer, "Phantom Client 1.21.11", 8, this.height - 14, 0xFF9BE4FF);
    }
}
