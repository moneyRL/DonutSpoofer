package com.donutspoofer;

import com.donutspoofer.mixin.ArmorStandEntityAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.DisplayEntity;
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
    private static final TextColor NEON_GREEN = TextColor.fromRgb(0x00FF00);
    private static final Map<UUID, ArmorStandEntity> FAKE_STANDS = new HashMap<>();
    private static final Map<UUID, Double> LAST_BALANCE = new HashMap<>();

    public static void rememberFirstLine(String playerName, String cleanFirstLine) {
    }

    public static void refresh(String targetName) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.world == null) return;

        String normTarget = PlayerBalanceTracker.normalize(targetName);
        for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
            if (PlayerBalanceTracker.normalize(player.getName().getString()).equals(normTarget)) {
                removeServerHologramsNear(client, player);
                removeStand(client, player.getUuid());
                spawnStand(client, player);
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

        // Remove server-spawned $ 0 / $ 127M holograms near tracked players
        List<Integer> toRemove = new ArrayList<>();
        for (Entity e : client.world.getEntities()) {
            if (e instanceof ArmorStandEntity as) {
                if (FAKE_STANDS.containsValue(as)) continue;
                Text custom = as.getCustomName();
                if (custom != null && Formatting.strip(custom.getString()).contains("$") && isNearTrackedPlayer(client, as)) {
                    toRemove.add(as.getId());
                }
            } else if (e instanceof DisplayEntity.TextDisplayEntity td) {
                Text t = td.getText();
                if (t != null && Formatting.strip(t.getString()).contains("$") && isNearTrackedPlayer(client, td)) {
                    toRemove.add(td.getId());
                }
            }
        }
        for (int id : toRemove) {
            client.world.removeEntity(id, Entity.RemovalReason.DISCARDED);
        }

        // Maintain our own client-side ArmorStand above each tracked player
        List<UUID> active = new ArrayList<>();
        for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
            String name = player.getName().getString();
            if (!PlayerBalanceTracker.hasBalance(name)) continue;
            if (player.squaredDistanceTo(client.player) > 128.0 * 128.0) continue;

            active.add(player.getUuid());
            double bal = PlayerBalanceTracker.getBalance(name);
            ArmorStandEntity stand = FAKE_STANDS.get(player.getUuid());
            Double lastBal = LAST_BALANCE.get(player.getUuid());

            if (stand == null || stand.isRemoved() || lastBal == null || Math.abs(lastBal - bal) > 0.5) {
                removeStand(client, player.getUuid());
                spawnStand(client, player);
            } else {
                stand.setPosition(player.getX(), player.getY() + player.getHeight(), player.getZ());
            }
        }

        for (UUID uuid : new ArrayList<>(FAKE_STANDS.keySet())) {
            if (!active.contains(uuid)) {
                removeStand(client, uuid);
            }
        }
    }

    private static void removeServerHologramsNear(MinecraftClient client, AbstractClientPlayerEntity player) {
        if (client.world == null) return;
        List<Integer> toRemove = new ArrayList<>();
        for (Entity e : client.world.getEntities()) {
            if (e instanceof ArmorStandEntity as) {
                if (FAKE_STANDS.containsValue(as)) continue;
                Text custom = as.getCustomName();
                if (custom != null && Formatting.strip(custom.getString()).contains("$") && as.squaredDistanceTo(player) <= 16.0) {
                    toRemove.add(as.getId());
                }
            } else if (e instanceof DisplayEntity.TextDisplayEntity td) {
                Text t = td.getText();
                if (t != null && Formatting.strip(t.getString()).contains("$") && td.squaredDistanceTo(player) <= 16.0) {
                    toRemove.add(td.getId());
                }
            }
        }
        for (int id : toRemove) {
            client.world.removeEntity(id, Entity.RemovalReason.DISCARDED);
        }
    }

    private static boolean isNearTrackedPlayer(MinecraftClient client, Entity hologram) {
        for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
            if (PlayerBalanceTracker.hasBalance(player.getName().getString())) {
                if (hologram.squaredDistanceTo(player) <= 16.0) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void spawnStand(MinecraftClient client, AbstractClientPlayerEntity player) {
        if (client.world == null) return;
        String rawName = player.getName().getString();
        double bal = PlayerBalanceTracker.getBalance(rawName);
        String displayName = PlayerBalanceTracker.getDisplayName(rawName);
        if (displayName == null || displayName.isEmpty()) displayName = rawName;

        // Both lines: Name on line 1, "$ 5B" on line 2
        MutableText text = Text.literal(displayName + "\n")
                .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false));
        text.append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)));
        text.append(Text.literal(MoneyFormatter.formatScoreboard(bal))
                .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));

        ArmorStandEntity stand = new ArmorStandEntity(EntityType.ARMOR_STAND, client.world);
        int id = 1_000_000 + Math.abs(player.getUuid().hashCode() % 500_000);
        if (client.world.getEntityById(id) != null) id += 1;
        stand.setId(id);

        // Marker -> height 0.0, so nametag is at Y + 0.5 (exact vanilla spot when placed at head height)
        ((ArmorStandEntityAccessor) stand).invokeSetMarker(true);

        stand.setInvisible(true);
        stand.setNoGravity(true);
        stand.setSilent(true);
        stand.setCustomNameVisible(true);
        stand.setCustomName(text);
        stand.noClip = true;
        stand.setPosition(player.getX(), player.getY() + player.getHeight(), player.getZ());

        client.world.addEntity(stand);
        FAKE_STANDS.put(player.getUuid(), stand);
        LAST_BALANCE.put(player.getUuid(), bal);
    }

    private static void removeStand(MinecraftClient client, UUID uuid) {
        ArmorStandEntity stand = FAKE_STANDS.remove(uuid);
        LAST_BALANCE.remove(uuid);
        if (stand != null && client != null && client.world != null) {
            client.world.removeEntity(stand.getId(), Entity.RemovalReason.DISCARDED);
        }
    }

    public static void cleanupAll(MinecraftClient client) {
        if (client == null || client.world == null) {
            FAKE_STANDS.clear();
            LAST_BALANCE.clear();
            return;
        }
        for (UUID uuid : new ArrayList<>(FAKE_STANDS.keySet())) {
            removeStand(client, uuid);
        }
    }
}
