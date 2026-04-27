package com.example.simplejetpacks.mixin;

import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {
    /** Exposes the protected {@code jumping} field so the server-tick code can read it. */
    @Accessor("jumping")
    boolean isJumping();
}
