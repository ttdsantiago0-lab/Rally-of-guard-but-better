package net.hfstack.rallyguard.compat;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.slf4j.Logger;
import tallestegg.guardvillagers.common.entities.Guard;

import java.lang.reflect.Constructor;

/**
 * Phase 3H "weapon-aware guards" (user review: "¿qué tiene el guardia en la mano? ...si
 * tiene una pistola, que la use muy bien... revisa la manera en que los mobs de Scorched
 * Guns usan sus armas"). Role = equipment, never a new button (docs/ARQUITECTURA.md §4.2).
 * <p>
 * Bows and crossbows already work: Guard Villagers' own goals use them. A Scorched Guns
 * gun does not - Guard Villagers' melee goal takes over and the guard clubs people with
 * it. Scorched Guns ships the exact AI its own gunner mobs (and flare-summoned raiders)
 * use: {@code top.ribs.scguns.entity.ai.GunAttackGoal<T extends PathfinderMob>(T shooter,
 * int aiDifficulty)} - read from its real NeoForge 1.21.1 source
 * ({@code sadeast69/ScorchedGunsNeoforge}, mod id {@code scguns}): flags MOVE + LOOK,
 * {@code canUse()} = a live target AND a {@code GunItem} in the main hand, handles aim,
 * bursts, reload and range itself. It refills the mob's magazine for free on reload;
 * since Phase 3H.1 Rally charges every reload against real ammo ({@link GunAmmo}).
 * <p>
 * So Rally just adds that goal to every Guard, at priority 2 - above Guard Villagers'
 * melee/bow/crossbow goals (priority 3) - by reflection, only when Scorched Guns is
 * loaded. With no gun in hand it never starts, so nothing else changes. Everything Rally
 * already controls still applies because it all works through the guard's TARGET (hold
 * fire, post leash, stances, designated target, defend, kamikaze). Mob.goalSelector is
 * public on NeoForge (its access transformer), which is how Guard Villagers' own
 * {@code ModCompat.UseMusketGoal} is added too.
 * <p>
 * Fail-soft: if the class or constructor is missing (another Scorched Guns version),
 * this logs once and does nothing.
 */
public final class ScorchedGunsCompat {

    public static final String MOD_ID = "scguns";
    private static final String GOAL_CLASS = "top.ribs.scguns.entity.ai.GunAttackGoal";
    private static final String GUN_ITEM_CLASS = "top.ribs.scguns.item.GunItem";
    /** Scorched Guns' own scale: spread = max(0.02, 0.35 - 0.08 x difficulty). 4 is its
     *  near-best aim - trained soldiers, not bandits. */
    private static final int AI_DIFFICULTY = 4;
    private static final int PRIORITY = 2;

    private static final Logger LOGGER = LogUtils.getLogger();

    private final Constructor<?> goalConstructor;
    private final Class<?> goalClass;

    private static Class<?> gunItemClass;
    /** F338: Scorched Guns' raw GunAttackGoal class (null when the mod isn't usable), for the sim telemetry. */
    private static Class<?> rawGoalClass;

    private ScorchedGunsCompat(Class<?> goalClass, Constructor<?> goalConstructor) {
        this.goalClass = goalClass;
        this.goalConstructor = goalConstructor;
        rawGoalClass = goalClass;
    }

    /** Returns the listener to register, or null when Scorched Guns isn't usable. */
    public static ScorchedGunsCompat createIfLoaded() {
        if (!ModList.get().isLoaded(MOD_ID)) return null;
        try {
            Class<?> goal = Class.forName(GOAL_CLASS);
            Constructor<?> ctor = goal.getConstructor(PathfinderMob.class, int.class);
            try {
                gunItemClass = Class.forName(GUN_ITEM_CLASS);
            } catch (ClassNotFoundException ignored) {
                gunItemClass = null; // only used for the mounted stand-off distance
            }
            LOGGER.info("[rallyguard] Scorched Guns found: guards holding a gun will use it");
            return new ScorchedGunsCompat(goal, ctor);
        } catch (ReflectiveOperationException | LinkageError e) {
            LOGGER.warn("[rallyguard] Scorched Guns is loaded but its GunAttackGoal wasn't found; "
                    + "guards won't use guns ({})", e.toString());
            return null;
        }
    }

    /** True for a Scorched Guns gun (false when the mod isn't there). */
    public static boolean isGun(ItemStack stack) {
        return gunItemClass != null && gunItemClass.isInstance(stack.getItem());
    }

    /**
     * 2026-11-11 (David: yes): Scorched Guns arms every new guard with a random gun on its first join (its flag
     * {@code scguns:GunnerChecked} marks the ones it already looked at). Rally marks them first, so a guard keeps the kit
     * Guard Villagers and the player give it. Config {@code protectGuardKitsFromGuns}.
     */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST)
    public void onJoinProtectKit(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Guard guard)) return;
        if (!net.hfstack.rallyguard.config.RallyConfig.on(net.hfstack.rallyguard.config.RallyConfig.PROTECT_GUARD_KITS)) return;
        if (guard.getPersistentData().contains("rallyguard:simGuardGuns")) return; // simulation: measuring Scorched Guns arming guards
        if (!guard.getPersistentData().contains("scguns:GunnerChecked")) guard.getPersistentData().putBoolean("scguns:GunnerChecked", true);
    }

    /**
     * F326 (2026-12-02, SIMULATION ONLY, tag {@code gun:butt}; set by SimExtras.begin, cleared by SimRunner.finishBatch):
     * Rally's own butt stroke. F324 found Scorched Guns' melee (key V) only runs through a ServerPlayer, but every gun
     * carries {@code Gun$General.getMeleeDamage()/getMeleeReach()} (javap on ScorchedGuns-1.5.jar:
     * {@code GunItem.getModifiedGun(ItemStack)} -> {@code Gun.getGeneral()}). Never on outside the simulation.
     */
    public static boolean simButt;
    private static final int BUTT_COOLDOWN = 20;
    private static final double BUTT_DEFAULT_REACH = 2.5D;
    private static java.lang.reflect.Method mGetModifiedGun, mGetGeneral, mMeleeDamage, mMeleeReach;
    private static boolean buttBroken;

    /** float[]{damage, reach} of the gun in hand, or null (not a gun / reflection failed: logged once, never retried). */
    private static float[] meleeStats(ItemStack stack) {
        if (buttBroken || !isGun(stack)) return null;
        try {
            if (mGetModifiedGun == null) {
                mGetModifiedGun = gunItemClass.getMethod("getModifiedGun", ItemStack.class);
                Class<?> gun = Class.forName("top.ribs.scguns.common.Gun");
                mGetGeneral = gun.getMethod("getGeneral");
                Class<?> general = Class.forName("top.ribs.scguns.common.Gun$General");
                mMeleeDamage = general.getMethod("getMeleeDamage");
                mMeleeReach = general.getMethod("getMeleeReach");
            }
            Object general = mGetGeneral.invoke(mGetModifiedGun.invoke(stack.getItem(), stack));
            return new float[]{(Float) mMeleeDamage.invoke(general), (Float) mMeleeReach.invoke(general)};
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            buttBroken = true;
            LOGGER.warn("[rallyguard] gun:butt could not read the gun's melee stats ({})", e.toString());
            return null;
        }
    }

    /**
     * One butt stroke if an owned guard holding a gun has a live target within the gun's melee reach (2.5 when it has
     * none), is off its 20-tick cooldown and the target is not in i-frames. Uses the current target only (never changes
     * it, so the combat gate is untouched). True = it struck (the gun goal skips this tick).
     */
    static boolean tryButt(Guard guard, GunAmmo.Rationed goal) {
        if (!strike(guard, goal.lastButt)) return false;
        goal.lastButt = guard.level().getGameTime();
        return true;
    }

    /** F344: the stroke itself; the caller owns the cooldown clock ({@code lastButt}) and sets it when this is true. */
    private static boolean strike(Guard guard, long lastButt) {
        // F328 (sim only, telemetry): one counter per early exit, so the runs say WHICH check stops every stroke
        net.hfstack.rallyguard.debug.SimProbe.count(guard, "butt:calls");
        if (guard.getOwnerId() == null) return buttExit(guard, "butt:noOwner");
        net.minecraft.world.entity.LivingEntity target = guard.getTarget();
        if (target == null || !target.isAlive()) return buttExit(guard, "butt:noTarget");
        if (target.hurtTime > 0) return buttExit(guard, "butt:hurt");
        long now = guard.level().getGameTime();
        if (now - lastButt < BUTT_COOLDOWN) return buttExit(guard, "butt:cool");
        float[] stats = meleeStats(guard.getMainHandItem());
        if (stats == null || stats[0] <= 0) return buttExit(guard, "butt:stats");
        double reach = stats[1] > 0 ? stats[1] : BUTT_DEFAULT_REACH;
        if (guard.distanceTo(target) > reach) return buttExit(guard, "butt:far");
        guard.getLookControl().setLookAt(target, 30.0F, 30.0F);
        guard.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        float before = target.getHealth();
        target.hurt(guard.damageSources().mobAttack(guard), stats[0]);
        float dealt = Math.max(0.0F, before - target.getHealth());
        net.hfstack.rallyguard.debug.SimProbe.count(guard, "act:gunButt");
        if (net.hfstack.rallyguard.debug.sim.SimExtras.running()) {
            double cur = net.hfstack.rallyguard.debug.sim.SimExtras.get("gunButtDmg");
            net.hfstack.rallyguard.debug.sim.SimExtras.put("gunButtDmg", Math.round((Math.max(0.0D, cur) + dealt) * 10) / 10.0D);
            net.hfstack.rallyguard.debug.sim.SimExtras.put("gunButtMeleeDmg", stats[0]); // the meleeDamage read from the gun
        }
        return true;
    }

    private static boolean buttExit(Guard guard, String key) {
        net.hfstack.rallyguard.debug.SimProbe.count(guard, key);
        return false;
    }

    /** F328 (sim only): the guard's live target is within the default butt reach (2.5 blocks). */
    static boolean buttNear(Guard guard) {
        net.minecraft.world.entity.LivingEntity target = guard.getTarget();
        return target != null && target.isAlive() && guard.distanceTo(target) <= BUTT_DEFAULT_REACH;
    }

    /**
     * F344 (2026-12-03): the butt stroke as a separate piece, next to Scorched Guns' raw GunAttackGoal, which is
     * neither removed nor wrapped. {@link ButtGoal} has NO flags, so it never blocks (nor is blocked by) the gun goal;
     * it owns its own cooldown. The gun:own / gun:butt path is untouched.
     * <p>
     * F569 (2026-12-18, David approved "culatazo con Scorched Guns" in issue #5): in play it follows the key
     * {@code [combat] gunButt} (true); {@link #strike} only ever strikes for a guard with an owner. In a simulation
     * {@code gun:buttRaw} forces it on, {@code off:gunButt} forces it off, no tag = the key (set by SimExtras.begin,
     * reset to null by SimRunner.finishBatch). Without Scorched Guns this class is never registered: nothing happens.
     */
    public static Boolean simButtRaw;

    /** F569: whether the flagless butt stroke is on (sim force first, else the config key). */
    static boolean buttRawOn() {
        Boolean force = simButtRaw;
        if (force != null) return force;
        return net.hfstack.rallyguard.config.RallyConfig.on(net.hfstack.rallyguard.config.RallyConfig.GUN_BUTT);
    }

    /** F344: flagless goal - while a gunner's target is within butt reach, try one stroke every tick. */
    static final class ButtGoal extends Goal {
        private final Guard guard;
        private long lastButt = Long.MIN_VALUE / 2;

        ButtGoal(Guard guard) {
            this.guard = guard; // no setFlags: an empty flag set locks nothing in the GoalSelector
        }

        private boolean active() {
            return isGun(guard.getMainHandItem()) && buttNear(guard) && buttRawOn();
        }

        @Override
        public boolean canUse() {
            return active();
        }

        @Override
        public boolean canContinueToUse() {
            return active();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (strike(guard, lastButt)) lastButt = guard.level().getGameTime();
        }
    }

    /** F344/F569: adds the flagless butt goal once (it checks gun, reach and the switch itself, every tick). */
    private static void ensureButtGoal(Guard guard) {
        try {
            boolean present = guard.goalSelector.getAvailableGoals().stream()
                    .anyMatch(wrapped -> wrapped.getGoal() instanceof ButtGoal);
            if (!present) guard.goalSelector.addGoal(0, new ButtGoal(guard));
        } catch (RuntimeException | LinkageError e) {
            LOGGER.warn("[rallyguard] gunButt could not add the butt goal ({})", e.toString());
        }
    }

    /** A guard hit by a bullet: the adaptive stand-off moves it further out (FieldManual). */
    @SubscribeEvent
    public void onBulletHit(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        if (!(event.getEntity() instanceof Guard guard) || guard.level().isClientSide()) return;
        var direct = event.getSource().getDirectEntity();
        boolean bullet = event.getSource().getMsgId().startsWith("scguns") || (direct != null
                && MOD_ID.equals(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(direct.getType()).getNamespace()));
        if (bullet) net.hfstack.rallyguard.combat.FieldManual.bulletHit(guard);
    }

    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Guard guard)) return;
        ensureRationed(guard);
        ensureButtGoal(guard); // F344 / F569 ([combat] gunButt)
    }

    /** Gives the guard Rally's rationed gun goal (priority 2) if it doesn't have it yet. */
    private void ensureRationed(Guard guard) {
        try {
            boolean present = guard.goalSelector.getAvailableGoals().stream()
                    .anyMatch(wrapped -> wrapped.getGoal() instanceof GunAmmo.Rationed);
            if (!present) {
                // Phase 3H.1: wrapped so ammo is finite (see GunAmmo).
                // E3A A8: weapon mastery tightens a gunner's aim (one aiDifficulty step at full mastery).
                int difficulty = AI_DIFFICULTY + net.hfstack.rallyguard.combat.MasteryEffects.gunDifficultyBonus(guard);
                Goal gunGoal = (Goal) goalConstructor.newInstance(guard, difficulty);
                guard.goalSelector.addGoal(PRIORITY, new GunAmmo.Rationed(guard, gunGoal));
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            LOGGER.warn("[rallyguard] Could not give guard {} the Scorched Guns gun goal ({})",
                    guard.getUUID(), e.toString());
        }
    }

    /**
     * F338 (2026-12-03, SIMULATION ONLY, tag {@code gun:own}; set by SimExtras.begin, cleared by SimRunner.finishBatch).
     * Scorched Guns' {@code GunnerMobSpawner.onLivingEquipmentChange} gives every PathfinderMob that gets a gun in the
     * main hand its own raw GunAttackGoal at PRIORITY 1 ({@code hasGunAttackGoal} only checks
     * {@code instanceof GunAttackGoal}, so it never sees Rally's wrapper); with the same MOVE + LOOK flags it blocks
     * Rally's rationed goal at priority 2. With the switch on, this listener runs after Scorched Guns' (LOWEST) and
     * removes that raw goal from guards, so Rally's goal (finite ammo, aim 4 + mastery, butt stroke) is the one that
     * runs. Never on outside the simulation: without the tag nothing changes.
     */
    public static boolean simOwnGoal;

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public void onEquipmentChange(net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent event) {
        if (event.getSlot() == net.minecraft.world.entity.EquipmentSlot.MAINHAND && isGun(event.getTo())
                && event.getEntity() instanceof Guard bg && !bg.level().isClientSide()) {
            ensureButtGoal(bg); // F344 / F569: never touches the raw gun goal
        }
        if (!simOwnGoal || event.getSlot() != net.minecraft.world.entity.EquipmentSlot.MAINHAND) return;
        if (!(event.getEntity() instanceof Guard guard) || guard.level().isClientSide()) return;
        try {
            java.util.List<Goal> raw = new java.util.ArrayList<>();
            for (net.minecraft.world.entity.ai.goal.WrappedGoal wrapped : guard.goalSelector.getAvailableGoals()) {
                if (goalClass.isInstance(wrapped.getGoal())) raw.add(wrapped.getGoal()); // never Rationed: not that class
            }
            for (Goal g : raw) guard.goalSelector.removeGoal(g);
        } catch (RuntimeException | LinkageError e) {
            LOGGER.warn("[rallyguard] gun:own could not remove the raw gun goal ({})", e.toString());
        }
        ensureRationed(guard);
    }

    /** F338 (sim telemetry): true = the guard has Scorched Guns' raw GunAttackGoal (outside Rally's wrapper). */
    public static boolean hasRawGoal(Guard guard) {
        if (rawGoalClass == null) return false;
        return guard.goalSelector.getAvailableGoals().stream().anyMatch(w -> rawGoalClass.isInstance(w.getGoal()));
    }

    /** F338 (sim telemetry): true = the guard has Rally's rationed gun goal. */
    public static boolean hasRationed(Guard guard) {
        return guard.goalSelector.getAvailableGoals().stream().anyMatch(w -> w.getGoal() instanceof GunAmmo.Rationed);
    }
}
