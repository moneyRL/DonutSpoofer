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

    private static boolean hasSavedPos = false;
    private static double savedX, savedY, savedZ;

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null) return;
        ClientPlayerEntity player = client.player;

        if (!SpooferConfig.fakeElytra) {
            if (fakeGliding) stopGliding(client, player);
            return;
        }

        ItemStack realChest = player.getEquippedStack(EquipmentSlot.CHEST);
        // Note: getEquippedStack is spoofed to ELYTRA, so we also check inventory directly
        boolean hasCopper = realChest.isOf(Items.ELYTRA) || realChest.isOf(Items.COPPER_CHESTPLATE);
        if (!hasCopper) {
            if (fakeGliding) stopGliding(client, player);
            return;
        }

        boolean jumpPressed = client.options.jumpKey.isPressed();
        boolean usePressed = client.options.useKey.isPressed();

        long now = System.currentTimeMillis();
        if (jumpPressed && !wasJumpPressed) {
            if (!player.isOnGround() && !fakeGliding && (now - lastJumpTime) <= 300L) {
                if (!hasSavedPos) {
                    savedX = player.getX();
                    savedY = player.getY();
                    savedZ = player.getZ();
                    hasSavedPos = true;
                }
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

        if (!player.isGliding()) {
            player.startGliding();
        }

        // Landing check
        if (player.isOnGround()) {
            stopGliding(client, player);
            wasUsePressed = usePressed;
            return;
        }

        // Rocket boost (client-side)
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
            if (hasSavedPos) {
                player.setPosition(savedX, savedY, savedZ);
                player.setVelocity(0.0, 0.0, 0.0);
                hasSavedPos = false;
            }
        }
    }
}
