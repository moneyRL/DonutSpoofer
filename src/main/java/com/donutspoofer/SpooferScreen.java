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
    private TextFieldWidget shardsInput;
    private TextFieldWidget daysInput;
    private TextFieldWidget hoursInput;
    private ButtonWidget setButton;
    private Text feedbackText = Text.empty();
    private int feedbackTimer = 0;

    private static final int CARD_W = 260;
    private static final int CARD_H_ON = 195;
    private static final int CARD_H_OFF = 68;

    public SpooferScreen() {
        super(Text.literal("Scoreboard Spoofer"));
    }

    @Override
    protected void init() {
        super.init();
        int centerX = (this.width - CARD_W) / 2;
        int startY = (this.height - CARD_H_ON) / 2;

        int inputX = centerX + 105;
        int inputW = CARD_W - 117;

        nameInput = new TextFieldWidget(this.textRenderer, inputX, startY + 44, inputW, 18, Text.literal("Name"));
        nameInput.setMaxLength(32);
        nameInput.setText(SpooferConfig.spoofName);
        this.addDrawableChild(nameInput);

        moneyInput = new TextFieldWidget(this.textRenderer, inputX, startY + 68, inputW, 18, Text.literal("Money"));
        moneyInput.setMaxLength(32);
        moneyInput.setText(MoneyFormatter.formatScoreboard(SpooferConfig.spoofedBalance));
        this.addDrawableChild(moneyInput);

        shardsInput = new TextFieldWidget(this.textRenderer, inputX, startY + 92, inputW, 18, Text.literal("Shards"));
        shardsInput.setMaxLength(16);
        shardsInput.setText(SpooferConfig.spoofShards);
        this.addDrawableChild(shardsInput);

        daysInput = new TextFieldWidget(this.textRenderer, inputX, startY + 116, 64, 18, Text.literal("Days"));
        daysInput.setMaxLength(8);
        daysInput.setText(SpooferConfig.spoofPlaytimeDays);
        this.addDrawableChild(daysInput);

        hoursInput = new TextFieldWidget(this.textRenderer, inputX + 70, startY + 116, inputW - 70, 18, Text.literal("Hours"));
        hoursInput.setMaxLength(8);
        hoursInput.setText(SpooferConfig.spoofPlaytimeHours);
        this.addDrawableChild(hoursInput);

        setButton = ButtonWidget.builder(Text.literal("Set"), b -> {
            double parsedMoney = MoneyFormatter.parseInput(moneyInput.getText());
            if (parsedMoney >= 0) {
                SpooferConfig.spoofedBalance = parsedMoney;
                SpooferConfig.spoofName = nameInput.getText().trim();
                double parsedShards = MoneyFormatter.parseInput(shardsInput.getText());
                SpooferConfig.spoofShards = parsedShards >= 0
                    ? MoneyFormatter.formatShards(parsedShards)
                    : shardsInput.getText().trim();
                SpooferConfig.spoofPlaytimeDays = daysInput.getText().trim();
                SpooferConfig.spoofPlaytimeHours = hoursInput.getText().trim();
                feedbackText = Text.literal("Updated!").formatted(Formatting.GREEN);
            } else {
                feedbackText = Text.literal("Invalid money amount").formatted(Formatting.RED);
            }
            feedbackTimer = 40;
        }).dimensions(centerX + 12, startY + 140, CARD_W - 24, 20).build();
        this.addDrawableChild(setButton);

        refreshWidgets();
    }

    private void refreshWidgets() {
        boolean on = SpooferConfig.enabled;
        if (nameInput != null) { nameInput.visible = on; nameInput.setEditable(on); }
        if (moneyInput != null) { moneyInput.visible = on; moneyInput.setEditable(on); }
        if (shardsInput != null) { shardsInput.visible = on; shardsInput.setEditable(on); }
        if (daysInput != null) { daysInput.visible = on; daysInput.setEditable(on); }
        if (hoursInput != null) { hoursInput.visible = on; hoursInput.setEditable(on); }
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
            context.drawTextWithShadow(this.textRenderer, Text.literal("Name"), cx + 12, cy + 49, 0xFF9CA3AF);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Money"), cx + 12, cy + 73, 0xFF9CA3AF);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Shards"), cx + 12, cy + 97, 0xFF9CA3AF);
            context.drawTextWithShadow(this.textRenderer, Text.literal("Playtime D/H"), cx + 12, cy + 121, 0xFF9CA3AF);

            if (feedbackTimer > 0) {
                context.drawCenteredTextWithShadow(this.textRenderer, feedbackText, cx + CARD_W / 2, cy + 168, 0xFFFFFF);
            }
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void tick() {
        if (feedbackTimer > 0) feedbackTimer--;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
