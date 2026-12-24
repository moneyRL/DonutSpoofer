package com.donutspoofer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Formatting;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PlayerBalanceTracker {
    private static final Map<String, Double> REAL_BALANCES = new HashMap<>();
    private static final Map<String, Double> FAKE_PAYMENTS = new HashMap<>();
    private static final Map<String, Double> PENDING_PAYMENTS = new HashMap<>();
    private static final Map<String, String> DISPLAY_NAMES = new HashMap<>();

    private static final Pattern CHAT_BAL_PATTERN = Pattern.compile(
            "(?i)([.A-Za-z0-9_]{2,17})\\s+has\\s+.*?\\$?\\s*([0-9]+(?:[.,][0-9]+)?\\s*[kKmMbBtT]?)");

    public static String normalize(String ign) {
        if (ign == null) return "";
        String firstLine = ign.split("\n")[0];
        String s = Formatting.strip(firstLine).trim();
        while (s.startsWith(".")) s = s.substring(1);
        return s.toLowerCase(Locale.ROOT);
    }

    private static void putDisplayName(String key, String name) {
        if (key == null || key.isEmpty() || name == null) return;
        String trimmed = name.trim();
        if (trimmed.isEmpty()) return;
        String existing = DISPLAY_NAMES.get(key);
        if (existing == null || existing.isEmpty()
                || (trimmed.startsWith(".") && !existing.startsWith("."))) {
            DISPLAY_NAMES.put(key, trimmed);
        }
    }

    public static void updateFromChat(String rawMessage) {
        if (rawMessage == null) return;
        String cleaned = Formatting.strip(rawMessage).trim();
        while (cleaned.startsWith("|")) cleaned = cleaned.substring(1).trim();
        Matcher matcher = CHAT_BAL_PATTERN.matcher(cleaned);
        if (matcher.find()) {
            String ign = matcher.group(1);
            String amountStr = matcher.group(2).replace(",", "");
            double parsed = MoneyFormatter.parseInput(amountStr);
            if (parsed >= 0.0) setRealBalance(ign, parsed);
        }
    }

    public static void setRealBalance(String ign, double amount) {
        if (ign == null || ign.trim().isEmpty()) return;
        String key = normalize(ign);
        if (key.isEmpty()) return;
        REAL_BALANCES.put(key, amount);
        putDisplayName(key, ign);
    }

    public static void setBalance(String ign, double amount) {
        setRealBalance(ign, amount);
    }

    public static void addPayment(String ign, double amount) {
        if (ign == null || ign.trim().isEmpty()) return;
        String exact = getExactName(ign);
        String key = normalize(exact);
        if (key.isEmpty()) return;
        putDisplayName(key, exact);
        FAKE_PAYMENTS.put(key, FAKE_PAYMENTS.getOrDefault(key, 0.0) + amount);
    }

    public static void queuePayment(String ign, double amount) {
        if (ign == null || ign.trim().isEmpty()) return;
        String exact = getExactName(ign);
        String key = normalize(exact);
        if (key.isEmpty()) return;
        putDisplayName(key, exact);
        PENDING_PAYMENTS.put(key, PENDING_PAYMENTS.getOrDefault(key, 0.0) + amount);
    }

    public static void applyPending(String ign) {
        String key = normalize(ign);
        if (key.isEmpty()) return;
        Double pending = PENDING_PAYMENTS.remove(key);
        if (pending != null && pending > 0.0) {
            FAKE_PAYMENTS.put(key, FAKE_PAYMENTS.getOrDefault(key, 0.0) + pending);
        }
    }

    public static double getBalance(String ign) {
        String key = normalize(ign);
        return REAL_BALANCES.getOrDefault(key, 0.0) + FAKE_PAYMENTS.getOrDefault(key, 0.0);
    }

    public static boolean hasBalance(String ign) {
        String key = normalize(ign);
        return REAL_BALANCES.containsKey(key) || FAKE_PAYMENTS.getOrDefault(key, 0.0) > 0.0;
    }

    public static String getDisplayName(String ign) {
        String key = normalize(ign);
        return DISPLAY_NAMES.getOrDefault(key, ign);
    }

    public static boolean hasBalance(PlayerEntity player) {
        if (player == null) return false;
        String[] candidates = new String[]{
                player.getName().getString(),
                player.getDisplayName().getString(),
                getExactName(player.getName().getString())
        };
        for (String c : candidates) if (hasBalance(c)) return true;
        return false;
    }

    public static double getBalance(PlayerEntity player) {
        if (player == null) return 0.0;
        String[] candidates = new String[]{
                player.getName().getString(),
                player.getDisplayName().getString(),
                getExactName(player.getName().getString())
        };
        for (String c : candidates) {
            String key = normalize(c);
            if (REAL_BALANCES.containsKey(key) || FAKE_PAYMENTS.getOrDefault(key, 0.0) > 0.0) {
                return getBalance(c);
            }
        }
        return 0.0;
    }

    public static String getDisplayName(PlayerEntity player) {
        if (player == null) return "";
        String[] candidates = new String[]{
                getExactName(player.getName().getString()),
                player.getDisplayName().getString(),
                player.getName().getString()
        };
        for (String c : candidates) {
            String key = normalize(c);
            if (DISPLAY_NAMES.containsKey(key)) return DISPLAY_NAMES.get(key);
        }
        return player.getName().getString();
    }

    public static String getExactName(String ign) {
        if (ign == null) return "";
        String trimmed = ign.trim();
        boolean hasDot = trimmed.startsWith(".");
        String plain = hasDot ? trimmed.substring(1) : trimmed;
        String plainLower = plain.toLowerCase(Locale.ROOT);

        MinecraftClient client = MinecraftClient.getInstance();

        if (client != null && client.world != null) {
            String best = null;
            for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
                String[] candidates = new String[]{
                        player.getDisplayName().getString(),
                        player.getName().getString(),
                        player.getGameProfile().name()
                };
                for (String candidate : candidates) {
                    if (candidate == null) continue;
                    String firstLine = candidate.split("\n")[0];
                    String stripped = Formatting.strip(firstLine).trim();
                    String withoutDot = stripped.startsWith(".") ? stripped.substring(1) : stripped;
                    if (withoutDot.equalsIgnoreCase(plainLower)) {
                        if (stripped.startsWith(".")) {
                            best = stripped;
                            break;
                        }
                        if (best == null) best = stripped;
                    }
                }
                if (best != null && best.startsWith(".")) break;
            }
            if (best != null) {
                return hasDot && !best.startsWith(".") ? "." + best : best;
            }
        }

        if (client != null && client.getNetworkHandler() != null) {
            String best = null;
            for (PlayerListEntry entry : client.getNetworkHandler().getPlayerList()) {
                if (entry.getDisplayName() != null) {
                    String firstLine = entry.getDisplayName().getString().split("\n")[0];
                    String display = Formatting.strip(firstLine).trim();
                    String withoutDot = display.startsWith(".") ? display.substring(1) : display;
                    if (withoutDot.equalsIgnoreCase(plainLower)) {
                        if (display.startsWith(".")) return display;
                        if (best == null) best = display;
                    }
                }
                String profileName = entry.getProfile().name();
                if (profileName != null) {
                    String withoutDot = profileName.startsWith(".") ? profileName.substring(1) : profileName;
                    if (withoutDot.equalsIgnoreCase(plainLower)) {
                        if (profileName.startsWith(".")) return profileName;
                        if (best == null) best = profileName;
                    }
                }
            }
            if (best != null) {
                return hasDot && !best.startsWith(".") ? "." + best : best;
            }
        }

        String stored = DISPLAY_NAMES.get(plainLower);
        if (stored != null && !stored.isEmpty()) {
            return hasDot && !stored.startsWith(".") ? "." + stored : stored;
        }
        return trimmed;
    }

    public static void clear() {
        REAL_BALANCES.clear();
        FAKE_PAYMENTS.clear();
        PENDING_PAYMENTS.clear();
        DISPLAY_NAMES.clear();
    }

    public static Map<String, Double> getAllBalances() {
        return REAL_BALANCES;
    }
}
