package net.hfstack.rallyguard.campaign;

import com.mojang.authlib.GameProfile;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.faction.Culture;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.order.GuardModes;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/** Development only ({@code -Drally.factionTest=true}): bands without headquarters, exposure, who is raided and who never, scouts, flight, encounters. */
public final class FactionSelfTest {
    private static final Logger LOG = LoggerFactory.getLogger("Rally/Fact");
    private static final boolean ON = Boolean.getBoolean("rally.factionTest");
    private static final UUID A = new UUID(98L, 1L);
    private static final int Y = 120, MORNINGS = 400;
    private static final BlockPos SMALL = new BlockPos(0, Y, 0), HIDDEN = new BlockPos(200, Y, 0), BIG = new BlockPos(400, Y, 0), WALLED = new BlockPos(600, Y, 0), OPEN_SOUTH = new BlockPos(0, Y, 240), ROAD = new BlockPos(300, Y, 240);
    private final List<String> lines = new ArrayList<>();
    private int tick;
    private FakePlayer p;

    private void check(String what, boolean ok, Object... seen) {
        lines.add((ok ? "PASS " : "FAIL ") + what + " " + Arrays.toString(seen));
    }

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (!ON || tick < 0) return;
        ServerLevel level = event.getServer().overworld();
        tick++;
        try {
            if (tick == 1) {
                for (BlockPos c : List.of(SMALL, HIDDEN, BIG, WALLED, OPEN_SOUTH, ROAD)) for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) level.setChunkForced((c.getX() >> 4) + x, (c.getZ() >> 4) + z, true);
                event.getServer().tickRateManager().setTickRate(60.0F);
                level.setDayTime(4000L);
                WarRegistry.TEST_ONLINE.add(A);
                p = FakePlayerFactory.get(level, new GameProfile(A, "Prueba"));
                Kit.TEST_PLAYERS.put(A, p);
            }
            if (tick == 5) nobodyHasHq(level);
            if (tick == 6) respect(level);
            if (tick == 60) for (BlockPos c : List.of(SMALL, HIDDEN, BIG, WALLED, OPEN_SOUTH, ROAD)) build(level, c);
            if (tick == 130) exposure(level);
            if (tick == 135) scout(level);
            if (tick == 160) check("explorador: sigue mirando, sin pelear", Scouts.scout(A) != null && Scouts.scout(A).getTarget() == null);
            if (tick == 1480) raidFromSide(level);
            if (tick == 1900) fled(level);
            if (tick == 1910) blind(level);
            if (tick == 3240) blindRaid(level);
            if (tick == 3250) encounters(level);
            if (tick == 3400) met(level);
            if (tick == 3410) fight(level);
            if (tick == 4300) fought(level);
            if (tick == 4310) finish(level);
        } catch (RuntimeException e) {
            LOG.error("[FACT]", e);
            lines.add("FAIL tick " + tick + " threw " + e);
            finish(level);
        }
    }

    private void finish(ServerLevel level) {
        for (String s : lines) LOG.info("[FACT] {}", s);
        LOG.info("[FACT] END {} pass, {} fail", lines.stream().filter(s -> s.startsWith("PASS")).count(), lines.stream().filter(s -> !s.startsWith("PASS")).count());
        tick = -1_000_000_000;
        level.getServer().halt(false);
    }

    private static List<Bands.Band> bands(ServerLevel level) {
        return List.copyOf(Bands.Book.get(level).bands.values());
    }

    // ==== Without a headquarters ====

    private void nobodyHasHq(ServerLevel level) {
        Bands.Book book = Bands.Book.get(level);
        Vec3 me = new Vec3(20000.0D, Y, 20000.0D);
        p.setPos(me);
        Kit.TEST_EYES.add(me);
        check("sin cuartel ni cama", Exposure.base(level, p) == null);
        for (int i = 0; i < 60; i++) Bands.dawn(level, book, p, i % 2);
        check("los dos primeros dias no aparece nadie", bands(level).isEmpty(), bands(level).size());
        for (int i = 0; i < 200; i++) Bands.dawn(level, book, p, 2 + i);
        double least = bands(level).stream().mapToDouble(b -> Kit.flat(me, Vec3.atCenterOf(b.pos))).min().orElse(0.0D);
        check("despues si, sin cuartel: 3 como mucho cerca, ninguna a menos de 200", bands(level).size() == 3 && least >= 200.0D, bands(level).size(), Math.round(least));
        check("y siempre hay a quien temer", bands(level).stream().filter(b -> b.kind == Bands.Kind.MILITIA).count() <= 1);
        check("sin base, /faccion riesgo lo dice", Exposure.line(p).getString().contains("no base"), Exposure.line(p).getString());
        check("sin base no hay asaltos", Bands.raidsLeft() == 0 && Scouts.scout(A) == null);
        // on the road: an hour and a half of walking, 250 blocks a minute
        book.bands.clear();
        int found = 0, tooNear = 0, most = 0;
        UUID walker = new UUID(98L, 9L);
        for (int i = 0; i < 90; i++) {
            Vec3 at = me.add(i * 250.0D, 0.0D, 0.0D);
            Kit.TEST_EYES.set(0, at);
            Bands.Band b = Wilds.travel(level, book, walker, null, at);
            if (b != null) {
                found++;
                if (Kit.flat(at, Vec3.atCenterOf(b.pos)) < 170.0D) tooNear++;
            }
            most = Math.max(most, Bands.around(level, book, at, 1000.0D).size());
        }
        check("en camino: 90 minutos dan entre 8 y 40 bandas, nunca encima, 3 como mucho alrededor", found >= 8 && found <= 40 && tooNear == 0 && most <= 3, found, tooNear, most);
        for (int i = 90; i < 900; i++) {
            Vec3 at = me.add(i * 250.0D, 0.0D, 0.0D);
            Kit.TEST_EYES.set(0, at);
            Wilds.travel(level, book, walker, null, at);
        }
        check("tope del mundo: 24, y las que nadie conocio se olvidan para dejar sitio", bands(level).size() <= 24 && bands(level).stream().anyMatch(b -> b.pos.getX() > 20000 + 850 * 250), bands(level).size());
        Kit.TEST_EYES.clear();
        // what is heard of them
        book.bands.clear();
        p.setPos(me);
        Bands.Band b = Bands.create(level, BlockPos.containing(me).offset(0, 0, -300), Bands.Kind.BANDITS, Culture.PLAINS);
        check("cuerno al amanecer, una vez; de dia no", Wilds.horn(level, book, p, 5 * 24000L + 6000L) == null && Wilds.horn(level, book, p, 5 * 24000L + 500L) == b && Wilds.horn(level, book, p, 5 * 24000L + 700L) == null);
        check("rumor: la nombra", Bands.rumour(p) != null && b.known.contains(A));
        book.bands.clear();
    }

    private void respect(ServerLevel level) {
        Bands.Book book = Bands.Book.get(level);
        BlockPos bed = new BlockPos(-20000, Y, 20000);
        p.setRespawnPosition(Level.OVERWORLD, bed, 0.0F, true, false);
        Bands.remember(level, p);
        check("la cama es la base", Exposure.base(level, p) != null && !Exposure.base(level, p).hq() && Exposure.base(level, p).pos().equals(bed));
        double least = 9999.0D;
        int n = 0;
        for (int i = 0; i < 300; i++) {
            Bands.Band b = Bands.found(level, Vec3.atCenterOf(bed.offset(300, 0, 0)), Bands.Kind.BANDITS);
            if (b == null) continue;
            n++;
            least = Math.min(least, Kit.flat(Vec3.atCenterOf(bed), Vec3.atCenterOf(b.pos)));
        }
        check("nunca a menos de 200 de una cama, aunque su dueno no este", n > 200 && least >= 200.0D, n, Math.round(least));
        book.bands.clear();
        UUID guest = new UUID(98L, 8L);
        int near = 0;
        for (int i = 0; i < 60; i++) if (Wilds.travel(level, book, guest, null, Vec3.atCenterOf(bed.offset(i % 2 * 120, 0, 0))) != null) near++;
        check("quien pasea junto a una casa no atrae a nadie", near == 0, near);
        Bands.Band late = Bands.create(level, bed.offset(60, 0, 0), Bands.Kind.BANDITS, Culture.PLAINS);
        check("vivir aqui cuenta", Bands.lived(level, late.pos, 150.0D) && !Bands.lived(level, late.pos.offset(300, 0, 0), 150.0D));
        book.bands.clear();
        book.record.put(A, new int[]{2, 1});
        Bands.Book again = Bands.Book.load(book.save(new CompoundTag(), level.registryAccess()), level.registryAccess());
        check("se guarda donde vive cada uno y como les fue", again.homes.get(A) != null && again.homes.get(A).pos().equals(bed) && again.record.get(A)[0] == 2 && again.record.get(A)[1] == 1);
        book.record.clear();
    }

    // ==== Exposure ====

    private static void fill(ServerLevel level, BlockPos a, BlockPos b, Block what) {
        for (BlockPos q : BlockPos.betweenClosed(a, b)) level.setBlock(q, what.defaultBlockState(), 2);
    }

    private static void chest(ServerLevel level, BlockPos q, ItemStack... what) {
        level.setBlock(q, Blocks.CHEST.defaultBlockState(), 2);
        if (level.getBlockEntity(q) instanceof Container c) for (int i = 0; i < what.length; i++) c.setItem(i, what[i]);
    }

    private static void house(ServerLevel level, BlockPos c, int r, int h) {
        fill(level, c.offset(-r, 0, -r), c.offset(r, h, r), Blocks.OAK_PLANKS);
        fill(level, c.offset(1 - r, 0, 1 - r), c.offset(r - 1, h - 1, r - 1), Blocks.AIR);
        fill(level, c.offset(0, 0, r), c.offset(0, 1, r), Blocks.AIR);
    }

    private static void ring(ServerLevel level, BlockPos c, int r, int h, boolean south) {
        fill(level, c.offset(-r, 0, -r), c.offset(r, h, -r + 1), Blocks.STONE_BRICKS);
        if (south) fill(level, c.offset(-r, 0, r - 1), c.offset(r, h, r), Blocks.STONE_BRICKS);
        fill(level, c.offset(-r, 0, -r), c.offset(-r + 1, h, r), Blocks.STONE_BRICKS);
        fill(level, c.offset(r - 1, 0, -r), c.offset(r, h, r), Blocks.STONE_BRICKS);
    }

    private void build(ServerLevel level, BlockPos c) {
        fill(level, c.offset(-64, -4, -64), c.offset(64, -2, 64), Blocks.DIRT);
        fill(level, c.offset(-64, -1, -64), c.offset(64, -1, 64), Blocks.GRASS_BLOCK);
        if (c == ROAD) return;
        if (c == HIDDEN) { // rich, under ten blocks of earth
            fill(level, c.offset(-9, 0, -9), c.offset(9, 9, 9), Blocks.DIRT);
            fill(level, c.offset(-4, 0, -4), c.offset(4, 2, 4), Blocks.AIR);
            for (int i = 0; i < 4; i++) chest(level, c.offset(-4 + 2 * i, 0, -4), new ItemStack(Items.DIAMOND, 32));
            return;
        }
        house(level, c, c == SMALL ? 2 : 6, c == SMALL ? 3 : 5);
        if (c == SMALL) {
            chest(level, c.offset(1, 0, -1), new ItemStack(Items.IRON_INGOT, 12), new ItemStack(Items.BREAD, 9));
            level.setBlock(c.offset(4, 0, 4), Blocks.TORCH.defaultBlockState(), 2);
            return;
        }
        if (c == OPEN_SOUTH) ring(level, c, 20, 5, false);
        for (int x = -1; x <= 1; x += 2) for (int z = -1; z <= 1; z += 2) if (c != OPEN_SOUTH) house(level, c.offset(x * 18, 0, z * 18), 6, 6);
        if (c == OPEN_SOUTH) return;
        fill(level, c.offset(9, 0, 9), c.offset(11, 22, 11), Blocks.STONE_BRICKS); // a tower
        for (int i = 0; i < 9; i++) chest(level, c.offset(-4 + i, 0, -4), new ItemStack(ModItems.TRIBUTE.get(), 7), new ItemStack(Items.DIAMOND, 5));
        for (int x = -24; x <= 24; x += 8) for (int z = -24; z <= 24; z += 8) if (level.getBlockState(c.offset(x, 0, z)).isAir()) level.setBlock(c.offset(x, 0, z), Blocks.TORCH.defaultBlockState(), 2);
        if (c == WALLED) {
            ring(level, c, 32, 6, true);
            for (int i = 0; i < 8; i++) guard(level, c.offset(-8 + 2 * i, 0, 9));
        }
    }

    private static Guard guard(ServerLevel level, BlockPos q) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, q, MobSpawnType.COMMAND);
        g.setOwnerId(A);
        g.setPersistenceRequired();
        GuardModes.postHere(g);
        return g;
    }

    private Exposure.Report look(ServerLevel level, String name, BlockPos c) {
        Bands.Book.get(level).bands.clear();
        Bands.create(level, c.offset(0, 0, -300), Bands.Kind.BANDITS, Culture.PLAINS).power = 9;
        Exposure.Report r = Exposure.look(level, A, c);
        lines.add("PASS (dato) " + name + ": " + r.score() + " atractivo " + r.pull() + " nivel " + r.level() + " cada manana " + Math.round(r.chance()) + " % " + r.why() + " -> " + r.reasons());
        return r;
    }

    private int mornings(ServerLevel level, BlockPos c) {
        Bands.Book book = Bands.Book.get(level);
        int n = 0;
        for (int i = 0; i < MORNINGS; i++) {
            book.raided.put(A, 0L);
            if (Bands.raider(level, book, A, new Exposure.Base(c, false), 100L + i) != null) n++;
        }
        return n;
    }

    private void exposure(ServerLevel level) {
        long t0 = System.nanoTime();
        Exposure.Report small = look(level, "choza", SMALL);
        int s = mornings(level, SMALL);
        Exposure.Report hidden = look(level, "escondida", HIDDEN);
        int h = mornings(level, HIDDEN);
        Exposure.Report walled = look(level, "amurallada", WALLED);
        int w = mornings(level, WALLED);
        Exposure.Report big = look(level, "grande", BIG);
        int b = mornings(level, BIG);
        long ms = (System.nanoTime() - t0) / 1_000_000L;
        check("exposicion: choza y escondida < amurallada < grande", small.score() < walled.score() && hidden.score() < walled.score() && walled.score() < big.score(), small.score(), hidden.score(), walled.score(), big.score());
        check("niveles: bajo la choza y la escondida, alto la grande", small.level() == 0 && hidden.level() == 0 && big.level() == 2);
        check("en " + MORNINGS + " mananas la choza y la escondida, nunca", s == 0 && h == 0, s, h);
        check("la grande a veces, y mas que la amurallada", b > MORNINGS / 10 && b < MORNINGS * 6 / 10 && b > w, b, w);
        check("rapido: menos de 15 ms cada mirada", ms < 15L * (4 * MORNINGS + 4), ms + " ms en " + (4 * MORNINGS + 4));
        check("la muralla y los guardias se reconocen", walled.why().stream().anyMatch(e -> e.getKey().equals("walls") && e.getValue() <= -18) && walled.why().stream().anyMatch(e -> e.getKey().equals("guards")) && big.why().stream().noneMatch(e -> e.getKey().equals("walls") && e.getValue() < -5));
        check("dos razones para cada respuesta", small.reasons().size() == 2 && small.reasons().contains("small") && big.reasons().size() == 2, small.reasons(), big.reasons());
        Bands.Book book = Bands.Book.get(level);
        // even with everybody around hating its owner, a hut is a hut
        for (int i = 0; i < 3; i++) Bands.create(level, SMALL.offset(210 + i, 0, 0), Bands.Kind.BANDITS, Culture.PLAINS);
        Diplomacy.change(level, A, Culture.PLAINS, -100);
        book.record.put(A, new int[]{0, 5});
        Exposure.Report hated = Exposure.look(level, A, SMALL);
        check("la choza de alguien odiado tampoco", hated.chance() == 0.0D && mornings(level, SMALL) == 0, hated.score(), hated.why());
        Diplomacy.change(level, A, Culture.PLAINS, 100);
        book.record.clear();
        book.bands.clear();
        Exposure.Report alone = Exposure.look(level, A, BIG);
        check("la grande, sin bandas cerca: nada", alone.chance() == 0.0D && alone.reasons().contains("alone"), alone.reasons());
        Bands.Band b2 = Bands.create(level, BIG.offset(0, 0, -300), Bands.Kind.BANDITS, Culture.PLAINS);
        b2.truce.put(A, level.getGameTime() + 100000L);
        check("ni con tregua", mornings(level, BIG) == 0);
        book.bands.clear();
        // a headquarters is a base too, and comes before the bed
        HqRegistry.Hq q = HqRegistry.get(level).create(A, "Cuartel", Kit.dimension(level), BIG);
        check("el cuartel va antes que la cama", Exposure.base(level, p).hq() && Exposure.base(level, p).pos().equals(BIG));
        p.setPos(Vec3.atCenterOf(BIG));
        check("/faccion riesgo responde", level.getServer().getCommands().getDispatcher().getRoot().getChild("faccion").getChild("riesgo") != null && Exposure.line(p).getString().length() > 10, Exposure.line(p).getString());
        HqRegistry.get(level).delete(q);
    }

    // ==== A scout, a raid from the open side, and flight ====

    private Bands.Band camp;
    private int beaten;

    private void scout(ServerLevel level) {
        camp = Bands.create(level, OPEN_SOUTH.offset(0, 0, -300), Bands.Kind.BANDITS, Culture.WILD); // the camp is north, the wall is open to the south
        camp.power = 12;
        for (int i = 0; i < 4; i++) guard(level, OPEN_SOUTH.offset(-3 + 2 * i, 0, 9));
        check("explorador: sale antes del asalto", Scouts.send(level, camp, A, OPEN_SOUTH) && Bands.raidsLeft() == 0 && Scouts.scout(A) != null);
        Guard g = Scouts.scout(A);
        check("explorador: del lado sin muralla", g != null && g.getZ() > OPEN_SOUTH.getZ() + 25, g == null ? null : g.blockPosition());
        check("uno a la vez", !Scouts.send(level, camp, A, OPEN_SOUTH));
    }

    private void raidFromSide(ServerLevel level) {
        List<Guard> men = Bands.raiders(A);
        double z = men.stream().mapToDouble(g -> g.getZ() - OPEN_SOUTH.getZ()).average().orElse(0.0D);
        check("asalto: llega por donde miro el explorador", men.size() >= 4 && z > 0.0D && Scouts.scout(A) == null, men.size(), Math.round(z));
        beaten = Bands.Book.get(level).record.getOrDefault(A, new int[2])[0];
        int kill = (int) Math.ceil(men.size() * 0.6D);
        for (int i = 0; i < kill; i++) {
            men.get(i).invulnerableTime = 0;
            men.get(i).hurt(level.damageSources().genericKill(), 10000.0F);
        }
        check("asalto: quedan dos de cada cinco o menos", Bands.raiders(A).size() == men.size() - kill && !Bands.raiders(A).isEmpty(), Bands.raiders(A).size(), men.size());
    }

    private void fled(ServerLevel level) {
        check("asalto: con tantas bajas se retiran, y cuenta como victoria", Bands.raidsLeft() == 0 && Bands.Book.get(level).record.getOrDefault(A, new int[2])[0] == beaten + 1, Bands.raidsLeft(), Bands.raidState());
        long left = level.getEntitiesOfClass(Guard.class, new AABB(OPEN_SOUTH).inflate(90.0D), g -> camp.id.equals(g.getOwnerId())).stream().filter(Guard::isAlive).count();
        check("asalto: no queda nadie suelto", left == 0, left);
    }

    private void blind(ServerLevel level) {
        camp.power = 12;
        Scouts.send(level, camp, A, OPEN_SOUTH);
        Guard g = Scouts.scout(A);
        if (g != null) g.hurt(level.damageSources().genericKill(), 10000.0F);
        check("explorador: se le puede matar", g != null && !g.isAlive());
    }

    private void blindRaid(ServerLevel level) {
        List<Guard> men = Bands.raiders(A);
        long north = men.stream().filter(g -> g.getZ() < OPEN_SOUTH.getZ()).count();
        check("sin explorador vienen a ciegas, del lado de su campamento", !men.isEmpty() && north * 2 >= men.size(), men.size(), north);
        for (Guard g : men) g.hurt(level.damageSources().genericKill(), 10000.0F);
    }

    // ==== The road ====

    private Wilds.Party patrol, peddler;

    private void encounters(ServerLevel level) {
        Bands.Book book = Bands.Book.get(level);
        book.bands.clear();
        p.setPos(Vec3.atBottomCenterOf(ROAD));
        Kit.TEST_EYES.add(p.position());
        Bands.create(level, ROAD.offset(0, 0, 400), Bands.Kind.BANDITS, Culture.PLAINS);
        patrol = Wilds.patrol(level, book, p, new Vec3(1.0D, 0.0D, 0.0D));
        check("patrulla: dos personas, a mas de 45 bloques", patrol != null && patrol.men.size() == 2 && patrol.men.stream().allMatch(id -> Kit.flat(level.getEntity(id).position(), p.position()) > 45.0D), patrol == null ? null : patrol.men.size());
        book.bands.values().iterator().next().kind = Bands.Kind.BANDITS;
        Bands.create(level, ROAD.offset(0, 0, -400), Bands.Kind.MILITIA, Culture.PLAINS);
        peddler = Wilds.peddler(level, book, p, new Vec3(-1.0D, 0.0D, 0.0D));
        check("buhonero: con escolta de la milicia y Tributo en venta", peddler != null && peddler.men.size() == 2 && level.getEntity(peddler.trader) instanceof WanderingTrader t
                && t.getOffers().stream().anyMatch(o -> o.getResult().is(ModItems.TRIBUTE.get())), peddler == null ? null : peddler.men.size());
        check("de paso: otros modulos los tienen por suyos", patrol != null && patrol.men.stream().allMatch(Wilds::has));
    }

    private double from = -1.0D;

    private void met(ServerLevel level) {
        Guard g = patrol == null ? null : patrol.men.stream().map(level::getEntity).filter(e -> e instanceof Guard).map(e -> (Guard) e).findFirst().orElse(null);
        check("patrulla: camina", g != null && (patrol.turned || Kit.flat(g.position(), patrol.to) < 45.0D), g == null ? null : Math.round(Kit.flat(g.position(), patrol.to)), patrol == null ? null : patrol.hailed, patrol == null ? null : patrol.turned);
        for (Wilds.Party x : List.copyOf(Wilds.PARTIES)) {
            net.minecraft.world.entity.Entity e = level.getEntity(x.trader != null ? x.trader : x.men.iterator().next());
            p.setPos(e.position().add(10.0D, 0.0D, 0.0D));
            Wilds.step(x);
        }
        check("de cerca se hacen notar los dos", patrol.hailed && peddler.hailed);
        Kit.TEST_EYES.set(0, p.position().add(0.0D, 0.0D, 5000.0D)); // everybody leaves
        for (Wilds.Party x : List.copyOf(Wilds.PARTIES)) Wilds.step(x);
        long left = level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new AABB(ROAD).inflate(90.0D), e -> e.isAlive() && (e instanceof WanderingTrader || e instanceof Guard)).size();
        check("al alejarse no queda nadie", Wilds.PARTIES.isEmpty() && left == 0, Wilds.PARTIES.size(), left);
        Kit.TEST_EYES.clear();
    }

    private Wilds.Party one;

    private void fight(ServerLevel level) {
        Bands.Book book = Bands.Book.get(level);
        p.setPos(Vec3.atBottomCenterOf(ROAD));
        Kit.TEST_EYES.add(p.position());
        for (Bands.Band b : bands(level)) b.power = 9;
        one = Wilds.skirmish(level, book, p, new Vec3(1.0D, 0.0D, 0.0D));
        check("dos bandas se encuentran: tres y tres", one != null && one.foe != null && one.men.size() == 3 && one.foe.men.size() == 3);
    }

    private void fought(ServerLevel level) {
        long a = one.men.stream().filter(id -> level.getEntity(id) instanceof Guard g && g.isAlive()).count(), b = one.foe.men.stream().filter(id -> level.getEntity(id) instanceof Guard g && g.isAlive()).count();
        check("y pelean de verdad: hay caidos", a + b < 6, a, b);
        check("a quien no le vuelve nadie, le queda menos gente", a > 0 && b > 0 || bands(level).stream().anyMatch(x -> x.power == 8), bands(level).stream().map(x -> x.name + " " + x.power).toList());
        Wilds.clear();
    }
}
