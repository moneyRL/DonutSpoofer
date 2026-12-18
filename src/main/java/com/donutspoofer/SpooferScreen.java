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
import net.minecraft.util.Formatting;

public class SpooferScreen extends Screen {

    // ---- Themes ----
    private static final String[] THEME_NAMES = {
            "Amethyst Bloom", "Azure Drift", "Crimson Pulse",
            "Emberfall", "Winterglass", "Rift Gold", "Prism"
    };
    private static final String[] THEME_SUBS = {
            "Velvet plum + luminous lilac",
            "Ocean blue + electric cyan",
            "Rose red + warm ember",
            "Burned copper + golden amber",
            "Arctic cyan + moonlit ice",
            "Molten gold + amber glow",
            "Living spectrum + midnight glass"
    };
    // bg, panel, card, accent, accentSoft, text, subText
    private static final int[][] THEMES = {
            {0xF2100E18, 0xF2181425, 0xFF221D34, 0xFFB388FF, 0x338B5CF6, 0xFFF5EEFF, 0xFFA79BB8},
            {0xF208111C, 0xF20E1926, 0xFF132436, 0xFF38BDF8, 0x3314B8E0, 0xFFE0F2FE, 0xFF7DA2BF},
            {0xF2140A0D, 0xF21E1014, 0xFF2B161C, 0xFFFF6B81, 0x33E11D48, 0xFFFFF1F2, 0xFFB88A92},
            {0xF2130F0A, 0xF21D1610, 0xFF2A2015, 0xFFFBBF24, 0x33D97706, 0xFFFFF7ED, 0xFFB89F7D},
            {0xF20B1116, 0xF2111A22, 0xFF192630, 0xFFBAE6FD, 0x330EA5E9, 0xFFF0F9FF, 0xFF8CA6B8},
            {0xF2121010, 0xF21B1717, 0xFF261F1F, 0xFFF5C26B, 0x33D99A2B, 0xFFFFF8EB, 0xFFB5A38C},
            {0xF2100B18, 0xF2191228, 0xFF241938, 0xFFE879F9, 0x33C026D3, 0xFFFDF4FF, 0xFFB59EC9}
    };

    // ---- Layout & Navigation State ----
    private int category = 0; // 0 = Visual, 1 = Client
    private int selectedVisual = 0;
    private int selectedClient = 1; // Default to Theme tab
    private boolean showOnlyOn = false;
    private String statusText = "Lumen Client ready.";
    private int statusTimer = 120;

    // ---- Widgets ----
    private TextFieldWidget nameInput;
    private TextFieldWidget moneyInput;
    private TextFieldWidget daysInput;
    private TextFieldWidget hoursInput;
    private TextFieldWidget targetNameInput;
    private TextFieldWidget targetBalanceInput;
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
        this.addDrawableChild(nameInput);

        moneyInput = new TextFieldWidget(this.textRenderer, 0, 0, 80, 16, Text.literal("Money"));
        moneyInput.setMaxLength(32);
        moneyInput.setText(MoneyFormatter.formatScoreboard(SpooferConfig.spoofedBalance));
        this.addDrawableChild(moneyInput);

        daysInput = new TextFieldWidget(this.textRenderer, 0, 0, 36, 16, Text.literal("Days"));
        daysInput.setMaxLength(8);
        daysInput.setText(SpooferConfig.spoofPlaytimeDays);
        this.addDrawableChild(daysInput);

        hoursInput = new TextFieldWidget(this.textRenderer, 0, 0, 36, 16, Text.literal("Hours"));
        hoursInput.setMaxLength(8);
        hoursInput.setText(SpooferConfig.spoofPlaytimeHours);
        this.addDrawableChild(hoursInput);

        targetNameInput = new TextFieldWidget(this.textRenderer, 0, 0, 80, 16, Text.literal("Target"));
        targetNameInput.setMaxLength(32);
        this.addDrawableChild(targetNameInput);

        targetBalanceInput = new TextFieldWidget(this.textRenderer, 0, 0, 80, 16, Text.literal("Balance"));
        targetBalanceInput.setMaxLength(32);
        this.addDrawableChild(targetBalanceInput);

        applyButton = ButtonWidget.builder(Text.literal("Apply"), b -> {
            applySettings();
        }).dimensions(0, 0, 70, 18).build();
        this.addDrawableChild(applyButton);

        updateWidgetLayout();
    }

    private int getWinW() { return Math.min(480, this.width - 12); }
    private int getWinH() { return Math.min(250, this.height - 12); }

    private void updateWidgetLayout() {
        int winW = getWinW();
        int winH = getWinH();
        int ox = (this.width - winW) / 2;
        int oy = (this.height - winH) / 2;
        int rightX = ox + 278;
        int rightW = winW - 284;

        boolean showScoreFields = category == 0 && selectedVisual == 0;
        boolean showTargetFields = category == 0 && selectedVisual == 1;

        int tx = rightX + 58;
        int tw = Math.max(60, rightW - 70);

        nameInput.setPosition(tx, oy + 52); nameInput.setWidth(tw);
        moneyInput.setPosition(tx, oy + 74); moneyInput.setWidth(tw);
        daysInput.setPosition(tx, oy + 96); daysInput.setWidth(40);
        hoursInput.setPosition(tx + 46, oy + 96); hoursInput.setWidth(Math.max(30, tw - 46));

        targetNameInput.setPosition(tx, oy + 52); targetNameInput.setWidth(tw);
        targetBalanceInput.setPosition(tx, oy + 74); targetBalanceInput.setWidth(tw);

        applyButton.setPosition(rightX + 12, oy + 122);
        applyButton.setWidth(Math.min(90, rightW - 24));

        nameInput.visible = showScoreFields; nameInput.setEditable(showScoreFields);
        moneyInput.visible = showScoreFields; moneyInput.setEditable(showScoreFields);
        daysInput.visible = showScoreFields; daysInput.setEditable(showScoreFields);
        hoursInput.visible = showScoreFields; hoursInput.setEditable(showScoreFields);

        targetNameInput.visible = showTargetFields; targetNameInput.setEditable(showTargetFields);
        targetBalanceInput.visible = showTargetFields; targetBalanceInput.setEditable(showTargetFields);

        applyButton.visible = showScoreFields || showTargetFields;
        applyButton.active = applyButton.visible;
    }

    private void applySettings() {
        if (category == 0 && selectedVisual == 0) {
            double parsed = MoneyFormatter.parseInput(moneyInput.getText());
            if (parsed >= 0) {
                SpooferConfig.spoofedBalance = parsed;
                SpooferConfig.spoofName = nameInput.getText().trim();
                SpooferConfig.spoofPlaytimeDays = daysInput.getText().trim();
                SpooferConfig.spoofPlaytimeHours = hoursInput.getText().trim();
                setStatus("Scoreboard settings applied.");
                playSoftClick(1.3f);
            } else {
                setStatus("Invalid money amount.");
                playSoftClick(0.8f);
            }
        } else if (category == 0 && selectedVisual == 1) {
            String target = targetNameInput.getText().trim();
            double bal = MoneyFormatter.parseInput(targetBalanceInput.getText());
            if (!target.isEmpty() && bal >= 0) {
                PlayerBalanceTracker.setBalance(target, bal);
                FakeNametagManager.refresh(target);
                setStatus("Updated " + target + " -> " + MoneyFormatter.formatScoreboard(bal));
                playSoftClick(1.3f);
            } else {
                setStatus("Enter valid player & balance.");
                playSoftClick(0.8f);
            }
        }
        updateWidgetLayout();
    }

    private void setStatus(String msg) {
        this.statusText = msg;
        this.statusTimer = 140;
    }

    private void playSoftClick(float pitch) {
        if (!SpooferConfig.soundEnabled) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.player != null) {
            client.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 0.35f, pitch);
        }
    }

    private int[] t() { return THEMES[Math.max(0, Math.min(THEMES.length - 1, SpooferConfig.theme))]; }

    private void drawBox(DrawContext ctx, int x1, int y1, int x2, int y2, int fill, int border) {
        ctx.fill(x1, y1, x2, y2, fill);
        ctx.fill(x1, y1, x2, y1 + 1, border);
        ctx.fill(x1, y2 - 1, x2, y2, border);
        ctx.fill(x1, y1, x1 + 1, y2, border);
        ctx.fill(x2 - 1, y1, x2, y2, border);
    }

    private void drawPillToggle(DrawContext ctx, int x, int y, boolean on) {
        int[] th = t();
        int track = on ? th[3] : 0xFF2E3440;
        ctx.fill(x, y, x + 26, y + 12, track);
        int thumbX = on ? x + 15 : x + 2;
        ctx.fill(thumbX, y + 2, thumbX + 9, y + 10, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x();
        double my = click.y();
        int btn = click.button();

        int winW = getWinW();
        int winH = getWinH();
        int ox = (this.width - winW) / 2;
        int oy = (this.height - winH) / 2;
        int[] th = t();

        if (btn == 0) {
            // Left sidebar categories
            if (mx >= ox + 6 && mx <= ox + 102) {
                if (my >= oy + 56 && my <= oy + 74) {
                    category = 0;
                    updateWidgetLayout();
                    playSoftClick(1.2f);
                    return true;
                }
                if (my >= oy + 78 && my <= oy + 96) {
                    category = 1;
                    updateWidgetLayout();
                    playSoftClick(1.2f);
                    return true;
                }
            }

            // Middle panel filter All / On
            int midX = ox + 108;
            int midW = 158;
            if (mx >= midX + 86 && mx <= midX + 154 && my >= oy + 10 && my <= oy + 24) {
                showOnlyOn = !showOnlyOn;
                playSoftClick(1.15f);
                return true;
            }

            // Middle panel module cards
            if (mx >= midX + 4 && mx <= midX + midW - 4) {
                String[] titles = getModuleTitles();
                int yStart = oy + 30;
                for (int i = 0; i < titles.length; i++) {
                    int cardY = yStart + i * 36;
                    boolean visible = !showOnlyOn || isModuleOn(i);
                    if (!visible) continue;
                    if (my >= cardY && my <= cardY + 32) {
                        // Toggle switch area on right side of card
                        if (mx >= midX + midW - 36) {
                            toggleModule(i);
                            playSoftClick(isModuleOn(i) ? 1.25f : 1.05f);
                        } else {
                            if (category == 0) selectedVisual = i;
                            else selectedClient = i;
                            setStatus(titles[i] + " selected.");
                            playSoftClick(1.2f);
                        }
                        updateWidgetLayout();
                        return true;
                    }
                }
            }

            // Right panel theme buttons
            if (category == 1 && selectedClient == 1) {
                int rx = ox + 278;
                int rw = winW - 284;
                // Rift Gold (full width top)
                if (my >= oy + 60 && my <= oy + 76 && mx >= rx + 10 && mx <= rx + rw - 10) {
                    SpooferConfig.theme = 5;
                    setStatus("Theme changed to Rift Gold.");
                    playSoftClick(1.3f);
                    return true;
                }
                // 2x3 grid
                int gridY = oy + 80;
                int colW = (rw - 26) / 2;
                int[][] order = {{0, 1}, {2, 6}, {3, 4}};
                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 2; col++) {
                        int themeIdx = order[row][col];
                        int bx = rx + 10 + col * (colW + 6);
                        int by = gridY + row * 22;
                        if (mx >= bx && mx <= bx + colW && my >= by && my <= by + 18) {
                            SpooferConfig.theme = themeIdx;
                            setStatus("Theme changed to " + THEME_NAMES[themeIdx] + ".");
                            playSoftClick(1.3f);
                            return true;
                        }
                    }
                }
            }

            // Right panel Settings toggle (Client -> Settings)
            if (category == 1 && selectedClient == 0) {
                int rx = ox + 278;
                if (mx >= rx + 130 && mx <= rx + 170 && my >= oy + 58 && my <= oy + 76) {
                    SpooferConfig.soundEnabled = !SpooferConfig.soundEnabled;
                    setStatus("Interface audio " + (SpooferConfig.soundEnabled ? "ON" : "OFF") + ".");
                    playSoftClick(1.2f);
                    return true;
                }
            }
        }

        return super.mouseClicked(click, doubled);
    }

    private String[] getModuleTitles() {
        if (category == 0) {
            return new String[]{"Scoreboard Spoofer", "Fake /pay", "Fake /bal", "Nametag Balances", "Fake Elytra"};
        }
        return new String[]{"Settings", "Theme"};
    }

    private String[] getModuleSubtitles() {
        if (category == 0) {
            return new String[]{
                    "Spoof sidebar name, money & playtime",
                    "Local payment command & 2% tax",
                    "Local balance checks & chat output",
                    "Custom balance under player names",
                    "Cosmetic elytra module"
            };
        }
        return new String[]{"Module controls and interface audio", "Change the interface palette"};
    }

    private boolean isModuleOn(int index) {
        if (category == 0) {
            if (index == 4) return SpooferConfig.fakeElytra;
            return SpooferConfig.enabled;
        }
        return index == 0 ? SpooferConfig.soundEnabled : true;
    }

    private void toggleModule(int index) {
        if (category == 0) {
            if (index == 4) {
                SpooferConfig.fakeElytra = !SpooferConfig.fakeElytra;
                setStatus("Fake Elytra is " + (SpooferConfig.fakeElytra ? "ON." : "OFF."));
            } else {
                SpooferConfig.enabled = !SpooferConfig.enabled;
                setStatus("Spoofer is " + (SpooferConfig.enabled ? "ON." : "OFF."));
            }
        } else if (index == 0) {
            SpooferConfig.soundEnabled = !SpooferConfig.soundEnabled;
            setStatus("Interface audio " + (SpooferConfig.soundEnabled ? "ON." : "OFF."));
        }
    }

    @Override
    public void tick() {
        if (statusTimer > 0) statusTimer--;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        updateWidgetLayout();

        int winW = getWinW();
        int winH = getWinH();
        int ox = (this.width - winW) / 2;
        int oy = (this.height - winH) / 2;
        int[] th = t();

        // Outer window
        drawBox(context, ox, oy, ox + winW, oy + winH, th[0], th[4]);

        // ---- Left Sidebar ----
        int leftW = 100;
        drawBox(context, ox + 4, oy + 4, ox + leftW, oy + winH - 4, th[1], th[4]);

        // Logo
        context.fill(ox + 10, oy + 10, ox + 22, oy + 22, th[3]);
        context.drawTextWithShadow(this.textRenderer, Text.literal("L").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[0])).withBold(true)), ox + 14, oy + 12, th[0]);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Lumen Client").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5])).withBold(true)), ox + 26, oy + 12, th[5]);

        // Search box (visual)
        context.fill(ox + 8, oy + 28, ox + leftW - 4, oy + 42, th[0]);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Search").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6]))), ox + 14, oy + 31, th[6]);

        context.drawTextWithShadow(this.textRenderer, Text.literal("MODULES").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6])).withBold(true)), ox + 10, oy + 46, th[6]);

        // Category buttons
        boolean visSel = category == 0;
        context.fill(ox + 8, oy + 56, ox + leftW - 4, oy + 74, visSel ? th[4] : th[1]);
        if (visSel) context.fill(ox + 8, oy + 56, ox + 10, oy + 74, th[3]);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Visual").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(visSel ? th[3] : th[6]))), ox + 16, oy + 61, th[3]);

        boolean cliSel = category == 1;
        context.fill(ox + 8, oy + 78, ox + leftW - 4, oy + 96, cliSel ? th[4] : th[1]);
        if (cliSel) context.fill(ox + 8, oy + 78, ox + 10, oy + 96, th[3]);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Client").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(cliSel ? th[3] : th[6]))), ox + 16, oy + 83, th[3]);

        // ---- Middle Panel ----
        int midX = ox + 108;
        int midW = 158;
        drawBox(context, midX, oy + 4, midX + midW, oy + winH - 4, th[1], th[4]);

        context.drawTextWithShadow(this.textRenderer, Text.literal(category == 0 ? "Visual" : "Client").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5])).withBold(true)), midX + 8, oy + 10, th[5]);

        // All / On pills
        context.fill(midX + 86, oy + 10, midX + 120, oy + 23, !showOnlyOn ? th[4] : th[0]);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("All").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(!showOnlyOn ? th[3] : th[6]))), midX + 103, oy + 13, th[3]);
        context.fill(midX + 122, oy + 10, midX + 154, oy + 23, showOnlyOn ? th[4] : th[0]);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("On").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(showOnlyOn ? th[3] : th[6]))), midX + 138, oy + 13, th[3]);

        String[] titles = getModuleTitles();
        String[] subs = getModuleSubtitles();
        int cardY = oy + 30;
        for (int i = 0; i < titles.length; i++) {
            boolean on = isModuleOn(i);
            if (showOnlyOn && !on) continue;
            boolean sel = (category == 0 ? selectedVisual == i : selectedClient == i);

            drawBox(context, midX + 4, cardY, midX + midW - 4, cardY + 32, sel ? th[4] : th[2], sel ? th[3] : th[4]);
            if (sel) context.fill(midX + 4, cardY, midX + 6, cardY + 32, th[3]);

            context.drawTextWithShadow(this.textRenderer, Text.literal(titles[i]).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5])).withBold(true)), midX + 10, cardY + 6, th[5]);
            context.drawTextWithShadow(this.textRenderer, Text.literal(subs[i]).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6]))), midX + 10, cardY + 18, th[6]);
            drawPillToggle(context, midX + midW - 32, cardY + 10, on);

            cardY += 36;
        }

        // ---- Right Panel ----
        int rx = ox + 278;
        int rw = winW - 284;
        drawBox(context, rx, oy + 4, rx + rw, oy + winH - 4, th[1], th[4]);

        if (category == 0) {
            String title = titles[Math.min(selectedVisual, titles.length - 1)];
            String sub = subs[Math.min(selectedVisual, subs.length - 1)];
            context.drawTextWithShadow(this.textRenderer, Text.literal(title).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5])).withBold(true)), rx + 10, oy + 10, th[5]);
            context.drawTextWithShadow(this.textRenderer, Text.literal(sub).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6]))), rx + 10, oy + 22, th[6]);

            if (selectedVisual == 0) {
                context.drawTextWithShadow(this.textRenderer, Text.literal("Name").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6]))), rx + 10, oy + 56, th[6]);
                context.drawTextWithShadow(this.textRenderer, Text.literal("Money").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6]))), rx + 10, oy + 78, th[6]);
                context.drawTextWithShadow(this.textRenderer, Text.literal("Days / Hrs").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6]))), rx + 10, oy + 100, th[6]);
            } else if (selectedVisual == 1) {
                context.drawTextWithShadow(this.textRenderer, Text.literal("Player").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6]))), rx + 10, oy + 56, th[6]);
                context.drawTextWithShadow(this.textRenderer, Text.literal("Balance").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6]))), rx + 10, oy + 78, th[6]);
            } else {
                context.drawTextWithShadow(this.textRenderer, Text.literal("Status: " + (SpooferConfig.enabled ? "Active" : "Disabled")).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5]))), rx + 10, oy + 56, th[5]);
                context.drawTextWithShadow(this.textRenderer, Text.literal("Use the toggle switch on the left card.").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6]))), rx + 10, oy + 70, th[6]);
            }
        } else {
            if (selectedClient == 0) {
                context.drawTextWithShadow(this.textRenderer, Text.literal("Settings").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5])).withBold(true)), rx + 10, oy + 10, th[5]);
                context.drawTextWithShadow(this.textRenderer, Text.literal("Module controls and interface audio").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6]))), rx + 10, oy + 22, th[6]);
                context.drawTextWithShadow(this.textRenderer, Text.literal("Interface Audio").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5]))), rx + 10, oy + 62, th[5]);
                drawPillToggle(context, rx + 135, oy + 60, SpooferConfig.soundEnabled);
            } else {
                context.drawTextWithShadow(this.textRenderer, Text.literal("Theme").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5])).withBold(true)), rx + 10, oy + 10, th[5]);
                context.drawTextWithShadow(this.textRenderer, Text.literal("Change the interface palette").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6]))), rx + 10, oy + 22, th[6]);
                context.drawTextWithShadow(this.textRenderer, Text.literal("Theme").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[5])).withBold(true)), rx + 10, oy + 40, th[5]);
                context.drawTextWithShadow(this.textRenderer, Text.literal(THEME_NAMES[SpooferConfig.theme] + "  •  " + THEME_SUBS[SpooferConfig.theme]).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6]))), rx + 48, oy + 40, th[6]);

                // Rift Gold button
                boolean rgSel = SpooferConfig.theme == 5;
                drawBox(context, rx + 10, oy + 58, rx + rw - 10, oy + 76, rgSel ? 0xFFFFB6D9 : th[2], rgSel ? 0xFFFFFFFF : th[4]);
                context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("Rift Gold").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgSel ? 0xFF2A1018 : th[5])).withBold(true)), rx + rw / 2, oy + 64, th[5]);

                // 2x3 grid
                int gridY = oy + 80;
                int colW = (rw - 26) / 2;
                int[][] order = {{0, 1}, {2, 6}, {3, 4}};
                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 2; col++) {
                        int idx = order[row][col];
                        boolean sel = SpooferConfig.theme == idx;
                        int bx = rx + 10 + col * (colW + 6);
                        int by = gridY + row * 22;
                        int[] tth = THEMES[idx];
                        drawBox(context, bx, by, bx + colW, by + 18, sel ? tth[3] : th[2], sel ? 0xFFFFFFFF : th[4]);
                        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(THEME_NAMES[idx]).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(sel ? tth[0] : th[5])).withBold(sel)), bx + colW / 2, by + 5, th[5]);
                    }
                }
            }
        }

        // Bottom status text
        if (statusTimer > 0) {
            context.drawTextWithShadow(this.textRenderer, Text.literal(statusText).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(th[6]))), rx + 10, oy + winH - 16, th[6]);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
