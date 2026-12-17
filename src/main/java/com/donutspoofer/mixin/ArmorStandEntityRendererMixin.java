package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.PlayerBalanceTracker;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.ArmorStandEntityRenderer;
import net.minecraft.client.render.entity.state.ArmorStandEntityRenderState;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmorStandEntityRenderer.class)
public class ArmorStandEntityRendererMixin {
    private static final TextColor NEON_GREEN = TextColor.fromRgb(0x00FF00);

    @Inject(method = "updateRenderState", at = @At("TAIL"), require = 0)
    private void spoofArmorStandName(ArmorStandEntity entity, ArmorStandEntityRenderState state, float tickDelta, CallbackInfo ci) {
        if (!SpooferConfig.enabled) return;

        Text custom = entity.getCustomName();
        if (custom == null) return;

        String raw = Formatting.strip(custom.getString()).trim();
        if (!raw.contains("$")) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;

        PlayerEntity nearest = null;
        double bestDist = 16.0;
        for (PlayerEntity player : client.world.getPlayers()) {
            double dx = player.getX() - entity.getX();
            double dz = player.getZ() - entity.getZ();
            double dy = entity.getY() - player.getY();
            if (dx * dx + dz * dz <= 9.0 && dy >= -1.0 && dy <= 4.5) {
                double dist = entity.squaredDistanceTo(player);
                if (dist < bestDist) {
                    bestDist = dist;
                    nearest = player;
                }
            }
        }

        if (nearest == null) return;

        String playerName = nearest.getName().getString();
        if (!PlayerBalanceTracker.hasBalance(playerName)) return;

        double bal = PlayerBalanceTracker.getBalance(playerName);
        String formatted = MoneyFormatter.formatScoreboard(bal);

        String rawFull = custom.getString();
        int dollarIdx = rawFull.indexOf('$');
        String prefix = (dollarIdx > 0) ? rawFull.substring(0, dollarIdx) : "";

        MutableText result = Text.empty();
        if (!prefix.isEmpty()) {
            result.append(Text.literal(prefix));
        }
        result.append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)));
        result.append(Text.literal(formatted).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));

        state.displayName = result;
    }
}
