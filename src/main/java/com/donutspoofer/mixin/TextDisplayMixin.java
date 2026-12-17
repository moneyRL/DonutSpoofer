package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.PlayerBalanceTracker;
import com.donutspoofer.SpooferConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DisplayEntity.TextDisplayEntity.class)
public class TextDisplayMixin {
    private static final TextColor NEON_GREEN = TextColor.fromRgb(0x00FF00);

    @Inject(method = "getText", at = @At("RETURN"), cancellable = true, require = 0)
    private void spoofTextDisplay(CallbackInfoReturnable<Text> cir) {
        if (!SpooferConfig.enabled) return;
        Text original = cir.getReturnValue();
        if (original == null) return;

        String raw = Formatting.strip(original.getString()).trim();
        if (!raw.startsWith("$")) return;

        Entity self = (Entity) (Object) this;
        Entity vehicle = self.getVehicle();
        if (!(vehicle instanceof PlayerEntity player)) return;

        String playerName = player.getName().getString();
        if (!PlayerBalanceTracker.hasBalance(playerName)) return;

        double bal = PlayerBalanceTracker.getBalance(playerName);
        String formatted = MoneyFormatter.formatScoreboard(bal);

        MutableText result = Text.empty();
        result.append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(NEON_GREEN).withBold(false)));
        result.append(Text.literal(formatted).setStyle(Style.EMPTY.withColor(Formatting.WHITE).withBold(false)));
        cir.setReturnValue(result);
    }
}
