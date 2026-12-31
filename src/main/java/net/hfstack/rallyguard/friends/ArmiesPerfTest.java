package net.hfstack.rallyguard.friends;

import com.mojang.logging.LogUtils;
import net.hfstack.rallyguard.contract.Stance;
import net.hfstack.rallyguard.contract.StanceRegistry;
import net.hfstack.rallyguard.debug.Perf;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Development only ({@code -Drally.armiesPerf=N}, {@code -Drally.armies=2..4}): what four armies of N guards cost a dedicated server - the empty world,
 * all of them standing, and all four at war with each other. Prints the server's milliseconds per tick and Rally's share.
 */
public final class ArmiesPerfTest {
    private static final Logger LOG = LogUtils.getLogger();
    private static final int EACH = Integer.getInteger("rally.armiesPerf", 0);
    private static final int ARMIES = Integer.getInteger("rally.armies", 4);
    private static final int Y = 200;
    private final UUID[] owners = {new UUID(55L, 1L), new UUID(55L, 2L), new UUID(55L, 3L), new UUID(55L, 4L)};
    private final List<Guard> all = new ArrayList<>();
    private long[] from;
    private int tick;

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (EACH <= 0) return;
        ServerLevel level = event.getServer().overworld();
        tick++;
        if (tick == 1) for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) level.setChunkForced(x, z, true);
        if (tick == 40) {
            level.setDayTime(1000L);
            for (int x = -60; x <= 60; x++) for (int z = -60; z <= 60; z++) level.setBlock(new BlockPos(x, Y - 1, z), Blocks.STONE.defaultBlockState(), 2);
        }
        if (tick == 400) start();
        if (tick == 800) {
            report("mundo vacio");
            for (int k = 0; k < ARMIES; k++) for (int i = 0; i < EACH; i++) {
                int across = (i % 10) * 2 - 9, deep = 11 + (i / 10) * 2;
                BlockPos p = switch (k) {
                    case 0 -> new BlockPos(across, Y, -deep);
                    case 1 -> new BlockPos(across, Y, deep);
                    case 2 -> new BlockPos(-deep, Y, across);
                    default -> new BlockPos(deep, Y, across);
                };
                Guard g = GuardEntityType.GUARD.get().spawn(level, p, MobSpawnType.COMMAND);
                if (g == null) continue;
                g.setOwnerId(owners[k]);
                g.setPersistenceRequired();
                all.add(g);
            }
        }
        if (tick == 830) for (int i = 0; i < all.size(); i++) {
            Item hand = i % 3 == 0 ? Items.BOW : i % 3 == 1 ? Items.IRON_SWORD : Items.IRON_AXE;
            all.get(i).setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(hand));
            all.get(i).setItemSlot(EquipmentSlot.OFFHAND, hand == Items.BOW ? new ItemStack(Items.ARROW, 64) : new ItemStack(Items.SHIELD));
            all.get(i).setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            StanceRegistry.get(level).setStance(all.get(i).getUUID(), Stance.AGGRESSIVE);
        }
        if (tick == 1000) start();
        if (tick == 1400) {
            report(all.size() + " guardias quietos");
            WarRegistry.TEST_ONLINE.addAll(List.of(owners));
            for (int a = 0; a < 4; a++) for (int b = a + 1; b < 4; b++) WarRegistry.get(event.getServer()).set(owners[a], owners[b], WarRegistry.Relation.WAR);
        }
        if (tick == 1420) start();
        if (tick == 1820) report("guerra de cuatro, primeros 20 s; quedan " + alive());
        if (tick == 1821) start();
        if (tick >= 1420 && tick <= 3000 && tick % 100 == 0) states();
        if (tick == 2221) report("guerra de cuatro, 20 s siguientes; quedan " + alive());
        if (tick == 3001) {
            LOG.info("[ARMIES] END");
            event.getServer().halt(false);
        }
    }

    /** What the living ones are up to: morale, stance, target, retreating, out of ammo, and how far the nearest enemy is. */
    private void states() {
        java.util.Map<String, Integer> n = new java.util.TreeMap<>();
        double near = 0.0D;
        int k = 0;
        for (Guard g : all) {
            if (!g.isAlive() || !(g.level() instanceof ServerLevel level)) continue;
            n.merge(net.hfstack.rallyguard.morale.Morale.state(g).toString(), 1, Integer::sum);
            String why = net.hfstack.rallyguard.morale.Morale.cause(g);
            if (net.hfstack.rallyguard.morale.Morale.value(g) < 55.0D) n.merge("por " + why.substring(why.lastIndexOf('.') + 1), 1, Integer::sum);
            if (g.getTarget() != null) n.merge("con blanco", 1, Integer::sum);
            if (net.hfstack.rallyguard.tactics.Tactics.isRetreating(g)) n.merge("en retirada", 1, Integer::sum);
            if (net.hfstack.rallyguard.combat.GuardPack.isOutOfAmmo(g)) n.merge("sin flechas", 1, Integer::sum);
            if (net.hfstack.rallyguard.morale.Surrender.is(g)) n.merge("rendido", 1, Integer::sum);
            for (int o = 0; o < 4; o++) if (owners[o].equals(g.getOwnerId())) n.merge("ejercito " + (o + 1), 1, Integer::sum);
            double best = 999.0D;
            for (Guard o : all) if (o.isAlive() && !o.getOwnerId().equals(g.getOwnerId())) best = Math.min(best, o.distanceTo(g));
            near += best;
            k++;
        }
        LOG.info("[ARMIES] .. t={} vivos={} {} | enemigo mas cercano, media {}", tick, alive(), n, k == 0 ? 0 : Math.round(near / k));
    }

    private long alive() {
        return all.stream().filter(Guard::isAlive).count();
    }

    private void start() {
        Perf.beginRun();
        from = Perf.snapshot();
    }

    private void report(String what) {
        long[] now = Perf.snapshot();
        Perf.Sys[] sys = Perf.Sys.values();
        double ticks = Math.max(1, now[sys.length] - from[sys.length]);
        double server = (now[sys.length + 1] - from[sys.length + 1]) / ticks / 1.0e6D, rally = 0.0D;
        List<Perf.Sys> top = new ArrayList<>(Arrays.asList(sys));
        for (Perf.Sys s : sys) if (!Perf.nested(s)) rally += (now[s.ordinal()] - from[s.ordinal()]) / ticks / 1.0e6D;
        long[] was = from;
        top.sort(Comparator.comparingLong(s -> -(now[s.ordinal()] - was[s.ordinal()])));
        StringBuilder b = new StringBuilder();
        for (Perf.Sys s : top.subList(0, 7)) b.append(s).append(Perf.nested(s) ? "* " : " ").append(String.format(Locale.ROOT, "%.2f", (now[s.ordinal()] - from[s.ordinal()]) / ticks / 1.0e6D)).append("  ");
        LOG.info("[ARMIES] {}: servidor {} ms por tick (peor {}), Rally {} | {}", what, String.format(Locale.ROOT, "%.1f", server),
                String.format(Locale.ROOT, "%.0f", Perf.serverRunWorstNanos() / 1.0e6D), String.format(Locale.ROOT, "%.1f", rally), b);
        Perf.endRun();
    }
}
