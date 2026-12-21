package com.donutspoofer.ui;

import com.donutspoofer.SpooferConfig;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;

public final class PhantomConfig {
    private PhantomConfig() {}

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("phantom_visuals.json");

    private static final class Data {
        boolean butterflyKnife = false;
        int butterflySpinKey = GLFW.GLFW_KEY_F;
        boolean butterflyAlwaysShow = true;
        int butterflySkin = 0;
        float butterflySpeed = 1.0f;

        boolean handAura = false;
        boolean floatingRelics = false;
        boolean backTrail = false;

        boolean customFov = false;
        float customFovValue = 125.0f;
        float customFovStretch = 1.25f;

        boolean customSky = false;
        int customSkyMode = 0;
        int skyTopColor = 0;
        int skyBotColor = 1;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Data d = GSON.fromJson(Files.readString(FILE), Data.class);
                if (d != null) {
                    SpooferConfig.butterflyKnife = d.butterflyKnife;
                    SpooferConfig.butterflySpinKey = d.butterflySpinKey;
                    SpooferConfig.butterflyAlwaysShow = d.butterflyAlwaysShow;
                    SpooferConfig.butterflySkin = d.butterflySkin;
                    SpooferConfig.butterflySpeed = d.butterflySpeed > 0.1f ? d.butterflySpeed : 1.0f;
                    SpooferConfig.handAura = d.handAura;
                    SpooferConfig.bodyGlint = d.floatingRelics;
                    SpooferConfig.backTrail = d.backTrail;
                    SpooferConfig.customFov = d.customFov;
                    SpooferConfig.customFovValue = d.customFovValue > 30f ? d.customFovValue : 125.0f;
                    SpooferConfig.customFovStretch = d.customFovStretch >= 1.0f ? d.customFovStretch : 1.25f;
                    SpooferConfig.customSky = d.customSky;
                    SpooferConfig.customSkyMode = d.customSkyMode;
                    SpooferConfig.skyTopColor = d.skyTopColor;
                    SpooferConfig.skyBotColor = d.skyBotColor;
                }
            }
        } catch (Exception e) {
            System.err.println("[Phantom] Failed to load phantom_visuals.json: " + e);
        }
    }

    public static void save() {
        try {
            Data d = new Data();
            d.butterflyKnife = SpooferConfig.butterflyKnife;
            d.butterflySpinKey = SpooferConfig.butterflySpinKey;
            d.butterflyAlwaysShow = SpooferConfig.butterflyAlwaysShow;
            d.butterflySkin = SpooferConfig.butterflySkin;
            d.butterflySpeed = SpooferConfig.butterflySpeed;
            d.handAura = SpooferConfig.handAura;
            d.floatingRelics = SpooferConfig.bodyGlint;
            d.backTrail = SpooferConfig.backTrail;
            d.customFov = SpooferConfig.customFov;
            d.customFovValue = SpooferConfig.customFovValue;
            d.customFovStretch = SpooferConfig.customFovStretch;
            d.customSky = SpooferConfig.customSky;
            d.customSkyMode = SpooferConfig.customSkyMode;
            d.skyTopColor = SpooferConfig.skyTopColor;
            d.skyBotColor = SpooferConfig.skyBotColor;

            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(d));
        } catch (Exception e) {
            System.err.println("[Phantom] Failed to save phantom_visuals.json: " + e);
        }
    }
}
