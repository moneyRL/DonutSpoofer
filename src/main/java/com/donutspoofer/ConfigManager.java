package com.donutspoofer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("lumenclient.json");

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (var reader = Files.newBufferedReader(CONFIG_PATH)) {
                ConfigData data = GSON.fromJson(reader, ConfigData.class);
                if (data != null) {
                    SpooferConfig.enabled = data.enabled;
                    SpooferConfig.spoofedBalance = data.spoofedBalance;
                    SpooferConfig.spoofName = data.spoofName != null ? data.spoofName : "ab0dee";
                    SpooferConfig.spoofPlaytimeDays = data.spoofPlaytimeDays != null ? data.spoofPlaytimeDays : "10";
                    SpooferConfig.spoofPlaytimeHours = data.spoofPlaytimeHours != null ? data.spoofPlaytimeHours : "3";
                    SpooferConfig.theme = data.theme;
                    SpooferConfig.soundEnabled = data.soundEnabled;
                    SpooferConfig.fakeElytra = data.fakeElytra;
                    SpooferConfig.elytraPrice = data.elytraPrice > 0 ? data.elytraPrice : 722_000_000.0;
                    SpooferConfig.fakePay = data.fakePay;
                    SpooferConfig.fakePayKey = data.fakePayKey != 0 ? data.fakePayKey : GLFW.GLFW_KEY_G;
                }
            } catch (IOException e) {
                System.out.println("[Lumen] Config load failed: " + e.getMessage());
            }
        } else {
            save();
        }
        // Reset other players' tracked balances on every restart
        PlayerBalanceTracker.clear();
    }

    public static void save() {
        ConfigData data = new ConfigData();
        data.enabled = SpooferConfig.enabled;
        data.spoofedBalance = SpooferConfig.spoofedBalance;
        data.spoofName = SpooferConfig.spoofName;
        data.spoofPlaytimeDays = SpooferConfig.spoofPlaytimeDays;
        data.spoofPlaytimeHours = SpooferConfig.spoofPlaytimeHours;
        data.theme = SpooferConfig.theme;
        data.soundEnabled = SpooferConfig.soundEnabled;
        data.fakeElytra = SpooferConfig.fakeElytra;
        data.elytraPrice = SpooferConfig.elytraPrice;
        data.fakePay = SpooferConfig.fakePay;
        data.fakePayKey = SpooferConfig.fakePayKey;
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(data));
        } catch (IOException e) {
            System.out.println("[Lumen] Config save failed: " + e.getMessage());
        }
    }

    private static class ConfigData {
        boolean enabled;
        double spoofedBalance;
        String spoofName;
        String spoofPlaytimeDays;
        String spoofPlaytimeHours;
        int theme;
        boolean soundEnabled;
        boolean fakeElytra;
        double elytraPrice;
        boolean fakePay;
        int fakePayKey;
    }
}
