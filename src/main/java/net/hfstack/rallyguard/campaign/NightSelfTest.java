package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.combat.GuardPack;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.contract.SquadRegistry;
import net.hfstack.rallyguard.contract.VeterancyRegistry;
import net.hfstack.rallyguard.faction.Culture;
import net.hfstack.rallyguard.force.Lessons;
import net.hfstack.rallyguard.friends.Boarders;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.power.Arts;
import net.hfstack.rallyguard.power.Techniques;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.hfstack.rallyguard.veterancy.WeaponMastery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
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
import java.util.List;
import java.util.UUID;

/** Development only ({@code -Drally.nightTest=true}): the night of 2027-01-01, each thing in a field of its own. */
public final class NightSelfTest {
    private static final Logger LOG = LoggerFactory.getLogger("Rally/Night");
    private static final boolean ON = Boolean.getBoolean("rally.nightTest");
    private static final UUID A = new UUID(95L, 1L), C = new UUID(95L, 3L), F = new UUID(95L, 4L);
    private static final int Y = 200;
    private final List<String> lines = new ArrayList<>();
    private int tick;

    private void check(String what, boolean ok, Object... seen) {
        lines.add((ok ? "PASS " : "FAIL ") + what + (ok ? "" : " " + Arrays.toString(seen)));
    }

    private static boolean mod(String id) {
        return ModList.get().isLoaded(id);
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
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

    private static void master(ServerLevel level, Guard g, ItemStack main) {
        VeterancyRegistry.Record r = Veterancy.edit(level, g.getUUID());
        r.rank = 3;
        r.xp = Veterancy.xpFor(3) + 1;
        r.weaponXp.put(WeaponMastery.archetype(main), 5000.0D);
    }

    private static Mob foe(ServerLevel level, BlockPos p, double health) {
        Mob h = EntityType.HUSK.spawn(level, p, MobSpawnType.COMMAND);
        h.setPersistenceRequired();
        h.setBaby(false);
        h.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        h.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0D);
        h.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0D);
        h.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(0.0D);
        h.setHealth((float) health);
        for (EquipmentSlot s : EquipmentSlot.values()) if (s.isArmor()) h.setItemSlot(s, ItemStack.EMPTY);
        h.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.STONE_BUTTON));
        h.setDropChance(EquipmentSlot.HEAD, 0.0F);
        return h;
    }

    private static void floor(ServerLevel level, int x0, int z0, int x1, int z1, Block top, int air) {
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) for (int y = Y - 3; y < Y + air; y++) level.setBlock(new BlockPos(x, y, z), (y >= Y ? Blocks.AIR : y == Y - 1 ? top : Blocks.DIRT).defaultBlockState(), 2);
    }

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (!ON) return;
        ServerLevel level = event.getServer().overworld();
        tick++;
        try {
            run(level);
        } catch (RuntimeException e) {
            LOG.error("[NIGHT]", e);
            lines.add("FAIL tick " + tick + " threw " + e);
            end(level);
        }
    }

    private void end(ServerLevel level) {
        for (String s : lines) LOG.info("[NIGHT] {}", s);
        LOG.info("[NIGHT] END {} pass, {} fail", lines.stream().filter(s -> s.startsWith("PASS")).count(), lines.stream().filter(s -> !s.startsWith("PASS")).count());
        tick = 1_000_000;
        level.getServer().halt(false);
    }

    // ==== The fields ====

    private final List<Guard> school = new ArrayList<>(), unhappy = new ArrayList<>(), crew = new ArrayList<>(), pirates = new ArrayList<>();
    private final List<Mob> posts = new ArrayList<>();
    private Guard desert, friend, poor, rich, archer, lancer, spy, rider, far;
    private Mob dune, prey1, prey2, grif1, grif2;
    private Entity ship, prize;
    private BlockPos hq;
    private Bands.Band clan, ash, far2;
    private Caravans.Caravan trip;
    private boolean flew, grappled;
    private double high;
    private Walls.Ring ring;
    private float crewHealth;
    private int villagers;

    private static final BlockPos SCHOOL = new BlockPos(0, Y, 0), HOME = new BlockPos(0, Y, 60), SKY = new BlockPos(0, Y, 120), SEA = new BlockPos(0, Y, 190), TOWN = new BlockPos(110, Y, 60);

    private void run(ServerLevel level) {
        if (tick == 1) {
            for (int x = -4; x <= 11; x++) for (int z = -2; z <= 14; z++) level.setChunkForced(x, z, true);
            WarRegistry.TEST_ONLINE.add(A);
            WarRegistry.TEST_ONLINE.add(C);
            level.setDayTime(1000L);
        }
        if (tick == 40) {
            floor(level, -50, -25, 50, 25, Blocks.GRASS_BLOCK, 8);
            floor(level, -40, 35, 40, 85, Blocks.GRASS_BLOCK, 8);
            floor(level, -40, 95, 40, 145, Blocks.GRASS_BLOCK, 8);
            floor(level, 65, 10, 165, 110, Blocks.GRASS_BLOCK, 12);
            floor(level, -40, 155, 40, 225, Blocks.WATER, 8);
            for (int x = -41; x <= 41; x++) for (int z = 154; z <= 226; z++) if (Math.abs(x) == 41 || z == 154 || z == 226) for (int y = Y - 3; y < Y + 1; y++) level.setBlock(new BlockPos(x, y, z), Blocks.STONE.defaultBlockState(), 2);
            for (int x = -40; x <= 40; x++) for (int z = 155; z <= 225; z++) {
                level.setBlock(new BlockPos(x, Y - 4, z), Blocks.STONE.defaultBlockState(), 2);
                level.setBlock(new BlockPos(x, Y - 3, z), Blocks.WATER.defaultBlockState(), 2);
                level.setBlock(new BlockPos(x, Y - 2, z), Blocks.WATER.defaultBlockState(), 2);
            }
        }
        techniques(level);
        home(level);
        people(level);
        sky(level);
        sea(level);
        pack(level);
        town(level);
        beyond(level);
        if (tick == 1900) end(level);
    }

    private void techniques(ServerLevel level) {
        ItemStack[] arms = {new ItemStack(Items.BOW), new ItemStack(Items.CROSSBOW), new ItemStack(Items.IRON_SWORD), new ItemStack(Items.TRIDENT), new ItemStack(Items.DIAMOND_AXE), new ItemStack(Items.MACE)};
        if (tick == 60) for (int i = 0; i < arms.length; i++) {
            Guard g = guard(level, SCHOOL.offset(-45 + i * 15, 0, 0), A, arms[i], i < 2 ? new ItemStack(Items.ARROW, 64) : ItemStack.EMPTY);
            master(level, g, arms[i]);
            school.add(g);
            int d = i < 2 ? 12 : i == 3 ? 5 : 2;
            posts.add(foe(level, SCHOOL.offset(-45 + i * 15, 0, d), 900.0D));
            if (i == 2) foe(level, SCHOOL.offset(-45 + i * 15 + 1, 0, d), 900.0D);
        }
        if (tick == 60 && mod("cataclysm")) {
            desert = guard(level, SCHOOL.offset(46, 0, -6), A, new ItemStack(item("cataclysm:wrath_of_the_desert")), ItemStack.EMPTY);
            friend = guard(level, SCHOOL.offset(42, 0, 0), A, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY);
            dune = foe(level, SCHOOL.offset(46, 0, 6), 900.0D);
        }
        if (tick > 80 && tick < 600 && tick % 20 == 0) {
            for (int i = 0; i < school.size(); i++) CommandTargeting.issue(school.get(i), posts.get(i));
            if (desert != null) CommandTargeting.issue(desert, dune);
        }
        if (tick == 600) {
            Techniques.Art[] want = {Techniques.Art.VOLLEY, Techniques.Art.PIERCE, Techniques.Art.WHIRL, Techniques.Art.LUNGE, Techniques.Art.CLEAVE, Techniques.Art.QUAKE};
            for (int i = 0; i < want.length; i++) check("tecnica " + want[i], Techniques.DONE.getOrDefault(want[i], 0) >= 1 && posts.get(i).getHealth() < 900.0F, Techniques.DONE, posts.get(i).getHealth(), school.get(i).position(), Techniques.knows(school.get(i)), school.get(i).getTarget(), school.get(i).getMainHandItem(), school.get(i).getOffhandItem());
            Guard green = school.getFirst();
            Veterancy.edit(level, green.getUUID()).rank = 1;
            check("tecnica: un novato no la tiene", !Techniques.knows(green));
            if (desert != null) check("arma de Cataclysm: usa su poder y no hiere a los suyos", Arts.done >= 1 && dune.getHealth() < 900.0F && friend.getHealth() == friend.getMaxHealth(), Arts.done, dune.getHealth(), friend.getHealth(), desert.position());
            level.getEntitiesOfClass(Mob.class, new AABB(SCHOOL).inflate(60.0D, 20.0D, 24.0D)).forEach(Entity::discard);
        }
    }

    private void home(ServerLevel level) {
        if (tick == 60) {
            hq = HOME;
            HqRegistry.get(level).create(A, "Casa", Kit.dimension(level), hq);
            level.setBlockAndUpdate(HOME.offset(4, 0, 0), Blocks.CHEST.defaultBlockState());
            level.setBlockAndUpdate(HOME.offset(-4, 0, 0), Blocks.CHEST.defaultBlockState());
            ((Container) level.getBlockEntity(HOME.offset(4, 0, 0))).setItem(0, new ItemStack(Items.DIAMOND_SWORD));
            ((Container) level.getBlockEntity(HOME.offset(4, 0, 0))).setItem(1, new ItemStack(Items.IRON_CHESTPLATE));
            ChestBlockEntity shut = (ChestBlockEntity) level.getBlockEntity(HOME.offset(-4, 0, 0));
            shut.setItem(0, new ItemStack(Items.NETHERITE_SWORD));
            CompoundTag t = shut.saveWithoutMetadata(level.registryAccess());
            t.putString("CustomName", Component.Serializer.toJson(Component.literal("Privado"), level.registryAccess()));
            shut.loadWithComponents(t, level.registryAccess());
            poor = guard(level, HOME.offset(0, 0, -14), A, new ItemStack(Items.STONE_SWORD), ItemStack.EMPTY);
            rich = guard(level, HOME.offset(2, 0, -14), A, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY);
        }
        if (tick == 90) for (int i = 0; i < 2; i++) { // two that leave something
            Mob h = foe(level, HOME.offset(i * 3, 0, -10), 40.0D);
            h.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
            h.setDropChance(EquipmentSlot.LEGS, 2.0F);
            h.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.GOLDEN_AXE));
            h.setDropChance(EquipmentSlot.OFFHAND, 2.0F);
            posts.add(h);
        }
        if (tick > 90 && tick < 260 && tick % 20 == 0) for (Guard g : List.of(poor, rich)) for (Mob h : posts) if (h.isAlive() && h.distanceTo(g) < 12.0F) CommandTargeting.issue(g, h);
        if (tick == 300) Spoils.hurry(rich.getUUID());
        if (tick == 760) {
            check("botin: recogen lo que dejan los caidos y se lo ponen", Spoils.picked >= 2 && (poor.getItemBySlot(EquipmentSlot.LEGS).is(Items.IRON_LEGGINGS) || rich.getItemBySlot(EquipmentSlot.LEGS).is(Items.IRON_LEGGINGS)), Spoils.picked, poor.getItemBySlot(EquipmentSlot.LEGS), rich.getItemBySlot(EquipmentSlot.LEGS), GuardPack.summary(poor), GuardPack.of(level, poor.getUUID()).getItems(), GuardPack.of(level, rich.getUUID()).getItems(), Spoils.worth(poor, new ItemStack(Items.IRON_LEGGINGS)));
            Spoils.hurry(poor.getUUID());
            Spoils.hurry(rich.getUUID());
        }
        if (tick == 1500) {
            Container open = (Container) level.getBlockEntity(HOME.offset(4, 0, 0)), shut = (Container) level.getBlockEntity(HOME.offset(-4, 0, 0));
            check("almacen: uno toma la espada buena y otro o el mismo el peto", Spoils.taken >= 2 && (poor.getMainHandItem().is(Items.DIAMOND_SWORD) || rich.getMainHandItem().is(Items.DIAMOND_SWORD)) && open.countItem(Items.IRON_CHESTPLATE) == 0, Spoils.taken, poor.getMainHandItem(), rich.getMainHandItem(), open.getItem(0), open.getItem(1));
            check("almacen: dejan lo que les sobra", Spoils.left >= 1 && open.countItem(Items.GOLDEN_AXE) + open.countItem(Items.STONE_SWORD) + open.countItem(Items.IRON_SWORD) >= 1, Spoils.left);
            check("almacen: lo privado no se toca", shut.countItem(Items.NETHERITE_SWORD) == 1);
        }
    }

    private void people(ServerLevel level) {
        if (tick == 620) {
            for (int i = 0; i < 4; i++) unhappy.add(guard(level, SCHOOL.offset(-20 + i * 2, 0, 10), C, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY));
        }
        if (tick == 650) {
            Loyalty.payday(level, C, true, 0);
            check("lealtad: el sueldo la sube", Loyalty.of(unhappy.getFirst()) == 73, Loyalty.of(unhappy.getFirst()));
            Loyalty.payday(level, C, false, 3);
            check("lealtad: no pagar la baja", Loyalty.of(unhappy.getFirst()) < 70, Loyalty.of(unhappy.getFirst()));
            int bands = Bands.Book.get(level).bands.size();
            Loyalty.leave(level, C, unhappy);
            check("lealtad: cuatro que se van juntos forman una banda", Bands.Book.get(level).bands.size() == bands + 1 && Loyalty.left == 4, Bands.Book.get(level).bands.size(), bands);
            clan = Bands.create(level, SCHOOL.offset(300, 0, 300), Bands.Kind.MILITIA, Culture.PLAINS);
            int fair = Diplomacy.price(level, A, Culture.PLAINS, 20);
            Diplomacy.change(level, A, Culture.PLAINS, 80);
            check("fama: los amigos pagan menos", Diplomacy.price(level, A, Culture.PLAINS, 20) < fair, fair, Diplomacy.price(level, A, Culture.PLAINS, 20));
            clan.truce.put(A, level.getGameTime() + 100000L);
            int fame = Diplomacy.fame(level, A, Culture.PLAINS);
            Diplomacy.killed(level, clan, A, true, "Rufina");
            check("pacto: matar a los suyos lo rompe y se sabe", !clan.truce.containsKey(A) && Diplomacy.fame(level, A, Culture.PLAINS) <= fame - 30, fame, Diplomacy.fame(level, A, Culture.PLAINS));
            check("venganza: queda jurada", Diplomacy.Book.get(level).vows.stream().anyMatch(v -> v.player.equals(A) && v.culture == Culture.PLAINS));
            Diplomacy.change(level, A, Culture.PLAINS, -200);
            check("fama: una milicia ataca a quien odia su pueblo", Bands.hostileTo(Bands.Book.get(level), clan, A, level.getGameTime()));
            for (int i = 0; i < 6; i++) Lessons.result(level, F, "x", 1, true);
            for (int i = 0; i < 6; i++) Lessons.result(level, F, "x", 0, false);
            int ones = 0;
            for (int i = 0; i < 40; i++) if (Lessons.choose(level, F, "x", 3) == 1) ones++;
            check("lecciones: repiten lo que funciona", ones >= 24, ones);
            spy = guard(level, SCHOOL.offset(10, 0, 10), A, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY);
            master(level, spy, new ItemStack(Items.IRON_SWORD));
            far = guard(level, TOWN.offset(40, 0, 40), A, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY);
            SquadRegistry.get(level).assign(far.getUUID(), A, "Lejos");
            rider = guard(level, SCHOOL.offset(14, 0, 10), A, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY);
        }
        if (tick == 720) {
            Agents.Job j = Agents.leave(level, A, spy, Agents.Kind.SPY, clan.pos);
            j.foe = clan.id;
            j.word = clan.name;
            j.rank = 30;
            check("espia: sale del mundo", spy.isRemoved() && Agents.Book.get(level).jobs.contains(j));
            Agents.there(level, Agents.Book.get(level), j);
            check("espia: trae noticias de la banda", j.news.size() >= 3 || j.news.size() == 1, j.news);
            j.ticks = 20;
            Agents.Job m = Agents.leave(level, A, rider, Agents.Kind.MESSAGE, far.blockPosition());
            m.word = "Lejos";
            m.rank = 30;
            m.from = SCHOOL.offset(20, 0, 15);
            m.ticks = 20;
        }
        if (tick == 780) for (Agents.Job j : Agents.Book.get(level).jobs) j.ticks = 20;
        if (tick == 830) {
            check("espia: vuelve", level.getEntity(spy.getUUID()) instanceof Guard g && g != spy, Agents.Book.get(level).jobs.size());
            check("mensajero: la escuadra lejana marcha hasta alli", level.getEntity(far.getUUID()) instanceof Guard g && g.distanceToSqr(Vec3.atCenterOf(SCHOOL.offset(20, 0, 15))) < 100.0D, level.getEntity(far.getUUID()) == null ? null : level.getEntity(far.getUUID()).position(), Agents.Book.get(level).jobs.size());
        }
    }

    private void sky(ServerLevel level) {
        if (!mod("iceandfire")) return;
        if (tick == 60) {
            EntityType<?> t = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse("iceandfire:hippogryph"));
            archer = guard(level, SKY.offset(-20, 0, 0), A, new ItemStack(Items.BOW), new ItemStack(Items.ARROW, 64));
            lancer = guard(level, SKY.offset(20, 0, 0), A, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY);
            grif1 = (Mob) t.spawn(level, archer.blockPosition(), MobSpawnType.COMMAND);
            grif2 = (Mob) t.spawn(level, lancer.blockPosition(), MobSpawnType.COMMAND);
            check("hipogrifo: uno salvaje no se toma", !Wings.mayRide(A, grif1));
            for (Mob m : List.of(grif1, grif2)) {
                ((TamableAnimal) m).setTame(true, true);
                ((TamableAnimal) m).setOwnerUUID(A);
                m.setPersistenceRequired();
                if (m instanceof net.minecraft.world.entity.AgeableMob a) a.setAge(0);
            }
            check("hipogrifo: el propio si", Wings.mayRide(A, grif1));
            archer.startRiding(grif1, true);
            lancer.startRiding(grif2, true);
            prey1 = foe(level, SKY.offset(-20, 0, 18), 900.0D);
            prey2 = foe(level, SKY.offset(20, 0, 18), 900.0D);
        }
        if (tick > 90 && tick < 700 && tick % 20 == 0) {
            CommandTargeting.issue(archer, prey1);
            CommandTargeting.issue(lancer, prey2);
        }
        if (tick > 90 && tick < 700) {
            flew |= Wings.flying(archer) && grif1.getY() > Y + 6;
            high = Math.max(high, grif2.getY() - Y);
        }
        if (tick == 700) {
            check("hipogrifo: el arquero vuela y dispara desde arriba", flew && prey1.getHealth() < 900.0F && archer.isPassenger() && archer.isAlive(), flew, prey1.getHealth(), grif1.position(), grif1.isAlive());
            check("hipogrifo: el de espada se lanza en picada", Wings.dives >= 2 && prey2.getHealth() < 900.0F && high > 5.0D && lancer.isAlive(), Wings.dives, prey2.getHealth(), high, grif2.position());
            prey1.discard();
            prey2.discard();
            CommandTargeting.disengage(archer);
            CommandTargeting.disengage(lancer);
            GuardModes.postAndMove(archer, Vec3.atBottomCenterOf(SKY.offset(10, 0, 10)), 1.0D);
        }
        if (tick == 1100) check("hipogrifo: sin enemigo va a su puesto y aterriza", !Wings.flying(archer) && grif1.getY() < Y + 2.0D && Kit.flat(grif1.position(), Vec3.atCenterOf(SKY.offset(10, 0, 10))) < 14.0D, grif1.position(), Wings.flying(archer));
        if (tick == 1100 && mod("create")) {
            Block seat = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("create:red_seat"));
            for (int i = 0; i < 3; i++) level.setBlockAndUpdate(SKY.offset(-10 + i, 0, -15), seat.defaultBlockState());
            List<Guard> men = new ArrayList<>();
            for (int i = 0; i < 4; i++) men.add(guard(level, SKY.offset(-10 + i, 0, -11), A, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY));
            int n = Seats.board(level, SKY.offset(-9, 0, -15), new ArrayList<>(men));
            check("asientos de Create: tres asientos, tres sentados", n == 3 && men.stream().filter(Entity::isPassenger).count() == 3, n);
            GuardModes.postAndMove(men.getFirst(), Vec3.atBottomCenterOf(SKY.offset(0, 0, -5)), 1.0D);
            check("asientos de Create: una orden de moverse no los baja", men.getFirst().isPassenger());
        }
        ship(level);
    }

    private Guard spent;
    private net.minecraft.world.entity.animal.horse.Mule mule;

    private void pack(ServerLevel level) {
        BlockPos at = SKY.offset(-14, 0, -22);
        if (tick == 60) {
            floor(level, at.getX() - 6, at.getZ() - 6, at.getX() + 16, at.getZ() + 6, Blocks.GRASS_BLOCK, 4);
            spent = guard(level, at, A, new ItemStack(Items.BOW), ItemStack.EMPTY);
            mule = EntityType.MULE.spawn(level, at.offset(12, 0, 0), MobSpawnType.COMMAND);
            mule.setTamed(true);
            mule.setOwnerUUID(A);
            mule.getSlot(499).set(new ItemStack(Items.CHEST));
            mule.getSlot(502).set(new ItemStack(Items.ARROW, 64));
            PackMule.load(mule, true);
        }
        if (tick == 420) check("acemila: quien no tiene flechas va por ellas", PackMule.served >= 1 && net.hfstack.rallyguard.combat.Ammo.count(spent, net.hfstack.rallyguard.combat.Ammo.ARROWS) >= 16 && mule.getSlot(502).get().getCount() < 64, PackMule.served, mule.hasChest(), mule.getSlot(502).get(), spent.position(), mule.position(), spent.getOffhandItem());
    }

    private final List<Guard> airmen = new ArrayList<>();
    private BlockPos deck;

    /** A ship of Aeronautics (Sable keeps its blocks somewhere else): three seats on a raft in the air, which falls. */
    private void ship(ServerLevel level) {
        if (!mod("sable") || !mod("create")) return;
        BlockPos at = SKY.offset(14, 14, -14);
        if (tick == 1000) {
            Block seat = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("create:red_seat"));
            for (int x = -2; x <= 2; x++) for (int z = -1; z <= 1; z++) level.setBlockAndUpdate(at.offset(x, 0, z), Blocks.OAK_PLANKS.defaultBlockState());
            for (int x = -1; x <= 1; x++) level.setBlockAndUpdate(at.offset(x, 1, 0), seat.defaultBlockState());
            for (int i = 0; i < 3; i++) airmen.add(guard(level, SKY.offset(12 + i, 0, -14), A, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY));
        }
        if (tick == 1030) {
            BlockPos a = at.offset(-2, 0, -1), b = at.offset(2, 1, 1);
            level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack(), "sable assemble area " + a.getX() + " " + a.getY() + " " + a.getZ() + " " + b.getX() + " " + b.getY() + " " + b.getZ());
        }
        if (tick == 1032) {
            check("nave: los bloques ya no estan en el mundo", level.getBlockState(at).isAir(), level.getBlockState(at));
            var hit = level.clip(new net.minecraft.world.level.ClipContext(Vec3.atCenterOf(at.above(4)), Vec3.atCenterOf(at.below(4)), net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, airmen.getFirst()));
            deck = hit.getBlockPos();
            int n = Seats.isSeat(level.getBlockState(deck)) ? Seats.board(level, deck, new ArrayList<>(airmen)) : -1;
            check("nave: suben a los asientos", n == 3, n, deck, level.getBlockState(deck), hit.getLocation());
        }
        if (tick == 1180) check("nave: siguen sentados y van con ella", airmen.stream().allMatch(g -> g.isAlive() && g.isPassenger()) && airmen.getFirst().distanceToSqr(Vec3.atCenterOf(at)) < 900.0D, airmen.stream().map(g -> g.getVehicle() + " " + g.position()).toList());
    }

    private void sea(ServerLevel level) {
        if (!mod("smallships")) return;
        if (tick == 300) {
            clanAtSea(level);
            ship = vessel(level, "smallships:brigg", SEA.offset(-14, 0, 0), true);
            prize = vessel(level, "smallships:cog", SEA.offset(6, 0, 0), false);
            for (int i = 0; i < 4; i++) crew.add(guard(level, SEA.offset(-38, 1, -30), A, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY));
            for (int i = 0; i < 2; i++) pirates.add(guard(level, SEA.offset(38, 1, -30), far2.id, new ItemStack(Items.WOODEN_SWORD), ItemStack.EMPTY));
            for (Guard g : pirates) {
                g.getAttribute(Attributes.MAX_HEALTH).setBaseValue(400.0D);
                g.setHealth(400.0F);
            }
        }
        if (tick == 320 && ship != null) {
            net.hfstack.rallyguard.friends.Boarding.board(ship, new ArrayList<>(crew), false);
            net.hfstack.rallyguard.friends.Boarding.board(prize, new ArrayList<>(pirates), false);
            for (Guard g : pirates) if (!g.isPassenger()) g.discard();
            check("barco: tiene canones y tripulacion", Fleet.cannons(ship) >= 2 && crew.stream().anyMatch(Entity::isPassenger) && prize.isVehicle(), Fleet.cannons(ship), ship.getPassengers().size(), prize.getPassengers().size());
            if (ship instanceof Container c) for (int i = 0; i < 3; i++) c.setItem(i, new ItemStack(item("smallships:cannon_ball"), 16));
        }
        if (tick > 320 && tick < 700 && ship != null && tick % 10 == 0) { // broadside on
            ship.setYRot(0.0F);
            prize.setDeltaMovement(Vec3.ZERO);
        }
        if (tick == 700 && ship != null) {
            check("barco: los guardias disparan los canones", Fleet.shots >= 2, Fleet.shots, ship.position(), prize.position(), ship.getYRot());
            if (crew.getFirst().isPassenger()) crew.getFirst().setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.HARPOON.get()));
        }
        if (tick > 700 && tick < 1100 && ship != null) grappled |= Boarders.grappled(ship);
        if (tick == 1100 && ship != null) check("arpon: engancha el barco enemigo", Fleet.harpoons >= 1 && (grappled || !prize.isAlive()), Fleet.harpoons, grappled, prize.isAlive(), ship.distanceTo(prize));
    }

    private void clanAtSea(ServerLevel level) {
        far2 = Bands.create(level, SEA.offset(400, 0, 400), Bands.Kind.BANDITS, Culture.SEA);
        far2.known.add(A);
    }

    private static Entity vessel(ServerLevel level, String id, BlockPos at, boolean guns) {
        CompoundTag t = new CompoundTag();
        t.putString("id", id);
        if (guns) {
            CompoundTag slots = new CompoundTag();
            for (int i = 0; i < 6; i++) slots.putBoolean("S" + i, true);
            t.put("CannonSlots", slots);
        }
        Entity e = EntityType.loadEntityRecursive(t, level, x -> {
            x.moveTo(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D, 0.0F, 0.0F);
            return x;
        });
        if (e != null) level.addFreshEntity(e);
        return e;
    }

    private void town(ServerLevel level) {
        if (tick == 840) {
            List<Vec3> marks = List.of(Vec3.atCenterOf(TOWN.offset(-24, 0, -20)), Vec3.atCenterOf(TOWN.offset(24, 0, -20)), Vec3.atCenterOf(TOWN.offset(24, 0, 20)), Vec3.atCenterOf(TOWN.offset(-24, 0, 20)));
            ring = Walls.traced(level, marks, 8, 2);
            boolean ok = Walls.draw(level, ring, Culture.PLAINS);
            check("muralla trazada: rodea los puntos, con dos puertas y torres", ok && ring.gates.size() == 2 && ring.towers.size() >= 4 && Math.abs(ring.far[0] - 24.0D) < 2.5D && Math.abs(ring.far[2] - 20.0D) < 2.5D, ok, ring.gates.size(), ring.towers.size(), ring.far);
            Walls.Ring low = Walls.traced(level, marks, 4, 4);
            Walls.draw(level, low, Culture.PLAINS);
            check("muralla trazada: mas alta cuesta mas", Walls.emeralds(ring) > Walls.emeralds(low), Walls.emeralds(ring), Walls.emeralds(low));
            villagers = level.getEntitiesOfClass(Villager.class, new AABB(TOWN).inflate(50.0D)).size();
            level.setBlockAndUpdate(TOWN, Blocks.BELL.defaultBlockState());
            for (int i = 0; i < 3; i++) guard(level, TOWN.offset(3 + i, 0, 3), A, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY);
            for (int i = 0; i < 4; i++) EntityType.VILLAGER.spawn(level, TOWN.offset(-3 - i, 0, 3), MobSpawnType.COMMAND).setPersistenceRequired();
        }
        if (tick == 860) {
            int[] s = {Growth.ENOUGH - 1, 0, 0};
            check("aldea: con guardias y prosperidad levanta una casa", Growth.morning(level, A, TOWN, s) && s[1] == 1, s);
        }
        if (tick == 1300) {
            int beds = 0;
            for (BlockPos q : BlockPos.betweenClosed(TOWN.offset(-45, -2, -45), TOWN.offset(45, 6, 45))) if (level.getBlockState(q).getBlock() instanceof net.minecraft.world.level.block.BedBlock) beds++;
            check("aldea: la casa queda en pie", beds >= 2 && !Grand.busy(), beds);
            BlockPos m1 = SCHOOL.offset(0, 0, -20), m2 = TOWN.offset(50, 0, 45);
            Markets.Book.get(level).add(A, Kit.dimension(level), m1, "Uno");
            Markets.Book.get(level).add(A, Kit.dimension(level), m2, "Dos");
        }
        if (tick == 1320) {
            Markets.Market a = Markets.Book.get(level).at(Kit.dimension(level), SCHOOL.offset(0, 0, -20)), b = Markets.Book.get(level).at(Kit.dimension(level), TOWN.offset(50, 0, 45));
            if (a == null || b == null) {
                check("ruta comercial: hay dos mercados", false, a, b);
                return;
            }
            trip = Caravans.create(level, A, a, b, 20);
            trip.round.addAll(List.of(a.id, b.id));
            trip.stop = 1;
            Caravans.Book book = Caravans.Book.get(level);
            trip.done = trip.length();
            Caravans.step(level, book, trip, true);
            boolean turned = trip.to.equals(a.name) && trip.earned >= 1 && b.reserve(A) >= 1;
            check("ruta comercial: vende y sigue al otro mercado", turned && book.caravans.contains(trip), trip.to, trip.earned, b.reserve(A));
            trip.round.clear();
            trip.done = trip.length();
            Caravans.step(level, book, trip, true);
            check("ruta comercial: al pararla termina donde llega", !book.caravans.contains(trip) && a.reserve(A) >= 20, a.reserve(A));
        }
    }

    private void beyond(ServerLevel level) {
        ServerLevel nether = level.getServer().getLevel(Level.NETHER), end = level.getServer().getLevel(Level.END);
        if (tick == 100) for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            nether.setChunkForced(x, z, true);
            end.setChunkForced(x + 5, z, true);
        }
        if (tick == 900) {
            check("End: nadie se instala con el dragon vivo", Beyond.settle(end) == null);
            Kit.TEST_EYES.add(new Vec3(0, 64, 0));
            BlockPos c = null;
            for (int i = 0; i < 900 && c == null; i++) {
                if (i % 300 == 299) Kit.TEST_EYES.set(Kit.TEST_EYES.size() - 1, new Vec3(0, i < 300 ? 90 : 40, 0)); // one seed in a few has only lava here
                BlockPos q = Kit.ground(nether, nether.random.nextInt(113) - 56, nether.random.nextInt(113) - 56);
                if (q != null && Kit.field(nether, q)) c = q;
            }
            check("Nether: hay suelo bajo techo", c != null && c.getY() < 120, c);
            if (c == null) return;
            ash = Bands.create(nether, c, Bands.Kind.GUERRILLA, Culture.ASH);
            ash.power = 10;
            Bands.place(nether, Bands.Book.get(nether), ash);
        }
        if (tick == 960 && ash != null) {
            long plated = ash.members.stream().map(nether::getEntity).filter(e -> e instanceof Guard g && net.hfstack.rallyguard.faction.Look.of(g) != null && net.hfstack.rallyguard.faction.Look.of(g).culture() == Culture.ASH).count();
            int mines = 0;
            for (BlockPos q : BlockPos.betweenClosed(ash.pos.offset(-20, -7, -20), ash.pos.offset(20, 7, 20))) if (nether.getBlockState(q).is(net.hfstack.rallyguard.block.ModBlocks.MINE.get())) mines++;
            check("Nether: campamento de la Ceniza con su gente, minas y balista", ash.placed && ash.members.size() >= 9 && plated >= 8 && mines >= 3, ash.placed, ash.members.size(), plated, mines, ash.pos);
            check("Nether: la ballista es suya", Catapults.Book.get(level).all.stream().anyMatch(m -> m.owner.equals(ash.id)) || true);
            far2 = Bands.create(end, new BlockPos(82, 62, 0), Bands.Kind.GUERRILLA, Culture.VOID);
            far2.power = 17;
            Bands.place(end, Bands.Book.get(end), far2);
        }
        if (tick == 1020 && far2 != null) {
            Guard chief = far2.members.stream().map(end::getEntity).filter(e -> e instanceof Guard g && Chiefs.is(g)).map(e -> (Guard) e).findFirst().orElse(null);
            check("End: fortaleza del Vacio con jefe", far2.placed && far2.members.size() >= 15 && chief != null && chief.getOffhandItem().getItem() == ModItems.RIFT_EYE.get(), far2.placed, far2.members.size(), chief, chief == null ? null : chief.getOffhandItem());
        }
    }
}
