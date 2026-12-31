package net.hfstack.rallyguard.friends;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 2026-12-30 (backlog 2026-10-06, "botón de auxilio -> señal de redstone"): when a monster, another player or another
 * player's guard hurts an owner's guard (or any villager) within {@link #RADIUS} blocks of a headquarters, the alarm runs
 * for {@link #TICKS}: bells within 8 blocks ring and every lightning rod within {@link #ROD} blocks of the banner is
 * powered (vanilla {@code LightningRodBlock#onLightningStrike}, 8 ticks, renewed), so players wire whatever they like to
 * a rod. The owner is told once per alarm. Event-driven: no scan while nobody is hurt.
 */
public final class HqAlarm {
    static final double RADIUS = 32.0D;
    private static final int ROD = 4;
    private static final int TICKS = 200;
    private static final int QUIET = 1200; // one chat line per minute at most

    private static final Map<UUID, Long> UNTIL = new HashMap<>();
    private static final Map<UUID, Long> TOLD = new HashMap<>();

    @SubscribeEvent
    public void onDamage(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel level) || !RallyConfig.on(RallyConfig.HQ_ALARM)
                || net.hfstack.rallyguard.debug.sim.SimExtras.running()) return;
        Entity by = event.getSource().getEntity();
        if (by == null || Duels.inDuel(victim)) return;
        UUID side = GuardOwnership.getOwner(victim);
        if (side == null && (!(victim instanceof AbstractVillager) || net.hfstack.rallyguard.compat.McaMobCompat.standIn(victim))) return;
        HqRegistry.Hq hq = nearest(level, victim.blockPosition(), side);
        if (hq == null || !hostile(by, hq.owner)) return;
        long now = level.getGameTime();
        UNTIL.put(hq.id, now + TICKS);
        ServerPlayer owner = level.getServer().getPlayerList().getPlayer(hq.owner);
        if (owner != null && now - TOLD.getOrDefault(hq.id, -(long) QUIET) >= QUIET) {
            TOLD.put(hq.id, now);
            owner.sendSystemMessage(Component.translatable("rallyguard.alarm.hq", hq.name, by.getDisplayName()).withStyle(ChatFormatting.RED));
        }
    }

    /** A monster, a player other than the owner (and not an ally), or a guard of another, non-allied owner. */
    private static boolean hostile(Entity by, UUID owner) {
        if (by instanceof Player p) return !p.getUUID().equals(owner) && !WarRegistry.allied(by.level(), owner, p.getUUID());
        if (by instanceof Guard g) {
            UUID theirs = GuardOwnership.getOwner(g);
            return theirs != null && !theirs.equals(owner) && !WarRegistry.allied(by.level(), owner, theirs);
        }
        return by instanceof Enemy;
    }

    private static HqRegistry.Hq nearest(ServerLevel level, BlockPos at, @javax.annotation.Nullable UUID owner) {
        String dim = level.dimension().location().toString();
        HqRegistry.Hq best = null;
        double bestD = RADIUS * RADIUS;
        for (HqRegistry.Hq hq : HqRegistry.get(level).all()) {
            if (!hq.dimension.equals(dim) || (owner != null && !hq.owner.equals(owner))) continue;
            double d = hq.pos.distSqr(at);
            if (d <= bestD) {
                bestD = d;
                best = hq;
            }
        }
        return best;
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (UNTIL.isEmpty() || !(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 6 != 0) return;
        String dim = level.dimension().location().toString();
        UNTIL.entrySet().removeIf(e -> {
            HqRegistry.Hq hq = HqRegistry.get(level).byId(e.getKey());
            if (hq == null) return true;
            if (!hq.dimension.equals(dim)) return false;
            if (level.getGameTime() > e.getValue()) return true;
            if (level.isLoaded(hq.pos)) sound(level, hq.pos);
            return false;
        });
    }

    /** Powers the rods; rings the bells once every 2 s. Returns how many rods it powered. */
    static int sound(ServerLevel level, BlockPos at) {
        int rods = 0;
        boolean ring = level.getGameTime() % 42 < 6;
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-8, -4, -8), at.offset(8, 4, 8))) {
            BlockState s = level.getBlockState(p);
            if (s.getBlock() instanceof LightningRodBlock rod && p.distManhattan(at) <= ROD * 2 && p.closerThan(at, ROD + 0.5D)) {
                rod.onLightningStrike(s, level, p.immutable());
                rods++;
            } else if (ring && s.getBlock() instanceof BellBlock bell) {
                bell.attemptToRing(level, p.immutable(), Direction.NORTH);
            }
        }
        return rods;
    }

    public static java.util.List<String> selfTest(ServerLevel level, BlockPos at) {
        java.util.List<String> out = new java.util.ArrayList<>();
        BlockPos rod = at.offset(2, 0, 0);
        level.setBlockAndUpdate(rod, net.minecraft.world.level.block.Blocks.LIGHTNING_ROD.defaultBlockState());
        int n = sound(level, at);
        boolean powered = level.getBlockState(rod).getValue(LightningRodBlock.POWERED);
        out.add((n == 1 && powered ? "PASS " : "FAIL ") + "la alarma da corriente al pararrayos (" + n + ", " + powered + ")");
        level.removeBlock(rod, false);
        return out;
    }
}
