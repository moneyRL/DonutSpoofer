package com.donutspoofer;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PlayerBalanceTracker {
    private static final Map<String, Double> BALANCES = new HashMap<>();
    private static final Map<String, String> DISPLAY_NAMES = new HashMap<>();
    // Allows dots like .moneyRL2808
    private static final Pattern CHAT_BAL_PATTERN = Pattern.compile("(?i)^([.A-Za-z0-9_]{2,17}) has .*?([0-9]+(?:\\.[0-9]+)?[kKmMbBtT]?)");

    public static String normalize(String ign) {
        if (ign == null) return "";
        String s = ign.trim();
        while (s.startsWith(".")) {
            s = s.substring(1);
        }
        return s.toLowerCase(Locale.ROOT);
    }

    public static void updateFromChat(String plainMessage) {
        if (plainMessage == null) return;
        String cleaned = plainMessage.trim();
        Matcher matcher = CHAT_BAL_PATTERN.matcher(cleaned);
        if (matcher.find()) {
            String ign = matcher.group(1);
            String amountStr = matcher.group(2);
            double parsed = MoneyFormatter.parseInput(amountStr);
            if (parsed >= 0) {
                setBalance(ign, parsed);
            }
        }
    }

    public static void setBalance(String ign, double amount) {
        if (ign == null || ign.trim().isEmpty()) return;
        String key = normalize(ign);
        if (key.isEmpty()) return;
        BALANCES.put(key, amount);
        DISPLAY_NAMES.put(key, ign.trim());
    }

    public static void addPayment(String ign, double amount) {
        if (ign == null || ign.trim().isEmpty()) return;
        String key = normalize(ign);
        if (key.isEmpty()) return;
        if (!DISPLAY_NAMES.containsKey(key)) {
            DISPLAY_NAMES.put(key, ign.trim());
        }
        double current = BALANCES.getOrDefault(key, 0.0);
        BALANCES.put(key, current + amount);
    }

    public static double getBalance(String ign) {
        String key = normalize(ign);
        return BALANCES.getOrDefault(key, 0.0);
    }

    public static boolean hasBalance(String ign) {
        String key = normalize(ign);
        return BALANCES.containsKey(key);
    }

    public static String getDisplayName(String ign) {
        String key = normalize(ign);
        return DISPLAY_NAMES.getOrDefault(key, ign);
    }

    public static Map<String, Double> getAllBalances() {
        return BALANCES;
    }
}
