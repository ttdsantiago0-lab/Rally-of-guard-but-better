package net.hfstack.rallyguard.command;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.order.GuardModes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * E2A block 1 - formation slots handed out over several ticks (FEEDBACK_E1 B10: a V of
 * 200 never formed, while Follow worked at once). Muster/Advance used to post and path
 * every guard on the SAME tick: 200 ground snaps and 200 A* searches at once. Now an
 * order records the slots (cheap) and queues the moves here; each server tick hands out
 * {@code command.slotsPerTick} of them (default 12, so 200 guards take under a second).
 * <p>
 * Any other mode change for a queued guard (Follow, Recall, Hold, Retreat...) goes
 * through {@link GuardModes}, which calls {@link #cancel} - an older queued slot can never
 * overwrite a newer order.
 */
public final class SlotQueue {
    private SlotQueue() {
    }

    private record Move(ResourceKey<Level> dimension, Vec3 target, double speed, long readyTick, boolean follow) {
    }

    private static final Map<UUID, Move> PENDING = new LinkedHashMap<>();

    /** F265 (O7, sim only): tag {@code ord:nodelay} - no leadership delay for slots coming from a player instruction. */
    public static boolean simNoDelay;
    /** F469 (O7, sim only): tag {@code ord:delaycap:N} - an instruction's slot waits min(leadership delay, N); -1 = off. */
    public static int simDelayCap = -1;
    /** F469 (O7, sim only): tag {@code ord:stagger:N} - an instruction's slot waits floorMod(uuid hash, N), ignoring the
     *  leader; 0 = off. Both are read in SimExtras and reset at batch end (SimRunner.finishBatch). */
    public static int simStagger = 0;

    /** F265/F469: true when some sim tag changes the delay of an instruction's slot (UnitOrders marks those applies). */
    public static boolean simInstrDelay() {
        return simNoDelay || simDelayCap >= 0 || simStagger > 0;
    }
    /** F265/F268 (O7): a re-queued guard keeps its ready tick and its place; only the target changes. Game default since
     *  F268 (key {@code [command] slotKeepTurn}). In a sim: TRUE = tag {@code ord:keep}, FALSE = tag {@code off:ordKeep},
     *  null = the key. Back to null at batch end (SimRunner.finishBatch). */
    public static Boolean simKeep = null;

    private static boolean keepTurn() {
        Boolean forced = net.hfstack.rallyguard.debug.sim.SimExtras.running() ? simKeep : null;
        if (forced != null) return forced;
        return net.hfstack.rallyguard.config.RallyConfig.on(net.hfstack.rallyguard.config.RallyConfig.SLOT_KEEP_TURN);
    }
    /** F265: true while {@code UnitOrders} applies a directive issued by {@code InstructionRunner} (set and cleared there). */
    public static boolean instrApply;
    /** F571 (sim only): tag {@code off:leaderWait} - an instruction's slot waits the leader's delay (the old behaviour),
     *  whatever the key {@code [orders] leaderWait} says. Read in SimExtras, reset at batch end (SimRunner.finishBatch). */
    public static boolean simLeaderWaitOff;

    /** E3A A1 leadership delay, or 0 under {@code ord:nodelay} for an instruction's slot (F265); F469 cap / stagger;
     *  F571: with no tag, an instruction's slot follows the key {@code [orders] leaderWait} (default stagger 10). */
    private static int delay(Guard guard) {
        if (instrApply) {
            if (simNoDelay) return 0;
            if (simStagger > 0) return Math.floorMod(guard.getUUID().hashCode(), simStagger);
            if (simDelayCap >= 0)
                return Math.min(net.hfstack.rallyguard.force.Leadership.responseDelay(guard), simDelayCap);
            if (!simLeaderWaitOff) {
                String mode = RallyConfig.get(RallyConfig.LEADER_WAIT::get, "stagger");
                if ("none".equals(mode)) return 0;
                if ("stagger".equals(mode)) {
                    int n = Math.max(1, RallyConfig.i(RallyConfig.LEADER_WAIT_STAGGER_TICKS, 10));
                    return Math.floorMod(guard.getUUID().hashCode(), n);
                }
            }
        }
        return net.hfstack.rallyguard.force.Leadership.responseDelay(guard);
    }

    public static void enqueue(Guard guard, Vec3 target, double speed) {
        Move queued = PENDING.get(guard.getUUID());
        if (queued != null && !queued.follow() && keepTurn()) { // F265: LinkedHashMap.put on a present key keeps its place
            PENDING.put(guard.getUUID(), new Move(guard.level().dimension(), target, speed, queued.readyTick(), false));
            return;
        }
        PENDING.remove(guard.getUUID()); // re-queued: goes to the back with its new slot
        // E3A A1: a unit under a weaker leader takes longer to start (bounded, see Leadership).
        long ready = guard.level().getGameTime() + delay(guard);
        PENDING.put(guard.getUUID(), new Move(guard.level().dimension(), target, speed, ready, false));
    }

    /**
     * E3B G1: a slot handed out {@code extraTicks} later than usual - a layout change re-forms a
     * group gradually (front first, ≤ {@code groups.layoutTransitionSeconds}) instead of at once.
     */
    public static void enqueueAfter(Guard guard, Vec3 target, double speed, int extraTicks) {
        PENDING.remove(guard.getUUID());
        long ready = guard.level().getGameTime() + delay(guard) + Math.max(0, extraTicks);
        PENDING.put(guard.getUUID(), new Move(guard.level().dimension(), target, speed, ready, false));
    }

    /** E3A A5: a formation-follow slot - posts the guard without releasing it from the follow group. */
    public static void enqueueFollow(Guard guard, Vec3 target, double speed) {
        // E3B R8 (B12): a re-slot that moves this guard's slot less than 1.5 blocks changes nothing - it keeps its
        // place in the queue (re-queuing everyone to the back starved big groups) or its current post.
        Move queued = PENDING.get(guard.getUUID());
        if (queued != null && queued.follow() && queued.target().distanceToSqr(target) < 2.25D) return;
        net.minecraft.core.BlockPos post = net.hfstack.rallyguard.order.CommandTargeting.postOf(guard);
        if (queued == null && post != null && Vec3.atBottomCenterOf(post).distanceToSqr(target) < 2.25D) return;
        PENDING.remove(guard.getUUID());
        long ready = guard.level().getGameTime() + delay(guard) / 2;
        PENDING.put(guard.getUUID(), new Move(guard.level().dimension(), target, speed, ready, true));
    }

    public static void cancel(UUID guardId) {
        PENDING.remove(guardId);
    }

    public static boolean isQueued(UUID guardId) {
        return PENDING.containsKey(guardId);
    }

    /** Called every tick per level: hands out the next batch of slots in this dimension. */
    public static void drain(ServerLevel level) {
        if (PENDING.isEmpty()) return;
        int budget = RallyConfig.i(RallyConfig.SLOTS_PER_TICK, 12);
        List<Guard> guards = new ArrayList<>(budget);
        List<Move> moves = new ArrayList<>(budget);
        Iterator<Map.Entry<UUID, Move>> it = PENDING.entrySet().iterator();
        while (it.hasNext() && guards.size() < budget) {
            Map.Entry<UUID, Move> e = it.next();
            if (!e.getValue().dimension().equals(level.dimension())) continue;
            if (e.getValue().readyTick() > level.getGameTime()) continue; // still "getting the order"
            it.remove();
            Entity entity = level.getEntity(e.getKey());
            if (entity instanceof Guard guard && guard.isAlive()) {
                guards.add(guard);
                moves.add(e.getValue());
            }
        }
        for (int i = 0; i < guards.size(); i++) {
            Guard guard = guards.get(i);
            Move move = moves.get(i);
            if (move.follow()) {
                net.hfstack.rallyguard.event.SafeTick.run(guard, () -> GuardModes.postForFollow(guard, move.target(), move.speed()));
            } else {
                net.hfstack.rallyguard.event.SafeTick.run(guard, () -> GuardModes.postAndMove(guard, move.target(), move.speed()));
            }
        }
    }

    public static void clearAll() {
        PENDING.clear();
    }
}
