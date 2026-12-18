package com.donutspoofer;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.item.Items;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;

public class ElytraTooltipHandler {
    public static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, tooltipType, lines) -> {
            if (!SpooferConfig.fakeElytra) return;
            if (!stack.isOf(Items.COPPER_CHESTPLATE)) return;

            lines.clear();
            lines.add(Text.literal("Elytra").formatted(Formatting.LIGHT_PURPLE));
            lines.add(Text.literal("Unbreaking III").formatted(Formatting.GRAY));
            lines.add(Text.literal("Mending").formatted(Formatting.GRAY));
            lines.add(Text.literal(" ").append(
                    Text.literal("$ ").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(0x00FF00)).withBold(false))
            ).append(
                    Text.literal(MoneyFormatter.formatScoreboard(SpooferConfig.elytraPrice)).formatted(Formatting.WHITE)
            ));
        });
    }
}
