package com.donutspoofer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.InputUtil;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class FakePayManager {
    private FakePayManager() {}

    private static final Random RNG = new Random();
    private static final TextColor DONUT_GREEN = TextColor.fromRgb(0x00FF00);

    private static final String[] FALLBACK_IGNS = {
        ".moneyRL2808", "xVortexPvP", "KairoMC_", "NotZayden", "qLukas",
        "sxnny", "zKryo", "DripzMC", "vNolan", "Trixzy_",
        "hxnter", "MiloPvP", "Braxton_", "JadenMC", "yoshi2k"
    };

    private static final Set<String> RECENT_SENDERS = new HashSet<>();
    private static boolean payKeyWasDown = false;
    private static boolean isInjectingFakeMessage = false;

    public static boolean isInjectingFakeMessage() {
        return isInjectingFakeMessage;
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) {
            payKeyWasDown = true;
            return;
        }

        if (SpooferConfig.fakePay && SpooferConfig.fakePayKey > 0) {
            boolean isDown = InputUtil.isKeyPressed(mc.getWindow(), SpooferConfig.fakePayKey);
            if (isDown && !payKeyWasDown) {
                triggerFakePay();
            }
            payKeyWasDown = isDown;
        } else {
            payKeyWasDown = false;
        }
    }

    public static void triggerFakePay() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        int millions = (RNG.nextInt(20) + 1) * 10;
        double amount = millions * 1_000_000.0;

        String sender = pickUniqueRandomOnlineIgn(mc);

        if (SpooferConfig.enabled) {
            SpooferConfig.spoofedBalance += amount;
            ConfigManager.save();
        }

        MutableText msg = Text.empty()
            .append(Text.literal(sender + " paid you ").formatted(Formatting.WHITE))
            .append(Text.literal("$").setStyle(Style.EMPTY.withColor(DONUT_GREEN).withBold(false)))
            .append(Text.literal(" " + millions + "M").formatted(Formatting.WHITE));

        isInjectingFakeMessage = true;
        try {
            mc.inGameHud.getChatHud().addMessage(msg);
            mc.inGameHud.setOverlayMessage(msg, false);
            mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1f);
        } finally {
            isInjectingFakeMessage = false;
        }
    }

    private static String pickUniqueRandomOnlineIgn(MinecraftClient mc) {
        List<String> pool = new ArrayList<>();

        if (mc.getNetworkHandler() != null && mc.player != null) {
            String selfName = mc.player.getName().getString();

            Collection<PlayerListEntry> rawList = mc.getNetworkHandler().getPlayerList();
            List<PlayerListEntry> entries = new ArrayList<>(rawList);

            int start;
            if (entries.size() > 5000) {
                start = 5000;
            } else {
                start = entries.size() / 2;
            }

            for (int i = start; i < entries.size(); i++) {
                PlayerListEntry entry = entries.get(i);
                if (entry.getProfile() != null && entry.getProfile().name() != null) {
                    String name = entry.getProfile().name();
                    if (!name.isBlank()
                            && !name.equalsIgnoreCase(selfName)
                            && (SpooferConfig.spoofName == null
                                || !name.equalsIgnoreCase(SpooferConfig.spoofName))) {
                        pool.add(name);
                    }
                }
            }
        }

        if (pool.isEmpty()) {
            Collections.addAll(pool, FALLBACK_IGNS);
        }

        List<String> fresh = new ArrayList<>();
        for (String name : pool) {
            if (!RECENT_SENDERS.contains(name)) {
                fresh.add(name);
            }
        }
        if (fresh.isEmpty()) {
            RECENT_SENDERS.clear();
            fresh.addAll(pool);
        }

        String chosen = fresh.get(RNG.nextInt(fresh.size()));
        RECENT_SENDERS.add(chosen);
        return chosen;
    }
}
