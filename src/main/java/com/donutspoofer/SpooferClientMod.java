package com.donutspoofer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class SpooferClientMod implements ClientModInitializer {
    private static boolean wasJumpPressed = false;

    @Override
    public void onInitializeClient() {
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
            
            // Fake Elytra Logic
            if (client.player != null && SpooferConfig.fakeElytra) {
                boolean isJumpPressed = client.options.jumpKey.isPressed();

                // Double Jump Detection
                if (isJumpPressed && !wasJumpPressed && !client.player.isOnGround() && !client.player.isFallFlying()) {
                    // Start gliding locally
                    client.player.startGliding();
                }
                wasJumpPressed = isJumpPressed;
                
                // Firework Boost Logic
                if (client.player.isFallFlying() && client.options.useKey.isPressed() && client.player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)) {
                    Vec3d rotation = client.player.getRotationVec(1.0F);
                    Vec3d velocity = client.player.getVelocity();
                    // Apply client-side boost
                    client.player.setVelocity(velocity.add(
                        rotation.x * 0.1 + (rotation.x * 1.5 - velocity.x) * 0.5,
                        rotation.y * 0.1 + (rotation.y * 1.5 - velocity.y) * 0.5,
                        rotation.z * 0.1 + (rotation.z * 1.5 - velocity.z) * 0.5
                    ));
                }
            }
        });
    }
}
