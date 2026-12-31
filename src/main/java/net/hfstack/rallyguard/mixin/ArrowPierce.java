package net.hfstack.rallyguard.mixin;

import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** A ballista's bolt goes through more than one. */
@Mixin(AbstractArrow.class)
public interface ArrowPierce {
    @Invoker("setPierceLevel")
    void rallyguard$pierce(byte level);
}
