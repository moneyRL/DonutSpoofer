package com.donutspoofer.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;

public final class BasicHuds {
    private BasicHuds() {}

    private static void drawBox(HudElement e, DrawContext ctx, MinecraftClient mc, String text, int textRgb) {
        int fontW = mc.textRenderer.getWidth(text);
        int padX = 8, padY = 4;
        int innerW = fontW + padX * 2;
        int innerH = mc.textRenderer.fontHeight + padY * 2;

        // Size on screen (after scaling) so dragging and outlines match
        e.w = Math.round(innerW * e.scale);
        e.h = Math.round(innerH * e.scale);

        var m = ctx.getMatrices();
        m.pushMatrix();
        m.translate((float) e.x, (float) e.y);
        m.scale(e.scale, e.scale);

        ctx.fill(0, 0, innerW, innerH, 0xCC101014);
        ctx.drawText(mc.textRenderer,
                Text.literal(text).setStyle(Style.EMPTY
                        .withColor(TextColor.fromRgb(textRgb))
                        .withBold(false)),
                padX, padY, 0xFFFFFFFF, false);

        m.popMatrix();
    }

    public static class Watermark extends HudElement {
        public Watermark() { super("watermark"); }

        @Override
        public void render(DrawContext ctx, int screenW, int screenH) {
            if (!visible) return;
            MinecraftClient mc = MinecraftClient.getInstance();
            String name = mc.getSession().getUsername();
            drawBox(this, ctx, mc, "Lumen - " + name, UiConfig.theme().accent & 0xFFFFFF);
        }
    }

    public static class Coords extends HudElement {
        public Coords() { super("coords"); }

        @Override
        public void render(DrawContext ctx, int screenW, int screenH) {
            if (!visible) return;
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null) return;
            String text = String.format("XYZ %.0f / %.0f / %.0f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ());
            drawBox(this, ctx, mc, text, 0xF5EEFF);
        }
    }
}
