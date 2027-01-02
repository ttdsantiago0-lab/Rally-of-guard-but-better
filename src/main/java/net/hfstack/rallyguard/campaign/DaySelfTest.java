package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.compat.Claims;
import net.hfstack.rallyguard.contract.DirectiveRegistry;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.contract.SquadRegistry;
import net.hfstack.rallyguard.contract.VeterancyRegistry;
import net.hfstack.rallyguard.faction.Culture;
import net.hfstack.rallyguard.friends.Mage;
import net.hfstack.rallyguard.friends.RareDeeds;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.power.Schools;
import net.hfstack.rallyguard.veterancy.RareTrait;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Development only ({@code -Drally.dayTest=true}): duties and the alarm, real spells, beds, the warning, claims, rare traits, the new buildings. */
public final class DaySelfTest {
    private static final Logger LOG = LoggerFactory.getLogger("Rally/Day");
    private static final boolean ON = Boolean.getBoolean("rally.dayTest");
    private static final UUID A = new UUID(99L, 1L), B = new UUID(99L, 2L);
    private static final int Y = 200;
    private static final BlockPos MAGES = new BlockPos(0, Y, 0), FORT = new BlockPos(0, Y, 120), HOME = new BlockPos(120, Y, 0), TRAITS = new BlockPos(240, Y, 120), ROW = new BlockPos(-110, Y, 0), CITY = new BlockPos(-120, Y, 130), GLYPHS = new BlockPos(0, Y, -190);
    private final List<String> lines = new ArrayList<>();
    private int tick;

    private void check(String what, boolean ok, Object... seen) {
        lines.add((ok ? "PASS " : "FAIL ") + what + (ok ? "" : " " + Arrays.toString(seen)));
    }

    private static Guard guard(ServerLevel level, BlockPos p, UUID owner, ItemStack main, ItemStack off) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, p, MobSpawnType.COMMAND);
        g.setOwnerId(owner);
        g.setPersistenceRequired();
        GuardModes.postHere(g);
        Kit.later(level.getServer(), 14, () -> {
            for (EquipmentSlot s : EquipmentSlot.values()) if (s.isArmor()) g.setItemSlot(s, ItemStack.EMPTY);
            g.setItemSlot(EquipmentSlot.MAINHAND, main);
            g.setItemSlot(EquipmentSlot.OFFHAND, off);
        });
        return g;
    }

    private static Mob husk(ServerLevel level, BlockPos p, double health) {
        Mob h = EntityType.HUSK.spawn(level, p, MobSpawnType.COMMAND);
        h.setPersistenceRequired();
        h.setBaby(false);
        h.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        h.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0D);
        h.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(0.0D);
        h.setHealth((float) health);
        return h;
    }

    private static void floor(ServerLevel level, BlockPos c, int rx, int rz, int air) {
        for (int x = -rx; x <= rx; x++) for (int z = -rz; z <= rz; z++) for (int y = -4; y < air; y++) level.setBlock(c.offset(x, y, z), (y >= 0 ? Blocks.AIR : y == -1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), 2);
    }

    private static void rank(ServerLevel level, Guard g, int rank) {
        VeterancyRegistry.Record r = Veterancy.edit(level, g.getUUID());
        r.rank = rank;
        r.xp = Veterancy.xpFor(rank) + 1;
    }

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (!ON || tick < 0) return;
        ServerLevel level = event.getServer().overworld();
        tick++;
        try {
            if (tick == 1) {
                for (BlockPos c : List.of(MAGES, FORT, HOME, TRAITS, ROW, CITY, GLYPHS)) for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) level.setChunkForced((c.getX() >> 4) + x, (c.getZ() >> 4) + z, true);
                event.getServer().tickRateManager().setTickRate(60.0F);
                level.setDayTime(4000L);
                WarRegistry.TEST_ONLINE.add(A);
                WarRegistry.TEST_ONLINE.add(B);
                WarRegistry.get(event.getServer()).set(A, B, WarRegistry.Relation.WAR);
            }
            if (tick == 40) for (BlockPos c : List.of(MAGES, FORT, HOME, TRAITS, ROW, CITY, GLYPHS)) floor(level, c, c == FORT || c == GLYPHS ? 68 : 50, c == FORT || c == GLYPHS ? 68 : 50, 22);
            mages(level);
            fort(level);
            home(level);
            traits(level);
            houses(level);
            shield(level);
        } catch (RuntimeException e) {
            LOG.error("[DAY]", e);
            lines.add("FAIL tick " + tick + " threw " + e);
            tick = 2400;
        }
        if (tick >= 2400) {
            for (String s : lines) LOG.info("[DAY] {}", s);
            LOG.info("[DAY] END {} pass, {} fail", lines.stream().filter(s -> s.startsWith("PASS")).count(), lines.stream().filter(s -> !s.startsWith("PASS")).count());
            tick = -1_000_000_000;
            event.getServer().halt(false);
        }
    }

    // ==== Spells ====

    private final Map<String, Mob> marks = new HashMap<>();
    private final Map<String, Guard> mages = new HashMap<>(), friends = new HashMap<>();
    private final Map<String, BlockPos> spots = new HashMap<>();
    private final Map<String, Integer> soil = new HashMap<>();

    @SubscribeEvent
    public void onHurt(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        if (ON && friends.containsValue(event.getEntity())) LOG.info("[DAY] amigo {} {} por {} de {} / {} en {}", tick, event.getNewDamage(), event.getSource().getMsgId(), event.getSource().getEntity(), event.getSource().getDirectEntity(), event.getEntity().blockPosition());
    }

    private static int solid(ServerLevel level, BlockPos c) {
        int n = 0;
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-4, -3, -4), c.offset(4, 6, 4))) n = n * 31 + Block.getId(level.getBlockState(q));
        return n;
    }

    private final Map<String, Map<BlockPos, net.minecraft.world.level.block.state.BlockState>> ground = new HashMap<>();

    private static Map<BlockPos, net.minecraft.world.level.block.state.BlockState> shot(ServerLevel level, BlockPos c) {
        Map<BlockPos, net.minecraft.world.level.block.state.BlockState> m = new HashMap<>();
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-4, -3, -4), c.offset(4, 6, 4))) m.put(q.immutable(), level.getBlockState(q));
        return m;
    }

    private void mages(ServerLevel level) {
        if (!Mage.knows()) return;
        List<String> names = Mage.names();
        if (tick == 60) for (int i = 0; i < names.size(); i++) {
            BlockPos p = i < 14 ? MAGES.offset(-44 + i % 7 * 14, 0, -40 + i / 7 * 30) : GLYPHS.offset(-44 + i % 7 * 14, 0, -56 + (i - 14) / 7 * 30);
            Guard g = guard(level, p, A, new ItemStack(ModItems.SCEPTRE.get()), ItemStack.EMPTY);
            rank(level, g, 5);
            mages.put(names.get(i), g);
            marks.put(names.get(i), husk(level, p.offset(0, 0, 9), 400.0D));
            Guard f = guard(level, p.offset(4, 0, 4), A, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY);
            friends.put(names.get(i), f);
            g.setNoAi(true);
            f.setNoAi(true);
        }
        if (tick == 100) for (String n : names) {
            spots.put(n, marks.get(n).blockPosition());
            soil.put(n, solid(level, spots.get(n)));
            ground.put(n, shot(level, spots.get(n)));
            if (n.equals("mend") || n.equals("ward")) friends.get(n).setHealth(4.0F);
            CommandTargeting.issue(mages.get(n), marks.get(n));
            check("hechizo de Ars " + n + ": sale", Mage.speak(level, mages.get(n), A, n));
        }
        if (tick == 104 || tick == 150) for (String n : names) if (!n.equals("mend") && !n.equals("ward") && tick == 150) {
            CommandTargeting.issue(mages.get(n), marks.get(n));
            Mage.speak(level, mages.get(n), A, n);
        }
        if (tick == 320) for (String n : names) {
            Mob h = marks.get(n);
            Guard f = friends.get(n);
            if (n.equals("mend")) check("hechizo de Ars mend: cura al herido", f.getHealth() > 4.0F, f.getHealth());
            else if (n.equals("ward")) check("hechizo de Ars ward: protege al herido", !f.getActiveEffects().isEmpty(), f.getActiveEffects());
            else check("hechizo de Ars " + n + ": hiere o frena", h.getHealth() < 400.0F || !h.getActiveEffects().isEmpty(), h.getHealth(), h.getActiveEffects(), h.position());
            LOG.info("[DAY] .. {} {} {}", n, 400.0F - h.getHealth(), h.getActiveEffects().stream().map(e -> e.getEffect().getRegisteredName()).toList());
            String cambio = n;
            ground.get(n).forEach((q, b) -> {
                if (level.getBlockState(q) != b) LOG.info("[DAY] .. {} cambia {} {} -> {}", cambio, q.subtract(spots.get(cambio)), b, level.getBlockState(q));
            });
            check("hechizo de Ars " + n + ": ni un bloque, ni un amigo", solid(level, spots.get(n)) == soil.get(n) && (n.equals("mend") || n.equals("ward") || f.getHealth() >= f.getMaxHealth()), solid(level, spots.get(n)) == soil.get(n), f.getHealth());
        }
        if (tick == 330) for (Guard g : mages.values()) Schools.set(g, Schools.School.STORM);
    }

    // ==== Duties ====

    private Bands.Band fort;
    private final Map<UUID, Vec3> was = new HashMap<>();
    private Guard intruder;

    private void fort(ServerLevel level) {
        if (tick == 60) {
            fort = Bands.create(level, FORT, Bands.Kind.BANDITS, Culture.PLAINS);
            fort.power = 16;
            Bands.place(level, Bands.Book.get(level), fort);
        }
        if (fort == null) return;
        List<Guard> men = fort.members.stream().map(level::getEntity).filter(e -> e instanceof Guard g && g.isAlive()).map(e -> (Guard) e).toList();
        if (tick == 200) {
            check("fortaleza: cada uno con su puesto", fort.posted && fort.posts.size() == 6 && count(men, Watch.Duty.WALL) >= 5 && count(men, Watch.Duty.GATE) == 2 && count(men, Watch.Duty.PATROL) >= 2 && count(men, Watch.Duty.ROUND) >= 1 && count(men, Watch.Duty.CHIEF) == 1, fort.posted, fort.posts.size(), men.stream().map(Watch::duty).toList());
            long up = men.stream().filter(g -> Watch.duty(g) == Watch.Duty.WALL && net.hfstack.rallyguard.combat.GuardPack.ammoFor(g.getMainHandItem()) != null).count(), all = men.stream().filter(g -> !g.isPassenger() && net.hfstack.rallyguard.combat.GuardPack.ammoFor(g.getMainHandItem()) != null).count();
            check("fortaleza: los que disparan, en la muralla", up >= Math.min(all, 6) && men.stream().filter(g -> Watch.duty(g) == Watch.Duty.WALL).allMatch(g -> g.getY() > Y + 3), up, all);
            for (Guard g : men) was.put(g.getUUID(), g.position());
        }
        if (tick > 200 && tick < 700 && tick % 50 == 0) LOG.info("[DAY] .. {} {} {}", tick, fort.pos, men.stream().filter(g -> Watch.duty(g) == Watch.Duty.PATROL).map(g -> String.format("%.0f,%.0f>%s %s", g.getX(), g.getZ(), CommandTargeting.postOf(g), g.getVehicle() == null ? "" : g.getVehicle().getType().toShortString())).toList());
        if (tick == 700) {
            check("fortaleza: la patrulla da la vuelta por fuera", men.stream().filter(g -> Watch.duty(g) == Watch.Duty.PATROL).allMatch(g -> was.containsKey(g.getUUID()) && g.position().distanceTo(was.get(g.getUUID())) > 6.0D && Kit.flat(g.position(), Vec3.atCenterOf(fort.pos)) > 17.0D), men.stream().filter(g -> Watch.duty(g) == Watch.Duty.PATROL).map(g -> g.position() + " " + was.get(g.getUUID())).toList());
            check("fortaleza: la ronda camina", men.stream().filter(g -> Watch.duty(g) == Watch.Duty.ROUND).anyMatch(g -> g.position().distanceTo(was.get(g.getUUID())) > 5.0D), men.stream().filter(g -> Watch.duty(g) == Watch.Duty.ROUND).map(g -> g.position() + " " + was.get(g.getUUID())).toList());
            intruder = guard(level, fort.pos.offset(0, 0, 32), A, new ItemStack(Items.IRON_SWORD), new ItemStack(Items.SHIELD));
            intruder.getAttribute(Attributes.MAX_HEALTH).setBaseValue(900.0D);
            intruder.setHealth(900.0F);
        }
        if (tick > 720 && tick < 1000 && tick % 20 == 0 && intruder.isAlive()) men.stream().filter(g -> Watch.duty(g) == Watch.Duty.GATE).findFirst().ifPresent(g -> CommandTargeting.issue(g, intruder));
        if (tick == 1000) {
            check("alarma: suena el cuerno", Watch.horns >= 1 && Watch.alarmed(level, fort.id), Watch.horns);
            long out = men.stream().filter(g -> Watch.duty(g) == Watch.Duty.YARD && Kit.flat(g.position(), Vec3.atCenterOf(fort.pos)) > 12.0D).count(), yard = count(men, Watch.Duty.YARD);
            check("alarma: los del patio salen", yard == 0 || out >= 1, out, yard, men.stream().filter(g -> Watch.duty(g) == Watch.Duty.YARD).map(Guard::position).toList());
            check("alarma: la muralla no se vacia", men.stream().filter(g -> Watch.duty(g) == Watch.Duty.WALL).filter(g -> g.getY() > Y + 3).count() >= 4, men.stream().filter(g -> Watch.duty(g) == Watch.Duty.WALL).map(Guard::position).toList());
            intruder.discard();
        }
        if (tick == 1980) check("alarma: pasada la alarma, cada uno a lo suyo", !Watch.alarmed(level, fort.id) && men.stream().filter(g -> Watch.duty(g) == Watch.Duty.YARD).allMatch(g -> Kit.flat(g.position(), Vec3.atCenterOf(fort.pos)) < 20.0D), men.stream().filter(g -> Watch.duty(g) == Watch.Duty.YARD).map(Guard::position).toList());
    }

    private static long count(List<Guard> men, Watch.Duty d) {
        return men.stream().filter(g -> Watch.duty(g) == d).count();
    }

    // ==== The headquarters ====

    private final List<Guard> house = new ArrayList<>();
    private int asleep;

    private void home(ServerLevel level) {
        if (tick == 60) {
            Grand.raise(level, HOME.offset(0, 0, 10), Hamlet.house(Culture.PLAINS, Hamlet.House.CUARTEL, Direction.NORTH, 5L), () -> {
            });
            HqRegistry.get(level).create(A, "Casa", Kit.dimension(level), HOME);
            for (int i = 0; i < 6; i++) {
                Guard g = guard(level, HOME.offset(i - 3, 0, -2), A, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY);
                SquadRegistry.get(level).assign(g.getUUID(), A, "Casa");
                house.add(g);
            }
            if (Claims.installed()) try {
                Object api = Class.forName("xaero.pac.common.server.api.OpenPACServerAPI").getMethod("get", net.minecraft.server.MinecraftServer.class).invoke(null, level.getServer());
                Object man = api.getClass().getMethod("getServerClaimsManager").invoke(api);
                for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) Class.forName("xaero.pac.common.server.claims.api.IServerClaimsManagerAPI").getMethod("claim", net.minecraft.resources.ResourceLocation.class, UUID.class, int.class, int.class, int.class, boolean.class)
                        .invoke(man, level.dimension().location(), A, -1, (HOME.getX() >> 4) + x, (HOME.getZ() >> 4) + z, false);
            } catch (ReflectiveOperationException e) {
                check("claims: se pueden poner en la prueba", false, e);
            }
        }
        if (tick == 100 && Claims.installed()) {
            check("claims: se sabe de quien es", A.equals(Claims.of(level, HOME)) && Claims.of(level, MAGES) == null, Claims.of(level, HOME), Claims.of(level, MAGES));
            check("claims: lo ajeno es ajeno", Claims.foreign(level, HOME, B) && !Claims.foreign(level, HOME, A));
        }
        if (tick == 1000) level.setDayTime(14000L);
        if (tick > 1000 && tick < 1700) asleep = Math.max(asleep, (int) house.stream().filter(LivingEntity::isSleeping).count());
        if (tick == 1700) {
            check("cuartel: de noche duermen en sus camas", asleep >= 2, asleep, house.stream().map(g -> g.position() + " " + net.hfstack.rallyguard.order.HqRelax.isRelaxed(g) + " " + Barracks.resting(g)).toList());
            check("cuartel: alguno queda de guardia", house.stream().anyMatch(g -> !g.isSleeping()));
            int before = Barracks.warnings;
            intruder = guard(level, HOME.offset(10, 0, 6), B, new ItemStack(Items.WOODEN_SWORD), ItemStack.EMPTY);
            Kit.later(level.getServer(), 5, () -> Barracks.watch(level, A, null));
            Kit.later(level.getServer(), 6, () -> check("territorio: avisa de los enemigos", Barracks.warnings > before, Barracks.warnings));
        }
        if (tick == 1760) {
            check("cuartel: con un enemigo cerca se levantan", house.stream().filter(Guard::isAlive).noneMatch(LivingEntity::isSleeping), house.stream().filter(LivingEntity::isSleeping).count());
            intruder.discard();
            level.setDayTime(4000L);
        }
    }

    // ==== Traits ====

    private final Map<RareTrait, Guard> rare = new HashMap<>();
    private Guard pupil, weak;
    private float before;

    private void traits(ServerLevel level) {
        RareTrait[] all = {RareTrait.DRAGONSLAYER, RareTrait.IRON_HEART, RareTrait.WEAPON_MASTER, RareTrait.INSTRUCTOR, RareTrait.GIANT_HUNTER, RareTrait.BREACHER, RareTrait.BAIT, RareTrait.WALL, RareTrait.ESCORT};
        if (tick == 60) {
            for (int i = 0; i < all.length; i++) {
                Guard g = guard(level, TRAITS.offset(-44 + i * 11, 0, 0), A, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY);
                Veterancy.grantRare(level, g, all[i]);
                rare.put(all[i], g);
            }
            rank(level, rare.get(RareTrait.INSTRUCTOR), 4);
            pupil = guard(level, rare.get(RareTrait.INSTRUCTOR).blockPosition().offset(3, 0, 0), A, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY);
            weak = guard(level, rare.get(RareTrait.BAIT).blockPosition().offset(3, 0, 0), A, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY);
            Guard e = rare.get(RareTrait.ESCORT);
            Guard w = guard(level, e.blockPosition().offset(2, 0, 2), A, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY);
            DirectiveRegistry d = DirectiveRegistry.get(level);
            try {
                for (var m : d.getClass().getMethods()) if (m.getName().equals("setWard") && m.getParameterCount() == 3) m.invoke(d, e.getUUID(), w.getUUID(), "x");
            } catch (ReflectiveOperationException ignored) {
            }
            friends.put("escoltado", w);
        }
        if (tick == 130) {
            check("corazon de hierro: tres corazones mas", rare.get(RareTrait.IRON_HEART).getMaxHealth() >= rare.get(RareTrait.BAIT).getMaxHealth() + 5.9F, rare.get(RareTrait.IRON_HEART).getMaxHealth());
            check("muro: no retrocede", rare.get(RareTrait.WALL).getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 0.99D);
            for (RareTrait t : new RareTrait[]{RareTrait.GIANT_HUNTER, RareTrait.WEAPON_MASTER, RareTrait.IRON_HEART}) {
                Mob h = husk(level, rare.get(t).blockPosition().offset(0, 0, 20), 300.0D);
                h.getAttribute(Attributes.ARMOR).setBaseValue(0.0D);
                h.hurt(level.damageSources().mobAttack(rare.get(t)), 20.0F);
                float took = 300.0F - h.getHealth(), want = t == RareTrait.GIANT_HUNTER ? 25.0F : t == RareTrait.WEAPON_MASTER ? 22.0F : 20.0F;
                check("rasgo " + t + ": pega lo suyo", Math.abs(took - want) < 0.6F, took);
                h.discard();
            }
            Guard d = rare.get(RareTrait.DRAGONSLAYER);
            before = d.getHealth();
            d.hurt(level.damageSources().inFire(), 4.0F);
            check("matadragones: el fuego le hace la mitad", before - d.getHealth() > 1.5F && before - d.getHealth() < 2.5F, before - d.getHealth());
            Mob h = husk(level, weak.blockPosition().offset(0, 0, 4), 50.0D);
            weak.setHealth(5.0F);
            h.setTarget(weak);
            CommandTargeting.issue(rare.get(RareTrait.BAIT), h);
            marks.put("bait", h);
        }
        if (tick > 130 && tick < 260 && tick % 20 == 0) {
            CommandTargeting.issue(rare.get(RareTrait.BAIT), marks.get("bait"));
            weak.setHealth(5.0F);
            if (RareDeeds.pulled == 0) marks.get("bait").setTarget(weak);
        }
        if (tick == 260) check("cebo: atrae al que iba por el herido", RareDeeds.pulled >= 1, marks.get("bait").getTarget());
        if (tick == 270) {
            Guard w = friends.get("escoltado"), e = rare.get(RareTrait.ESCORT);
            Mob h = husk(level, w.blockPosition().offset(0, 0, 10), 50.0D);
            before = e.getHealth();
            w.hurt(level.damageSources().mobAttack(h), 9.0F);
            check("escolta: recibe un tercio", RareDeeds.shared >= 1 && e.getHealth() < before, RareDeeds.shared, before, e.getHealth(), w.getHealth());
            h.discard();
        }
        if (tick == 900) {
            VeterancyRegistry.Record r = Veterancy.record(pupil);
            check("instructor: los novatos aprenden", RareDeeds.lessons >= 1 && r != null && r.xp > 0.0D, RareDeeds.lessons);
        }
    }

    // ==== The energy shield and the big bombs ====

    private Guard smith, sapper;
    private net.minecraft.server.level.ServerPlayer me;
    private BlockPos grid;

    private static Entity bomb(ServerLevel level, String id, BlockPos p, int fuse) {
        EntityType<?> t = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.parse(id));
        Entity e = t.create(level);
        e.setPos(Vec3.atBottomCenterOf(p));
        if (e instanceof net.minecraft.world.entity.item.PrimedTnt x) x.setFuse(fuse);
        else try {
            e.getClass().getMethod("setTNTFuse", int.class).invoke(e, fuse);
        } catch (ReflectiveOperationException ignored) {
        }
        level.addFreshEntity(e);
        return e;
    }

    private static ItemStack item(String id, int n) {
        return new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(id)), n);
    }

    private void shield(ServerLevel level) {
        boolean grids = Bulwark.installed(), lucky = ModList.get().isLoaded("luckytntmod");
        if (tick == 60) {
            smith = guard(level, CITY, A, new ItemStack(Items.IRON_SHOVEL), ItemStack.EMPTY);
            sapper = guard(level, CITY.offset(0, 0, -40), A, new ItemStack(Items.IRON_SHOVEL), new ItemStack(Items.TNT));
            me = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(A, "Prueba"));
        }
        if (tick == 100) {
            rank(level, smith, 5);
            rank(level, sapper, 2);
            bomb(level, "minecraft:tnt", CITY.offset(6, 0, -40), 200);
        }
        if (tick == 220) check("zapador: apaga la bomba encendida", Bulwark.defused >= 1, Bulwark.defused);
        if (tick == 230) {
            me.setPos(Vec3.atBottomCenterOf(CITY.offset(3, 0, -40)));
            me.setYRot(-90.0F);
            me.setXRot(8.0F);
            level.setBlockAndUpdate(CITY.offset(14, 0, -40), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(CITY.offset(14, 1, -40), Blocks.STONE.defaultBlockState());
            sapper.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, lucky ? item("luckytntmod:tnt_x5", 1) : new ItemStack(Items.TNT));
            check("zapador: acepta poner la bomba", Bulwark.demolish(me, sapper) > 0);
        }
        if (tick > 230 && tick <= 420 && tick % 10 == 0) LOG.info("[DAY] .. zapador {} {} puestas {} apagadas {} puesto {} bombas {}", tick, sapper.position(), Bulwark.planted, Bulwark.defused, sapper.getPatrolPos(), level.getEntitiesOfClass(net.minecraft.world.entity.item.PrimedTnt.class, sapper.getBoundingBox().inflate(20.0D)).stream().map(e -> e.position() + "/" + e.getFuse() + "/" + e.getOwner()).toList());
        if (tick == 420) check("zapador: la pone, la enciende y se va", Bulwark.planted >= 1 && sapper.isAlive() && sapper.distanceToSqr(Vec3.atCenterOf(CITY.offset(13, 0, -40))) > 100.0D, Bulwark.planted, sapper.isAlive(), sapper.blockPosition());
        if (!grids) return;
        try {
            if (tick == 110) {
                level.setBlockAndUpdate(CITY.offset(0, 0, 2), Blocks.CHEST.defaultBlockState());
                var chest = (net.minecraft.world.Container) level.getBlockEntity(CITY.offset(0, 0, 2));
                String[] parts = {"netherite_shield_grid", "shield_projector", "shield_stabilizer", "shield_generator", "shield_battery"};
                for (int i = 0; i < parts.length; i++) chest.setItem(i, item("shieldgrid:" + parts[i], i == 4 ? 3 : 1));
                chest.setItem(9, new ItemStack(Items.COAL, 64));
                me.setPos(Vec3.atBottomCenterOf(CITY.offset(0, 0, -2)));
                check("escudo: lo arma con las piezas del cofre", Bulwark.order(me, smith) > 0);
                for (BlockPos q : BlockPos.betweenClosed(CITY.offset(-9, -1, -9), CITY.offset(9, 2, 9))) if (net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(level.getBlockState(q).getBlock()).getPath().equals("netherite_shield_grid")) grid = q.immutable();
                check("escudo: esta puesto", grid != null);
            }
            if (grid == null) return;
            if (tick == 400) {
                LOG.info("[DAY] escudo: energia {} de {}, {} a {} rango {} {}", Bulwark.testEnergy(level, grid, -1), level.getBlockState(grid), smith.blockPosition(), grid, Veterancy.rank(smith), smith.getPersistentData());
                check("escudo: el ingeniero lo enciende", Bulwark.testEnergy(level, grid, -1) > 20, Bulwark.testEnergy(level, grid, -1));
                soil.put("city", solid(level, CITY.offset(30, 0, 0)));
                for (int i = 0; i < 3; i++) bomb(level, "minecraft:tnt", CITY.offset(30, 1, i), 30);
                Bulwark.testEnergy(level, grid, 1000);
            }
            if (tick == 480) {
                check("escudo: se traga TNT a 30 bloques", Bulwark.swallowed >= 3 && soil.get("city") == solid(level, CITY.offset(30, 0, 0)), Bulwark.swallowed);
                before = Bulwark.testEnergy(level, grid, 1400);
                if (lucky) {
                    bomb(level, "luckytntmod:tnt_x2000", CITY.offset(-30, 1, 0), 20);
                    bomb(level, "luckytntmod:nuclear_tnt", CITY.offset(0, 1, 30), 20);
                }
            }
            if (tick == 600 && lucky) {
                check("escudo: se traga TNT x2000 y la nuclear", Bulwark.swallowed >= 5 && level.getBlockState(CITY.offset(-30, -1, 0)).is(Blocks.GRASS_BLOCK) && level.getBlockState(CITY.offset(0, -1, 30)).is(Blocks.GRASS_BLOCK), Bulwark.swallowed, Bulwark.testEnergy(level, grid, -1));
                Bulwark.testEnergy(level, grid, 200);
                bomb(level, "luckytntmod:tnt_x100", CITY.offset(-45, 1, 0), 60);
                bomb(level, "luckytntmod:tnt_x500", CITY.offset(-45, 1, 8), 60);
            }
            if (tick == 620 && lucky) check("escudo: sin energia la grande pasa", Bulwark.failed >= 1, Bulwark.failed, Bulwark.swallowed, Bulwark.testEnergy(level, grid, -1));
        } catch (ReflectiveOperationException e) {
            check("escudo: " + e, false);
        }
    }

    // ==== Houses ====

    private int up;

    private void houses(ServerLevel level) {
        Hamlet.House[] k = Hamlet.House.values();
        if (tick == 60) for (int i = 0; i < k.length; i++) Grand.raise(level, ROW.offset(-42 + i % 7 * 14, 0, -20 + i / 7 * 24), Hamlet.house(Culture.PLAINS, k[i], Direction.NORTH, i * 977L + 3L), () -> up++);
        if (tick == 700) {
            check("modulos: todos se levantan", up == k.length, up);
            long a = Hamlet.house(Culture.PLAINS, Hamlet.House.CASA, Direction.NORTH, 11L).blocks.hashCode();
            check("modulos: no hay dos iguales", java.util.stream.LongStream.range(1, 9).map(s -> Hamlet.house(Culture.PLAINS, Hamlet.House.CASA, Direction.NORTH, s).blocks.hashCode()).distinct().count() >= 5, a);
            BlockPos b = ROW.offset(-42 + 8 % 7 * 14, 0, -20 + 24);
            int beds = 0;
            for (BlockPos q : BlockPos.betweenClosed(b.offset(-6, -1, -8), b.offset(6, 4, 8))) if (level.getBlockState(q).getBlock() instanceof BedBlock) beds++;
            check("cuartel: ocho camas", beds == 16, beds);
        }
    }
}
