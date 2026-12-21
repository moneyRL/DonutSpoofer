package com.donutspoofer.ui;

import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix3x2f;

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
        float centerY = height / 2.0f;
        float radius = Math.min(width, height) * 0.165f;

        // Smooth, anti-aliased glossy ring (zero pixel stair-stepping)
        drawSmoothProgressRing(context, centerX, centerY, radius, currentProgress);

        MinecraftClient client = MinecraftClient.getInstance();
        int percent = MathHelper.clamp(Math.round(currentProgress * 100.0f), 0, 100);
        String titleText = "PHANTOM CLIENT";
        String statusText = "ENTERING WORLD - " + percent + "%";

        int titleY = Math.round(centerY + radius + 16);
        int titleW = client.textRenderer.getWidth(titleText);
        context.drawTextWithShadow(client.textRenderer, titleText, Math.round(centerX) - (titleW / 2), titleY, 0xFFFFFFFF);

        float scale = 0.78f;
        int statusW = client.textRenderer.getWidth(statusText);
        int statusY = titleY + 13;

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(centerX, statusY);
        context.getMatrices().scale(scale, scale);
        context.drawTextWithShadow(client.textRenderer, statusText, -statusW / 2, 0, 0xFF9BE4FF);
        context.getMatrices().popMatrix();
    }

    private static void drawSmoothProgressRing(DrawContext context, float cx, float cy, float radius, float progress) {
        int segments = 360;
        int filledSegments = MathHelper.clamp(Math.round(segments * progress), 0, segments);

        // 1. Soft outer ambient glow halo
        drawArcStrip(context, cx, cy, radius - 3.5f, radius + 3.5f, 0, filledSegments, segments, 0x227CE4FF, 0x28B894FF);
        // 2. Thin subtle background track ring
        drawArcStrip(context, cx, cy, radius - 0.8f, radius + 0.8f, 0, segments, segments, 0x28FFFFFF, 0x28FFFFFF);
        // 3. Crisp glossy core progress arc (cyan -> spectral violet gradient)
        if (filledSegments > 0) {
            drawArcStrip(context, cx, cy, radius - 1.35f, radius + 1.35f, 0, filledSegments, segments, 0xFFA6F2FF, 0xFFC5A3FF);
        }
    }

    private static void drawArcStrip(
        DrawContext context,
        float cx,
        float cy,
        float innerR,
        float outerR,
        int startStep,
        int endStep,
        int totalSteps,
        int startColor,
        int endColor
    ) {
        if (endStep <= startStep) return;

        Matrix3x2f matrix = context.getMatrices();
        VertexConsumerProvider.Immediate consumers = MinecraftClient.getInstance().getBufferBuilders().getEntityVertexConsumers();
        VertexConsumer buffer = consumers.getBuffer(RenderLayer.getDebugQuads());

        for (int i = startStep; i < endStep; i++) {
            float t0 = (float) i / totalSteps;
            float t1 = (float) (i + 1) / totalSteps;
            double a0 = -Math.PI / 2.0 + (2.0 * Math.PI * t0);
            double a1 = -Math.PI / 2.0 + (2.0 * Math.PI * t1);

            int c0 = lerpArgb(startColor, endColor, t0);
            int c1 = lerpArgb(startColor, endColor, t1);

            float cos0 = (float) Math.cos(a0);
            float sin0 = (float) Math.sin(a0);
            float cos1 = (float) Math.cos(a1);
            float sin1 = (float) Math.sin(a1);

            buffer.vertex(matrix, cx + cos0 * innerR, cy + sin0 * innerR).color(c0);
            buffer.vertex(matrix, cx + cos0 * outerR, cy + sin0 * outerR).color(c0);
            buffer.vertex(matrix, cx + cos1 * outerR, cy + sin1 * outerR).color(c1);
            buffer.vertex(matrix, cx + cos1 * innerR, cy + sin1 * innerR).color(c1);
        }
        consumers.draw();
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

        // Glossy vertical gradient glass fill
        context.fillGradient(x, y, x + width, y + height, topBg, bottomBg);

        // Top specular glass sheen
        context.fill(x + 1, y + 1, x + width - 1, y + (height / 2), hovered ? 0x18FFFFFF : 0x0CFFFFFF);

        // Crisp 1px border
        context.fill(x, y, x + width, y + 1, borderColor);
        context.fill(x, y + height - 1, x + width, y + height, borderColor);
        context.fill(x, y, x + 1, y + height, borderColor);
        context.fill(x + width - 1, y, x + width, y + height, borderColor);
    }
}
