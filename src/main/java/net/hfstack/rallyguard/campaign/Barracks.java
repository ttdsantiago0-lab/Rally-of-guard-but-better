package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.combat.GuardPack;
import net.hfstack.rallyguard.compat.Claims;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.order.HqRelax;
import net.hfstack.rallyguard.power.Sides;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2027-01-01 (David: "en un HQ debe haber camas, ¿no duermen?"; "¿cómo me entero si alguien ataca mis territorios?").
 * <ul>
 *     <li><b>Sleep</b>: at night, two in three of the guards at ease in their headquarters go to a free bed there and sleep:
 *     they heal, and are a little more their owner's in the morning. The others keep the watch. An enemy near, a blow or an
 *     order wakes them all.</li>
 *     <li><b>The warning</b>: enemies at a headquarters (48 blocks) or on a claimed chunk of somebody online: a line with how
 *     many, whose, where and how far, and a bell only they hear. Once a minute for each place, and again when they double.</li>
 * </ul>
 */
public final class Barracks {
    private static final int SEARCH = 20;
    private static final double TERRITORY = 48.0D;
    /** The bed, where they were posted, and the post beside the bed: another one means somebody gave an order. */
    private record Night(BlockPos bed, BlockPos post, BlockPos side, boolean relaxed) {
    }

    private static final Map<UUID, Night> BEDS = new HashMap<>();
    /** Player and place -> until when it was told, and how many they were. */
    private static final Map<String, long[]> TOLD = new HashMap<>();
    static int slept, warnings;

    // ==== Sleep ====

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        if (!BEDS.isEmpty()) for (UUID id : List.copyOf(BEDS.keySet())) if (level.getEntity(id) instanceof Guard g) lie(level, g, BEDS.get(id));
        if (now % 40 == 21 && RallyConfig.on(RallyConfig.TERRITORY)) watch(level);
        if (now % 40 != 11 || !RallyConfig.on(RallyConfig.BARRACKS) || !Watch.night(level)) return;
        for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) {
            if (BEDS.containsKey(g.getUUID()) || !g.isAlive() || g.isPassenger() || g.getTarget() != null || g.isFollowing() || g.getPersistentData().contains("rallyguard:round")) continue;
            BlockPos hq = home(level, g), bed = hq == null ? null : free(level, hq);
            if (bed == null) continue;
            UUID owner = GuardOwnership.getOwner(g);
            List<Guard> house = GuardStanceHandler.loaded(level.dimension()).stream().filter(x -> x.isAlive() && java.util.Objects.equals(owner, GuardOwnership.getOwner(x)) && x.blockPosition().closerThan(hq, 40.0D)).toList();
            if (house.stream().filter(x -> BEDS.containsKey(x.getUUID())).count() >= house.size() * 2 / 3) continue; // one in three stays up
            boolean relaxed = HqRelax.isRelaxed(g);
            BlockPos post = net.hfstack.rallyguard.order.CommandTargeting.postOf(g), side = net.hfstack.rallyguard.order.GuardPosts.standableNear(level, Vec3.atBottomCenterOf(bed));
            if (relaxed) GuardModes.postRelaxed(g, side);
            else GuardModes.post(g, side);
            BEDS.put(g.getUUID(), new Night(bed, post == null ? g.blockPosition() : post, net.hfstack.rallyguard.order.CommandTargeting.postOf(g), relaxed));
        }
    }

    /** The headquarters where they are at ease or posted, or null. */
    private static BlockPos home(ServerLevel level, Guard g) {
        if (HqRelax.isRelaxed(g)) return HqRelax.hqOf(level, g);
        UUID owner = GuardOwnership.getOwner(g);
        if (owner == null || net.hfstack.rallyguard.veterancy.VeterancyEvents.inFight(g)) return null;
        for (HqRegistry.Hq h : HqRegistry.get(level).ownedBy(owner)) if (h.dimension.equals(Kit.dimension(level)) && h.pos.closerThan(g.blockPosition(), SEARCH)) return h.pos;
        return null;
    }

    private static BlockPos free(ServerLevel level, BlockPos hq) {
        BlockPos best = null;
        for (BlockPos q : BlockPos.betweenClosed(hq.offset(-SEARCH, -6, -SEARCH), hq.offset(SEARCH, 8, SEARCH))) {
            BlockState s = level.getBlockState(q);
            if (!(s.getBlock() instanceof BedBlock) || s.getValue(BedBlock.PART) != BedPart.HEAD || s.getValue(BedBlock.OCCUPIED) || BEDS.values().stream().anyMatch(n -> n.bed.equals(q))) continue;
            if (best == null || q.distSqr(hq) < best.distSqr(hq)) best = q.immutable();
        }
        return best;
    }

    private static void lie(ServerLevel level, Guard g, Night n) {
        BlockPos bed = n.bed;
        boolean ordered = g.isFollowing() || !n.side.equals(net.hfstack.rallyguard.order.CommandTargeting.postOf(g));
        BlockState s = level.getBlockState(bed);
        boolean up = !g.isAlive() || !Watch.night(level) || g.getTarget() != null || ordered || !(s.getBlock() instanceof BedBlock) || g.hurtTime > 0 || g.getPersistentData().contains("rallyguard:round");
        if (!up && level.getGameTime() % 20 == g.getId() % 20) {
            UUID owner = GuardOwnership.getOwner(g);
            up = owner == null || !level.getEntitiesOfClass(LivingEntity.class, g.getBoundingBox().inflate(14.0D), e -> Sides.foe(level, owner, e)).isEmpty();
        }
        if (up) {
            BEDS.remove(g.getUUID());
            if (g.isSleeping()) g.stopSleeping();
            if (!ordered && g.isAlive() && !n.relaxed) GuardModes.postAndMove(g, Vec3.atBottomCenterOf(n.post), 0.9D); // back to where they were put
            return;
        }
        if (g.isSleeping()) {
            g.getNavigation().stop();
            g.setDeltaMovement(Vec3.ZERO);
            if (level.getGameTime() % 60 == g.getId() % 60) g.heal(1.0F);
            return;
        }
        if (g.distanceToSqr(Vec3.atCenterOf(bed)) < 5.0D) {
            g.getNavigation().stop();
            g.startSleeping(bed);
            slept++;
        } else if (level.getGameTime() % 20 == g.getId() % 20) g.getNavigation().moveTo(bed.getX() + 0.5D, bed.getY(), bed.getZ() + 0.5D, 0.8D);
    }

    public static boolean resting(Guard g) {
        return BEDS.containsKey(g.getUUID());
    }

    // ==== The warning ====

    private static void watch(ServerLevel level) {
        for (ServerPlayer p : level.getServer().getPlayerList().getPlayers()) watch(level, p.getUUID(), p);
    }

    static void watch(ServerLevel level, UUID owner, ServerPlayer p) {
        String dim = Kit.dimension(level);
        for (HqRegistry.Hq h : HqRegistry.get(level).ownedBy(owner)) {
            if (!h.dimension.equals(dim) || !level.isPositionEntityTicking(h.pos)) continue;
            List<LivingEntity> foes = people(level, owner, new AABB(h.pos).inflate(TERRITORY, 24.0D, TERRITORY));
            if (!foes.isEmpty()) tell(level, owner, p, h.name, h.pos, foes);
        }
        if (!Claims.installed()) return;
        List<LivingEntity> on = new ArrayList<>();
        for (Guard g : GuardStanceHandler.loaded(level.dimension())) if (g.isAlive() && owner.equals(Claims.of(level, g.blockPosition())) && hostile(level, owner, g)) on.add(g);
        for (ServerPlayer o : level.players()) if (o != p && owner.equals(Claims.of(level, o.blockPosition())) && hostile(level, owner, o)) on.add(o);
        if (!on.isEmpty()) tell(level, owner, p, Kit.text("territory.land").getString(), on.getFirst().blockPosition(), on);
    }

    /** Guards and players at war with them; monsters aren't news. */
    private static boolean hostile(ServerLevel level, UUID owner, LivingEntity e) {
        return (e instanceof Player || e instanceof Guard) && !GuardOwnership.isOwnedBy(e, owner) && (e instanceof Player || GuardOwnership.getOwner(e) != null) && Sides.foe(level, owner, e);
    }

    private static List<LivingEntity> people(ServerLevel level, UUID owner, AABB box) {
        return level.getEntitiesOfClass(LivingEntity.class, box, e -> hostile(level, owner, e));
    }

    private static void tell(ServerLevel level, UUID owner, ServerPlayer p, String place, BlockPos at, List<LivingEntity> foes) {
        long now = level.getServer().overworld().getGameTime();
        long[] last = TOLD.computeIfAbsent(owner + "/" + place + "/" + (at.getX() >> 6) + "/" + (at.getZ() >> 6), k -> new long[]{-9999L, 0L});
        if (now - last[0] < 1200L && foes.size() < last[1] * 2) return;
        last[0] = now;
        last[1] = foes.size();
        warnings++;
        if (p == null) return;
        LivingEntity near = foes.stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(Vec3.atCenterOf(at)))).orElseThrow();
        UUID whose = near instanceof Player ? near.getUUID() : GuardOwnership.getOwner(near);
        Bands.Band b = Bands.byId(level, whose);
        String who = b != null ? b.name : Chronicle.playerName(level.getServer(), whose);
        boolean here = p.serverLevel() == level;
        MutableComponent line = here ? Kit.text("territory.alarm", place, foes.size(), who, Math.round(Kit.flat(p.position(), near.position())), Kit.heading(p.position(), near.position()), near.getBlockX(), near.getBlockZ())
                : Kit.text("territory.alarm_far", place, foes.size(), who, Kit.dimension(level), near.getBlockX(), near.getBlockZ());
        p.sendSystemMessage(line.withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
        p.displayClientMessage(Kit.text("territory.bar", place).withStyle(ChatFormatting.RED), true);
        for (int i = 0; i < 3; i++) Kit.later(level.getServer(), 1 + i * 12, () -> p.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.MASTER, 1.0F, 0.9F));
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        BEDS.clear();
        TOLD.clear();
    }
}
