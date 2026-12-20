package com.donutspoofer.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class LumenLoadingRenderer {

    // Update "textures/gui/" if your PNGs are inside a different subfolder under textures/
    private static final Identifier MENU_BG = Identifier.of("donut-spoofer", "textures/gui/lumen_menu_bg.png");
    private static final Identifier LOADING_BG = Identifier.of("donut-spoofer", "textures/gui/lumen_loading.png");

    private static float currentProgress = 0.0f;
    private static long lastUpdateMs = 0L;

    public static void resetProgress() {
        currentProgress = 0.0f;
        lastUpdateMs = System.currentTimeMillis();
    }

    public static void renderMenuBackground(DrawContext context, int width, int height) {
        drawFullscreenTexture(context, MENU_BG, width, height);
    }

    public static void renderLoadingScreen(DrawContext context, int width, int height, float targetProgress) {
        long now = System.currentTimeMillis();
        float dt = lastUpdateMs == 0L ? 0.016f : Math.min((now - lastUpdateMs) / 1000.0f, 0.1f);
        lastUpdateMs = now;

        // Smoothly interpolate progress so it glides without jumping backward
        if (targetProgress > currentProgress) {
            currentProgress = MathHelper.lerp(Math.min(dt * 4.5f, 1.0f), currentProgress, targetProgress);
        }

        // Draw your full-screen Lumen loading artwork
        drawFullscreenTexture(context, LOADING_BG, width, height);

        // Draw dynamic percentage text near the bottom-center
        MinecraftClient client = MinecraftClient.getInstance();
        int percent = MathHelper.clamp(Math.round(currentProgress * 100.0f), 0, 100);
        String statusText = "ENTERING WORLD - " + percent + "%";

        int textWidth = client.textRenderer.getWidth(statusText);
        int textX = (width - textWidth) / 2;
        int textY = (int) (height * 0.86f);

        context.drawTextWithShadow(client.textRenderer, statusText, textX, textY, 0xFFA8F0FF);
    }

    private static void drawFullscreenTexture(DrawContext context, Identifier texture, int width, int height) {
        // Note: If your image has a specific resolution (e.g. 1920x1080), keep the final two args matching
        // the region width/height so the whole image stretches cleanly across the screen.
        context.drawTexture(
            RenderPipelines.GUI_TEXTURED,
            texture,
            0, 0,
            0.0f, 0.0f,
            width, height,
            width, height
        );
    }
}
