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
    private static long lastLog = 0L;

    @Inject(method = "getText", at = @At("RETURN"), cancellable = true, require = 0)
    private void spoofTextDisplay(CallbackInfoReturnable<Text> cir) {
        Text original = cir.getReturnValue();
        if (original == null) return;

        String raw = Formatting.strip(original.getString()).trim();
        if (!raw.contains("$")) return;

        Entity self = (Entity) (Object) this;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;

        PlayerEntity nearest = null;

        // 1. Check vehicle first (if it is riding the player)
        if (self.getVehicle() instanceof PlayerEntity vehiclePlayer) {
            nearest = vehiclePlayer;
        } else {
            // 2. Otherwise find the closest player right below this hologram
            double bestDist = 16.0;
            for (PlayerEntity player : client.world.getPlayers()) {
                double dx = player.getX() - self.getX();
                double dz = player.getZ() - self.getZ();
                double dy = self.getY() - player.getY();
                if (dx * dx + dz * dz <= 9.0 && dy >= -1.0 && dy <= 4.5) {
                    double dist = self.squaredDistanceTo(player);
                    if (dist < bestDist) {
                        bestDist = dist;
                        nearest = player;
                    }
                }
            }
        }

        String playerName = (nearest != null) ? nearest.getName().getString() : null;

        long now = System.currentTimeMillis();
        if (now - lastLog > 3000L) {
            lastLog = now;
            System.out.println("[Spoofer] TextDisplay raw=" + raw + " | nearest=" + playerName
                    + " | tracked=" + (playerName != null && PlayerBalanceTracker.hasBalance(playerName)));
        }

        if (!SpooferConfig.enabled || playerName == null) return;
        if (!PlayerBalanceTracker.hasBalance(playerName)) return;

        double bal = PlayerBalanceTracker.getBalance(playerName);
        String formatted = MoneyFormatter.formatScoreboard(bal);

        String rawFull = original.getString();
        int dollarIdx = rawFull.indexOf('$');
        String prefix = (dollarIdx > 0) ? rawFull.substring(0, dollarIdx) : "";

        MutableText result = Text.empty();
        if (!prefix.isEmpty()) {
            result.append(Text.literal(prefix));
        }
        result.append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)));
        result.append(Text.literal(formatted).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));

        cir.setReturnValue(result);
    }
}
