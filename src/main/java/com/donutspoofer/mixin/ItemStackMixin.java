package com.donutspoofer.mixin;

import com.donutspoofer.SpooferConfig;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(ItemStack.class)
public class ItemStackMixin {

    @Inject(method = "getName", at = @At("RETURN"), cancellable = true)
    public void spoofElytraName(CallbackInfoReturnable<Text> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        if (SpooferConfig.fakeElytra && stack.isOf(Items.COPPER_CHESTPLATE)) {
            cir.setReturnValue(Text.literal("Elytra").formatted(Formatting.WHITE));
        }
    }

    @Inject(method = "getTooltip", at = @At("RETURN"), cancellable = true)
    public void spoofElytraTooltip(Item.TooltipContext context, @Nullable PlayerEntity player, TooltipType type, CallbackInfoReturnable<List<Text>> cir) {
        ItemStack stack = (ItemStack) (Object) this;
        if (SpooferConfig.fakeElytra && stack.isOf(Items.COPPER_CHESTPLATE)) {
            List<Text> tooltip = cir.getReturnValue();
            // Remove the default "Copper Chestplate" line if it exists
            tooltip.removeIf(text -> text.getString().contains("Copper") || text.getString().contains("Chestplate"));
            // Add the fake enchantments
            tooltip.add(Text.literal("Unbreaking III").formatted(Formatting.GRAY));
            tooltip.add(Text.literal("Mending").formatted(Formatting.GRAY));
            cir.setReturnValue(tooltip);
        }
    }
}
