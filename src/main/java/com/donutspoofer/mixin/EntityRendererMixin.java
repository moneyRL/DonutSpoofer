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

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    private static final TextColor NEON_GREEN = TextColor.fromRgb(0x00FF00);

    @ModifyVariable(method = "renderLabelIfPresent", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private Text spoofNametagBalance(Text text) {
        if (!SpooferConfig.enabled || text == null) return text;

        String raw = text.getString();
        int cut = raw.indexOf('\n');
        if (cut == -1) {
            int dollar = raw.indexOf('$');
            if (dollar != -1) cut = dollar;
        }
        String namePart = (cut != -1) ? raw.substring(0, cut).trim() : raw.trim();
        String lowerName = namePart.toLowerCase();

        for (Map.Entry<String, Double> entry : PlayerBalanceTracker.getAllBalances().entrySet()) {
            String ign = entry.getKey();
            if (lowerName.contains(ign)) {
                double bal = entry.getValue();
                String formatted = MoneyFormatter.formatScoreboard(bal);

                MutableText result = Text.literal(namePart + "\n")
                    .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false));
                result.append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)));
                result.append(Text.literal(formatted).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));
                return result;
            }
        }
        return text;
    }
}
