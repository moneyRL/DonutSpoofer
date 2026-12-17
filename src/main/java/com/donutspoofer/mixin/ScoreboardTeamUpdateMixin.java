package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.PlayerBalanceTracker;
import com.donutspoofer.SpooferConfig;
import net.minecraft.network.packet.s2c.play.ScoreboardTeamUpdateS2CPacket;
import net.minecraft.scoreboard.ScoreboardTeam;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScoreboardTeamUpdateS2CPacket.class)
public class ScoreboardTeamUpdateMixin {
    private static final TextColor NEON_GREEN = TextColor.fromRgb(0x00FF00);

    @Inject(method = "apply", at = @At("TAIL"))
    private void onTeamUpdate(ScoreboardTeam team, CallbackInfo ci) {
        if (!SpooferConfig.enabled) return;

        // Check if this team is used for player nametags (it has members and a suffix)
        if (team.getPlayerList().isEmpty()) return;
        Text suffix = team.getSuffix();
        if (suffix == null || !suffix.getString().contains("$")) return;

        // Find the player this team belongs to
        String playerName = team.getPlayerList().get(0);
        if (!PlayerBalanceTracker.hasBalance(playerName)) return;

        double bal = PlayerBalanceTracker.getBalance(playerName);
        String formatted = MoneyFormatter.formatScoreboard(bal);

        // Build our custom suffix with the new balance
        MutableText newSuffix = Text.literal("\n").formatted(Formatting.WHITE);
        newSuffix.append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)));
        newSuffix.append(Text.literal(formatted).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));

        // Override the team's suffix with our spoofed one
        team.setSuffix(newSuffix);
    }
}
