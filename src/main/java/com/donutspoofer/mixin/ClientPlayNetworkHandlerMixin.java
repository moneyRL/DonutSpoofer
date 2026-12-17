package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.PlayerBalanceTracker;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.ScoreboardObjectiveUpdateS2CPacket;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.number.FixedNumberFormat;
import net.minecraft.scoreboard.number.NumberFormat;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
    private static final TextColor NEON_GREEN = TextColor.fromRgb(0x00FF00);

    @Inject(method = "sendChatCommand", at = @At("HEAD"), cancellable = true)
    private void interceptCommand(String command, CallbackInfo ci) {
        if (!SpooferConfig.enabled) return;

        String cmd = command.trim();
        String lower = cmd.toLowerCase();

        // --- /pay Simulation ---
        if (lower.startsWith("pay ")) {
            ci.cancel();
            String[] parts = cmd.split("\\s+");
            if (parts.length != 3) {
                sendClientMessage(Text.literal("Usage: /pay <player> <amount>").formatted(Formatting.RED));
                return;
            }

            String target = parts[1];
            String displayTarget = PlayerBalanceTracker.getExactName(target);
            double payAmount = MoneyFormatter.parseInput(parts[2]);
            if (payAmount <= 0) {
                sendClientMessage(Text.literal("Invalid amount!").formatted(Formatting.RED));
                return;
            }

            double taxAmount = Math.max(1.0, Math.round(payAmount * 0.02));
            double totalCost = payAmount + taxAmount;

            if (SpooferConfig.spoofedBalance < totalCost) {
                sendClientMessage(Text.literal("You don't have enough money!").formatted(Formatting.RED));
                return;
            }

            SpooferConfig.spoofedBalance -= totalCost;
            PlayerBalanceTracker.addPayment(displayTarget, payAmount);

            ClientPlayerEntity player = MinecraftClient.getInstance().player;
            if (player != null) {
                player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.0f);
            }

            MutableText msg = Text.empty()
                .append(Text.literal("You paid " + displayTarget + " ").setStyle(Style.EMPTY.withColor(Formatting.WHITE).withItalic(false)))
                .append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false).withItalic(false)))
                .append(Text.literal(MoneyFormatter.formatPayAmount(payAmount)).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withItalic(false)))
                .append(Text.literal(" (+").setStyle(Style.EMPTY.withColor(Formatting.GRAY).withItalic(true)))
                .append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false).withItalic(true)))
                .append(Text.literal(MoneyFormatter.formatChatAmount(taxAmount) + " tax)").setStyle(Style.EMPTY.withColor(Formatting.GRAY).withItalic(true)));

            sendClientMessage(msg);
            return;
        }

        // --- /money, /bal, /balance Simulation ---
        if (lower.equals("money") || lower.equals("bal") || lower.equals("balance")
                || lower.startsWith("money ") || lower.startsWith("bal ") || lower.startsWith("balance ")) {

            String[] parts = cmd.split("\\s+");
            String base = parts[0].toLowerCase();
            ClientPlayerEntity player = MinecraftClient.getInstance().player;
            if (player == null) return;

            String selfName = player.getName().getString();
            String displaySelf = (SpooferConfig.spoofName != null && !SpooferConfig.spoofName.isEmpty())
                    ? SpooferConfig.spoofName
                    : selfName;

            if (parts.length == 1) {
                ci.cancel();
                if (base.equals("money")) {
                    sendMoneyFullMessage();
                } else {
                    sendBalanceMessage(displaySelf, SpooferConfig.spoofedBalance);
                }
            } else if (parts.length == 2) {
                String target = parts[1];
                if (target.equalsIgnoreCase(selfName) || target.equalsIgnoreCase(displaySelf)) {
                    ci.cancel();
                    if (base.equals("money")) {
                        sendMoneyFullMessage();
                    } else {
                        sendBalanceMessage(displaySelf, SpooferConfig.spoofedBalance);
                    }
                } else if (PlayerBalanceTracker.hasBalance(target)) {
                    ci.cancel();
                    sendBalanceMessage(PlayerBalanceTracker.getDisplayName(target), PlayerBalanceTracker.getBalance(target));
                }
            }
        }
    }

    // Intercept the creation/update of the BELOW_NAME objective and replace its NumberFormat
    @Inject(method = "onScoreboardObjectiveUpdate", at = @At("TAIL"))
    private void onObjectiveUpdateTail(ScoreboardObjectiveUpdateS2CPacket packet, CallbackInfo ci) {
        if (!SpooferConfig.enabled) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.world == null) return;

        Scoreboard scoreboard = client.world.getScoreboard();
        ScoreboardObjective belowName = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.BELOW_NAME);
        if (belowName == null) return;

        // Find the first tracked player and apply their balance to the objective
        // (This is a fallback; per-player formatting is handled by per-score NumberFormat)
        for (var entry : PlayerBalanceTracker.getAllBalances().entrySet()) {
            String playerName = entry.getKey();
            double balance = entry.getValue();
            var score = scoreboard.getOrCreateScore(net.minecraft.scoreboard.ScoreHolder.fromName(playerName), belowName);
            score.setNumberFormat(new FixedNumberFormat(createMoneyText(balance)));
        }
    }

    private Text createMoneyText(double balance) {
        MutableText text = Text.empty();
        text.append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)));
        text.append(Text.literal(MoneyFormatter.formatScoreboard(balance)).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));
        return text;
    }

    private void sendMoneyFullMessage() {
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) return;

        MutableText text = Text.empty()
            .append(Text.literal("You have ").formatted(Formatting.WHITE))
            .append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)))
            .append(Text.literal(MoneyFormatter.formatFull(SpooferConfig.spoofedBalance)).formatted(Formatting.WHITE));

        player.sendMessage(text, false);
        player.sendMessage(text, true);
    }

    private void sendBalanceMessage(String name, double amount) {
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) return;

        MutableText text = Text.empty()
            .append(Text.literal(name + " has ").formatted(Formatting.WHITE))
            .append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)))
            .append(Text.literal(MoneyFormatter.formatScoreboard(amount)).formatted(Formatting.WHITE));

        player.sendMessage(text, false);
        player.sendMessage(text, true);
    }

    private void sendClientMessage(Text text) {
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        if (player != null) player.sendMessage(text, false);
    }
}
