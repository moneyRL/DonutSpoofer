package com.donutspoofer;

import com.donutspoofer.ui.NanoVGRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class SpooferScreen extends Screen {

    private static class Panel {
        String title;
        int x, y;
        final int width = 165;
        String[] modules;
    }

    private Panel[] panels;
    private String expandedModule = null;
    private String activeInput = null;
    private String inputBuffer = "";

    private Panel draggingPanel;
    private int dragOffsetX, dragOffsetY;

    // Colors (Meteor/Anubis palette)
    private static final int COL_BG           = 0xEB14161B;
    private static final int COL_HEADER       = 0xFA0F1115;
    private static final int COL_HEADER_LINE  = 0x12FFFFFF;
    private static final int COL_TEXT         = 0xFFFFFFFF;
    private static final int COL_TEXT_DIM     = 0xFF9099A8;
    private static final int COL_ROW_HOVER    = 0x0CFFFFFF;
    private static final int COL_ROW_ON_TINT  = 0x236E8CFF;
    private static final int COL_ACCENT       = 0xFF6E8CFF;
    private static final int COL_SETTINGS_BG  = 0xF00D0E12;
    private static final int COL_INPUT_BG     = 0xFF0A0B0F;
    private static final int COL_INPUT_BORDER = 0xFF262A35;
    private static final int COL_INPUT_FOCUS  = 0xFF6E8CFF;

    private static final String[] THEME_NAMES = {
            "Amethyst", "Azure", "Crimson", "Ember", "Winter", "Gold", "Prism"
    };
    private static final int[] THEME_COLORS = {
            0xFFB388FF, 0xFF38BDF8, 0xFFFF6B81, 0xFFFBBF24, 0xFFBAE6FD, 0xFFF5C26B, 0xFFE879F9
    };

    public SpooferScreen() {
        super(Text.literal("Lumen Client"));
    }

    @Override
    protected void init() {
        super.init();
        panels = new Panel[] {
                makePanel("Visual", 30, 30, new String[]{"Spoofer", "Fake Elytra", "Fullbright", "Custom Glint"}),
                makePanel("Donut", 205, 30, new String[]{"Fake /bal", "Fake /pay"}),
                makePanel("Client", 380, 30, new String[]{"Settings", "Theme"})
        };
    }

    private Panel makePanel(String title, int x, int y, String[] modules) {
        Panel p = new Panel();
        p.title = title; p.x = x; p.y = y; p.modules = modules;
        return p;
    }

    private boolean hasSettings(String mod) {
        return "Spoofer".equals(mod) || "Theme".equals(mod);
    }

    private boolean isEnabled(String mod) {
        return switch (mod) {
            case "Spoofer" -> SpooferConfig.enabled;
            case "Fake Elytra" -> SpooferConfig.fakeElytra;
            case "Settings" -> SpooferConfig.soundEnabled;
            default -> false;
        };
    }

    private void toggle(String mod) {
        switch (mod) {
            case "Spoofer" -> SpooferConfig.enabled = !SpooferConfig.enabled;
            case "Fake Elytra" -> SpooferConfig.fakeElytra = !SpooferConfig.fakeElytra;
            case "Settings" -> SpooferConfig.soundEnabled = !SpooferConfig.soundEnabled;
        }
        ConfigManager.save();
    }

    private int panelHeight(Panel p) {
        int h = 22 + p.modules.length * 24 + 4;
        for (String mod : p.modules) {
            if (mod.equals(expandedModule)) {
                if ("Spoofer".equals(mod)) h += 4 * 24 + 26 + 6;
                if ("Theme".equals(mod))   h += 4 * 24 + 6;
            }
        }
        return h;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        NanoVGRenderer.beginFrame();
        try {
            // Full-screen dim
            NanoVGRenderer.roundedRect(0, 0, this.width, this.height, 0f, 0xAA000000);

            for (Panel p : panels) renderPanel(p, mouseX, mouseY);

            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 9, 0x80FFFFFF,
                    10, this.height - 12, "Lumen Client", NanoVGRenderer.ALIGN_LEFT);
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

        // Chevron
        NanoVGRenderer.roundedRect(p.x + p.width - 14, p.y + 11, 8, 1.5f, 0.75f, 0xCCFFFFFF);

        int rowY = p.y + 24;
        for (String mod : p.modules) {
            boolean hovered = mouseX >= p.x + 2 && mouseX <= p.x + p.width - 2
                    && mouseY >= rowY && mouseY <= rowY + 22;
            boolean on = isEnabled(mod);

            if (hovered) NanoVGRenderer.roundedRect(p.x + 2, rowY, p.width - 4, 22, 3f, COL_ROW_HOVER);
            if (on)      NanoVGRenderer.roundedRect(p.x + 2, rowY, p.width - 4, 22, 3f, COL_ROW_ON_TINT);
            if (on)      NanoVGRenderer.roundedRect(p.x + 2, rowY + 2, 2, 18, 1f, COL_ACCENT);

            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 11,
                    on ? COL_TEXT : COL_TEXT_DIM,
                    p.x + 12, rowY + 12, mod, NanoVGRenderer.ALIGN_LEFT);

            // Pill toggle
            int pillX = p.x + p.width - 26;
            int pillY = rowY + 6;
            int pillW = 20, pillH = 10;
            NanoVGRenderer.roundedRect(pillX, pillY, pillW, pillH, pillH / 2f,
                    on ? COL_ACCENT : 0xFF373B47);
            float thumbX = on ? pillX + pillW - pillH : pillX + 2;
            NanoVGRenderer.roundedRect(thumbX, pillY + 2, pillH - 4, pillH - 4, (pillH - 4) / 2f, 0xFFFFFFFF);

            rowY += 24;

            if (mod.equals(expandedModule)) {
                if ("Spoofer".equals(mod)) rowY = renderSpooferAccordion(p, rowY, mouseX, mouseY);
                else if ("Theme".equals(mod)) rowY = renderThemeAccordion(p, rowY, mouseX, mouseY);
            }
        }
    }

    private int renderSpooferAccordion(Panel p, int rowY, int mouseX, int mouseY) {
        int sx = p.x + 6;
        int sw = p.width - 12;
        int sh = 4 * 24 + 26 + 4;

        NanoVGRenderer.roundedRect(sx, rowY, sw, sh, 4f, COL_SETTINGS_BG);

        int y = rowY + 4;
        y = renderInput(sx + 6, y, sw - 12, "Name",
                SpooferConfig.spoofName != null ? SpooferConfig.spoofName : "ab0dee",
                "Name", mouseX, mouseY);
        y = renderInput(sx + 6, y, sw - 12, "Money",
                MoneyFormatter.formatScoreboard(SpooferConfig.spoofedBalance),
                "Money", mouseX, mouseY);
        y = renderInput(sx + 6, y, sw - 12, "Days",
                SpooferConfig.spoofPlaytimeDays,
                "Days", mouseX, mouseY);
        y = renderInput(sx + 6, y, sw - 12, "Hours",
                SpooferConfig.spoofPlaytimeHours,
                "Hours", mouseX, mouseY);

        int bx = sx + 6, by = y, bw = sw - 12, bh = 20;
        boolean hov = mouseX >= bx && mouseX <= bx + bw && mouseY >= by && mouseY <= by + bh;
        NanoVGRenderer.roundedRect(bx, by, bw, bh, 4f, hov ? 0xFF7C96FF : COL_ACCENT);
        NanoVGRenderer.text(NanoVGRenderer.fontMed(), 11, 0xFFFFFFFF,
                bx + bw / 2f, by + bh / 2f, "Apply", NanoVGRenderer.ALIGN_CENTER);

        return rowY + sh + 4;
    }

    private int renderInput(int x, int y, int w, String label, String value, String field, int mx, int my) {
        boolean focused = field.equals(activeInput);
        boolean hovered = mx >= x && mx <= x + w && my >= y && my <= y + 18;

        NanoVGRenderer.text(NanoVGRenderer.fontReg(), 8, COL_TEXT_DIM,
                x + 1, y + 4, label, NanoVGRenderer.ALIGN_LEFT);

        int boxY = y + 6;
        int boxH = 16;
        NanoVGRenderer.roundedRect(x, boxY, w, boxH, 3f, COL_INPUT_BG);
        NanoVGRenderer.border(x, boxY, w, boxH, 3f, 1f,
                focused ? COL_INPUT_FOCUS : (hovered ? 0xFF3A3F4D : COL_INPUT_BORDER));

        String display = focused ? inputBuffer : value;
        NanoVGRenderer.text(NanoVGRenderer.fontReg(), 10, COL_TEXT,
                x + 5, boxY + boxH / 2f, display, NanoVGRenderer.ALIGN_LEFT);

        if (focused && (System.currentTimeMillis() / 500) % 2 == 0) {
            float tw = NanoVGRenderer.textWidth(NanoVGRenderer.fontReg(), 10, inputBuffer);
            NanoVGRenderer.roundedRect(x + 5 + tw + 1, boxY + 3, 1, boxH - 6, 0f, COL_ACCENT);
        }

        return boxY + boxH + 2;
    }

    private int renderThemeAccordion(Panel p, int rowY, int mouseX, int mouseY) {
        int sx = p.x + 6;
        int sw = p.width - 12;
        int sh = 4 * 24 + 4;

        NanoVGRenderer.roundedRect(sx, rowY, sw, sh, 4f, COL_SETTINGS_BG);

        int colW = (sw - 18) / 2;
        int startY = rowY + 4;
        for (int i = 0; i < THEME_NAMES.length; i++) {
            int col = i % 2, row = i / 2;
            int bx = sx + 6 + col * (colW + 6);
            int by = startY + row * 24;
            boolean sel = SpooferConfig.theme == i;
            boolean hov = mouseX >= bx && mouseX <= bx + colW && mouseY >= by && mouseY <= by + 18;

            NanoVGRenderer.roundedRect(bx, by, colW, 18, 3f,
                    sel ? THEME_COLORS[i] : (hov ? 0xFF2A2F3B : 0xFF1F2430));
            NanoVGRenderer.text(NanoVGRenderer.fontReg(), 9,
                    sel ? 0xFF101014 : COL_TEXT,
                    bx + colW / 2f, by + 9f, THEME_NAMES[i], NanoVGRenderer.ALIGN_CENTER);
        }

        return rowY + sh + 4;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int btn = click.button();

        // Commit input if clicking outside
        if (activeInput != null) {
            commitInput();
            activeInput = null;
        }

        // Panel drag
        for (Panel p : panels) {
            if (mx >= p.x && mx <= p.x + p.width && my >= p.y && my <= p.y + 22) {
                draggingPanel = p;
                dragOffsetX = (int) (mx - p.x);
                dragOffsetY = (int) (my - p.y);
                return true;
            }
        }

        // Module rows
        for (Panel p : panels) {
            int rowY = p.y + 24;
            for (String mod : p.modules) {
                boolean hitRow = mx >= p.x + 2 && mx <= p.x + p.width - 2
                        && my >= rowY && my <= rowY + 22;

                if (hitRow) {
                    // Pill area → toggle
                    if (mx >= p.x + p.width - 30) {
                        toggle(mod);
                        return true;
                    }
                    // Right click → toggle
                    if (btn == 1) {
                        toggle(mod);
                        return true;
                    }
                    // Left click on rest → accordion or toggle
                    if (hasSettings(mod)) {
                        expandedModule = mod.equals(expandedModule) ? null : mod;
                    } else {
                        toggle(mod);
                    }
                    return true;
                }

                rowY += 24;

                if (mod.equals(expandedModule)) {
                    int sh = "Spoofer".equals(mod) ? (4 * 24 + 26 + 4) : (4 * 24 + 4);
                    if (mx >= p.x + 6 && mx <= p.x + p.width - 6
                            && my >= rowY && my <= rowY + sh) {
                        if ("Spoofer".equals(mod)) return handleSpooferAccordionClick(p, rowY, mx, my);
                        if ("Theme".equals(mod))   return handleThemeAccordionClick(p, rowY, mx, my);
                    }
                    rowY += sh + 4;
                }
            }
        }

        return super.mouseClicked(click, doubled);
    }

    private boolean handleSpooferAccordionClick(Panel p, int rowY, double mx, double my) {
        int sx = p.x + 6;
        int sw = p.width - 12;

        String[] fields = {"Name", "Money", "Days", "Hours"};
        String[] values = {
                SpooferConfig.spoofName != null ? SpooferConfig.spoofName : "ab0dee",
                MoneyFormatter.formatScoreboard(SpooferConfig.spoofedBalance),
                SpooferConfig.spoofPlaytimeDays,
                SpooferConfig.spoofPlaytimeHours
        };

        int y = rowY + 4;
        for (int i = 0; i < 4; i++) {
            int boxY = y + 6;
            if (mx >= sx + 6 && mx <= sx + sw - 6 && my >= boxY && my <= boxY + 16) {
                activeInput = fields[i];
                inputBuffer = values[i];
                return true;
            }
            y = boxY + 16 + 2;
        }

        // Apply button
        int bx = sx + 6, by = y, bw = sw - 12, bh = 20;
        if (mx >= bx && mx <= bx + bw && my >= by && my <= by + bh) {
            ConfigManager.save();
            return true;
        }
        return false;
    }

    private boolean handleThemeAccordionClick(Panel p, int rowY, double mx, double my) {
        int sx = p.x + 6;
        int sw = p.width - 12;
        int colW = (sw - 18) / 2;
        int startY = rowY + 4;
        for (int i = 0; i < THEME_NAMES.length; i++) {
            int col = i % 2, row = i / 2;
            int bx = sx + 6 + col * (colW + 6);
            int by = startY + row * 24;
            if (mx >= bx && mx <= bx + colW && my >= by && my <= by + 18) {
                SpooferConfig.theme = i;
                ConfigManager.save();
                return true;
            }
        }
        return false;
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
        }
        ConfigManager.save();
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (draggingPanel != null) {
            draggingPanel.x = (int) (click.x() - dragOffsetX);
            draggingPanel.y = (int) (click.y() - dragOffsetY);
            return true;
        }
        return super.mouseDragged(click, dx, dy);
    }

    @Override
    public boolean mouseReleased(Click click) {
        draggingPanel = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyInput input) {
        if (activeInput != null) {
            int key = input.key();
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
