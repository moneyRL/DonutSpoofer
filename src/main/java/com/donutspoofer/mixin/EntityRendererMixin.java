package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.PlayerBalanceTracker;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    private static final TextColor NEON_GREEN = TextColor.fromRgb(0x00FF00);

    // 1. Modify the render state's displayName for tracked players
    @Inject(method = "updateRenderState", at = @At("TAIL"), require = 0)
    private void spoofNametagState(Entity entity, EntityRenderState state, float tickDelta, CallbackInfo ci) {
        if (!SpooferConfig.enabled || !(entity instanceof PlayerEntity)) return;

        String playerName = entity.getName().getString();
        if (PlayerBalanceTracker.hasBalance(playerName)) {
            double bal = PlayerBalanceTracker.getBalance(playerName);
            String formatted = MoneyFormatter.formatScoreboard(bal);

            MutableText result = Text.literal(playerName + "\n")
                .setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false));
            result.append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)));
            result.append(Text.literal(formatted).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));

            state.displayName = result;
        }
    }

    // 2. Hide DonutSMP's original BELOW_NAME "$ 0" box when spoofer is enabled
    @Redirect(
        method = "renderLabelIfPresent",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/scoreboard/Scoreboard;getObjectiveForSlot(Lnet/minecraft/scoreboard/ScoreboardDisplaySlot;)Lnet/minecraft/scoreboard/ScoreboardObjective;"),
        require = 0
    )
    private ScoreboardObjective hideBelowNameObjective(Scoreboard scoreboard, ScoreboardDisplaySlot slot) {
        if (SpooferConfig.enabled) {
            return null;
        }
        return scoreboard.getObjectiveForSlot(slot);
    }
}
