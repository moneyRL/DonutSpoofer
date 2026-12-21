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
        int particleCount = 34;
        for (int i = 0; i < particleCount; i++) {
            float seed1 = ((i * 73 + 19) % 100) / 100.0f;
            float seed2 = ((i * 41 + 7) % 100) / 100.0f;
            float speed = 0.022f + (seed1 * 0.032f);

            float progressY = (float) ((seed2 + elapsedSec * speed) % 1.0);
            int px = Math.round((seed1 * width) + (float) Math.sin(elapsedSec * 0.7 + i) * 10.0f);
            int py = Math.round((1.0f - progressY) * height);

            float fade = MathHelper.sin(progressY * (float) Math.PI);
            int alpha = MathHelper.clamp(Math.round(fade * 135.0f), 0, 135);
            int rgb = (i % 3 == 0) ? 0x00B894FF : 0x008CE8FF;
            int color = (alpha << 24) | rgb;

            int size = (i % 4 == 0) ? 2 : 1;
            context.fill(px, py, px + size, py + size, color);
        }
    }

    public static void renderLoadingScreen(DrawContext context, int width, int height, float targetProgress) {
        long now = System.currentTimeMillis();
        float dt = lastUpdateMs == 0L ? 0.016f : Math.min((now - lastUpdateMs) / 1000.0f, 0.1f);
        lastUpdateMs = now;
        double elapsedSec = (now - START_TIME_MS) / 1000.0;

        if (targetProgress > currentProgress) {
            currentProgress = MathHelper.lerp(Math.min(dt * 3.0f, 1.0f), currentProgress, targetProgress);
        }

        context.drawTexture(
            RenderPipelines.GUI_TEXTURED,
            LOADING_BG,
            0, 0,
            0.0f, 0.0f,
            width, height,
            width, height
        );

        float centerX = width / 2.0f;
        float centerY = (height / 2.0f) - 10.0f;
        float radius = Math.min(width, height) * 0.165f;

        drawStarburstOrbitAndRing(context, centerX, centerY, radius, currentProgress, elapsedSec);

        MinecraftClient client = MinecraftClient.getInstance();
        int percent = MathHelper.clamp(Math.round(currentProgress * 100.0f), 0, 100);

        String titleText = "P H A N T O M   C L I E N T";
        int titleY = Math.round(centerY + radius + 24);
        int titleW = client.textRenderer.getWidth(titleText);
        context.drawTextWithShadow(client.textRenderer, titleText, Math.round(centerX) - (titleW / 2), titleY, 0xFFB8ECFF);

        int barW = 146;
        int barH = 2;
        int barX = Math.round(centerX) - (barW / 2);
        int barY = titleY + 14;
        int filledW = MathHelper.clamp(Math.round(barW * currentProgress), 0, barW);

        context.fill(barX, barY, barX + barW, barY + barH, 0x30FFFFFF);
        if (filledW > 0) {
            context.fill(barX, barY - 1, barX + filledW, barY + barH + 1, 0x358CE8FF);
            context.fillGradient(barX, barY, barX + filledW, barY + barH, 0xFF9BE8FF, 0xFFC5A3FF);
            context.fill(barX + filledW - 2, barY - 1, barX + filledW + 1, barY + barH + 1, 0xFFFFFFFF);
        }

        String statusText = "ENTERING WORLD - " + percent + "%";
        float scale = 0.72f;
        int statusW = client.textRenderer.getWidth(statusText);
        int statusY = barY + 8;

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(centerX, statusY);
        context.getMatrices().scale(scale, scale);
        context.drawTextWithShadow(client.textRenderer, statusText, -statusW / 2, 0, 0x99B8D4E8);
        context.getMatrices().popMatrix();
    }
    private static void drawStarburstOrbitAndRing(
        DrawContext context,
        float cx,
        float cy,
        float radius,
        float progress,
        double elapsedSec
    ) {
        int subScale = 8;
        float invScale = 1.0f / subScale;
        int steps = 720;
        int filledSteps = MathHelper.clamp(Math.round(steps * progress), 0, steps);

        context.getMatrices().pushMatrix();
        context.getMatrices().scale(invScale, invScale);

        float scx = cx * subScale;
        float scy = cy * subScale;
        float innerR = (radius - 4.5f) * subScale;
        float outerR = radius * subScale;

        int rayCount = 48;
        double spinOffset = elapsedSec * 0.22;
        for (int r = 0; r < rayCount; r++) {
            double angle = spinOffset + (2.0 * Math.PI * r / rayCount);
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);

            boolean isMajorRay = (r % 4 == 0);
            float rayStart = outerR + (2.0f * subScale);
            float rayLen = (isMajorRay ? 18.0f : 10.0f) * subScale;
            int raySamples = isMajorRay ? 18 : 10;

            for (int s = 0; s < raySamples; s++) {
                float frac = (float) s / raySamples;
                float dist = rayStart + frac * rayLen;
                int alpha = Math.round((1.0f - frac) * (isMajorRay ? 95.0f : 50.0f));
                int rayColor = (alpha << 24) | (isMajorRay ? 0x00A6F2FF : 0x00B894FF);

                int rx = Math.round(scx + cos * dist);
                int ry = Math.round(scy + sin * dist);
                int halfThick = isMajorRay ? 3 : 2;
                context.fill(rx - halfThick, ry - halfThick, rx + halfThick, ry + halfThick, rayColor);
            }
        }

        for (int i = 0; i < steps; i++) {
            float t = (float) i / steps;
            double angle = -Math.PI / 2.0 + (2.0 * Math.PI * t);
            float cos = (float) Math.cos(angle);
            float sin = (float) Math.sin(angle);

            int ix = Math.round(scx + cos * innerR);
            int iy = Math.round(scy + sin * innerR);
            context.fill(ix - 2, iy - 2, ix + 2, iy + 2, 0x26A6F2FF);

            int ox = Math.round(scx + cos * outerR);
            int oy = Math.round(scy + sin * outerR);

            if (i <= filledSteps) {
                int coreColor = lerpArgb(0xFFA6F2FF, 0xFFC5A3FF, t);
                int glowColor = lerpArgb(0x1A7CE4FF, 0x20B894FF, t);
                context.fill(ox - 16, oy - 16, ox + 16, oy + 16, glowColor);
                context.fill(ox - 6, oy - 6, ox + 6, oy + 6, coreColor);
            } else {
                context.fill(ox - 3, oy - 3, ox + 3, oy + 3, 0x28FFFFFF);
            }
        }

        context.getMatrices().popMatrix();
    }

    private static int lerpArgb(int c0, int c1, float t) {
        int a = Math.round(((c0 >>> 24) & 0xFF) + (((c1 >>> 24) & 0xFF) - ((c0 >>> 24) & 0xFF)) * t);
        int r = Math.round(((c0 >>> 16) & 0xFF) + (((c1 >>> 16) & 0xFF) - ((c0 >>> 16) & 0xFF)) * t);
        int g = Math.round(((c0 >>> 8) & 0xFF) + (((c1 >>> 8) & 0xFF) - ((c0 >>> 8) & 0xFF)) * t);
        int b = Math.round((c0 & 0xFF) + ((c1 & 0xFF) - (c0 & 0xFF)) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static void renderLumenButton(DrawContext context, int x, int y, int width, int height, boolean hovered, boolean active) {
        int topBg;
        int bottomBg;
        int borderColor;

        if (!active) {
            topBg = 0x88060912;
            bottomBg = 0x8804060D;
            borderColor = 0x336C8094;
        } else if (hovered) {
            topBg = 0xE6122138;
            bottomBg = 0xE6091120;
            borderColor = 0xFFB0EEFF;
        } else {
            topBg = 0xCC0A111F;
            bottomBg = 0xCC060A14;
            borderColor = 0x557AC8E8;
        }

        context.fillGradient(x, y, x + width, y + height, topBg, bottomBg);
        context.fill(x + 1, y + 1, x + width - 1, y + (height / 2), hovered ? 0x18FFFFFF : 0x0CFFFFFF);

        context.fill(x, y, x + width, y + 1, borderColor);
        context.fill(x, y + height - 1, x + width, y + height, borderColor);
        context.fill(x, y, x + 1, y + height, borderColor);
        context.fill(x + width - 1, y, x + width, y + height, borderColor);
    }
}
