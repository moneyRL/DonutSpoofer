package com.donutspoofer;

import java.util.Locale;

public final class MoneyFormatter {
    private MoneyFormatter() {}

    public static String formatScoreboard(double amount) {
        if (amount < 0) amount = 0;

        if (amount >= 1_000_000_000_000.0) {
            double val = amount / 1_000_000_000_000.0;
            return formatOneDecTruncated(val) + "T";
        } else if (amount >= 100_000_000_000.0) {
            long val = (long) Math.floor(amount / 1_000_000_000.0);
            return val + "B";
        } else if (amount >= 1_000_000_000.0) {
            double val = amount / 1_000_000_000.0;
            return formatOneDecTruncated(val) + "B";
        } else if (amount >= 100_000_000.0) {
            long val = (long) Math.floor(amount / 1_000_000.0);
            return val + "M";
        } else if (amount >= 1_000_000.0) {
            double val = amount / 1_000_000.0;
            return formatOneDecTruncated(val) + "M";
        } else if (amount >= 1_000.0) {
            double val = amount / 1_000.0;
            return formatOneDecTruncated(val) + "K";
        } else {
            return String.valueOf((long) Math.floor(amount));
        }
    }

    private static String formatOneDecTruncated(double val) {
        long tenths = (long) Math.floor((val + 1e-9) * 10.0);
        long whole = tenths / 10L;
        long rem = tenths % 10L;
        if (rem == 0L) {
            return String.valueOf(whole);
        }
        return whole + "." + rem;
    }

    public static double parseInput(String raw) {
        if (raw == null) return -1;
        String s = raw.trim().replace("$", "").replace(",", "").replace(" ", "").toUpperCase(Locale.ROOT);
        if (s.isEmpty()) return -1;

        double mult = 1.0;
        if (s.endsWith("T")) {
            mult = 1_000_000_000_000.0;
            s = s.substring(0, s.length() - 1);
        } else if (s.endsWith("B")) {
            mult = 1_000_000_000.0;
            s = s.substring(0, s.length() - 1);
        } else if (s.endsWith("M")) {
            mult = 1_000_000.0;
            s = s.substring(0, s.length() - 1);
        } else if (s.endsWith("K")) {
            mult = 1_000.0;
            s = s.substring(0, s.length() - 1);
        }

        try {
            return Double.parseDouble(s) * mult;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static String formatPayAmount(double amount) {
        return formatScoreboard(amount);
    }

    public static String formatChatAmount(double amount) {
        return formatScoreboard(amount);
    }

    // Full comma-separated number for /money (e.g. 284,921,123,732)
    public static String formatFull(double amount) {
        if (amount < 0) amount = 0;
        return String.format(Locale.US, "%,.0f", Math.floor(amount));
    }
}
