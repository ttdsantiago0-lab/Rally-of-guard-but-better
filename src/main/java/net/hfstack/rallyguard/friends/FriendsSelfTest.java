package net.hfstack.rallyguard.friends;

import com.mojang.logging.LogUtils;
import net.hfstack.rallyguard.contract.Factions;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Headless check of the friends' version: {@code -Drally.friendsTest=true} on a dedicated server builds a stone floor in
 * the sky, runs every {@code selfTest}, then a live war between two owners, logs {@code [FRIENDS] PASS/FAIL ...} and
 * stops the server. Never does anything without that property.
 */
public final class FriendsSelfTest {
    private static final Logger LOG = LogUtils.getLogger();
    private static final boolean ON = Boolean.getBoolean("rally.friendsTest");
    private static final UUID A = new UUID(11L, 1L), B = new UUID(11L, 2L);

    private final List<String> lines = new ArrayList<>();
    private final List<Guard> armies = new ArrayList<>();
    private int tick;
    private static boolean done;

    /** Whether this self-test still has to run or finish (the modpack sweep waits for it). */
    static boolean running() {
        return ON && !done;
    }
    private int phase;
    private float before;

    private static BlockPos floor(ServerLevel level) {
        BlockPos c = new BlockPos(0, 200, 0);
        for (int x = -40; x <= 40; x++) for (int z = -40; z <= 40; z++) {
            level.setBlock(c.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2);
        }
        return c;
    }

    private static Guard guard(ServerLevel level, BlockPos at, UUID owner) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, at, MobSpawnType.COMMAND);
        g.setOwnerId(owner);
        g.setPersistenceRequired();
        return g;
    }

    private void check(String name, boolean ok) {
        lines.add((ok ? "PASS " : "FAIL ") + name);
    }

    private void run(String name, java.util.function.BiFunction<ServerLevel, BlockPos, List<String>> test, ServerLevel level, BlockPos at) {
        try {
            for (String s : test.apply(level, at)) lines.add(s + " [" + name + "]");
        } catch (Throwable t) {
            LOG.error("[FRIENDS] " + name, t);
            lines.add("FAIL " + name + " threw " + t);
        }
    }

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (!ON) return;
        ServerLevel level = event.getServer().overworld();
        tick++;
        if (tick == 1) {
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) level.setChunkForced(x, z, true);
        }
        if (tick == 60) {
            level.setDayTime(1000L);
            BlockPos at = floor(level);
            run("tributo", VillageTribute::selfTest, level, at);
            run("barcos", Boarding::selfTest, level, at.offset(20, 0, 20));
            run("bombardero", Bomber::selfTest, level, at.offset(-20, 0, 20));
            run("duelos", Duels::selfTest, level, at.offset(-20, 0, -20));
            run("uniformes", Uniforms::selfTest, level, at);
            run("alarma", HqAlarm::selfTest, level, at);
            run("entregar", GiftGuard::selfTest, level, at);
            run("medico", Medic::selfTest, level, at.offset(20, 0, -20));
            run("rasgos", RareEffects::selfTest, level, at.offset(20, 0, -20));
            run("arena", Arena::selfTest, level, at.offset(-20, 0, 20));
            rules(level, at);
            // two armies of 6, 10 blocks apart, neutral
            for (int i = 0; i < 6; i++) {
                Guard a = guard(level, at.offset(-5, 0, i * 2 - 5), A), b = guard(level, at.offset(5, 0, i * 2 - 5), B);
                for (Guard g : List.of(a, b)) {
                    g.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
                    // half and half: declared war has to work with the default stance too (2026-12-30)
                    if (i % 2 == 0) net.hfstack.rallyguard.contract.StanceRegistry.get(level).setStance(g.getUUID(), net.hfstack.rallyguard.contract.Stance.AGGRESSIVE);
                    armies.add(g);
                }
            }
            before = health();
            phase = 1;
            tick = 100;
        }
        if (phase == 1 && tick == 300) { // 10 s neutral
            check("guerra viva: neutral no pelea", health() >= before - 0.5F && alive() == 12);
            WarRegistry.TEST_ONLINE.addAll(List.of(A, B));
            WarRegistry.get(event.getServer()).set(A, B, WarRegistry.Relation.WAR);
            before = health();
            phase = 2;
        }
        if (phase == 2 && tick == 460) { // 8 s of war
            check("guerra viva: en guerra pelean (vida " + before + " -> " + health() + ", vivos " + alive() + ")", health() < before - 5.0F || alive() < 12);
            WarRegistry.get(event.getServer()).set(A, B, WarRegistry.Relation.ALLY);
            for (Guard g : armies) CommandTargeting.disengage(g);
            before = health();
            phase = 3;
        }
        if (phase == 3 && tick == 580) { // 6 s allied
            check("guerra viva: aliados no pelean (vida " + before + " -> " + health() + ")", health() >= before - 0.5F);
            for (Guard g : armies) g.discard();
            armies.clear();
            for (int i = 0; i < 4; i++) {
                Guard g = guard(level, new BlockPos(-30, 200, i * 2), A);
                g.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
                armies.add(g);
            }
            phase = 35;
        }
        if (phase == 35 && tick == 598) for (int i = 0; i < armies.size(); i++) { // the default gear has arrived by now; two carry an empty crossbow
            armies.get(i).setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(i % 2 == 0
                    ? net.minecraft.world.item.Items.IRON_SWORD : net.minecraft.world.item.Items.CROSSBOW));
            armies.get(i).setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, net.minecraft.world.item.ItemStack.EMPTY);
        }
        if (phase == 35 && tick == 600) Arena.testMatch(level, new BlockPos(0, 200, 0), A, armies, net.minecraft.world.entity.EntityType.HUSK, 3);
        if (phase == 35 && tick > 610 && (Arena.testState(A).isEmpty() || tick > 3000)) {
            check("arena viva: 4 guardias contra 3 husks termina (" + (tick - 700) / 20 + " s de pelea, queda '" + Arena.testState(A) + "')", tick <= 3000);
            check("arena viva: los 4 vuelven vivos y con su vida (" + alive() + ", " + health() + ")", alive() == 4 && health() >= 79.0F);
            for (Guard g : armies) g.discard();
            for (String s : lines) LOG.info("[FRIENDS] {}", s);
            LOG.info("[FRIENDS] END {} pass, {} fail", lines.stream().filter(s -> s.startsWith("PASS")).count(),
                    lines.stream().filter(s -> !s.startsWith("PASS")).count());
            phase = 4;
            done = true;
            if (!PackSelfTest.ON) event.getServer().halt(false);
        }
    }

    private float health() {
        float h = 0;
        for (Guard g : armies) if (g.isAlive()) h += g.getHealth();
        return h;
    }

    private long alive() {
        return armies.stream().filter(Guard::isAlive).count();
    }

    private void rules(ServerLevel level, BlockPos at) {
        Guard a = guard(level, at, A), b = guard(level, at.offset(3, 0, 0), B);
        WarRegistry w = WarRegistry.get(level.getServer());
        try {
            w.set(A, B, WarRegistry.Relation.NEUTRAL);
            check("neutral: no hostil de entrada", !CommandTargeting.isHostileGuard(a, b));
            w.set(A, B, WarRegistry.Relation.WAR);
            WarRegistry.TEST_ONLINE.clear();
            check("guerra con un dueno fuera: no hostil", !CommandTargeting.isHostileGuard(a, b));
            WarRegistry.TEST_ONLINE.addAll(List.of(A, B));
            check("guerra: hostil en los dos sentidos", CommandTargeting.isHostileGuard(a, b) && CommandTargeting.isHostileGuard(b, a));
            w.set(B, A, WarRegistry.Relation.ALLY);
            check("alianza: ni hostil ni enemigo", !CommandTargeting.isHostileGuard(a, b) && !Factions.enemies(a, b));
            WarRegistry copy = WarRegistry.load(w.save(new CompoundTag(), level.registryAccess()), level.registryAccess());
            check("se guarda y se lee", copy.relation(A, B) == WarRegistry.Relation.ALLY);
            w.set(A, B, WarRegistry.Relation.NEUTRAL);
            check("paz: vuelve a neutral", !CommandTargeting.isHostileGuard(a, b) && w.relation(A, B) == WarRegistry.Relation.NEUTRAL);
        } finally {
            w.set(A, B, WarRegistry.Relation.NEUTRAL);
            WarRegistry.TEST_ONLINE.clear();
            a.discard();
            b.discard();
        }
    }
}
