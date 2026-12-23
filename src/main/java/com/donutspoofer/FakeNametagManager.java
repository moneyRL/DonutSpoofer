/*
 * Decompiled with https://jar.tools
 */
package com.donutspoofer;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.PlayerBalanceTracker;
import com.donutspoofer.SpooferConfig;
import com.donutspoofer.mixin.TextDisplayEntityShadowAccessor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1531;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_310;
import net.minecraft.class_5250;
import net.minecraft.class_5251;
import net.minecraft.class_742;
import net.minecraft.class_8104;
import net.minecraft.class_8113;

public class FakeNametagManager {
    private static final class_5251 NEON_GREEN = class_5251.method_27717(65280);
    private static final int SHADOW_GREEN = -16761088;
    private static final Map<UUID, class_8113.class_8123> FAKE_DISPLAYS = new HashMap();
    private static final Map<UUID, Double> LAST_BALANCE = new HashMap();

    public static void rememberFirstLine(String playerName, String cleanFirstLine) {
    }

    public static void refresh(String targetName) {
        class_310 client = class_310.method_1551();
        if ((client == null) || (!(client.field_1687 != null))) {
            return;
        }
        String normTarget = PlayerBalanceTracker.normalize(targetName);
        Iterator var3 = client.field_1687.method_18456().iterator();
        while (true) {
            if (!var3.hasNext()) break;
            class_742 player = (class_742)var3.next();
            if (!PlayerBalanceTracker.normalize(player.method_5477().getString()).equals(normTarget)) {
                continue;
            }
            FakeNametagManager.removeServerHologramsNear(client, player);
            FakeNametagManager.removeDisplay(client, (UUID)player.method_5667());
            FakeNametagManager.spawnDisplay(client, player);
            return;
        }
    }

    public static void tick(class_310 client) {
        if ((client == null) || ((client.field_1687 == null) || (!(client.field_1724 != null)))) {
            FakeNametagManager.cleanupAll(client);
            return;
        }
        if (!SpooferConfig.enabled) {
            FakeNametagManager.cleanupAll(client);
            return;
        }
        List<Integer> toRemove = new ArrayList();
        Iterator var2 = client.field_1687.method_18112().iterator();
        while (true) {
            if (!var2.hasNext()) break;
            class_1297 e = (class_1297)var2.next();
            if (e instanceof class_1531) {
                class_1531 as = (class_1531)e;
                if (FakeNametagManager.isOurEntity(as)) continue;
                class_2561 custom = as.method_5797();
                if (custom != null && class_124.method_539(custom.getString()).contains("$") && FakeNametagManager.isNearTrackedPlayer(client, as)) {
                    toRemove.add(Integer.valueOf(as.method_5628()));
                }
                continue;
            }
            if (!(e instanceof class_8113.class_8123)) {
                continue;
            }
            class_8113.class_8123 td = (class_8113.class_8123)e;
            if (FakeNametagManager.isOurEntity(td)) continue;
            class_2561 t = td.method_48915();
            if (t == null) {
                continue;
            }
            if (!class_124.method_539(t.getString()).contains("$")) {
                continue;
            }
            if (!FakeNametagManager.isNearTrackedPlayer(client, td)) {
                continue;
            }
            toRemove.add(Integer.valueOf(td.method_5628()));
        }
        var2 = toRemove.iterator();
        while (true) {
            if (!var2.hasNext()) break;
            int id = ((Integer)var2.next()).intValue();
            client.field_1687.method_2945(id, class_1297.class_5529.field_26999);
        }
        List<UUID> active = new ArrayList();
        Iterator var3 = client.field_1687.method_18456().iterator();
        while (true) {
            if (!var3.hasNext()) break;
            class_742 player = (class_742)var3.next();
            String name = player.method_5477().getString();
            if (!PlayerBalanceTracker.hasBalance(name)) continue;
            if (player.method_5858(client.field_1724) > 16384.0) continue;
            active.add(player.method_5667());
            double bal = PlayerBalanceTracker.getBalance(name);
            class_8113.class_8123 display = (class_8113.class_8123)FAKE_DISPLAYS.get(player.method_5667());
            Double lastBal = (Double)LAST_BALANCE.get(player.method_5667());
            if (display == null || display.method_31481() || lastBal == null || Math.abs(lastBal.doubleValue() - bal) > 0.5) {
                FakeNametagManager.removeDisplay(client, (UUID)player.method_5667());
                FakeNametagManager.spawnDisplay(client, player);
                continue;
            }
            display.method_5814(player.method_23317(), player.method_23318() + (double)player.method_17682() + 0.3, player.method_23321());
        }
        var3 = new ArrayList(FAKE_DISPLAYS.keySet()).iterator();
        while (true) {
            if (!var3.hasNext()) break;
            UUID uuid = (UUID)var3.next();
            if (active.contains(uuid)) {
                continue;
            }
            FakeNametagManager.removeDisplay(client, uuid);
        }
    }

    private static boolean isOurEntity(class_1297 e) {
        Iterator var1 = FAKE_DISPLAYS.values().iterator();
        while (true) {
            if (!var1.hasNext()) break;
            class_8113.class_8123 display = (class_8113.class_8123)var1.next();
            if (display != e) {
                continue;
            }
            return true;
        }
        return false;
    }

    private static void removeServerHologramsNear(class_310 client, class_742 player) {
        if (client.field_1687 == null) {
            return;
        }
        List<Integer> toRemove = new ArrayList();
        Iterator var3 = client.field_1687.method_18112().iterator();
        while (true) {
            if (!var3.hasNext()) break;
            class_1297 e = (class_1297)var3.next();
            if (e instanceof class_1531) {
                class_1531 as = (class_1531)e;
                if (FakeNametagManager.isOurEntity(as)) continue;
                class_2561 custom = as.method_5797();
                if (custom != null && class_124.method_539(custom.getString()).contains("$") && as.method_5858(player) <= 16.0) {
                    toRemove.add(Integer.valueOf(as.method_5628()));
                }
                continue;
            }
            if (!(e instanceof class_8113.class_8123)) {
                continue;
            }
            class_8113.class_8123 td = (class_8113.class_8123)e;
            if (FakeNametagManager.isOurEntity(td)) continue;
            class_2561 t = td.method_48915();
            if (t == null) {
                continue;
            }
            if (!class_124.method_539(t.getString()).contains("$")) {
                continue;
            }
            if (td.method_5858(player) > 16.0) {
                continue;
            }
            toRemove.add(Integer.valueOf(td.method_5628()));
        }
        var3 = toRemove.iterator();
        while (true) {
            if (!var3.hasNext()) break;
            int id = ((Integer)var3.next()).intValue();
            client.field_1687.method_2945(id, class_1297.class_5529.field_26999);
        }
    }

    private static boolean isNearTrackedPlayer(class_310 client, class_1297 hologram) {
        Iterator var2 = client.field_1687.method_18456().iterator();
        while (true) {
            if (!var2.hasNext()) break;
            class_742 player = (class_742)var2.next();
            if (!PlayerBalanceTracker.hasBalance((String)player.method_5477().getString())) {
                continue;
            }
            if (hologram.method_5858(player) > 16.0) {
                continue;
            }
            return true;
        }
        return false;
    }

    private static void spawnDisplay(class_310 client, class_742 player) {
        if (client.field_1687 == null) {
            return;
        }
        String rawName = player.method_5477().getString();
        double bal = PlayerBalanceTracker.getBalance(rawName);
        String displayName = PlayerBalanceTracker.getDisplayName(rawName);
        if (displayName == null || displayName.isEmpty()) {
            displayName = rawName;
        }
        class_5250 text = class_2561.method_43470(displayName + "\n").method_10862(class_2583.field_24360.method_10977(class_124.field_1068).method_10982(Boolean.valueOf(false)));
        text.method_10852(class_2561.method_43470("$ ").method_10862(class_2583.field_24360.method_27703(NEON_GREEN).method_65302(-16761088).method_10982(Boolean.valueOf(false))));
        text.method_10852(class_2561.method_43470(MoneyFormatter.formatScoreboard(bal)).method_10862(class_2583.field_24360.method_10977(class_124.field_1068).method_10982(Boolean.valueOf(false))));
        class_8113.class_8123 display = new class_8113.class_8123(class_1299.field_42457, client.field_1687);
        int id = 1000000 + Math.abs(player.method_5667().hashCode() % 500000);
        if (client.field_1687.method_8469(id) != null) {
            id++;
        }
        display.method_5838(id);
        display.method_48911(text);
        TextDisplayEntityShadowAccessor accessor = (TextDisplayEntityShadowAccessor)display;
        byte flags = accessor.donutspoofer$getDisplayFlags();
        accessor.donutspoofer$setDisplayFlags((byte)(flags | 1 | 4));
        display.method_48908(200);
        display.method_48847(class_8113.class_8114.field_42409);
        display.method_5875(true);
        display.method_5803(true);
        display.field_5960 = true;
        display.method_48846(new class_8104(15, 15));
        display.method_5814(player.method_23317(), player.method_23318() + (double)player.method_17682() + 0.3, player.method_23321());
        client.field_1687.method_53875(display);
        FAKE_DISPLAYS.put(player.method_5667(), display);
        LAST_BALANCE.put(player.method_5667(), Double.valueOf(bal));
    }

    private static void removeDisplay(class_310 client, UUID uuid) {
        class_8113.class_8123 display = (class_8113.class_8123)FAKE_DISPLAYS.remove(uuid);
        LAST_BALANCE.remove(uuid);
        if (display != null && client != null && client.field_1687 != null) {
            client.field_1687.method_2945(display.method_5628(), class_1297.class_5529.field_26999);
        }
    }

    public static void cleanupAll(class_310 client) {
        if ((client == null) || (!(client.field_1687 != null))) {
            FAKE_DISPLAYS.clear();
            LAST_BALANCE.clear();
            return;
        }
        Iterator var1 = new ArrayList(FAKE_DISPLAYS.keySet()).iterator();
        while (true) {
            if (!var1.hasNext()) break;
            UUID uuid = (UUID)var1.next();
            FakeNametagManager.removeDisplay(client, uuid);
        }
    }
}
