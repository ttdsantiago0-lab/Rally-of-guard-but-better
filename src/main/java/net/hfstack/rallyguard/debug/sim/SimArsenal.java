package net.hfstack.rallyguard.debug.sim;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * F244 (simulation only, measure only): does a weapon's special effect fire when a blue guard hits with it? On every
 * blue melee hit on a red unit (LivingDamageEvent.Post, i.e. before the weapon's hurtEnemy and the post-attack
 * enchantment effects run) the victim's fire and potion effects are noted; on the next simulation tick they are
 * compared. Counters in the run's extra:
 * <ul>
 *   <li>{@code fx:hits} blue melee hits; {@code fx:hitsLive} those whose victim was still alive at the check
 *       (the denominator for the ones below);</li>
 *   <li>{@code fx:onFire} victim burning on the next tick; {@code fx:onFireNew} burning and not burning before;</li>
 *   <li>{@code fx:effect:<id>} victim gained that potion effect;</li>
 *   <li>{@code fx:frozen} victim gained {@code iceandfire:frozen} (Ice and Fire's frozen state is that mob effect,
 *       added by its FrozenTargetAbility together with slowness and mining fatigue).</li>
 * </ul>
 * Costs nothing outside a simulation: only {@code SimRunner} calls it, and only for simulation units.
 */
public final class SimArsenal {
    private SimArsenal() {
    }

    private record Pending(LivingEntity victim, boolean burning, Set<Holder<MobEffect>> effects, int tick) {
    }

    private static final List<Pending> PENDING = new ArrayList<>();

    public static void begin() {
        PENDING.clear();
    }

    /**
     * F270 (O11 proposed, sim only, tag {@code arsenal:hurtEnemy}; set by SimExtras.begin): Minecraft 1.21.1's
     * {@code Mob#doHurtTarget} applies damage, knockback and {@code EnchantmentHelper.doPostAttackEffects} but never
     * calls {@code Item#hurtEnemy} (only {@code Player#attack} does), so weapon effects that live there (Ice and Fire's
     * {@code ActivePostHitSwordItem}) never fire for a guard. With the tag, after a blue guard's melee blow that did
     * damage and left the victim alive, {@code Item#hurtEnemy(stack, victim, guard)} is called once. Not
     * {@code postHurtEnemy}: in 1.21 that one spends durability (SwordItem) and Guard Villagers already does.
     * <p>
     * F567: the call moved to the game ({@code combat/WeaponOnHit}, key {@code [combat] weaponOnHit}, true). In a sim
     * run the tag {@code arsenal:hurtEnemy} forces it on and skips the exclusion list (the F270-F276 rows mean the same),
     * {@code off:weaponOnHit} forces it off, no tag = the config key and its {@code weaponOnHitExclude} list.
     */
    public static Boolean simForce = null;

    /** A blue guard's melee blow landed on a red unit (damage already applied). */
    public static void meleeHit(LivingEntity victim, int tick) {
        meleeHit(victim, null, tick);
    }

    /** Same, with the guard that struck (F270: {@code arsenal:hurtEnemy}). */
    public static void meleeHit(LivingEntity victim, LivingEntity attacker, int tick) {
        if (net.hfstack.rallyguard.combat.WeaponOnHit.inCall()) return; // F270: damage done by the weapon's own effect is not a new blow
        SimExtras.count("fx:hits");
        // F271: the "before" picture is taken BEFORE hurtEnemy, or the effect it adds counts as already there.
        Pending before = new Pending(victim, victim.getRemainingFireTicks() > 0,
                new HashSet<>(victim.getActiveEffectsMap().keySet()), tick);
        boolean on = simForce != null ? simForce
                : net.hfstack.rallyguard.config.RallyConfig.on(net.hfstack.rallyguard.config.RallyConfig.WEAPON_ON_HIT);
        if (on && attacker != null && victim.isAlive() && victim.getHealth() > 0.0F && !attacker.getMainHandItem().isEmpty()) {
            if (simForce == null && net.hfstack.rallyguard.combat.WeaponOnHit.excluded(attacker.getMainHandItem())) {
                SimExtras.count("fx:hurtEnemyExcluded");
            } else {
                int r = net.hfstack.rallyguard.combat.WeaponOnHit.apply(victim, attacker);
                if (r > 0) SimExtras.count("fx:hurtEnemyCalls");
                else if (r < 0) SimExtras.count("fx:hurtEnemyError"); // the weapon belongs to another mod: never break the run
            }
        }
        if (PENDING.size() > 4096) return; // never grows without bound
        PENDING.add(before);
    }

    /** Once per simulation tick: checks the hits of earlier ticks. */
    public static void tick(int tick) {
        if (PENDING.isEmpty()) return;
        Iterator<Pending> it = PENDING.iterator();
        while (it.hasNext()) {
            Pending p = it.next();
            if (p.tick() >= tick) continue;
            it.remove();
            LivingEntity v = p.victim();
            if (!v.isAlive()) continue;
            SimExtras.count("fx:hitsLive");
            if (v.getRemainingFireTicks() > 0) {
                SimExtras.count("fx:onFire");
                if (!p.burning()) SimExtras.count("fx:onFireNew");
            }
            for (Holder<MobEffect> h : v.getActiveEffectsMap().keySet()) {
                if (p.effects().contains(h)) continue;
                String id = h.unwrapKey().map(k -> k.location().toString()).orElse("unknown");
                SimExtras.count("fx:effect:" + id);
                if ("iceandfire:frozen".equals(id)) SimExtras.count("fx:frozen");
            }
        }
    }
}
