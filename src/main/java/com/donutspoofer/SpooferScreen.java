package com.donutspoofer;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class SpooferScreen extends Screen {
    private TextFieldWidget moneyInput;
    private ButtonWidget setButton;
    private Text feedbackText = Text.empty();
    private int feedbackTimer = 0;
    private static final int CARD_W = 210;
    private static final int CARD_H_ON = 155;
    private static final int CARD_H_OFF = 80;

    public SpooferScreen() {
        super(Text.literal("Client Modules"));
    }

    @Override
    protected void init() {
        super.init();
        int centerX = (this.width - CARD_W) / 2;
        int startY = (this.height - CARD_H_ON) / 2;

        moneyInput = new TextFieldWidget(this.textRenderer, centerX + 12, startY + 80, CARD_W - 24, 20, Text.literal("Money"));
        moneyInput.setMaxLength(32);
        moneyInput.setText(String.valueOf((int) SpooferConfig.spoofedBalance));
        this.addDrawableChild(moneyInput);

        setButton = ButtonWidget.builder(Text.literal("Set"), b -> {
            double parsed = MoneyFormatter.parseInput(moneyInput.getText());
            if (parsed >= 0) {
                SpooferConfig.spoofedBalance = parsed;
                feedbackText = Text.literal("Updated!").formatted(Formatting.GREEN);
            } else {
                feedbackText = Text.literal("Invalid amount").formatted(Formatting.RED);
            }
            feedbackTimer = 40;
        }).dimensions(centerX + 12, startY + 104, CARD_W - 24, 20).build();
        this.addDrawableChild(setButton);
        
        refreshWidgets();
    }

    private void refreshWidgets() {
        boolean on = SpooferConfig.enabled;
        if (moneyInput != null) { 
            moneyInput.visible = on; 
            moneyInput.setEditable(on); 
        }
        if (setButton != null) { 
            setButton.visible = on; 
            setButton.active = on; 
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            int cx = (this.width - CARD_W) / 2;
            int cy = (this.height - (SpooferConfig.enabled ? CARD_H_ON : CARD_H_OFF)) / 2;
            int toggleX = cx + CARD_W - 54;
            
            // Money Toggle Click
            if (click.x() >= toggleX && click.x() <= toggleX + 34 && click.y() >= cy + 24 && click.y() <= cy + 40) {
                SpooferConfig.enabled = !SpooferConfig.enabled;
                refreshWidgets();
                return true;
            }
            
            // Elytra Toggle Click
            if (click.x() >= toggleX && click.x() <= toggleX + 34 && click.y() >= cy + 46 && click.y() <= cy + 62) {
                SpooferConfig.fakeElytra = !SpooferConfig.fakeElytra;
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        
        int cx = (this.width - CARD_W) / 2;
        int cy = (this.height - (SpooferConfig.enabled ? CARD_H_ON : CARD_H_OFF)) / 2;
        int cardHeight = SpooferConfig.enabled ? CARD_H_ON : CARD_H_OFF;
        
        // Background and Border
        context.fill(cx, cy, cx + CARD_W, cy + cardHeight, 0xF012151C);
        int borderColor = (SpooferConfig.enabled || SpooferConfig.fakeElytra) ? 0xFF10B981 : 0xFF2A3140;
        context.fill(cx, cy, cx + CARD_W, cy + 1, borderColor);
        context.fill(cx, cy + cardHeight - 1, cx + CARD_W, cy + cardHeight, borderColor);
        context.fill(cx, cy, cx + 1, cy + cardHeight, borderColor);
        context.fill(cx + CARD_W - 1, cy, cx + CARD_W, cy + cardHeight, borderColor);

        context.drawHorizontalLine(cx + 4, cx + CARD_W - 4, cy + 18, 0xFF1E2430);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx + CARD_W / 2, cy + 4, 0xFFFFFF);
        
        // Row 1: Money Spoofer
        context.drawTextWithShadow(this.textRenderer, Text.literal("Scoreboard Spoofer"), cx + 12, cy + 28, 0xFFE5E7EB);
        int toggleX = cx + CARD_W - 54;
        int toggleY1 = cy + 24;
        context.fill(toggleX, toggleY1, toggleX + 34, toggleY1 + 16, SpooferConfig.enabled ? 0xFF22C55E : 0xFF374151);
        int thumbX1 = SpooferConfig.enabled ? toggleX + 20 : toggleX + 2;
        context.fill(thumbX1, toggleY1 + 2, thumbX1 + 12, toggleY1 + 14, 0xFFFFFFFF);
        
        // Row 2: Fake Elytra
        context.drawTextWithShadow(this.textRenderer, Text.literal("Fake Elytra"), cx + 12, cy + 50, 0xFFE5E7EB);
        int toggleY2 = cy + 46;
        context.fill(toggleX, toggleY2, toggleX + 34, toggleY2 + 16, SpooferConfig.fakeElytra ? 0xFF22C55E : 0xFF374151);
        int thumbX2 = SpooferConfig.fakeElytra ? toggleX + 20 : toggleX + 2;
        context.fill(thumbX2, toggleY2 + 2, thumbX2 + 12, toggleY2 + 14, 0xFFFFFFFF);

        // Conditional Money Inputs
        if (SpooferConfig.enabled) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("Set Money"), cx + 12, cy + 68, 0xFF9CA3AF);
            if (feedbackTimer > 0) {
                context.drawCenteredTextWithShadow(this.textRenderer, feedbackText, cx + CARD_W / 2, cy + 130, 0xFFFFFF);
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
