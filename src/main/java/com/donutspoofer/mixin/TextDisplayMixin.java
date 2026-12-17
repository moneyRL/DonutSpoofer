package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.PlayerBalanceTracker;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(DisplayEntity.TextDisplayEntity.class)
public class TextDisplayMixin {
    private static final TextColor NEON_GREEN = TextColor.fromRgb(0x00FF00);

    @ModifyVariable(method = "getText", at = @At("HEAD"), ordinal = 0)
    private Text spoofTextDisplay(Text original) {
        if (!SpooferConfig.enabled || original == null) return original;

        String raw = original.getString();
        String clean = Formatting.strip(raw).trim();

        // Only replace text that looks like a money balance
        if (clean.startsWith("$") || clean.contains("$")) {
            // Extract the player name from the entity above the hologram
            String playerName = null;
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world != null) {
                for (var entity : client.world.getEntities()) {
                    if (entity instanceof net.minecraft.entity.player.PlayerEntity player) {
                        if (player.getY() + 1.5 > ((net.minecraft.entity.Entity)this).getY() &&
                            player.getY() - 0.5 < ((net.minecraft.entity.Entity)this).getY()) {
                            playerName = player.getName().getString();
                            break;
                        }
                    }
                }
            }

            if (playerName != null && PlayerBalanceTracker.hasBalance(playerName)) {
                double bal = PlayerBalanceTracker.getBalance(playerName);
                String formatted = MoneyFormatter.formatScoreboard(bal);

                MutableText result = Text.empty();
                result.append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)));
                result.append(Text.literal(formatted).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));
                return result;
            }
        }
        return original;
    }
}
