package com.donutspoofer.ui;

import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;

import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

public final class DiscordRpcManager {
    private DiscordRpcManager() {}

    // Replace with your Application ID from https://discord.com
    private static final String CLIENT_ID = "1584583429813698644";

    private static RandomAccessFile pipe = null;
    private static long startTimestampSec = System.currentTimeMillis() / 1000L;
    private static long lastUpdateMs = 0L;
    private static boolean enabled = true;

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (!enabled || CLIENT_ID.equals("YOUR_DISCORD_APP_ID")) return;
            long now = System.currentTimeMillis();
            if (now - lastUpdateMs < 5000L) return;
            lastUpdateMs = now;

            new Thread(() -> updatePresence(mc), "Phantom-Discord-RPC").start();
        });
    }

    private static synchronized void updatePresence(MinecraftClient mc) {
        try {
            if (pipe == null) {
                connect();
            }
            if (pipe == null) return;

            String details = "Phantom Client 1.21.11";
            String state;
            if (mc.world == null) {
                state = "In Main Menu";
            } else if (mc.getCurrentServerEntry() != null) {
                state = "Playing Multiplayer";
            } else {
                state = "Playing Singleplayer";
            }

            JsonObject assets = new JsonObject();
            assets.addProperty("large_image", "phantom_logo");
            assets.addProperty("large_text", "Phantom Client");

            JsonObject timestamps = new JsonObject();
            timestamps.addProperty("start", startTimestampSec);

            JsonObject activity = new JsonObject();
            activity.addProperty("details", details);
            activity.addProperty("state", state);
            activity.add("assets", assets);
            activity.add("timestamps", timestamps);

            JsonObject args = new JsonObject();
            args.addProperty("pid", ProcessHandle.current().pid());
            args.add("activity", activity);

            JsonObject payload = new JsonObject();
            payload.addProperty("cmd", "SET_ACTIVITY");
            payload.add("args", args);
            payload.addProperty("nonce", String.valueOf(System.nanoTime()));

            sendPacket(1, payload.toString());
        } catch (Exception ignored) {
            closePipe();
        }
    }

    private static void connect() {
        for (int i = 0; i < 10; i++) {
            try {
                pipe = new RandomAccessFile("\\\\.\\pipe\\discord-ipc-" + i, "rw");
                JsonObject handshake = new JsonObject();
                handshake.addProperty("v", 1);
                handshake.addProperty("client_id", CLIENT_ID);
                sendPacket(0, handshake.toString());
                return;
            } catch (Exception ignored) {
                pipe = null;
            }
        }
    }

    private static void sendPacket(int opcode, String json) throws Exception {
        byte[] data = json.getBytes(StandardCharsets.UTF_8);
        ByteBuffer header = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN);
        header.putInt(opcode);
        header.putInt(data.length);
        pipe.write(header.array());
        pipe.write(data);
    }

    private static void closePipe() {
        try {
            if (pipe != null) pipe.close();
        } catch (Exception ignored) {}
        pipe = null;
    }
}
