package com.donutspoofer.mixin;

import com.donutspoofer.ChatBalanceListener;
import com.donutspoofer.FakePayManager;
import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.SpooferConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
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

    @Inject(method = "addMessage(Lnet/minecraft/text/Text;)V", at = @At("HEAD"), cancellable = true)
    private void onMessage(Text message, CallbackInfo ci) {
        if (message == null) return;
        if (ChatBalanceListener.isInjecting()) return;
        if (FakePayManager.isInjectingFakeMessage()) return;

        String plain = Formatting.strip(message.getString());

        Matcher elytra = ELYTRA_PRICE.matcher(plain);
        if (elytra.find()) {
            double price = MoneyFormatter.parseInput(elytra.group(1));
            if (price > 0.0) SpooferConfig.elytraPrice = price;
        }

        Matcher buy = BUY_CHEST.matcher(plain);
        if (buy.find() && SpooferConfig.fakeElytra) {
            double price = SpooferConfig.elytraPrice;
            SpooferConfig.spoofedBalance -= price;
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player != null) {
                client.player.sendMessage(
                        Text.literal("You bought 1 ").formatted(Formatting.WHITE)
                                .append(Text.literal("Elytra").formatted(Formatting.LIGHT_PURPLE))
                                .append(Text.literal(" for ").formatted(Formatting.WHITE))
                                .append(Text.literal("$ ").setStyle(Style.EMPTY.withColor(TextColor.fromRgb(65280)).withItalic(false)))
                                .append(Text.literal(MoneyFormatter.formatScoreboard(price)).formatted(Formatting.WHITE)),
                        false
                );
            }
            ci.cancel();
        }
    }
}
