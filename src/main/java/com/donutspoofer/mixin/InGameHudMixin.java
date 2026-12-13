package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Redirect(
        method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)V")
    )
    private void spoofMoneyLine(DrawContext context, TextRenderer textRenderer, Text text, int x, int y, int color, boolean shadow) {
        if (SpooferConfig.enabled) {
            String plain = Formatting.strip(text.getString());
            if (plain.contains("$")) {
                MutableText spoofed = Text.literal("$ ").setStyle(Style.EMPTY.withColor(Formatting.GREEN).withBold(false))
                        .append(Text.literal(MoneyFormatter.formatScoreboard(SpooferConfig.spoofedBalance)).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));
                context.drawText(textRenderer, spoofed, x, y, color, shadow);
                return;
            }
        }
        context.drawText(textRenderer, text, x, y, color, shadow);
    }
}
