package com.donutspoofer;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.util.Formatting;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ChatBalanceListener {
    private static final Pattern PAID_YOU_PATTERN = Pattern.compile(
            "(?i)([.A-Za-z0-9_]{2,17})\\s+paid\\s+you\\s+\\$?\\s*([0-9.,]+\\s*[KMBT]?)");
    private static final Pattern PURCHASE_PATTERN = Pattern.compile(
            "(?i)You bought .*? for \\$\\s*([0-9.,]+\\s*[KMBT]?)");
    private static final Pattern YOU_HAVE_PATTERN = Pattern.compile(
            "(?i)^You have \\$\\s*([0-9.,]+\\s*[KMBT]?)");

    private ChatBalanceListener() {
    }

    public static void register() {
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            String raw = message.getString();
            String clean = Formatting.strip(raw).trim();
            while (clean.startsWith("|")) clean = clean.substring(1).trim();

            // Parses "moneyRL2808 has $ 994M" and updates real balance
            PlayerBalanceTracker.updateFromChat(clean);

            Matcher paid = PAID_YOU_PATTERN.matcher(clean);
            if (paid.find()) {
                String amountStr = paid.group(2).replace(",", "");
                double amount = MoneyFormatter.parseInput(amountStr);
                if (amount > 0 && SpooferConfig.enabled) {
                    SpooferConfig.spoofedBalance += amount;
                    ConfigManager.save();
                }
            }

            Matcher purchase = PURCHASE_PATTERN.matcher(clean);
            if (purchase.find()) {
                String amountStr = purchase.group(1).replace(",", "");
                double amount = MoneyFormatter.parseInput(amountStr);
                if (amount > 0 && SpooferConfig.enabled) {
                    SpooferConfig.spoofedBalance = Math.max(0.0, SpooferConfig.spoofedBalance - amount);
                    ConfigManager.save();
                }
            }

            // Hide the exact real balance from /money or purchase responses
            if (SpooferConfig.enabled && YOU_HAVE_PATTERN.matcher(clean).find()) {
                return false;
            }

            return true;
        });
    }
}
