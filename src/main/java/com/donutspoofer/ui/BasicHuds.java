package com.donutspoofer.ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;

public final class BasicHuds {
    private BasicHuds() {}

    public static class Watermark extends HudElement {
        public Watermark() { super("watermark"); }

        @Override
        public void render(DrawContext ctx, int screenW, int screenH) {
            if (!visible) return;
            MinecraftClient mc = MinecraftClient.getInstance();
            String name = mc.getSession().getUsername();
            String text = "Lumen - " + name;
            int fontW = mc.textRenderer.getWidth(text);
            int padX = 8, padY = 4;
            int boxW = (int) ((fontW + padX * 2) * scale);
            int boxH = (int) ((mc.textRenderer.fontHeight + padY * 2) * scale);
            this.w = boxW; this.h = boxH;

            ctx.fill(x, y, x + boxW, y + boxH, 0xCC101014);
            ctx.drawText(mc.textRenderer,
                    Text.literal(text).setStyle(Style.EMPTY
                            .withColor(TextColor.fromRgb(UiConfig.theme().accent & 0xFFFFFF))
                            .withBold(false)),
                    x + padX, y + padY, 0xFFFFFFFF, false);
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
            int fontW = mc.textRenderer.getWidth(text);
            int padX = 8, padY = 4;
            int boxW = fontW + padX * 2;
            int boxH = mc.textRenderer.fontHeight + padY * 2;
            this.w = boxW; this.h = boxH;

            ctx.fill(x, y, x + boxW, y + boxH, 0xCC101014);
            ctx.drawText(mc.textRenderer,
                    Text.literal(text).setStyle(Style.EMPTY
                            .withColor(TextColor.fromRgb(0xFFF5EEFF))
                            .withBold(false)),
                    x + padX, y + padY, 0xFFFFFFFF, false);
        }
    }
}
