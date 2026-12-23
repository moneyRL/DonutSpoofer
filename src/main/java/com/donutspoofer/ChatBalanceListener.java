package com.donutspoofer;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ChatBalanceListener {
    private ChatBalanceListener() {}

    // Matches incoming real player payment: "<IGN> paid you $ 1M"
    private static final Pattern PAID_YOU_PATTERN = Pattern.compile(
        "(?i)^[\\w.]{2,20}\\s+paid\\s+you\\s+\\$\\s*([0-9.,]+\\s*[KMBT]?)$"
    );

    // Matches any purchase message containing "for $ <amount>"
    private static final Pattern FOR_AMOUNT_PATTERN = Pattern.compile(
        "(?i)\\bfor\\s+\\$\\s*([0-9.,]+\\s*[KMBT]?)"
    );

    // Matches server /bal response: "<IGN> has $ 994K"
    private static final Pattern HAS_BALANCE_PATTERN = Pattern.compile(
        "(?i)^([\\w.]{2,20})\\s+has\\s+\\$\\s*([0-9.,]+\\s*[KMBT]?)$"
    );

    public static void register() {
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (overlay || !SpooferConfig.enabled || FakePayManager.isInjectingFakeMessage()) {
                return true;
            }

            String raw = message.getString().replaceAll("§.", "").trim();
            if (raw.isEmpty()) return true;

            Matcher paidMatcher = PAID_YOU_PATTERN.matcher(raw);
            if (paidMatcher.find()) {
                double added = MoneyFormatter.parseInput(paidMatcher.group(1));
                if (added > 0) {
                    SpooferConfig.spoofedBalance += added;
                    ConfigManager.save();
                }
                return true;
            }

            Matcher hasMatcher = HAS_BALANCE_PATTERN.matcher(raw);
            if (hasMatcher.find()) {
                String targetName = hasMatcher.group(1);
                double serverBal = MoneyFormatter.parseInput(hasMatcher.group(2));
                if (serverBal >= 0) {
                    PlayerBalanceTracker.setServerBalance(targetName, serverBal);
                    FakeNametagManager.refresh(targetName);
                }
                return true;
            }

            Matcher forMatcher = FOR_AMOUNT_PATTERN.matcher(raw);
            if (forMatcher.find()) {
                double spent = MoneyFormatter.parseInput(forMatcher.group(1));
                if (spent > 0) {
                    SpooferConfig.spoofedBalance = Math.max(0.0, SpooferConfig.spoofedBalance - spent);
                    ConfigManager.save();
                }
            }

            return true;
        });
    }
}
