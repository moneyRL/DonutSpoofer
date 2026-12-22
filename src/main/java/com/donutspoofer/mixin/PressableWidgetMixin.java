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

    protected PressableWidgetMixin(int x, int y, int width, int height, Text message) {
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
        int textColor = !this.active ? 0xFF708090 : (this.isHovered() ? 0xFFA8F0FF : 0xFFFFFFFF);

        Text message = this.getMessage();
        int textWidth = client.textRenderer.getWidth(message);
        int textX = this.getX() + (this.getWidth() - textWidth) / 2;
        int textY = this.getY() + (this.getHeight() - client.textRenderer.fontHeight) / 2;

        context.drawTextWithShadow(client.textRenderer, message, textX, textY, textColor);

        ci.cancel();
    }
}
