package com.donutspoofer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class FakeElytraManager {
    private static boolean wasJumpPressed = false;
    private static long lastJumpTime = 0L;
    private static boolean wasUsePressed = false;
    private static int flightTicks = 0;
    private static int rocketBoostTicks = 0;
    private static boolean fakeGliding = false;

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null) return;
        ClientPlayerEntity player = client.player;

        if (!SpooferConfig.fakeElytra) {
            if (fakeGliding) stopGliding(client, player);
            return;
        }

        ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
        if (!chest.isOf(Items.COPPER_CHESTPLATE)) {
            if (fakeGliding) stopGliding(client, player);
            return;
        }

        boolean jumpPressed = client.options.jumpKey.isPressed();
        boolean usePressed = client.options.useKey.isPressed();

        // ----- Double-jump detection (second press within 300 ms in air) -----
        long now = System.currentTimeMillis();
        if (jumpPressed && !wasJumpPressed) {
            if (!player.isOnGround() && !fakeGliding && (now - lastJumpTime) <= 300L) {
                player.startGliding();
                fakeGliding = true;
                flightTicks = 0;
            }
            lastJumpTime = now;
        }
        wasJumpPressed = jumpPressed;

        if (!fakeGliding) {
            wasUsePressed = usePressed;
            return;
        }

        // keep client-side glide state active
        if (!player.isGliding()) {
            player.startGliding();
        }

        // ----- Land before touching the ground -----
        BlockPos below = BlockPos.ofFloored(player.getX(), player.getY() - 0.2, player.getZ());
        boolean nearGround = player.isOnGround()
                || (client.world.getBlockState(below).isSolid()
                    && player.getVelocity().y <= 0.0
                    && player.getY() - below.getY() <= 0.8);

        if (nearGround) {
            stopGliding(client, player);
            wasUsePressed = usePressed;
            return;
        }

        flightTicks++;

        // ----- Rocket boost -----
        if (usePressed && !wasUsePressed && rocketBoostTicks <= 0
                && player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)) {
            rocketBoostTicks = 80;
            player.getMainHandStack().decrement(1);
            player.playSound(SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.0f, 1.0f);
            // force velocity sync so the server doesn't reject the sudden upward movement
            player.hurtMarked = true;
        }
        wasUsePressed = usePressed;

        Vec3d rot = player.getRotationVec(1.0F);
        Vec3d vel = player.getVelocity();

        if (rocketBoostTicks > 0) {
            rocketBoostTicks--;
            Vec3d boost = new Vec3d(rot.x * 0.14, Math.max(rot.y * 0.12, -0.04) + 0.06, rot.z * 0.14);
            vel = vel.add(boost).multiply(0.98);
        } else {
            // normal glide physics
            double dive = -rot.y;
            double forwardSpeed = 0.085 * Math.max(0.4, 1.0 + dive * 1.5);
            double gravity = 0.05 * (0.35 + Math.max(0.0, rot.y));
            vel = vel.add(rot.x * forwardSpeed, -gravity, rot.z * forwardSpeed);
            vel = vel.multiply(0.975);
            if (flightTicks > 120) {
                vel = vel.multiply(0.992);
            }
        }

        player.setVelocity(vel);
    }

    public static boolean isFakeGliding() {
        return fakeGliding;
    }

    public static void stopGliding(MinecraftClient client, ClientPlayerEntity player) {
        fakeGliding = false;
        flightTicks = 0;
        rocketBoostTicks = 0;
        if (player != null) {
            if (player.isGliding()) {
                player.stopGliding();
            }
            // return to the position the server knows about (server isolation)
            player.setVelocity(0.0, Math.min(0.0, player.getVelocity().y), 0.0);
        }
    }
}
