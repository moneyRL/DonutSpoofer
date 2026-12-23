package com.donutspoofer;

import com.donutspoofer.mixin.TextDisplayEntityShadowAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.Brightness;
import net.minecraft.entity.decoration.DisplayEntity.BillboardMode;
import net.minecraft.entity.decoration.DisplayEntity.TextDisplayEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FakeNametagManager {

    private static final TextColor NEON_GREEN = TextColor.fromRgb(0x00FF00);
    private static final int SHADOW_GREEN = 0xFF003F00;

    private static final Pattern BALANCE_REGEX = Pattern.compile("^\\s*([0-9.,]+\\s*[KMBTkmbt]?)");

    private static final Map<UUID, TextDisplayEntity> FAKE_DISPLAYS = new HashMap<>();
    private static final Map<UUID, Double> LAST_BALANCE = new HashMap<>();

    public static void rememberFirstLine(String playerName, String cleanFirstLine) {
    }

    public static void captureServerBalance(String targetName) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.world == null) return;

        String normTarget = PlayerBalanceTracker.normalize(targetName);
        for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
            if (PlayerBalanceTracker.normalize(player.getName().getString()).equals(normTarget)) {
                scanHologramsNear(client, player, false);
                return;
            }
        }
    }

    public static void refresh(String targetName) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.world == null) return;

        String normTarget = PlayerBalanceTracker.normalize(targetName);
        for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
            if (PlayerBalanceTracker.normalize(player.getName().getString()).equals(normTarget)) {
                scanHologramsNear(client, player, true);
                removeDisplay(client, player.getUuid());
                spawnDisplay(client, player);
                return;
            }
        }
    }

    public static void tick(MinecraftClient client) {
        if (client == null || client.world == null || client.player == null) {
            cleanupAll(client);
            return;
        }
        if (!SpooferConfig.enabled) {
            cleanupAll(client);
            return;
        }

        List<UUID> active = new ArrayList<>();
        for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
            String name = player.getName().getString();
            if (player.squaredDistanceTo(client.player) > 128.0 * 128.0) continue;

            if (PlayerBalanceTracker.hasBalance(name)) {
                scanHologramsNear(client, player, true);
            }

            if (!PlayerBalanceTracker.hasBalance(name)) continue;

            active.add(player.getUuid());
            double bal = PlayerBalanceTracker.getBalance(name);
            TextDisplayEntity display = FAKE_DISPLAYS.get(player.getUuid());
            Double lastBal = LAST_BALANCE.get(player.getUuid());

            if (display == null || display.isRemoved() || lastBal == null || Math.abs(lastBal - bal) > 0.5) {
                removeDisplay(client, player.getUuid());
                spawnDisplay(client, player);
            } else {
                display.setPosition(
                        player.getX(),
                        player.getY() + player.getHeight() + 0.3,
                        player.getZ()
                );
            }
        }

        for (UUID uuid : new ArrayList<>(FAKE_DISPLAYS.keySet())) {
            if (!active.contains(uuid)) {
                removeDisplay(client, uuid);
            }
        }
    }

    private static void scanHologramsNear(MinecraftClient client, AbstractClientPlayerEntity player, boolean hide) {
        if (client.world == null) return;
        String rawName = player.getName().getString();

        for (Entity e : client.world.getEntities()) {
            if (isOurEntity(e)) continue;
            if (e.squaredDistanceTo(player) > 16.0) continue;

            Text text = getHologramText(e);
            if (text == null) continue;

            String plain = Formatting.strip(text.getString()).trim();
            if (!plain.contains("$")) continue;
            if (!plain.toLowerCase().contains(rawName.toLowerCase())) continue;

            double parsed = extractBalance(text);
            if (parsed >= 0) {
                PlayerBalanceTracker.setServerBalance(rawName, parsed);
            }

            if (hide) {
                hideHologram(e);
            }
        }
    }

    private static Text getHologramText(Entity e) {
        if (e instanceof ArmorStandEntity as) {
            return as.getCustomName();
        } else if (e instanceof TextDisplayEntity td) {
            return td.getText();
        }
        return null;
    }

    private static void hideHologram(Entity e) {
        if (e instanceof ArmorStandEntity as) {
            as.setCustomName(Text.empty());
            as.setCustomNameVisible(false);
        } else if (e instanceof TextDisplayEntity td) {
            td.setText(Text.empty());
        }
    }

    private static double extractBalance(Text text) {
        if (text == null) return -1;
        String plain = Formatting.strip(text.getString());
        int dollarIdx = plain.indexOf('$');
        if (dollarIdx < 0) return -1;
        String after = plain.substring(dollarIdx + 1);
        Matcher m = BALANCE_REGEX.matcher(after);
        if (m.find()) {
            return MoneyFormatter.parseInput(m.group(1));
        }
        return -1;
    }

    private static boolean isOurEntity(Entity e) {
        for (TextDisplayEntity display : FAKE_DISPLAYS.values()) {
            if (display == e) return true;
        }
        return false;
    }

    private static void spawnDisplay(MinecraftClient client, AbstractClientPlayerEntity player) {
        if (client.world == null) return;
        String rawName = player.getName().getString();
        double bal = PlayerBalanceTracker.getBalance(rawName);
        String displayName = PlayerBalanceTracker.getDisplayName(rawName);
        if (displayName == null || displayName.isEmpty()) displayName = rawName;

        MutableText text = Text.literal(displayName + "\n")
                .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false));

        text.append(
                Text.literal("$ ")
                        .setStyle(
                                Style.EMPTY
                                        .withColor(NEON_GREEN)
                                        .withShadowColor(SHADOW_GREEN)
                                        .withBold(false)
                        )
        );

        text.append(
                Text.literal(MoneyFormatter.formatScoreboard(bal))
                        .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false))
        );

        TextDisplayEntity display = new TextDisplayEntity(EntityType.TEXT_DISPLAY, client.world);
        int id = 1_000_000 + Math.abs(player.getUuid().hashCode() % 500_000);
        if (client.world.getEntityById(id) != null) id += 1;
        display.setId(id);

        display.setText(text);

        TextDisplayEntityShadowAccessor accessor = (TextDisplayEntityShadowAccessor) (Object) display;
        byte flags = accessor.donutspoofer$getDisplayFlags();
        accessor.donutspoofer$setDisplayFlags((byte) (flags | 0x01 | 0x04));

        display.setLineWidth(200);
        display.setBillboardMode(BillboardMode.CENTER);
        display.setNoGravity(true);
        display.setSilent(true);
        display.noClip = true;
        display.setBrightness(new Brightness(15, 15));

        display.setPosition(
                player.getX(),
                player.getY() + player.getHeight() + 0.3,
                player.getZ()
        );

        client.world.addEntity(display);
        FAKE_DISPLAYS.put(player.getUuid(), display);
        LAST_BALANCE.put(player.getUuid(), bal);
    }

    private static void removeDisplay(MinecraftClient client, UUID uuid) {
        TextDisplayEntity display = FAKE_DISPLAYS.remove(uuid);
        LAST_BALANCE.remove(uuid);
        if (display != null && client != null && client.world != null) {
            client.world.removeEntity(display.getId(), Entity.RemovalReason.DISCARDED);
        }
    }

    public static void cleanupAll(MinecraftClient client) {
        if (client == null || client.world == null) {
            FAKE_DISPLAYS.clear();
            LAST_BALANCE.clear();
            return;
        }
        for (UUID uuid : new ArrayList<>(FAKE_DISPLAYS.keySet())) {
            removeDisplay(client, uuid);
        }
    }
}
