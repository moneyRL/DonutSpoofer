package com.donutspoofer;

import com.donutspoofer.ui.CustomSkinRenderer;
import com.donutspoofer.ui.HudEditorScreen;
import com.donutspoofer.ui.HudElement;
import com.donutspoofer.ui.NanoVGRenderer;
import com.donutspoofer.ui.PhantomConfig;
import com.donutspoofer.ui.PhantomVisuals;
import com.donutspoofer.ui.UiConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;

public class SpooferScreen extends Screen {

    private static final class Mod {
        final String name;
        final boolean toggleable;
        Mod(String name, boolean toggleable) {
            this.name = name;
            this.toggleable = toggleable;
        }
    }

    private static final class Panel {
        final String id;
        String title;
        int x, y;
        final int width = 140;
        Mod[] mods;
        Panel(String id) { this.id = id; }
    }

    private static final class Region {
        final float x, y, w, h;
        final IntConsumer action;
        Region(float x, float y, float w, float h, IntConsumer action) {
            this.x = x; this.y = y; this.w = w; this.h = h;
            this.action = action;
        }
        boolean contains(double mx, double my) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }
    }

    private final List<Region> regions = new ArrayList<>();
    private Region hudRegion = null;

    private Panel[] panels;
    private String expandedModule = null;
    private String activeInput = null;
    private String inputBuffer = "";
    private boolean bindingButterflyKey = false;

    private Panel draggingPanel;
    private int dragOffsetX, dragOffsetY;
    private HudElement draggingHud;
    private int hudDragOffX, hudDragOffY;
    private double clickX, clickY;
    private double rawClickX, rawClickY;

    private static final int COL_BG           = 0xEB14161B;
    private static final int COL_HEADER       = 0xFA0F1115;
    private static final int COL_HEADER_LINE  = 0x12FFFFFF;
    private static final int COL_TEXT         = 0xFFFFFFFF;
    private static final int COL_TEXT_DIM     = 0xFF9099A8;
    private static final int COL_ROW_HOVER    = 0x0CFFFFFF;
    private static final int COL_SETTINGS_BG  = 0xF00D0E12;
    private static final int COL_INPUT_BG     = 0xFF0A0B0F;
    private static final int COL_INPUT_BORDER = 0xFF262A35;

    private static final String[] THEME_NAMES = {
            "Amethyst", "Azure", "Crimson", "Ember", "Winter", "Gold", "Prism"
    };
    private static final int[] THEME_COLORS = {
            0xFFB388FF, 0xFF38BDF8, 0xFFFF6B81, 0xFFFBBF24, 0xFFBAE6FD, 0xFFF5C26B, 0xFFE879F9
    };

    private static final int[] SKY_MIX_SWATCHES = {
            0xFF090D16, 0xFF1E1B4B, 0xFF4C1D95, 0xFFBE185D,
            0xFF0284C7, 0xFF059669, 0xFFD97706, 0xFFF43F5E
    };

    public SpooferScreen() {
        super(Text.literal("Phantom Client"));
    }

    @Override
    protected void init() {
        super.init();
        panels = new Panel[] {
                makePanel("panel_visual", "Visual", 12, 30, new Mod[]{
                        new Mod("Butterfly Knife", true),
                        new Mod("Hand Aura", true),
                        new Mod("Floating Relics", true),
                        new Mod("Trail", true),
                        new Mod("Custom FOV", true),
                        new Mod("Custom Sky", true),
                        new Mod("Custom Skin", true),
                        new Mod("Spoofer", true),
                        new Mod("Fake Elytra", true)
                }),
                makePanel("panel_hud", "HUD", 160, 30, new Mod[]{
                        new Mod("Watermark", true),
                        new Mod("Coords", true)
                }),
                makePanel("panel_client", "Client", 308, 30, new Mod[]{
                        new Mod("Theme", false),
                        new Mod("Settings", false)
                })
        };
        UiConfig.theme().accent = accent();
    }
    private Panel makePanel(String id, String title, int defaultX, int defaultY, Mod[] mods) {
        Panel p = new Panel(id);
        p.title = title;
        p.mods = mods;

        UiConfig.HudState saved = UiConfig.getHud(id);
        if (saved.w == 140) {
            p.x = saved.x;
            p.y = saved.y;
        } else {
            p.x = defaultX;
            p.y = defaultY;
            saved.x = defaultX;
            saved.y = defaultY;
            saved.w = 140;
            UiConfig.save();
        }
        return p;
    }

    private void savePanelPositions() {
        if (panels == null) return;
        for (Panel p : panels) {
            UiConfig.HudState st = UiConfig.getHud(p.id);
            st.x = p.x;
            st.y = p.y;
            st.w = 140;
        }
        UiConfig.save();
    }

    private void layoutPanels() {
        if (panels == null) return;
        for (int i = 0; i < panels.length; i++) {
            panels[i].x = 12 + i * 148;
            panels[i].y = 30;
        }
        savePanelPositions();
    }

    private float ui() {
        float s = UiConfig.getHud("menu").scale;
        if (s < 0.6f) s = 0.6f;
        if (s > 2.0f) s = 2.0f;
        return s;
    }

    private void adjustMenuScale(float delta) {
        UiConfig.HudState st = UiConfig.getHud("menu");
        float s = ui() + delta;
        if (s < 0.6f) s = 0.6f;
        if (s > 2.0f) s = 2.0f;
        st.scale = Math.round(s * 10f) / 10f;
        UiConfig.save();
        layoutPanels();
    }

    private int accent() {
        int i = SpooferConfig.theme;
        if (i < 0 || i >= THEME_COLORS.length) i = 0;
        return THEME_COLORS[i];
    }

    private static String hudId(String mod) {
        if ("Watermark".equals(mod)) return "watermark";
        if ("Coords".equals(mod)) return "coords";
        return null;
    }

    private static HudElement findHud(String id) {
        if (id == null) return null;
        for (HudElement e : HudEditorScreen.ELEMENTS) {
            if (id.equals(e.id)) return e;
        }
        return null;
    }

    private HudElement expandedHud() {
        if (expandedModule == null) return null;
        return findHud(hudId(expandedModule));
    }

    private boolean isOn(String mod) {
        return switch (mod) {
            case "Butterfly Knife" -> SpooferConfig.butterflyKnife;
            case "Hand Aura" -> SpooferConfig.handAura;
            case "Floating Relics" -> SpooferConfig.floatingRelics;
            case "Trail" -> SpooferConfig.backTrail;
            case "Custom FOV" -> SpooferConfig.customFovEnabled;
            case "Custom Sky" -> SpooferConfig.customSky;
            case "Custom Skin" -> SpooferConfig.customSkin;
            case "Spoofer" -> SpooferConfig.enabled;
            case "Fake Elytra" -> SpooferConfig.fakeElytra;
            default -> {
                HudElement e = findHud(hudId(mod));
                yield e != null && e.visible;
            }
        };
    }

    private void toggle(String mod) {
        switch (mod) {
            case "Butterfly Knife" -> { SpooferConfig.butterflyKnife = !SpooferConfig.butterflyKnife; PhantomConfig.save(); }
            case "Hand Aura" -> { SpooferConfig.handAura = !SpooferConfig.handAura; PhantomConfig.save(); }
            case "Floating Relics" -> { SpooferConfig.floatingRelics = !SpooferConfig.floatingRelics; PhantomConfig.save(); }
            case "Trail" -> { SpooferConfig.backTrail = !SpooferConfig.backTrail; PhantomConfig.save(); }
            case "Custom FOV" -> { SpooferConfig.customFovEnabled = !SpooferConfig.customFovEnabled; PhantomConfig.save(); }
            case "Custom Sky" -> { SpooferConfig.customSky = !SpooferConfig.customSky; PhantomConfig.save(); }
            case "Custom Skin" -> {
                SpooferConfig.customSkin = !SpooferConfig.customSkin;
                if (MinecraftClient.getInstance().player != null) {
                    MinecraftClient.getInstance().player.setInvisible(SpooferConfig.customSkin);
                }
                PhantomConfig.save();
            }
            case "Spoofer" -> { SpooferConfig.enabled = !SpooferConfig.enabled; ConfigManager.save(); }
            case "Fake Elytra" -> { SpooferConfig.fakeElytra = !SpooferConfig.fakeElytra; ConfigManager.save(); }
            default -> {
                HudElement e = findHud(hudId(mod));
                if (e != null) {
                    e.visible = !e.visible;
                    e.save();
                    UiConfig.save();
                }
            }
        }
    }
    private void toggleExpanded(String name) {
        expandedModule = name.equals(expandedModule) ? null : name;
        activeInput = null;
        bindingButterflyKey = false;
    }

    private void onRowClick(Mod m, int button) {
        if (button == 1) {
            toggleExpanded(m.name);
            return;
        }
        if (button == 0) {
            if (m.toggleable) toggle(m.name);
            else toggleExpanded(m.name);
        }
    }

    private int settingsHeight(String mod) {
        return switch (mod) {
            case "Butterfly Knife" -> 146;
            case "Custom FOV" -> 54;
            case "Custom Sky" -> (SpooferConfig.skyMode == 0) ? 104 : 32;
            case "Custom Skin" -> 32;
            case "Hand Aura", "Floating Relics", "Trail" -> 26;
            case "Spoofer" -> 126;
            case "Fake Elytra" -> 32;
            case "Watermark", "Coords" -> 52;
            case "Theme" -> 100;
            case "Settings" -> 78;
            default -> 0;
        };
    }

    private int panelHeight(Panel p) {
        int h = 22 + p.mods.length * 24 + 4;
        for (Mod m : p.mods) {
            if (m.name.equals(expandedModule)) h += settingsHeight(m.name) + 4;
        }
        return h;
    }

    private void startHudDrag(HudElement e) {
        draggingHud = e;
        hudDragOffX = (int) (rawClickX - e.x);
        hudDragOffY = (int) (rawClickY - e.y);
    }

    private void adjustScale(HudElement e, float delta) {
        float s = e.scale + delta;
        if (s < 0.5f) s = 0.5f;
        if (s > 3.0f) s = 3.0f;
        e.scale = Math.round(s * 10f) / 10f;
        e.save();
        UiConfig.save();
    }

    private static String keyName(int keyCode) {
        if (keyCode <= 0) return "NONE";
        String name = GLFW.glfwGetKeyName(keyCode, 0);
        if (name != null) return name.toUpperCase(Locale.ROOT);
        return switch (keyCode) {
            case GLFW.GLFW_KEY_SPACE -> "SPACE";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "LSHIFT";
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RSHIFT";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "LCTRL";
            case GLFW.GLFW_KEY_LEFT_ALT -> "LALT";
            case GLFW.GLFW_KEY_TAB -> "TAB";
            default -> "KEY " + keyCode;
        };
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        regions.clear();
        hudRegion = null;

        final float s = ui();
        final int mx = (int) (mouseX / s);
        final int my = (int) (mouseY / s);

        NanoVGRenderer.beginFrame();
        try {
            NanoVGRenderer.roundedRect(0, 0, this.width, this.height, 0f, 0xAA000000);

            final HudElement target = expandedHud();
            if (target != null && target.w > 0) {
                hudRegion = new Region(target.x, target.y, target.w, target.h, b -> {
                    if (b == 0 && target.visible) startHudDrag(target);
                });
                NanoVGRenderer.border(target.x - 1, target.y - 1, target.w + 2, target.h + 2,
                        3f, 1.5f, accent());
            }

            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 9, 0x80FFFFFF,
                    10, this.height - 12,
                    "Phantom Client   |   Left-click: on/off   |   Right-click: settings",
                    NanoVGRenderer.ALIGN_LEFT);

            NanoVGRenderer.pushScale(s);
            for (Panel p : panels) renderPanel(p, mx, my);
            NanoVGRenderer.popScale();
        } finally {
            NanoVGRenderer.endFrame();
        }
    }

    private void renderPanel(Panel p, int mouseX, int mouseY) {
        int h = panelHeight(p);

        NanoVGRenderer.shadow(p.x, p.y, p.width, h, 6f, 8f, 0x80000000);
        NanoVGRenderer.roundedRect(p.x, p.y, p.width, h, 6f, COL_BG);
        NanoVGRenderer.roundedRect(p.x, p.y, p.width, 22, 6f, COL_HEADER);
        NanoVGRenderer.roundedRect(p.x, p.y + 21, p.width, 1, 0f, COL_HEADER_LINE);

        NanoVGRenderer.text(NanoVGRenderer.fontMed(), 13, COL_TEXT,
                p.x + 10, p.y + 12, p.title, NanoVGRenderer.ALIGN_LEFT);
        NanoVGRenderer.roundedRect(p.x + p.width - 14, p.y + 11, 8, 1.5f, 0.75f, 0xCCFFFFFF);

        regions.add(new Region(p.x, p.y, p.width, h, b -> {}));
        regions.add(new Region(p.x, p.y, p.width, 22, b -> {
            if (b == 0) {
                draggingPanel = p;
                dragOffsetX = (int) (clickX - p.x);
                dragOffsetY = (int) (clickY - p.y);
            }
        }));

        int rowY = p.y + 24;
        for (Mod m : p.mods) {
            renderRow(p, m, rowY, mouseX, mouseY);
            rowY += 24;
            if (m.name.equals(expandedModule)) {
                rowY = renderSettings(p, m, rowY, mouseX, mouseY);
            }
        }
    }

    private void renderRow(Panel p, Mod m, int rowY, int mouseX, int mouseY) {
        boolean hovered = mouseX >= p.x + 2 && mouseX <= p.x + p.width - 2
                && mouseY >= rowY && mouseY <= rowY + 22;
        boolean on = m.toggleable && isOn(m.name);
        boolean expanded = m.name.equals(expandedModule);
        int acc = accent();

        if (hovered) NanoVGRenderer.roundedRect(p.x + 2, rowY, p.width - 4, 22, 3f, COL_ROW_HOVER);
        if (on) {
            NanoVGRenderer.roundedRect(p.x + 2, rowY, p.width - 4, 22, 3f, NanoVGRenderer.withAlpha(acc, 0x23));
            NanoVGRenderer.roundedRect(p.x + 2, rowY + 2, 2, 18, 1f, acc);
        }
        if (expanded) {
            NanoVGRenderer.border(p.x + 2, rowY, p.width - 4, 22, 3f, 1f, NanoVGRenderer.withAlpha(acc, 0x90));
        }

        NanoVGRenderer.text(NanoVGRenderer.fontReg(), 11,
                (on || !m.toggleable) ? COL_TEXT : COL_TEXT_DIM,
                p.x + 12, rowY + 12, m.name, NanoVGRenderer.ALIGN_LEFT);

        if (m.toggleable) {
            drawPill(p.x + p.width - 26, rowY + 6, on);
            float dx = p.x + p.width - 38;
            for (int i = 0; i < 3; i++) {
                NanoVGRenderer.roundedRect(dx + i * 3.5f, rowY + 10.5f, 1.5f, 1.5f, 0.75f, 0x80FFFFFF);
            }
        } else {
            NanoVGRenderer.text(NanoVGRenderer.fontMed(), 12, COL_TEXT_DIM,
                    p.x + p.width - 14, rowY + 12, ">", NanoVGRenderer.ALIGN_CENTER);
        }

        regions.add(new Region(p.x + 2, rowY, p.width - 4, 22, b -> onRowClick(m, b)));
    }
    private void drawPill(float x, float y, boolean on) {
        float pillW = 20, pillH = 10;
        NanoVGRenderer.roundedRect(x, y, pillW, pillH, pillH / 2f, on ? accent() : 0xFF373B47);
        float thumbX = on ? x + pillW - pillH : x + 2;
        NanoVGRenderer.roundedRect(thumbX, y + 2, pillH - 4, pillH - 4, (pillH - 4) / 2f, 0xFFFFFFFF);
    }

    private void drawButton(float x, float y, float w, float h, String label,
                            int base, int hover, int textColor, int mx, int my, IntConsumer action) {
        boolean hov = mx >= x && mx <= x + w && my >= y && my <= y + h;
        NanoVGRenderer.roundedRect(x, y, w, h, 3f, hov ? hover : base);
        NanoVGRenderer.text(NanoVGRenderer.fontMed(), 10, textColor,
                x + w / 2f, y + h / 2f, label, NanoVGRenderer.ALIGN_CENTER);
        regions.add(new Region(x, y, w, h, action));
    }

    private int renderSettings(Panel p, Mod m, int rowY, int mx, int my) {
        int sx = p.x + 6;
        int sw = p.width - 12;
        int sh = settingsHeight(m.name);

        NanoVGRenderer.roundedRect(sx, rowY, sw, sh, 4f, COL_SETTINGS_BG);
        regions.add(new Region(sx, rowY, sw, sh, b -> {}));

        int y = rowY + 4;
        int acc = accent();

        if ("Butterfly Knife".equals(m.name)) {
            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                    sx + 6, y + 11, "Skin", NanoVGRenderer.ALIGN_LEFT);
            int skinIdx = MathHelper.clamp(SpooferConfig.butterflySkin, 0, PhantomVisuals.KNIFE_SKIN_NAMES.length - 1);
            drawButton(sx + sw - 74, y + 2, 68, 18, PhantomVisuals.KNIFE_SKIN_NAMES[skinIdx],
                    0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my,
                    b -> {
                        if (b == 0) {
                            SpooferConfig.butterflySkin = (SpooferConfig.butterflySkin + 1) % PhantomVisuals.KNIFE_SKIN_NAMES.length;
                            PhantomConfig.save();
                        }
                    });
            y += 24;

            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                    sx + 6, y + 11, "Speed", NanoVGRenderer.ALIGN_LEFT);
            float sPlusX = sx + sw - 22;
            float sMinusX = sPlusX - 54;
            drawButton(sMinusX, y + 3, 16, 16, "-", 0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my, b -> {
                if (b == 0) {
                    SpooferConfig.butterflySpeed = Math.max(0.4f, Math.round((SpooferConfig.butterflySpeed - 0.2f) * 10f) / 10f);
                    PhantomConfig.save();
                }
            });
            NanoVGRenderer.text(NanoVGRenderer.fontMed(), 9, COL_TEXT,
                    sPlusX - 19, y + 11, String.format(Locale.ROOT, "%.1fx", SpooferConfig.butterflySpeed),
                    NanoVGRenderer.ALIGN_CENTER);
            drawButton(sPlusX, y + 3, 16, 16, "+", 0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my, b -> {
                if (b == 0) {
                    SpooferConfig.butterflySpeed = Math.min(2.5f, Math.round((SpooferConfig.butterflySpeed + 0.2f) * 10f) / 10f);
                    PhantomConfig.save();
                }
            });
            y += 24;

            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                    sx + 6, y + 11, "Size", NanoVGRenderer.ALIGN_LEFT);
            float szPlusX = sx + sw - 22;
            float szMinusX = szPlusX - 54;
            drawButton(szMinusX, y + 3, 16, 16, "-", 0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my, b -> {
                if (b == 0) {
                    SpooferConfig.butterflyScale = Math.max(0.4f, Math.round((SpooferConfig.butterflyScale - 0.1f) * 10f) / 10f);
                    PhantomConfig.save();
                }
            });
            NanoVGRenderer.text(NanoVGRenderer.fontMed(), 9, COL_TEXT,
                    szPlusX - 19, y + 11, String.format(Locale.ROOT, "%.1fx", SpooferConfig.butterflyScale),
                    NanoVGRenderer.ALIGN_CENTER);
            drawButton(szPlusX, y + 3, 16, 16, "+", 0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my, b -> {
                if (b == 0) {
                    SpooferConfig.butterflyScale = Math.min(1.6f, Math.round((SpooferConfig.butterflyScale + 0.1f) * 10f) / 10f);
                    PhantomConfig.save();
                }
            });
            y += 24;

            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                    sx + 6, y + 11, "Spin Key", NanoVGRenderer.ALIGN_LEFT);
            String bindText = bindingButterflyKey ? "Press key..." : keyName(SpooferConfig.butterflySpinKey);
            drawButton(sx + sw - 58, y + 2, 52, 18, bindText,
                    bindingButterflyKey ? acc : 0xFF1F2430,
                    0xFF2A2F3B,
                    bindingButterflyKey ? 0xFF101014 : COL_TEXT, mx, my,
                    b -> { if (b == 0) bindingButterflyKey = !bindingButterflyKey; });
            y += 24;

            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                    sx + 6, y + 11, "Always visible", NanoVGRenderer.ALIGN_LEFT);
            drawPill(sx + sw - 26, y + 6, SpooferConfig.butterflyAlwaysShow);
            regions.add(new Region(sx + 2, y, sw - 4, 22, b -> {
                if (b == 0) {
                    SpooferConfig.butterflyAlwaysShow = !SpooferConfig.butterflyAlwaysShow;
                    PhantomConfig.save();
                }
            }));
            y += 24;

            drawButton(sx + 6, y, sw - 12, 18, "Test Spin", acc, 0xFF7C96FF, 0xFFFFFFFF, mx, my,
                    b -> { if (b == 0) PhantomVisuals.triggerButterflySpin(); });
        } else if ("Custom FOV".equals(m.name)) {
            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                    sx + 6, y + 11, "FOV", NanoVGRenderer.ALIGN_LEFT);
            float fPlusX = sx + sw - 22;
            float fMinusX = fPlusX - 58;
            drawButton(fMinusX, y + 3, 16, 16, "-", 0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my, b -> {
                if (b == 0) {
                    SpooferConfig.customFovValue = Math.max(50.0f, SpooferConfig.customFovValue - 10.0f);
                    PhantomConfig.save();
                }
            });
            NanoVGRenderer.text(NanoVGRenderer.fontMed(), 9, COL_TEXT,
                    fPlusX - 21, y + 11, Math.round(SpooferConfig.customFovValue) + "",
                    NanoVGRenderer.ALIGN_CENTER);
            drawButton(fPlusX, y + 3, 16, 16, "+", 0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my, b -> {
                if (b == 0) {
                    SpooferConfig.customFovValue = Math.min(175.0f, SpooferConfig.customFovValue + 10.0f);
                    PhantomConfig.save();
                }
            });
            y += 24;

            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                    sx + 6, y + 11, "Stretch", NanoVGRenderer.ALIGN_LEFT);
            float stPlusX = sx + sw - 22;
            float stMinusX = stPlusX - 58;
            drawButton(stMinusX, y + 3, 16, 16, "-", 0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my, b -> {
                if (b == 0) {
                    SpooferConfig.fovStretch = Math.max(0.0f, Math.round((SpooferConfig.fovStretch - 0.1f) * 10f) / 10f);
                    PhantomConfig.save();
                }
            });
            NanoVGRenderer.text(NanoVGRenderer.fontMed(), 9, COL_TEXT,
                    stPlusX - 21, y + 11, String.format(Locale.ROOT, "%.1fx", SpooferConfig.fovStretch),
                    NanoVGRenderer.ALIGN_CENTER);
            drawButton(stPlusX, y + 3, 16, 16, "+", 0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my, b -> {
                if (b == 0) {
                    SpooferConfig.fovStretch = Math.min(1.5f, Math.round((SpooferConfig.fovStretch + 0.1f) * 10f) / 10f);
                    PhantomConfig.save();
                }
            });

        } else if ("Custom Sky".equals(m.name)) {
            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                    sx + 6, y + 11, "Sky Mode", NanoVGRenderer.ALIGN_LEFT);
            int skyIdx = MathHelper.clamp(SpooferConfig.skyMode, 0, PhantomVisuals.SKY_MODE_NAMES.length - 1);
            drawButton(sx + sw - 74, y + 2, 68, 18, PhantomVisuals.SKY_MODE_NAMES[skyIdx],
                    0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my,
                    b -> {
                        if (b == 0) {
                            SpooferConfig.skyMode = (SpooferConfig.skyMode + 1) % PhantomVisuals.SKY_MODE_NAMES.length;
                            PhantomConfig.save();
                        }
                    });
            y += 24;

            if (SpooferConfig.skyMode == 0) {
                y = renderColorRow(sx, sw, y, "Top", SpooferConfig.skyColorTop, mx, my, col -> {
                    SpooferConfig.skyColorTop = col;
                    PhantomConfig.save();
                });
                y = renderColorRow(sx, sw, y, "Mid", SpooferConfig.skyColorMid, mx, my, col -> {
                    SpooferConfig.skyColorMid = col;
                    PhantomConfig.save();
                });
                renderColorRow(sx, sw, y, "Low", SpooferConfig.skyColorBot, mx, my, col -> {
                    SpooferConfig.skyColorBot = col;
                    PhantomConfig.save();
                });
            }

        } else if ("Custom Skin".equals(m.name)) {
            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                    sx + 6, y + 11, "Model", NanoVGRenderer.ALIGN_LEFT);
            int skinIdx = MathHelper.clamp(SpooferConfig.customSkinModel, 0, CustomSkinRenderer.SKIN_NAMES.length - 1);
            drawButton(sx + sw - 82, y + 2, 76, 18, CustomSkinRenderer.SKIN_NAMES[skinIdx],
                    0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my,
                    b -> {
                        if (b == 0) {
                            SpooferConfig.customSkinModel = (SpooferConfig.customSkinModel + 1) % CustomSkinRenderer.SKIN_NAMES.length;
                            PhantomConfig.save();
                        }
                    });

        } else if ("Hand Aura".equals(m.name) || "Floating Relics".equals(m.name) || "Trail".equals(m.name)) {
            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 8, COL_TEXT_DIM,
                    sx + 6, y + 11, "Uses active Client Theme color", NanoVGRenderer.ALIGN_LEFT);
        } else if ("Custom FOV".equals(m.name)) {
            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                    sx + 6, y + 11, "FOV", NanoVGRenderer.ALIGN_LEFT);
            float fPlusX = sx + sw - 22;
            float fMinusX = fPlusX - 58;
            drawButton(fMinusX, y + 3, 16, 16, "-", 0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my, b -> {
                if (b == 0) {
                    SpooferConfig.customFovValue = Math.max(50.0f, SpooferConfig.customFovValue - 10.0f);
                    PhantomConfig.save();
                }
            });
            NanoVGRenderer.text(NanoVGRenderer.fontMed(), 9, COL_TEXT,
                    fPlusX - 21, y + 11, Math.round(SpooferConfig.customFovValue) + "",
                    NanoVGRenderer.ALIGN_CENTER);
            drawButton(fPlusX, y + 3, 16, 16, "+", 0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my, b -> {
                if (b == 0) {
                    SpooferConfig.customFovValue = Math.min(175.0f, SpooferConfig.customFovValue + 10.0f);
                    PhantomConfig.save();
                }
            });
            y += 24;

            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                    sx + 6, y + 11, "Stretch", NanoVGRenderer.ALIGN_LEFT);
            float stPlusX = sx + sw - 22;
            float stMinusX = stPlusX - 58;
            drawButton(stMinusX, y + 3, 16, 16, "-", 0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my, b -> {
                if (b == 0) {
                    SpooferConfig.fovStretch = Math.max(0.0f, Math.round((SpooferConfig.fovStretch - 0.1f) * 10f) / 10f);
                    PhantomConfig.save();
                }
            });
            NanoVGRenderer.text(NanoVGRenderer.fontMed(), 9, COL_TEXT,
                    stPlusX - 21, y + 11, String.format(Locale.ROOT, "%.1fx", SpooferConfig.fovStretch),
                    NanoVGRenderer.ALIGN_CENTER);
            drawButton(stPlusX, y + 3, 16, 16, "+", 0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my, b -> {
                if (b == 0) {
                    SpooferConfig.fovStretch = Math.min(1.5f, Math.round((SpooferConfig.fovStretch + 0.1f) * 10f) / 10f);
                    PhantomConfig.save();
                }
            });

        } else if ("Custom Sky".equals(m.name)) {
            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                    sx + 6, y + 11, "Sky Mode", NanoVGRenderer.ALIGN_LEFT);
            int skyIdx = MathHelper.clamp(SpooferConfig.skyMode, 0, PhantomVisuals.SKY_MODE_NAMES.length - 1);
            drawButton(sx + sw - 74, y + 2, 68, 18, PhantomVisuals.SKY_MODE_NAMES[skyIdx],
                    0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my,
                    b -> {
                        if (b == 0) {
                            SpooferConfig.skyMode = (SpooferConfig.skyMode + 1) % PhantomVisuals.SKY_MODE_NAMES.length;
                            PhantomConfig.save();
                        }
                    });
            y += 24;

            if (SpooferConfig.skyMode == 0) {
                y = renderColorRow(sx, sw, y, "Top", SpooferConfig.skyColorTop, mx, my, col -> {
                    SpooferConfig.skyColorTop = col;
                    PhantomConfig.save();
                });
                y = renderColorRow(sx, sw, y, "Mid", SpooferConfig.skyColorMid, mx, my, col -> {
                    SpooferConfig.skyColorMid = col;
                    PhantomConfig.save();
                });
                renderColorRow(sx, sw, y, "Low", SpooferConfig.skyColorBot, mx, my, col -> {
                    SpooferConfig.skyColorBot = col;
                    PhantomConfig.save();
                });
            }

        } else if ("Custom Skin".equals(m.name)) {
            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                    sx + 6, y + 11, "Model", NanoVGRenderer.ALIGN_LEFT);
            int skinIdx = MathHelper.clamp(SpooferConfig.customSkinModel, 0, CustomSkinRenderer.SKIN_NAMES.length - 1);
            drawButton(sx + sw - 82, y + 2, 76, 18, CustomSkinRenderer.SKIN_NAMES[skinIdx],
                    0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my,
                    b -> {
                        if (b == 0) {
                            SpooferConfig.customSkinModel = (SpooferConfig.customSkinModel + 1) % CustomSkinRenderer.SKIN_NAMES.length;
                            PhantomConfig.save();
                        }
                    });

        } else if ("Hand Aura".equals(m.name) || "Floating Relics".equals(m.name) || "Trail".equals(m.name)) {
            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 8, COL_TEXT_DIM,
                    sx + 6, y + 11, "Uses active Client Theme color", NanoVGRenderer.ALIGN_LEFT);
        } else if ("Spoofer".equals(m.name)) {
            y = renderInput(sx + 6, y, sw - 12, "Name",
                    SpooferConfig.spoofName != null ? SpooferConfig.spoofName : "ab0dee", "Name", mx, my);
            y = renderInput(sx + 6, y, sw - 12, "Money",
                    MoneyFormatter.formatScoreboard(SpooferConfig.spoofedBalance), "Money", mx, my);
            y = renderInput(sx + 6, y, sw - 12, "Days",
                    SpooferConfig.spoofPlaytimeDays, "Days", mx, my);
            y = renderInput(sx + 6, y, sw - 12, "Hours",
                    SpooferConfig.spoofPlaytimeHours, "Hours", mx, my);
            drawButton(sx + 6, y, sw - 12, 20, "Apply", acc, 0xFF7C96FF, 0xFFFFFFFF, mx, my,
                    b -> { if (b == 0) ConfigManager.save(); });

        } else if ("Fake Elytra".equals(m.name)) {
            renderInput(sx + 6, y, sw - 12, "Price",
                    MoneyFormatter.formatScoreboard(SpooferConfig.elytraPrice), "Price", mx, my);

        } else if ("Watermark".equals(m.name) || "Coords".equals(m.name)) {
            HudElement e = findHud(hudId(m.name));
            if (e == null) {
                NanoVGRenderer.text(NanoVGRenderer.fontReg(), 9, COL_TEXT_DIM,
                        sx + 6, y + 12, "Close and reopen the menu", NanoVGRenderer.ALIGN_LEFT);
            } else {
                NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                        sx + 6, y + 11, "Scale", NanoVGRenderer.ALIGN_LEFT);
                float plusX = sx + sw - 24;
                float minusX = plusX - 64;
                drawButton(minusX, y + 3, 18, 18, "-", 0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my,
                        b -> { if (b == 0) adjustScale(e, -0.1f); });
                NanoVGRenderer.text(NanoVGRenderer.fontMed(), 10, COL_TEXT,
                        plusX - 23, y + 12, String.format(Locale.ROOT, "%.1fx", e.scale),
                        NanoVGRenderer.ALIGN_CENTER);
                drawButton(plusX, y + 3, 18, 18, "+", 0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my,
                        b -> { if (b == 0) adjustScale(e, 0.1f); });

                NanoVGRenderer.text(NanoVGRenderer.fontReg(), 8, COL_TEXT_DIM,
                        sx + 6, y + 33,
                        e.visible ? "Drag the HUD on screen to move it" : "Turn this module on to move it",
                        NanoVGRenderer.ALIGN_LEFT);
            }
        } else if ("Theme".equals(m.name)) {
            int colW = (sw - 18) / 2;
            for (int i = 0; i < THEME_NAMES.length; i++) {
                final int idx = i;
                int col = i % 2, row = i / 2;
                float bx = sx + 6 + col * (colW + 6);
                float by = y + row * 24;
                boolean sel = SpooferConfig.theme == i;
                drawButton(bx, by, colW, 18, THEME_NAMES[i],
                        sel ? THEME_COLORS[i] : 0xFF1F2430,
                        sel ? THEME_COLORS[i] : 0xFF2A2F3B,
                        sel ? 0xFF101014 : COL_TEXT, mx, my,
                        b -> {
                            if (b == 0) {
                                SpooferConfig.theme = idx;
                                UiConfig.theme().accent = THEME_COLORS[idx];
                                ConfigManager.save();
                                UiConfig.save();
                            }
                        });
            }

        } else if ("Settings".equals(m.name)) {
            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                    sx + 6, y + 11, "Sound effects", NanoVGRenderer.ALIGN_LEFT);
            drawPill(sx + sw - 26, y + 6, SpooferConfig.soundEnabled);
            regions.add(new Region(sx + 2, y, sw - 4, 22, b -> {
                if (b == 0) {
                    SpooferConfig.soundEnabled = !SpooferConfig.soundEnabled;
                    ConfigManager.save();
                }
            }));
            y += 24;

            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                    sx + 6, y + 11, "Menu scale", NanoVGRenderer.ALIGN_LEFT);
            float mPlusX = sx + sw - 24;
            float mMinusX = mPlusX - 64;
            drawButton(mMinusX, y + 3, 18, 18, "-", 0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my,
                    b -> { if (b == 0) adjustMenuScale(-0.1f); });
            NanoVGRenderer.text(NanoVGRenderer.fontMed(), 10, COL_TEXT,
                    mPlusX - 23, y + 12, String.format(Locale.ROOT, "%.1fx", ui()),
                    NanoVGRenderer.ALIGN_CENTER);
            drawButton(mPlusX, y + 3, 18, 18, "+", 0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my,
                    b -> { if (b == 0) adjustMenuScale(0.1f); });
            y += 24;

            drawButton(sx + 6, y, sw - 12, 20, "Reset HUD & Panel positions",
                    0xFF1F2430, 0xFF2A2F3B, COL_TEXT, mx, my, b -> {
                        if (b == 0) {
                            int n = 0;
                            for (HudElement e : HudEditorScreen.ELEMENTS) {
                                e.x = 20;
                                e.y = 20 + n * 40;
                                e.scale = 1f;
                                e.save();
                                n++;
                            }
                            layoutPanels();
                            UiConfig.save();
                        }
                    });
        }

        return rowY + sh + 4;
    }
    private int renderColorRow(int sx, int sw, int y, String label, int currentColor, int mx, int my, IntConsumer onPick) {
        NanoVGRenderer.text(NanoVGRenderer.fontReg(), 9, COL_TEXT_DIM,
                sx + 6, y + 11, label, NanoVGRenderer.ALIGN_LEFT);

        float startX = sx + sw - (SKY_MIX_SWATCHES.length * 12) - 4;
        for (int i = 0; i < SKY_MIX_SWATCHES.length; i++) {
            final int col = SKY_MIX_SWATCHES[i];
            float bx = startX + i * 12;
            float by = y + 5;
            NanoVGRenderer.roundedRect(bx, by, 10, 10, 2f, col);
            if ((col & 0x00FFFFFF) == (currentColor & 0x00FFFFFF)) {
                NanoVGRenderer.border(bx - 1, by - 1, 12, 12, 2f, 1f, 0xFFFFFFFF);
            }
            regions.add(new Region(bx, by, 10, 10, b -> {
                if (b == 0) onPick.accept(col);
            }));
        }
        return y + 24;
    }

    private int renderInput(int x, int y, int w, String label, String value, String field, int mx, int my) {
        boolean focused = field.equals(activeInput);
        int boxY = y + 6;
        int boxH = 16;
        boolean hovered = mx >= x && mx <= x + w && my >= boxY && my <= boxY + boxH;

        NanoVGRenderer.text(NanoVGRenderer.fontReg(), 8, COL_TEXT_DIM,
                x + 1, y + 4, label, NanoVGRenderer.ALIGN_LEFT);

        NanoVGRenderer.roundedRect(x, boxY, w, boxH, 3f, COL_INPUT_BG);
        NanoVGRenderer.border(x, boxY, w, boxH, 3f, 1f,
                focused ? accent() : (hovered ? 0xFF3A3F4D : COL_INPUT_BORDER));

        String display = focused ? inputBuffer : (value != null ? value : "");
        NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                x + 5, boxY + boxH / 2f, display, NanoVGRenderer.ALIGN_LEFT);

        if (focused && (System.currentTimeMillis() / 500) % 2 == 0) {
            float tw = NanoVGRenderer.textWidth(NanoVGRenderer.fontReg(), 10, inputBuffer);
            NanoVGRenderer.roundedRect(x + 5 + tw + 1, boxY + 3, 1, boxH - 6, 0f, accent());
        }

        final String current = value != null ? value : "";
        regions.add(new Region(x, boxY, w, boxH, b -> {
            if (b == 0) {
                activeInput = field;
                inputBuffer = current;
            }
        }));

        return boxY + boxH + 2;
    }

    private void commitInput() {
        if (activeInput == null) return;
        switch (activeInput) {
            case "Name" -> SpooferConfig.spoofName = inputBuffer.trim();
            case "Money" -> {
                double parsed = MoneyFormatter.parseInput(inputBuffer);
                if (parsed >= 0) SpooferConfig.spoofedBalance = parsed;
            }
            case "Days" -> SpooferConfig.spoofPlaytimeDays = inputBuffer.trim();
            case "Hours" -> SpooferConfig.spoofPlaytimeHours = inputBuffer.trim();
            case "Price" -> {
                double parsed = MoneyFormatter.parseInput(inputBuffer);
                if (parsed > 0) SpooferConfig.elytraPrice = parsed;
            }
            default -> { }
        }
        ConfigManager.save();
    }
    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double rawX = click.x(), rawY = click.y();
        int btn = click.button();
        float s = ui();
        double mx = rawX / s, my = rawY / s;

        if (activeInput != null) {
            commitInput();
            activeInput = null;
        }

        clickX = mx;
        clickY = my;
        rawClickX = rawX;
        rawClickY = rawY;

        for (int i = regions.size() - 1; i >= 0; i--) {
            Region r = regions.get(i);
            if (r.contains(mx, my)) {
                r.action.accept(btn);
                return true;
            }
        }
        if (hudRegion != null && hudRegion.contains(rawX, rawY)) {
            hudRegion.action.accept(btn);
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (draggingPanel != null) {
            float s = ui();
            draggingPanel.x = (int) (click.x() / s - dragOffsetX);
            draggingPanel.y = (int) (click.y() / s - dragOffsetY);
            return true;
        }
        if (draggingHud != null) {
            int nx = (int) (click.x() - hudDragOffX);
            int ny = (int) (click.y() - hudDragOffY);
            int maxX = Math.max(0, this.width - Math.max(draggingHud.w, 1));
            int maxY = Math.max(0, this.height - Math.max(draggingHud.h, 1));
            draggingHud.x = Math.max(0, Math.min(nx, maxX));
            draggingHud.y = Math.max(0, Math.min(ny, maxY));
            return true;
        }
        return super.mouseDragged(click, dx, dy);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (draggingPanel != null) {
            savePanelPositions();
        }
        if (draggingHud != null) {
            draggingHud.save();
            UiConfig.save();
        }
        draggingHud = null;
        draggingPanel = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyInput input) {
        int key = input.key();

        if (bindingButterflyKey) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                SpooferConfig.butterflySpinKey = -1;
            } else {
                SpooferConfig.butterflySpinKey = key;
            }
            bindingButterflyKey = false;
            PhantomConfig.save();
            return true;
        }

        if (activeInput != null) {
            if (key == GLFW.GLFW_KEY_BACKSPACE) {
                if (!inputBuffer.isEmpty()) inputBuffer = inputBuffer.substring(0, inputBuffer.length() - 1);
                return true;
            }
            if (key == GLFW.GLFW_KEY_ENTER) {
                commitInput();
                activeInput = null;
                return true;
            }
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                activeInput = null;
                return true;
            }
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean charTyped(net.minecraft.client.input.CharInput input) {
        if (activeInput != null) {
            int cp = input.codepoint();
            if (cp >= 32 && cp < 127) {
                if (inputBuffer.length() < 32) inputBuffer += (char) cp;
            }
            return true;
        }
        return super.charTyped(input);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
