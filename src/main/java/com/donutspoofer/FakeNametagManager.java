
package com.donutspoofer;

import com.donutspoofer.mixin.TextDisplayEntityShadowAccessor;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.Brightness;
import net.minecraft.entity.decoration.DisplayEntity;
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

public class FakeNametagManager {

    private static final TextColor NEON_GREEN =
            TextColor.fromRgb(0x00FF00);

    private static final int SHADOW_GREEN = 0x003F00;

    private static final Map<UUID, TextDisplayEntity> FAKE_DISPLAYS =
            new HashMap<>();

    private static final Map<UUID, Double> LAST_BALANCE =
            new HashMap<>();

    public static void rememberFirstLine(String playerName, String cleanFirstLine) {
    }

    public static void refresh(String targetName) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client == null || client.world == null) return;

        String normTarget = PlayerBalanceTracker.normalize(targetName);

        for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
            if (PlayerBalanceTracker.normalize(
                    player.getName().getString()).equals(normTarget)) {

                removeServerHologramsNear(client, player);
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

        List<Integer> toRemove = new ArrayList<>();

        for (Entity e : client.world.getEntities()) {

            if (e instanceof ArmorStandEntity as) {
                if (isOurEntity(as)) continue;

                Text custom = as.getCustomName();

                if (custom != null &&
                        Formatting.strip(custom.getString()).contains("$") &&
                        isNearTrackedPlayer(client, as)) {

                    toRemove.add(as.getId());
                }

            } else if (e instanceof TextDisplayEntity td) {
                if (isOurEntity(td)) continue;

                Text t = td.getText();

                if (t != null &&
                        Formatting.strip(t.getString()).contains("$") &&
                        isNearTrackedPlayer(client, td)) {

                    toRemove.add(td.getId());
                }
            }
        }

        for (int id : toRemove) {
            client.world.removeEntity(
                    id,
                    Entity.RemovalReason.DISCARDED
            );
        }

        List<UUID> active = new ArrayList<>();

        for (AbstractClientPlayerEntity player : client.world.getPlayers()) {

            String name = player.getName().getString();

            if (!PlayerBalanceTracker.hasBalance(name)) continue;

            if (player.squaredDistanceTo(client.player) > 128.0 * 128.0) {
                continue;
            }

            active.add(player.getUuid());

            double bal = PlayerBalanceTracker.getBalance(name);

            TextDisplayEntity display =
                    FAKE_DISPLAYS.get(player.getUuid());

            Double lastBal = LAST_BALANCE.get(player.getUuid());

            if (display == null ||
                    display.isRemoved() ||
                    lastBal == null ||
                    Math.abs(lastBal - bal) > 0.5) {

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

    private static boolean isOurEntity(Entity e) {
        for (TextDisplayEntity display : FAKE_DISPLAYS.values()) {
            if (display == e) return true;
        }

        return false;
    }

    private static void removeServerHologramsNear(
            MinecraftClient client,
            AbstractClientPlayerEntity player
    ) {
        if (client.world == null) return;

        List<Integer> toRemove = new ArrayList<>();

        for (Entity e : client.world.getEntities()) {

            if (e instanceof ArmorStandEntity as) {
                if (isOurEntity(as)) continue;

                Text custom = as.getCustomName();

                if (custom != null &&
                        Formatting.strip(custom.getString()).contains("$") &&
                        as.squaredDistanceTo(player) <= 16.0) {

                    toRemove.add(as.getId());
                }

            } else if (e instanceof TextDisplayEntity td) {
                if (isOurEntity(td)) continue;

                Text t = td.getText();

                if (t != null &&
                        Formatting.strip(t.getString()).contains("$") &&
                        td.squaredDistanceTo(player) <= 16.0) {

                    toRemove.add(td.getId());
                }
            }
        }

        for (int id : toRemove) {
            client.world.removeEntity(
                    id,
                    Entity.RemovalReason.DISCARDED
            );
        }
    }

    private static boolean isNearTrackedPlayer(
            MinecraftClient client,
            Entity hologram
    ) {
        for (AbstractClientPlayerEntity player : client.world.getPlayers()) {

            if (PlayerBalanceTracker.hasBalance(
                    player.getName().getString())) {

                if (hologram.squaredDistanceTo(player) <= 16.0) {
                    return true;
                }
            }
        }

        return false;
    }

    private static void spawnDisplay(
            MinecraftClient client,
            AbstractClientPlayerEntity player
    ) {
        if (client.world == null) return;

        String rawName = player.getName().getString();

        double bal = PlayerBalanceTracker.getBalance(rawName);

        String displayName =
                PlayerBalanceTracker.getDisplayName(rawName);

        if (displayName == null || displayName.isEmpty()) {
            displayName = rawName;
        }

        // Player name.
        MutableText text = Text.literal(displayName + "\n")
                .setStyle(
                        Style.EMPTY
                                .withColor(Formatting.WHITE)
                                .withBold(false)
                );

        // Neon green dollar sign with custom dark green shadow.
        text.append(
                Text.literal("$ ")
                        .setStyle(
                                Style.EMPTY
                                        .withColor(NEON_GREEN)
                                        .withShadowColor(SHADOW_GREEN)
                                        .withBold(false)
                        )
        );

        // White balance.
        text.append(
                Text.literal(MoneyFormatter.formatScoreboard(bal))
                        .setStyle(
                                Style.EMPTY
                                        .withColor(Formatting.WHITE)
                                        .withBold(false)
                        )
        );

        TextDisplayEntity display = new TextDisplayEntity(
                EntityType.TEXT_DISPLAY,
                client.world
        );

        int id = 1_000_000 +
                Math.abs(player.getUuid().hashCode() % 500_000);

        if (client.world.getEntityById(id) != null) {
            id += 1;
        }

        display.setId(id);

        display.setText(text);

        // Enable Minecraft's native text shadow rendering.
        TextDisplayEntityShadowAccessor accessor =
                (TextDisplayEntityShadowAccessor) (Object) display;

        byte flags = accessor.donutspoofer$getDisplayFlags();

        accessor.donutspoofer$setDisplayFlags(
                (byte) (flags | TextDisplayEntity.SHADOW_FLAG)
        );

        display.setLineWidth(200);
        display.setBillboardMode(BillboardMode.CENTER);
        display.setNoGravity(true);
        display.setSilent(true);
        display.noClip = true;

        // Fullbright.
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

    private static void removeDisplay(
            MinecraftClient client,
            UUID uuid
    ) {
        TextDisplayEntity display = FAKE_DISPLAYS.remove(uuid);

        LAST_BALANCE.remove(uuid);

        if (display != null &&
                client != null &&
                client.world != null) {

            client.world.removeEntity(
                    display.getId(),
                    Entity.RemovalReason.DISCARDED
            );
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
