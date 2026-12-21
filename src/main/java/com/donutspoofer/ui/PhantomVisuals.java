package com.donutspoofer.ui;

import com.donutspoofer.SpooferConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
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
        { 0xFF5A1E9C, 0xFF9B4DFF, 0xFFE07BFF, 0xFF0E0F16, 0xFF5CE1FF }, // 0: Phantom Fade
        { 0xFF090A0F, 0xFF12141D, 0xFF3A4154, 0xFF06070A, 0xFF232734 }, // 1: Full Black (Obsidian)
        { 0xFFEAF2FF, 0xFFFFFFFF, 0xFFB8ECFF, 0xFFD8E2F0, 0xFFFFFFFF }, // 2: Full White (Arctic)
        { 0xFF7A091E, 0xFFC81432, 0xFFFF4D6D, 0xFF12080C, 0xFFFF2A55 }, // 3: Doppler Ruby
        { 0xFF096B3A, 0xFF10B968, 0xFF6EE7B7, 0xFF081410, 0xFF34D399 }, // 4: Emerald
        { 0xFFB8860B, 0xFFEAB308, 0xFFFEF08A, 0xFF171308, 0xFFFACC15 }, // 5: 24K Gold
        { 0xFF0369A1, 0xFF0EA5E9, 0xFFBAE6FD, 0xFF07111A, 0xFF38BDF8 }  // 6: Cyber Cyan
    };

    private static long spinStartMs = 0L;
    private static final long SPIN_DURATION_MS = 1150L;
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
        boolean isFlake; // true = diamond crystal flake, false = 4-point star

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

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(PhantomVisuals::onClientTick);
        WorldRenderEvents.AFTER_ENTITIES.register(ctx -> {
            renderWorldEffects(ctx.matrices(), ctx.consumers());
        });
    }

    public static void triggerButterflySpin() {
        spinStartMs = System.currentTimeMillis();
    }

    public static float getSpinProgress() {
        if (spinStartMs == 0L) return -1.0f;
        long elapsed = System.currentTimeMillis() - spinStartMs;
        if (elapsed >= SPIN_DURATION_MS) {
            spinStartMs = 0L;
            return -1.0f;
        }
        return (float) elapsed / (float) SPIN_DURATION_MS;
    }

    private static void onClientTick(MinecraftClient mc) {
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.world == null) {
            TRAIL.clear();
            PARTICLES.clear();
            return;
        }

        // Direct key polling backup in addition to KeyboardMixin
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

        // 1. 4-Line Die-Dot Trail: hidden inside back when standing still; appears ONLY when running/moving & fades over 2 blocks
        if (SpooferConfig.backTrail) {
            double dx = player.getX() - player.lastX;
            double dy = player.getY() - player.lastY;
            double dz = player.getZ() - player.lastZ;
            double speedSq = dx * dx + dy * dy + dz * dz;

            if (speedSq > 0.0012) {
                float bodyYawRad = (float) Math.toRadians(player.bodyYaw);
                Vec3d backDir = new Vec3d(Math.sin(bodyYawRad), 0.0, -Math.cos(bodyYawRad));
                Vec3d rightDir = new Vec3d(-Math.cos(bodyYawRad), 0.0, -Math.sin(bodyYawRad));

                // Anchored inside/flush with player's back so it never pokes out when standing still
                Vec3d baseCenter = new Vec3d(player.getX(), player.getY() + 1.08, player.getZ())
                        .add(backDir.multiply(0.10));

                double halfW = 0.13;
                double halfH = 0.13;
                Vec3d[] dots = new Vec3d[] {
                    baseCenter.add(rightDir.multiply(-halfW)).add(0, halfH, 0),
                    baseCenter.add(rightDir.multiply(halfW)).add(0, halfH, 0),
                    baseCenter.add(rightDir.multiply(-halfW)).add(0, -halfH, 0),
                    baseCenter.add(rightDir.multiply(halfW)).add(0, -halfH, 0)
                };

                TRAIL.add(new TrailSample(dots, baseCenter, now));
            }

            // Trim trail so it never exceeds ~2.0 blocks behind you and fades cleanly
            Vec3d currentPos = new Vec3d(player.getX(), player.getY() + 1.08, player.getZ());
            TRAIL.removeIf(s -> (now - s.timeMs > 480L) || (s.center.distanceTo(currentPos) > 2.0));
        } else {
            TRAIL.clear();
        }

        // 2. Hand Aura stars & glitters around right hand
        if (SpooferConfig.handAura) {
            float yawRad = (float) Math.toRadians(player.bodyYaw);
            Vec3d forward = new Vec3d(-Math.sin(yawRad), 0.0, Math.cos(yawRad));
            Vec3d right = new Vec3d(-Math.cos(yawRad), 0.0, -Math.sin(yawRad));
            Vec3d handPos = new Vec3d(player.getX(), player.getY() + 0.92, player.getZ())
                    .add(right.multiply(0.36))
                    .add(forward.multiply(0.24));

            for (int i = 0; i < 3; i++) {
                double ox = (RNG.nextDouble() - 0.5) * 0.34;
                double oy = (RNG.nextDouble() - 0.5) * 0.34;
                double oz = (RNG.nextDouble() - 0.5) * 0.34;
                int col = (RNG.nextBoolean()) ? accent : 0xFFFFFFFF;
                PARTICLES.add(new RelicParticle(
                        handPos.x + ox, handPos.y + oy, handPos.z + oz,
                        (RNG.nextDouble() - 0.5) * 0.008,
                        0.006 + RNG.nextDouble() * 0.01,
                        (RNG.nextDouble() - 0.5) * 0.008,
                        0.050f + RNG.nextFloat() * 0.030f,
                        col,
                        550L + RNG.nextInt(350),
                        RNG.nextBoolean()
                ));
            }
        }

        // 3. Relics (stars & clean diamond flakes 1-2 blocks out on all sides, 1 block below & above)
        if (SpooferConfig.bodyGlint) {
            for (int i = 0; i < 4; i++) {
                double angle = RNG.nextDouble() * Math.PI * 2.0;
                double dist = 0.6 + RNG.nextDouble() * 1.4;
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
                        (RNG.nextDouble() - 0.5) * 0.006,
                        (RNG.nextDouble() - 0.3) * 0.008,
                        (RNG.nextDouble() - 0.5) * 0.006,
                        0.065f + RNG.nextFloat() * 0.050f,
                        col,
                        1050L + RNG.nextInt(650),
                        i % 2 == 0 // alternate between 4-point stars and crisp crystal flakes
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
    }
    public static void renderFirstPersonButterflyKnife(MatrixStack matrices, VertexConsumerProvider consumers, float tickDelta) {
        float spin = getSpinProgress();
        if (!SpooferConfig.butterflyAlwaysShow && spin < 0.0f) return;

        int skinIdx = MathHelper.clamp(SpooferConfig.butterflySkin, 0, KNIFE_SKIN_COLORS.length - 1);
        int[] palette = KNIFE_SKIN_COLORS[skinIdx];
        int bladeMain = palette[0];
        int bladeTip = palette[1];
        int bladeEdge = palette[2];
        int handleBody = palette[3];
        int handleAccent = palette[4];

        matrices.push();

        // Positioned right above/inside your visible right hand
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

        matrices.scale(0.38f, 0.38f, 0.38f);
        RenderLayer layer = RenderLayers.debugQuads();
        VertexConsumer vc = consumers.getBuffer(layer);

        // Curved Blade
        drawBox(matrices, vc, -0.025f, 0.05f, -0.012f, 0.025f, 0.62f, 0.012f, bladeMain);
        matrices.push();
        matrices.translate(0.0f, 0.62f, 0.0f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-18.0f));
        drawBox(matrices, vc, -0.022f, 0.0f, -0.010f, 0.018f, 0.24f, 0.010f, bladeTip);
        drawBox(matrices, vc, 0.014f, -0.58f, -0.013f, 0.028f, 0.23f, 0.013f, bladeEdge);
        matrices.pop();

        // Pivot Guard
        drawBox(matrices, vc, -0.055f, -0.03f, -0.024f, 0.055f, 0.05f, 0.024f, 0xFF14161E);

        // Articulated Left & Right Handles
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
        if (consumers instanceof VertexConsumerProvider.Immediate imm) {
            imm.draw(layer);
        }
    }

    /**
     * Renders orbiting stars & glitters around the player's right hand in first-person.
     */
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
            float size = 0.018f + pulse * 0.014f;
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

    private static void renderWorldEffects(MatrixStack matrices, VertexConsumerProvider consumers) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || matrices == null || consumers == null) return;
        if (!SpooferConfig.backTrail && !SpooferConfig.handAura && !SpooferConfig.bodyGlint) return;

        var camera = mc.gameRenderer.getCamera();
        Vec3d camPos = camera.getCameraPos();
        float camYaw = camera.getYaw();
        float camPitch = camera.getPitch();

        MatrixStack worldMatrices = new MatrixStack();
        worldMatrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camPitch));
        worldMatrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camYaw + 180.0f));
        worldMatrices.translate(-camPos.x, -camPos.y, -camPos.z);

        Matrix4f mat = worldMatrices.peek().getPositionMatrix();
        long now = System.currentTimeMillis();
        int accent = UiConfig.theme().accent | 0xFF000000;

        RenderLayer layer = RenderLayers.debugQuads();
        VertexConsumer buffer = consumers.getBuffer(layer);
        boolean hasVertices = false;

        // 1. 4-line dice-dot ([::]) Catmull-Rom curved trail (2-block fade when running)
        if (SpooferConfig.backTrail && TRAIL.size() >= 2) {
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

        // 2. Relics (4-point stars + crisp crystal flakes) & Hand Aura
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
                    // Crisp geometric crystal flake (rotated diamond)
                    drawFlakeDiamond(sm, buffer, size, col);
                    drawFlakeDiamond(sm, buffer, size * 0.45f, coreWhite);
                } else {
                    // 4-point twinkling star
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
