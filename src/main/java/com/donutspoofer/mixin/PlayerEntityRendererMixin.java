package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.PlayerBalanceTracker;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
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

@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {
    private static final TextColor NEON_GREEN = TextColor.fromRgb(0x00FF00);

    @Inject(
        method = "renderLabelIfPresent(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
        at = @At("HEAD")
    )
    private void spoofNametag(PlayerEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState cameraState, CallbackInfo ci) {
        if (!SpooferConfig.enabled) return;

        Text source = (state.displayName != null && state.displayName.getString().contains("$"))
                ? state.displayName
                : (state.playerName != null && state.playerName.getString().contains("$") ? state.playerName : null);

        if (source == null) return;

        String rawFull = source.getString();
        String firstLine = rawFull.split("\n")[0];
        String cleanName = Formatting.strip(firstLine).trim();
        if (!PlayerBalanceTracker.hasBalance(cleanName)) return;

        double bal = PlayerBalanceTracker.getBalance(cleanName);
        String formatted = MoneyFormatter.formatScoreboard(bal);

        int dollarIdx = rawFull.indexOf('$');
        String prefix = (dollarIdx > 0) ? rawFull.substring(0, dollarIdx) : (firstLine + "\n");

        MutableText result = Text.literal(prefix).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false));
        result.append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)));
        result.append(Text.literal(formatted).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));

        state.displayName = result;
        state.playerName = result;
    }
}
