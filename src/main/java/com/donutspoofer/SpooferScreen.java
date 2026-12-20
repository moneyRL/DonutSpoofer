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
    // {bg, panel, card, accent, accentSoft, text, subText}
    private static final int[][] THEMES = {
            {0xF2100E18, 0xF2181425, 0xFF221D34, 0xFFB388FF, 0x338B5CF6, 0xFFF5EEFF, 0xFFA79BB8},
            {0xF208111C, 0xF20E1926, 0xFF132436, 0xFF38BDF8, 0x3314B8E0, 0xFFE0F2FE, 0xFF7DA2BF},
            {0xF2140A0D, 0xF21E1014, 0xFF2B161C, 0xFFFF6B81, 0x33E11D48, 0xFFFFF1F2, 0xFFB88A92},
            {0xF2130F0A, 0xF21D1610, 0xFF2A2015, 0xFFFBBF24, 0x33D97706, 0xFFFFF7ED, 0xFFB89F7D},
            {0xF20B1116, 0xF2111A22, 0xFF192630, 0xFFBAE6FD, 0x330EA5E9, 0xFFF0F9FF, 0xFF8CA6B8},
            {0xF2121010, 0xF21B1717, 0xFF261F1F, 0xFFF5C26B, 0x33D99A2B, 0xFFFFF8EB, 0xFFB5A38C},
            {0xF2100B18, 0xF2191228, 0xFF241938, 0xFFE879F9, 0x33C026D3, 0xFFFDF4FF, 0xFFB59EC9}
    };

    private static final String[][] PANELS = {
            {"Visual", "Spoofer", "Fake Elytra", "Fullbright", "Custom Glint"},
            {"Donut", "Fake /bal", "Fake /pay"},
            {"Client", "Settings", "Theme"}
    };

    private final int[] panelX = {20, 180, 340};
    private final int[] panelY = {20, 20, 20};
    private static final int PANEL_W = 150;
    private static final int HEADER_H = 20;
    private static final int ROW_H = 20;

    private int draggingPanel = -1;
    private double dragOffsetX, dragOffsetY;

    private String selectedModule = "Spoofer";
    private String statusText = "Lumen Client ready.";
    private int statusTimer = 160;

    private TextFieldWidget searchInput, nameInput, moneyInput, daysInput, hoursInput;
    private ButtonWidget applyButton;

    public SpooferScreen() {
        super(Text.literal("Lumen Client"));
    }

    @Override
    protected void init() {
        super.init();

        searchInput = new TextFieldWidget(this.textRenderer, 0, 0, 110, 16, Text.literal("Search modules..."));
        searchInput.setMaxLength(32);
        addDrawableChild(searchInput);

        nameInput = new TextFieldWidget(this.textRenderer, 0, 0, 80, 16, Text.literal("Name"));
        nameInput.setMaxLength(32);
        nameInput.setText(SpooferConfig.spoofName != null ? SpooferConfig.spoofName : "ab0dee");
        addDrawableChild(nameInput);

        moneyInput = new TextFieldWidget(this.textRenderer, 0, 0, 80, 16, Text.literal("Money"));
        moneyInput.setMaxLength(32);
        moneyInput.setText(MoneyFormatter.formatScoreboard(SpooferConfig.spoofedBalance));
        addDrawableChild(moneyInput);

        daysInput = new TextFieldWidget(this.textRenderer, 0, 0, 40, 16, Text.literal("Days"));
        daysInput.setMaxLength(8);
        daysInput.setText(SpooferConfig.spoofPlaytimeDays != null ? SpooferConfig.spoofPlaytimeDays : "10");
        addDrawableChild(daysInput);

        hoursInput = new TextFieldWidget(this.textRenderer, 0, 0, 40, 16, Text.literal("Hours"));
        hoursInput.setMaxLength(8);
        hoursInput.setText(SpooferConfig.spoofPlaytimeHours != null ? SpooferConfig.spoofPlaytimeHours : "3");
        addDrawableChild(hoursInput);

        applyButton = ButtonWidget.builder(Text.literal("Apply"), b -> applySettings())
                .dimensions(0, 0, 86, 18).build();
        addDrawableChild(applyButton);

        updateWidgetLayout();
    }

    private void updateWidgetLayout() {
        int rx = this.width - 270, ry = 120;
        boolean showScore = "Spoofer".equals(selectedModule);

        nameInput.setPosition(rx + 68, ry + 20); nameInput.setWidth(160);
        moneyInput.setPosition(rx + 68, ry + 44); moneyInput.setWidth(160);
        daysInput.setPosition(rx + 68, ry + 68); daysInput.setWidth(40);
        hoursInput.setPosition(rx + 114, ry + 68); hoursInput.setWidth(114);
        applyButton.setPosition(rx + 14, ry + 96); applyButton.setWidth(86);

        nameInput.visible = showScore; nameInput.setEditable(showScore);
        moneyInput.visible = showScore; moneyInput.setEditable(showScore);
        daysInput.visible = showScore; daysInput.setEditable(showScore);
        hoursInput.visible = showScore; hoursInput.setEditable(showScore);
        applyButton.visible = showScore; applyButton.active = showScore;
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
    }

    private void setStatus(String msg) { statusText = msg; statusTimer = 160; }

    private void playClick(float pitch) {
        if (!SpooferConfig.soundEnabled) return;
        var c = MinecraftClient.getInstance();
        if (c != null && c.player != null) {
            c.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.30f, pitch);
        }
    }

    private int[] th() {
        return THEMES[Math.max(0, Math.min(THEMES.length - 1, SpooferConfig.theme))];
    }

    private void drawText(DrawContext ctx, String text, int x, int y, int color) {
        ctx.drawText(this.textRenderer,
                Text.literal(text).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(color & 0xFFFFFF)).withBold(false)),
                x, y, color, false);
    }

    private boolean isModuleEnabled(String module) {
        return switch (module) {
            case "Spoofer" -> SpooferConfig.enabled;
            case "Fake Elytra" -> SpooferConfig.fakeElytra;
            case "Fullbright" -> SpooferConfig.soundEnabled;
            case "Custom Glint" -> false;
            case "Settings" -> SpooferConfig.soundEnabled;
            default -> true;
        };
    }

    private void toggleModule(String module) {
        switch (module) {
            case "Spoofer":
                SpooferConfig.enabled = !SpooferConfig.enabled;
                setStatus("Spoofer " + (SpooferConfig.enabled ? "ON" : "OFF"));
                break;
            case "Fake Elytra":
                SpooferConfig.fakeElytra = !SpooferConfig.fakeElytra;
                setStatus("Fake Elytra " + (SpooferConfig.fakeElytra ? "ON" : "OFF"));
                break;
            case "Settings":
                SpooferConfig.soundEnabled = !SpooferConfig.soundEnabled;
                setStatus("Audio " + (SpooferConfig.soundEnabled ? "ON" : "OFF"));
                break;
            default:
                setStatus(module + " toggled.");
                break;
        }
        ConfigManager.save();
        updateWidgetLayout();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (click.button() != 0) return super.mouseClicked(click, doubled);

        for (int p = 0; p < PANELS.length; p++) {
            int x = panelX[p], y = panelY[p];
            if (mx >= x && mx <= x + PANEL_W && my >= y && my <= y + HEADER_H) {
                draggingPanel = p;
                dragOffsetX = mx - x;
                dragOffsetY = my - y;
                return true;
            }
        }

        for (int p = 0; p < PANELS.length; p++) {
            String[] panel = PANELS[p];
            int x = panelX[p], y = panelY[p] + HEADER_H;
            for (int m = 1; m < panel.length; m++) {
                String mod = panel[m];
                if (mx >= x + 4 && mx <= x + PANEL_W - 4 && my >= y && my <= y + ROW_H - 2) {
                    selectedModule = mod;
                    playClick(1.15f);
                    if (mx >= x + PANEL_W - 20) {
                        toggleModule(mod);
                    }
                    updateWidgetLayout();
                    return true;
                }
                y += ROW_H;
            }
        }

        if ("Theme".equals(selectedModule)) {
            int rx = this.width - 270, ry = 120;
            int startY = ry + 24;
            for (int i = 0; i < THEME_NAMES.length; i++) {
                int col = i % 2, row = i / 2;
                int bx = rx + 14 + col * 120, by = startY + row * 24;
                if (mx >= bx && mx <= bx + 110 && my >= by && my <= by + 20) {
                    SpooferConfig.theme = i;
                    ConfigManager.save();
                    setStatus("Theme: " + THEME_NAMES[i]);
                    playClick(1.3f);
                    return true;
                }
            }
        }

        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (draggingPanel >= 0) {
            panelX[draggingPanel] = (int) Math.max(0, Math.min(this.width - PANEL_W, click.x() - dragOffsetX));
            panelY[draggingPanel] = (int) Math.max(0, Math.min(this.height - 100, click.y() - dragOffsetY));
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        draggingPanel = -1;
        return super.mouseReleased(click);
    }

    @Override
    public void tick() {
        if (statusTimer > 0) statusTimer--;
        updateWidgetLayout();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        updateWidgetLayout();

        int[] t = th();

        for (int p = 0; p < PANELS.length; p++) {
            String[] panel = PANELS[p];
            int x = panelX[p], y = panelY[p];
            int panelH = HEADER_H + (panel.length - 1) * ROW_H + 6;

            ctx.fill(x, y, x + PANEL_W, y + panelH, 0xF214141A);
            ctx.fill(x, y, x + PANEL_W, y + 1, 0xFF2A2A35);
            ctx.fill(x, y + panelH - 1, x + PANEL_W, y + panelH, 0xFF2A2A35);
            ctx.fill(x, y, x + 1, y + panelH, 0xFF2A2A35);
            ctx.fill(x + PANEL_W - 1, y, x + PANEL_W, y + panelH, 0xFF2A2A35);

            drawText(ctx, panel[0], x + 8, y + 6, 0xFFD4D4DC);
            drawText(ctx, "⋮⋮", x + PANEL_W - 16, y + 6, 0xFF6B7280);

            int rowY = y + HEADER_H;
            for (int m = 1; m < panel.length; m++) {
                String mod = panel[m];
                boolean hovered = mouseX >= x + 4 && mouseX <= x + PANEL_W - 4
                        && mouseY >= rowY && mouseY <= rowY + ROW_H - 2;
                boolean selected = mod.equals(selectedModule);
                boolean enabled = isModuleEnabled(mod);

                if (selected) {
                    ctx.fill(x + 4, rowY, x + PANEL_W - 4, rowY + ROW_H - 2, t[3]);
                    drawText(ctx, mod, x + 10, rowY + 5, 0xFF101014);
                } else if (hovered) {
                    ctx.fill(x + 4, rowY, x + PANEL_W - 4, rowY + ROW_H - 2, 0x332563EB);
                    drawText(ctx, mod, x + 10, rowY + 5, t[5]);
                } else {
                    drawText(ctx, mod, x + 10, rowY + 5, enabled ? t[5] : 0xFF6B7280);
                }

                int dotColor = enabled ? 0xFF22C55E : 0xFFEF4444;
                ctx.fill(x + PANEL_W - 14, rowY + 7, x + PANEL_W - 10, rowY + 11, dotColor);

                rowY += ROW_H;
            }
        }

        int rx = this.width - 270, ry = 120, rw = 250, rh = 160;
        ctx.fill(rx, ry, rx + rw, ry + rh, 0xF214141A);
        ctx.fill(rx, ry, rx + rw, ry + 1, 0xFF2A2A35);
        ctx.fill(rx, ry + rh - 1, rx + rw, ry + rh, 0xFF2A2A35);
        ctx.fill(rx, ry, rx + 1, ry + rh, 0xFF2A2A35);
        ctx.fill(rx + rw - 1, ry, rx + rw, ry + rh, 0xFF2A2A35);

        drawText(ctx, selectedModule, rx + 10, ry + 8, t[5]);

        if ("Spoofer".equals(selectedModule)) {
            drawText(ctx, "Name", rx + 14, ry + 24, t[6]);
            drawText(ctx, "Money", rx + 14, ry + 48, t[6]);
            drawText(ctx, "Days / Hrs", rx + 14, ry + 72, t[6]);
        } else if ("Fake Elytra".equals(selectedModule)) {
            drawText(ctx, "Status: " + (SpooferConfig.fakeElytra ? "Enabled" : "Disabled"), rx + 14, ry + 24, t[5]);
            drawText(ctx, "Double-jump in air to glide.", rx + 14, ry + 44, t[6]);
            drawText(ctx, "Use firework rockets to boost.", rx + 14, ry + 58, t[6]);
        } else if ("Theme".equals(selectedModule)) {
            int startY = ry + 24;
            for (int i = 0; i < THEME_NAMES.length; i++) {
                int col = i % 2, row = i / 2;
                int bx = rx + 14 + col * 120, by = startY + row * 24;
                boolean sel = SpooferConfig.theme == i;
                ctx.fill(bx, by, bx + 110, by + 20, sel ? THEMES[i][3] : 0xFF1F2430);
                drawText(ctx, THEME_NAMES[i], bx + 8, by + 6, sel ? THEMES[i][0] : 0xFFD4D4DC);
            }
        } else {
            drawText(ctx, "Toggle module on the left.", rx + 14, ry + 28, t[6]);
        }

        if (statusTimer > 0) {
            drawText(ctx, statusText, 20, this.height - 24, t[6]);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
