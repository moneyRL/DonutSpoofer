package com.donutspoofer.ui;

import net.minecraft.client.gui.DrawContext;

public abstract class HudElement {
    public final String id;
    public int x, y, w, h;
    public float scale = 1f;
    public boolean visible = true;

    protected HudElement(String id) { this.id = id; }

    public abstract void render(DrawContext ctx, int screenW, int screenH);

    public void load() {
        UiConfig.HudState s = UiConfig.getHud(id);
        this.x = s.x; this.y = s.y; this.w = s.w; this.h = s.h;
        this.scale = s.scale; this.visible = s.visible;
    }

    public void save() {
        UiConfig.HudState s = UiConfig.getHud(id);
        s.x = this.x; s.y = this.y; s.w = this.w; s.h = this.h;
        s.scale = this.scale; s.visible = this.visible;
    }
}
