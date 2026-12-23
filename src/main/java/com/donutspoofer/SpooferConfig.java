package com.donutspoofer;

import org.lwjgl.glfw.GLFW;

public class SpooferConfig {
    public static boolean enabled = false;
    public static double spoofedBalance = 270_000_000.0;
    public static String spoofName = "ab0dee";
    public static String spoofPlaytimeDays = "10";
    public static String spoofPlaytimeHours = "3";

    public static int theme = 0;
    public static boolean soundEnabled = true;

    // Legacy fake-elytra config fields kept only so ConfigManager compiles.
    // Nothing uses them anymore.
    public static boolean fakeElytra = false;
    public static double elytraPrice = 722_000_000.0;

    // Fake Pay
    public static boolean fakePay = false;
    public static int fakePayIntervalSec = 25;
    public static int fakePayKey = GLFW.GLFW_KEY_G;

    // Butterfly Knife
    public static boolean butterflyKnife = false;
    public static int butterflySpinKey = GLFW.GLFW_KEY_F;
    public static boolean butterflyAlwaysShow = true;
    public static int butterflySkin = 0;
    public static float butterflySpeed = 1.0f;
    public static float butterflyScale = 0.75f;

    // Hand Aura, Floating Relics & Trail
    public static boolean handAura = false;
    public static boolean floatingRelics = false;
    public static boolean backTrail = false;

    // Custom Stretched FOV
    public static boolean customFovEnabled = false;
    public static float customFovValue = 120.0f;
    public static float fovStretch = 0.35f;

    // Custom Sky
    public static boolean customSky = false;
    public static int skyMode = 0;
    public static int skyColorTop = 0xFF090D16;
    public static int skyColorMid = 0xFF4C1D95;
    public static int skyColorBot = 0xFF0284C7;

    // Custom Client-Side 3D Skin
    public static boolean customSkin = false;
    public static int customSkinModel = 0;
}
