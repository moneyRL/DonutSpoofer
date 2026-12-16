package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.PlayerBalanceTracker;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    private static final TextColor NEON_GREEN = TextColor.fromRgb(0x00FF00);
    private static final Pattern MONEY_PATTERN = Pattern.compile("\\$\\s*([0-9]+(?:\\.[0-9]+)?[kKmMbBtT]?)");

    @ModifyVariable(method = "renderLabelIfPresent", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0)
    private Text spoofNametagBalance(Text text) {
        if (!SpooferConfig.enabled || text == null) return text;

        String raw = Formatting.strip(text.getString());
        String lower = raw.toLowerCase();

        for (Map.Entry<String, Double> entry : PlayerBalanceTracker.getAllBalances().entrySet()) {
            String ign = entry.getKey();
            double bal = entry.getValue();

            if (lower.contains(ign)) {
                String formatted = MoneyFormatter.formatScoreboard(bal);

                // If nametag already has a $ amount line, replace it
                if (MONEY_PATTERN.matcher(raw).find()) {
                    String firstLine = raw.split("\n")[0];
                    return Text.literal(firstLine + "\n")
                        .append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)))
                        .append(Text.literal(formatted).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));
                } else {
                    // Otherwise append $ balance under their name
                    return Text.literal(raw + "\n")
                        .append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)))
                        .append(Text.literal(formatted).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));
                }
            }
        }
        return text;
    }
}
