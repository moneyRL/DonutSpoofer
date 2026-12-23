/*
 * Decompiled with https://jar.tools
 */
package com.donutspoofer;

import com.donutspoofer.MoneyFormatter;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.class_124;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_640;

public class PlayerBalanceTracker {
    private static final Map<String, Double> BALANCES = new HashMap();
    private static final Map<String, String> DISPLAY_NAMES = new HashMap();
    private static final Pattern CHAT_BAL_PATTERN = Pattern.compile("(?i)^([.A-Za-z0-9_]{2,17}) has .*?([0-9]+(?:\\.[0-9]+)?[kKmMbBtT]?)");

    public static String normalize(String ign) {
        if (ign == null) {
            return "";
        }
        String firstLine = ign.split("\n")[0];
        String s = class_124.method_539(firstLine).trim();
        while (true) {
            if (!s.startsWith(".")) break;
            s = s.substring(1);
        }
        return s.toLowerCase(Locale.ROOT);
    }

    public static void updateFromChat(String plainMessage) {
        if (plainMessage == null) {
            return;
        }
        String cleaned = plainMessage.trim();
        Matcher matcher = CHAT_BAL_PATTERN.matcher(cleaned);
        if (matcher.find()) {
            String ign = matcher.group(1);
            String amountStr = matcher.group(2);
            double parsed = MoneyFormatter.parseInput(amountStr);
            if (parsed >= 0.0) {
                PlayerBalanceTracker.setBalance(ign, parsed);
            }
        }
    }

    public static void setBalance(String ign, double amount) {
        if ((ign == null) || (!(!ign.trim().isEmpty()))) {
            return;
        }
        String key = PlayerBalanceTracker.normalize(ign);
        if (key.isEmpty()) {
            return;
        }
        BALANCES.put(key, Double.valueOf(amount));
        DISPLAY_NAMES.put(key, ign.trim());
    }

    public static void addPayment(String ign, double amount) {
        if ((ign == null) || (!(!ign.trim().isEmpty()))) {
            return;
        }
        String exact = PlayerBalanceTracker.getExactName(ign);
        String key = PlayerBalanceTracker.normalize(exact);
        if (key.isEmpty()) {
            return;
        }
        DISPLAY_NAMES.put(key, exact);
        double current = ((Double)BALANCES.getOrDefault(key, Double.valueOf(0.0))).doubleValue();
        BALANCES.put(key, Double.valueOf(current + amount));
    }

    public static double getBalance(String ign) {
        String key = PlayerBalanceTracker.normalize(ign);
        return ((Double)BALANCES.getOrDefault(key, Double.valueOf(0.0))).doubleValue();
    }

    public static boolean hasBalance(String ign) {
        String key = PlayerBalanceTracker.normalize(ign);
        return BALANCES.containsKey(key);
    }

    public static String getDisplayName(String ign) {
        String key = PlayerBalanceTracker.normalize(ign);
        return (String)DISPLAY_NAMES.getOrDefault(key, ign);
    }

    public static String getExactName(String ign) {
        if (ign == null) {
            return "";
        }
        String trimmed = ign.trim();
        boolean hasDot = trimmed.startsWith(".");
        String plain = hasDot ? trimmed.substring(1) : trimmed;
        String plainLower = plain.toLowerCase(Locale.ROOT);
        class_310 client = class_310.method_1551();
        if (client != null) {
            if (client.field_1687 != null) {
                Iterator var6 = client.field_1687.method_18456().iterator();
                while (true) {
                    if (!var6.hasNext()) break;
                    class_1657 player = (class_1657)var6.next();
                    String[] tmp0 = new String[3];
                    tmp0[0] = player.method_5477().getString();
                    tmp0[1] = player.method_7334().name();
                    tmp0[2] = player.method_5476().getString();
                    String[] candidates = tmp0;
                    String[] var9 = candidates;
                    int var10 = var9.length;
                    int var11 = 0;
                    while (var11 < var10) {
                        String candidate = var9[var11];
                        if (candidate == null) {
                            var11++;
                            continue;
                        }
                        String firstLine = candidate.split("\n")[0];
                        String stripped = class_124.method_539(firstLine).trim();
                        String withoutDot = stripped.startsWith(".") ? stripped.substring(1) : stripped;
                        if (withoutDot.equalsIgnoreCase(plainLower)) {
                            return stripped;
                        }
                        var11++;
                    }
                }
            }
        }
        if (client != null) {
            if (client.method_1562() != null) {
                Iterator var6 = client.method_1562().method_2880().iterator();
                while (true) {
                    if (!var6.hasNext()) break;
                    class_640 entry = (class_640)var6.next();
                    String profileName = entry.method_2966().name();
                    if (profileName != null) {
                        if (profileName.equalsIgnoreCase(plainLower)) {
                            return (hasDot ? "." : "") + profileName;
                        }
                    }
                    if (entry.method_2971() == null) {
                        continue;
                    }
                    String firstLine = entry.method_2971().getString().split("\n")[0];
                    String display = class_124.method_539(firstLine).trim();
                    String withoutDot = display.startsWith(".") ? display.substring(1) : display;
                    if (!withoutDot.equalsIgnoreCase(plainLower)) {
                        continue;
                    }
                    return display;
                }
            }
        }
        String stored = (String)DISPLAY_NAMES.get(plainLower);
        if (!(stored == null) && (!(stored.isEmpty()))) {
            return stored;
        }
        return trimmed;
    }

    public static void clear() {
        BALANCES.clear();
        DISPLAY_NAMES.clear();
    }

    public static Map<String, Double> getAllBalances() {
        return (Map<String, Double>)(Map)BALANCES;
    }
}
