package com.donutspoofer.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class LumenLoadingRenderer {

    public static final Identifier MENU_BG = Identifier.of("donut-spoofer", "textures/gui/lumen_menu_bg.png");
    public static final Identifier LOADING_BG = Identifier.of("donut-spoofer", "textures/gui/lumen_loading.png");
    public static final Identifier ICON_TEX = Identifier.of("donut-spoofer", "textures/gui/lumen_icon.png");

    private static float currentProgress = 0.0f;
    private static long lastUpdateMs = 0L;
    private static final long START_TIME_MS = System.currentTimeMillis();

    public static void resetProgress() {
        currentProgress = 0.0f;
        lastUpdateMs = System.currentTimeMillis();
    }

    public static void renderMenuBackground(DrawContext context, int width, int height, boolean darkenForLists) {
        double elapsedSec = (System.currentTimeMillis() - START_TIME_MS) / 1000.0;

        // Static pixel-locked background so there is zero shaking or jitter
        context.drawTexture(
            RenderPipelines.GUI_TEXTURED,
            MENU_BG,
            0, 0,
            0.0f, 0.0f,
            width, height,
            width, height
        );

        renderAmbientParticles(context, width, height, elapsedSec);

        if (darkenForLists) {
            context.fill(0, 0, width, height, 0x8804070E);
        }
    }

    private static void renderAmbientParticles(DrawContext context, int width, int height, double elapsedSec) {
        int particleCount = 32;
        for (int i = 0; i < particleCount; i++) {
            float seed1 = ((i * 73 + 19) % 100) / 100.0f;
            float seed2 = ((i * 41 + 7) % 100) / 100.0f;
            float speed = 0.025f + (seed1 * 0.035f);

            float progressY = (float) ((seed2 + elapsedSec * speed) % 1.0);
            int px = Math.round((seed1 * width) + (float) Math.sin(elapsedSec * 0.7 + i) * 10.0f);
            int py = Math.round((1.0f - progressY) * height);

            float fade = MathHelper.sin(progressY * (float) Math.PI);
            int alpha = MathHelper.clamp(Math.round(fade * 130.0f), 0, 130);
            int color = (alpha << 24) | 0x00A8F0FF;

            int size = (i % 4 == 0) ? 2 : 1;
            context.fill(px, py, px + size, py + size, color);
        }
    }

    public static void renderLoadingScreen(DrawContext context, int width, int height, float targetProgress) {
        long now = System.currentTimeMillis();
        float dt = lastUpdateMs == 0L ? 0.016f : Math.min((now - lastUpdateMs) / 1000.0f, 0.1f);
        lastUpdateMs = now;

        if (targetProgress > currentProgress) {
            currentProgress = MathHelper.lerp(Math.min(dt * 3.0f, 1.0f), currentProgress, targetProgress);
        }

        // Draw clean loading background with centered logo
        context.drawTexture(
            RenderPipelines.GUI_TEXTURED,
            LOADING_BG,
            0, 0,
            0.0f, 0.0f,
            width, height,
            width, height
        );

        int centerX = width / 2;
        int centerY = height / 2;
        float radius = Math.min(width, height) * 0.165f;

        // Subtle dark track ring + glowing clockwise progress ring surrounding the logo
        drawProgressRing(context, centerX, centerY, radius, currentProgress);

        // Smaller, sleek uppercase text directly below the ring (no ugly box)
        MinecraftClient client = MinecraftClient.getInstance();
        int percent = MathHelper.clamp(Math.round(currentProgress * 100.0f), 0, 100);
        String titleText = "LUMEN CLIENT";
        String statusText = "ENTERING WORLD - " + percent + "%";

        int titleY = Math.round(centerY + radius + 16);
        int titleW = client.textRenderer.getWidth(titleText);
        context.drawTextWithShadow(client.textRenderer, titleText, centerX - (titleW / 2), titleY, 0xFFFFFFFF);

        // Render "ENTERING WORLD - X%" at 0.78x scale for a clean modern HUD look
        float scale = 0.78f;
        int statusW = client.textRenderer.getWidth(statusText);
        int statusY = titleY + 13;

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(centerX, statusY);
        context.getMatrices().scale(scale, scale);
        context.drawTextWithShadow(client.textRenderer, statusText, -statusW / 2, 0, 0xFF9CE8FF);
        context.getMatrices().popMatrix();
    }

    private static void drawProgressRing(DrawContext context, int cx, int cy, float radius, float progress) {
        int segments = 180;
        int filledSegments = MathHelper.clamp(Math.round(segments * progress), 0, segments);

        for (int i = 0; i < segments; i++) {
            // Start at 12 o'clock (-PI/2) and move clockwise
            double angle = -Math.PI / 2.0 + (2.0 * Math.PI * i / segments);
            int px = Math.round(cx + (float) Math.cos(angle) * radius);
            int py = Math.round(cy + (float) Math.sin(angle) * radius);

            if (i <= filledSegments) {
                // Bright ice-cyan progress arc + soft outer glow pixel
                context.fill(px - 1, py - 1, px + 1, py + 1, 0xFF9EEFFF);
                context.fill(px - 2, py - 2, px + 2, py + 2, 0x287CE4FF);
            } else {
                // Thin muted track circle
                context.fill(px, py, px + 1, py + 1, 0x35FFFFFF);
            }
        }
    }

    public static void renderLumenButton(DrawContext context, int x, int y, int width, int height, boolean hovered, boolean active) {
        int bgColor;
        int borderColor;

        if (!active) {
            bgColor = 0x88060911;
            borderColor = 0x336C8094;
        } else if (hovered) {
            bgColor = 0xDD0D1829;
            borderColor = 0xFFA8F0FF;
        } else {
            bgColor = 0xBB070C16;
            borderColor = 0x557CCCE8;
        }

        // Translucent dark obsidian fill
        context.fill(x, y, x + width, y + height, bgColor);

        // Crisp 1px luminous border
        context.fill(x, y, x + width, y + 1, borderColor);
        context.fill(x, y + height - 1, x + width, y + height, borderColor);
        context.fill(x, y, x + 1, y + height, borderColor);
        context.fill(x + width - 1, y, x + width, y + height, borderColor);

        // Subtle top highlight line when hovered
        if (active && hovered) {
            context.fill(x + 1, y + 1, x + width - 1, y + 2, 0x44FFFFFF);
        }
    }
}

