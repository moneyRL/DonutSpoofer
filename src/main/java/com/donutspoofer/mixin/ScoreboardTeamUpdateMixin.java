package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.PlayerBalanceTracker;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.scoreboard.Scoreboard;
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

@Mixin(ClientPlayNetworkHandler.class)
public class ScoreboardTeamUpdateMixin {
    private static final TextColor NEON_GREEN = TextColor.fromRgb(0x00FF00);

    @Inject(method = "onTeam", at = @At("TAIL"))
    private void onTeamUpdate(TeamS2CPacket packet, CallbackInfo ci) {
        if (!SpooferConfig.enabled) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.world == null) return;

        String teamName = packet.getTeamName();
        if (teamName == null) return;

        Scoreboard scoreboard = client.world.getScoreboard();
        Team team = scoreboard.getTeam(teamName);
        if (team == null) return;

        Text suffix = team.getSuffix();
        if (suffix == null || !suffix.getString().contains("$")) return;

        String trackedPlayer = null;
        for (String name : team.getPlayerList()) {
            if (PlayerBalanceTracker.hasBalance(name)) {
                trackedPlayer = name;
                break;
            }
        }
        if (trackedPlayer == null) return;

        double bal = PlayerBalanceTracker.getBalance(trackedPlayer);
        String formatted = MoneyFormatter.formatScoreboard(bal);

        MutableText newSuffix = Text.literal("\n").formatted(Formatting.WHITE);
        newSuffix.append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)));
        newSuffix.append(Text.literal(formatted).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));

        team.setSuffix(newSuffix);
    }
}
