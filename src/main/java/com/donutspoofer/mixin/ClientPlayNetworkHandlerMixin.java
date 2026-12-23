package com.donutspoofer.mixin;

import com.donutspoofer.FakeNametagManager;
import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.PlayerBalanceTracker;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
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
    private static final TextColor DONUT_GREEN = TextColor.fromRgb(65280);

    @Inject(method = "sendChatCommand", at = @At("HEAD"), cancellable = true)
    private void interceptCommand(String command, CallbackInfo ci) {
        if (!SpooferConfig.enabled) return;

        String cmd = command.trim();
        String lower = cmd.toLowerCase();

        if (lower.startsWith("pay ")) {
            ci.cancel();
            String[] parts = cmd.split("\\s+");
            if (parts.length != 3) {
                send(Text.literal("Usage: /pay <player> <amount>").formatted(Formatting.RED));
                return;
            }
            String target = parts[1];
            String displayTarget = PlayerBalanceTracker.getExactName(target);
            double payAmount = MoneyFormatter.parseInput(parts[2]);
            if (payAmount <= 0.0) {
                send(Text.literal("Invalid amount!").formatted(Formatting.RED));
                return;
            }
            double tax = Math.max(1.0, Math.round(payAmount * 0.02));
            double total = payAmount + tax;
            if (SpooferConfig.spoofedBalance < total) {
                send(Text.literal("You don't have enough money!").formatted(Formatting.RED));
                return;
            }
            SpooferConfig.spoofedBalance -= total;
            PlayerBalanceTracker.addPayment(displayTarget, payAmount);
            FakeNametagManager.refresh(displayTarget);

            ClientPlayerEntity player = MinecraftClient.getInstance().player;
            if (player != null) {
                player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1f);
            }

            MutableText msg = Text.empty()
                    .append(Text.literal("You paid " + displayTarget + " ")
                            .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withItalic(false)))
                    .append(Text.literal("$ ")
                            .setStyle(Style.EMPTY.withColor(DONUT_GREEN).withBold(false).withItalic(false)))
                    .append(Text.literal(MoneyFormatter.formatPayAmount(payAmount))
                            .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withItalic(false)))
                    .append(Text.literal(" (+")
                            .setStyle(Style.EMPTY.withColor(Formatting.GRAY).withItalic(true)))
                    .append(Text.literal("$ ")
                            .setStyle(Style.EMPTY.withColor(DONUT_GREEN).withBold(false).withItalic(true)))
                    .append(Text.literal(MoneyFormatter.formatChatAmount(tax) + " tax)")
                            .setStyle(Style.EMPTY.withColor(Formatting.GRAY).withItalic(true)));
            send(msg);
            return;
        }

        if (lower.equals("bal") || lower.equals("balance") || lower.equals("money")
                || lower.startsWith("bal ") || lower.startsWith("balance ") || lower.startsWith("money ")) {
            String[] parts = cmd.split("\\s+");
            String base = parts[0].toLowerCase();
            ClientPlayerEntity player = MinecraftClient.getInstance().player;
            if (player == null) return;

            String self = player.getName().getString();
            String displaySelf = SpooferConfig.spoofName != null && !SpooferConfig.spoofName.isEmpty()
                    ? SpooferConfig.spoofName : self;

            if (parts.length == 1) {
                ci.cancel();
                if (base.equals("money")) sendMoneyFull();
                else sendBalance(displaySelf, SpooferConfig.spoofedBalance);
            } else if (parts.length == 2) {
                String target = parts[1];
                if (target.equalsIgnoreCase(self) || target.equalsIgnoreCase(displaySelf)) {
                    ci.cancel();
                    if (base.equals("money")) sendMoneyFull();
                    else sendBalance(displaySelf, SpooferConfig.spoofedBalance);
                } else if (PlayerBalanceTracker.hasBalance(target)) {
                    ci.cancel();
                    sendBalance(PlayerBalanceTracker.getDisplayName(target),
                            PlayerBalanceTracker.getBalance(target));
                }
            }
        }
    }

    private void sendMoneyFull() {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p == null) return;

        MutableText t = Text.empty()
                .append(Text.literal("You have ").formatted(Formatting.WHITE))
                .append(Text.literal("$ ")
                        .setStyle(Style.EMPTY.withColor(DONUT_GREEN).withBold(false)))
                .append(Text.literal(MoneyFormatter.formatFull(SpooferConfig.spoofedBalance))
                        .formatted(Formatting.WHITE));
        p.sendMessage(t, false);
        p.sendMessage(t, true);
    }

    private void sendBalance(String name, double amount) {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p == null) return;

        MutableText t = Text.empty()
                .append(Text.literal(name + " has ").formatted(Formatting.WHITE))
                .append(Text.literal("$ ")
                        .setStyle(Style.EMPTY.withColor(DONUT_GREEN).withBold(false)))
                .append(Text.literal(MoneyFormatter.formatScoreboard(amount))
                        .formatted(Formatting.WHITE));
        p.sendMessage(t, false);
        p.sendMessage(t, true);
    }

    private void send(Text t) {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p != null) p.sendMessage(t, false);
    }
}
