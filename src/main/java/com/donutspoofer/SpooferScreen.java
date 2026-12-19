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

    private static final String[][] PANELS = {
            {"Visual", "Spoofer", "Fake Elytra", "Fullbright", "Custom Glint"},
            {"Donut", "Fake /bal", "Fake /pay"},
            {"Client", "Settings", "Theme"}
    };

    private String selectedModule = "Spoofer";
    private String hoveredModule = null;
    private String statusText = "Lumen Client ready.";
    private int statusTimer = 160;

    private TextFieldWidget searchInput;
    private TextFieldWidget nameInput, moneyInput, daysInput, hoursInput;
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
        int ox = 20, oy = 20;
        // Search panel at right
        searchInput.setPosition(this.width - 150, oy + 18);
        searchInput.setWidth(120);
        searchInput.visible = true;
        searchInput.setEditable(true);

        boolean showScore = "Spoofer".equals(selectedModule);
        int rx = this.width - 270;
        int ry = 120;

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
        switch (module) {
            case "Spoofer": return SpooferConfig.enabled;
            case "Fake Elytra": return SpooferConfig.fakeElytra;
            case "Fullbright": return SpooferConfig.soundEnabled; // placeholder
            case "Custom Glint": return false; // placeholder
            case "Settings": return SpooferConfig.soundEnabled;
            default: return true;
        }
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
            case "Fullbright":
            case "Custom Glint":
                setStatus(module + " is cosmetic placeholder.");
                break;
            default:
                setStatus(module + " active.");
                break;
        }
        ConfigManager.save();
        updateWidgetLayout();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (click.button() != 0) return super.mouseClicked(click, doubled);

        int panelX = 20, panelY = 20, panelW = 150;

        // Search panel box click handled by widget; if click on panel background ignore
        if (mx >= this.width - 155 && mx <= this.width - 20 && my >= 20 && my <= 50) {
            return super.mouseClicked(click, doubled);
        }

        for (int p = 0; p < PANELS.length; p++) {
            String[] panel = PANELS[p];
            int y = panelY;
            // header
            if (mx >= panelX && mx <= panelX + panelW && my >= y && my <= y + 20) {
                return true;
            }
            y += 22;
            for (int m = 1; m < panel.length; m++) {
                String mod = panel[m];
                if (mx >= panelX + 4 && mx <= panelX + panelW - 4 && my >= y && my <= y + 18) {
                    selectedModule = mod;
                    playClick(1.15f);
                    // if click on right side toggle indicator area, toggle
                    if (mx >= panelX + panelW - 24) {
                        toggleModule(mod);
                    }
                    updateWidgetLayout();
                    return true;
                }
                y += 20;
            }
            panelX += panelW + 10;
            if (panelX > this.width - 340) break;
        }

        // Right settings card interactions
        int rx = this.width - 270, ry = 120;
        if ("Theme".equals(selectedModule)) {
            // Theme selection buttons in right card
            int startY = ry + 24;
            for (int i = 0; i < THEME_NAMES.length; i++) {
                int col = i % 2;
                int row = i / 2;
                int bx = rx + 14 + col * 120;
                int by = startY + row * 24;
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
    public void tick() {
        if (statusTimer > 0) statusTimer--;
        updateWidgetLayout();
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        updateWidgetLayout();

        int[] t = th();

        // dim backdrop like Anubis
        ctx.fill(0, 0, this.width, this.height, 0x99000000);

        hoveredModule = null;

        // Draw horizontal panels
        int panelX = 20, panelY = 20, panelW = 150;
        for (int p = 0; p < PANELS.length; p++) {
            String[] panel = PANELS[p];
            int rowCount = panel.length - 1;
            int panelH = 24 + rowCount * 20 + 6;

            // Panel background
            ctx.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xF214141A);
            ctx.fill(panelX, panelY, panelX + panelW, panelY + 1, 0xFF2A2A35);
            ctx.fill(panelX, panelY + panelH - 1, panelX + panelW, panelY + panelH, 0xFF2A2A35);
            ctx.fill(panelX, panelY, panelX + 1, panelY + panelH, 0xFF2A2A35);
            ctx.fill(panelX + panelW - 1, panelY, panelX + panelW, panelY + panelH, 0xFF2A2A35);

            // Header
            drawText(ctx, panel[0], panelX + 8, panelY + 6, 0xFFD4D4DC);
            drawText(ctx, "v", panelX + panelW - 14, panelY + 6, 0xFF9CA3AF);

            // Modules
            int y = panelY + 24;
            for (int m = 1; m < panel.length; m++) {
                String mod = panel[m];
                boolean hovered = mouseX >= panelX + 4 && mouseX <= panelX + panelW - 4
                        && mouseY >= y && mouseY <= y + 18;
                boolean selected = mod.equals(selectedModule);
                if (hovered) hoveredModule = mod;

                if (selected) {
                    ctx.fill(panelX + 4, y, panelX + panelW - 4, y + 18, t[3]);
                    drawText(ctx, mod, panelX + 10, y + 5, 0xFF101014);
                } else if (hovered) {
                    ctx.fill(panelX + 4, y, panelX + panelW - 4, y + 18, 0x332563EB);
                    drawText(ctx, mod, panelX + 10, y + 5, t[5]);
                } else {
                    drawText(ctx, mod, panelX + 10, y + 5, 0xFFD4D4DC);
                }

                // Enabled dot
                if (isModuleEnabled(mod)) {
                    ctx.fill(panelX + panelW - 14, y + 7, panelX + panelW - 10, y + 11, t[3]);
                }
                y += 20;
            }

            panelX += panelW + 10;
            if (panelX > this.width - 340) break;
        }

        // Search panel
        int sx = this.width - 155, sy = 20, sw = 135, sh = 42;
        ctx.fill(sx, sy, sx + sw, sy + sh, 0xF214141A);
        ctx.fill(sx, sy, sx + sw, sy + 1, 0xFF2A2A35);
        ctx.fill(sx, sy + sh - 1, sx + sw, sy + sh, 0xFF2A2A35);
        ctx.fill(sx, sy, sx + 1, sy + sh, 0xFF2A2A35);
        ctx.fill(sx + sw - 1, sy, sx + sw, sy + sh, 0xFF2A2A35);
        drawText(ctx, "Search", sx + 8, sy + 6, 0xFF9CA3AF);

        // Tooltip for hovered module
        if (hoveredModule != null && !hoveredModule.equals(selectedModule)) {
            String desc = switch (hoveredModule) {
                case "Spoofer" -> "Spoof sidebar name, money & playtime";
                case "Fake Elytra" -> "Copper Chestplate -> client-side Elytra flight";
                case "Fake /bal" -> "Client-side balance checks";
                case "Fake /pay" -> "Client-side payment simulation";
                case "Fullbright" -> "Fullbright cosmetic placeholder";
                case "Custom Glint" -> "Custom glint cosmetic placeholder";
                case "Settings" -> "Interface audio and controls";
                case "Theme" -> "Change the interface palette";
                default -> "";
            };
            if (!desc.isEmpty()) {
                int tx = mouseX + 14, ty = mouseY + 14;
                int tw = this.textRenderer.getWidth(desc) + 10;
                ctx.fill(tx, ty, tx + tw, ty + 20, 0xF0101014);
                ctx.fill(tx, ty, tx + tw, ty + 1, 0xFF2A2A35);
                ctx.fill(tx, ty + 19, tx + tw, ty + 20, 0xFF2A2A35);
                ctx.fill(tx, ty, tx + 1, ty + 20, 0xFF2A2A35);
                ctx.fill(tx + tw - 1, ty, tx + tw, ty + 20, 0xFF2A2A35);
                drawText(ctx, desc, tx + 5, ty + 6, 0xFFD4D4DC);
            }
        }

        // Right settings card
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
            drawText(ctx, "Restores server position on stop.", rx + 14, ry + 72, t[6]);
        } else if ("Theme".equals(selectedModule)) {
            int startY = ry + 24;
            for (int i = 0; i < THEME_NAMES.length; i++) {
                int col = i % 2;
                int row = i / 2;
                int bx = rx + 14 + col * 120;
                int by = startY + row * 24;
                boolean sel = SpooferConfig.theme == i;
                ctx.fill(bx, by, bx + 110, by + 20, sel ? THEMES[i][3] : 0xFF1F2430);
                ctx.fill(bx, by, bx + 110, by + 1, sel ? 0xFFFFFFFF : 0xFF2A2A35);
                ctx.fill(bx, by + 19, bx + 110, by + 20, sel ? 0xFFFFFFFF : 0xFF2A2A35);
                drawText(ctx, THEME_NAMES[i], bx + 8, by + 6, sel ? THEMES[i][0] : 0xFFD4D4DC);
            }
        } else if ("Settings".equals(selectedModule)) {
            drawText(ctx, "Interface Audio", rx + 14, ry + 28, t[5]);
            drawText(ctx, SpooferConfig.soundEnabled ? "ON" : "OFF", rx + 140, ry + 28, t[3]);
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
