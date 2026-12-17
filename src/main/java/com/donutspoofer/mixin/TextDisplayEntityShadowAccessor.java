package com.donutspoofer.mixin;

import net.minecraft.entity.decoration.DisplayEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(DisplayEntity.TextDisplayEntity.class)
public interface TextDisplayEntityShadowAccessor {

    @Invoker("getDisplayFlags")
    byte donutspoofer$getDisplayFlags();

    @Invoker("setDisplayFlags")
    void donutspoofer$setDisplayFlags(byte flags);
}
