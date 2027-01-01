package net.hfstack.rallyguard.power;

import com.mojang.authlib.GameProfile;
import net.hfstack.rallyguard.campaign.Kit;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2027-01-01 (David): the special weapons of other mods do in a guard's hand what they do in a player's. Their powers are
 * written for players only, so for a moment a stand-in of the guard's owner takes the guard's place, looks where the guard
 * looks and uses the very same weapon; whatever comes out (a blast, a spear, a storm) is the owner's, and the usual rules
 * about friends and enemies hold. Which weapons: the list in {@code [campaign] weaponArts}, each tried one by one.
 */
public final class Arts {
    private static final class Act {
        ServerLevel level;
        Guard guard;
        LivingEntity target;
        FakePlayer hands;
        ItemStack weapon;
        int age, hold;
    }

    private static final List<Act> ACTS = new ArrayList<>();
    private static final Map<UUID, FakePlayer> HANDS = new HashMap<>();
    private static final Map<UUID, Long> READY = new HashMap<>();
    public static int done;

    /** How long to hold it, how near the enemy must be and how often, or null when it has nothing to show. */
    public record Way(int hold, double near, double far, int rest, String how) {
    }

    @Nullable
    public static Way of(ItemStack s) {
        if (s.isEmpty()) return null;
        String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
        for (String line : RallyConfig.WEAPON_ARTS.get()) {
            String[] p = line.split("\\s+");
            if (p.length < 5 || !p[0].equals(id)) continue;
            try {
                return new Way(Integer.parseInt(p[1]), Double.parseDouble(p[2]), Double.parseDouble(p[3]), Integer.parseInt(p[4]), p.length > 5 ? p[5] : "");
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 10 != 1 || !RallyConfig.on(RallyConfig.ARTS)) return;
        long now = level.getGameTime();
        for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) {
            LivingEntity t = g.getTarget();
            if (t == null || !t.isAlive() || !g.isAlive() || now < READY.getOrDefault(g.getUUID(), 0L)) continue;
            Way w = of(g.getMainHandItem());
            UUID owner = GuardOwnership.getOwner(g);
            if (w == null || owner == null || g.distanceTo(t) < w.near || g.distanceTo(t) > w.far || !g.hasLineOfSight(t) || !Sides.foe(level, owner, t)) continue;
            READY.put(g.getUUID(), now + Math.max(60, w.rest - 20 * Veterancy.rank(g)));
            if (!Sides.friends(level, owner, t.position(), 2.5D).isEmpty() && w.far > 6.0D) continue; // one of ours is in the way
            act(level, g, owner, t, w.hold, w.how);
        }
    }

    public static void act(ServerLevel level, Guard g, UUID owner, LivingEntity t, int hold, String how) {
        if (g.getMainHandItem().isEmpty() || ACTS.stream().anyMatch(a -> a.guard == g)) return;
        FakePlayer hands = HANDS.get(g.getUUID());
        if (hands == null || hands.level() != level) HANDS.put(g.getUUID(), hands = new FakePlayer(level, new GameProfile(owner, "Rally")));
        Act a = new Act();
        a.level = level;
        a.guard = g;
        a.target = t;
        a.hands = hands;
        a.weapon = g.getMainHandItem();
        a.hold = hold;
        hands.getAbilities().instabuild = true; // it asks for no ammunition of its own
        place(a);
        hands.setDeltaMovement(Vec3.ZERO);
        hands.setItemInHand(InteractionHand.MAIN_HAND, a.weapon);
        arm(hands, a.weapon);
        hands.setShiftKeyDown(how.equals("sneak"));
        if (how.equals("dual")) hands.setItemInHand(InteractionHand.OFF_HAND, a.weapon.copy()); // made to be held in both hands
        hands.getCooldowns().removeCooldown(a.weapon.getItem());
        ACTS.add(a);
        done++;
        noFire(a);
        g.swing(InteractionHand.MAIN_HAND);
        try {
            switch (how) {
                case "ground" -> {
                    net.minecraft.core.BlockPos under = t.getOnPos();
                    a.weapon.getItem().useOn(new net.minecraft.world.item.context.UseOnContext(hands, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(under).add(0.0D, 0.5D, 0.0D), net.minecraft.core.Direction.UP, under, false)));
                }
                case "left" -> {
                    for (java.lang.reflect.Method m : a.weapon.getItem().getClass().getMethods()) if (m.getName().equals("onLeftClick") && m.getParameterCount() == 2) {
                        m.invoke(a.weapon.getItem(), a.weapon, hands);
                        break;
                    }
                }
                default -> a.weapon.use(level, hands, InteractionHand.MAIN_HAND);
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            over(a);
            return;
        }
        lend(a);
        if (!hands.isUsingItem()) Kit.later(level.getServer(), 1, () -> over(a));
    }

    private static java.lang.reflect.Field swing;

    /** The stand-in never ticks, so nothing gives it the weapon's own damage nor a rested arm: both are put here. */
    private static void arm(FakePlayer hands, ItemStack weapon) {
        double[] hit = {1.0D};
        weapon.forEachModifier(net.minecraft.world.entity.EquipmentSlot.MAINHAND, (attribute, m) -> {
            if (attribute.is(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) && m.operation() == net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE) hit[0] += m.amount();
        });
        var damage = hands.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        if (damage != null) damage.setBaseValue(hit[0]);
        try {
            if (swing == null) {
                swing = LivingEntity.class.getDeclaredField("attackStrengthTicker");
                swing.setAccessible(true);
            }
            swing.setInt(hands, 200);
        } catch (ReflectiveOperationException | RuntimeException e) {
            // a weapon that asks for a rested arm will not answer
        }
    }

    /** Lasers and fire swords leave flames on the ground: the ones that weren't there before go out by themselves. */
    private static void noFire(Act a) {
        noFire(a.level, a.target.blockPosition(), a.hold);
    }

    public static void noFire(ServerLevel level, net.minecraft.core.BlockPos at, int hold) {
        java.util.Set<net.minecraft.core.BlockPos> before = new java.util.HashSet<>(flames(level, at));
        for (int wait : new int[]{hold + 20, hold + 60, hold + 120}) Kit.later(level.getServer(), wait, () -> {
            for (net.minecraft.core.BlockPos q : flames(level, at)) if (!before.contains(q)) level.removeBlock(q, false);
        });
    }

    private static List<net.minecraft.core.BlockPos> flames(ServerLevel level, net.minecraft.core.BlockPos at) {
        List<net.minecraft.core.BlockPos> out = new ArrayList<>();
        if (!level.isLoaded(at)) return out;
        for (net.minecraft.core.BlockPos q : net.minecraft.core.BlockPos.betweenClosed(at.offset(-9, -3, -9), at.offset(9, 4, 9))) if (level.getBlockState(q).getBlock() instanceof net.minecraft.world.level.block.BaseFireBlock) out.add(q.immutable());
        return out;
    }

    /** Nothing these weapons blow up breaks the ground. */
    @SubscribeEvent
    public void onDetonate(net.neoforged.neoforge.event.level.ExplosionEvent.Detonate event) {
        net.minecraft.world.entity.Entity by = event.getExplosion().getDirectSourceEntity();
        if (event.getExplosion().getIndirectSourceEntity() instanceof FakePlayer p && HANDS.containsValue(p) || by instanceof FakePlayer q && HANDS.containsValue(q)) event.getAffectedBlocks().clear();
    }

    private static void place(Act a) {
        Vec3 from = a.guard.getEyePosition(), to = a.target.getBoundingBox().getCenter().subtract(from);
        a.hands.moveTo(a.guard.getX(), a.guard.getY(), a.guard.getZ(), (float) Math.toDegrees(Math.atan2(-to.x, to.z)), (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
        a.hands.setYHeadRot(a.hands.getYRot());
        a.hands.setOnGround(a.guard.onGround());
        a.hands.setHealth(a.hands.getMaxHealth());
    }

    /** A weapon that throws its bearer forward throws the guard. */
    private static void lend(Act a) {
        Vec3 v = a.hands.getDeltaMovement();
        if (v.lengthSqr() < 0.02D) return;
        a.guard.setDeltaMovement(v.length() > 2.0D ? v.normalize().scale(2.0D) : v);
        a.guard.hurtMarked = true;
        a.hands.setDeltaMovement(Vec3.ZERO);
    }

    private static void over(Act a) {
        if (!ACTS.remove(a)) return;
        if (a.hands.isUsingItem()) a.hands.stopUsingItem();
        a.hands.getInventory().clearContent();
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (!ACTS.isEmpty()) for (Act a : List.copyOf(ACTS)) {
            if (!a.hands.isUsingItem()) continue;
            a.age++;
            if (!a.guard.isAlive() || a.guard.getMainHandItem() != a.weapon || a.age > 120) {
                over(a);
                continue;
            }
            if (a.target.isAlive()) place(a);
            try {
                int left = a.weapon.getUseDuration(a.hands) - a.age;
                if (a.age < a.hold && left > 0) a.weapon.onUseTick(a.level, a.hands, left);
                else if (left > 0) {
                    a.weapon.releaseUsing(a.level, a.hands, left);
                    lend(a);
                    over(a);
                } else {
                    a.weapon.finishUsingItem(a.level, a.hands);
                    over(a);
                }
            } catch (RuntimeException | LinkageError e) {
                over(a);
            }
            lend(a);
        }
    }

    /** The stand-in never hurts the owner's people, nor anyone who isn't an enemy. */
    @SubscribeEvent
    public void onHurt(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof FakePlayer p && HANDS.containsValue(p) && p.level() instanceof ServerLevel level && !Sides.foe(level, p.getUUID(), event.getEntity())) event.setCanceled(true);
        if (event.getEntity() instanceof FakePlayer p && HANDS.containsValue(p)) event.setCanceled(true);
    }

    /** Whoever is hit turns on the guard, not on a pair of hands that is no longer there. */
    @SubscribeEvent
    public void onTarget(LivingChangeTargetEvent event) {
        if (!(event.getNewAboutToBeSetTarget() instanceof FakePlayer p) || !HANDS.containsValue(p)) return;
        LivingEntity to = null;
        for (Map.Entry<UUID, FakePlayer> e : HANDS.entrySet()) if (e.getValue() == p && p.level() instanceof ServerLevel level && level.getEntity(e.getKey()) instanceof Guard g && g.isAlive()) to = g;
        if (to == null || !(event.getEntity() instanceof Mob m) || !m.canAttack(to)) event.setCanceled(true);
        else event.setNewAboutToBeSetTarget(to);
    }

    public static boolean standIn(@Nullable net.minecraft.world.entity.Entity p) {
        return p instanceof FakePlayer f && HANDS.containsValue(f);
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        ACTS.clear();
        HANDS.clear();
        READY.clear();
    }
}
