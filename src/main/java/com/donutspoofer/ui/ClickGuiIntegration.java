package com.donutspoofer.ui;

import com.donutspoofer.ui.BasicHuds.Coords;
import com.donutspoofer.ui.BasicHuds.Watermark;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class ClickGuiIntegration {
    private ClickGuiIntegration() {}

    private static KeyBinding hudEditorKey;

    public static void register() {
        UiConfig.load();

        hudEditorKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.lumen.hud_editor",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (hudEditorKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new HudEditorScreen());
                }
            }
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            if (HudEditorScreen.ELEMENTS.isEmpty()) {
                HudEditorScreen.ELEMENTS.add(new Watermark());
                HudEditorScreen.ELEMENTS.add(new Coords());
                for (HudElement e : HudEditorScreen.ELEMENTS) e.load();
            }
            int w = ctx.getScaledWindowWidth();
            int h = ctx.getScaledWindowHeight();
            for (HudElement e : HudEditorScreen.ELEMENTS) {
                if (!e.visible) continue;
                e.render(ctx, w, h);
            }
        });
    }
}
