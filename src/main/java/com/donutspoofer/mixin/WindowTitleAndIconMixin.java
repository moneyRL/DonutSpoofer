package com.donutspoofer.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Icons;
import net.minecraft.client.util.Window;
import net.minecraft.resource.InputSupplier;
import net.minecraft.resource.ResourcePack;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;

@Mixin(MinecraftClient.class)
public abstract class WindowTitleAndIconMixin {

    @Shadow @Final private Window window;

    @Inject(method = "getWindowTitle", at = @At("HEAD"), cancellable = true)
    private void onGetWindowTitle(CallbackInfoReturnable<String> cir) {
        cir.setReturnValue("Lumen Client 1.21.11");
    }

    @Inject(method = "updateWindowTitle", at = @At("TAIL"))
    private void onUpdateWindowTitle(CallbackInfo ci) {
        try (InputStream stream = WindowTitleAndIconMixin.class.getResourceAsStream("/assets/donut-spoofer/textures/gui/lumen_icon.png")) {
            if (stream == null) return;
            BufferedImage img = ImageIO.read(stream);
            if (img == null) return;

            int w = img.getWidth();
            int h = img.getHeight();
            int[] pixels = new int[w * h];
            img.getRGB(0, 0, w, h, pixels, 0, w);

            ByteBuffer buffer = MemoryUtil.memAlloc(w * h * 4);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int argb = pixels[y * w + x];
                    buffer.put((byte) ((argb >> 16) & 0xFF)); // R
                    buffer.put((byte) ((argb >> 8) & 0xFF));  // G
                    buffer.put((byte) (argb & 0xFF));         // B
                    buffer.put((byte) ((argb >> 24) & 0xFF)); // A
                }
            }
            buffer.flip();

            try (MemoryStack stack = MemoryStack.stackPush()) {
                GLFWImage.Buffer icons = GLFWImage.malloc(1, stack);
                icons.position(0).width(w).height(h).pixels(buffer);
                GLFW.glfwSetWindowIcon(this.window.getHandle(), icons);
            }
            MemoryUtil.memFree(buffer);
        } catch (Exception ignored) {
        }
    }
}

