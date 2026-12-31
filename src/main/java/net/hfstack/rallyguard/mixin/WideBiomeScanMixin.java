package net.hfstack.rallyguard.mixin;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.Set;

/**
 * 2026-12-31: before each possible ruined portal, mineshaft or trial chamber, Alex's Caves asks for every biome in a cube of
 * 80 (or 50) blocks around: up to 68,921 samples a time, 8.5 % of ALL the work of making new land. Its caves are hundreds of
 * blocks wide, so one sample every 16 blocks finds them just the same with 64 times less work. The game itself only asks for
 * small cubes (29 blocks, ocean monuments), which are untouched.
 */
@Mixin(BiomeSource.class)
public abstract class WideBiomeScanMixin {

    @Inject(method = "getBiomesWithin", at = @At("HEAD"), cancellable = true, require = 0)
    private void rallyguard$coarse(int x, int y, int z, int radius, Climate.Sampler sampler, CallbackInfoReturnable<Set<Holder<Biome>>> cir) {
        if (radius < 48) return;
        BiomeSource self = (BiomeSource) (Object) this;
        Set<Holder<Biome>> found = new HashSet<>();
        int n = (radius + 8) / 16;
        for (int i = -n; i <= n; i++) for (int j = -n; j <= n; j++) for (int k = -n; k <= n; k++) {
            found.add(self.getNoiseBiome(QuartPos.fromBlock(x + i * 16), QuartPos.fromBlock(y + j * 16), QuartPos.fromBlock(z + k * 16), sampler));
        }
        cir.setReturnValue(found);
    }
}
