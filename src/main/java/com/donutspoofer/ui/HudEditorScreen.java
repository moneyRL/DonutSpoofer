package com.donutspoofer.ui;

import com.donutspoofer.ui.BasicHuds.Coords;
import com.donutspoofer.ui.BasicHuds.Watermark;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class HudEditorScreen extends Screen {
    public static final List<HudElement> ELEMENTS = new ArrayList<>();
    private static boolean initialized = false;
    private HudElement dragging;
    private int dragOffX, dragOffY;

    public HudEditorScreen() {
        super(Text.literal("HUD Editor"));
        ensureInit();
    }

    private static void ensureInit() {
        if (initialized) return;
        ELEMENTS.clear();
        ELEMENTS.add(new Watermark());
        ELEMENTS.add(new Coords());
        for (HudElement e : ELEMENTS) e.load();
        initialized = true;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx, mx, my, delta);

        int cx = this.width / 2, cy = this.height / 2;
        ctx.fill(cx, 0, cx + 1, this.height, 0x44FFFFFF);
        ctx.fill(0, cy, this.width, cy + 1, 0x44FFFFFF);

        for (HudElement e : ELEMENTS) {
            e.render(ctx, this.width, this.height);
            int col = UiConfig.theme().accent;
            ctx.fill(e.x - 1, e.y - 1, e.x + e.w + 1, e.y, col);
            ctx.fill(e.x - 1, e.y + e.h, e.x + e.w + 1, e.y + e.h + 1, col);
            ctx.fill(e.x - 1, e.y - 1, e.x, e.y + e.h + 1, col);
            ctx.fill(e.x + e.w, e.y - 1, e.x + e.w + 1, e.y + e.h + 1, col);
        }

        ctx.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("HUD Editor - drag elements, scroll to scale, ESC to save"),
                this.width / 2, 8, 0xFFFFFFFF);

        super.render(ctx, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (click.button() == 0) {
            for (int i = ELEMENTS.size() - 1; i >= 0; i--) {
                HudElement e = ELEMENTS.get(i);
                if (mx >= e.x && mx <= e.x + e.w && my >= e.y && my <= e.y + e.h) {
                    dragging = e;
                    dragOffX = (int) (mx - e.x);
                    dragOffY = (int) (my - e.y);
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging != null) {
            int nx = (int) Math.max(0, Math.min(this.width - dragging.w, click.x() - dragOffX));
            int ny = (int) Math.max(0, Math.min(this.height - dragging.h, click.y() - dragOffY));
            dragging.x = (nx / 5) * 5;
            dragging.y = (ny / 5) * 5;
            return true;
        }
        return super.mouseDragged(click, dx, dy);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragging != null) {
            dragging.save();
            UiConfig.save();
            dragging = null;
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horiz, double vert) {
        for (HudElement e : ELEMENTS) {
            if (mx >= e.x && mx <= e.x + e.w && my >= e.y && my <= e.y + e.h) {
                e.scale = (float) Math.max(0.5, Math.min(2.0, e.scale + vert * 0.1));
                e.save();
                UiConfig.save();
                return true;
            }
        }
        return super.mouseScrolled(mx, my, horiz, vert);
    }

    @Override
    public void close() {
        for (HudElement e : ELEMENTS) e.save();
        UiConfig.save();
        super.close();
    }

    @Override
    public boolean shouldPause() { return false; }
}
