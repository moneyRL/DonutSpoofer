package com.donutspoofer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class FakeElytraManager {
    private static boolean wasJumpPressed = false;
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

        // Double jump in air to start gliding
        if (jumpPressed && !wasJumpPressed && !player.isOnGround() && !fakeGliding) {
            player.startGliding();
            fakeGliding = true;
            flightTicks = 0;
        }
        wasJumpPressed = jumpPressed;

        if (!fakeGliding) {
            wasUsePressed = usePressed;
            return;
        }

        // Keep gliding active client-side (server resets are ignored)
        if (!player.isGliding()) {
            player.startGliding();
        }

        // Check ground landing
        BlockPos below = BlockPos.ofFloored(player.getX(), player.getY() - 0.2, player.getZ());
        boolean nearGround = player.isOnGround()
                || (client.world.getBlockState(below).isSolid() && player.getVelocity().y <= 0.0 && player.getY() - below.getY() <= 0.8);

        if (nearGround) {
            stopGliding(client, player);
            wasUsePressed = usePressed;
            return;
        }

        flightTicks++;

        // Firework rocket boost (edge-triggered so 1 press = 1 rocket)
        if (usePressed && !wasUsePressed && rocketBoostTicks <= 0
                && player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)) {
            rocketBoostTicks = 80; // ~4 seconds of boost
            player.getMainHandStack().decrement(1);
            player.playSound(SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.0f, 1.0f);
        }
        wasUsePressed = usePressed;

        Vec3d rot = player.getRotationVec(1.0F);
        Vec3d vel = player.getVelocity();

        if (rocketBoostTicks > 0) {
            rocketBoostTicks--;

            // Strong forward/upward rocket momentum
            Vec3d boost = new Vec3d(rot.x * 0.14, Math.max(rot.y * 0.12, -0.04) + 0.06, rot.z * 0.14);
            vel = vel.add(boost).multiply(0.98);

            // Rocket particles around player client-side
            for (int i = 0; i < 2; i++) {
                double px = player.getX() - rot.x * 0.8 + (client.world.random.nextDouble() - 0.5) * 0.4;
                double py = player.getY() + 0.4 + (client.world.random.nextDouble() - 0.5) * 0.4;
                double pz = player.getZ() - rot.z * 0.8 + (client.world.random.nextDouble() - 0.5) * 0.4;
                client.world.addParticle(ParticleTypes.FIREWORK, px, py, pz, 0.0, 0.0, 0.0);
            }
        } else {
            // Normal elytra glide physics: dive to gain speed, climb to slow down
            double dive = -rot.y; // looking down = positive
            double forwardSpeed = 0.085 * Math.max(0.4, 1.0 + dive * 1.5);
            double gravity = 0.05 * (0.35 + Math.max(0.0, rot.y));

            vel = vel.add(rot.x * forwardSpeed, -gravity, rot.z * forwardSpeed);
            vel = vel.multiply(0.975);

            // Gradual slowdown over long flight
            if (flightTicks > 120) {
                vel = vel.multiply(0.992);
            }
        }

        player.setVelocity(vel);
        player.velocityModified = true;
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
            player.setVelocity(0.0, Math.min(0.0, player.getVelocity().y), 0.0);
            player.velocityModified = true;
        }
    }
}
