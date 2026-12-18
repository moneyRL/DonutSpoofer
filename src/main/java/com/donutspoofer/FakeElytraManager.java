package com.donutspoofer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;

public class FakeElytraManager {
    private static boolean wasJumpPressed = false;
    private static int flightTicks = 0;
    private static boolean fakeGliding = false;

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null) return;
        ClientPlayerEntity player = client.player;

        if (!SpooferConfig.fakeElytra) {
            if (fakeGliding) stopGliding(player);
            return;
        }

        ItemStack chest = player.getEquippedStack(EquipmentSlot.CHEST);
        if (!chest.isOf(Items.COPPER_CHESTPLATE)) {
            if (fakeGliding) stopGliding(player);
            return;
        }

        boolean jumpPressed = client.options.jumpKey.isPressed();
        if (jumpPressed && !wasJumpPressed && !player.isOnGround() && !player.isGliding()) {
            player.startGliding();
            fakeGliding = true;
            flightTicks = 0;
        }
        wasJumpPressed = jumpPressed;

        if (fakeGliding && player.isGliding()) {
            flightTicks++;

            // Firework boost
            if (client.options.useKey.isPressed() && player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)) {
                Vec3d rot = player.getRotationVec(1.0F);
                Vec3d vel = player.getVelocity();
                player.setVelocity(vel.add(
                        rot.x * 0.1 + (rot.x * 1.5 - vel.x) * 0.5,
                        rot.y * 0.1 + (rot.y * 1.5 - vel.y) * 0.5,
                        rot.z * 0.1 + (rot.z * 1.5 - vel.z) * 0.5
                ));
            }

            // Slow down gradually (like real elytra)
            double drag = Math.min(0.98, 1.0 - (flightTicks * 0.0005));
            player.setVelocity(player.getVelocity().multiply(drag));

            // Land when close to ground
            if (player.getY() <= client.world.getBottomY() + 1 || player.isOnGround()) {
                stopGliding(player);
            }
        }
    }

    public static boolean isFakeGliding() {
        return fakeGliding;
    }

    public static void stopGliding(ClientPlayerEntity player) {
        fakeGliding = false;
        flightTicks = 0;
        if (player != null && player.isGliding()) {
            player.stopGliding();
        }
    }
}
