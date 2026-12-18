package net.hfstack.rallyguard.combat;

import net.hfstack.rallyguard.config.RallyConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.List;

/**
 * F567 (O11; David approved it for the game in issue #5, 2026-12-14): Minecraft 1.21.1's {@code Mob#doHurtTarget}
 * applies damage, knockback and {@code EnchantmentHelper.doPostAttackEffects} but never calls {@code Item#hurtEnemy}
 * (only {@code Player#attack} does), so weapon effects that live there (Ice and Fire's ice, fire and silver swords)
 * never fire for a guard. After an owned guard's melee blow that did damage and left the victim alive, this calls
 * {@code stack.getItem().hurtEnemy(stack, victim, guard)} once. Not {@code postHurtEnemy}: in 1.21 that one spends
 * durability (SwordItem) and Guard Villagers already does. Key {@code [combat] weaponOnHit} (true), exclusions
 * {@code [combat] weaponOnHitExclude} (the lightning sword by default: F276). Measured first in the simulation as
 * {@code arsenal:hurtEnemy} (F270/F271/F276); inside a simulation {@code debug/sim/SimArsenal} makes this same call at
 * its own hit hook (its "before" picture must come first), so the event handler here stands aside for simulation units.
 */
public final class WeaponOnHit {
    /** True while a weapon's own effect runs: damage it deals is not a new blow (no re-entry). */
    private static boolean inCall = false;

    public static boolean inCall() {
        return inCall;
    }

    /** True if the config lists this item as never running its on-hit effect for a guard. */
    public static boolean excluded(ItemStack stack) {
        List<? extends String> ids = RallyConfig.get(RallyConfig.WEAPON_ON_HIT_EXCLUDE::get, List.of());
        if (ids.isEmpty()) return false;
        return ids.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }

    /**
     * Runs the attacker's main-hand weapon's {@code hurtEnemy} on the victim once (no key or exclusion check here).
     * Returns 1 if it ran, 0 if there was nothing to run (empty hand, dead victim, re-entry), -1 if the other mod's
     * code threw (caught: an outside weapon never breaks the tick).
     */
    public static int apply(LivingEntity victim, LivingEntity attacker) {
        if (inCall || victim == null || attacker == null) return 0;
        if (!victim.isAlive() || victim.getHealth() <= 0.0F) return 0;
        ItemStack stack = attacker.getMainHandItem();
        if (stack.isEmpty()) return 0;
        inCall = true;
        try {
            stack.getItem().hurtEnemy(stack, victim, attacker);
            return 1;
        } catch (RuntimeException e) {
            return -1;
        } finally {
            inCall = false;
        }
    }

    /** In play: an owned guard's own melee blow (not a projectile, not the weapon's own effect) that did damage. */
    @SubscribeEvent
    public void onHit(LivingDamageEvent.Post event) {
        if (inCall) return;
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel)) return;
        if (event.getNewDamage() <= 0.0F) return;
        if (!event.getSource().is(DamageTypes.MOB_ATTACK)) return;
        if (!(event.getSource().getEntity() instanceof Guard guard) || event.getSource().getDirectEntity() != guard) return;
        if (net.hfstack.rallyguard.debug.SimProbe.isSimEntity(guard)) return; // sim units: SimArsenal makes the call
        if (!net.hfstack.rallyguard.contract.GuardOwnership.hasOwner(guard)) return;
        if (!RallyConfig.on(RallyConfig.WEAPON_ON_HIT)) return;
        if (excluded(guard.getMainHandItem())) return;
        apply(victim, guard);
    }
}
