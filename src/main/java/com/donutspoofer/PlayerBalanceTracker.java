package com.donutspoofer;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PlayerBalanceTracker {
    private PlayerBalanceTracker() {}

    private static final Map<String, String> DISPLAY_NAMES = new HashMap<>();
    private static final Map<String, Double> SERVER_BALANCES = new HashMap<>();
    private static final Map<String, Double> LOCAL_DELTAS = new HashMap<>();

    private static final Pattern HAS_BALANCE_PATTERN = Pattern.compile(
            "(?i)^([\\w.]{2,20})\\s+has\\s+\\$\\s*([0-9.,]+\\s*[KMBT]?)$"
    );

    public static void clear() {
        DISPLAY_NAMES.clear();
        SERVER_BALANCES.clear();
        LOCAL_DELTAS.clear();
    }

    public static void updateFromChat(String message) {
        if (message == null || message.isBlank()) return;
        String raw = message.replaceAll("§.", "").trim();
        if (raw.isEmpty()) return;

        Matcher m = HAS_BALANCE_PATTERN.matcher(raw);
        if (m.find()) {
            String name = m.group(1);
            double amount = MoneyFormatter.parseInput(m.group(2));
            if (amount >= 0) {
                setServerBalance(name, amount);
            }
        }
    }

    public static String normalize(String name) {
        if (name == null) return "";
        return name.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean hasBalance(String name) {
        String key = normalize(name);
        return SERVER_BALANCES.containsKey(key) || LOCAL_DELTAS.containsKey(key);
    }

    public static boolean hasServerBalance(String name) {
        return SERVER_BALANCES.containsKey(normalize(name));
    }

    public static double getBalance(String name) {
        String key = normalize(name);
        double server = SERVER_BALANCES.getOrDefault(key, 0.0);
        double delta = LOCAL_DELTAS.getOrDefault(key, 0.0);
        return server + delta;
    }

    public static double getServerBalance(String name) {
        return SERVER_BALANCES.getOrDefault(normalize(name), 0.0);
    }

    public static String getDisplayName(String name) {
        String key = normalize(name);
        return DISPLAY_NAMES.getOrDefault(key, name);
    }

    public static String getExactName(String name) {
        String key = normalize(name);
        return DISPLAY_NAMES.getOrDefault(key, name);
    }

    public static void setServerBalance(String name, double amount) {
        if (name == null || name.isBlank()) return;
        String key = normalize(name);
        DISPLAY_NAMES.putIfAbsent(key, name);
        SERVER_BALANCES.put(key, Math.max(0.0, amount));
    }

    public static void addPayment(String name, double amount) {
        if (name == null || name.isBlank() || amount <= 0) return;
        String key = normalize(name);
        DISPLAY_NAMES.putIfAbsent(key, name);
        LOCAL_DELTAS.put(key, LOCAL_DELTAS.getOrDefault(key, 0.0) + amount);
    }
}
