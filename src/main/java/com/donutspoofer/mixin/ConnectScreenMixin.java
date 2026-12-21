package com.donutspoofer.mixin;

import com.donutspoofer.ui.LumenLoadingRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ConnectScreen.class)
public abstract class ConnectScreenMixin extends Screen {

    protected ConnectScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("HEAD"))
    private void onInit(CallbackInfo ci) {
        LumenLoadingRenderer.resetProgress();
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void onRender(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        LumenLoadingRenderer.renderLoadingScreen(context, this.width, this.height, 0.78f);

        // Move the Cancel button to a small clean pill in the bottom-right corner
        for (Element child : this.children()) {
            if (child instanceof ClickableWidget widget) {
                widget.setWidth(74);
                widget.setHeight(18);
                widget.setX(this.width - 86);
                widget.setY(this.height - 28);
                widget.render(context, mouseX, mouseY, delta);
            }
        }
        ci.cancel();
    }
}

