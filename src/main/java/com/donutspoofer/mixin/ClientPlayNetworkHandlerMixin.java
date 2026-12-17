package com.donutspoofer.mixin;

import com.donutspoofer.BelowNameScoreboardHelper;
import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.PlayerBalanceTracker;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.ScoreboardScoreResetS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardScoreUpdateS2CPacket;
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
            BelowNameScoreboardHelper.addFakePayment(displayTarget, payAmount);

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

    // Re-apply spoofed BELOW_NAME balance after server score updates
    @Inject(method = "onScoreboardScoreUpdate", at = @At("TAIL"))
    private void onScoreboardScoreUpdateTail(ScoreboardScoreUpdateS2CPacket packet, CallbackInfo ci) {
        System.out.println("[Spoofer] Score update: holder=" + packet.scoreHolderName()
                + " obj=" + packet.objectiveName()
                + " score=" + packet.score()
                + " format=" + packet.numberFormat());
        if (!SpooferConfig.enabled) return;
        BelowNameScoreboardHelper.onServerScoreUpdate(
                packet.scoreHolderName(),
                packet.objectiveName(),
                packet.score(),
                packet.numberFormat()
        );
    }

    // Re-apply spoofed BELOW_NAME balance after server score reset
    @Inject(method = "onScoreboardScoreReset", at = @At("TAIL"))
    private void onScoreboardScoreResetTail(ScoreboardScoreResetS2CPacket packet, CallbackInfo ci) {
        if (!SpooferConfig.enabled) return;
        if (packet.objectiveName() == null) return;
        BelowNameScoreboardHelper.applySpoofedBalance(packet.scoreHolderName());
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
