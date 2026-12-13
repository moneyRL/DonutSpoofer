package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
    @Inject(method = "sendChatCommand", at = @At("HEAD"), cancellable = true)
    private void interceptCommand(String command, CallbackInfo ci) {
        if (!SpooferConfig.enabled) return;
        String cmd = command.trim();
        String lower = cmd.toLowerCase();

        if (lower.startsWith("pay ")) {
            ci.cancel();
            String[] parts = cmd.split("\\s+");
            if (parts.length != 3) { sendClientMessage(Text.literal("Usage: /pay <player> <amount>").formatted(Formatting.RED)); return; }
            String target = parts[1];
            double payAmount = MoneyFormatter.parseInput(parts[2]);
            if (payAmount <= 0) { sendClientMessage(Text.literal("Invalid amount!").formatted(Formatting.RED)); return; }
            
            double taxAmount = Math.max(1.0, Math.round(payAmount * 0.02));
            double totalCost = payAmount + taxAmount;
            if (SpooferConfig.spoofedBalance < totalCost) { sendClientMessage(Text.literal("You don't have enough money!").formatted(Formatting.RED)); return; }
            
            SpooferConfig.spoofedBalance -= totalCost;
            ClientPlayerEntity player = MinecraftClient.getInstance().player;
            if (player != null) player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.0f);

            MutableText msg = Text.empty()
                .append(Text.literal("You paid " + target + " ").setStyle(Style.EMPTY.withColor(Formatting.WHITE).withItalic(false)))
                .append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(Formatting.GREEN).withBold(true).withItalic(false)))
                .append(Text.literal(MoneyFormatter.formatChatAmount(payAmount)).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withItalic(false)))
                .append(Text.literal(" (+").setStyle(Style.EMPTY.withColor(Formatting.GRAY).withItalic(true)))
                .append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(Formatting.GREEN).withBold(true).withItalic(true)))
                .append(Text.literal(MoneyFormatter.formatChatAmount(taxAmount) + " tax)").setStyle(Style.EMPTY.withColor(Formatting.GRAY).withItalic(true)));
            sendClientMessage(msg);
            return;
        }
        
        if (lower.equals("bal") || lower.equals("balance") || lower.equals("money") || lower.startsWith("bal ") || lower.startsWith("balance ") || lower.startsWith("money ")) {
            String[] parts = cmd.split("\\s+");
            if (parts.length == 1) { ci.cancel(); sendBalanceMessage(); }
            else if (parts.length == 2 && MinecraftClient.getInstance().player != null && parts[1].equalsIgnoreCase(MinecraftClient.getInstance().player.getName().getString())) {
                ci.cancel(); sendBalanceMessage();
            }
        }
    }

    private void sendBalanceMessage() {
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        if (player == null) return;
        MutableText text = Text.empty()
            .append(Text.literal(player.getName().getString() + " has ").formatted(Formatting.WHITE))
            .append(Text.literal("$ ").formatted(Formatting.GREEN, Formatting.BOLD))
            .append(Text.literal(MoneyFormatter.formatScoreboard(SpooferConfig.spoofedBalance)).formatted(Formatting.WHITE));
        player.sendMessage(text, false); 
        player.sendMessage(text, true);  
    }

    private void sendClientMessage(Text text) {
        ClientPlayerEntity player = MinecraftClient.getInstance().player;
        if (player != null) player.sendMessage(text, false);
    }
}
