package com.donutspoofer.mixin;

import com.donutspoofer.ui.LumenLoadingRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PressableWidget.class)
public abstract class PressableWidgetMixin extends ClickableWidget {

    public PressableWidgetMixin(int x, int y, int width, int height, Text message) {
        super(x, y, width, height, message);
    }

    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true)
    private void onRenderWidget(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        LumenLoadingRenderer.renderLumenButton(
            context,
            this.getX(),
            this.getY(),
            this.getWidth(),
            this.getHeight(),
            this.isHovered(),
            this.active
        );

        MinecraftClient client = MinecraftClient.getInstance();
        int textColor = !this.active ? 0xFF708090 : (this.isHovered() ? 0xFFB0EEFF : 0xFFFFFFFF);
        int textY = this.getY() + (this.getHeight() - client.textRenderer.fontHeight) / 2;

        // Square 20x20 icon buttons (Language / Accessibility) have long hidden narrator labels—show a clean glyph instead
        if (this.getWidth() <= 36) {
            String raw = this.getMessage().getString().toLowerCase();
            String glyph = raw.contains("lang") ? "🌐" : (raw.contains("access") ? "✦" : "•");
            context.drawCenteredTextWithShadow(
                client.textRenderer,
                glyph,
                this.getX() + (this.getWidth() / 2),
                textY,
                textColor
            );
        } else {
            context.drawCenteredTextWithShadow(
                client.textRenderer,
                this.getMessage(),
                this.getX() + (this.getWidth() / 2),
                textY,
                textColor
            );
        }
        ci.cancel();
    }
}
