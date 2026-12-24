package com.donutspoofer;

import com.donutspoofer.mixin.TextDisplayEntityShadowAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class FakeNametagManager {
    private static final TextColor NEON_GREEN = TextColor.fromRgb(65280);
    private static final int SHADOW_GREEN = -16761088;
    private static final Map<UUID, TextDisplayEntity> FAKE_DISPLAYS = new HashMap<>();
    private static final Map<UUID, Double> LAST_BALANCE = new HashMap<>();
    private static final Set<Entity> HIDDEN_HOLOGRAMS = new HashSet<>();

    public static void rememberFirstLine(String playerName, String cleanFirstLine) {}

    public static void refresh(String targetName) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.world == null) return;
        String normTarget = PlayerBalanceTracker.normalize(targetName);
        for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
            if (PlayerBalanceTracker.normalize(player.getName().getString()).equals(normTarget)) {
                hideServerHologramsNear(client, player);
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

        List<Entity> toHide = new ArrayList<>();

        for (Entity e : client.world.getEntities()) {
            if (e instanceof ArmorStandEntity as) {
                if (!isOurEntity(as)) {
                    Text custom = as.getCustomName();
                    if (custom != null && Formatting.strip(custom.getString()).contains("$")
                            && isNearTrackedPlayer(client, as)) {
                        toHide.add(as);
                    }
                }
            } else if (e instanceof TextDisplayEntity td) {
                if (!isOurEntity(td)) {
                    Text t = td.getText();
                    if (t != null && Formatting.strip(t.getString()).contains("$")
                            && isNearTrackedPlayer(client, td)) {
                        toHide.add(td);
                    }
                }
            }
        }

        for (Entity e : toHide) {
            hideEntity(client, e);
        }

        List<UUID> active = new ArrayList<>();
        for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
            String name = player.getName().getString();
            boolean tracked = PlayerBalanceTracker.hasBalance(name)
                    || PlayerBalanceTracker.hasBalance(player)
                    || FAKE_DISPLAYS.containsKey(player.getUuid());
            if (!tracked) continue;
            if (player.squaredDistanceTo(client.player) > 16384.0) continue;

            active.add(player.getUuid());

            TextDisplayEntity display = FAKE_DISPLAYS.get(player.getUuid());
            if (display == null || display.isRemoved() || client.world.getEntityById(display.getId()) == null) {
                removeDisplay(client, player.getUuid());
                spawnDisplay(client, player);
                continue;
            }

            display.setText(buildText(player));
            display.setPosition(player.getX(), player.getY() + (double) player.getHeight() + 0.3, player.getZ());
            LAST_BALANCE.put(player.getUuid(), PlayerBalanceTracker.getBalance(player));
        }

        for (UUID uuid : new ArrayList<>(FAKE_DISPLAYS.keySet())) {
            if (!active.contains(uuid)) removeDisplay(client, uuid);
        }
    }

    private static void hideEntity(MinecraftClient client, Entity e) {
        if (e == null || e.isRemoved()) return;
        if (isOurEntity(e)) return;
        if (!HIDDEN_HOLOGRAMS.add(e)) return;
        if (client != null && client.world != null) {
            client.world.removeEntity(e.getId(), RemovalReason.DISCARDED);
        }
    }

    private static void restoreHiddenHolograms(MinecraftClient client) {
        if (client != null && client.world != null) {
            for (Entity e : new ArrayList<>(HIDDEN_HOLOGRAMS)) {
                if (e == null) continue;
                try {
                    e.setRemoved(null);
                } catch (Exception ignored) {
                }
                if (client.world.getEntityById(e.getId()) == null) {
                    client.world.addEntity(e);
                }
            }
        }
        HIDDEN_HOLOGRAMS.clear();
    }

    private static boolean isOurEntity(Entity e) {
        for (TextDisplayEntity display : FAKE_DISPLAYS.values()) {
            if (display == e) return true;
        }
        return false;
    }

    private static void hideServerHologramsNear(MinecraftClient client, AbstractClientPlayerEntity player) {
        if (client.world == null) return;
        List<Entity> toHide = new ArrayList<>();
        for (Entity e : client.world.getEntities()) {
            if (e instanceof ArmorStandEntity as) {
                if (!isOurEntity(as)) {
                    Text custom = as.getCustomName();
                    if (custom != null && Formatting.strip(custom.getString()).contains("$")
                            && as.squaredDistanceTo(player) <= 16.0) {
                        toHide.add(as);
                    }
                }
            } else if (e instanceof TextDisplayEntity td) {
                if (!isOurEntity(td)) {
                    Text t = td.getText();
                    if (t != null && Formatting.strip(t.getString()).contains("$")
                            && td.squaredDistanceTo(player) <= 16.0) {
                        toHide.add(td);
                    }
                }
            }
        }
        for (Entity e : toHide) {
            hideEntity(client, e);
        }
    }

    private static boolean isNearTrackedPlayer(MinecraftClient client, Entity hologram) {
        for (AbstractClientPlayerEntity player : client.world.getPlayers()) {
            boolean tracked = PlayerBalanceTracker.hasBalance(player.getName().getString())
                    || PlayerBalanceTracker.hasBalance(player)
                    || FAKE_DISPLAYS.containsKey(player.getUuid());
            if (tracked && hologram.squaredDistanceTo(player) <= 16.0) return true;
        }
        return false;
    }

    private static MutableText buildText(AbstractClientPlayerEntity player) {
        double bal = PlayerBalanceTracker.getBalance(player);
        String displayName = PlayerBalanceTracker.getDisplayName(player);
        if (displayName == null || displayName.isEmpty()) displayName = player.getName().getString();

        MutableText text = Text.literal(displayName + "\n")
                .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withItalic(false));
        text.append(Text.literal("$ ")
                .setStyle(Style.EMPTY.withColor(NEON_GREEN).withShadowColor(SHADOW_GREEN).withItalic(false)));
        text.append(Text.literal(MoneyFormatter.formatScoreboard(bal))
                .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withItalic(false)));
        return text;
    }

    private static void spawnDisplay(MinecraftClient client, AbstractClientPlayerEntity player) {
        if (client.world == null) return;
        hideServerHologramsNear(client, player);

        TextDisplayEntity display = new TextDisplayEntity(EntityType.TEXT_DISPLAY, client.world);
        int id = 1000000 + Math.abs(player.getUuid().hashCode() % 500000);
        if (client.world.getEntityById(id) != null) id++;
        display.setId(id);
        display.setText(buildText(player));

        TextDisplayEntityShadowAccessor accessor = (TextDisplayEntityShadowAccessor) display;
        byte flags = accessor.donutspoofer$getDisplayFlags();
        accessor.donutspoofer$setDisplayFlags((byte) (flags | 1 | 4));

        display.setBackground(200);
        display.setBillboardMode(BillboardMode.CENTER);
        display.setNoGravity(true);
        display.setInvulnerable(true);
        display.noClip = true;
        display.setBrightness(new Brightness(15, 15));
        display.setPosition(player.getX(), player.getY() + (double) player.getHeight() + 0.3, player.getZ());
        client.world.addEntity(display);

        FAKE_DISPLAYS.put(player.getUuid(), display);
        LAST_BALANCE.put(player.getUuid(), PlayerBalanceTracker.getBalance(player));
    }

    private static void removeDisplay(MinecraftClient client, UUID uuid) {
        TextDisplayEntity display = FAKE_DISPLAYS.remove(uuid);
        LAST_BALANCE.remove(uuid);
        if (display != null && client != null && client.world != null) {
            client.world.removeEntity(display.getId(), RemovalReason.DISCARDED);
        }
    }

    public static void cleanupAll(MinecraftClient client) {
        restoreHiddenHolograms(client);
        if (client == null || client.world == null) {
            FAKE_DISPLAYS.clear();
            LAST_BALANCE.clear();
            return;
        }
        for (UUID uuid : new ArrayList<>(FAKE_DISPLAYS.keySet())) removeDisplay(client, uuid);
    }
}
