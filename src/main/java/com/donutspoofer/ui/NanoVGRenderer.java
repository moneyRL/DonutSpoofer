package com.donutspoofer.ui;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.opengl.GL33;
import org.lwjgl.system.MemoryUtil;

import java.io.File;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.lwjgl.nanovg.NanoVG.*;
import static org.lwjgl.nanovg.NanoVGGL3.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

public final class NanoVGRenderer {
    private NanoVGRenderer() {}

    private static final boolean DEBUG = false;

    private static long vg = -1L;
    private static boolean inited = false;
    private static String fReg = "sans";
    private static String fMed = "sans";
    private static String fBold = "sans";
    private static int flushCount = 0;

    private static final Map<String, Integer> images = new HashMap<>();

    private static final List<Runnable> queue = new ArrayList<>();
    private static boolean recording = false;
    private static boolean executing = false;

    private static int sProgram, sVao, sArrayBuf, sTex, sActiveTex, sFbo, sSampler;
    private static boolean sBlend, sDepth, sCull, sScissor;
    private static int sCullMode;
    private static final int[] sViewport = new int[4];

    private static final NVGColor c1 = NVGColor.create();
    private static final NVGColor c2 = NVGColor.create();
    private static final NVGPaint paint = NVGPaint.create();

    public static final int ALIGN_LEFT   = NVG_ALIGN_LEFT   | NVG_ALIGN_MIDDLE;
    public static final int ALIGN_CENTER = NVG_ALIGN_CENTER | NVG_ALIGN_MIDDLE;
    public static final int ALIGN_RIGHT  = NVG_ALIGN_RIGHT  | NVG_ALIGN_MIDDLE;

    private static void log(String s) {
        System.out.println("[Lumen] " + s);
    }

    public static void ensureInit() {
        if (inited) return;
        vg = nvgCreate(NVG_ANTIALIAS);
        if (vg == 0L || vg == -1L) throw new IllegalStateException("NanoVG failed to initialize");
        loadFonts();
        inited = true;
    }

    private static void loadFonts() {
        loadFont("lumen-reg",  "C:/Windows/Fonts/segoeui.ttf", "C:/Windows/Fonts/arial.ttf");
        loadFont("lumen-med",  "C:/Windows/Fonts/seguisb.ttf", "C:/Windows/Fonts/segoeui.ttf", "C:/Windows/Fonts/arial.ttf");
        loadFont("lumen-bold", "C:/Windows/Fonts/segoeuib.ttf", "C:/Windows/Fonts/arialbd.ttf", "C:/Windows/Fonts/segoeui.ttf");

        if (nvgFindFont(vg, "lumen-reg")  != -1) fReg  = "lumen-reg";
        if (nvgFindFont(vg, "lumen-med")  != -1) fMed  = "lumen-med";  else fMed  = fReg;
        if (nvgFindFont(vg, "lumen-bold") != -1) fBold = "lumen-bold"; else fBold = fMed;
    }

    private static void loadFont(String name, String... paths) {
        for (String path : paths) {
            try {
                File f = new File(path);
                if (!f.exists()) continue;
                byte[] bytes = Files.readAllBytes(f.toPath());
                ByteBuffer buf = MemoryUtil.memAlloc(bytes.length);
                buf.put(bytes).flip();
                if (nvgCreateFontMem(vg, name, buf, true) != -1) return;
                MemoryUtil.memFree(buf);
            } catch (Exception ignored) {}
        }
    }

    public static String fontReg()  { return fReg; }
    public static String fontMed()  { return fMed; }
    public static String fontBold() { return fBold; }

    public static void beginFrame() {
        ensureInit();
        queue.clear();
        recording = true;
    }

    public static void endFrame() {
        recording = false;
    }

    private static void submit(Runnable r) {
        if (executing) {
            r.run();
        } else if (recording) {
            queue.add(r);
        }
    }

    // Called by WindowSwapMixin right before the frame is shown on screen
    public static void flush() {
        if (queue.isEmpty() || !inited) return;

        List<Runnable> work = new ArrayList<>(queue);
        queue.clear();

        MinecraftClient mc = MinecraftClient.getInstance();
        int fbW = mc.getWindow().getFramebufferWidth();
        int fbH = mc.getWindow().getFramebufferHeight();
        float scale = (float) mc.getWindow().getScaleFactor();

        sFbo = glGetInteger(GL_FRAMEBUFFER_BINDING);
        glGetIntegerv(GL_VIEWPORT, sViewport);
        sProgram = glGetInteger(GL_CURRENT_PROGRAM);
        sVao = glGetInteger(GL_VERTEX_ARRAY_BINDING);
        sArrayBuf = glGetInteger(GL_ARRAY_BUFFER_BINDING);
        sActiveTex = glGetInteger(GL_ACTIVE_TEXTURE);

        glActiveTexture(GL_TEXTURE0);
        sTex = glGetInteger(GL_TEXTURE_BINDING_2D);
        sSampler = glGetInteger(GL33.GL_SAMPLER_BINDING);
        GL33.glBindSampler(0, 0);

        sBlend = glIsEnabled(GL_BLEND);
        sDepth = glIsEnabled(GL_DEPTH_TEST);
        sCull  = glIsEnabled(GL_CULL_FACE);
        sScissor = glIsEnabled(GL_SCISSOR_TEST);
        sCullMode = glGetInteger(GL_CULL_FACE_MODE);

        glBindFramebuffer(GL_FRAMEBUFFER, 0);
        glViewport(0, 0, fbW, fbH);
        glDisable(GL_SCISSOR_TEST);
        glColorMask(true, true, true, true);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        glDisable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
        glCullFace(GL_BACK);
        glClearStencil(0);
        glClear(GL_STENCIL_BUFFER_BIT);

        nvgBeginFrame(vg, fbW / scale, fbH / scale, scale);
        executing = true;
        try {
            for (Runnable r : work) r.run();
        } finally {
            executing = false;
        }
        nvgEndFrame(vg);

        if (DEBUG && flushCount < 3) {
            log("flush " + flushCount + " commands=" + work.size() + " glError=" + glGetError());
        }
        flushCount++;

        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, sTex);
        GL33.glBindSampler(0, sSampler);
        glActiveTexture(sActiveTex);

        glBindFramebuffer(GL_FRAMEBUFFER, sFbo);
        glViewport(sViewport[0], sViewport[1], sViewport[2], sViewport[3]);
        glUseProgram(sProgram);
        glBindVertexArray(sVao);
        glBindBuffer(GL_ARRAY_BUFFER, sArrayBuf);
        setCap(GL_BLEND, sBlend);
        setCap(GL_DEPTH_TEST, sDepth);
        setCap(GL_CULL_FACE, sCull);
        setCap(GL_SCISSOR_TEST, sScissor);
        glCullFace(sCullMode);
    }

    private static void setCap(int cap, boolean on) {
        if (on) glEnable(cap); else glDisable(cap);
    }

    // ---------------------------------------------------------------
    // Scaling: everything drawn between pushScale and popScale is scaled
    // ---------------------------------------------------------------

    public static void pushScale(float s) {
        submit(() -> {
            nvgSave(vg);
            nvgScale(vg, s, s);
        });
    }

    public static void popScale() {
        submit(() -> nvgRestore(vg));
    }

    // ---------------------------------------------------------------
    // Pictures (PNG files inside the mod jar, e.g. "/assets/donut-spoofer/textures/gui/x.png")
    // ---------------------------------------------------------------

    private static int imageId(String path) {
        Integer cached = images.get(path);
        if (cached != null) return cached;
        int id = 0;
        try (InputStream in = NanoVGRenderer.class.getResourceAsStream(path)) {
            if (in == null) {
                log("picture not found in jar: " + path);
            } else {
                byte[] bytes = in.readAllBytes();
                ByteBuffer buf = MemoryUtil.memAlloc(bytes.length);
                buf.put(bytes).flip();
                id = nvgCreateImageMem(vg, 0, buf);
                MemoryUtil.memFree(buf);
                if (id <= 0) log("picture could not be decoded: " + path);
            }
        } catch (Exception e) {
            log("picture load failed: " + e);
        }
        images.put(path, id);
        return id;
    }

    public static void drawImage(String path, float x, float y, float w, float h, float alpha) {
        submit(() -> {
            int id = imageId(path);
            if (id <= 0) return;
            nvgImagePattern(vg, x, y, w, h, 0f, id, alpha, paint);
            nvgBeginPath(vg);
            nvgRect(vg, x, y, w, h);
            nvgFillPaint(vg, paint);
            nvgFill(vg);
        });
    }

    // ---------------------------------------------------------------
    // Shapes and text
    // ---------------------------------------------------------------

    public static void arc(float cx, float cy, float radius, float startRad, float endRad,
                           float thickness, int argb) {
        submit(() -> {
            nvgBeginPath(vg);
            nvgArc(vg, cx, cy, radius, startRad, endRad, NVG_CW);
            setColor(argb, c1);
            nvgStrokeColor(vg, c1);
            nvgStrokeWidth(vg, thickness);
            nvgLineCap(vg, NVG_ROUND);
            nvgStroke(vg);
            nvgLineCap(vg, NVG_BUTT);
        });
    }

    public static void roundedRect(float x, float y, float w, float h, float radius, int argb) {
        submit(() -> {
            nvgBeginPath(vg);
            nvgRoundedRect(vg, x, y, w, h, radius);
            setColor(argb, c1);
            nvgFillColor(vg, c1);
            nvgFill(vg);
        });
    }

    public static void gradientRect(float x, float y, float w, float h, float radius, int top, int bot) {
        submit(() -> {
            nvgBeginPath(vg);
            nvgRoundedRect(vg, x, y, w, h, radius);
            setColor(top, c1);
            setColor(bot, c2);
            nvgLinearGradient(vg, x, y, x, y + h, c1, c2, paint);
            nvgFillPaint(vg, paint);
            nvgFill(vg);
        });
    }

    public static void border(float x, float y, float w, float h, float radius, float thickness, int argb) {
        submit(() -> {
            nvgBeginPath(vg);
            nvgRoundedRect(vg, x + thickness * 0.5f, y + thickness * 0.5f, w - thickness, h - thickness, radius);
            setColor(argb, c1);
            nvgStrokeColor(vg, c1);
            nvgStrokeWidth(vg, thickness);
            nvgStroke(vg);
        });
    }

    public static void shadow(float x, float y, float w, float h, float radius, float blur, int argb) {
        submit(() -> {
            nvgBeginPath(vg);
            nvgRect(vg, x - blur, y - blur, w + blur * 2f, h + blur * 2f);
            setColor(argb, c1);
            setColor(0x00000000, c2);
            nvgBoxGradient(vg, x, y, w, h, radius, blur, c1, c2, paint);
            nvgFillPaint(vg, paint);
            nvgFill(vg);
        });
    }

    public static void text(String font, float size, int argb, float x, float y, String str, int align) {
        submit(() -> {
            nvgFontFace(vg, font);
            nvgFontSize(vg, size);
            setColor(argb, c1);
            nvgFillColor(vg, c1);
            nvgTextAlign(vg, align);
            nvgText(vg, x, y, str);
        });
    }

    public static float textWidth(String font, float size, String str) {
        ensureInit();
        nvgFontFace(vg, font);
        nvgFontSize(vg, size);
        return nvgTextBounds(vg, 0, 0, str, (float[]) null);
    }

    public static void pushScissor(float x, float y, float w, float h) {
        submit(() -> nvgScissor(vg, x, y, w, h));
    }

    public static void popScissor() {
        submit(() -> nvgResetScissor(vg));
    }

    private static void setColor(int argb, NVGColor out) {
        float a = ((argb >> 24) & 0xFF) / 255f;
        float r = ((argb >> 16) & 0xFF) / 255f;
        float g = ((argb >> 8)  & 0xFF) / 255f;
        float b = (argb & 0xFF) / 255f;
        out.r(r).g(g).b(b).a(a);
    }

    public static int withAlpha(int color, int alpha) {
        return (alpha << 24) | (color & 0x00FFFFFF);
    }
}
