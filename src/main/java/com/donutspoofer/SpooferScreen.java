package com.donutspoofer;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class SpooferScreen extends Screen {
    private TextFieldWidget nameInput;
    private TextFieldWidget moneyInput;
    private TextFieldWidget daysInput;
    private TextFieldWidget hoursInput;
    private TextFieldWidget targetNameInput;
    private TextFieldWidget targetBalanceInput;
    private ButtonWidget setButton;
    private Text feedbackText = Text.empty();
    private int feedbackTimer = 0;

    private static final int CARD_W = 280;
    private static final int CARD_H_ON = 225;
    private static final int CARD_H_OFF = 68;

    public SpooferScreen() {
        super(Text.literal("Scoreboard Spoofer"));
    }

    @Override
    protected void init() {
        super.init();
        int centerX = (this.width - CARD_W) / 2;
        int startY = (this.height - CARD_H_ON) / 2;

        int inputX = centerX + 115;
        int inputW = CARD_W - 127;

        nameInput = new TextFieldWidget(this.textRenderer, inputX, startY + 42, inputW, 18, Text.literal("Name"));
        nameInput.setMaxLength(32);
        nameInput.setText(SpooferConfig.spoofName);
        this.addDrawableChild(nameInput);

        moneyInput = new TextFieldWidget(this.textRenderer, inputX, startY + 66, inputW, 18, Text.literal("Money"));
        moneyInput.setMaxLength(32);
        moneyInput.setText(MoneyFormatter.formatScoreboard(SpooferConfig.spoofedBalance));
        this.addDrawableChild(moneyInput);

        daysInput = new TextFieldWidget(this.textRenderer, inputX, startY + 90, 64, 18, Text.literal("Days"));
        daysInput.setMaxLength(8);
        daysInput.setText(SpooferConfig.spoofPlaytimeDays);
        this.addDrawableChild(daysInput);

        hoursInput = new TextFieldWidget(this.textRenderer, inputX + 70, startY + 90, inputW - 70, 18, Text.literal("Hours"));
        hoursInput.setMaxLength(8);
        hoursInput.setText(SpooferConfig.spoofPlaytimeHours);
        this.addDrawableChild(hoursInput);

        // Target Player Name & Their Balance boxes under the current Name box section
        targetNameInput = new TextFieldWidget(this.textRenderer, inputX, startY + 122, inputW, 18, Text.literal("Target Name"));
        targetNameInput.setMaxLength(32);
        this.addDrawableChild(targetNameInput);

        targetBalanceInput = new TextFieldWidget(this.textRenderer, inputX, startY + 146, inputW, 18, Text.literal("Target Balance"));
        targetBalanceInput.setMaxLength(32);
        this.addDrawableChild(targetBalanceInput);

        setButton = ButtonWidget.builder(Text.literal("Set"), b -> {
            double parsedMoney = MoneyFormatter.parseInput(moneyInput.getText());
            if (parsedMoney >= 0) {
                SpooferConfig.spoofedBalance = parsedMoney;
                SpooferConfig.spoofName = nameInput.getText().trim();
                SpooferConfig.spoofPlaytimeDays = daysInput.getText().trim();
                SpooferConfig.spoofPlaytimeHours = hoursInput.getText().trim();

                String targetName = targetNameInput.getText().trim();
                if (!targetName.isEmpty()) {
                    double targetBal = MoneyFormatter.parseInput(targetBalanceInput.getText());
                    if (targetBal >= 0) {
                        PlayerBalanceTracker.setBalance(targetName, targetBal);
                    }
                }
                feedbackText = Text.literal("Updated!").formatted(Formatting.GREEN);
            } else {
                feedbackText = Text.literal("Invalid money amount").formatted(Formatting.RED);
            }
            feedbackTimer = 40;
        }).dimensions(centerX + 12, startY + 170, CARD_W - 24, 20).build();
        this.addDrawableChild(setButton);

        refreshWidgets();
    }

    private void refreshWidgets() {
        boolean on = SpooferConfig.enabled;
        if (nameInput != null) { nameInput.visible = on; nameInput.setEditable(on); }
        if (moneyInput != null) { moneyInput.visible = on; moneyInput.setEditable(on); }
        if (daysInput != null) { daysInput.visible = on; daysInput.setEditable(on); }
        if (hoursInput != null) { hoursInput.visible = on; hoursInput.setEditable(on); }
        if (targetNameInput != null) { targetNameInput.visible = on; targetNameInput.setEditable(on); }
        if (targetBalanceInput != null) { targetBalanceInput.visible = on; targetBalanceInput.setEditable(on); }
        if (setButton != null) { setButton.visible = on; setButton.active = on; }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            int cx = (this.width - CARD_W) / 2;
            int cy = (this.height - (SpooferConfig.enabled ? CARD_H_ON : CARD_H_OFF)) / 2;
            int toggleX = cx + CARD_W - 54;
            int toggleY = cy + 24;

            if (click.x() >= toggleX && click.x() <= toggleX + 34 && click.y() >= toggleY && click.y() <= toggleY + 16) {
                SpooferConfig.enabled = !SpooferConfig.enabled;
                refreshWidgets();
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public void tick() {
        if (feedbackTimer > 0) feedbackTimer--;
        if (SpooferConfig.enabled && targetNameInput != null && targetBalanceInput != null) {
            if (!targetNameInput.isFocused() && !targetBalanceInput.isFocused()) {
                String target = targetNameInput.getText().trim();
                if (!target.isEmpty() && PlayerBalanceTracker.hasBalance(target)) {
                    double bal = PlayerBalanceTracker.getBalance(target);
                    targetBalanceInput.setText(MoneyFormatter.formatScoreboard(bal));
                }
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int cx = (this.width - CARD_W) / 2;
        int cardH = SpooferConfig.enabled ? CARD_H_ON : CARD_H_OFF;
        int cy = (this.height - cardH) / 2;

        context.fill(cx, cy, cx + CARD_W, cy + cardH, 0xF012151C);

        int borderColor = SpooferConfig.enabled ? 0xFF10B981 : 0xFF2A3140;
        context.fill(cx, cy, cx + CARD_W, cy + 1, borderColor);
        context.fill(cx, cy + cardH - 1, cx + CARD_W, cy + cardH, borderColor);
        context.fill(cx, cy, cx + 1, cy + cardH, borderColor);
        context.fill(cx + CARD_W - 1, cy, cx + CARD_W, cy + cardH, borderColor);

        context.drawHorizontalLine(cx + 4, cx + CARD_W - 4, cy + 18, 0xFF1E2430);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx + CARD_W / 2, cy + 4, 0xFFFFFF);

        context.drawTextWithShadow(this.textRenderer, Text.literal("Enable Spoofer"), cx + 12, cy + 28, 0xFFE5E7EB);

        int toggleX = cx + CARD_W - 54;
        int toggleY = cy + 24;
        context.fill(toggleX, toggleY, toggleX + 34, toggleY + 16, SpooferConfig.enabled ? 0xFF22C55E : 0xFF374151);
        int thumbX = SpooferConfig.enabled ? toggleX + 20 : toggleX + 2;
        context.fill(thumbX, toggleY + 2, thumbX + 12, toggleY + 14, 0xFFFFFFFF);

        if (SpooferConfig.enabled) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("Name"), cx + 12, cy + 47, 0xFF9CA3AF);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Money"), cx + 12, cy + 71, 0xFF9CA3AF);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Playtime D/H"), cx + 12, cy + 95, 0xFF9CA3AF);

            context.drawHorizontalLine(cx + 8, cx + CARD_W - 8, cy + 114, 0xFF1E2430);

            context.drawTextWithShadow(this.textRenderer, Text.literal("Player Name"), cx + 12, cy + 127, 0xFF9CA3AF);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Their Balance"), cx + 12, cy + 151, 0xFF9CA3AF);

            if (feedbackTimer > 0) {
                context.drawCenteredTextWithShadow(this.textRenderer, feedbackText, cx + CARD_W / 2, cy + 196, 0xFFFFFF);
            }
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
