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
        float butterflyScale = 0.75f;

        boolean handAura = false;
        boolean floatingRelics = false;
        boolean backTrail = false;

        boolean customFovEnabled = false;
        float customFovValue = 120.0f;
        float fovStretch = 0.35f;

        boolean customSky = false;
        int skyMode = 0;
        int skyColorTop = 0xFF090D16;
        int skyColorMid = 0xFF4C1D95;
        int skyColorBot = 0xFF0284C7;

        boolean customSkin = false;
        int customSkinModel = 0;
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
                    SpooferConfig.butterflyScale = d.butterflyScale > 0.1f ? d.butterflyScale : 0.75f;

                    SpooferConfig.handAura = d.handAura;
                    SpooferConfig.floatingRelics = d.floatingRelics;
                    SpooferConfig.backTrail = d.backTrail;

                    SpooferConfig.customFovEnabled = d.customFovEnabled;
                    SpooferConfig.customFovValue = d.customFovValue > 10.0f ? d.customFovValue : 120.0f;
                    SpooferConfig.fovStretch = d.fovStretch;

                    SpooferConfig.customSky = d.customSky;
                    SpooferConfig.skyMode = d.skyMode;
                    SpooferConfig.skyColorTop = d.skyColorTop;
                    SpooferConfig.skyColorMid = d.skyColorMid;
                    SpooferConfig.skyColorBot = d.skyColorBot;

                    SpooferConfig.customSkin = d.customSkin;
                    SpooferConfig.customSkinModel = d.customSkinModel;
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
            d.butterflyScale = SpooferConfig.butterflyScale;

            d.handAura = SpooferConfig.handAura;
            d.floatingRelics = SpooferConfig.floatingRelics;
            d.backTrail = SpooferConfig.backTrail;

            d.customFovEnabled = SpooferConfig.customFovEnabled;
            d.customFovValue = SpooferConfig.customFovValue;
            d.fovStretch = SpooferConfig.fovStretch;

            d.customSky = SpooferConfig.customSky;
            d.skyMode = SpooferConfig.skyMode;
            d.skyColorTop = SpooferConfig.skyColorTop;
            d.skyColorMid = SpooferConfig.skyColorMid;
            d.skyColorBot = SpooferConfig.skyColorBot;

            d.customSkin = SpooferConfig.customSkin;
            d.customSkinModel = SpooferConfig.customSkinModel;

            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(d));
        } catch (Exception e) {
            System.err.println("[Phantom] Failed to save phantom_visuals.json: " + e);
        }
    }
}
