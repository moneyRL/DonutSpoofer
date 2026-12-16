package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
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
    private static final TextColor NEON_GREEN = TextColor.fromRgb(0x00FF00);
    private static final Pattern PLAYTIME_PATTERN = Pattern.compile("(?i).*\\d+\\s*d.*\\d+\\s*h.*");

    @Redirect(
        method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)V")
    )
    private void spoofScoreboardLine(DrawContext context, TextRenderer textRenderer, Text text, int x, int y, int color, boolean shadow) {
        if (SpooferConfig.enabled) {
            String plain = Formatting.strip(text.getString()).trim();

            // 1. Money line
            if (plain.contains("$")) {
                MutableText spoofed = replaceValuePreservingIcon(text, MoneyFormatter.formatScoreboard(SpooferConfig.spoofedBalance), NEON_GREEN);
                context.drawText(textRenderer, spoofed, x, y, color, shadow);
                return;
            }

            // 2. Playtime line (Xd Yh)
            if (PLAYTIME_PATTERN.matcher(plain).matches()) {
                String newPlaytime = SpooferConfig.spoofPlaytimeDays + "d " + SpooferConfig.spoofPlaytimeHours + "h";
                MutableText spoofed = replaceValuePreservingIcon(text, newPlaytime, null);
                context.drawText(textRenderer, spoofed, x, y, color, shadow);
                return;
            }

            // 3. Shards line (purple icon/style)
            if (!SpooferConfig.spoofShards.isEmpty() && isPurpleText(text)) {
                MutableText spoofed = replaceValuePreservingIcon(text, SpooferConfig.spoofShards, null);
                context.drawText(textRenderer, spoofed, x, y, color, shadow);
                return;
            }

            // 4. Name line (topmost line, non-numeric or matches player name)
            if (!SpooferConfig.spoofName.isEmpty() && !plain.matches(".*\\d.*") && plain.length() > 1) {
                context.drawText(textRenderer, Text.literal(SpooferConfig.spoofName).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)), x, y, color, shadow);
                return;
            }
        }
        context.drawText(textRenderer, text, x, y, color, shadow);
    }

    private boolean isPurpleText(Text text) {
        TextColor tc = text.getStyle().getColor();
        if (isPurpleColor(tc)) return true;
        for (Text sibling : text.getSiblings()) {
            if (isPurpleColor(sibling.getStyle().getColor())) return true;
        }
        return false;
    }

    private boolean isPurpleColor(TextColor tc) {
        if (tc == null) return false;
        int rgb = tc.getRgb();
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        return b > 180 && r > 120 && g < 120; // Purple/violet detection
    }

    private MutableText replaceValuePreservingIcon(Text original, String newValue, TextColor overrideIconColor) {
        MutableText result = Text.empty();

        // Try preserving sibling structure: keep first sibling/icon + space, replace the rest
        if (!original.getSiblings().isEmpty()) {
            Text first = original.getSiblings().get(0);
            result.append(first.copy());

            // If first sibling already contains icon + old value, strip digits from its end
            String firstStr = first.getString();
            if (firstStr.matches(".*\\d.*")) {
                result = Text.empty();
                int cut = firstStr.length();
                for (int i = 0; i < firstStr.length(); i++) {
                    if (Character.isDigit(firstStr.charAt(i))) {
                        cut = i;
                        break;
                    }
                }
                String prefix = firstStr.substring(0, cut);
                MutableText prefixText = Text.literal(prefix);
                if (first.getStyle().getColor() != null) {
                    prefixText.setStyle(first.getStyle());
                } else if (overrideIconColor != null) {
                    prefixText.setStyle(Style.EMPTY.withColor(overrideIconColor).withBold(false));
                }
                result.append(prefixText);
            }
        } else {
            String raw = original.getString();
            int cut = raw.length();
            for (int i = 0; i < raw.length(); i++) {
                if (Character.isDigit(raw.charAt(i))) {
                    cut = i;
                    break;
                }
            }
            String prefix = raw.substring(0, cut);
            MutableText prefixText = Text.literal(prefix);
            if (original.getStyle().getColor() != null) {
                prefixText.setStyle(original.getStyle());
            } else if (overrideIconColor != null) {
                prefixText.setStyle(Style.EMPTY.withColor(overrideIconColor).withBold(false));
            }
            result.append(prefixText);
        }

        result.append(Text.literal(newValue).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));
        return result;
    }
}
