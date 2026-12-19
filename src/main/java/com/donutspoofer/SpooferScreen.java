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
            {0xF20E0B16, 0xF2161224, 0xFF201A32, 0xFFB388FF, 0x338B5CF6, 0xFFF5EEFF, 0xFF9E93B0},
            {0xF2070F1A, 0xF20D1826, 0xFF132334, 0xFF38BDF8, 0x3314B8E0, 0xFFE0F2FE, 0xFF789BB5},
            {0xF212090C, 0xF21C0F13, 0xFF29151B, 0xFFFF6B81, 0x33E11D48, 0xFFFFF1F2, 0xFFB0868E},
            {0xF2110D08, 0xF21B150E, 0xFF271D13, 0xFFFBBF24, 0x33D97706, 0xFFFFF7ED, 0xFFB39B7A},
            {0xF2090F14, 0xF20F1820, 0xFF17242E, 0xFFBAE6FD, 0x330EA5E9, 0xFFF0F9FF, 0xFF88A2B4},
            {0xF2100E0E, 0xF2191515, 0xFF241D1D, 0xFFF5C26B, 0x33D99A2B, 0xFFFFF8EB, 0xFFB09F88},
            {0xF20E0916, 0xF2171026, 0xFF221736, 0xFFE879F9, 0x33C026D3, 0xFFFDF4FF, 0xFFB29BC6}
    };

    private int category = 0; // 0 = Visual, 1 = Client
    private int selectedVisual = 0;
    private int selectedClient = 1; // Default Theme
    private boolean showOnlyOn = false;
    private String searchText = "";
    private String activeField = null; // "search", "name", "money", "days", "hours"
    private String nameText = "";
    private String moneyText = "";
    private String daysText = "";
    private String hoursText = "";
    private String statusText = "Lumen Client ready.";
    private int statusTimer = 140;

    public SpooferScreen() {
        super(Text.literal("Lumen Client"));
    }

    @Override
    protected void init() {
        super.init();
        nameText = SpooferConfig.spoofName != null ? SpooferConfig.spoofName : "ab0dee";
        moneyText = MoneyFormatter.formatScoreboard(SpooferConfig.spoofedBalance);
        daysText = SpooferConfig.spoofPlaytimeDays != null ? SpooferConfig.spoofPlaytimeDays : "10";
        hoursText = SpooferConfig.spoofPlaytimeHours != null ? SpooferConfig.spoofPlaytimeHours : "3";
    }

    private int winW() { return Math.min(580, this.width - 16); }
    private int winH() { return Math.min(320, this.height - 16); }

    private void applySettings() {
        double parsed = MoneyFormatter.parseInput(moneyText);
        if (parsed >= 0) {
            SpooferConfig.spoofedBalance = parsed;
            SpooferConfig.spoofName = nameText.trim();
            SpooferConfig.spoofPlaytimeDays = daysText.trim();
            SpooferConfig.spoofPlaytimeHours = hoursText.trim();
            ConfigManager.save();
            setStatus("Scoreboard settings applied.");
            playClick(1.3f);
        } else {
            setStatus("Invalid money amount.");
            playClick(0.8f);
        }
    }

    private void setStatus(String msg) {
        statusText = msg;
        statusTimer = 160;
    }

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
        ctx.drawText(this.textRenderer, Text.literal(text).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(color & 0xFFFFFF)).withBold(false)), x, y, color, false);
    }

    private void roundedCard(DrawContext ctx, int x1, int y1, int x2, int y2, int fill, int border, int parentBg) {
        ctx.fill(x1, y1, x2, y2, fill);
        ctx.fill(x1, y1, x2, y1 + 1, border);
        ctx.fill(x1, y2 - 1, x2, y2, border);
        ctx.fill(x1, y1, x1 + 1, y2, border);
        ctx.fill(x2 - 1, y1, x2, y2, border);
        // Cut 2px corners for a subtle rounded feel
        ctx.fill(x1, y1, x1 + 2, y1 + 2, parentBg);
        ctx.fill(x2 - 2, y1, x2, y1 + 2, parentBg);
        ctx.fill(x1, y2 - 2, x1 + 2, y2, parentBg);
        ctx.fill(x2 - 2, y2 - 2, x2, y2, parentBg);
    }

    private void pillToggle(DrawContext ctx, int x, int y, boolean on) {
        int[] t = th();
        int track = on ? t[3] : 0xFF232833;
        ctx.fill(x, y, x + 24, y + 11, track);
        ctx.fill(x, y, x + 2, y + 11, 0x00000000);
        int thumbX = on ? x + 14 : x + 2;
        ctx.fill(thumbX, y + 2, thumbX + 8, y + 9, 0xFFFFFFFF);
    }

    private void drawInputBox(DrawContext ctx, int x, int y, int w, int h, String value, String fieldId) {
        int[] t = th();
        boolean active = fieldId.equals(activeField);
        ctx.fill(x, y, x + w, y + h, 0xFF0A0C12);
        ctx.fill(x, y, x + w, y + 1, active ? t[3] : 0xFF262C3A);
        ctx.fill(x, y + h - 1, x + w, y + h, active ? t[3] : 0xFF262C3A);
        ctx.fill(x, y, x + 1, y + h, active ? t[3] : 0xFF262C3A);
        ctx.fill(x + w - 1, y, x + w, y + h, active ? t[3] : 0xFF262C3A);
        drawText(ctx, value, x + 5, y + 5, t[5]);
        if (active && (System.currentTimeMillis() / 500) % 2 == 0) {
            int caretX = x + 5 + this.textRenderer.getWidth(value);
            ctx.fill(caretX, y + 4, caretX + 1, y + h - 4, t[3]);
        }
    }

    private String[] getVisualTitles() {
        return new String[]{"Spoofer", "Fake Elytra"};
    }

    private String[] getVisualSubs() {
        return new String[]{"Sidebar, /bal, /pay", "Copper Chestplate -> Elytra"};
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int w = winW(), h = winH();
        int ox = (this.width - w) / 2, oy = (this.height - h) / 2;
        int[] t = th();

        if (click.button() != 0) return super.mouseClicked(click, doubled);

        // Left panel: search box
        if (mx >= ox + 10 && mx <= ox + 130 && my >= oy + 32 && my <= oy + 48) {
            activeField = "search";
            playClick(1.1f);
            return true;
        }

        // Left panel: categories
        if (mx >= ox + 8 && mx <= ox + 132) {
            if (my >= oy + 62 && my <= oy + 82) {
                category = 0;
                activeField = null;
                playClick(1.15f);
                return true;
            }
            if (my >= oy + 86 && my <= oy + 106) {
                category = 1;
                activeField = null;
                playClick(1.15f);
                return true;
            }
        }

        // Middle panel: filter pills (All / On)
        int midX = ox + 140;
        int midW = 200;
        if (my >= oy + 14 && my <= oy + 28) {
            if (mx >= midX + 106 && mx <= midX + 148) {
                showOnlyOn = false;
                playClick(1.1f);
                return true;
            }
            if (mx >= midX + 152 && mx <= midX + 194) {
                showOnlyOn = true;
                playClick(1.1f);
                return true;
            }
        }

        // Middle panel: module cards
        if (mx >= midX + 6 && mx <= midX + midW - 6) {
            String[] titles = category == 0 ? getVisualTitles() : new String[]{"Settings", "Theme"};
            int cardY = oy + 36;
            for (int i = 0; i < titles.length; i++) {
                if (!matchesSearch(titles[i])) continue;
                if (my >= cardY && my <= cardY + 40) {
                    if (mx >= midX + midW - 40) {
                        // Toggle clicked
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
                            setStatus("Interface audio " + (SpooferConfig.soundEnabled ? "ON" : "OFF"));
                        }
                        ConfigManager.save();
                        playClick(1.25f);
                    } else {
                        if (category == 0) selectedVisual = i;
                        else selectedClient = i;
                        activeField = null;
                        setStatus(titles[i] + " selected.");
                        playClick(1.15f);
                    }
                    return true;
                }
                cardY += 46;
            }
        }

        // Right panel interactions
        int rx = ox + 348;
        int rw = w - 356;

        if (category == 0 && selectedVisual == 0) {
            if (my >= oy + 54 && my <= oy + 70 && mx >= rx + 68 && mx <= rx + rw - 14) {
                activeField = "name";
                playClick(1.1f);
                return true;
            }
            if (my >= oy + 78 && my <= oy + 94 && mx >= rx + 68 && mx <= rx + rw - 14) {
                activeField = "money";
                playClick(1.1f);
                return true;
            }
            if (my >= oy + 102 && my <= oy + 118 && mx >= rx + 68 && mx <= rx + 110) {
                activeField = "days";
                playClick(1.1f);
                return true;
            }
            if (my >= oy + 102 && my <= oy + 118 && mx >= rx + 118 && mx <= rx + rw - 14) {
                activeField = "hours";
                playClick(1.1f);
                return true;
            }
            if (my >= oy + 132 && my <= oy + 152 && mx >= rx + 14 && mx <= rx + 100) {
                applySettings();
                activeField = null;
                return true;
            }
        }

        if (category == 1 && selectedClient == 1) {
            // Rift Gold button
            if (my >= oy + 64 && my <= oy + 80 && mx >= rx + 12 && mx <= rx + rw - 12) {
                SpooferConfig.theme = 5;
                ConfigManager.save();
                setStatus("Theme: Rift Gold");
                playClick(1.3f);
                return true;
            }
            // 2x3 grid
            int gridY = oy + 86;
            int colW = (rw - 30) / 2;
            int[][] order = {{0, 1}, {2, 6}, {3, 4}};
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 2; col++) {
                    int idx = order[row][col];
                    int bx = rx + 12 + col * (colW + 6);
                    int by = gridY + row * 24;
                    if (mx >= bx && mx <= bx + colW && my >= by && my <= by + 20) {
                        SpooferConfig.theme = idx;
                        ConfigManager.save();
                        setStatus("Theme: " + THEME_NAMES[idx]);
                        playClick(1.3f);
                        return true;
                    }
                }
            }
        }

        if (category == 1 && selectedClient == 0) {
            if (my >= oy + 64 && my <= oy + 80 && mx >= rx + 140 && mx <= rx + 180) {
                SpooferConfig.soundEnabled = !SpooferConfig.soundEnabled;
                ConfigManager.save();
                setStatus("Interface audio " + (SpooferConfig.soundEnabled ? "ON" : "OFF"));
                playClick(1.2f);
                return true;
            }
        }

        activeField = null;
        return super.mouseClicked(click, doubled);
    }

    private boolean matchesSearch(String title) {
        if (searchText == null || searchText.isEmpty()) return true;
        return title.toLowerCase().contains(searchText.toLowerCase());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (activeField != null) {
            if (keyCode == 259) { // Backspace
                if (activeField.equals("search") && !searchText.isEmpty()) searchText = searchText.substring(0, searchText.length() - 1);
                if (activeField.equals("name") && !nameText.isEmpty()) nameText = nameText.substring(0, nameText.length() - 1);
                if (activeField.equals("money") && !moneyText.isEmpty()) moneyText = moneyText.substring(0, moneyText.length() - 1);
                if (activeField.equals("days") && !daysText.isEmpty()) daysText = daysText.substring(0, daysText.length() - 1);
                if (activeField.equals("hours") && !hoursText.isEmpty()) hoursText = hoursText.substring(0, hoursText.length() - 1);
                return true;
            }
            if (keyCode == 257 || keyCode == 335) { // Enter
                if (!activeField.equals("search")) applySettings();
                activeField = null;
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (activeField != null) {
            boolean valid = Character.isLetterOrDigit(chr) || chr == '.' || chr == '_' || chr == '$' || chr == ',' || chr == ' ';
            if (!valid) return true;
            if (activeField.equals("search") && searchText.length() < 18) searchText += chr;
            if (activeField.equals("name") && nameText.length() < 18) nameText += chr;
            if (activeField.equals("money") && moneyText.length() < 14) moneyText += chr;
            if (activeField.equals("days") && daysText.length() < 6) daysText += chr;
            if (activeField.equals("hours") && hoursText.length() < 6) hoursText += chr;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public void tick() {
        if (statusTimer > 0) statusTimer--;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);

        int w = winW(), h = winH();
        int ox = (this.width - w) / 2, oy = (this.height - h) / 2;
        int[] t = th();

        // Main background
        ctx.fill(ox, oy, ox + w, oy + h, t[0]);
        ctx.fill(ox, oy, ox + w, oy + 1, t[4]);
        ctx.fill(ox, oy + h - 1, ox + w, oy + h, t[4]);
        ctx.fill(ox, oy, ox + 1, oy + h, t[4]);
        ctx.fill(ox + w - 1, oy, ox + w, oy + h, t[4]);

        // ---- Left Sidebar ----
        int lx = ox + 6, lw = 128;
        roundedCard(ctx, lx, oy + 6, lx + lw, oy + h - 6, t[1], t[4], t[0]);

        // Logo
        ctx.fill(lx + 8, oy + 12, lx + 20, oy + 24, t[3]);
        drawText(ctx, "L", lx + 12, oy + 15, t[0]);
        drawText(ctx, "Lumen", lx + 25, oy + 15, t[5]);

        // Search box
        boolean searchActive = "search".equals(activeField);
        ctx.fill(lx + 6, oy + 32, lx + lw - 6, oy + 48, 0xFF0A0C12);
        ctx.fill(lx + 6, oy + 32, lx + lw - 6, oy + 33, searchActive ? t[3] : t[4]);
        drawText(ctx, searchText.isEmpty() ? "Search..." : searchText, lx + 10, oy + 37, searchText.isEmpty() ? t[6] : t[5]);

        drawText(ctx, "MODULES", lx + 8, oy + 52, t[6]);

        // Categories
        for (int i = 0; i < 2; i++) {
            boolean sel = category == i;
            int cy = oy + 62 + i * 24;
            roundedCard(ctx, lx + 6, cy, lx + lw - 6, cy + 20, sel ? t[4] : t[2], sel ? t[3] : t[1], t[1]);
            if (sel) ctx.fill(lx + 6, cy + 3, lx + 8, cy + 17, t[3]);
            drawText(ctx, i == 0 ? "Visual" : "Client", lx + 14, cy + 6, sel ? t[5] : t[6]);
        }

        // ---- Middle Panel ----
        int mx = ox + 140, mw = 200;
        roundedCard(ctx, mx, oy + 6, mx + mw, oy + h - 6, t[1], t[4], t[0]);
        drawText(ctx, category == 0 ? "Visual" : "Client", mx + 10, oy + 16, t[5]);

        // All / On pills
        roundedCard(ctx, mx + 106, oy + 14, mx + 148, oy + 28, !showOnlyOn ? t[4] : t[2], !showOnlyOn ? t[3] : t[4], t[1]);
        drawText(ctx, "All", mx + 119, oy + 18, !showOnlyOn ? t[5] : t[6]);
        roundedCard(ctx, mx + 152, oy + 14, mx + 194, oy + 28, showOnlyOn ? t[4] : t[2], showOnlyOn ? t[3] : t[4], t[1]);
        drawText(ctx, "On", mx + 167, oy + 18, showOnlyOn ? t[5] : t[6]);

        String[] titles = category == 0 ? getVisualTitles() : new String[]{"Settings", "Theme"};
        String[] subs = category == 0 ? getVisualSubs() : new String[]{"Audio and controls", "Interface palette"};

        int cy = oy + 36;
        for (int i = 0; i < titles.length; i++) {
            if (!matchesSearch(titles[i])) continue;
            boolean sel = (category == 0 ? selectedVisual : selectedClient) == i;
            boolean on = category == 0
                    ? (i == 0 ? SpooferConfig.enabled : SpooferConfig.fakeElytra)
                    : (i == 0 && SpooferConfig.soundEnabled);

            roundedCard(ctx, mx + 6, cy, mx + mw - 6, cy + 40, sel ? t[4] : t[2], sel ? t[3] : t[4], t[1]);
            if (sel) ctx.fill(mx + 6, cy + 4, mx + 8, cy + 36, t[3]);

            drawText(ctx, titles[i], mx + 14, cy + 9, t[5]);
            drawText(ctx, subs[i], mx + 14, cy + 23, t[6]);
            pillToggle(ctx, mx + mw - 36, cy + 14, on);

            cy += 46;
        }

        // ---- Right Panel ----
        int rx = ox + 348, rw = w - 356;
        roundedCard(ctx, rx, oy + 6, rx + rw, oy + h - 6, t[1], t[4], t[0]);

        if (category == 0) {
            String title = titles[Math.min(selectedVisual, titles.length - 1)];
            String sub = subs[Math.min(selectedVisual, subs.length - 1)];
            drawText(ctx, title, rx + 12, oy + 16, t[5]);
            drawText(ctx, sub, rx + 12, oy + 30, t[6]);

            if (selectedVisual == 0) {
                drawText(ctx, "Name", rx + 14, oy + 58, t[6]);
                drawInputBox(ctx, rx + 68, oy + 52, rw - 82, 18, nameText, "name");

                drawText(ctx, "Money", rx + 14, oy + 82, t[6]);
                drawInputBox(ctx, rx + 68, oy + 76, rw - 82, 18, moneyText, "money");

                drawText(ctx, "Days / Hrs", rx + 14, oy + 106, t[6]);
                drawInputBox(ctx, rx + 68, oy + 100, 40, 18, daysText, "days");
                drawInputBox(ctx, rx + 114, oy + 100, rw - 128, 18, hoursText, "hours");

                roundedCard(ctx, rx + 14, oy + 132, rx + 100, oy + 152, t[4], t[3], t[1]);
                drawText(ctx, "Apply", rx + 44, oy + 139, t[5]);
            } else {
                drawText(ctx, "Status: " + (SpooferConfig.fakeElytra ? "Enabled" : "Disabled"), rx + 14, oy + 58, t[5]);
                drawText(ctx, "Double-jump in air to glide.", rx + 14, oy + 78, t[6]);
                drawText(ctx, "Use firework rockets to boost.", rx + 14, oy + 92, t[6]);
                drawText(ctx, "Auto-lands before touching ground.", rx + 14, oy + 106, t[6]);
            }
        } else if (selectedClient == 1) {
            drawText(ctx, "Theme", rx + 12, oy + 16, t[5]);
            drawText(ctx, THEME_NAMES[SpooferConfig.theme], rx + 12, oy + 30, t[6]);

            // Rift Gold full-width button
            boolean rg = SpooferConfig.theme == 5;
            roundedCard(ctx, rx + 12, oy + 64, rx + rw - 12, oy + 80, rg ? 0xFFFFB6D9 : t[2], rg ? 0xFFFFFFFF : t[4], t[1]);
            ctx.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Rift Gold").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(rg ? 0xFF2A1018 : t[5])).withBold(false)), rx + rw / 2, oy + 69, t[5]);

            // 2x3 grid
            int gridY = oy + 86;
            int colW = (rw - 30) / 2;
            int[][] order = {{0, 1}, {2, 6}, {3, 4}};
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 2; col++) {
                    int idx = order[row][col];
                    int bx = rx + 12 + col * (colW + 6);
                    int by = gridY + row * 24;
                    boolean sel = SpooferConfig.theme == idx;
                    roundedCard(ctx, bx, by, bx + colW, by + 20, sel ? THEMES[idx][3] : t[2], sel ? 0xFFFFFFFF : t[4], t[1]);
                    drawText(ctx, THEME_NAMES[idx], bx + 8, by + 6, sel ? THEMES[idx][0] : t[5]);
                }
            }
        } else {
            drawText(ctx, "Settings", rx + 12, oy + 16, t[5]);
            drawText(ctx, "Interface Audio", rx + 14, oy + 68, t[5]);
            pillToggle(ctx, rx + 140, oy + 64, SpooferConfig.soundEnabled);
        }

        // Bottom status bar
        if (statusTimer > 0) {
            drawText(ctx, statusText, rx + 12, oy + h - 18, t[6]);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
