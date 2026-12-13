package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Redirect(
        method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Ljava/lang/String;IIIZ)I")
    )
    private int spoofMoneyLine(DrawContext context, TextRenderer textRenderer, String text, int x, int y, int color, boolean shadow) {
        if (SpooferConfig.enabled) {
            String plain = Formatting.strip(text);
            if (plain.contains("$")) {
                MutableText spoofed = Text.literal("$ ").formatted(Formatting.GREEN, Formatting.BOLD)
                        .append(Text.literal(MoneyFormatter.formatScoreboard(SpooferConfig.spoofedBalance)).formatted(Formatting.WHITE));
                return context.drawText(textRenderer, spoofed, x, y, color, shadow);
            }
        }
        return context.drawText(textRenderer, text, x, y, color, shadow);
    }
}
