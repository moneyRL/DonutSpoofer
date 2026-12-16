package com.donutspoofer;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PlayerBalanceTracker {
    private static final Map<String, Double> BALANCES = new HashMap<>();
    private static final Map<String, String> DISPLAY_NAMES = new HashMap<>();
    private static final Pattern CHAT_BAL_PATTERN = Pattern.compile("(?i)^([A-Za-z0-9_]{2,16}) has .*?([0-9]+(?:\\.[0-9]+)?[kKmMbBtT]?)");

    public static void updateFromChat(String plainMessage) {
        if (plainMessage == null) return;
        String cleaned = plainMessage.trim();
        Matcher matcher = CHAT_BAL_PATTERN.matcher(cleaned);
        if (matcher.find()) {
            String ign = matcher.group(1);
            String amountStr = matcher.group(2);
            double parsed = MoneyFormatter.parseInput(amountStr);
            if (parsed >= 0) {
                String key = ign.toLowerCase();
                BALANCES.put(key, parsed);
                DISPLAY_NAMES.put(key, ign);
            }
        }
    }

    public static void addPayment(String ign, double amount) {
        if (ign == null || ign.isEmpty()) return;
        String key = ign.toLowerCase();
        if (!DISPLAY_NAMES.containsKey(key)) {
            DISPLAY_NAMES.put(key, ign);
        }
        double current = BALANCES.getOrDefault(key, 0.0);
        BALANCES.put(key, current + amount);
    }

    public static double getBalance(String ign) {
        if (ign == null) return 0.0;
        return BALANCES.getOrDefault(ign.toLowerCase(), 0.0);
    }

    public static boolean hasBalance(String ign) {
        return ign != null && BALANCES.containsKey(ign.toLowerCase());
    }

    public static String getDisplayName(String ign) {
        if (ign == null) return "";
        return DISPLAY_NAMES.getOrDefault(ign.toLowerCase(), ign);
    }

    public static Map<String, Double> getAllBalances() {
        return BALANCES;
    }
}
