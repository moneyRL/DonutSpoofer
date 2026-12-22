package com.donutspoofer.ui;

import com.donutspoofer.SpooferConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

import java.io.ByteArrayInputStream;
import java.util.Base64;

public final class CustomSkinRenderer {
    private CustomSkinRenderer() {}

    public static final String[] SKIN_NAMES = {
        "Tung Tung Sahur",
        "CJ (GTA)",
        "SpongeBob"
    };

    private static final Identifier TUNG_TEX_ID = Identifier.of("donut-spoofer", "dynamic/tung_sahur");
    private static boolean tungTextureLoaded = false;

    private static final String TUNG_BASE64_PNG =
        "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";

    public static void ensureTextureLoaded() {
        if (tungTextureLoaded) return;
        try {
            byte[] pngBytes = Base64.getDecoder().decode(TUNG_BASE64_PNG);
            NativeImage img = NativeImage.read(new ByteArrayInputStream(pngBytes));
            NativeImageBackedTexture tex = new NativeImageBackedTexture(() -> "phantom_tung_sahur", img);
            MinecraftClient.getInstance().getTextureManager().registerTexture(TUNG_TEX_ID, tex);
            tungTextureLoaded = true;
        } catch (Exception e) {
            System.err.println("[Phantom] Failed to load Tung Tung Sahur texture: " + e);
        }
    }
    public static void renderFirstPersonBat(
        MatrixStack matrices,
        VertexConsumerProvider consumers,
        float swingProgress,
        float equipProgress,
        int light
    ) {
        ensureTextureLoaded();
        if (!tungTextureLoaded) return;

        RenderLayer layer = RenderLayers.entityCutoutNoCull(TUNG_TEX_ID);
        VertexConsumer vc = consumers.getBuffer(layer);

        matrices.push();
        matrices.translate(0.44f, -0.36f - equipProgress * 0.45f, -0.68f);

        if (swingProgress > 0.0f) {
            float slam = MathHelper.sin(swingProgress * (float) Math.PI);
            matrices.translate(0.0f, 0.24f * MathHelper.sin(swingProgress * (float) Math.PI * 0.5f) - 0.32f * slam, -0.18f * slam);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-115.0f * slam));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(12.0f * slam));
        }

        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-75.0f));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(62.0f));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-10.0f));

        float s = 0.042f;
        matrices.scale(s, s, s);
        matrices.translate(-6.0f, -15.25f, 1.5f);

        drawTexturedCube(matrices, vc, 5.25f, 14.5f, -6.25f, 6.75f, 16.0f, 6.25f,
            32, 57, 34, 59, 37, 13, 50, 15, 34, 57, 36, 59, 37, 15, 50, 17, 10, 38, 12, 51, 12, 38, 14, 51, light);
        drawTexturedCube(matrices, vc, 4.75f, 14.0f, -12.25f, 7.25f, 16.5f, -6.25f,
            53, 33, 56, 36, 42, 32, 48, 35, 53, 45, 56, 48, 42, 35, 48, 38, 33, 42, 36, 48, 42, 38, 45, 44, light);
        drawTexturedCube(matrices, vc, 4.25f, 13.5f, -27.75f, 7.75f, 17.0f, -12.25f,
            46, 8, 50, 12, 20, 28, 36, 32, 14, 46, 18, 50, 30, 0, 46, 4, 30, 4, 34, 20, 20, 32, 24, 48, light);

        matrices.pop();
        if (consumers instanceof VertexConsumerProvider.Immediate imm) imm.draw(layer);
    }
    public static void renderCustomPlayer(
        AbstractClientPlayerEntity player,
        float tickDelta,
        MatrixStack matrices,
        VertexConsumerProvider consumers,
        int light
    ) {
        if (!SpooferConfig.customSkin) return;
        ensureTextureLoaded();

        int modelIdx = MathHelper.clamp(SpooferConfig.customSkinModel, 0, SKIN_NAMES.length - 1);
        float bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, player.lastBodyYaw, player.bodyYaw);
        double speed = player.getVelocity().horizontalLength();
        boolean walking = speed > 0.015;
        float swing = player.getHandSwingProgress(tickDelta);

        double timeSec = (System.currentTimeMillis() % 100000L) / 1000.0;
        float walkCycle = walking ? (float) Math.sin(timeSec * 11.0) : 0.0f;
        float idleBob = (float) Math.sin(timeSec * Math.PI) * 0.015f;

        matrices.push();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0f - bodyYaw));
        matrices.translate(0.0f, idleBob, 0.0f);

        if (modelIdx == 0 && tungTextureLoaded) {
            renderTungSahur(matrices, consumers, walkCycle, swing, light);
        } else if (modelIdx == 1) {
            renderDetailedCJ(matrices, consumers, walkCycle, swing);
        } else {
            renderDetailedSpongeBob(matrices, consumers, walkCycle, swing);
        }

        matrices.pop();
    }

    private static void renderTungSahur(MatrixStack matrices, VertexConsumerProvider consumers,
                                        float walkCycle, float swing, int light) {
        RenderLayer layer = RenderLayers.entityCutoutNoCull(TUNG_TEX_ID);
        VertexConsumer vc = consumers.getBuffer(layer);

        float s = 1.0f / 16.0f;
        matrices.scale(s, s, s);

        drawTexturedCube(matrices, vc, -5f, 19.25f, -6f, 5f, 47.25f, 4f,
            0, 0, 10, 28, 10, 0, 20, 28, 20, 0, 30, 28, 0, 28, 10, 56, 10, 28, 20, 38, 10, 28, 20, 38, light);
        drawTexturedCube(matrices, vc, -1f, 38.2f, -6.8f, 1f, 44.2f, -4.8f,
            37, 17, 39, 23, 39, 49, 41, 55, 49, 39, 51, 45, 45, 49, 47, 55, 32, 55, 34, 57, 57, 23, 59, 25, light);
        drawTexturedCube(matrices, vc, -2f, 36.2f, -8.0f, 2f, 38.2f, -4.8f,
            54, 51, 58, 53, 56, 35, 59, 37, 56, 21, 60, 23, 56, 37, 59, 39, 47, 49, 51, 52, 50, 0, 54, 3, light);
        drawTexturedCube(matrices, vc, -3.5f, 40.75f, -6.05f, -1.5f, 42.75f, -6.02f,
            18, 46, 20, 48, 0, 0, 1, 2, 26, 52, 28, 54, 0, 0, 1, 2, 0, 0, 2, 1, 0, 0, 2, 1, light);
        drawTexturedCube(matrices, vc, 1.5f, 40.75f, -6.05f, 3.5f, 42.75f, -6.02f,
            18, 46, 20, 48, 0, 0, 1, 2, 26, 52, 28, 54, 0, 0, 1, 2, 0, 0, 2, 1, 0, 0, 2, 1, light);

        matrices.push();
        matrices.translate(-2.5f, 19.75f, -1.0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(walkCycle * 34.0f));
        matrices.translate(2.5f, -19.75f, 1.0f);
        drawTexturedCube(matrices, vc, -3.75f, 2.25f, -2.25f, -1.25f, 20.25f, 0.5f,
            24, 32, 27, 42, 27, 32, 30, 42, 30, 32, 33, 42, 33, 32, 36, 42, 54, 48, 57, 51, 10, 55, 13, 58, light);
        drawTexturedCube(matrices, vc, -3.75f, 0.25f, -6.25f, -1.25f, 2.25f, 0.5f,
            56, 45, 59, 47, 49, 26, 56, 28, 47, 56, 50, 58, 28, 49, 35, 51, 24, 42, 27, 49, 42, 25, 45, 32, light);
        matrices.pop();

        matrices.push();
        matrices.translate(2.5f, 19.75f, -1.0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-walkCycle * 34.0f));
        matrices.translate(-2.5f, -19.75f, 1.0f);
        drawTexturedCube(matrices, vc, 1.25f, 2.25f, -2.25f, 3.75f, 20.25f, 0.5f,
            34, 4, 37, 14, 34, 14, 37, 24, 36, 24, 39, 34, 36, 34, 39, 44, 56, 18, 59, 21, 19, 56, 22, 59, light);
        drawTexturedCube(matrices, vc, 1.25f, 0.25f, -6.25f, 3.75f, 2.25f, 0.5f,
            56, 53, 59, 55, 49, 28, 56, 30, 56, 55, 59, 57, 49, 37, 56, 39, 27, 42, 30, 49, 30, 42, 33, 49, light);
        matrices.pop();

        matrices.push();
        matrices.translate(-5.5f, 32.75f, -1.0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-walkCycle * 28.0f));
        matrices.translate(5.5f, -32.75f, 1.0f);
        drawTexturedCube(matrices, vc, -7.75f, 13.5f, -2.5f, -5.0f, 33.25f, 0.5f,
            30, 20, 33, 28, 30, 20, 33, 28, 30, 20, 33, 28, 30, 20, 33, 28, 53, 17, 56, 20, 20, 53, 23, 56, light);
        matrices.pop();

        matrices.push();
        matrices.translate(5.5f, 32.75f, -1.0f);
        float attackAngle = swing > 0.0f ? -MathHelper.sin(swing * (float) Math.PI) * 95.0f : (walkCycle * 28.0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(attackAngle));
        matrices.translate(-5.5f, -32.75f, 1.0f);
        drawTexturedCube(matrices, vc, 5.0f, 13.5f, -2.5f, 7.75f, 33.25f, 0.5f,
            30, 20, 33, 28, 30, 20, 33, 28, 30, 20, 33, 28, 30, 20, 33, 28, 53, 17, 56, 20, 20, 53, 23, 56, light);
        drawTexturedCube(matrices, vc, 5.25f, 14.5f, -6.25f, 6.75f, 16.0f, 6.25f,
            32, 57, 34, 59, 37, 13, 50, 15, 34, 57, 36, 59, 37, 15, 50, 17, 10, 38, 12, 51, 12, 38, 14, 51, light);
        drawTexturedCube(matrices, vc, 4.75f, 14.0f, -12.25f, 7.25f, 16.5f, -6.25f,
            53, 33, 56, 36, 42, 32, 48, 35, 53, 45, 56, 48, 42, 35, 48, 38, 33, 42, 36, 48, 42, 38, 45, 44, light);
        drawTexturedCube(matrices, vc, 4.25f, 13.5f, -27.75f, 7.75f, 17.0f, -12.25f,
            46, 8, 50, 12, 20, 28, 36, 32, 14, 46, 18, 50, 30, 0, 46, 4, 30, 4, 34, 20, 20, 32, 24, 48, light);
        matrices.pop();

        if (consumers instanceof VertexConsumerProvider.Immediate imm) imm.draw(layer);
    }
    private static void renderDetailedCJ(MatrixStack matrices, VertexConsumerProvider consumers,
                                         float walkCycle, float swing) {
        RenderLayer layer = RenderLayers.debugQuads();
        VertexConsumer vc = consumers.getBuffer(layer);

        int skin = 0xFF5A3722;
        int skinDark = 0xFF472A18;
        int hair = 0xFF141214;
        int tankTop = 0xFFF4F6FA;
        int tankShade = 0xFFD9DEE8;
        int jeans = 0xFF1E3F6E;
        int jeansPocket = 0xFF163156;
        int belt = 0xFF18181D;
        int buckle = 0xFFEAB308;
        int shoeWhite = 0xFFF8FAFC;
        int shoeBlack = 0xFF1A1C22;
        int goldWatch = 0xFFFACC15;

        drawSolidBox(matrices, vc, -0.24f, 1.44f, -0.22f, 0.24f, 1.92f, 0.22f, skin);
        drawSolidBox(matrices, vc, -0.25f, 1.84f, -0.23f, 0.25f, 1.95f, 0.23f, hair);
        drawSolidBox(matrices, vc, -0.25f, 1.72f, -0.02f, 0.25f, 1.85f, 0.23f, hair);
        drawSolidBox(matrices, vc, -0.17f, 1.74f, -0.23f, -0.05f, 1.77f, -0.22f, hair);
        drawSolidBox(matrices, vc, 0.05f, 1.74f, -0.23f, 0.17f, 1.77f, -0.22f, hair);
        drawSolidBox(matrices, vc, -0.15f, 1.69f, -0.23f, -0.06f, 1.73f, -0.22f, 0xFFFFFFFF);
        drawSolidBox(matrices, vc, 0.06f, 1.69f, -0.23f, 0.15f, 1.73f, -0.22f, 0xFFFFFFFF);
        drawSolidBox(matrices, vc, -0.12f, 1.69f, -0.235f, -0.08f, 1.73f, -0.225f, hair);
        drawSolidBox(matrices, vc, 0.08f, 1.69f, -0.235f, 0.12f, 1.73f, -0.225f, hair);
        drawSolidBox(matrices, vc, -0.04f, 1.61f, -0.25f, 0.04f, 1.69f, -0.22f, skinDark);
        drawSolidBox(matrices, vc, -0.09f, 1.54f, -0.23f, 0.09f, 1.57f, -0.22f, hair);
        drawSolidBox(matrices, vc, -0.06f, 1.46f, -0.23f, 0.06f, 1.51f, -0.22f, hair);

        drawSolidBox(matrices, vc, -0.10f, 1.38f, -0.09f, 0.10f, 1.45f, 0.09f, skinDark);
        drawSolidBox(matrices, vc, -0.26f, 0.78f, -0.16f, 0.26f, 1.38f, 0.16f, tankTop);
        drawSolidBox(matrices, vc, -0.14f, 1.24f, -0.165f, 0.14f, 1.39f, -0.155f, skin);
        drawSolidBox(matrices, vc, -0.265f, 0.78f, -0.15f, -0.23f, 1.37f, 0.15f, tankShade);
        drawSolidBox(matrices, vc, 0.23f, 0.78f, -0.15f, 0.265f, 1.37f, 0.15f, tankShade);
        drawSolidBox(matrices, vc, -0.265f, 0.74f, -0.165f, 0.265f, 0.79f, 0.165f, belt);
        drawSolidBox(matrices, vc, -0.05f, 0.735f, -0.172f, 0.05f, 0.795f, -0.162f, buckle);

        matrices.push();
        matrices.translate(-0.34f, 1.34f, 0.0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-walkCycle * 30.0f));
        matrices.translate(0.34f, -1.34f, 0.0f);
        drawSolidBox(matrices, vc, -0.42f, 0.76f, -0.10f, -0.26f, 1.38f, 0.10f, skin);
        drawSolidBox(matrices, vc, -0.425f, 0.86f, -0.105f, -0.255f, 0.90f, 0.105f, goldWatch);
        matrices.pop();

        matrices.push();
        matrices.translate(0.34f, 1.34f, 0.0f);
        float armAngle = swing > 0.0f ? -MathHelper.sin(swing * (float) Math.PI) * 85.0f : (walkCycle * 30.0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(armAngle));
        matrices.translate(-0.34f, -1.34f, 0.0f);
        drawSolidBox(matrices, vc, 0.26f, 0.76f, -0.10f, 0.42f, 1.38f, 0.10f, skin);
        matrices.pop();

        matrices.push();
        matrices.translate(-0.13f, 0.74f, 0.0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(walkCycle * 34.0f));
        matrices.translate(0.13f, -0.74f, 0.0f);
        drawSolidBox(matrices, vc, -0.25f, 0.12f, -0.15f, -0.02f, 0.74f, 0.15f, jeans);
        drawSolidBox(matrices, vc, -0.255f, 0.42f, -0.10f, -0.245f, 0.62f, 0.10f, jeansPocket);
        drawSolidBox(matrices, vc, -0.25f, 0.0f, -0.21f, -0.02f, 0.12f, 0.15f, shoeWhite);
        drawSolidBox(matrices, vc, -0.255f, 0.04f, -0.12f, -0.015f, 0.09f, 0.04f, shoeBlack);
        matrices.pop();

        matrices.push();
        matrices.translate(0.13f, 0.74f, 0.0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-walkCycle * 34.0f));
        matrices.translate(-0.13f, -0.74f, 0.0f);
        drawSolidBox(matrices, vc, 0.02f, 0.12f, -0.15f, 0.25f, 0.74f, 0.15f, jeans);
        drawSolidBox(matrices, vc, 0.245f, 0.42f, -0.10f, 0.255f, 0.62f, 0.10f, jeansPocket);
        drawSolidBox(matrices, vc, 0.02f, 0.0f, -0.21f, 0.25f, 0.12f, 0.15f, shoeWhite);
        drawSolidBox(matrices, vc, 0.015f, 0.04f, -0.12f, 0.255f, 0.09f, 0.04f, shoeBlack);
        matrices.pop();

        if (consumers instanceof VertexConsumerProvider.Immediate imm) imm.draw(layer);
    }
    private static void renderDetailedSpongeBob(MatrixStack matrices, VertexConsumerProvider consumers,
                                                float walkCycle, float swing) {
        RenderLayer layer = RenderLayers.debugQuads();
        VertexConsumer vc = consumers.getBuffer(layer);

        int yellow = 0xFFFDE02D;
        int yellowRim = 0xFFE5C419;
        int pore = 0xFFB89E14;
        int shirt = 0xFFFFFFFF;
        int tieRed = 0xFFE11D2E;
        int pants = 0xFF6B3F1D;
        int beltBlack = 0xFF14151A;
        int eyeBlue = 0xFF2596FF;
        int cheekPink = 0xFFF472B6;
        int shoeBlack = 0xFF111216;

        drawSolidBox(matrices, vc, -0.36f, 0.76f, -0.20f, 0.36f, 1.88f, 0.20f, yellow);
        drawSolidBox(matrices, vc, -0.37f, 1.85f, -0.21f, 0.37f, 1.90f, 0.21f, yellowRim);

        drawSolidBox(matrices, vc, -0.30f, 1.66f, -0.205f, -0.22f, 1.75f, -0.195f, pore);
        drawSolidBox(matrices, vc, 0.23f, 1.62f, -0.205f, 0.31f, 1.71f, -0.195f, pore);
        drawSolidBox(matrices, vc, -0.29f, 0.92f, -0.205f, -0.21f, 1.00f, -0.195f, pore);
        drawSolidBox(matrices, vc, 0.22f, 0.95f, -0.205f, 0.30f, 1.04f, -0.195f, pore);

        drawSolidBox(matrices, vc, -0.22f, 1.38f, -0.215f, -0.02f, 1.60f, -0.195f, 0xFFFFFFFF);
        drawSolidBox(matrices, vc, 0.02f, 1.38f, -0.215f, 0.22f, 1.60f, -0.195f, 0xFFFFFFFF);
        drawSolidBox(matrices, vc, -0.16f, 1.43f, -0.22f, -0.06f, 1.53f, -0.205f, eyeBlue);
        drawSolidBox(matrices, vc, 0.06f, 1.43f, -0.22f, 0.16f, 1.53f, -0.205f, eyeBlue);
        drawSolidBox(matrices, vc, -0.13f, 1.46f, -0.225f, -0.09f, 1.50f, -0.21f, 0xFF000000);
        drawSolidBox(matrices, vc, 0.09f, 1.46f, -0.225f, 0.13f, 1.50f, -0.21f, 0xFF000000);

        drawSolidBox(matrices, vc, -0.19f, 1.60f, -0.21f, -0.16f, 1.66f, -0.20f, 0xFF000000);
        drawSolidBox(matrices, vc, -0.13f, 1.60f, -0.21f, -0.10f, 1.67f, -0.20f, 0xFF000000);
        drawSolidBox(matrices, vc, -0.07f, 1.60f, -0.21f, -0.04f, 1.66f, -0.20f, 0xFF000000);
        drawSolidBox(matrices, vc, 0.04f, 1.60f, -0.21f, 0.07f, 1.66f, -0.20f, 0xFF000000);
        drawSolidBox(matrices, vc, 0.10f, 1.60f, -0.21f, 0.13f, 1.67f, -0.20f, 0xFF000000);
        drawSolidBox(matrices, vc, 0.16f, 1.60f, -0.21f, 0.19f, 1.66f, -0.20f, 0xFF000000);

        drawSolidBox(matrices, vc, -0.04f, 1.32f, -0.32f, 0.04f, 1.40f, -0.20f, yellowRim);
        drawSolidBox(matrices, vc, -0.26f, 1.24f, -0.21f, -0.17f, 1.32f, -0.20f, cheekPink);
        drawSolidBox(matrices, vc, 0.17f, 1.24f, -0.21f, 0.26f, 1.32f, -0.20f, cheekPink);
        drawSolidBox(matrices, vc, -0.16f, 1.15f, -0.21f, 0.16f, 1.19f, -0.20f, 0xFF7F1D1D);
        drawSolidBox(matrices, vc, -0.09f, 1.08f, -0.215f, -0.015f, 1.15f, -0.20f, 0xFFFFFFFF);
        drawSolidBox(matrices, vc, 0.015f, 1.08f, -0.215f, 0.09f, 1.15f, -0.20f, 0xFFFFFFFF);

        drawSolidBox(matrices, vc, -0.365f, 0.64f, -0.205f, 0.365f, 0.78f, 0.205f, shirt);
        drawSolidBox(matrices, vc, -0.04f, 0.70f, -0.215f, 0.04f, 0.77f, -0.205f, tieRed);
        drawSolidBox(matrices, vc, -0.055f, 0.54f, -0.215f, 0.055f, 0.70f, -0.205f, tieRed);
        drawSolidBox(matrices, vc, -0.365f, 0.44f, -0.205f, 0.365f, 0.64f, 0.205f, pants);
        for (float bx : new float[]{-0.28f, -0.10f, 0.08f, 0.26f}) {
            drawSolidBox(matrices, vc, bx - 0.04f, 0.59f, -0.212f, bx + 0.04f, 0.63f, -0.202f, beltBlack);
        }

        matrices.push();
        matrices.translate(-0.42f, 1.04f, 0.0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-walkCycle * 30.0f));
        matrices.translate(0.42f, -1.04f, 0.0f);
        drawSolidBox(matrices, vc, -0.47f, 0.94f, -0.07f, -0.365f, 1.08f, 0.07f, shirt);
        drawSolidBox(matrices, vc, -0.45f, 0.52f, -0.045f, -0.38f, 0.94f, 0.045f, yellow);
        matrices.pop();

        matrices.push();
        matrices.translate(0.42f, 1.04f, 0.0f);
        float armAngle = swing > 0.0f ? -MathHelper.sin(swing * (float) Math.PI) * 85.0f : (walkCycle * 30.0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(armAngle));
        matrices.translate(-0.42f, -1.04f, 0.0f);
        drawSolidBox(matrices, vc, 0.365f, 0.94f, -0.07f, 0.47f, 1.08f, 0.07f, shirt);
        drawSolidBox(matrices, vc, 0.38f, 0.52f, -0.045f, 0.45f, 0.94f, 0.045f, yellow);
        matrices.pop();

        matrices.push();
        matrices.translate(-0.16f, 0.44f, 0.0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(walkCycle * 34.0f));
        matrices.translate(0.16f, -0.44f, 0.0f);
        drawSolidBox(matrices, vc, -0.21f, 0.36f, -0.06f, -0.11f, 0.44f, 0.06f, pants);
        drawSolidBox(matrices, vc, -0.195f, 0.20f, -0.04f, -0.125f, 0.36f, 0.04f, yellow);
        drawSolidBox(matrices, vc, -0.20f, 0.10f, -0.045f, -0.12f, 0.20f, 0.045f, 0xFFFFFFFF);
        drawSolidBox(matrices, vc, -0.205f, 0.16f, -0.05f, -0.115f, 0.18f, 0.05f, tieRed);
        drawSolidBox(matrices, vc, -0.23f, 0.0f, -0.17f, -0.09f, 0.10f, 0.09f, shoeBlack);
        matrices.pop();

        matrices.push();
        matrices.translate(0.16f, 0.44f, 0.0f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-walkCycle * 34.0f));
        matrices.translate(-0.16f, -0.44f, 0.0f);
        drawSolidBox(matrices, vc, 0.11f, 0.36f, -0.06f, 0.21f, 0.44f, 0.06f, pants);
        drawSolidBox(matrices, vc, 0.125f, 0.20f, -0.04f, 0.195f, 0.36f, 0.04f, yellow);
        drawSolidBox(matrices, vc, 0.12f, 0.10f, -0.045f, 0.20f, 0.20f, 0.045f, 0xFFFFFFFF);
        drawSolidBox(matrices, vc, 0.115f, 0.16f, -0.05f, 0.205f, 0.18f, 0.05f, tieRed);
        drawSolidBox(matrices, vc, 0.09f, 0.0f, -0.17f, 0.23f, 0.10f, 0.09f, shoeBlack);
        matrices.pop();

        if (consumers instanceof VertexConsumerProvider.Immediate imm) imm.draw(layer);
    }
    private static void drawTexturedCube(
        MatrixStack matrices, VertexConsumer vc,
        float x1, float y1, float z1, float x2, float y2, float z2,
        float nu1, float nv1, float nu2, float nv2,
        float eu1, float ev1, float eu2, float ev2,
        float su1, float sv1, float su2, float sv2,
        float wu1, float wv1, float wu2, float wv2,
        float uu1, float uv1, float uu2, float uv2,
        float du1, float dv1, float du2, float dv2,
        int light
    ) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        float t = 64.0f;
        quadUv(m, vc, x2, y1, z1, x1, y1, z1, x1, y2, z1, x2, y2, z1, nu1/t, nv2/t, nu2/t, nv1/t, 0, 0, -1, light);
        quadUv(m, vc, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, su1/t, sv2/t, su2/t, sv1/t, 0, 0, 1, light);
        quadUv(m, vc, x2, y1, z2, x2, y1, z1, x2, y2, z1, x2, y2, z2, eu1/t, ev2/t, eu2/t, ev1/t, 1, 0, 0, light);
        quadUv(m, vc, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, wu1/t, wv2/t, wu2/t, wv1/t, -1, 0, 0, light);
        quadUv(m, vc, x1, y2, z2, x2, y2, z2, x2, y2, z1, x1, y2, z1, uu1/t, uv2/t, uu2/t, uv1/t, 0, 1, 0, light);
        quadUv(m, vc, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, du1/t, dv2/t, du2/t, dv1/t, 0, -1, 0, light);
    }

    private static void quadUv(Matrix4f m, VertexConsumer vc,
                               float x1, float y1, float z1, float x2, float y2, float z2,
                               float x3, float y3, float z3, float x4, float y4, float z4,
                               float u1, float v1, float u2, float v2,
                               float nx, float ny, float nz, int light) {
        vc.vertex(m, x1, y1, z1).color(0xFFFFFFFF).texture(u1, v1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(nx, ny, nz);
        vc.vertex(m, x2, y2, z2).color(0xFFFFFFFF).texture(u2, v1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(nx, ny, nz);
        vc.vertex(m, x3, y3, z3).color(0xFFFFFFFF).texture(u2, v2).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(nx, ny, nz);
        vc.vertex(m, x4, y4, z4).color(0xFFFFFFFF).texture(u1, v2).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(nx, ny, nz);
    }

    private static void drawSolidBox(MatrixStack matrices, VertexConsumer vc,
                                     float x1, float y1, float z1, float x2, float y2, float z2, int col) {
        Matrix4f m = matrices.peek().getPositionMatrix();
        vc.vertex(m, x1, y1, z2).color(col); vc.vertex(m, x2, y1, z2).color(col); vc.vertex(m, x2, y2, z2).color(col); vc.vertex(m, x1, y2, z2).color(col);
        vc.vertex(m, x2, y1, z1).color(col); vc.vertex(m, x1, y1, z1).color(col); vc.vertex(m, x1, y2, z1).color(col); vc.vertex(m, x2, y2, z1).color(col);
        vc.vertex(m, x1, y1, z1).color(col); vc.vertex(m, x1, y1, z2).color(col); vc.vertex(m, x1, y2, z2).color(col); vc.vertex(m, x1, y2, z1).color(col);
        vc.vertex(m, x2, y1, z2).color(col); vc.vertex(m, x2, y1, z1).color(col); vc.vertex(m, x2, y2, z1).color(col); vc.vertex(m, x2, y2, z2).color(col);
        vc.vertex(m, x1, y2, z2).color(col); vc.vertex(m, x2, y2, z2).color(col); vc.vertex(m, x2, y2, z1).color(col); vc.vertex(m, x1, y2, z1).color(col);
        vc.vertex(m, x1, y1, z1).color(col); vc.vertex(m, x2, y1, z1).color(col); vc.vertex(m, x2, y1, z2).color(col); vc.vertex(m, x1, y1, z2).color(col);
    }
}
