package com.donutspoofer;

import java.util.Locale;

public class MoneyFormatter {

    public static double parseInput(String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) return -1;
        String s = rawInput.trim().toLowerCase(Locale.ROOT).replace("$", "").replace(",", "");
        if (s.isEmpty()) return -1;

        char last = s.charAt(s.length() - 1);
        double multiplier = 1.0;
        String numStr = s;

        if (last == 'k') { multiplier = 1_000.0; numStr = s.substring(0, s.length() - 1); }
        else if (last == 'm') { multiplier = 1_000_000.0; numStr = s.substring(0, s.length() - 1); }
        else if (last == 'b') { multiplier = 1_000_000_000.0; numStr = s.substring(0, s.length() - 1); }
        else if (last == 't') { multiplier = 1_000_000_000_000.0; numStr = s.substring(0, s.length() - 1); }

        try {
            double val = Double.parseDouble(numStr) * multiplier;
            return val < 0 ? -1 : val;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // Scoreboard & /bal abbreviated display (270M, 1.3K, etc.)
    public static String formatScoreboard(double amount) {
        if (amount < 1_000.0) return String.valueOf((int) amount);
        if (amount < 1_000_000.0) return String.format(Locale.US, "%.1fK", amount / 1_000.0);
        if (amount < 100_000_000.0) return String.format(Locale.US, "%.1fM", amount / 1_000_000.0);
        if (amount < 1_000_000_000.0) return String.format(Locale.US, "%dM", (int) (amount / 1_000_000.0));
        if (amount < 1_000_000_000_000.0) return formatClean(amount / 1_000_000_000.0) + "B";
        return formatClean(amount / 1_000_000_000_000.0) + "T";
    }

    // Shards display (67k -> 67K, 1.3k -> 1.3K)
    public static String formatShards(double amount) {
        if (amount < 1_000.0) return String.valueOf((int) amount);
        if (amount < 1_000_000.0) return formatClean(amount / 1_000.0) + "K";
        if (amount < 1_000_000_000.0) return formatClean(amount / 1_000_000.0) + "M";
        if (amount < 1_000_000_000_000.0) return formatClean(amount / 1_000_000_000.0) + "B";
        return formatClean(amount / 1_000_000_000_000.0) + "T";
    }

    // Full balance with commas for /money (270,657,530)
    public static String formatFull(double amount) {
        return String.format(Locale.US, "%,.0f", amount);
    }

    // Lowercase suffix for /pay chat
    public static String formatChatAmount(double amount) {
        if (amount < 1_000.0) return String.valueOf((int) amount);
        if (amount < 1_000_000.0) return formatClean(amount / 1_000.0) + "k";
        if (amount < 1_000_000_000.0) return formatClean(amount / 1_000_000.0) + "m";
        if (amount < 1_000_000_000_000.0) return formatClean(amount / 1_000_000_000.0) + "b";
        return formatClean(amount / 1_000_000_000_000.0) + "t";
    }

    private static String formatClean(double value) {
        if (value == Math.floor(value)) return String.format(Locale.US, "%.0f", value);
        return String.format(Locale.US, "%.1f", value);
    }
}
