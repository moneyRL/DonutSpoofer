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

    // Scoreboard & /bal (no decimals for M 100M+, B, T)
    public static String formatScoreboard(double amount) {
        if (amount < 1_000.0) return String.valueOf((int) amount);
        if (amount < 1_000_000.0) return String.format(Locale.US, "%.1fK", amount / 1_000.0);
        if (amount < 100_000_000.0) return String.format(Locale.US, "%.1fM", amount / 1_000_000.0);
        if (amount < 1_000_000_000.0) return String.format(Locale.US, "%dM", (long) (amount / 1_000_000.0));
        if (amount < 1_000_000_000_000.0) return String.format(Locale.US, "%dB", (long) (amount / 1_000_000_000.0));
        return String.format(Locale.US, "%dT", (long) (amount / 1_000_000_000_000.0));
    }

    // /money full number with commas
    public static String formatFull(double amount) {
        return String.format(Locale.US, "%,.0f", amount);
    }

    // /pay main amount: UPPERCASE suffix (1M, 1B, 3K, 1T) matching DonutSMP
    public static String formatPayAmount(double amount) {
        if (amount < 1_000.0) return String.valueOf((int) amount);
        if (amount < 1_000_000.0) return formatClean(amount / 1_000.0) + "K";
        if (amount < 1_000_000_000.0) return formatClean(amount / 1_000_000.0) + "M";
        if (amount < 1_000_000_000_000.0) return String.format(Locale.US, "%dB", (long) (amount / 1_000_000_000.0));
        return String.format(Locale.US, "%dT", (long) (amount / 1_000_000_000_000.0));
    }

    // /pay tax amount: lowercase suffix (20k, 2m, 1b)
    public static String formatChatAmount(double amount) {
        if (amount < 1_000.0) return String.valueOf((int) amount);
        if (amount < 1_000_000.0) return formatClean(amount / 1_000.0) + "k";
        if (amount < 1_000_000_000.0) return formatClean(amount / 1_000_000.0) + "m";
        if (amount < 1_000_000_000_000.0) return String.format(Locale.US, "%db", (long) (amount / 1_000_000_000.0));
        return String.format(Locale.US, "%dt", (long) (amount / 1_000_000_000_000.0));
    }

    private static String formatClean(double value) {
        if (value == Math.floor(value)) return String.format(Locale.US, "%.0f", value);
        return String.format(Locale.US, "%.1f", value);
    }
}
