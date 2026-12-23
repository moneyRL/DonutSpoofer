package com.donutspoofer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Formatting;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import java.util.HashMap;
import java.util.Iterator;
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
        String firstLine = ign.split("\n")[0];
        String s = Formatting.strip(firstLine).trim();
        while (s.startsWith(".")) s = s.substring(1);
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
            if (parsed >= 0.0) setBalance(ign, parsed);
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

    public static String getExactName(String ign) {
        if (ign == null) return "";
        String trimmed = ign.trim();
        boolean hasDot = trimmed.startsWith(".");
        String plain = hasDot ? trimmed.substring(1) : trimmed;
        String plainLower = plain.toLowerCase(Locale.ROOT);

        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.world != null) {
           Iterator<AbstractClientPlayerEntity> var6 = client.world.getPlayers().iterator();
            while (var6.hasNext()) {
                AbstractClientPlayerEntity player = var6.next();
                String[] candidates = new String[] {
                        player.getName().getString(),
                        player.getUuid().toString(),
                        player.getDisplayName().getString()
                };
                for (String candidate : candidates) {
                    if (candidate == null) continue;
                    String firstLine = candidate.split("\n")[0];
                    String stripped = Formatting.strip(firstLine).trim();
                    String withoutDot = stripped.startsWith(".") ? stripped.substring(1) : stripped;
                    if (withoutDot.equalsIgnoreCase(plainLower)) return stripped;
                }
            }
        }

        if (client != null && client.getNetworkHandler() != null) {
            Iterator<PlayerListEntry> var6 = client.getNetworkHandler().getPlayerList().iterator();
            while (var6.hasNext()) {
                PlayerListEntry entry = var6.next();
                String profileName = entry.getProfile().getName();
                if (profileName != null && profileName.equalsIgnoreCase(plainLower)) {
                    return (hasDot ? "." : "") + profileName;
                }
                if (entry.getDisplayName() == null) continue;
                String firstLine = entry.getDisplayName().getString().split("\n")[0];
                String display = Formatting.strip(firstLine).trim();
                String withoutDot = display.startsWith(".") ? display.substring(1) : display;
                if (withoutDot.equalsIgnoreCase(plainLower)) return display;
            }
        }

        String stored = DISPLAY_NAMES.get(plainLower);
        if (stored != null && !stored.isEmpty()) return stored;
        return trimmed;
    }

    public static void clear() {
        BALANCES.clear();
        DISPLAY_NAMES.clear();
    }

    public static Map<String, Double> getAllBalances() {
        return BALANCES;
    }
}
