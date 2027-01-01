package net.hfstack.rallyguard.combat;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.debug.SimProbe;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * E1-G glue:
 * <ul>
 *     <li>gives every Guard a {@link RangedFireGoal} (priority 2) when it joins a level;</li>
 *     <li><b>finite arrows for Guard Villagers' own fire too</b>: GV's bow and crossbow
 *     goals create arrows out of nothing (a mob's {@code getProjectile} is a fresh arrow
 *     stack). Any arrow an owned guard puts in the world that Rally didn't fire is paid
 *     here from the guard's ammo ({@link Ammo}); with none, the arrow is cancelled.
 *     Push-based (one event per arrow), nothing scanned.</li>
 *     <li>the per-squad volley budget.</li>
 * </ul>
 */
public final class RangedFire {

    private static boolean spawningRallyArrow;

    /** squad key -> {second, arrows this second} */
    private static final Map<String, long[]> BUDGET = new HashMap<>();

    static void spawnRallyArrow(ServerLevel level, AbstractArrow arrow) {
        spawningRallyArrow = true;
        try {
            level.addFreshEntity(arrow);
        } finally {
            spawningRallyArrow = false;
        }
    }

    /** F480 (sim only, tag {@code volley:gameTime}): count the volley budget per GAME second
     *  ({@code level.getGameTime() / 20}) instead of per wall-clock second. Set per run by SimExtras.begin, cleared at
     *  the end of the run; false = today's code unchanged. */
    public static boolean simVolleyGameTime = false;

    /** F480: called by SimExtras when the per-run flag changes (old seconds of the other clock must not leak). */
    public static void setSimVolleyGameTime(boolean on) {
        simVolleyGameTime = on;
        BUDGET.clear();
    }

    /** F559 (sim only, tag {@code volley:cap:N}): high arrows per squad per second; -1 = the config key (today's code). */
    public static int simVolleyCap = -1;

    /** F559: called by SimExtras per run (and -1 at the end); clears the budget so no count leaks between caps. */
    public static void setSimVolleyCap(int cap) {
        simVolleyCap = cap;
        BUDGET.clear();
    }

    /** F561 (sim only, tag {@code volley:perOwner}): count the volley budget per OWNER (one side of the sim) instead of
     *  per owner + squad; sim guards have no squad, so the squad key is the guard's own UUID. false = today's code. */
    public static boolean simVolleyPerOwner = false;

    /** F561: called by SimExtras per run (and false at the end); clears the budget so no count leaks between keys. */
    public static void setSimVolleyPerOwner(boolean on) {
        simVolleyPerOwner = on;
        BUDGET.clear();
    }

    static boolean tryVolley(ServerLevel level, UUID owner, String squadKey) {
        long second = simVolleyGameTime ? level.getGameTime() / 20L : System.currentTimeMillis() / 1000L;
        String key = simVolleyPerOwner && owner != null ? owner.toString() : owner + "/" + squadKey; // F561
        long[] b = BUDGET.computeIfAbsent(key, k -> new long[]{second, 0});
        if (b[0] != second) {
            b[0] = second;
            b[1] = 0;
        }
        int cap = simVolleyCap >= 0 ? simVolleyCap : RallyConfig.i(RallyConfig.VOLLEY_ARROWS_PER_SQUAD_PER_SECOND, 10);
        if (b[1] >= cap) return false;
        b[1]++;
        return true;
    }

    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (event.getEntity() instanceof Guard guard) {
            boolean present = guard.goalSelector.getAvailableGoals().stream()
                    .anyMatch(w -> w.getGoal() instanceof RangedFireGoal);
            if (!present) guard.goalSelector.addGoal(2, new RangedFireGoal(guard));
            return;
        }
        if (spawningRallyArrow || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof AbstractArrow arrow)) return;
        if (arrow.getPersistentData().hasUUID("rallyguard:bolt")) return; // a ballista's, paid for from the barrel: not the gunner's own
        if (!(arrow.getOwner() instanceof Guard shooter) || !GuardOwnership.hasOwner(shooter)) return;
        if (!RallyConfig.on(RallyConfig.FINITE_ARROWS)) return;
        if (Ammo.consume(shooter, Ammo.ARROWS, 1) == 0) {
            event.setCanceled(true); // no arrows: no shot
        } else {
            arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
            SimProbe.shot(shooter);
        }
    }

    /** E1-F: hits for the simulation (only counted while one runs). */
    @SubscribeEvent
    public void onImpact(ProjectileImpactEvent event) {
        if (!SimProbe.isActive()) return;
        if (event.getRayTraceResult() instanceof EntityHitResult hit) {
            SimProbe.hit(event.getProjectile().getOwner(), hit.getEntity());
        }
    }

    public static void clearAll() {
        BUDGET.clear();
    }
}
