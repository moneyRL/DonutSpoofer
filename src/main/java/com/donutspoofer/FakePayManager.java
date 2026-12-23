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
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public final class FakePayManager {
    private FakePayManager() {}

    private static final Random RNG = new Random();
    private static final TextColor DONUT_GREEN = TextColor.fromRgb(0x00FF00);

    private static final String[] FALLBACK_NAMES = {
            "Steve", "Alex", "Miner42", "Crafty", "Pixel", "Blocky", "NoobSlayer",
            "DiamondDan", "IronMike", "GoldGoblin", "RedstoneRay", "EnderEvan",
            "CreeperCarl", "ZombieZack", "SkeletonSam", "BlazeBrad", "GhastGary",
            "PiglinPete", "VillagerVic", "WardenWes", "ShulkerShane", "TotemTom",
            "BeaconBen", "AnvilAndy", "EnchantEli", "BrewingBob", "FishingFinn"
    };

    private static final Set<String> EXCLUDED_KEYS = new HashSet<>();
    private static final Set<String> USED_SENDERS = new HashSet<>();

    static {
        String[] excluded = {
            "Munkerlich", "showered", "BobIsFound", "Napooo_", "CaptainMoose35",
            "3ted", "Acash007", "AidenAnden", "AmIFocused", "AranSP", "Artjomsensai", "Asoxcpvp",
            "Austtin", "Bambus_xx", "Blurpsaur22", "Brutel_", "ClassicBBQ", "CycloneLwk", "DABsHere",
            "DanIsNotThatCool", "DeathHeaven_", "Dovid999", "Dranko0", "DziuMan", "EmeryXD", "Eric23141",
            "Farex_x", "Fire_Azure", "Firethobias", "FishyYT24", "FlewBTW", "Geisterstriker", "GhostPulse_",
            "Globor", "Golbary", "Gopablox", "Hagarry", "HereIsYou", "IVN22", "ImJenC", "ImZeptic",
            "InvestInBleach", "Itachi66R", "ItsNateTK", "Itz06_", "JeremyMG84", "Jxhn4221", "Kaddence",
            "KlingMC_Taxman", "Lizard_123", "LavaBoiOllie", "Lehmasten", "_Dom_M", "DrewBTW", "Gaara",
            "SkyNut", "_SkyNut_", "ale4xe", "azna5qixl", "b487754", "bloodled", "budzmc", "cr0pet0r",
            "cwnble", "drvetlenut", "ella_1_1", "epoiw", "far1x", "gildeds_", "goblinmin", "hmso",
            "hristothecapy2", "iam_eli1as", "ibfel", "ikow_", "iraqiunc", "itzb4tman", "jellysissy",
            "kazm_k", "kyyross", "67vines",
            "Baldrex", "_DrewBTW_", "el_brio2", ".moneyRL2808", "moneyRL2808", "_Gaara_",
            "HiLife99", "jerx1", "Flevv", "azna3qixl", "hohej6", "Dwomix",
            "AlpBey3503", "BaldMunchkin", "forgetsly", "ItzAdamito", "Arzexcpvp", "Gramzyxzc"
        };
        for (String s : excluded) EXCLUDED_KEYS.add(keyOf(s));
    }

    private static String keyOf(String name) {
        if (name == null) return "";
        String s = name.toLowerCase(Locale.ROOT).trim();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) sb.append(c);
        }
        return sb.toString();
    }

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
        String selfName = mc.player != null ? mc.player.getName().getString() : "";
        String spoofName = SpooferConfig.spoofName != null ? SpooferConfig.spoofName : "";
        String selfKey = keyOf(selfName);
        String spoofKey = keyOf(spoofName);

        List<String> pool = new ArrayList<>();

        if (mc.getNetworkHandler() != null && mc.player != null) {
            Collection<PlayerListEntry> rawList = mc.getNetworkHandler().getPlayerList();
            List<PlayerListEntry> entries = new ArrayList<>(rawList);

            int start = entries.size() > 5000 ? 5000 : entries.size() / 2;

            collectPool(entries, start, entries.size(), selfKey, spoofKey, pool);

            if (pool.isEmpty()) {
                collectPool(entries, 0, entries.size(), selfKey, spoofKey, pool);
            }
        }

        if (pool.isEmpty()) {
            for (String name : FALLBACK_NAMES) {
                String key = keyOf(name);
                if (key.equals(selfKey) || key.equals(spoofKey)) continue;
                if (EXCLUDED_KEYS.contains(key)) continue;
                if (USED_SENDERS.contains(key)) continue;
                pool.add(name);
            }
        }

        if (pool.isEmpty()) {
            String generated = generateRandomIgn(selfKey, spoofKey);
            USED_SENDERS.add(keyOf(generated));
            return generated;
        }

        String chosen = pool.get(RNG.nextInt(pool.size()));
        USED_SENDERS.add(keyOf(chosen));
        return chosen;
    }

    private static void collectPool(List<PlayerListEntry> entries, int start, int end,
                                    String selfKey, String spoofKey, List<String> pool) {
        for (int i = start; i < end; i++) {
            PlayerListEntry entry = entries.get(i);
            if (entry.getProfile() == null || entry.getProfile().name() == null) continue;

            String name = entry.getProfile().name();
            if (name.isBlank()) continue;

            String key = keyOf(name);
            if (key.equals(selfKey) || key.equals(spoofKey)) continue;
            if (EXCLUDED_KEYS.contains(key)) continue;
            if (USED_SENDERS.contains(key)) continue;

            pool.add(name);
        }
    }

    private static String generateRandomIgn(String selfKey, String spoofKey) {
        String consonants = "bcdfghjklmnpqrstvwxyz";
        String vowels = "aeiou";

        for (int attempt = 0; attempt < 200; attempt++) {
            int len = 6 + RNG.nextInt(5);
            StringBuilder sb = new StringBuilder();

            for (int i = 0; i < len; i++) {
                String src = (i % 2 == 0) ? consonants : vowels;
                sb.append(src.charAt(RNG.nextInt(src.length())));
            }

            String name = sb.toString();
            String key = keyOf(name);

            if (key.equals(selfKey) || key.equals(spoofKey)) continue;
            if (EXCLUDED_KEYS.contains(key)) continue;
            if (USED_SENDERS.contains(key)) continue;

            return name;
        }

        return "Steve";
    }
}
