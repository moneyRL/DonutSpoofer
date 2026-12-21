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

        boolean handAura = false;
        boolean relics = false;
        boolean backTrail = false;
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
                    SpooferConfig.handAura = d.handAura;
                    SpooferConfig.bodyGlint = d.relics;
                    SpooferConfig.backTrail = d.backTrail;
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
            d.handAura = SpooferConfig.handAura;
            d.relics = SpooferConfig.bodyGlint;
            d.backTrail = SpooferConfig.backTrail;

            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(d));
        } catch (Exception e) {
            System.err.println("[Phantom] Failed to save phantom_visuals.json: " + e);
        }
    }
}
