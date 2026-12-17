package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.PlayerBalanceTracker;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DisplayEntity.TextDisplayEntity.class)
public class TextDisplayMixin {
    private static final TextColor NEON_GREEN = TextColor.fromRgb(0x00FF00);

    @Inject(method = "getText", at = @At("RETURN"), cancellable = true)
    private void spoofTextDisplay(CallbackInfoReturnable<Text> cir) {
        if (!SpooferConfig.enabled) return;

        Text original = cir.getReturnValue();
        if (original == null) return;

        String raw = Formatting.strip(original.getString()).trim();
        // Only replace text that looks like a money balance
        if (!raw.startsWith("$")) return;

        // Find the nearest player to this hologram entity
        Entity self = (Entity) (Object) this;
        PlayerEntity nearestPlayer = null;
        double nearestDistance = 4.0; // 4 blocks max

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;

        for (PlayerEntity player : client.world.getPlayers()) {
            double distance = player.squaredDistanceTo(self);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearestPlayer = player;
            }
        }

        if (nearestPlayer == null) return;

        String playerName = nearestPlayer.getName().getString();
        if (!PlayerBalanceTracker.hasBalance(playerName)) return;

        double bal = PlayerBalanceTracker.getBalance(playerName);
        String formatted = MoneyFormatter.formatScoreboard(bal);

        MutableText result = Text.empty();
        result.append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)));
        result.append(Text.literal(formatted).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));

        cir.setReturnValue(result);
    }
}
