package com.donutspoofer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class FakePayManager {
    private FakePayManager() {}

    private static final Random RNG = new Random();
    private static final TextColor GREEN_DOLLAR = TextColor.fromRgb(0x00FC00);
    private static final TextColor WHITE_TEXT   = TextColor.fromRgb(0xFFFFFF);

    private static final String[] FALLBACK_IGNS = {
        ".moneyRL2808", "xVortexPvP", "KairoMC_", "NotZayden", "qLukas",
        "sxnny", "zKryo", "DripzMC", "vNolan", "Trixzy_",
        "hxnter", "MiloPvP", "Braxton_", "JadenMC", "yoshi2k"
    };

    private static long nextAutoPayMs = 0L;

    public static void tick(MinecraftClient mc) {
        if (!SpooferConfig.fakePay || mc.player == null || mc.world == null) {
            nextAutoPayMs = 0L;
            return;
        }
        long now = System.currentTimeMillis();
        if (nextAutoPayMs == 0L) {
            nextAutoPayMs = now + (SpooferConfig.fakePayIntervalSec * 1000L);
            return;
        }
        if (now >= nextAutoPayMs) {
            triggerFakePay();
            nextAutoPayMs = now + (SpooferConfig.fakePayIntervalSec * 1000L);
        }
    }

    public static void triggerFakePay() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        // Clean round multiple of 10M between 10M and 200M (10M, 20M, 30M ... 200M)
        int millions = (RNG.nextInt(20) + 1) * 10;
        double amount = millions * 1_000_000.0;

        String sender = pickRealisticOnlineIgn(mc);

        // Add to spoofed balance so /money & scoreboard stay consistent
        SpooferConfig.spoofedBalance += amount;
        ConfigManager.save();

        // Exact DonutSMP format: "<IGN> paid you $ <Amount>M"
        MutableText msg = Text.empty()
            .append(Text.literal(sender + " paid you ").setStyle(Style.EMPTY.withColor(WHITE_TEXT)))
            .append(Text.literal("$").setStyle(Style.EMPTY.withColor(GREEN_DOLLAR)))
            .append(Text.literal(" " + millions + "M").setStyle(Style.EMPTY.withColor(WHITE_TEXT)));

        // Show in BOTH chat and middle of screen (actionbar), just like DonutSMP
        mc.inGameHud.getChatHud().addMessage(msg);
        mc.inGameHud.setOverlayMessage(msg, false);
    }

    public static void showMoneyBalance() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.US);
        String formatted = nf.format(Math.round(SpooferConfig.spoofedBalance));

        // Exact DonutSMP /money format: "You have $ 622,473,524"
        MutableText msg = Text.empty()
            .append(Text.literal("You have ").setStyle(Style.EMPTY.withColor(WHITE_TEXT)))
            .append(Text.literal("$").setStyle(Style.EMPTY.withColor(GREEN_DOLLAR)))
            .append(Text.literal(" " + formatted).setStyle(Style.EMPTY.withColor(WHITE_TEXT)));

        mc.inGameHud.getChatHud().addMessage(msg);
        mc.inGameHud.setOverlayMessage(msg, false);
    }

    private static String pickRealisticOnlineIgn(MinecraftClient mc) {
        if (mc.getNetworkHandler() != null && mc.player != null) {
            String selfName = mc.player.getName().getString();
            List<String> online = new ArrayList<>();
            for (PlayerListEntry entry : mc.getNetworkHandler().getPlayerList()) {
                if (entry.getProfile() != null && entry.getProfile().getName() != null) {
                    String name = entry.getProfile().getName();
                    if (!name.isBlank() && !name.equalsIgnoreCase(selfName)
                        && (SpooferConfig.spoofName == null || !name.equalsIgnoreCase(SpooferConfig.spoofName))) {
                        online.add(name);
                    }
                }
            }
            if (!online.isEmpty()) {
                return online.get(RNG.nextInt(online.size()));
            }
        }
        return FALLBACK_IGNS[RNG.nextInt(FALLBACK_IGNS.length)];
    }
}
