package com.donutspoofer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.scoreboard.ReadableScoreboardScore;
import net.minecraft.scoreboard.ScoreAccess;
import net.minecraft.scoreboard.ScoreHolder;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.number.FixedNumberFormat;
import net.minecraft.scoreboard.number.NumberFormat;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BelowNameScoreboardHelper {
    private static final TextColor NEON_GREEN = TextColor.fromRgb(0x00FF00);
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("([0-9]+(?:\\.[0-9]+)?[kKmMbBtT]?)");

    // Stores how much fake money we have added to each player
    private static final Map<String, Double> FAKE_OFFSETS = new HashMap<>();

    public static void addFakePayment(String targetName, double amount) {
        String exact = PlayerBalanceTracker.getExactName(targetName);
        String key = PlayerBalanceTracker.normalize(exact);
        FAKE_OFFSETS.put(key, FAKE_OFFSETS.getOrDefault(key, 0.0) + amount);
        applySpoofedBalance(exact);
    }

    public static void applySpoofedBalance(String targetName) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.world == null) return;

        Scoreboard scoreboard = client.world.getScoreboard();
        ScoreboardObjective objective = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.BELOW_NAME);
        if (objective == null) return;

        String exact = PlayerBalanceTracker.getExactName(targetName);
        String key = PlayerBalanceTracker.normalize(exact);
        double offset = FAKE_OFFSETS.getOrDefault(key, 0.0);
        if (offset == 0.0) return;

        ScoreHolder holder = ScoreHolder.fromName(exact);
        ReadableScoreboardScore existing = scoreboard.getScore(holder, objective);
        double base = parseCurrentBalance(existing, objective);
        double newBalance = base + offset;

        ScoreAccess access = scoreboard.getOrCreateScore(holder, objective);
        access.setNumberFormat(new FixedNumberFormat(buildMoneyText(newBalance)));
    }

    public static void onServerScoreUpdate(String holderName, String objectiveName, int scoreValue, Optional<NumberFormat> serverFormat) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.world == null) return;

        Scoreboard scoreboard = client.world.getScoreboard();
        ScoreboardObjective belowName = scoreboard.getObjectiveForSlot(ScoreboardDisplaySlot.BELOW_NAME);
        if (belowName == null || !belowName.getName().equals(objectiveName)) return;

        String key = PlayerBalanceTracker.normalize(holderName);
        double offset = FAKE_OFFSETS.getOrDefault(key, 0.0);
        if (offset == 0.0) return;

        double serverBalance = parseServerBalance(serverFormat, scoreValue, belowName);
        double newBalance = serverBalance + offset;

        ScoreHolder holder = ScoreHolder.fromName(holderName);
        ScoreAccess access = scoreboard.getOrCreateScore(holder, belowName);
        access.setNumberFormat(new FixedNumberFormat(buildMoneyText(newBalance)));
    }

    private static double parseCurrentBalance(ReadableScoreboardScore score, ScoreboardObjective objective) {
        if (score == null) return 0.0;
        Text formatted = score.getFormattedScore(objective.getNumberFormatOr(StyledNumberFormat.EMPTY));
        return parseTextAmount(formatted);
    }

    private static double parseServerBalance(Optional<NumberFormat> serverFormat, int scoreValue, ScoreboardObjective objective) {
        NumberFormat format = serverFormat.orElseGet(() -> objective.getNumberFormatOr(StyledNumberFormat.EMPTY));
        Text formatted = format.format(scoreValue);
        return parseTextAmount(formatted);
    }

    private static double parseTextAmount(Text text) {
        if (text == null) return 0.0;
        String plain = Formatting.strip(text.getString());
        Matcher matcher = AMOUNT_PATTERN.matcher(plain);
        if (matcher.find()) {
            double parsed = MoneyFormatter.parseInput(matcher.group(1));
            if (parsed >= 0) return parsed;
        }
        return 0.0;
    }

    public static Text buildMoneyText(double balance) {
        MutableText result = Text.empty();
        result.append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)));
        result.append(Text.literal(MoneyFormatter.formatScoreboard(balance))
                .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));
        return result;
    }
}
