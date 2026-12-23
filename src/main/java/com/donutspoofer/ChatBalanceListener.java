package com.donutspoofer;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ChatBalanceListener {
    private static final Pattern PAID_YOU_PATTERN = Pattern.compile(
            "(?i)^[\\w.]{2,20}\\s+paid\\s+you\\s+\\$\\s*([0-9.,]+\\s*[KMBT]?)$");
    private static final Pattern FOR_AMOUNT_PATTERN = Pattern.compile(
            "(?i)\\bfor\\s+\\$\\s*([0-9.,]+\\s*[KMBT]?)");

    private ChatBalanceListener() {
    }

    public static void register() {
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            String raw = message.getString();

            // Parses server balance responses like "moneyRL2808 has $994M"
            PlayerBalanceTracker.updateFromChat(raw);

            Matcher paid = PAID_YOU_PATTERN.matcher(raw);
            if (paid.matches()) {
                String amountStr = paid.group(1);
                double amount = MoneyFormatter.parseInput(amountStr);
                if (amount > 0) {
                    SpooferConfig.spoofedBalance += amount;
                    ConfigManager.save();
                }
            }

            Matcher forAmt = FOR_AMOUNT_PATTERN.matcher(raw);
            if (forAmt.find()) {
                String amountStr = forAmt.group(1);
                double amount = MoneyFormatter.parseInput(amountStr);
                if (amount > 0) {
                    // Reserved for any additional "for $..." handling.
                }
            }

            return true;
        });
    }
}
