package com.donutspoofer.ui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class UiConfig {
    private UiConfig() {}

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("lumen_ui.json");

    public static class HudState {
        public String id;
        public int x, y, w, h;
        public float scale = 1f;
        public boolean visible = true;
    }

    public static class Theme {
        public int accent = 0xFF38BDF8;
        public int panel = 0xF2181B24;
        public int text = 0xFFF5EEFF;
        public int textDim = 0xFF9CA3AF;
        public int border = 0xFF2A3140;
    }

    public static class Data {
        public Theme theme = new Theme();
        public List<HudState> hud = new ArrayList<>();
    }

    private static Data data = new Data();

    public static Theme theme() { return data.theme; }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Data d = GSON.fromJson(Files.readString(FILE), Data.class);
                if (d != null) data = d;
            }
        } catch (Exception e) { System.err.println("[Lumen UI] load failed: " + e); }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(data));
        } catch (Exception e) { System.err.println("[Lumen UI] save failed: " + e); }
    }

    public static HudState getHud(String id) {
        for (HudState h : data.hud) if (id.equals(h.id)) return h;
        HudState h = new HudState();
        h.id = id; h.x = 20; h.y = 20; h.w = 100; h.h = 24;
        data.hud.add(h);
        return h;
    }
}
