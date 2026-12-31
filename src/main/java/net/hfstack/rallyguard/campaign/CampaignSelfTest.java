package net.hfstack.rallyguard.campaign;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import net.hfstack.rallyguard.block.ModBlocks;
import net.hfstack.rallyguard.combat.GuardPack;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.item.Consecration;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.*;

/** Development only ({@code -Drally.campaignTest=true}): the campaign modules in a real dedicated server, without players. */
public final class CampaignSelfTest {
    private static final Logger LOG = LogUtils.getLogger();
    private static final boolean ON = Boolean.getBoolean("rally.campaignTest");
    private static final UUID A = new UUID(31L, 1L), B = new UUID(31L, 2L);
    private static final int Y = 210;
    private final List<String> lines = new ArrayList<>();
    private int tick;

    private void check(String what, boolean ok, Object... seen) {
        lines.add((ok ? "PASS " : "FAIL ") + what + (ok ? "" : " " + Arrays.toString(seen)));
    }

    private static Guard guard(ServerLevel level, BlockPos p, UUID owner) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, p, MobSpawnType.COMMAND);
        g.setOwnerId(owner);
        g.setPersistenceRequired();
        return g;
    }

    private static void hand(Guard g, net.minecraft.world.item.Item main, ItemStack off) {
        g.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(main));
        g.setItemSlot(EquipmentSlot.OFFHAND, off);
    }

    private static int loose(ServerLevel level, BlockPos p) {
        int n = 0;
        for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, new AABB(p).inflate(6.0D))) {
            if (e.getItem().is(ModItems.TRIBUTE.get())) n += e.getItem().getCount();
            e.discard();
        }
        return n;
    }

    // state kept between ticks
    private Markets.Market from, to;
    private Caravans.Caravan road, robbed, quiet;
    private Guard e1, e2, builder, burner, thief, kidnapper, pit;
    private AbstractVillager victim;
    private BlockPos chest, home;
    private Bands.Band camp;
    private UUID hidden;

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (!ON) return;
        ServerLevel level = event.getServer().overworld();
        tick++;
        try {
            run(level);
        } catch (RuntimeException e) {
            LOG.error("[CAMPAIGN]", e);
            lines.add("FAIL tick " + tick + " threw " + e);
            finish(level);
        }
    }

    private void run(ServerLevel level) {
        if (tick == 1) {
            for (int x = -4; x <= 13; x++) for (int z = -4; z <= 6; z++) level.setChunkForced(x, z, true);
        }
        if (tick == 40) {
            level.setDayTime(1000L);
            for (int x = -60; x <= 200; x++) for (int z = -50; z <= 90; z++) level.setBlock(new BlockPos(x, Y - 1, z), Blocks.STONE.defaultBlockState(), 2);
            WarRegistry.TEST_ONLINE.addAll(List.of(A, B));
        }
        if (tick == 60) statics(level);
        if (tick == 62) factions(level);
        if (tick == 80) begin(level);
        if (tick == 95) arm(level);
        if (tick > 95 && tick % 20 == 0) keep(level);
        if (tick == 320) hideAndShow(level);
        if (tick == 700) middle(level);
        if (tick > 700 && tick % 100 == 0) LOG.info("[CAMPAIGN] .. t={} caravana={} asalto={}", tick, Math.round(road.done), Bands.raidState() + " | ayuda: " + Bands.helpState() + " | nuestros: " + ours(level));
        if (tick == 2500) results(level);
        if (tick == 2510) finish(level);
    }

    // ==== In one tick ====

    private void statics(ServerLevel level) {
        BlockPos at = new BlockPos(-40, Y, -30);
        FakePlayer p = FakePlayerFactory.get(level, new GameProfile(A, "Prueba"));
        p.setPos(Vec3.atBottomCenterOf(at.offset(1, 0, 0)));
        Kit.TEST_PLAYERS.put(A, p);
        // market
        level.setBlockAndUpdate(at, ModBlocks.MARKET.get().defaultBlockState());
        Markets.Market m = Markets.open(level, at, p);
        Kit.give(p, new ItemStack(ModItems.TRIBUTE.get()), 120);
        Markets.deposit(p, at, 120);
        check("mercado: guarda 120 y quedan 0 en la mano", m.reserve(A) == 120 && Kit.tribute(p) == 0, m.reserve(A), Kit.tribute(p));
        Guard g = guard(level, at.offset(3, 0, 0), A);
        var src = p.createCommandSourceStack().withSuppressedOutput().withPermission(2);
        level.getServer().getCommands().performPrefixedCommand(src, "mercado sellar");
        BlockPos crate = null;
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-3, -1, -3), at.offset(3, 2, 3))) if (level.getBlockState(q).is(ModBlocks.SEALED_TRIBUTE.get())) crate = q.immutable();
        check("mercado: sella una carga de 49", crate != null && m.reserve(A) == 71, crate, m.reserve(A));
        level.getServer().getCommands().performPrefixedCommand(src, "mercado registrar");
        check("mercado: registra la carga sin duplicar", m.reserve(A) == 120 && loose(level, at) == 0 && (crate == null || level.getBlockState(crate).isAir()), m.reserve(A));
        level.getServer().getCommands().performPrefixedCommand(src, "mercado sellar");
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-3, -1, -3), at.offset(3, 2, 3))) if (level.getBlockState(q).is(ModBlocks.SEALED_TRIBUTE.get())) crate = q.immutable();
        level.destroyBlock(crate, true);
        int spilt = loose(level, crate);
        check("carga: rota suelta exactamente 49", spilt == 49, spilt);
        others(level, p, at);
        // sell and buy a guard
        String name = "Marcial";
        g.setCustomName(net.minecraft.network.chat.Component.literal(name));
        Veterancy.addXp(level, g, Veterancy.xpFor(2));
        GuardPack.of(level, g.getUUID()).addItem(new ItemStack(Items.BREAD, 5));
        UUID id = g.getUUID();
        level.getServer().getCommands().performPrefixedCommand(src, "mercado vender 9");
        check("venta: el guardia sale del mundo sin soltar nada", m.sales.size() == 1 && level.getEntity(id) == null
                && level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(8.0D)).isEmpty(), m.sales.size(), level.getEntity(id));
        FakePlayer q = FakePlayerFactory.get(level, new GameProfile(B, "Compra"));
        q.setPos(p.position());
        Markets.credit(level, m, B, 20);
        int before = m.reserve(A);
        level.getServer().getCommands().performPrefixedCommand(q.createCommandSourceStack().withSuppressedOutput(), "mercado comprar 1");
        Guard sold = level.getEntity(id) instanceof Guard x ? x : null;
        check("venta: cambia de dueno con rango y mochila, y se paga", sold != null && net.hfstack.rallyguard.contract.GuardOwnership.isOwnedBy(sold, B) && Veterancy.rank(sold) == 2
                && GuardPack.of(level, id).countItem(Items.BREAD) == 5 && m.reserve(A) == before + 9 && m.reserve(B) == 11, sold, m.reserve(A), m.reserve(B));
        Markets.Book mb = Markets.Book.load(Markets.Book.get(level).save(new CompoundTag(), level.registryAccess()), level.registryAccess());
        check("mercado: se guarda y se lee", mb.markets.get(m.id) != null && mb.markets.get(m.id).reserve(A) == m.reserve(A));
        level.destroyBlock(at, false);
        int left = 0;
        for (BlockPos c : BlockPos.betweenClosed(at.offset(-4, -1, -4), at.offset(4, 3, 4))) if (level.getBlockEntity(c) instanceof SealedTributeBlock.Crate k) {
            left += k.amount;
            k.amount = 0;
            level.removeBlock(c, false);
        }
        left += loose(level, at);
        check("mercado roto: suelta todo lo guardado, ni mas ni menos", left == before + 9 + 11 && Markets.Book.get(level).at("minecraft:overworld", at) == null, left, before + 20);
        if (sold != null) sold.discard();
        // the guide notices what is done
        p.getPersistentData().remove(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG);
        CompoundTag kept = new CompoundTag();
        kept.putInt("rallyguard:guide", 0);
        p.getPersistentData().put(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG, kept);
        boolean early = Guide.advance(p);
        Guard first = guard(level, at.offset(2, 0, 2), A);
        check("guia: el paso 1 espera a tener un guardia", !early && Guide.advance(p) && kept.getInt("rallyguard:guide") == 1, early, kept);
        first.discard();
        // consecrated charge
        Guard s = guard(level, at.offset(0, 0, 8), A);
        Husk h = EntityType.HUSK.spawn(level, at.offset(2, 0, 8), MobSpawnType.COMMAND);
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        s.setItemSlot(EquipmentSlot.MAINHAND, sword);
        float plain = hit(level, s, h), dry, full;
        Consecration.consecrate(s.getMainHandItem(), level.getGameTime(), 24000L);
        dry = hit(level, s, h);
        GuardPack.of(level, s.getUUID()).addItem(new ItemStack(ModItems.TRIBUTE.get(), 1));
        full = hit(level, s, h);
        check("consagrada: sin tributo pega igual; con tributo de la mochila, 35 % mas", plain == dry && Math.abs(full - plain * 1.35F) < 0.1F
                && ConsecratedPower.charge(s.getMainHandItem()) == 99 && GuardPack.of(level, s.getUUID()).countItem(ModItems.TRIBUTE.get()) == 0, plain, dry, full);
        s.discard();
        h.discard();
        // odds out of sight
        int won = 0, lone = 0;
        for (int i = 0; i < 2000; i++) {
            if (Caravans.fight(new double[]{1.7D, 1.7D, 1.7D, 1.7D}, 3.4D, level.random).won()) won++;
            if (Caravans.fight(new double[0], 3.4D, level.random).won()) lone++;
        }
        check("emboscada: 4 guardias ganan mas que una mula sola", won > 1300 && won < 1700 && lone < 400, won, lone);
        // scouting
        Bands.Band b = Bands.create(level, new BlockPos(60, 70, 60), Bands.Kind.BANDITS, Bands.Culture.FOREST);
        String report = Missions.report(level, A, "Ojo", new BlockPos(40, 0, 40)).getString();
        check("explorar: el informe nombra a la banda y queda conocida", report.contains(b.name) && b.known.contains(A), report);
        Bands.Book bb = Bands.Book.load(Bands.Book.get(level).save(new CompoundTag(), level.registryAccess()), level.registryAccess());
        check("bandas: se guardan y se leen", bb.bands.get(b.id) != null && bb.bands.get(b.id).name.equals(b.name) && bb.bands.get(b.id).known.contains(A));
        long now = level.getGameTime();
        check("bandas: hostil sin tregua, no con tregua", b.hostileTo(A, now) && Boolean.TRUE.equals(Bands.hostile(level, b.id, A)));
        b.truce.put(A, now + 1000L);
        check("bandas: la tregua vale", Boolean.FALSE.equals(Bands.hostile(level, A, b.id)) && Bands.hostile(level, A, B) == null);
        Bands.Book.get(level).bands.remove(b.id);
        for (Bands.Culture c : Bands.Culture.values()) check("cultura con nombre: " + c, !Bands.create(level, at, Bands.Kind.MILITIA, c).name.isEmpty());
        Bands.Book.get(level).bands.clear();
        Chronicle.add(level, "truce", "A", "B");
        check("cronica: guarda y lee", !Chronicle.Book.load(Chronicle.Book.get(level).save(new CompoundTag(), level.registryAccess()), level.registryAccess()).entries.isEmpty());
        Guard hero = guard(level, at, A);
        hero.setCustomName(net.minecraft.network.chat.Component.literal("Teo"));
        for (int i = 0; i < 5; i++) Chronicle.deed(level, hero, "arena");
        check("titulo: al tercer triunfo, una sola vez", hero.getName().getString().startsWith("Teo ") && hero.getName().getString().length() < 24, hero.getName().getString());
        hero.discard();
    }

    /** Mods of the pack that could break the rules of the Tribute; nothing to check without them. */
    private void others(ServerLevel level, FakePlayer p, BlockPos at) {
        if (net.neoforged.fml.ModList.get().isLoaded("sophisticatedbackpacks")) {
            try {
                Object server = Class.forName("net.p3pp3rf1y.sophisticatedbackpacks.Config").getField("SERVER").get(null), rule = server.getClass().getField("disallowedItems").get(server);
                var no = rule.getClass().getMethod("isItemDisallowed", net.minecraft.world.item.Item.class);
                check("mochila de Sophisticated: el Tributo no entra (el pan si)", (boolean) no.invoke(rule, ModItems.TRIBUTE.get()) && !(boolean) no.invoke(rule, Items.BREAD));
            } catch (ReflectiveOperationException e) {
                lines.add("FAIL Sophisticated: " + e);
            }
        }
        if (!net.neoforged.fml.ModList.get().isLoaded("carryon")) return;
        try {
            BlockPos q = at.offset(-6, 0, -6);
            level.setBlockAndUpdate(q, ModBlocks.SEALED_TRIBUTE.get().defaultBlockState());
            ((SealedTributeBlock.Crate) level.getBlockEntity(q)).set(49);
            p.setPos(Vec3.atBottomCenterOf(q.offset(1, 0, 0)));
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            Object data = Class.forName("tschipp.carryon.common.carry.CarryOnDataManager").getMethod("getCarryData", net.minecraft.world.entity.player.Player.class).invoke(null, p);
            p.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, ItemStack.EMPTY);
            p.tickCount = 7;
            data.getClass().getMethod("setKeyPressed", boolean.class).invoke(data, true);
            Class.forName("tschipp.carryon.common.carry.CarryOnDataManager").getMethod("setCarryData", net.minecraft.world.entity.player.Player.class, data.getClass()).invoke(null, p, data);
            p.tickCount = 23; // Carry On refuses twice in one tick
            Class<?> pick = Class.forName("tschipp.carryon.common.carry.PickupHandler"), put = Class.forName("tschipp.carryon.common.carry.PlacementHandler");
            Object ok = pick.getMethod("tryPickUpBlock", net.minecraft.server.level.ServerPlayer.class, BlockPos.class, net.minecraft.world.level.Level.class, java.util.function.BiFunction.class).invoke(null, p, q, level, null);
            boolean clean = level.getBlockState(q).isAir() && loose(level, q) == 0;
            p.tickCount = 40;
            put.getMethod("tryPlaceBlock", net.minecraft.server.level.ServerPlayer.class, BlockPos.class, Direction.class, java.util.function.BiFunction.class).invoke(null, p, q.offset(1, -1, 1), Direction.UP, null);
            int amount = level.getBlockEntity(q.offset(1, 0, 1)) instanceof SealedTributeBlock.Crate c ? c.amount : -1;
            check("Carry On: levanta la carga, no suelta nada y al ponerla siguen los 49", Boolean.TRUE.equals(ok) && clean && amount == 49, ok, clean, amount);
            for (BlockPos x : List.of(q, q.offset(1, 0, 1))) if (level.getBlockEntity(x) instanceof SealedTributeBlock.Crate c) {
                c.amount = 0;
                level.removeBlock(x, false);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            lines.add("FAIL Carry On: " + e + " " + e.getCause());
        }
        p.setPos(Vec3.atBottomCenterOf(at.offset(1, 0, 0)));
    }

    private static float hit(ServerLevel level, Guard g, Husk h) {
        h.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000.0D);
        h.setHealth(1000.0F);
        h.invulnerableTime = 0;
        h.hurt(level.damageSources().mobAttack(g), 10.0F);
        return 1000.0F - h.getHealth();
    }

    private static final Bands.Culture[] ALL = Bands.Culture.values();

    private void factions(ServerLevel level) {
        Bands.Book book = Bands.Book.get(level);
        BlockPos far = new BlockPos(9000, 90, 9000);
        Bands.Band bandits = Bands.create(level, far, Bands.Kind.BANDITS, Bands.Culture.FOREST), rebels = Bands.create(level, far.offset(300, 0, 0), Bands.Kind.GUERRILLA, Bands.Culture.WILD),
                other = Bands.create(level, far.offset(0, 0, 300), Bands.Kind.BANDITS, Bands.Culture.SNOW), militia = Bands.create(level, far.offset(600, 0, 0), Bands.Kind.MILITIA, Bands.Culture.PLAINS);
        check("facciones: distinta clase, enemigas; misma clase, no", Boolean.TRUE.equals(Bands.hostile(level, bandits.id, rebels.id)) && Boolean.FALSE.equals(Bands.hostile(level, bandits.id, other.id))
                && Boolean.TRUE.equals(Bands.hostile(level, militia.id, bandits.id)));
        Bands.Band town = Bands.garrison(level, book, bandits, far.offset(400, 0, 400));
        long now = level.getServer().overworld().getGameTime();
        check("facciones: la guarnicion es hostil como su banda", Bands.hostileTo(book, town, A, now) && Boolean.FALSE.equals(Bands.hostile(level, town.id, bandits.id)));
        bandits.truce.put(A, now + 1000L);
        check("facciones: y respeta su tregua", !Bands.hostileTo(book, town, A, now));
        militia.ally.put(A, now + 100000L);
        CompoundTag someone = new CompoundTag();
        someone.putString("id", "minecraft:villager");
        bandits.captives.add(someone);
        book.towns.add(new Bands.Town("minecraft:overworld", far));
        Bands.Book again = Bands.Book.load(book.save(new CompoundTag(), level.registryAccess()), level.registryAccess());
        check("facciones: aldeas, alianzas y cautivos se guardan", bandits.id.equals(again.bands.get(town.id).parent) && again.towns.contains(new Bands.Town("minecraft:overworld", far))
                && again.bands.get(militia.id).ally.containsKey(A) && again.bands.get(bandits.id).captives.size() == 1);
        check("facciones: siempre hay enemigos cerca, y una milicia como mucho", Bands.next(List.of(), level.random) == Bands.Kind.BANDITS && Bands.next(List.of(Bands.Kind.MILITIA), level.random) == Bands.Kind.BANDITS
                && Bands.next(List.of(Bands.Kind.BANDITS, Bands.Kind.MILITIA), level.random) == Bands.Kind.GUERRILLA && Bands.next(List.of(Bands.Kind.BANDITS, Bands.Kind.GUERRILLA), level.random) == Bands.Kind.MILITIA);
        bandits.power = 4;
        Bands.battle(level, book, rebels, bandits);
        check("facciones: los cautivos pasan al vencedor", rebels.captives.size() == 1);
        rebels.captives.clear();
        check("facciones: la vencida desaparece y su aldea cambia de dueno", !book.bands.containsKey(bandits.id) && rebels.id.equals(town.parent) && town.kind == Bands.Kind.GUERRILLA);
        rebels.power = 20;
        book.towns.clear();
        book.towns.add(new Bands.Town("minecraft:overworld", far.offset(-300, 0, -300)));
        for (int i = 0; i < 40 && book.bands.values().stream().filter(b -> rebels.id.equals(b.parent)).count() < 2; i++) {
            rebels.power = 20; // battles on the way cost it people
            other.power = 9;
            Bands.politics(level.getServer(), book);
        }
        check("facciones: una fuerte toma una aldea libre, y solo una vez", book.bands.values().stream().filter(b -> b.parent != null && b.pos.closerThan(far.offset(-300, 0, -300), 60.0D)).count() == 1);
        for (Bands.Band b : List.copyOf(book.bands.values())) if (b != militia) book.bands.remove(b.id);
        book.bands.put(militia.id, militia);
        militia.power = 6;
        // what each culture builds
        for (int i = 0; i < ALL.length; i++) {
            BlockPos c = new BlockPos(-46 + i * 26, Y, 76);
            BlockPos top = Camps.build(level, ALL[i], c, 14);
            int blocks = 0;
            for (BlockPos q : BlockPos.betweenClosed(c.offset(-12, 0, -12), c.offset(12, 9, 12))) if (!level.getBlockState(q).isAir()) blocks++;
            check("base " + ALL[i] + ": cerca, tiendas y torre", top != null && blocks > 90 && level.getBlockState(top).isAir() && !level.getBlockState(top.below()).isAir(), top, blocks);
        }
        // a villager taken and put in a cage is the same one
        BlockPos hut = new BlockPos(-46, Y, 10);
        AbstractVillager v = Captives.person(level);
        v.moveTo(hut.getX() + 0.5D, Y, hut.getZ() + 0.5D);
        level.addFreshEntity(v);
        UUID id = v.getUUID();
        CompoundTag tag = Captives.take(level, hut, camp1);
        boolean gone = v.isRemoved() && level.getEntity(id) == null;
        check("cautivo: se lo llevan sin copiarlo", tag != null && gone, tag != null, gone);
        BlockPos cage = new BlockPos(-20, Y, 10);
        captiveId = id;
        Kit.later(level.getServer(), 5, () -> Captives.cage(level, cage, tag, camp1));
    }

    private final UUID camp1 = new UUID(77L, 1L);
    private UUID captiveId;
    private Guard rescuer;
    private double cart = -1.0D, freed = -1.0D;

    // ==== Over time ====

    private void begin(ServerLevel level) {
        from = Markets.Book.get(level).add(A, "minecraft:overworld", new BlockPos(0, Y, 0), "Uno");
        to = Markets.Book.get(level).add(A, "minecraft:overworld", new BlockPos(70, Y, 0), "Dos");
        // a caravan somebody watches all the way
        Kit.TEST_EYES.add(new Vec3(35, Y, 0));
        e1 = guard(level, new BlockPos(2, Y, 2), A);
        e2 = guard(level, new BlockPos(2, Y, -2), A);
        hidden = e2.getUUID();
        road = Caravans.create(level, A, from, to, 100);
        Caravans.enlist(road, e1);
        Caravans.enlist(road, e2);
        Caravans.show(level, road, from.at());
        // one that is robbed
        robbed = Caravans.create(level, A, from, to, 60);
        Caravans.show(level, robbed, new Vec3(20, Y, 30));
        // one that nobody sees, far away
        Markets.Market far1 = Markets.Book.get(level).add(A, "minecraft:overworld", new BlockPos(5000, 80, 5000), "Lejos"), far2 = Markets.Book.get(level).add(A, "minecraft:overworld", new BlockPos(5120, 80, 5000), "Mas lejos");
        quiet = Caravans.create(level, A, far1, far2, 33);
        Guard walker = guard(level, new BlockPos(-20, Y, 20), A);
        Travel.setBusy(walker, "caravan:" + quiet.id);
        CompoundTag t = Travel.pack(walker);
        quiet.stored.add(t);
        check("viaje: empacar un guardia no lo mata ni lo olvida", t != null && walker.isRemoved());
        // engineers: a gap of 5 at x 100..104, from x 99 to x 105
        for (int x = 100; x <= 104; x++) for (int z = -3; z <= 3; z++) for (int y = Y - 1; y >= Y - 1; y--) level.setBlockAndUpdate(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState());
        builder = guard(level, new BlockPos(96, Y, 1), A);
        // a pit of dirt, 2 deep, with an engineer in it and its post outside
        for (int x = 119; x <= 123; x++) for (int z = -2; z <= 2; z++) for (int y = Y; y <= Y + 1; y++) {
            boolean hole = x == 121 && z == 0;
            level.setBlockAndUpdate(new BlockPos(x, y, z), hole ? Blocks.AIR.defaultBlockState() : Blocks.DIRT.defaultBlockState());
        }
        pit = guard(level, new BlockPos(121, Y, 0), A);
        // missions
        home = new BlockPos(-30, Y, 40);
        burner = guard(level, home.offset(1, 0, 1), A);
        thief = guard(level, home.offset(-1, 0, 1), A);
        kidnapper = guard(level, home.offset(0, 0, 2), A);
        for (int y = 0; y < 3; y++) level.setBlockAndUpdate(new BlockPos(0, Y + y, 60), Blocks.OAK_PLANKS.defaultBlockState());
        chest = new BlockPos(0, Y, 45);
        level.setBlockAndUpdate(chest, Blocks.CHEST.defaultBlockState());
        ((Container) level.getBlockEntity(chest)).setItem(3, new ItemStack(Items.DIAMOND, 7));
        level.setBlockAndUpdate(home.offset(3, 0, 0), Blocks.CHEST.defaultBlockState());
        Entity v = EntityType.byString("mca:male_villager").map(x -> (Entity) x.create(level)).orElseGet(() -> EntityType.VILLAGER.create(level));
        v.moveTo(-5.5D, Y, 35.5D);
        level.addFreshEntity(v);
        victim = (AbstractVillager) v;
        rescuer = guard(level, new BlockPos(-40, Y, 2), A);
        // the camp, away from everything, with a guard of ours in front
        Bands.Band b = Bands.create(level, new BlockPos(170, Y, 60), Bands.Kind.BANDITS, Bands.Culture.PLAINS);
        b.power = 5;
        b.treasury = 60;
        camp = b;
        check("campamento: se levanta con su gente y su tesoro", Bands.place(level, Bands.Book.get(level), b) && b.members.size() == 5, b.members.size());
        int stored = 0;
        for (BlockPos q : BlockPos.betweenClosed(b.pos.offset(-8, -2, -8), b.pos.offset(8, 3, 8))) if (level.getBlockEntity(q) instanceof Container c) stored += c.countItem(ModItems.TRIBUTE.get());
        check("campamento: el cofre guarda 21 y el resto espera", stored == 21 && b.treasury == 39, stored, b.treasury);
    }

    private void arm(ServerLevel level) {
        hand(e1, Items.IRON_SWORD, ItemStack.EMPTY);
        hand(e2, Items.IRON_SWORD, ItemStack.EMPTY);
        hand(rescuer, Items.IRON_SWORD, ItemStack.EMPTY);
        Missions.send(level, A, Missions.Type.RESCUE, new BlockPos(-23, Y, 13), captiveId, new BlockPos(-46, Y, 0), List.of(rescuer));
        hand(builder, Items.IRON_SHOVEL, ItemStack.EMPTY);
        hand(pit, Items.IRON_SHOVEL, ItemStack.EMPTY);
        for (Guard g : List.of(burner, thief, kidnapper)) hand(g, Items.IRON_SWORD, ItemStack.EMPTY);
        List<BlockPos> plan = Engineers.gap(level, new BlockPos(98, Y, 0), Direction.EAST);
        check("ingeniero: mide el hueco (5 x 2)", plan.size() == 10, plan.size());
        check("ingeniero: sin otro lado no hay puente", Engineers.gap(level, new BlockPos(199, Y, 0), Direction.EAST).isEmpty());
        Engineers.testJob(level, builder, plan, false);
        net.hfstack.rallyguard.order.GuardModes.postAndMove(pit, new Vec3(130.5D, Y, 0.5D), 1.0D);
        Missions.send(level, A, Missions.Type.BURN, new BlockPos(0, Y, 60), null, home, List.of(burner));
        Missions.send(level, A, Missions.Type.LOOT, chest, null, home, List.of(thief));
        Missions.send(level, A, Missions.Type.KIDNAP, victim.blockPosition(), victim.getUUID(), home, List.of(kidnapper));
        Entity mule = level.getEntity(robbed.mule);
        BlockPos where = mule.blockPosition();
        mule.hurt(level.damageSources().generic(), 1000.0F);
        int got = 0;
        for (BlockPos q : BlockPos.betweenClosed(where.offset(-4, -2, -4), where.offset(4, 4, 4))) if (level.getBlockEntity(q) instanceof SealedTributeBlock.Crate c) got += c.amount;
        got += loose(level, where);
        check("caravana robada: la mula suelta los 60 exactos", got == 60 && !Caravans.Book.get(level).caravans.contains(robbed), got);
    }

    private boolean burning, rode, out;
    private double left = -1.0D;

    private void keep(ServerLevel level) {
        for (BlockPos q : BlockPos.betweenClosed(-2, Y, 58, 2, Y + 4, 62)) burning |= level.getBlockState(q).is(Blocks.FIRE);
        if (level.getEntity(road.mule == null ? camp1 : road.mule) instanceof Entity m) cart = Math.max(cart, Carts.behind(m));
        if (freed < 0.0D && level.getEntity(captiveId) instanceof LivingEntity c && !Captives.is(c)) freed = Kit.flat(c.position(), new Vec3(-45.5D, 0, 0.5D));
        rode |= victim.getVehicle() == kidnapper;
        out |= pit.isAlive() && Kit.flat(pit.position(), new Vec3(121.5D, 0, 0.5D)) > 3.0D;
        if (rode && !victim.isPassenger() && left < 0.0D) left = Kit.flat(victim.position(), Vec3.atCenterOf(home));
    }

    /** Half way: everybody looks away from the road for a while, then back. */
    private void hideAndShow(ServerLevel level) {
        if (Caravans.Book.get(level).caravans.contains(road)) {
            double at = road.done;
            Caravans.hide(level, road);
            check("caravana: al esconderse guarda a sus dos guardias", road.stored.size() == 2 && road.live.isEmpty() && level.getEntity(hidden) == null, road.stored.size(), at);
            Vec3 p = road.at(road.done);
            Caravans.show(level, road, new Vec3(p.x, Y, p.z));
            check("caravana: vuelve a aparecer con los mismos", road.live.contains(hidden) && level.getEntity(hidden) instanceof Guard, road.live.size());
        } else check("caravana: ya habia llegado a los 30 s", to.reserve(A) == 100, to.reserve(A), road.done);
    }

    private void middle(ServerLevel level) {
        // a raid against a defended headquarters
        for (int i = 0; i < 4; i++) {
            Guard g = guard(level, new BlockPos(150 + i, Y, -30), A);
            Kit.later(level.getServer(), 12, () -> hand(g, Items.DIAMOND_SWORD, new ItemStack(Items.SHIELD)));
            net.hfstack.rallyguard.contract.StanceRegistry.get(level).setStance(g.getUUID(), net.hfstack.rallyguard.contract.Stance.AGGRESSIVE);
            net.hfstack.rallyguard.order.GuardModes.postHere(g);
            raidMen.add(g);
        }
        raidMen.get(0).setLastHurtByMob(raidMen.get(1)); // as after a mate's stray arrow
        raidMen.get(0).setTarget(raidMen.get(1));
        check("un guardia no se vuelve contra un companero", raidMen.get(0).getTarget() == null);
        raidMen.get(0).setLastHurtByMob(null);
        level.setBlockAndUpdate(new BlockPos(150, Y, -28), Blocks.CHEST.defaultBlockState());
        ((Container) level.getBlockEntity(new BlockPos(150, Y, -28))).setItem(0, new ItemStack(ModItems.TRIBUTE.get(), 7));
        check("asalto: llega", Bands.raid(level, camp, A, new BlockPos(150, Y, -30)));
        check("asalto: la milicia aliada manda 4", Bands.helpers() == 4, Bands.helpers());
    }

    private String ours(ServerLevel level) {
        StringBuilder s = new StringBuilder();
        for (Guard g : raidMen) {
            Guard near = level.getEntitiesOfClass(Guard.class, g.getBoundingBox().inflate(40.0D), x -> net.hfstack.rallyguard.contract.GuardOwnership.isOwnedBy(x, camp.id)).stream()
                    .min(Comparator.comparingDouble(g::distanceToSqr)).orElse(null);
            s.append(Math.round(g.getX())).append(',').append(Math.round(g.getZ())).append(' ').append(Math.round(g.getHealth())).append(g.isAlive() ? "" : "+").append(g.getTarget() == null ? "-" : "*")
                    .append(Bands.why(g)).append(near == null ? "" : " cerca=" + Math.round(g.distanceTo(near)) + " hostil=" + net.hfstack.rallyguard.order.CommandTargeting.isHostileGuard(g, near)
                            + " acepta=" + net.hfstack.rallyguard.order.CommandTargeting.wouldAccept(g, near) + " ve=" + g.hasLineOfSight(near)).append("; ");
        }
        return s.toString();
    }

    private final List<Guard> raidMen = new ArrayList<>();

    private void results(ServerLevel level) {
        check("caravana vista: llega con los 100", to.reserve(A) == 100 && !Caravans.Book.get(level).caravans.contains(road), to.reserve(A), road.done, road.shown);
        check("caravana vista: su escolta queda libre alla", level.getEntity(hidden) instanceof Guard g && !Travel.busy(g) && g.position().distanceTo(to.at()) < 24.0D, level.getEntity(hidden));
        Markets.Market end = Markets.Book.get(level).named("Mas lejos");
        check("caravana sin nadie: llega como registro, sin cargar chunks", end.reserve(A) == 33 && !level.hasChunk(5060 >> 4, 5000 >> 4), end.reserve(A), quiet.done);
        check("caravana sin nadie: su guardia espera alla", Travel.Waiting.get(level).stops.stream().anyMatch(s -> s.pos().getX() == 5120));
        int planks = 0;
        for (BlockPos q : BlockPos.betweenClosed(100, Y - 1, -2, 104, Y - 1, 3)) if (level.getBlockState(q).is(ModBlocks.PONTOON.get())) planks++;
        check("ingeniero: puente de 10 tablas", planks == 10, planks);
        check("ingeniero: sale del pozo cavando", out, pit.position(), pit.isAlive(), pit.getHealth());
        check("mision quemar: hubo fuego y volvio", burning && !Travel.busy(burner) && Kit.flat(burner.position(), Vec3.atCenterOf(home)) < 8.0D, burning, burner.position());
        int diamonds = 0;
        for (BlockPos q : BlockPos.betweenClosed(home.offset(-5, -2, -5), home.offset(5, 3, 5))) if (level.getBlockEntity(q) instanceof Container c) diamonds += c.countItem(Items.DIAMOND);
        check("mision saquear: los 7 diamantes estan en casa", diamonds == 7 && ((Container) level.getBlockEntity(chest)).isEmpty(), diamonds);
        check("mision secuestrar: lo cargo y lo dejo en casa", rode && victim.isAlive() && left >= 0.0D && left < 8.0D, rode, left);
        check("mision rescatar: el cautivo llega a casa, libre y dejando Tributo", freed >= 0.0D && freed < 10.0D && !Travel.busy(rescuer), freed, rescuer.position());
        check("caravana: la carreta va detras de la mula", cart > 1.5D && cart < 4.0D, cart);
        long alive = raidMen.stream().filter(Guard::isAlive).count();
        int kept = ((Container) level.getBlockEntity(new BlockPos(150, Y, -28))).countItem(ModItems.TRIBUTE.get());
        check("asalto: termina; el Tributo queda entero o se lo llevan entero (vivos nuestros " + alive + ", queda " + kept + ")", Bands.raidsLeft() == 0 && (kept == 7 || kept == 0), alive, kept, Bands.raidState());
        // the end of the camp
        for (UUID id : List.copyOf(camp.members)) if (level.getEntity(id) instanceof Guard g) {
            g.invulnerableTime = 0;
            g.hurt(level.damageSources().indirectMagic(builder, builder), 10000.0F); // shields don't stop it
        }
        check("campamento: muertos todos, la banda se acaba", !Bands.Book.get(level).bands.containsKey(camp.id), camp.members.size());
    }

    private void finish(ServerLevel level) {
        for (String s : lines) LOG.info("[CAMPAIGN] {}", s);
        LOG.info("[CAMPAIGN] blancos entre companeros corregidos: {}", net.hfstack.rallyguard.event.GuardStanceHandler.mates);
        LOG.info("[CAMPAIGN] END {} pass, {} fail", lines.stream().filter(s -> s.startsWith("PASS")).count(), lines.stream().filter(s -> !s.startsWith("PASS")).count());
        tick = 1_000_000;
        level.getServer().halt(false);
    }
}
