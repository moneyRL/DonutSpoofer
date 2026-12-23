package com.donutspoofer;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ChatBalanceListener {
    private static final Pattern PAID_YOU_PATTERN = Pattern.compile(
            "(?i)([.A-Za-z0-9_]{2,17})\\s+paid\\s+you\\s+\\$?\\s*([0-9.,]+\\s*[KMBT]?)");
    private static final Pattern PURCHASE_PATTERN = Pattern.compile(
            "(?i)You bought .*? for \\$\\s*([0-9.,]+\\s*[KMBT]?)");
    private static final Pattern YOU_HAVE_PATTERN = Pattern.compile(
            "(?i)^You have \\$\\s*([0-9.,]+\\s*[KMBT]?)");
    private static final Pattern BAL_LINE_PATTERN = Pattern.compile(
            "(?i)^([.A-Za-z0-9_]{2,17})\\s+has\\s+.*?\\$?\\s*([0-9]+(?:[.,][0-9]+)?\\s*[kKmMbBtT]?)");
    private static final TextColor DONUT_GREEN = TextColor.fromRgb(65280);

    private static boolean isInjecting = false;
    private static final Set<String> RECENT_SPOOFED = new HashSet<>();

    private ChatBalanceListener() {
    }

    public static void register() {
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (isInjecting) return true;
            if (FakePayManager.isInjectingFakeMessage()) return true;

            String full = Formatting.strip(message.getString());
            String[] lines = full.split("\\n");
            boolean cancel = false;

            for (String line : lines) {
                String clean = line.trim();
                while (clean.startsWith("|")) clean = clean.substring(1).trim();
                if (clean.isEmpty()) continue;

                // Ignore lines the mod itself printed, so real balance is not overwritten.
                if (RECENT_SPOOFED.remove(clean)) continue;

                PlayerBalanceTracker.updateFromChat(clean);

                Matcher bal = BAL_LINE_PATTERN.matcher(clean);
                if (bal.find() && SpooferConfig.enabled) {
                    String ign = bal.group(1);
                    double total = PlayerBalanceTracker.getBalance(ign);
                    sendBalanceLine(ign, total, overlay);
                    cancel = true;
                    continue;
                }

                Matcher paid = PAID_YOU_PATTERN.matcher(clean);
                if (paid.find()) {
                    String amountStr = paid.group(2).replace(",", "");
                    double amount = MoneyFormatter.parseInput(amountStr);
                    if (amount > 0 && SpooferConfig.enabled) {
                        SpooferConfig.spoofedBalance += amount;
                        ConfigManager.save();
                    }
                }

                Matcher purchase = PURCHASE_PATTERN.matcher(clean);
                if (purchase.find()) {
                    String amountStr = purchase.group(1).replace(",", "");
                    double amount = MoneyFormatter.parseInput(amountStr);
                    if (amount > 0 && SpooferConfig.enabled) {
                        SpooferConfig.spoofedBalance = Math.max(0.0, SpooferConfig.spoofedBalance - amount);
                        ConfigManager.save();
                    }
                }

                if (SpooferConfig.enabled && YOU_HAVE_PATTERN.matcher(clean).find()) {
                    sendMoneyLine(overlay);
                    cancel = true;
                }
            }

            return !cancel;
        });
    }

    private static void sendBalanceLine(String ign, double amount, boolean overlay) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null) return;

        String display = PlayerBalanceTracker.getDisplayName(ign);
        if (display == null || display.isEmpty()) display = ign;

        MutableText t = Text.empty()
                .append(Text.literal(display + " has ").formatted(Formatting.WHITE))
                .append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(DONUT_GREEN).withBold(false)))
                .append(Text.literal(MoneyFormatter.formatScoreboard(amount)).formatted(Formatting.WHITE));

        RECENT_SPOOFED.add(Formatting.strip(t.getString()).trim());

        isInjecting = true;
        try {
            p.sendMessage(t, overlay);
            mc.inGameHud.setOverlayMessage(t, false);
        } finally {
            isInjecting = false;
        }
    }

    private static void sendMoneyLine(boolean overlay) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null) return;

        MutableText t = Text.empty()
                .append(Text.literal("You have ").formatted(Formatting.WHITE))
                .append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(DONUT_GREEN).withBold(false)))
                .append(Text.literal(MoneyFormatter.formatFull(SpooferConfig.spoofedBalance)).formatted(Formatting.WHITE));

        RECENT_SPOOFED.add(Formatting.strip(t.getString()).trim());

        isInjecting = true;
        try {
            p.sendMessage(t, overlay);
            mc.inGameHud.setOverlayMessage(t, false);
        } finally {
            isInjecting = false;
        }
    }
}
