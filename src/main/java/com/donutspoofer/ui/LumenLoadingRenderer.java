package com.donutspoofer.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class LumenLoadingRenderer {

    private static final Identifier MENU_BG = Identifier.of("donut-spoofer", "textures/gui/lumen_menu_bg.png");
    private static final Identifier LOADING_BG = Identifier.of("donut-spoofer", "textures/gui/lumen_loading.png");

    private static float currentProgress = 0.0f;
    private static long lastUpdateMs = 0L;
    private static final long START_TIME_MS = System.currentTimeMillis();

    public static void resetProgress() {
        currentProgress = 0.0f;
        lastUpdateMs = System.currentTimeMillis();
    }

    public static void renderMenuBackground(DrawContext context, int width, int height, boolean darkenForLists) {
        double elapsedSec = (System.currentTimeMillis() - START_TIME_MS) / 1000.0;

        // Gentle breathing zoom and subtle sway
        float zoom = 1.022f + 0.022f * (float) Math.sin(elapsedSec * 0.35);
        float panX = (float) Math.sin(elapsedSec * 0.22) * (width * 0.012f);
        float panY = (float) Math.cos(elapsedSec * 0.18) * (height * 0.008f);

        int drawW = Math.round(width * zoom);
        int drawH = Math.round(height * zoom);
        int drawX = Math.round((width - drawW) / 2.0f + panX);
        int drawY = Math.round((height - drawH) / 2.0f + panY);

        context.drawTexture(
            RenderPipelines.GUI_TEXTURED,
            MENU_BG,
            drawX, drawY,
            0.0f, 0.0f,
            drawW, drawH,
            drawW, drawH
        );

        renderAmbientParticles(context, width, height, elapsedSec);

        if (darkenForLists) {
            context.fill(0, 0, width, height, 0x78050810);
        }
    }

    private static void renderAmbientParticles(DrawContext context, int width, int height, double elapsedSec) {
        int particleCount = 28;
        for (int i = 0; i < particleCount; i++) {
            float seed1 = ((i * 73 + 19) % 100) / 100.0f;
            float seed2 = ((i * 41 + 7) % 100) / 100.0f;
            float speed = 0.03f + (seed1 * 0.04f);

            float progressY = (float) ((seed2 + elapsedSec * speed) % 1.0);
            int px = Math.round((seed1 * width) + (float) Math.sin(elapsedSec * 0.8 + i) * 14.0f);
            int py = Math.round((1.0f - progressY) * height);

            float fade = MathHelper.sin(progressY * (float) Math.PI);
            int alpha = MathHelper.clamp(Math.round(fade * 140.0f), 0, 140);
            int color = (alpha << 24) | 0x00A8F0FF;

            int size = (i % 3 == 0) ? 2 : 1;
            context.fill(px, py, px + size, py + size, color);
        }
    }

    public static void renderLoadingScreen(DrawContext context, int width, int height, float targetProgress) {
        long now = System.currentTimeMillis();
        float dt = lastUpdateMs == 0L ? 0.016f : Math.min((now - lastUpdateMs) / 1000.0f, 0.1f);
        lastUpdateMs = now;

        // Smoothly glide toward targetProgress without jumping backward
        if (targetProgress > currentProgress) {
            currentProgress = MathHelper.lerp(Math.min(dt * 3.2f, 1.0f), currentProgress, targetProgress);
        }

        // Draw your full-screen Lumen loading artwork
        context.drawTexture(
            RenderPipelines.GUI_TEXTURED,
            LOADING_BG,
            0, 0,
            0.0f, 0.0f,
            width, height,
            width, height
        );

        // Cleanly mask the static "ENTERING WORLD - 42%" text baked into the PNG
        int maskHalfWidth = Math.max(110, width / 7);
        int maskTop = (int) (height * 0.875f);
        int maskBottom = (int) (height * 0.925f);
        context.fill((width / 2) - maskHalfWidth, maskTop, (width / 2) + maskHalfWidth, maskBottom, 0xFF060A12);

        // Draw the real live percentage counter right in that spot
        MinecraftClient client = MinecraftClient.getInstance();
        int percent = MathHelper.clamp(Math.round(currentProgress * 100.0f), 0, 100);
        String statusText = "ENTERING WORLD - " + percent + "%";

        int textWidth = client.textRenderer.getWidth(statusText);
        int textX = (width - textWidth) / 2;
        int textY = (maskTop + maskBottom - client.textRenderer.fontHeight) / 2;

        context.drawTextWithShadow(client.textRenderer, statusText, textX, textY, 0xFFA8F0FF);
    }
}
