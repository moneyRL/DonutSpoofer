package com.donutspoofer.ui;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.system.MemoryUtil;

import java.io.File;
import java.nio.ByteBuffer;
import java.nio.file.Files;

import static org.lwjgl.nanovg.NanoVG.*;
import static org.lwjgl.nanovg.NanoVGGL3.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;

public final class NanoVGRenderer {
    private NanoVGRenderer() {}

    // Set to false later, once the menu draws correctly
    private static final boolean DEBUG = true;

    private static long vg = -1L;
    private static boolean inited = false;
    private static String fReg = "sans";
    private static String fMed = "sans";
    private static String fBold = "sans";
    private static int frameCount = 0;

    private static int sProgram, sVao, sArrayBuf, sTex, sActiveTex;
    private static boolean sBlend, sDepth, sCull, sScissor;
    private static int sCullMode;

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
        // No NVG_STENCIL_STROKES: Minecraft's framebuffer has no stencil buffer
        vg = nvgCreate(NVG_ANTIALIAS);
        log("nvgCreate handle=" + vg);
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

        log("fonts reg=" + nvgFindFont(vg, "lumen-reg")
                + " med=" + nvgFindFont(vg, "lumen-med")
                + " bold=" + nvgFindFont(vg, "lumen-bold"));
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
        MinecraftClient mc = MinecraftClient.getInstance();
        int fbW = mc.getWindow().getFramebufferWidth();
        int fbH = mc.getWindow().getFramebufferHeight();
        float scale = (float) mc.getWindow().getScaleFactor();

        sProgram = glGetInteger(GL_CURRENT_PROGRAM);
        sVao = glGetInteger(GL_VERTEX_ARRAY_BINDING);
        sArrayBuf = glGetInteger(GL_ARRAY_BUFFER_BINDING);
        sTex = glGetInteger(GL_TEXTURE_BINDING_2D);
        sActiveTex = glGetInteger(GL_ACTIVE_TEXTURE);
        sBlend = glIsEnabled(GL_BLEND);
        sDepth = glIsEnabled(GL_DEPTH_TEST);
        sCull  = glIsEnabled(GL_CULL_FACE);
        sScissor = glIsEnabled(GL_SCISSOR_TEST);
        sCullMode = glGetInteger(GL_CULL_FACE_MODE);

        if (DEBUG && frameCount < 3) {
            int[] vp = new int[4];
            glGetIntegerv(GL_VIEWPORT, vp);
            log("frame " + frameCount
                    + " drawFBO=" + glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING)
                    + " viewport=" + vp[0] + "," + vp[1] + "," + vp[2] + "," + vp[3]
                    + " fb=" + fbW + "x" + fbH
                    + " guiScale=" + scale
                    + " glError=" + glGetError());
        }

        glViewport(0, 0, fbW, fbH);
        glDisable(GL_SCISSOR_TEST);
        glColorMask(true, true, true, true);
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
        glDisable(GL_DEPTH_TEST);
        glEnable(GL_CULL_FACE);
        glCullFace(GL_BACK);

        // Logical size = framebuffer size divided by GUI scale, so panel
        // coordinates match the mouse coordinates Minecraft gives us.
        nvgBeginFrame(vg, fbW / scale, fbH / scale, scale);
    }

    public static void endFrame() {
        if (DEBUG) {
            // One big solid red square, drawn last so nothing can hide it
            roundedRect(50f, 50f, 200f, 200f, 0f, 0xFFFF0000);
        }

        nvgEndFrame(vg);

        if (DEBUG && frameCount < 3) {
            log("frame " + frameCount + " after endFrame glError=" + glGetError());
        }
        frameCount++;

        glUseProgram(sProgram);
        glBindVertexArray(sVao);
        glBindBuffer(GL_ARRAY_BUFFER, sArrayBuf);
        glActiveTexture(sActiveTex);
        glBindTexture(GL_TEXTURE_2D, sTex);
        setCap(GL_BLEND, sBlend);
        setCap(GL_DEPTH_TEST, sDepth);
        setCap(GL_CULL_FACE, sCull);
        setCap(GL_SCISSOR_TEST, sScissor);
        glCullFace(sCullMode);
    }

    private static void setCap(int cap, boolean on) {
        if (on) glEnable(cap); else glDisable(cap);
    }

    public static void roundedRect(float x, float y, float w, float h, float radius, int argb) {
        nvgBeginPath(vg);
        nvgRoundedRect(vg, x, y, w, h, radius);
        setColor(argb, c1);
        nvgFillColor(vg, c1);
        nvgFill(vg);
    }

    public static void gradientRect(float x, float y, float w, float h, float radius, int top, int bot) {
        nvgBeginPath(vg);
        nvgRoundedRect(vg, x, y, w, h, radius);
        setColor(top, c1);
        setColor(bot, c2);
        nvgLinearGradient(vg, x, y, x, y + h, c1, c2, paint);
        nvgFillPaint(vg, paint);
        nvgFill(vg);
    }

    public static void border(float x, float y, float w, float h, float radius, float thickness, int argb) {
        nvgBeginPath(vg);
        nvgRoundedRect(vg, x + thickness * 0.5f, y + thickness * 0.5f, w - thickness, h - thickness, radius);
        setColor(argb, c1);
        nvgStrokeColor(vg, c1);
        nvgStrokeWidth(vg, thickness);
        nvgStroke(vg);
    }

    public static void shadow(float x, float y, float w, float h, float radius, float blur, int argb) {
        nvgBeginPath(vg);
        nvgRect(vg, x - blur, y - blur, w + blur * 2f, h + blur * 2f);
        setColor(argb, c1);
        setColor(0x00000000, c2);
        nvgBoxGradient(vg, x, y, w, h, radius, blur, c1, c2, paint);
        nvgFillPaint(vg, paint);
        nvgFill(vg);
    }

    public static void text(String font, float size, int argb, float x, float y, String str, int align) {
        nvgFontFace(vg, font);
        nvgFontSize(vg, size);
        setColor(argb, c1);
        nvgFillColor(vg, c1);
        nvgTextAlign(vg, align);
        nvgText(vg, x, y, str);
    }

    public static float textWidth(String font, float size, String str) {
        nvgFontFace(vg, font);
        nvgFontSize(vg, size);
        return nvgTextBounds(vg, 0, 0, str, (float[]) null);
    }

    public static void pushScissor(float x, float y, float w, float h) {
        nvgScissor(vg, x, y, w, h);
    }

    public static void popScissor() {
        nvgResetScissor(vg);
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
