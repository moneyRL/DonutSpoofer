package com.donutspoofer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

public class FakeElytraManager {
    private static boolean wasJumpPressed = false;
    private static long lastJumpTime = 0L;
    private static boolean wasUsePressed = false;
    private static boolean fakeGliding = false;

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null) return;
        ClientPlayerEntity player = client.player;

        if (!SpooferConfig.fakeElytra) {
            if (fakeGliding) stopGliding(client, player);
            return;
        }

        ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
        if (!chest.isOf(Items.COPPER_CHESTPLATE) && !chest.isOf(Items.ELYTRA)) {
            if (fakeGliding) stopGliding(client, player);
            return;
        }

        boolean jumpPressed = client.options.jumpKey.isPressed();
        boolean usePressed = client.options.useKey.isPressed();

        // Double-jump: second press within 300 ms while in air
        long now = System.currentTimeMillis();
        if (jumpPressed && !wasJumpPressed) {
            if (!player.isOnGround() && !fakeGliding && (now - lastJumpTime) <= 300L) {
                player.startGliding();
                fakeGliding = true;
            }
            lastJumpTime = now;
        }
        wasJumpPressed = jumpPressed;

        if (!fakeGliding) {
            wasUsePressed = usePressed;
            return;
        }

        // Keep gliding active if server sync resets it
        if (!player.isGliding()) {
            player.startGliding();
        }

        // Stop if landed
        if (player.isOnGround()) {
            stopGliding(client, player);
            wasUsePressed = usePressed;
            return;
        }

        // Rocket boost (client-side only)
        if (usePressed && !wasUsePressed && player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)) {
            player.getMainHandStack().decrement(1);
            player.playSound(SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.0f, 1.0f);

            Vec3d rot = player.getRotationVec(1.0F);
            Vec3d vel = player.getVelocity();
            player.setVelocity(vel.add(rot.x * 0.16, Math.max(rot.y * 0.14, -0.04) + 0.08, rot.z * 0.16));
        }
        wasUsePressed = usePressed;
    }

    public static boolean isFakeGliding() {
        return fakeGliding;
    }

    public static void stopGliding(MinecraftClient client, ClientPlayerEntity player) {
        fakeGliding = false;
        if (player != null) {
            if (player.isGliding()) {
                player.stopGliding();
            }
        }
    }
}
