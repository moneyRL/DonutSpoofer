package com.donutspoofer.ui;

import com.donutspoofer.SpooferConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public final class PhantomVisuals {
    private PhantomVisuals() {}

    private static final Random RNG = new Random();

    public static final Identifier BRAINROT_SKY_TEX = Identifier.of("donut-spoofer", "textures/gui/brainrot_sky.png");

    public static final String[] KNIFE_SKIN_NAMES = {
        "Phantom Fade",
        "Obsidian Black",
        "Arctic White",
        "Doppler Ruby",
        "Emerald",
        "24K Gold",
        "Cyber Cyan"
    };

    private static final int[][] KNIFE_SKIN_COLORS = {
        { 0xFF5A1E9C, 0xFF9B4DFF, 0xFFE07BFF, 0xFF0E0F16, 0xFF5CE1FF },
        { 0xFF090A0F, 0xFF12141D, 0xFF3A4154, 0xFF06070A, 0xFF232734 },
        { 0xFFEAF2FF, 0xFFFFFFFF, 0xFFB8ECFF, 0xFFD8E2F0, 0xFFFFFFFF },
        { 0xFF7A091E, 0xFFC81432, 0xFFFF4D6D, 0xFF12080C, 0xFFFF2A55 },
        { 0xFF096B3A, 0xFF10B968, 0xFF6EE7B7, 0xFF081410, 0xFF34D399 },
        { 0xFFB8860B, 0xFFEAB308, 0xFFFEF08A, 0xFF171308, 0xFFFACC15 },
        { 0xFF0369A1, 0xFF0EA5E9, 0xFFBAE6FD, 0xFF07111A, 0xFF38BDF8 }
    };

    public static final String[] SKY_MODE_NAMES = {
        "Custom Mix",
        "Super Moon",
        "Brainrot Sky",
        "Cyber Grid",
        "Crimson Eclipse"
    };

    private static long spinStartMs = 0L;
    private static boolean spinKeyWasDown = false;

    private static final class TrailSample {
        final Vec3d[] dots;
        final Vec3d center;
        final long timeMs;
        TrailSample(Vec3d[] dots, Vec3d center, long timeMs) {
            this.dots = dots;
            this.center = center;
            this.timeMs = timeMs;
        }
    }
    private static final List<TrailSample> TRAIL = new ArrayList<>();

    private static final class RelicParticle {
        double x, y, z;
        double vx, vy, vz;
        float maxSize;
        int color;
        long bornMs;
        long lifeMs;
        boolean isFlake;

        RelicParticle(double x, double y, double z, double vx, double vy, double vz,
                      float maxSize, int color, long lifeMs, boolean isFlake) {
            this.x = x; this.y = y; this.z = z;
            this.vx = vx; this.vy = vy; this.vz = vz;
            this.maxSize = maxSize;
            this.color = color;
            this.bornMs = System.currentTimeMillis();
            this.lifeMs = lifeMs;
            this.isFlake = isFlake;
        }
    }
    private static final List<RelicParticle> PARTICLES = new ArrayList<>();

    private static final class ShootingStar {
        float startYaw, startPitch;
        float endYaw, endPitch;
        long bornMs;
        long lifeMs;
        ShootingStar(float sy, float sp, float ey, float ep, long lifeMs) {
            this.startYaw = sy; this.startPitch = sp;
            this.endYaw = ey; this.endPitch = ep;
            this.bornMs = System.currentTimeMillis();
            this.lifeMs = lifeMs;
        }
    }
    private static final List<ShootingStar> SHOOTING_STARS = new ArrayList<>();
    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(PhantomVisuals::onClientTick);
        WorldRenderEvents.AFTER_ENTITIES.register(ctx -> {
            if (SpooferConfig.customSky) {
                renderCustomSkyInSkyPass(MinecraftClient.getInstance().gameRenderer.getCamera());
            }
            renderWorldEffects(ctx.consumers());
        });
    }

    public static void triggerButterflySpin() {
        spinStartMs = System.currentTimeMillis();
    }

    public static float getSpinProgress() {
        if (spinStartMs == 0L) return -1.0f;
        float speed = MathHelper.clamp(SpooferConfig.butterflySpeed, 0.3f, 3.0f);
        long durationMs = Math.round(1150.0f / speed);
        long elapsed = System.currentTimeMillis() - spinStartMs;
        if (elapsed >= durationMs) {
            spinStartMs = 0L;
            return -1.0f;
        }
        return (float) elapsed / (float) durationMs;
    }

    private static void onClientTick(MinecraftClient mc) {
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null) {
            TRAIL.clear();
            PARTICLES.clear();
            SHOOTING_STARS.clear();
            return;
        }

        if (SpooferConfig.butterflyKnife && mc.currentScreen == null && SpooferConfig.butterflySpinKey > 0) {
            boolean isDown = InputUtil.isKeyPressed(mc.getWindow(), SpooferConfig.butterflySpinKey);
            if (isDown && !spinKeyWasDown) {
                triggerButterflySpin();
            }
            spinKeyWasDown = isDown;
        } else {
            spinKeyWasDown = false;
        }

        long now = System.currentTimeMillis();
        int accent = UiConfig.theme().accent | 0xFF000000;

        if (SpooferConfig.backTrail) {
            double dx = player.getX() - player.lastX;
            double dy = player.getY() - player.lastY;
            double dz = player.getZ() - player.lastZ;
            double speedSq = dx * dx + dy * dy + dz * dz;

            if (speedSq > 0.0008) {
                float bodyYawRad = (float) Math.toRadians(player.bodyYaw);
                Vec3d backDir = new Vec3d(Math.sin(bodyYawRad), 0.0, -Math.cos(bodyYawRad));
                Vec3d rightDir = new Vec3d(-Math.cos(bodyYawRad), 0.0, -Math.sin(bodyYawRad));

                Vec3d baseCenter = new Vec3d(player.getX(), player.getY() + 1.05, player.getZ())
                        .add(backDir.multiply(0.16));

                double halfW = 0.12;
                double halfH = 0.12;
                Vec3d[] dots = new Vec3d[] {
                    baseCenter.add(rightDir.multiply(-halfW)).add(0, halfH, 0),
                    baseCenter.add(rightDir.multiply(halfW)).add(0, halfH, 0),
                    baseCenter.add(rightDir.multiply(-halfW)).add(0, -halfH, 0),
                    baseCenter.add(rightDir.multiply(halfW)).add(0, -halfH, 0)
                };

                TRAIL.add(new TrailSample(dots, baseCenter, now));
            }

            Vec3d currentPos = new Vec3d(player.getX(), player.getY() + 1.05, player.getZ());
            TRAIL.removeIf(s -> (now - s.timeMs > 420L) || (s.center.distanceTo(currentPos) > 2.0));
        } else {
            TRAIL.clear();
        }

        if (SpooferConfig.handAura) {
            float yawRad = (float) Math.toRadians(player.bodyYaw);
            Vec3d forward = new Vec3d(-Math.sin(yawRad), 0.0, Math.cos(yawRad));
            Vec3d right = new Vec3d(-Math.cos(yawRad), 0.0, -Math.sin(yawRad));
            Vec3d handPos = new Vec3d(player.getX(), player.getY() + 0.92, player.getZ())
                    .add(right.multiply(0.36))
                    .add(forward.multiply(0.24));

            for (int i = 0; i < 3; i++) {
                double ox = (RNG.nextDouble() - 0.5) * 0.30;
                double oy = (RNG.nextDouble() - 0.5) * 0.30;
                double oz = (RNG.nextDouble() - 0.5) * 0.30;
                int col = (RNG.nextBoolean()) ? accent : 0xFFFFFFFF;
                PARTICLES.add(new RelicParticle(
                        handPos.x + ox, handPos.y + oy, handPos.z + oz,
                        (RNG.nextDouble() - 0.5) * 0.007,
                        0.005 + RNG.nextDouble() * 0.008,
                        (RNG.nextDouble() - 0.5) * 0.007,
                        0.028f + RNG.nextFloat() * 0.018f,
                        col,
                        550L + RNG.nextInt(350),
                        RNG.nextBoolean()
                ));
            }
        }

        if (SpooferConfig.floatingRelics) {
            for (int i = 0; i < 5; i++) {
                double angle = RNG.nextDouble() * Math.PI * 2.0;
                double dist = 0.65 + RNG.nextDouble() * 1.35;
                double ox = Math.cos(angle) * dist;
                double oz = Math.sin(angle) * dist;
                double oy = -1.0 + RNG.nextDouble() * 3.8;

                int col = switch (RNG.nextInt(3)) {
                    case 0 -> accent;
                    case 1 -> 0xFFB894FF;
                    default -> 0xFFFFFFFF;
                };

                PARTICLES.add(new RelicParticle(
                        player.getX() + ox, player.getY() + oy, player.getZ() + oz,
                        (RNG.nextDouble() - 0.5) * 0.005,
                        (RNG.nextDouble() - 0.35) * 0.006,
                        (RNG.nextDouble() - 0.5) * 0.005,
                        0.022f + RNG.nextFloat() * 0.018f,
                        col,
                        1150L + RNG.nextInt(700),
                        i % 2 == 0
                ));
            }
        }

        Iterator<RelicParticle> it = PARTICLES.iterator();
        while (it.hasNext()) {
            RelicParticle s = it.next();
            if (now - s.bornMs >= s.lifeMs) {
                it.remove();
            } else {
                s.x += s.vx;
                s.y += s.vy;
                s.z += s.vz;
            }
        }

        if (SpooferConfig.customSky && SpooferConfig.skyMode == 1) {
            if (SHOOTING_STARS.size() < 2 && RNG.nextInt(55) == 0) {
                float sy = RNG.nextFloat() * 360.0f;
                float sp = 22.0f + RNG.nextFloat() * 48.0f;
                SHOOTING_STARS.add(new ShootingStar(sy, sp, sy + 28.0f + RNG.nextFloat() * 18.0f, sp - 14.0f, 850L));
            }
            SHOOTING_STARS.removeIf(st -> now - st.bornMs > st.lifeMs);
        } else {
            SHOOTING_STARS.clear();
        }
    }
    public static void renderFirstPersonButterflyKnife(MatrixStack matrices, VertexConsumerProvider consumers, float tickDelta) {
        float spin = getSpinProgress();
        if (!SpooferConfig.butterflyAlwaysShow && spin < 0.0f) return;

        int skinIdx = MathHelper.clamp(SpooferConfig.butterflySkin, 0, KNIFE_SKIN_COLORS.length - 1);
        int[] palette = KNIFE_SKIN_COLORS[skinIdx];

        RenderLayer layer = RenderLayers.debugQuads();
        VertexConsumer vc = consumers.getBuffer(layer);

        if (spin >= 0.0f) {
            for (int ghost = 2; ghost >= 1; ghost--) {
                float ghostSpin = Math.max(0.0f, spin - ghost * 0.022f);
                int ghostAlpha = (ghost == 1) ? 0x38 : 0x1A;
                renderKnifePose(matrices, vc, palette, ghostSpin, ghostAlpha);
            }
        }

        renderKnifePose(matrices, vc, palette, spin, 0xFF);

        if (consumers instanceof VertexConsumerProvider.Immediate imm) {
            imm.draw(layer);
        }
    }

    private static void renderKnifePose(MatrixStack matrices, VertexConsumer vc, int[] palette, float spin, int alphaOverride) {
        int bladeMain = (alphaOverride << 24) | (palette[0] & 0x00FFFFFF);
        int bladeTip = (alphaOverride << 24) | (palette[1] & 0x00FFFFFF);
        int bladeEdge = (alphaOverride << 24) | (palette[2] & 0x00FFFFFF);
        int handleBody = (alphaOverride << 24) | (palette[3] & 0x00FFFFFF);
        int handleAccent = (alphaOverride << 24) | (palette[4] & 0x00FFFFFF);
        int guardCol = (alphaOverride << 24) | 0x0014161E;

        matrices.push();

        matrices.translate(0.46f, -0.34f, -0.68f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-68.0f));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(18.0f));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-12.0f));

        float handleOpenAngle = 0.0f;
        if (spin >= 0.0f) {
            float ease = MathHelper.sin(spin * (float) Math.PI);
            float fullRotations = spin * 720.0f;
            matrices.translate(0.0f, ease * 0.10f, -ease * 0.06f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(fullRotations));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.sin(spin * (float) Math.PI * 2.0f) * 38.0f));
            handleOpenAngle = MathHelper.sin(spin * (float) Math.PI * 3.0f) * 145.0f;
        } else {
            float idle = (float) Math.sin((System.currentTimeMillis() % 4000L) / 4000.0 * Math.PI * 2.0);
            matrices.translate(0.0f, idle * 0.008f, 0.0f);
        }

        float s = 0.36f * MathHelper.clamp(SpooferConfig.butterflyScale, 0.3f, 2.0f);
        matrices.scale(s, s, s);

        drawBox(matrices, vc, -0.025f, 0.05f, -0.012f, 0.025f, 0.62f, 0.012f, bladeMain);
        matrices.push();
        matrices.translate(0.0f, 0.62f, 0.0f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-18.0f));
        drawBox(matrices, vc, -0.022f, 0.0f, -0.010f, 0.018f, 0.24f, 0.010f, bladeTip);
        drawBox(matrices, vc, 0.014f, -0.58f, -0.013f, 0.028f, 0.23f, 0.013f, bladeEdge);
        matrices.pop();

        drawBox(matrices, vc, -0.055f, -0.03f, -0.024f, 0.055f, 0.05f, 0.024f, guardCol);

        matrices.push();
        matrices.translate(-0.028f, 0.0f, 0.0f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(handleOpenAngle));
        drawBox(matrices, vc, -0.022f, -0.68f, -0.020f, 0.022f, 0.0f, 0.020f, handleBody);
        drawBox(matrices, vc, -0.010f, -0.56f, -0.022f, 0.010f, -0.12f, 0.022f, handleAccent);
        matrices.pop();

        matrices.push();
        matrices.translate(0.028f, 0.0f, 0.0f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-handleOpenAngle));
        drawBox(matrices, vc, -0.022f, -0.68f, -0.020f, 0.022f, 0.0f, 0.020f, handleBody);
        drawBox(matrices, vc, -0.010f, -0.56f, -0.022f, 0.010f, -0.12f, 0.022f, handleAccent);
        matrices.pop();

        matrices.pop();
    }

    public static void renderFirstPersonHandAura(MatrixStack matrices, VertexConsumerProvider consumers) {
        RenderLayer layer = RenderLayers.debugQuads();
        VertexConsumer vc = consumers.getBuffer(layer);
        double t = (System.currentTimeMillis() % 6000L) / 1000.0;
        int accent = UiConfig.theme().accent | 0xFF000000;

        matrices.push();
        matrices.translate(0.46f, -0.34f, -0.68f);

        for (int i = 0; i < 10; i++) {
            double angle = t * 2.4 + (i * Math.PI * 2.0 / 10.0);
            float radius = 0.14f + (i % 3) * 0.04f;
            float ox = (float) Math.cos(angle) * radius;
            float oy = (float) Math.sin(angle * 1.5 + i) * 0.12f;
            float oz = (float) Math.sin(angle) * radius;

            float pulse = 0.5f + 0.5f * (float) Math.sin(t * 5.0 + i);
            float size = 0.015f + pulse * 0.012f;
            int col = (i % 2 == 0) ? accent : 0xFFFFFFFF;

            matrices.push();
            matrices.translate(ox, oy, oz);
            Matrix4f m = matrices.peek().getPositionMatrix();
            drawStarSpike(m, vc, size, size * 0.25f, col);
            matrices.pop();
        }

        matrices.pop();
        if (consumers instanceof VertexConsumerProvider.Immediate imm) {
            imm.draw(layer);
        }
    }
    public static void renderCustomSkyInSkyPass(Camera camera) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || camera == null) return;

        VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();
        float camYaw = camera.getYaw();
        float camPitch = camera.getPitch();

        MatrixStack skyMat = new MatrixStack();
        skyMat.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camPitch));
        skyMat.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camYaw + 180.0f));

        int mode = MathHelper.clamp(SpooferConfig.skyMode, 0, SKY_MODE_NAMES.length - 1);
        float R = 185.0f;
        int segs = 48;

        if (mode == 2) {
            RenderLayer texLayer = RenderLayers.entityCutoutNoCull(BRAINROT_SKY_TEX);
            VertexConsumer tvc = consumers.getBuffer(texLayer);
            Matrix4f tm = skyMat.peek().getPositionMatrix();

            int latBands = 20;
            for (int b = 0; b < latBands; b++) {
                float v0 = (float) b / (float) latBands;
                float v1 = (float) (b + 1) / (float) latBands;
                double phi0 = Math.toRadians(-35.0 + v0 * 125.0);
                double phi1 = Math.toRadians(-35.0 + v1 * 125.0);

                float y0 = (float) Math.sin(phi0) * R;
                float y1 = (float) Math.sin(phi1) * R;
                float r0 = (float) Math.cos(phi0) * R;
                float r1 = (float) Math.cos(phi1) * R;

                float texV0 = 1.0f - v0;
                float texV1 = 1.0f - v1;

                for (int i = 0; i < segs; i++) {
                    float u0 = (float) i / (float) segs;
                    float u1 = (float) (i + 1) / (float) segs;
                    double a0 = 2.0 * Math.PI * u0;
                    double a1 = 2.0 * Math.PI * u1;

                    float x00 = (float) Math.cos(a0) * r0, z00 = (float) Math.sin(a0) * r0;
                    float x10 = (float) Math.cos(a1) * r0, z10 = (float) Math.sin(a1) * r0;
                    float x01 = (float) Math.cos(a0) * r1, z01 = (float) Math.sin(a0) * r1;
                    float x11 = (float) Math.cos(a1) * r1, z11 = (float) Math.sin(a1) * r1;

                    tvc.vertex(tm, x00, y0, z00).color(0xFFFFFFFF).texture(u0 * 2.0f, texV0).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(0.0f, 1.0f, 0.0f);
                    tvc.vertex(tm, x10, y0, z10).color(0xFFFFFFFF).texture(u1 * 2.0f, texV0).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(0.0f, 1.0f, 0.0f);
                    tvc.vertex(tm, x11, y1, z11).color(0xFFFFFFFF).texture(u1 * 2.0f, texV1).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(0.0f, 1.0f, 0.0f);
                    tvc.vertex(tm, x01, y1, z01).color(0xFFFFFFFF).texture(u0 * 2.0f, texV1).overlay(OverlayTexture.DEFAULT_UV).light(0xF000F0).normal(0.0f, 1.0f, 0.0f);
                }
            }
            consumers.draw(texLayer);
            return;
        }

        RenderLayer quadLayer = RenderLayers.debugQuads();
        VertexConsumer vc = consumers.getBuffer(quadLayer);

        int topCol, midCol, botCol;
        if (mode == 0) {
            topCol = SpooferConfig.skyColorTop | 0xFF000000;
            midCol = SpooferConfig.skyColorMid | 0xFF000000;
            botCol = SpooferConfig.skyColorBot | 0xFF000000;
        } else if (mode == 1) {
            topCol = 0xFF02040A;
            midCol = 0xFF071024;
            botCol = 0xFF112042;
        } else if (mode == 3) {
            topCol = 0xFF020813;
            midCol = 0xFF05243B;
            botCol = 0xFF00B4D8;
        } else {
            topCol = 0xFF0A0205;
            midCol = 0xFF3B0918;
            botCol = 0xFF9E1932;
        }

        float[] rings = { -0.95f, -0.35f, 0.05f, 0.45f, 0.80f, 0.995f };
        int[] ringCols = { botCol, botCol, midCol, topCol, topCol, topCol };
        Matrix4f m = skyMat.peek().getPositionMatrix();

        for (int b = 0; b < rings.length - 1; b++) {
            float y0 = rings[b] * R;
            float y1 = rings[b + 1] * R;
            float r0 = (float) Math.sqrt(Math.max(1.0f, R * R - y0 * y0));
            float r1 = (float) Math.sqrt(Math.max(1.0f, R * R - y1 * y1));
            int c0 = ringCols[b];
            int c1 = ringCols[b + 1];

            for (int i = 0; i < segs; i++) {
                double a0 = (2.0 * Math.PI * i) / segs;
                double a1 = (2.0 * Math.PI * (i + 1)) / segs;
                float x00 = (float) Math.cos(a0) * r0, z00 = (float) Math.sin(a0) * r0;
                float x10 = (float) Math.cos(a1) * r0, z10 = (float) Math.sin(a1) * r0;
                float x01 = (float) Math.cos(a0) * r1, z01 = (float) Math.sin(a0) * r1;
                float x11 = (float) Math.cos(a1) * r1, z11 = (float) Math.sin(a1) * r1;

                vc.vertex(m, x00, y0, z00).color(c0);
                vc.vertex(m, x10, y0, z10).color(c0);
                vc.vertex(m, x11, y1, z11).color(c1);
                vc.vertex(m, x01, y1, z01).color(c1);
            }
        }

        if (mode == 1 || mode == 0 || mode == 4) {
            int starCount = (mode == 1) ? 220 : 80;
            double time = (System.currentTimeMillis() % 10000L) / 1000.0;
            for (int i = 0; i < starCount; i++) {
                float yaw = ((i * 137.5f) % 360.0f);
                float pitch = 6.0f + ((i * 53.0f) % 82.0f);
                float twinkle = 0.55f + 0.45f * (float) Math.sin(time * 2.5 + i);
                int alpha = Math.round(twinkle * 240.0f);
                int starCol = (alpha << 24) | 0x00FFFFFF;

                skyMat.push();
                skyMat.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
                skyMat.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-pitch));
                skyMat.translate(0.0f, 0.0f, -172.0f);
                Matrix4f sm = skyMat.peek().getPositionMatrix();
                float sz = (i % 5 == 0) ? 1.25f : 0.65f;
                drawStarSpike(sm, vc, sz, sz * 0.25f, starCol);
                skyMat.pop();
            }
        }

        if (mode == 1) {
            skyMat.push();
            skyMat.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(22.0f));
            skyMat.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-16.0f));
            skyMat.translate(0.0f, 0.0f, -158.0f);
            Matrix4f mm = skyMat.peek().getPositionMatrix();

            drawDisc(mm, vc, 0.0f, 0.0f, 36.0f, 0x188CE8FF, 48);
            drawDisc(mm, vc, 0.0f, 0.0f, 27.0f, 0x35B8F2FF, 48);
            drawDisc(mm, vc, 0.0f, 0.0f, 22.0f, 0xFFEAF2FC, 48);
            drawDisc(mm, vc, -0.8f, 0.6f, 20.8f, 0xFFD9E3F0, 48);

            drawDisc(mm, vc, -6.8f, 6.2f, 6.5f, 0xFFAEBDD0, 28);
            drawDisc(mm, vc, -2.5f, 8.4f, 4.8f, 0xFFA4B4C8, 24);
            drawDisc(mm, vc, 4.6f, 5.1f, 5.6f, 0xFFA9B8CC, 24);
            drawDisc(mm, vc, 7.4f, 1.2f, 4.2f, 0xFFA2B2C6, 20);
            drawDisc(mm, vc, -8.5f, -1.8f, 5.4f, 0xFFA8B7CB, 24);
            drawDisc(mm, vc, -3.2f, -4.6f, 4.0f, 0xFFB2C1D4, 20);

            drawDisc(mm, vc, 1.8f, -11.5f, 3.2f, 0xFFF7FBFF, 20);
            drawDisc(mm, vc, 1.8f, -11.5f, 2.0f, 0xFFC5D3E4, 20);
            drawDisc(mm, vc, -5.2f, 1.4f, 2.6f, 0xFFF0F6FD, 18);
            drawDisc(mm, vc, -5.2f, 1.4f, 1.6f, 0xFFB8C7DA, 18);
            drawDisc(mm, vc, 9.2f, -5.8f, 2.2f, 0xFFEBF3FC, 16);
            drawDisc(mm, vc, 9.2f, -5.8f, 1.3f, 0xFFBAC8DB, 16);
            drawDisc(mm, vc, -10.8f, 3.8f, 1.9f, 0xFFE8F1FB, 16);
            skyMat.pop();

            long now = System.currentTimeMillis();
            for (ShootingStar st : SHOOTING_STARS) {
                float p = (float) (now - st.bornMs) / (float) st.lifeMs;
                if (p < 0.0f || p > 1.0f) continue;
                float curYaw = MathHelper.lerp(p, st.startYaw, st.endYaw);
                float curPitch = MathHelper.lerp(p, st.startPitch, st.endPitch);
                int alpha = Math.round(MathHelper.sin(p * (float) Math.PI) * 255.0f);

                skyMat.push();
                skyMat.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(curYaw));
                skyMat.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-curPitch));
                skyMat.translate(0.0f, 0.0f, -168.0f);
                Matrix4f ssm = skyMat.peek().getPositionMatrix();
                int streakCol = (alpha << 24) | 0x00E0F7FF;
                vc.vertex(ssm, -12.0f, 1.6f, 0.0f).color(0x00FFFFFF);
                vc.vertex(ssm, 0.0f, 0.4f, 0.0f).color(streakCol);
                vc.vertex(ssm, 0.0f, -0.4f, 0.0f).color(streakCol);
                vc.vertex(ssm, -12.0f, 0.8f, 0.0f).color(0x00FFFFFF);
                skyMat.pop();
            }
        }

        consumers.draw(quadLayer);
    }
    private static void renderWorldEffects(VertexConsumerProvider consumers) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || consumers == null) return;
        if (!SpooferConfig.backTrail && !SpooferConfig.handAura && !SpooferConfig.floatingRelics && !SpooferConfig.customSkin) return;

        var camera = mc.gameRenderer.getCamera();
        Vec3d camPos = camera.getCameraPos();
        float camYaw = camera.getYaw();
        float camPitch = camera.getPitch();
        boolean isFirstPerson = mc.options.getPerspective() == Perspective.FIRST_PERSON;

        MatrixStack worldMatrices = new MatrixStack();
        worldMatrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camPitch));
        worldMatrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camYaw + 180.0f));
        worldMatrices.translate(-camPos.x, -camPos.y, -camPos.z);

        if (SpooferConfig.customSkin && !isFirstPerson) {
            float td = mc.getRenderTickCounter().getTickProgress(true);
            double px = MathHelper.lerp(td, mc.player.lastX, mc.player.getX());
            double py = MathHelper.lerp(td, mc.player.lastY, mc.player.getY());
            double pz = MathHelper.lerp(td, mc.player.lastZ, mc.player.getZ());
            worldMatrices.push();
            worldMatrices.translate(px, py, pz);
            int light = mc.getEntityRenderDispatcher().getLight(mc.player, td);
            CustomSkinRenderer.renderCustomPlayer(mc.player, td, worldMatrices, consumers, light);
            worldMatrices.pop();
        }

        Matrix4f mat = worldMatrices.peek().getPositionMatrix();
        long now = System.currentTimeMillis();
        int accent = UiConfig.theme().accent | 0xFF000000;

        RenderLayer layer = RenderLayers.debugQuads();
        VertexConsumer buffer = consumers.getBuffer(layer);
        boolean hasVertices = false;

        if (SpooferConfig.backTrail && !isFirstPerson && TRAIL.size() >= 2) {
            List<Vec3d[]> smoothPath = buildCatmullRomPath(TRAIL, 4);
            int total = smoothPath.size();

            for (int i = 0; i < total - 1; i++) {
                float progress = (float) i / (float) (total - 1);
                int alpha = MathHelper.clamp(Math.round(progress * progress * 235.0f), 0, 235);
                if (alpha <= 4) continue;

                int baseRgb = (progress > 0.45f) ? (accent & 0x00FFFFFF) : 0x00B894FF;
                int coreColor = (alpha << 24) | baseRgb;
                int glowColor = ((alpha / 3) << 24) | baseRgb;

                Vec3d[] p0 = smoothPath.get(i);
                Vec3d[] p1 = smoothPath.get(i + 1);
                float coreRadius = 0.015f + progress * 0.012f;
                float glowRadius = coreRadius * 2.5f;

                for (int dot = 0; dot < 4; dot++) {
                    drawRibbonSegment(mat, buffer, p0[dot], p1[dot], glowRadius, glowColor);
                    drawRibbonSegment(mat, buffer, p0[dot], p1[dot], coreRadius, coreColor);
                    hasVertices = true;
                }
            }
        }

        if (!PARTICLES.isEmpty()) {
            Quaternionf billRot = new Quaternionf()
                .rotateY((float) Math.toRadians(-camYaw))
                .rotateX((float) Math.toRadians(camPitch));

            for (RelicParticle s : PARTICLES) {
                float lifeRatio = (float) (now - s.bornMs) / (float) s.lifeMs;
                if (lifeRatio < 0.0f || lifeRatio > 1.0f) continue;

                float twinkle = MathHelper.sin(lifeRatio * (float) Math.PI);
                float size = s.maxSize * (0.45f + 0.55f * twinkle);
                int alpha = MathHelper.clamp(Math.round(twinkle * 255.0f), 0, 255);
                int col = (alpha << 24) | (s.color & 0x00FFFFFF);
                int coreWhite = (alpha << 24) | 0x00FFFFFF;

                worldMatrices.push();
                worldMatrices.translate(s.x, s.y, s.z);
                worldMatrices.multiply(billRot);
                Matrix4f sm = worldMatrices.peek().getPositionMatrix();

                if (s.isFlake) {
                    drawFlakeDiamond(sm, buffer, size, col);
                    drawFlakeDiamond(sm, buffer, size * 0.45f, coreWhite);
                } else {
                    drawStarSpike(sm, buffer, size, size * 0.24f, col);
                    drawStarSpike(sm, buffer, size * 0.58f, size * 0.15f, coreWhite);
                }
                worldMatrices.pop();
                hasVertices = true;
            }
        }

        if (hasVertices && consumers instanceof VertexConsumerProvider.Immediate imm) {
            imm.draw(layer);
        }
    }
    private static void drawDisc(Matrix4f mat, VertexConsumer vc, float cx, float cy, float r, int color, int segments) {
        for (int i = 0; i < segments; i++) {
            double a0 = (2.0 * Math.PI * i) / segments;
            double a1 = (2.0 * Math.PI * (i + 1)) / segments;
            vc.vertex(mat, cx, cy, 0.0f).color(color);
            vc.vertex(mat, cx + (float) Math.cos(a0) * r, cy + (float) Math.sin(a0) * r, 0.0f).color(color);
            vc.vertex(mat, cx + (float) Math.cos(a1) * r, cy + (float) Math.sin(a1) * r, 0.0f).color(color);
            vc.vertex(mat, cx, cy, 0.0f).color(color);
        }
    }

    private static List<Vec3d[]> buildCatmullRomPath(List<TrailSample> raw, int subdivisions) {
        List<Vec3d[]> out = new ArrayList<>();
        int n = raw.size();
        if (n < 2) return out;

        for (int i = 0; i < n - 1; i++) {
            Vec3d[] p0 = raw.get(Math.max(0, i - 1)).dots;
            Vec3d[] p1 = raw.get(i).dots;
            Vec3d[] p2 = raw.get(i + 1).dots;
            Vec3d[] p3 = raw.get(Math.min(n - 1, i + 2)).dots;

            for (int step = 0; step < subdivisions; step++) {
                float t = (float) step / (float) subdivisions;
                Vec3d[] interp = new Vec3d[4];
                for (int d = 0; d < 4; d++) {
                    interp[d] = catmullRom(p0[d], p1[d], p2[d], p3[d], t);
                }
                out.add(interp);
            }
        }
        out.add(raw.get(n - 1).dots);
        return out;
    }

    private static Vec3d catmullRom(Vec3d p0, Vec3d p1, Vec3d p2, Vec3d p3, float t) {
        float t2 = t * t;
        float t3 = t2 * t;
        double x = 0.5 * ((2.0 * p1.x) + (-p0.x + p2.x) * t + (2.0 * p0.x - 5.0 * p1.x + 4.0 * p2.x - p3.x) * t2 + (-p0.x + 3.0 * p1.x - 3.0 * p2.x + p3.x) * t3);
        double y = 0.5 * ((2.0 * p1.y) + (-p0.y + p2.y) * t + (2.0 * p0.y - 5.0 * p1.y + 4.0 * p2.y - p3.y) * t2 + (-p0.y + 3.0 * p1.y - 3.0 * p2.y + p3.y) * t3);
        double z = 0.5 * ((2.0 * p1.z) + (-p0.z + p2.z) * t + (2.0 * p0.z - 5.0 * p1.z + 4.0 * p2.z - p3.z) * t2 + (-p0.z + 3.0 * p1.z - 3.0 * p2.z + p3.z) * t3);
        return new Vec3d(x, y, z);
    }

    private static void drawRibbonSegment(Matrix4f mat, VertexConsumer vc, Vec3d a, Vec3d b, float r, int color) {
        vc.vertex(mat, (float) a.x - r, (float) a.y, (float) a.z - r).color(color);
        vc.vertex(mat, (float) a.x + r, (float) a.y, (float) a.z + r).color(color);
        vc.vertex(mat, (float) b.x + r, (float) b.y, (float) b.z + r).color(color);
        vc.vertex(mat, (float) b.x - r, (float) b.y, (float) b.z - r).color(color);

        vc.vertex(mat, (float) a.x, (float) a.y - r, (float) a.z).color(color);
        vc.vertex(mat, (float) a.x, (float) a.y + r, (float) a.z).color(color);
        vc.vertex(mat, (float) b.x, (float) b.y + r, (float) b.z).color(color);
        vc.vertex(mat, (float) b.x, (float) b.y - r, (float) b.z).color(color);
    }

    private static void drawStarSpike(Matrix4f mat, VertexConsumer vc, float len, float halfWidth, int color) {
        vc.vertex(mat, -len, 0.0f, 0.0f).color(color);
        vc.vertex(mat, 0.0f, halfWidth, 0.0f).color(color);
        vc.vertex(mat, len, 0.0f, 0.0f).color(color);
        vc.vertex(mat, 0.0f, -halfWidth, 0.0f).color(color);

        vc.vertex(mat, 0.0f, -len, 0.0f).color(color);
        vc.vertex(mat, halfWidth, 0.0f, 0.0f).color(color);
        vc.vertex(mat, 0.0f, len, 0.0f).color(color);
        vc.vertex(mat, -halfWidth, 0.0f, 0.0f).color(color);
    }

    private static void drawFlakeDiamond(Matrix4f mat, VertexConsumer vc, float size, int color) {
        vc.vertex(mat, 0.0f, size, 0.0f).color(color);
        vc.vertex(mat, size * 0.72f, 0.0f, 0.0f).color(color);
        vc.vertex(mat, 0.0f, -size, 0.0f).color(color);
        vc.vertex(mat, -size * 0.72f, 0.0f, 0.0f).color(color);
    }

    private static void drawBox(MatrixStack matrices, VertexConsumer vc,
                                float x1, float y1, float z1,
                                float x2, float y2, float z2, int color) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        vc.vertex(m, x1, y1, z2).color(color);
        vc.vertex(m, x2, y1, z2).color(color);
        vc.vertex(m, x2, y2, z2).color(color);
        vc.vertex(m, x1, y2, z2).color(color);

        vc.vertex(m, x2, y1, z1).color(color);
        vc.vertex(m, x1, y1, z1).color(color);
        vc.vertex(m, x1, y2, z1).color(color);
        vc.vertex(m, x2, y2, z1).color(color);

        vc.vertex(m, x1, y1, z1).color(color);
        vc.vertex(m, x1, y1, z2).color(color);
        vc.vertex(m, x1, y2, z2).color(color);
        vc.vertex(m, x1, y2, z1).color(color);

        vc.vertex(m, x2, y1, z2).color(color);
        vc.vertex(m, x2, y1, z1).color(color);
        vc.vertex(m, x2, y2, z1).color(color);
        vc.vertex(m, x2, y2, z2).color(color);

        vc.vertex(m, x1, y2, z2).color(color);
        vc.vertex(m, x2, y2, z2).color(color);
        vc.vertex(m, x2, y2, z1).color(color);
        vc.vertex(m, x1, y2, z1).color(color);

        vc.vertex(m, x1, y1, z1).color(color);
        vc.vertex(m, x2, y1, z1).color(color);
        vc.vertex(m, x2, y1, z2).color(color);
        vc.vertex(m, x1, y1, z2).color(color);
    }
}
