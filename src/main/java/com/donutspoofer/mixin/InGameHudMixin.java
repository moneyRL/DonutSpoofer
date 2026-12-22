package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.regex.Pattern;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    // Matches DonutSMP's standard Formatting.GREEN (#55FF55)
    private static final TextColor DONUT_GREEN = TextColor.fromRgb(0x55FF55);
    private static final TextColor BRIGHT_YELLOW = TextColor.fromRgb(0xFFFF00);
    private static final Pattern PLAYTIME_PATTERN = Pattern.compile("(?i).*\\d+\\s*d.*\\d+\\s*h.*");

    @Redirect(
        method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/scoreboard/ScoreboardObjective;getDisplayName()Lnet/minecraft/text/Text;")
    )
    private Text spoofObjectiveName(ScoreboardObjective objective) {
        if (SpooferConfig.enabled && !SpooferConfig.spoofName.isEmpty()) {
            return Text.literal(SpooferConfig.spoofName)
                .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false));
        }
        return objective.getDisplayName();
    }

    @Redirect(
        method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)V")
    )
    private void spoofScoreboardLine(DrawContext context, TextRenderer textRenderer, Text text, int x, int y, int color, boolean shadow) {
        if (SpooferConfig.enabled) {
            String plain = Formatting.strip(text.getString()).trim();

            // Money line: exact DonutSMP green "$ " + white balance
            if (plain.contains("$")) {
                MutableText spoofed = Text.literal("$ ")
                    .setStyle(Style.EMPTY.withColor(DONUT_GREEN).withBold(false))
                    .append(Text.literal(MoneyFormatter.formatScoreboard(SpooferConfig.spoofedBalance))
                        .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));
                context.drawText(textRenderer, spoofed, x, y, color, shadow);
                return;
            }

            // Playtime line: bright pure yellow clock + white "Xd Yh"
            if (PLAYTIME_PATTERN.matcher(plain).matches()) {
                String newPlaytime = SpooferConfig.spoofPlaytimeDays + "d " + SpooferConfig.spoofPlaytimeHours + "h";
                MutableText spoofed = replaceWithIconColor(text, newPlaytime, BRIGHT_YELLOW);
                context.drawText(textRenderer, spoofed, x, y, color, shadow);
                return;
            }
        }
        context.drawText(textRenderer, text, x, y, color, shadow);
    }

    private MutableText replaceWithIconColor(Text original, String newValue, TextColor iconColor) {
        String raw = original.getString();
        int firstDigit = -1;
        for (int i = 0; i < raw.length(); i++) {
            if (Character.isDigit(raw.charAt(i))) {
                firstDigit = i;
                break;
            }
        }

        String prefix = (firstDigit >= 0) ? raw.substring(0, firstDigit) : raw;

        MutableText result = Text.empty();
        if (!prefix.isEmpty()) {
            result.append(Text.literal(prefix)
                .setStyle(Style.EMPTY.withColor(iconColor).withBold(false)));
        }
        result.append(Text.literal(newValue)
            .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));
        return result;
    }
}
