package com.donutspoofer.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;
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
        cir.setReturnValue("Phantom Client 1.21.11");
    }

    @Inject(method = "updateWindowTitle", at = @At("TAIL"))
    private void onUpdateWindowTitle(CallbackInfo ci) {
        try (InputStream stream = WindowTitleAndIconMixin.class.getResourceAsStream("/assets/donut-spoofer/textures/gui/lumen_loading.png")) {
            if (stream == null) return;
            BufferedImage fullImg = ImageIO.read(stream);
            if (fullImg == null) return;

            // Center-crop a square around your crystal emblem so the taskbar icon isn't stretched
            int size = Math.min(fullImg.getWidth(), fullImg.getHeight()) / 2;
            int startX = (fullImg.getWidth() - size) / 2;
            int startY = (fullImg.getHeight() - size) / 2;
            BufferedImage img = fullImg.getSubimage(startX, startY, size, size);

            int[] pixels = new int[size * size];
            img.getRGB(0, 0, size, size, pixels, 0, size);

            ByteBuffer buffer = MemoryUtil.memAlloc(size * size * 4);
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    int argb = pixels[y * size + x];
                    buffer.put((byte) ((argb >> 16) & 0xFF));
                    buffer.put((byte) ((argb >> 8) & 0xFF));
                    buffer.put((byte) (argb & 0xFF));
                    buffer.put((byte) ((argb >> 24) & 0xFF));
                }
            }
            buffer.flip();

            try (MemoryStack stack = MemoryStack.stackPush()) {
                GLFWImage.Buffer icons = GLFWImage.malloc(1, stack);
                icons.position(0).width(size).height(size).pixels(buffer);
                GLFW.glfwSetWindowIcon(this.window.getHandle(), icons);
            }
            MemoryUtil.memFree(buffer);
        } catch (Exception ignored) {
        }
    }
}
