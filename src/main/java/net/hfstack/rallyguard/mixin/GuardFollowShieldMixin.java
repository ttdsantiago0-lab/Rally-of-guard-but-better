package net.hfstack.rallyguard.mixin;

import net.hfstack.rallyguard.combat.FieldManual;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import tallestegg.guardvillagers.common.entities.Guard;

/**
 * F689 (O3; key {@code [fieldManual] followShieldDuringRetreat}, default true = nothing changes; sim tag
 * {@code retreat:noFollow} forces it): an owned guard with an ordered retreat under way does not START Guard Villagers'
 * {@code FollowShieldGuards} "phalanx" goal. That goal (priority 6, no flags, so nothing blocks it) starts whenever a
 * guard within 8 blocks holds a shield up and the follower carries no {@code ProjectileWeaponItem}, and then calls
 * {@code navigation.moveTo(..., 0.4)} toward the blocker - which overwrites the retreat path of every lancer (F671-F677:
 * archers reach the refuge, lancers stay 8-24 blocks out). Why a mixin: the goal is a GV inner class with no event, its
 * {@code canUse} reads only GV state, and removing it from {@code goalSelector} would change GV for good; answering "no"
 * from {@code canUse} only while {@link FieldManual#blocksFollowShield} says so is the narrowest cut. Only ever ADDS a
 * "no"; a goal already running ends on its own when its navigation is done. Verified against GV's 1.21.1 source:
 * {@code public static class FollowShieldGuards extends Goal}, field {@code private final Guard taskOwner},
 * {@code public boolean canUse()}. {@code require = 0}: if GV changes it, the piece switches itself off.
 */
// remap = false: as GuardRaiseShieldMixin (Guard Villagers' own class; the name is the Mojang one at runtime)
@Mixin(targets = "tallestegg.guardvillagers.common.entities.Guard$FollowShieldGuards", remap = false)
public abstract class GuardFollowShieldMixin {

    @Shadow(remap = false)
    @Final
    private Guard taskOwner;

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void rallyguard$noFollowDuringRetreat(CallbackInfoReturnable<Boolean> cir) {
        if (FieldManual.blocksFollowShield(taskOwner)) cir.setReturnValue(false);
    }
}
