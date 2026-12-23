package com.donutspoofer;

import com.donutspoofer.mixin.TextDisplayEntityShadowAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.DisplayEntity.BillboardMode;
import net.minecraft.entity.decoration.DisplayEntity.TextDisplayEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class FakeNametagManager {
    private static final TextColor NEON_GREEN = TextColor.fromRgb(65280);
    private static final Map<UUID, TextDisplayEntity> FAKE_DISPLAYS = new HashMap<>();
    private static final Map<UUID, Double> LAST_BALANCE = new HashMap<>();
    private static final Set<Integer> OUR_IDS = new HashSet<>();

    public static void rememberFirstLine(String playerName, String cleanFirstLine) {
    }

    private static boolean isTracked(PlayerEntity player) {
        if (player == null) return false;
        return PlayerBalanceTracker.isKnown(player) || FAKE_DISPLAYS.containsKey(player.getUuid());
    }

    public static void refresh(String targetName) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.world == null) return;

        String normTarget = PlayerBalanceTracker.keyOf(targetName);
        for (PlayerEntity player : client.world.getPlayers()) {
            String profileNorm = PlayerBalanceTracker.keyOf(player.getName().getString());
            String displayNorm = PlayerBalanceTracker.keyOf(player.getDisplayName().getString());
            if (!profileNorm.equals(normTarget) && !displayNorm.equals(normTarget)) continue;

            removeServerHologramsNear(client, player);
            TextDisplayEntity existing = FAKE_DISPLAYS.get(player.getUuid());
            if (existing == null || existing.isRemoved()
                    || client.world.getEntityById(existing.getId()) == null) {
                removeDisplay(client, player.getUuid());
                spawnDisplay(client, player);
            } else {
                updateDisplay(client, player, existing);
            }
            return;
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
                if (custom != null && Formatting.strip(custom.getString()).contains("$")
                        && isNearTrackedPlayer(client, as)) {
                    toRemove.add(as.getId());
                }
                continue;
            }
            if (!(e instanceof TextDisplayEntity td)) continue;
            if (isOurEntity(td)) continue;
            Text t = td.getText();
            if (t == null) continue;
            if (!Formatting.strip(t.getString()).contains("$")) continue;
            if (!isNearTrackedPlayer(client, td)) continue;
            toRemove.add(td.getId());
        }
        for (int id : toRemove) {
            client.world.removeEntity(id, Entity.RemovalReason.DISCARDED);
        }

        List<UUID> active = new ArrayList<>();
        for (PlayerEntity player : client.world.getPlayers()) {
            if (!isTracked(player)) continue;
            if (player.distanceTo(client.player) > 16384.0) continue;
            active.add(player.getUuid());

            TextDisplayEntity display = FAKE_DISPLAYS.get(player.getUuid());
            boolean missing = display == null
                    || display.isRemoved()
                    || client.world.getEntityById(display.getId()) == null;

            if (missing) {
                removeDisplay(client, player.getUuid());
                spawnDisplay(client, player);
                continue;
            }
            updateDisplay(client, player, display);
        }

        for (UUID uuid : new ArrayList<>(FAKE_DISPLAYS.keySet())) {
            if (active.contains(uuid)) continue;
            removeDisplay(client, uuid);
        }
    }

    private static boolean isOurEntity(Entity e) {
        if (e == null) return false;
        if (OUR_IDS.contains(e.getId())) return true;
        for (TextDisplayEntity display : FAKE_DISPLAYS.values()) {
            if (display == e) return true;
        }
        return false;
    }

    private static void removeServerHologramsNear(MinecraftClient client, PlayerEntity player) {
        if (client.world == null) return;

        List<Integer> toRemove = new ArrayList<>();
        for (Entity e : client.world.getEntities()) {
            if (e instanceof ArmorStandEntity as) {
                if (isOurEntity(as)) continue;
                Text custom = as.getCustomName();
                if (custom != null && Formatting.strip(custom.getString()).contains("$")
                        && as.distanceTo(player) <= 16.0) {
                    toRemove.add(as.getId());
                }
                continue;
            }
            if (!(e instanceof TextDisplayEntity td)) continue;
            if (isOurEntity(td)) continue;
            Text t = td.getText();
            if (t == null) continue;
            if (!Formatting.strip(t.getString()).contains("$")) continue;
            if (td.distanceTo(player) > 16.0) continue;
            toRemove.add(td.getId());
        }
        for (int id : toRemove) {
            client.world.removeEntity(id, Entity.RemovalReason.DISCARDED);
        }
    }

    private static boolean isNearTrackedPlayer(MinecraftClient client, Entity hologram) {
        for (PlayerEntity player : client.world.getPlayers()) {
            if (!isTracked(player)) continue;
            if (hologram.distanceTo(player) > 16.0) continue;
            return true;
        }
        return false;
    }

    private static MutableText buildText(PlayerEntity player) {
        double bal = PlayerBalanceTracker.getBalance(player);
        String displayName = PlayerBalanceTracker.getDisplayName(player);
        if (displayName == null || displayName.isEmpty()) {
            displayName = player.getName().getString();
        }

        MutableText text = Text.literal(displayName + "\n")
                .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false));
        text.append(Text.literal("$ ")
                .setStyle(Style.EMPTY.withColor(NEON_GREEN).withShadowColor(-16761088).withBold(false)));
        text.append(Text.literal(MoneyFormatter.formatScoreboard(bal))
                .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));
        return text;
    }

    private static void updateDisplay(MinecraftClient client, PlayerEntity player, TextDisplayEntity display) {
        display.setText(buildText(player));
        display.setPosition(player.getX(),
                player.getY() + player.getStandingEyeHeight() + 0.3,
                player.getZ());
        LAST_BALANCE.put(player.getUuid(), PlayerBalanceTracker.getBalance(player));
    }

    private static void spawnDisplay(MinecraftClient client, PlayerEntity player) {
        if (client.world == null) return;

        TextDisplayEntity display = new TextDisplayEntity(EntityType.TEXT_DISPLAY, client.world);
        int id = 1_000_000_000 + Math.abs(player.getUuid().hashCode() % 500_000_000);
        while (client.world.getEntityById(id) != null) id++;
        display.setId(id);
        display.setText(buildText(player));

        TextDisplayEntityShadowAccessor accessor = (TextDisplayEntityShadowAccessor) display;
        byte flags = accessor.donutspoofer$getDisplayFlags();
        accessor.donutspoofer$setDisplayFlags((byte) (flags | 1 | 4));

        display.setBillboardMode(BillboardMode.CENTER);
        display.setBackground(15 << 4 | 15 << 20);
        display.setPosition(player.getX(),
                player.getY() + player.getStandingEyeHeight() + 0.3,
                player.getZ());
        client.world.spawnEntity(display);

        FAKE_DISPLAYS.put(player.getUuid(), display);
        LAST_BALANCE.put(player.getUuid(), PlayerBalanceTracker.getBalance(player));
        OUR_IDS.add(id);
    }

    private static void removeDisplay(MinecraftClient client, UUID uuid) {
        TextDisplayEntity display = FAKE_DISPLAYS.remove(uuid);
        LAST_BALANCE.remove(uuid);
        if (display != null) {
            OUR_IDS.remove(display.getId());
            if (client != null && client.world != null) {
                client.world.removeEntity(display.getId(), Entity.RemovalReason.DISCARDED);
            }
        }
    }

    public static void cleanupAll(MinecraftClient client) {
        if (client == null || client.world == null) {
            FAKE_DISPLAYS.clear();
            LAST_BALANCE.clear();
            OUR_IDS.clear();
            return;
        }
        for (UUID uuid : new ArrayList<>(FAKE_DISPLAYS.keySet())) {
            removeDisplay(client, uuid);
        }
        OUR_IDS.clear();
    }
}
