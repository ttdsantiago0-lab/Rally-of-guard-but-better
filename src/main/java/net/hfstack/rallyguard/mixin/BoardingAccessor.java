package net.hfstack.rallyguard.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Whoever jumps from ship to ship can't wait three seconds to sit down again. */
@Mixin(Entity.class)
public interface BoardingAccessor {
    @Accessor("boardingCooldown")
    void rallyguard$setBoardingCooldown(int ticks);
}
