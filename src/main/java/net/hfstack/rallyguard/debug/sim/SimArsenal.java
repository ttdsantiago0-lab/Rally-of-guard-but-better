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

    /** A blue guard's melee blow landed on a red unit (damage already applied). */
    public static void meleeHit(LivingEntity victim, int tick) {
        SimExtras.count("fx:hits");
        if (PENDING.size() > 4096) return; // never grows without bound
        PENDING.add(new Pending(victim, victim.getRemainingFireTicks() > 0,
                new HashSet<>(victim.getActiveEffectsMap().keySet()), tick));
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
