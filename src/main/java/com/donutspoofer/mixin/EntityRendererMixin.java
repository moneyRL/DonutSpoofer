package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.PlayerBalanceTracker;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    private static final TextColor NEON_GREEN = TextColor.fromRgb(0x00FF00);

    @Inject(method = "renderLabelIfPresent", at = @At("HEAD"))
    private void spoofNametagText(EntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState, CallbackInfo ci) {
        if (!SpooferConfig.enabled) return;
        if (!(state instanceof PlayerEntityRenderState)) return;
        if (state.displayName == null) return;

        String raw = state.displayName.getString();
        String firstLine = raw.split("\n")[0];
        String cleanName = Formatting.strip(firstLine).trim();

        if (cleanName.isEmpty()) return;

        if (PlayerBalanceTracker.hasBalance(cleanName)) {
            double bal = PlayerBalanceTracker.getBalance(cleanName);
            String formatted = MoneyFormatter.formatScoreboard(bal);

            MutableText result = Text.literal(cleanName + "\n")
                    .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false));
            result.append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)));
            result.append(Text.literal(formatted).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));

            state.displayName = result;
        }
    }
}
