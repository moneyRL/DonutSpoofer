package com.donutspoofer;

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
    private static final int CARD_H_ON = 135;
    private static final int CARD_H_OFF = 68;

    public SpooferScreen() {
        super(Text.literal("Scoreboard Spoofer"));
    }

    @Override
    protected void init() {
        super.init();
        int centerX = (this.width - CARD_W) / 2;
        int startY = (this.height - CARD_H_ON) / 2;

        moneyInput = new TextFieldWidget(this.textRenderer, centerX + 12, startY + 58, CARD_W - 24, 20, Text.literal("Money"));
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
        }).dimensions(centerX + 12, startY + 82, CARD_W - 24, 20).build();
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
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int cx = (this.width - CARD_W) / 2;
            int cy = (this.height - (SpooferConfig.enabled ? CARD_H_ON : CARD_H_OFF)) / 2;
            int toggleX = cx + CARD_W - 54;
            int toggleY = cy + 24;
            
            if (mouseX >= toggleX && mouseX <= toggleX + 34 && mouseY >= toggleY && mouseY <= toggleY + 16) {
                SpooferConfig.enabled = !SpooferConfig.enabled;
                refreshWidgets();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        
        int cx = (this.width - CARD_W) / 2;
        int cy = (this.height - (SpooferConfig.enabled ? CARD_H_ON : CARD_H_OFF)) / 2;
        
        context.fill(cx, cy, cx + CARD_W, cy + (SpooferConfig.enabled ? CARD_H_ON : CARD_H_OFF), 0xF012151C);
        
        int borderColor = SpooferConfig.enabled ? 0xFF10B981 : 0xFF2A3140;
        context.fill(cx, cy, cx + CARD_W, cy + 1, borderColor);
        context.fill(cx, cy + (SpooferConfig.enabled ? CARD_H_ON : CARD_H_OFF) - 1, cx + CARD_W, cy + (SpooferConfig.enabled ? CARD_H_ON : CARD_H_OFF), borderColor);
        context.fill(cx, cy, cx + 1, cy + (SpooferConfig.enabled ? CARD_H_ON : CARD_H_OFF), borderColor);
        context.fill(cx + CARD_W - 1, cy, cx + CARD_W, cy + (SpooferConfig.enabled ? CARD_H_ON : CARD_H_OFF), borderColor);

        context.drawHorizontalLine(cx + 4, cx + CARD_W - 4, cy + 18, 0xFF1E2430);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx + CARD_W / 2, cy + 4, 0xFFFFFF);
        
        context.drawTextWithShadow(this.textRenderer, Text.literal("Enable Spoofer"), cx + 12, cy + 28, 0xFFE5E7EB);
        
        int toggleX = cx + CARD_W - 54;
        int toggleY = cy + 24;
        context.fill(toggleX, toggleY, toggleX + 34, toggleY + 16, SpooferConfig.enabled ? 0xFF22C55E : 0xFF374151);
        int thumbX = SpooferConfig.enabled ? toggleX + 20 : toggleX + 2;
        context.fill(thumbX, toggleY + 2, thumbX + 12, toggleY + 14, 0xFFFFFFFF);
        
        if (SpooferConfig.enabled) {
            context.drawTextWithShadow(this.textRenderer, Text.literal("Set Money"), cx + 12, cy + 46, 0xFF9CA3AF);
            if (feedbackTimer > 0) {
                context.drawCenteredTextWithShadow(this.textRenderer, feedbackText, cx + CARD_W / 2, cy + 108, 0xFFFFFF);
            }
        }
        
        super.render(context, mouseX, mouseY, delta);
    }
    
    @Override 
    public void tick() { 
        if (feedbackTimer > 0) feedbackTimer--; 
        if (moneyInput != null) moneyInput.tick(); 
    }
    
    @Override 
    public boolean shouldPause() { 
        return false; 
    }
}
