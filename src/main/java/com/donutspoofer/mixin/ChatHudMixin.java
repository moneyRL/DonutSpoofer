package com.donutspoofer.mixin;

import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.PlayerBalanceTracker;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Mixin(ChatHud.class)
public class ChatHudMixin {
    private static final Pattern ELYTRA_PRICE = Pattern.compile("(?i)elytra.*?\\$\\s*([0-9]+(?:\\.[0-9]+)?[kKmMbBtT]?)");
    private static final Pattern BUY_CHEST = Pattern.compile("(?i)You bought 1 Copper Chestplate for \\$\\s*([0-9]+(?:\\.[0-9]+)?[kKmMbBtT]?)");

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;)V", at = @At("HEAD"))
    private void onMessage(Text message, CallbackInfo ci) {
        if (message == null) return;
        String plain = Formatting.strip(message.getString());
        PlayerBalanceTracker.updateFromChat(plain);

        Matcher elytra = ELYTRA_PRICE.matcher(plain);
        if (elytra.find()) {
            double price = MoneyFormatter.parseInput(elytra.group(1));
            if (price > 0) SpooferConfig.elytraPrice = price;
        }

        Matcher buy = BUY_CHEST.matcher(plain);
        if (buy.find() && SpooferConfig.fakeElytra) {
            double price = MoneyFormatter.parseInput(buy.group(1));
            if (price > 0) {
                SpooferConfig.spoofedBalance -= price;
                SpooferConfig.elytraPrice = price;
                // Replace chat line with Elytra version
                var client = net.minecraft.client.MinecraftClient.getInstance();
                if (client.player != null) {
                    client.player.sendMessage(
                            Text.literal("You bought 1 ").formatted(Formatting.WHITE)
                                    .append(Text.literal("Elytra").formatted(Formatting.LIGHT_PURPLE))
                                    .append(Text.literal(" for ").formatted(Formatting.WHITE))
                                    .append(Text.literal("$ ").formatted(Formatting.GREEN))
                                    .append(Text.literal(MoneyFormatter.formatScoreboard(price)).formatted(Formatting.WHITE)),
                            false
                    );
                }
            }
        }
    }
}
