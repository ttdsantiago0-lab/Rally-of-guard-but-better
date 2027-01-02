package net.hfstack.rallyguard.mixin.compat;

import net.hfstack.rallyguard.friends.Bomber;
import net.hfstack.rallyguard.power.Arts;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * 2027-01-01: Explosion Overhaul digs its own crater for every blast, even one told to leave the ground alone (a mine, a
 * bomber's TNT, a war machine's stone, a guard's special weapon). Those keep its noise and smoke and lose the crater and
 * the broken windows.
 */
@Pseudo
@Mixin(targets = "com.vinlanx.explosionoverhaul.ServerExplosionHandler", remap = false)
public abstract class CraterMixin {
    @Unique
    private static boolean rallyguard$quiet;

    @Inject(method = "onExplosion", at = @At("HEAD"), remap = false, require = 0)
    private void rallyguard$begin(ServerLevel level, Explosion explosion, List<BlockPos> blocks, CallbackInfo ci) {
        rallyguard$quiet = explosion.getBlockInteraction() == Explosion.BlockInteraction.KEEP
                || Bomber.spareLand(explosion.getDirectSourceEntity())
                || net.hfstack.rallyguard.friends.Glyphs.spell(explosion)
                || Arts.standIn(explosion.getIndirectSourceEntity());
    }

    @Inject(method = "onExplosion", at = @At("RETURN"), remap = false, require = 0)
    private void rallyguard$end(ServerLevel level, Explosion explosion, List<BlockPos> blocks, CallbackInfo ci) {
        if (rallyguard$quiet) blocks.clear();
        rallyguard$quiet = false;
    }

    @Redirect(method = "onExplosion", at = @At(value = "INVOKE", target = "Lcom/vinlanx/explosionoverhaul/AsyncCraterManager;submit(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;F)V"), remap = false, require = 0)
    private void rallyguard$noCrater(ServerLevel level, net.minecraft.world.phys.Vec3 at, float power) {
        if (!rallyguard$quiet) rallyguard$call("com.vinlanx.explosionoverhaul.AsyncCraterManager", "submit", level, at, power);
    }

    @Redirect(method = "onExplosion", at = @At(value = "INVOKE", target = "Lcom/vinlanx/explosionoverhaul/GlassBreakingEffects;trigger(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;F)V"), remap = false, require = 0)
    private void rallyguard$wholeWindows(ServerLevel level, net.minecraft.world.phys.Vec3 at, float power) {
        if (!rallyguard$quiet) rallyguard$call("com.vinlanx.explosionoverhaul.GlassBreakingEffects", "trigger", level, at, power);
    }

    @Unique
    private static void rallyguard$call(String type, String name, ServerLevel level, net.minecraft.world.phys.Vec3 at, float power) {
        try {
            Class.forName(type).getMethod(name, ServerLevel.class, net.minecraft.world.phys.Vec3.class, float.class).invoke(null, level, at, power);
        } catch (ReflectiveOperationException e) {
            // that mod changed: the blast goes on without its crater
        }
    }
}
