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
    public static boolean fakeElytra = false;

    public static double elytraPrice = 722_000_000.0;

    // Butterfly Knife
    public static boolean butterflyKnife = false;
    public static int butterflySpinKey = GLFW.GLFW_KEY_F;
    public static boolean butterflyAlwaysShow = true;
    public static int butterflySkin = 0;
    public static float butterflySpeed = 1.0f;

    // World & Hand Visuals
    public static boolean handAura = false;
    public static boolean bodyGlint = false; // Floating Relics
    public static boolean backTrail = false;

    // Custom Stretched FOV
    public static boolean customFov = false;
    public static float customFovValue = 125.0f;
    public static float customFovStretch = 1.25f;

    // Custom Sky
    public static boolean customSky = false;
    public static int customSkyMode = 0; // 0 = Color Mix, 1 = Moon, 2 = Brainrot
    public static int skyTopColor = 0;   // Index into SKY_PALETTE
    public static int skyBotColor = 1;   // Index into SKY_PALETTE
}
