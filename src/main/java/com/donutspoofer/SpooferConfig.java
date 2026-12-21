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

    // Price of elytra on DonutSMP (tracked from chat)
    public static double elytraPrice = 722_000_000.0;

    // Phantom Visual Modules
    public static boolean butterflyKnife = false;
    public static int butterflySpinKey = GLFW.GLFW_KEY_F;
    public static boolean butterflyAlwaysShow = true;

    public static boolean handAura = false;
    public static boolean bodyGlint = false;
    public static boolean backTrail = false;
}
