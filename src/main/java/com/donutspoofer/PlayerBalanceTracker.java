package com.donutspoofer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PlayerBalanceTracker {
    private static final Map<String, Double> BALANCES = new HashMap<>();
    private static final Map<String, String> DISPLAY_NAMES = new HashMap<>();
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
        String exact = getExactName(ign);
        String key = normalize(exact);
        if (key.isEmpty()) return;
        DISPLAY_NAMES.put(key, exact);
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

    /**
     * Returns the exact capitalization of the player name as shown in-game,
     * preserving a leading dot if the target had one.
     */
    public static String getExactName(String ign) {
        if (ign == null) return "";
        String trimmed = ign.trim();
        boolean hasDot = trimmed.startsWith(".");
        String plain = hasDot ? trimmed.substring(1) : trimmed;
        String plainLower = plain.toLowerCase(Locale.ROOT);

        MinecraftClient client = MinecraftClient.getInstance();

        // 1. Nearby world players
        if (client != null && client.world != null) {
            for (PlayerEntity player : client.world.getPlayers()) {
                String[] candidates = {
                        player.getName().getString(),
                        player.getGameProfile().name(),
                        player.getDisplayName().getString()
                };
                for (String candidate : candidates) {
                    if (candidate == null) continue;
                    String stripped = Formatting.strip(candidate);
                    String withoutDot = stripped.startsWith(".") ? stripped.substring(1) : stripped;
                    if (withoutDot.equalsIgnoreCase(plainLower)) {
                        return (hasDot && !stripped.startsWith(".") ? "." : "") + stripped;
                    }
                }
            }
        }

        // 2. Tab list
        if (client != null && client.getNetworkHandler() != null) {
            for (PlayerListEntry entry : client.getNetworkHandler().getPlayerList()) {
                String profileName = entry.getProfile().name();
                if (profileName != null && profileName.equalsIgnoreCase(plainLower)) {
                    return (hasDot ? "." : "") + profileName;
                }
                if (entry.getDisplayName() != null) {
                    String display = Formatting.strip(entry.getDisplayName().getString());
                    String withoutDot = display.startsWith(".") ? display.substring(1) : display;
                    if (withoutDot.equalsIgnoreCase(plainLower)) {
                        return (hasDot && !display.startsWith(".") ? "." : "") + display;
                    }
                }
            }
        }

        // 3. Previously stored display name
        String stored = DISPLAY_NAMES.get(plainLower);
        if (stored != null && !stored.isEmpty()) {
            return stored;
        }

        return trimmed;
    }

    public static Map<String, Double> getAllBalances() {
        return BALANCES;
    }
}
