package com.donutspoofer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class SpooferClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ConfigManager.load();
        ElytraTooltipHandler.register();

        ResourceLoader.registerBuiltinPack(
                Identifier.of("donut-spoofer", "elytra_override"),
                FabricLoader.getInstance().getModContainer("donut-spoofer").orElseThrow(),
                PackActivationType.ALWAYS_ENABLED
        );

        KeyBinding openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.donutspoofer.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_ALT,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new SpooferScreen());
            }
            FakeNametagManager.tick(client);
            FakeElytraManager.tick(client);
        });
    }
}
