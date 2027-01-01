package net.hfstack.rallyguard.mixin;

import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Where a blast happens: the game keeps it to itself. */
@Mixin(Explosion.class)
public interface ExplosionLevel {
    @Accessor("level")
    Level rallyguard$level();
}
