package com.donutspoofer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;

public class SpooferScreen extends Screen {

    private static final String[] THEME_NAMES = {
            "Amethyst Bloom", "Azure Drift", "Crimson Pulse",
            "Emberfall", "Winterglass", "Rift Gold", "Prism"
    };
    private static final int[][] THEMES = {
            {0xF2100E18, 0xF2181425, 0xFF221D34, 0xFFB388FF, 0x338B5CF6, 0xFFF5EEFF, 0xFFA79BB8},
            {0xF208111C, 0xF20E1926, 0xFF132436, 0xFF38BDF8, 0x3314B8E0, 0xFFE0F2FE, 0xFF7DA2BF},
            {0xF2140A0D, 0xF21E1014, 0xFF2B161C, 0xFFFF6B81, 0x33E11D48, 0xFFFFF1F2, 0xFFB88A92},
            {0xF2130F0A, 0xF21D1610, 0xFF2A2015, 0xFFFBBF24, 0x33D97706, 0xFFFFF7ED, 0xFFB89F7D},
            {0xF20B1116, 0xF2111A22, 0xFF192630, 0xFFBAE6FD, 0x330EA5E9, 0xFFF0F9FF, 0xFF8CA6B8},
            {0xF2121010, 0xF21B1717, 0xFF261F1F, 0xFFF5C26B, 0x33D99A2B, 0xFFFFF8EB, 0xFFB5A38C},
            {0xF2100B18, 0xF2191228, 0xFF241938, 0xFFE879F9, 0x33C026D3, 0xFFFDF4FF, 0xFFB59EC9}
    };

    private int category = 0;
    private int selectedVisual = 0;
    private int selectedClient = 1;
    private String statusText = "Lumen Client ready.";
    private int statusTimer = 120;

    private TextFieldWidget nameInput, moneyInput, daysInput, hoursInput;
    private ButtonWidget applyButton;

    public SpooferScreen() {
        super(Text.literal("Lumen Client"));
    }

    @Override
    protected void init() {
        super.init();

        nameInput = new TextFieldWidget(this.textRenderer, 0, 0, 80, 16, Text.literal("Name"));
        nameInput.setMaxLength(32);
        nameInput.setText(SpooferConfig.spoofName);
        addDrawableChild(nameInput);

        moneyInput = new TextFieldWidget(this.textRenderer, 0, 0, 80, 16, Text.literal("Money"));
        moneyInput.setMaxLength(32);
        moneyInput.setText(MoneyFormatter.formatScoreboard(SpooferConfig.spoofedBalance));
        addDrawableChild(moneyInput);

        daysInput = new TextFieldWidget(this.textRenderer, 0, 0, 36, 16, Text.literal("Days"));
        daysInput.setMaxLength(8);
        daysInput.setText(SpooferConfig.spoofPlaytimeDays);
        addDrawableChild(daysInput);

        hoursInput = new TextFieldWidget(this.textRenderer, 0, 0, 36, 16, Text.literal("Hours"));
        hoursInput.setMaxLength(8);
        hoursInput.setText(SpooferConfig.spoofPlaytimeHours);
        addDrawableChild(hoursInput);

        applyButton = ButtonWidget.builder(Text.literal("Apply"), b -> applySettings())
                .dimensions(0, 0, 70, 18).build();
        addDrawableChild(applyButton);

        updateWidgetLayout();
    }

    private int winW() { return Math.min(480, this.width - 12); }
    private int winH() { return Math.min(250, this.height - 12); }

    private void updateWidgetLayout() {
        int w = winW(), h = winH();
        int ox = (this.width - w) / 2, oy = (this.height - h) / 2;
        int rx = ox + 278, rw = w - 284;

        boolean show = category == 0 && selectedVisual == 0;

        int tx = rx + 58;
        int tw = Math.max(60, rw - 70);

        nameInput.setPosition(tx, oy + 52);
        nameInput.setWidth(tw);

        moneyInput.setPosition(tx, oy + 74);
        moneyInput.setWidth(tw);

        daysInput.setPosition(tx, oy + 96);
        daysInput.setWidth(40);

        hoursInput.setPosition(tx + 46, oy + 96);
        hoursInput.setWidth(Math.max(30, tw - 46));

        applyButton.setPosition(rx + 12, oy + 122);
        applyButton.setWidth(Math.min(90, rw - 24));

        nameInput.visible = show;
        nameInput.setEditable(show);
        moneyInput.visible = show;
        moneyInput.setEditable(show);
        daysInput.visible = show;
        daysInput.setEditable(show);
        hoursInput.visible = show;
        hoursInput.setEditable(show);
        applyButton.visible = show;
        applyButton.active = show;
    }

    private void applySettings() {
        double parsed = MoneyFormatter.parseInput(moneyInput.getText());
        if (parsed >= 0) {
            SpooferConfig.spoofedBalance = parsed;
            SpooferConfig.spoofName = nameInput.getText().trim();
            SpooferConfig.spoofPlaytimeDays = daysInput.getText().trim();
            SpooferConfig.spoofPlaytimeHours = hoursInput.getText().trim();
            ConfigManager.save();
            setStatus("Settings applied.");
            playClick(1.3f);
        } else {
            setStatus("Invalid money amount.");
            playClick(0.8f);
        }
        updateWidgetLayout();
    }

    private void setStatus(String msg) {
        statusText = msg;
        statusTimer = 140;
    }

    private void playClick(float pitch) {
        if (!SpooferConfig.soundEnabled) return;
        var c = MinecraftClient.getInstance();
        if (c != null && c.player != null) {
            c.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.35f, pitch);
        }
    }

    private int[] t() {
        return THEMES[Math.max(0, Math.min(THEMES.length - 1, SpooferConfig.theme))];
    }

    private void box(DrawContext ctx, int x1, int y1, int x2, int y2, int fill, int border) {
        ctx.fill(x1, y1, x2, y2, fill);
        ctx.fill(x1, y1, x2, y1 + 1, border);
        ctx.fill(x1, y2 - 1, x2, y2, border);
        ctx.fill(x1, y1, x1 + 1, y2, border);
        ctx.fill(x2 - 1, y1, x2, y2, border);
    }

    private void toggle(DrawContext ctx, int x, int y, boolean on) {
        int[] th = t();
        ctx.fill(x, y, x + 26, y + 12, on ? th[3] : 0xFF2E3440);
        int tx = on ? x + 15 : x + 2;
        ctx.fill(tx, y + 2, tx + 9, y + 10, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int w = winW(), h = winH();
        int ox = (this.width - w) / 2, oy = (this.height - h) / 2;

        if (click.button() == 0) {
            // Left sidebar categories
            if (mx >= ox + 6 && mx <= ox + 102) {
                if (my >= oy + 56 && my <= oy + 74) {
                    category = 0;
                    updateWidgetLayout();
                    playClick(1.2f);
                    return true;
                }
                if (my >= oy + 78 && my <= oy + 96) {
                    category = 1;
                    updateWidgetLayout();
                    playClick(1.2f);
                    return true;
                }
            }

            // Middle panel cards
            if (mx >= ox + 108 + 4 && mx <= ox + 108 + 158 - 4) {
                int cardY = oy + 30;
                for (int i = 0; i < 2; i++) {
                    if (my >= cardY && my <= cardY + 32) {
                        if (mx >= ox + 108 + 158 - 36) {
                            if (category == 0) {
                                if (i == 0) {
                                    SpooferConfig.enabled = !SpooferConfig.enabled;
                                    setStatus("Spoofer " + (SpooferConfig.enabled ? "ON" : "OFF"));
                                } else {
                                    SpooferConfig.fakeElytra = !SpooferConfig.fakeElytra;
                                    setStatus("Fake Elytra " + (SpooferConfig.fakeElytra ? "ON" : "OFF"));
                                }
                            } else if (i == 0) {
                                SpooferConfig.soundEnabled = !SpooferConfig.soundEnabled;
                                setStatus("Audio " + (SpooferConfig.soundEnabled ? "ON" : "OFF"));
                            }
                            ConfigManager.save();
                            playClick(1.25f);
                        } else {
                            if (category == 0) selectedVisual = i;
                            else selectedClient = i;
                            setStatus("Module selected.");
                            playClick(1.2f);
                        }
                        updateWidgetLayout();
                        return true;
                    }
                    cardY += 36;
                }
            }

            // Right panel theme buttons
            if (category == 1 && selectedClient == 1) {
                int rx = ox + 278, rw = w - 284;

                if (my >= oy + 60 && my <= oy + 76 && mx >= rx + 10 && mx <= rx + rw - 10) {
                    SpooferConfig.theme = 5;
                    ConfigManager.save();
                    setStatus("Theme: Rift Gold");
                    playClick(1.3f);
                    return true;
                }

                int gridY = oy + 80;
                int colW = (rw - 26) / 2;
                int[][] order = {{0, 1}, {2, 6}, {3, 4}};
                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 2; col++) {
                        int idx = order[row][col];
                        int bx = rx + 10 + col * (colW + 6);
                        int by = gridY + row * 22;
                        if (mx >= bx && mx <= bx + colW && my >= by && my <= by + 18) {
                            SpooferConfig.theme = idx;
                            ConfigManager.save();
                            setStatus("Theme: " + THEME_NAMES[idx]);
                            playClick(1.3f);
                            return true;
                        }
                    }
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public void tick() {
        if (statusTimer > 0) statusTimer--;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        updateWidgetLayout();

        int w = winW(), h = winH();
        int ox = (this.width - w) / 2, oy = (this.height - h) / 2;
        int[] th = t();

        box(ctx, ox, oy, ox + w, oy + h, th[0], th[4]);

        // Left sidebar
        box(ctx, ox + 4, oy + 4, ox + 100, oy + h - 4, th[1], th[4]);

        ctx.fill(ox + 10, oy + 10, ox + 22, oy + 22, th[3]);
        ctx.drawText(this.textRenderer, Text.literal("L").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[0])).withBold(false)), ox + 14, oy + 13, th[0], true);
        ctx.drawText(this.textRenderer, Text.literal("Lumen").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5])).withBold(false)), ox + 26, oy + 13, th[5], true);

        ctx.fill(ox + 8, oy + 28, ox + 96, oy + 42, th[0]);
        ctx.drawText(this.textRenderer, Text.literal("Search").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6])).withBold(false)), ox + 14, oy + 32, th[6], true);
        ctx.drawText(this.textRenderer, Text.literal("MODULES").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6])).withBold(false)), ox + 10, oy + 47, th[6], true);

        for (int i = 0; i < 2; i++) {
            boolean sel = category == i;
            ctx.fill(ox + 8, oy + 56 + i * 22, ox + 96, oy + 74 + i * 22, sel ? th[4] : th[1]);
            if (sel) ctx.fill(ox + 8, oy + 56 + i * 22, ox + 10, oy + 74 + i * 22, th[3]);
            ctx.drawText(this.textRenderer, Text.literal(i == 0 ? "Visual" : "Client").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(sel ? th[3] : th[6])).withBold(false)), ox + 16, oy + 61 + i * 22, th[3], true);
        }

        // Middle panel
        int mx = ox + 108, mw = 158;
        box(ctx, mx, oy + 4, mx + mw, oy + h - 4, th[1], th[4]);
        ctx.drawText(this.textRenderer, Text.literal(category == 0 ? "Visual" : "Client").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5])).withBold(false)), mx + 8, oy + 12, th[5], true);

        String[] titles = category == 0
                ? new String[]{"Spoofer", "Fake Elytra"}
                : new String[]{"Settings", "Theme"};
        String[] subs = category == 0
                ? new String[]{"Sidebar, /bal, /pay", "Copper Chestplate -> Elytra"}
                : new String[]{"Audio and controls", "Interface palette"};

        int cy = oy + 30;
        for (int i = 0; i < titles.length; i++) {
            boolean sel = (category == 0 ? selectedVisual : selectedClient) == i;
            box(ctx, mx + 4, cy, mx + mw - 4, cy + 32, sel ? th[4] : th[2], sel ? th[3] : th[4]);
            if (sel) ctx.fill(mx + 4, cy, mx + 6, cy + 32, th[3]);

            ctx.drawText(this.textRenderer, Text.literal(titles[i]).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5])).withBold(false)), mx + 10, cy + 7, th[5], true);
            ctx.drawText(this.textRenderer, Text.literal(subs[i]).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6])).withBold(false)), mx + 10, cy + 19, th[6], true);

            boolean on = category == 0
                    ? (i == 0 ? SpooferConfig.enabled : SpooferConfig.fakeElytra)
                    : (i == 0 && SpooferConfig.soundEnabled);
            toggle(ctx, mx + mw - 32, cy + 10, on);

            cy += 36;
        }

        // Right panel
        int rx = ox + 278, rw = w - 284;
        box(ctx, rx, oy + 4, rx + rw, oy + h - 4, th[1], th[4]);

        if (category == 0) {
            String title = titles[Math.min(selectedVisual, titles.length - 1)];
            String sub = subs[Math.min(selectedVisual, subs.length - 1)];

            ctx.drawText(this.textRenderer, Text.literal(title).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5])).withBold(false)), rx + 10, oy + 12, th[5], true);
            ctx.drawText(this.textRenderer, Text.literal(sub).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6])).withBold(false)), rx + 10, oy + 24, th[6], true);

            if (selectedVisual == 0) {
                ctx.drawText(this.textRenderer, Text.literal("Name").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6])).withBold(false)), rx + 10, oy + 56, th[6], true);
                ctx.drawText(this.textRenderer, Text.literal("Money").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6])).withBold(false)), rx + 10, oy + 78, th[6], true);
                ctx.drawText(this.textRenderer, Text.literal("Days / Hrs").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6])).withBold(false)), rx + 10, oy + 100, th[6], true);
            } else {
                ctx.drawText(this.textRenderer, Text.literal("Status: " + (SpooferConfig.fakeElytra ? "Enabled" : "Disabled")).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5])).withBold(false)), rx + 10, oy + 60, th[5], true);
                ctx.drawText(this.textRenderer, Text.literal("Double-jump with a Copper Chestplate").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6])).withBold(false)), rx + 10, oy + 76, th[6], true);
                ctx.drawText(this.textRenderer, Text.literal("to glide. Rocket boost works.").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6])).withBold(false)), rx + 10, oy + 90, th[6], true);
            }
        } else if (selectedClient == 1) {
            ctx.drawText(this.textRenderer, Text.literal("Theme").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5])).withBold(false)), rx + 10, oy + 12, th[5], true);
            ctx.drawText(this.textRenderer, Text.literal("Change palette").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6])).withBold(false)), rx + 10, oy + 24, th[6], true);
            ctx.drawText(this.textRenderer, Text.literal(THEME_NAMES[SpooferConfig.theme]).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5])).withBold(false)), rx + 10, oy + 44, th[5], true);

            int gy = oy + 60, cw = (rw - 26) / 2;
            int[][] order = {{0, 1}, {2, 6}, {3, 4}};
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 2; col++) {
                    int idx = order[row][col];
                    int bx = rx + 10 + col * (cw + 6), by = gy + row * 22;
                    boolean sel = SpooferConfig.theme == idx;
                    box(ctx, bx, by, bx + cw, by + 18, sel ? THEMES[idx][3] : th[2], sel ? 0xFFFFFFFF : th[4]);
                    ctx.drawText(this.textRenderer, Text.literal(THEME_NAMES[idx]).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(sel ? THEMES[idx][0] : th[5])).withBold(false)), bx + 8, by + 5, th[5], true);
                }
            }
        } else {
            ctx.drawText(this.textRenderer, Text.literal("Settings").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5])).withBold(false)), rx + 10, oy + 12, th[5], true);
            ctx.drawText(this.textRenderer, Text.literal("Interface audio").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5])).withBold(false)), rx + 10, oy + 60, th[5], true);
            toggle(ctx, rx + 130, oy + 58, SpooferConfig.soundEnabled);
        }

        if (statusTimer > 0) {
            ctx.drawText(this.textRenderer, Text.literal(statusText).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6])).withBold(false)), rx + 10, oy + h - 18, th[6], true);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
