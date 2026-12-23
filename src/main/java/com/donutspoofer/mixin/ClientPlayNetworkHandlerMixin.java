/*
 * Decompiled with https://jar.tools
 */
package com.donutspoofer.mixin;

import com.donutspoofer.FakeNametagManager;
import com.donutspoofer.MoneyFormatter;
import com.donutspoofer.PlayerBalanceTracker;
import com.donutspoofer.SpooferConfig;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_310;
import net.minecraft.class_3417;
import net.minecraft.class_5250;
import net.minecraft.class_5251;
import net.minecraft.class_634;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_634.class})
public class ClientPlayNetworkHandlerMixin {
    private static final class_5251 DONUT_GREEN = class_5251.method_27717(65280);

    @Inject(method={"method_45730"}, at={@At(value="HEAD")}, cancellable=true)
    private void interceptCommand(String command, CallbackInfo ci) {
        if (!SpooferConfig.enabled) {
            return;
        }
        String cmd = command.trim();
        String lower = cmd.toLowerCase();
        if (lower.startsWith("pay ")) {
            ci.cancel();
            String[] parts = cmd.split("\\s+");
            if (parts.length != 3) {
                this.send((class_2561)class_2561.method_43470("Usage: /pay <player> <amount>").method_27692(class_124.field_1061));
                return;
            }
            String target = parts[1];
            String displayTarget = PlayerBalanceTracker.getExactName(target);
            double payAmount = MoneyFormatter.parseInput(parts[2]);
            if (payAmount <= 0.0) {
                this.send((class_2561)class_2561.method_43470("Invalid amount!").method_27692(class_124.field_1061));
                return;
            }
            double tax = Math.max(1.0, (double)Math.round(payAmount * 0.02));
            double total = payAmount + tax;
            if (SpooferConfig.spoofedBalance < total) {
                this.send((class_2561)class_2561.method_43470("You don't have enough money!").method_27692(class_124.field_1061));
                return;
            }
            SpooferConfig.spoofedBalance = SpooferConfig.spoofedBalance - total;
            PlayerBalanceTracker.addPayment(displayTarget, payAmount);
            FakeNametagManager.refresh(displayTarget);
            class_746 player = class_310.method_1551().field_1724;
            if (player != null) {
                player.method_5783(class_3417.field_14627, 0.5f, 1f);
            }
            class_5250 msg = class_2561.method_43473().method_10852(class_2561.method_43470("You paid " + displayTarget + " ").method_10862(class_2583.field_24360.method_10977(class_124.field_1068).method_10978(Boolean.valueOf(false)))).method_10852(class_2561.method_43470("$ ").method_10862(class_2583.field_24360.method_27703(DONUT_GREEN).method_10982(Boolean.valueOf(false)).method_10978(Boolean.valueOf(false)))).method_10852(class_2561.method_43470(MoneyFormatter.formatPayAmount(payAmount)).method_10862(class_2583.field_24360.method_10977(class_124.field_1068).method_10978(Boolean.valueOf(false)))).method_10852(class_2561.method_43470(" (+").method_10862(class_2583.field_24360.method_10977(class_124.field_1080).method_10978(Boolean.valueOf(true)))).method_10852(class_2561.method_43470("$ ").method_10862(class_2583.field_24360.method_27703(DONUT_GREEN).method_10982(Boolean.valueOf(false)).method_10978(Boolean.valueOf(true)))).method_10852(class_2561.method_43470(MoneyFormatter.formatChatAmount(tax) + " tax)").method_10862(class_2583.field_24360.method_10977(class_124.field_1080).method_10978(Boolean.valueOf(true))));
            this.send(msg);
            return;
        }
        if (lower.equals("bal") || lower.equals("balance") || lower.equals("money") || lower.startsWith("bal ") || lower.startsWith("balance ") || lower.startsWith("money ")) {
            String[] parts = cmd.split("\\s+");
            String base = parts[0].toLowerCase();
            class_746 player = class_310.method_1551().field_1724;
            if (player == null) {
                return;
            }
            String self = player.method_5477().getString();
            String displaySelf = !(SpooferConfig.spoofName == null) && (!(SpooferConfig.spoofName.isEmpty())) ? SpooferConfig.spoofName : self;
            if (parts.length == 1) {
                ci.cancel();
                if (base.equals("money")) {
                    this.sendMoneyFull();
                } else {
                    this.sendBalance(displaySelf, SpooferConfig.spoofedBalance);
                }
            } else {
                if (parts.length == 2) {
                    String target = parts[1];
                    if (target.equalsIgnoreCase(self) || target.equalsIgnoreCase(displaySelf)) {
                        ci.cancel();
                        if (base.equals("money")) {
                            this.sendMoneyFull();
                        } else {
                            this.sendBalance(displaySelf, SpooferConfig.spoofedBalance);
                        }
                    } else {
                        if (PlayerBalanceTracker.hasBalance(target)) {
                            ci.cancel();
                            this.sendBalance((String)PlayerBalanceTracker.getDisplayName(target), PlayerBalanceTracker.getBalance(target));
                        }
                    }
                }
            }
        }
    }

    private void sendMoneyFull() {
        class_746 p = class_310.method_1551().field_1724;
        if (p == null) {
            return;
        }
        class_5250 t = class_2561.method_43473().method_10852(class_2561.method_43470("You have ").method_27692(class_124.field_1068)).method_10852(class_2561.method_43470("$ ").method_10862(class_2583.field_24360.method_27703(DONUT_GREEN).method_10982(Boolean.valueOf(false)))).method_10852(class_2561.method_43470(MoneyFormatter.formatFull(SpooferConfig.spoofedBalance)).method_27692(class_124.field_1068));
        p.method_7353(t, false);
        p.method_7353(t, true);
    }

    private void sendBalance(String name, double amount) {
        class_746 p = class_310.method_1551().field_1724;
        if (p == null) {
            return;
        }
        class_5250 t = class_2561.method_43473().method_10852(class_2561.method_43470(name + " has ").method_27692(class_124.field_1068)).method_10852(class_2561.method_43470("$ ").method_10862(class_2583.field_24360.method_27703(DONUT_GREEN).method_10982(Boolean.valueOf(false)))).method_10852(class_2561.method_43470(MoneyFormatter.formatScoreboard(amount)).method_27692(class_124.field_1068));
        p.method_7353(t, false);
        p.method_7353(t, true);
    }

    private void send(class_2561 t) {
        class_746 p = class_310.method_1551().field_1724;
        if (p != null) {
            p.method_7353(t, false);
        }
    }
}
