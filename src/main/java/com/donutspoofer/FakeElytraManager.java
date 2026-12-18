package com.donutspoofer;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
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

            // Rocket boost
            if (client.options.useKey.isPressed() && player.getMainHandStack().isOf(Items.FIREWORK_ROCKET)) {
                Vec3d rot = player.getRotationVec(1.0F);
                player.setVelocity(player.getVelocity().add(rot.x * 0.5, 0.4, rot.z * 0.5));
                player.playSound(SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, 1.0f, 1.0f);

                // Spawn a non-exploding rocket on the ground
                ItemStack rocketStack = new ItemStack(Items.FIREWORK_ROCKET);
                FireworkRocketEntity rocket = new FireworkRocketEntity(
                        client.world, player.getX(), player.getY(), player.getZ(), rocketStack
                );
                client.world.addEntity(rocket);

                player.getMainHandStack().decrement(1);
            }

            // Slow down gradually
            double drag = Math.min(0.98, 1.0 - (flightTicks * 0.0005));
            player.setVelocity(player.getVelocity().multiply(drag));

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
