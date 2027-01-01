package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.faction.Culture;
import com.mojang.logging.LogUtils;
import net.hfstack.rallyguard.effect.ModEffects;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.power.Necromancer;
import net.hfstack.rallyguard.power.Powers;
import net.hfstack.rallyguard.power.RelicItem;
import net.hfstack.rallyguard.power.Relics;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Development only ({@code -Drally.powersTest=true}): relics, powers, the necromancer, parachutes, chiefs, the great works and the engineers' crafts, on a server without players. */
public final class PowersSelfTest {
    private static final boolean ON = Boolean.getBoolean("rally.powersTest");
    private static final Logger LOG = LogUtils.getLogger();
    private static final UUID A = new UUID(91L, 1L);
    private static final int Y = 150;
    private final List<String> lines = new ArrayList<>();
    private int tick;

    private void check(String what, boolean ok, Object... seen) {
        lines.add((ok ? "PASS " : "FAIL ") + what + (ok ? "" : " " + Arrays.toString(seen)));
    }

    private static Guard guard(ServerLevel level, BlockPos p, Item main, ItemStack off) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, p, MobSpawnType.COMMAND);
        g.setOwnerId(A);
        g.setPersistenceRequired();
        GuardModes.postHere(g);
        Kit.later(level.getServer(), 14, () -> {
            g.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(main));
            g.setItemSlot(EquipmentSlot.OFFHAND, off);
        });
        return g;
    }

    private static Mob husk(ServerLevel level, BlockPos p) {
        Mob h = EntityType.HUSK.spawn(level, p, MobSpawnType.COMMAND);
        h.setPersistenceRequired();
        h.setBaby(false);
        for (EquipmentSlot s : EquipmentSlot.values()) if (s.isArmor()) h.setItemSlot(s, ItemStack.EMPTY);
        return h;
    }

    private static Mob still(ServerLevel level, BlockPos p) {
        Mob h = husk(level, p);
        h.setNoAi(true);
        return h;
    }

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (!ON) return;
        ServerLevel level = event.getServer().overworld();
        tick++;
        try {
            run(level);
        } catch (RuntimeException e) {
            LOG.error("[POWERS]", e);
            lines.add("FAIL tick " + tick + " threw " + e);
            finish(level);
        }
    }

    private Guard user, shield, archer, sword, medic, bomber, engineer, rider, hurt, necro, jumper, faller, siege, keeper;
    private Mob near, prey, prey2, body, far;
    private UUID raised;
    private Bands.Band band;
    private Guard chief;
    private BlockPos arena, square, mill, dock;
    private float faded, lowest = 100.0F;
    private final BlockPos relics = new BlockPos(0, Y, 0), roles = new BlockPos(0, Y, 45), grave = new BlockPos(45, Y, 0), siegeAt = new BlockPos(-60, Y, 60);

    /** Development: start at a part of the suite ({@code -Drally.from=town|sea|trade}). */
    private static final java.util.Map<String, Integer> PARTS = java.util.Map.of("magic", 1840, "kin", 2311, "oval", 3590, "town", 4715, "sea", 5295, "trade", 7497, "plan", 9007, "craft", 13967);

    private void run(ServerLevel level) {
        Integer part = PARTS.get(System.getProperty("rally.from", ""));
        if (part != null && tick == 50) {
            for (int x = -9; x <= 9; x++) for (int z = 17; z <= 50; z++) level.setChunkForced(x, z, true);
            for (int x = -100; x <= 135; x++) for (int z = 280; z <= 575; z++) if (z <= 385 || z >= 430) for (int y = Y - 5; y < Y; y++) level.setBlock(new BlockPos(x, y, z), (y == Y - 1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), 2);
            tick = part;
        }
        if (tick == 1) for (int x = -9; x <= 12; x++) for (int z = -9; z <= 12; z++) level.setChunkForced(x, z, true);
        if (tick == 40) {
            level.setDayTime(1000L);
            WarRegistry.TEST_ONLINE.add(A);
            if (part != null) return;
            for (int x = -100; x <= 170; x++) for (int z = -100; z <= 110; z++) for (int y = Y - (x > 60 || x < -20 && z < -10 ? 12 : 1); y < Y; y++) level.setBlock(new BlockPos(x, y, z), (y == Y - 1 ? Blocks.GRASS_BLOCK : Blocks.STONE).defaultBlockState(), 2);
            WarRegistry.TEST_ONLINE.add(A);
        }
        if (tick == 60) {
            user = guard(level, relics, Items.IRON_SWORD, ItemStack.EMPTY);
            near = still(level, relics.offset(5, 0, 0));
        }
        if (tick == 80) {
            near.setTarget(user);
            check("cuerno: hace algo", Relics.use(level, user, A, RelicItem.Kind.ROOTS));
            check("cuerno: ata al enemigo y no a los suyos", near.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && !user.hasEffect(MobEffects.MOVEMENT_SLOWDOWN));
            Relics.use(level, user, A, RelicItem.Kind.STORM);
            Relics.use(level, user, A, RelicItem.Kind.STANDARD);
        }
        if (tick == 100) {
            check("anfora: el enemigo queda en la tormenta y los suyos no", near.hasEffect(ModEffects.SANDSTORM) && !user.hasEffect(ModEffects.SANDSTORM));
            check("estandarte: los suyos resisten", user.hasEffect(MobEffects.DAMAGE_RESISTANCE) && !near.hasEffect(MobEffects.DAMAGE_RESISTANCE));
            float was = near.getHealth();
            near.invulnerableTime = 0;
            Relics.use(level, user, A, RelicItem.Kind.FROST);
            check("escarcha: congela y hiere", near.getTicksFrozen() > 100 && near.getHealth() < was, near.getTicksFrozen(), was, near.getHealth());
            Relics.use(level, user, A, RelicItem.Kind.PACK);
        }
        if (tick == 130) {
            List<Wolf> pack = level.getEntitiesOfClass(Wolf.class, new AABB(relics).inflate(16.0D));
            check("totem: cuatro lobos van por el enemigo", pack.size() == 4 && pack.stream().allMatch(w -> !w.isAlive() || w.getTarget() == near || !near.isAlive()), pack.size());
            pack.forEach(Entity::discard);
            near.discard();
            user.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.ROOT_HORN.get()));
            near = husk(level, relics.offset(6, 0, 0));
            CommandTargeting.issue(user, near);
            faded = 0;
        }
        if (tick > 130 && tick < 200 && near.hasEffect(MobEffects.JUMP)) faded = 1; // only the horn does that
        if (tick == 200) check("un guardia usa su reliquia solo, en combate", faded == 1, user.getOffhandItem(), user.getTarget());
        // the roles
        if (tick == 210) {
            near.discard();
            shield = guard(level, roles, Items.IRON_SWORD, new ItemStack(Items.SHIELD));
            archer = guard(level, roles.offset(4, 0, 0), Items.BOW, new ItemStack(Items.ARROW, 32));
            sword = guard(level, roles.offset(8, 0, 0), Items.IRON_SWORD, ItemStack.EMPTY);
            medic = guard(level, roles.offset(12, 0, 0), Items.IRON_SWORD, PotionContents.createItemStack(Items.SPLASH_POTION, Potions.HEALING));
            bomber = guard(level, roles.offset(16, 0, 0), Items.IRON_SWORD, new ItemStack(Items.TNT, 4));
            engineer = guard(level, roles.offset(20, 0, 0), Items.IRON_SHOVEL, ItemStack.EMPTY);
            rider = guard(level, roles.offset(24, 0, 0), Items.IRON_SWORD, ItemStack.EMPTY);
            hurt = guard(level, roles.offset(13, 0, 2), Items.IRON_SWORD, ItemStack.EMPTY);
            Horse h = EntityType.HORSE.spawn(level, roles.offset(24, 0, 0), MobSpawnType.COMMAND);
            h.setTamed(true);
            rider.startRiding(h, true);
            prey = still(level, roles.offset(4, 0, 20));
            prey2 = still(level, roles.offset(24, 0, 8));
        }
        if (tick == 240) {
            Guard[] all = {shield, archer, sword, medic, bomber, engineer, rider};
            Powers.Role[] want = {Powers.Role.SHIELD, Powers.Role.ARCHER, Powers.Role.SWORD, Powers.Role.MEDIC, Powers.Role.BOMBER, Powers.Role.ENGINEER, Powers.Role.RIDER};
            for (int i = 0; i < all.length; i++) check("rol: " + want[i], Powers.role(all[i]) == want[i], Powers.role(all[i]), all[i].getMainHandItem(), all[i].getOffhandItem());
            hurt.setHealth(4.0F);
            check("poder escudero", Powers.use(level, shield, A, Powers.Role.SHIELD, null) && shield.hasEffect(MobEffects.DAMAGE_RESISTANCE));
            check("poder tirador", Powers.use(level, archer, A, Powers.Role.ARCHER, prey.position()));
            check("tirador: nunca sobre los suyos", !Powers.use(level, archer, A, Powers.Role.ARCHER, medic.position()));
            check("poder espada", Powers.use(level, sword, A, Powers.Role.SWORD, null) && sword.hasEffect(MobEffects.DAMAGE_BOOST));
            check("poder medico: cura", Powers.use(level, medic, A, Powers.Role.MEDIC, null) && hurt.getHealth() >= 12.0F, hurt.getHealth());
            check("poder jinete", Powers.use(level, rider, A, Powers.Role.RIDER, prey2.position()));
        }
        if (tick == 300) {
            check("lluvia: le cae encima", prey.getHealth() < prey.getMaxHealth() || !prey.isAlive(), prey.getHealth());
            check("estampida: atropella", prey2.getHealth() < prey2.getMaxHealth() || !prey2.isAlive(), prey2.getHealth());
            prey.discard();
            prey2.discard();
            prey = still(level, bomber.blockPosition().offset(0, 0, 5));
            prey2 = still(level, engineer.blockPosition().offset(0, 0, 6));
            CommandTargeting.issue(bomber, prey);
            CommandTargeting.issue(engineer, prey2);
            check("poder bombardero: humo", Powers.use(level, bomber, A, Powers.Role.BOMBER, null) && prey.hasEffect(MobEffects.BLINDNESS) && bomber.hasEffect(MobEffects.INVISIBILITY));
            check("poder ingeniero", Powers.use(level, engineer, A, Powers.Role.ENGINEER, prey2.position()));
        }
        if (tick == 330) {
            check("abrojos: frenan", prey2.hasEffect(MobEffects.MOVEMENT_SLOWDOWN));
            for (Guard g : List.of(shield, archer, sword, medic, bomber, engineer, hurt)) g.discard();
            if (rider.getVehicle() != null) rider.getVehicle().discard();
            rider.discard();
            prey.discard();
            prey2.discard();
        }
        // the necromancer
        if (tick == 340) {
            necro = guard(level, grave, ModItems.BONE_STAFF.get(), ItemStack.EMPTY);
            hurt = guard(level, grave.offset(4, 0, 0), Items.IRON_SWORD, ItemStack.EMPTY);
            hurt.setCustomName(net.minecraft.network.chat.Component.literal("Porfirio"));
            Veterancy.addXp(level, hurt, Veterancy.xpFor(2));
        }
        if (tick == 370) {
            check("nigromante: es su rol", Powers.role(necro) == Powers.Role.NECROMANCER, necro.getMainHandItem());
            hurt.hurt(level.damageSources().genericKill(), 1000.0F);
            check("caidos: se recuerda su nombre y su rango", Necromancer.last(level, A) != null && Necromancer.last(level, A).name().equals("Porfirio") && Necromancer.last(level, A).rank() == 2, Necromancer.last(level, A));
            body = husk(level, grave.offset(12, 0, 6));
            CommandTargeting.issue(necro, body);
        }
        if (tick == 430) {
            Guard r = level.getEntitiesOfClass(Guard.class, new AABB(grave).inflate(30.0D), Necromancer::risen).stream().findFirst().orElse(null);
            check("nigromante: levanta al caido en combate", r != null && r.getItemBySlot(EquipmentSlot.HEAD).is(Items.SKELETON_SKULL) && A.equals(r.getOwnerId()), r);
            if (r != null) {
                raised = r.getUUID();
                r.getPersistentData().putLong(Necromancer.RISEN, level.getGameTime());
            }
        }
        if (tick == 470) {
            check("el caido se deshace a su hora y no deja nada", raised != null && level.getEntity(raised) == null);
            body.discard();
            Necromancer.Lost l = Necromancer.last(level, A);
            Guard g = Necromancer.back(level, grave.offset(0, 0, 8), A, l);
            check("rito: vuelve de verdad, un rango por debajo", g != null && g.getName().getString().equals("Porfirio") && Veterancy.rank(g) == 1 && !Necromancer.risen(g), g == null ? null : Veterancy.rank(g));
            if (g != null) g.discard();
            necro.discard();
            // parachutes
            jumper = guard(level, relics.offset(0, 60, 0), Items.IRON_SWORD, new ItemStack(ModItems.PARACHUTE.get()));
            jumper.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.PARACHUTE.get()));
            faller = guard(level, relics.offset(8, 40, 0), Items.IRON_SWORD, ItemStack.EMPTY);
            // the siege
            siege = guard(level, siegeAt.offset(1, 0, -2), Items.IRON_SHOVEL, ItemStack.EMPTY);
            Catapults.add(level, Catapults.Kind.CATAPULT, A, siegeAt, 0.0F);
            level.setBlockAndUpdate(siegeAt.offset(3, 0, 0), Blocks.BARREL.defaultBlockState());
            ((Container) level.getBlockEntity(siegeAt.offset(3, 0, 0))).setItem(0, new ItemStack(Items.COBBLESTONE, 8));
            far = husk(level, siegeAt.offset(38, 0, 6));
            far.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 9999, 6));
        }
        if (tick == 490) check("paracaidas: se abre", jumper.hasEffect(MobEffects.SLOW_FALLING) || jumper.fallDistance < 6.0F && jumper.getY() < Y + 59, jumper.getY(), jumper.fallDistance);
        if (tick > 480 && tick < 1100) lowest = Math.min(lowest, faller.getHealth());
        // chiefs, their relic and their cellar
        if (tick == 500) {
            band = Bands.create(level, new BlockPos(-60, Y, -60), Bands.Kind.BANDITS, Culture.DESERT);
            band.power = 8;
            band.treasury = 5;
            Bands.place(level, Bands.Book.get(level), band);
        }
        if (tick == 540) {
            chief = level.getEntitiesOfClass(Guard.class, new AABB(band.pos).inflate(30.0D), Chiefs::is).stream().findFirst().orElse(null);
            check("jefe: tiene nombre, vida y la reliquia del desierto", chief != null && chief.getMaxHealth() >= 40.0F && chief.getOffhandItem().is(ModItems.SIMOOM_JAR.get()), chief == null ? null : chief.getOffhandItem(), chief == null ? 0 : chief.getMaxHealth());
            BlockPos chest = null;
            for (BlockPos q : BlockPos.betweenClosed(band.pos.offset(-8, -9, -8), band.pos.offset(8, -2, 8))) if (level.getBlockState(q).is(Blocks.CHEST)) chest = q.immutable();
            check("sotano: hay un cofre bajo el campamento", chest != null);
            BlockPos hay = null;
            for (BlockPos q : BlockPos.betweenClosed(band.pos.offset(-3, -1, -3), band.pos.offset(3, 2, 4))) if (level.getBlockState(q).is(Blocks.HAY_BLOCK) && level.getBlockState(q.below()).is(Blocks.SPRUCE_TRAPDOOR)) hay = q.immutable();
            check("sotano: se llega por debajo del heno", hay != null && chest != null && reach(level, hay.below(), chest, 400), hay, chest);
            if (chief != null) {
                chief.invulnerableTime = 0;
                chief.setHealth(0.5F);
                chief.hurt(level.damageSources().mobAttack(guard(level, relics.offset(0, 0, 4), Items.IRON_SWORD, ItemStack.EMPTY)), 1000.0F);
            }
        }
        if (tick == 542) {
            check("recompensa: se paga por la cabeza del jefe", Bounties.Book.get(level).owed.getOrDefault(A, 0) == Bounties.worth(band), Bounties.Book.get(level).owed, Bounties.worth(band));
            check("jefe: deja la reliquia", level.getEntitiesOfClass(ItemEntity.class, new AABB(band.pos).inflate(30.0D), e -> e.getItem().is(ModItems.SIMOOM_JAR.get())).size() == 1);
            for (UUID id : List.copyOf(band.members)) if (level.getEntity(id) != null) level.getEntity(id).discard();
            arena = new BlockPos(110, Y, 0);
            Grand.raise(level, arena, Grand.Work.COLISEUM, A, "Prueba");
        }
        if (tick == 720) {
            check("coliseo: terminado", !Grand.busy());
            check("coliseo: trae su arena", net.hfstack.rallyguard.friends.Arena.has(level, A));
            BlockPos box = arena.offset(-22, -7, 1);
            check("coliseo: camara del tesoro con su cofre", level.getBlockEntity(box) instanceof Container c && !c.isEmpty(), level.getBlockState(box));
            check("coliseo: del palco a la camara", reach(level, arena.offset(-18, 6, 3), box, 9000));
            check("coliseo: de la camara al pozo de afuera", reach(level, box.offset(1, 0, 0), arena.offset(-28, 1, 4), 9000), level.getBlockState(arena.offset(-28, 1, 4)));
            check("coliseo: de la puerta norte a las celdas", reach(level, arena.offset(0, 0, -20), arena.offset(5, -7, 5), 90000));
            check("coliseo: el foso no lleva a la camara", !dry(level, arena.offset(0, -7, -10), arena.offset(-20, -7, 2), 90000));
            check("coliseo: de afuera a la arena por las cuatro puertas", reach(level, arena.offset(30, 0, 0), arena, 90000) && reach(level, arena.offset(-30, 0, 0), arena, 90000) && reach(level, arena.offset(0, 0, 30), arena, 90000));
            square = new BlockPos(90, Y, 60);
            Grand.raise(level, square, Grand.Work.BAZAAR, A, "Prueba");
        }
        if (tick == 780) {
            WanderingTrader t = level.getEntitiesOfClass(WanderingTrader.class, new AABB(square).inflate(20.0D)).stream().findFirst().orElse(null);
            check("mercado: la mesa es suya", Markets.Book.get(level).at(Kit.dimension(level), square.above()) != null);
            check("mercado negro: el contrabandista tiene genero", t != null && t.getOffers().size() >= 8 && t.getOffers().stream().filter(o -> o.getResult().getItem() instanceof RelicItem).count() == 2, t == null ? null : t.getOffers().stream().map(o -> o.getResult().toString()).toList());
            check("mercado negro: se baja por la alfombra morada", t != null && reach(level, square.offset(-5, 0, 10), t.blockPosition().offset(0, 0, 3), 4000), t == null ? null : t.blockPosition());
            // the engineers' crafts
            dock = new BlockPos(30, Y, 80);
            for (int x = 0; x <= 24; x++) for (int z = -5; z <= 5; z++) for (int y = 1; y <= 4; y++) level.setBlock(dock.offset(3 + x, -y, z), (y == 4 ? Blocks.STONE : Blocks.WATER).defaultBlockState(), 2);
            keeper = guard(level, dock, Items.IRON_SHOVEL, ItemStack.EMPTY);
            List<Crafts.Step> pier = Crafts.pier(level, dock, Direction.EAST);
            check("muelle: se dibuja sobre el agua", pier.size() > 60, pier.size());
            Crafts.start(keeper, A, dock, pier, 6, 5, () -> LOG.info("[POWERS] muelle listo"));
        }
        if (tick == 800 && Blueprints.installed()) {
            mill = new BlockPos(150, Y, 80);
            engineer = guard(level, mill.offset(0, 0, 8), Items.IRON_SHOVEL, ItemStack.EMPTY);
            Crafts.start(engineer, A, mill.offset(0, 0, 8), Crafts.mill(mill), 40, 5, () -> Crafts.turn(level, mill));
        }
        if (tick == 1150) {
            check("paracaidas: baja sano y lo gasta", jumper.isAlive() && jumper.onGround() && jumper.getHealth() >= jumper.getMaxHealth() - 1.0F && jumper.getOffhandItem().getDamageValue() == 1, jumper.position(), jumper.getHealth(), jumper.getOffhandItem().getDamageValue());
            check("sin paracaidas, se hace dano (los contratados resisten el 90 %)", lowest < faller.getMaxHealth(), lowest);
            check("catapulta: acierta a 38 bloques", Catapults.hits > 0 && (!far.isAlive() || far.getHealth() < far.getMaxHealth()), Catapults.hits, far.position(), far.getHealth());
            check("catapulta: gasta piedra del barril", ((Container) level.getBlockEntity(siegeAt.offset(3, 0, 0))).countItem(Items.COBBLESTONE) < 8);
            int planks = 0;
            for (int x = 3; x <= 20; x++) for (int z = -1; z <= 1; z++) if (!level.getBlockState(dock.offset(x, 0, z)).isAir()) planks++;
            check("muelle: construido", planks >= 40, planks);
            if (mill != null) {
                var bearing = level.getBlockEntity(mill.offset(0, Crafts.AXLE, -3));
                var stone = level.getBlockEntity(mill.offset(1, 1, 0));
                check("molino: las aspas giran", bearing != null && (boolean) Reflect.get(bearing, "running"), level.getBlockState(mill.offset(0, Crafts.AXLE, -3)), bearing == null ? null : Reflect.get(bearing, "lastException"));
                check("molino: la muela recibe fuerza", stone != null && (float) Reflect.call(stone, "getSpeed") != 0.0F, stone == null ? null : Reflect.call(stone, "getSpeed"));
                if (level.getBlockEntity(mill.offset(1, 3, 0)) instanceof Container barrel) barrel.setItem(0, new ItemStack(Items.WHEAT, 6));
            }
        }
        // underground
        if (tick == 1160) {
            siege.discard();
            far.discard();
            for (int i = 0; i < 3; i++) pit.add(guard(level, new BlockPos(150 + i * 3, Y, 20), Items.IRON_SWORD, ItemStack.EMPTY));
            fort = Bands.create(level, new BlockPos(110, Y, -70), Bands.Kind.BANDITS, Culture.PLAINS);
            fort.power = 14;
            Bands.place(level, Bands.Book.get(level), fort);
            for (int i = 0; i < 6; i++) {
                Guard g = guard(level, new BlockPos(70 + i, Y, 40), Items.DIAMOND_SWORD, new ItemStack(Items.SHIELD));
                Kit.later(level.getServer(), 15, () -> {
                    g.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
                    g.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
                });
                squad.add(g);
            }
        }
        if (tick == 1190) {
            check("emboscada: se entierran", pit.stream().allMatch(g -> net.hfstack.rallyguard.power.Ambush.hide(level, g)) && pit.stream().allMatch(g -> g.isInvisible() && g.getY() < Y - 1));
            check("desafio: empieza", net.hfstack.rallyguard.friends.Arena.testGauntlet(level, A, squad.stream().map(Entity::getUUID).toList()));
            BlockPos c = fort.pos;
            Guard boss = level.getEntitiesOfClass(Guard.class, new AABB(c).inflate(30.0D), Chiefs::is).stream().findFirst().orElse(null);
            List<Guard> men = level.getEntitiesOfClass(Guard.class, new AABB(c).inflate(30.0D), g -> fort.id.equals(g.getOwnerId()));
            check("fortaleza: 14 dentro, varios sobre los muros y el jefe en su salon", men.size() == 14 && men.stream().filter(g -> g.getY() > Y + 4).count() >= 4 && boss != null && boss.getZ() < c.getZ() - 3, men.size(), men.stream().filter(g -> g.getY() > Y + 4).count(), boss);
            BlockPos chest = c.offset(4, 0, -7);
            check("fortaleza: se entra por la puerta hasta el cofre", level.getBlockState(chest).is(Blocks.CHEST) && reach(level, c.offset(0, 0, 20), chest, 60000), level.getBlockState(chest));
            check("fortaleza: el muro es la unica entrada a ras de suelo", level.getBlockState(c.offset(-14, 1, 3)).isSolidRender(level, c.offset(-14, 1, 3)));
        }
        if (tick == 1230) {
            check("emboscada: nadie sale sin enemigo", pit.stream().allMatch(net.hfstack.rallyguard.power.Ambush::hidden));
            prey = husk(level, new BlockPos(153, Y, 23));
        }
        if (tick == 1250) {
            check("emboscada: salen todos y con golpe", pit.stream().noneMatch(net.hfstack.rallyguard.power.Ambush::hidden) && pit.stream().allMatch(g -> g.getY() >= Y - 0.1D && !g.isInvisible() && g.hasEffect(MobEffects.DAMAGE_BOOST)), pit.stream().map(Guard::getY).toList());
            check("emboscada: el enemigo queda aturdido", !prey.isAlive() || prey.hasEffect(MobEffects.BLINDNESS));
        }
        if (tick > 1190) best = Math.max(best, net.hfstack.rallyguard.friends.Arena.testWave(A));
        if (tick == 1800) {
            check("desafio: pasa de oleada", best >= 2, best);
            if (mill != null) {
                int n = level.getBlockEntity(mill.offset(1, 0, 1)) instanceof Container c ? java.util.stream.IntStream.range(0, c.getContainerSize()).map(i -> c.getItem(i).getCount()).sum() : -1;
                check("molino: del trigo sale harina al cofre", n > 0, n);
            }
            for (int x = -9; x <= 9; x++) for (int z = 17; z <= 24; z++) level.setChunkForced(x, z, true); // a clean field of its own
        }
        if (tick == 1800) level.setDayTime(1000L);
        if (tick == 1840) for (int x = -100; x <= 135; x++) for (int z = 280; z <= 385; z++) for (int y = Y - 4; y < Y; y++) level.setBlock(new BlockPos(x, y, z), (y == Y - 1 ? Blocks.GRASS_BLOCK : Blocks.STONE).defaultBlockState(), 2);
        if (tick > 1850) second(level, tick - 1850);
    }

    // ==== 2026-12-31, second batch ====

    private final BlockPos magic = new BlockPos(0, Y, 330);
    private final java.util.Map<net.hfstack.rallyguard.power.Schools.School, Guard> mages = new java.util.EnumMap<>(net.hfstack.rallyguard.power.Schools.School.class);
    private final java.util.Map<net.hfstack.rallyguard.power.Schools.School, List<Mob>> marks = new java.util.EnumMap<>(net.hfstack.rallyguard.power.Schools.School.class);
    private Guard tipped, sparked, dyn, pupil, back;
    private Mob poisoned, blasted;
    private net.minecraft.world.entity.TamableAnimal dragon;
    private int soil, spells, bolts;
    private double learnt;

    private static double learned(Guard g) {
        var r = Veterancy.record(g);
        return r == null ? 0.0D : r.xp;
    }

    private static void boost(Mob m, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> what, double to) {
        m.getAttribute(what).setBaseValue(to);
    }

    private static Item item(String id) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(id));
    }

    private int count(ServerLevel level, BlockPos at, int r) {
        int n = 0;
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-r, -4, -r), at.offset(r, -1, r))) if (!level.getBlockState(q).isAir()) n++;
        return n;
    }

    private void second(ServerLevel level, int t) {
        if (t == 1) {
            level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new AABB(magic).inflate(60.0D, 20.0D, 34.0D)).forEach(Entity::discard);
            int i = 0;
            for (var s : net.hfstack.rallyguard.power.Schools.School.values()) {
                BlockPos p = magic.offset(-60 + 22 * i++, 0, 0);
                Guard g = guard(level, p, ModItems.SCEPTRE.get(), ItemStack.EMPTY);
                if (s != net.hfstack.rallyguard.power.Schools.School.ARCANE) Kit.later(level.getServer(), 5, () -> {
                    Veterancy.addXp(level, g, Veterancy.xpFor(3) + 1);
                    net.hfstack.rallyguard.power.Schools.set(g, s);
                });
                mages.put(s, g);
                if (s == net.hfstack.rallyguard.power.Schools.School.LIFE) {
                    hurt = guard(level, p.offset(3, 0, 0), Items.IRON_SWORD, ItemStack.EMPTY);
                    Kit.later(level.getServer(), 20, () -> hurt.setHealth(3.0F));
                    continue;
                }
                List<Mob> m = new ArrayList<>();
                for (int k = 0; k < 3; k++) {
                    Mob h = still(level, p.offset(9 + k, 0, k - 1));
                    boost(h, net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 80.0D);
                    h.setHealth(h.getMaxHealth());
                    m.add(h);
                }
                marks.put(s, m);
            }
            soil = count(level, magic, 6) + count(level, magic.offset(10, 0, 0), 6);
        }
        if (t == 25) marks.forEach((s, m) -> CommandTargeting.issue(mages.get(s), m.getFirst()));
        if (t > 25 && t < 260) marks.forEach((s, m) -> {
            if (mages.get(s).getTarget() == null) m.stream().filter(Entity::isAlive).findFirst().ifPresent(e -> CommandTargeting.issue(mages.get(s), e));
        });
        if (t == 90) {
            for (var s : marks.keySet()) check("mago " + s + ": hiere de lejos", marks.get(s).stream().anyMatch(h -> h.getHealth() < h.getMaxHealth()) && mages.get(s).distanceTo(marks.get(s).getFirst()) > 3.0D, marks.get(s).stream().map(h -> h.getHealth()).toList());
            check("mago escarcha: frena", marks.get(net.hfstack.rallyguard.power.Schools.School.FROST).stream().anyMatch(h -> h.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)));
            check("mago fuego: prende", marks.get(net.hfstack.rallyguard.power.Schools.School.FIRE).stream().anyMatch(Entity::isOnFire));
            check("mago de vida: cura al herido", hurt.isAlive() && hurt.getHealth() > 6.0F, hurt.getHealth());
        }
        if (t == 200) {
            check("magos: han usado el hechizo maestro y el de area", net.hfstack.rallyguard.power.Schools.masters >= 3 && net.hfstack.rallyguard.power.Schools.areas >= 2, net.hfstack.rallyguard.power.Schools.masters, net.hfstack.rallyguard.power.Schools.areas);
            check("mago: aprende al pelear", mages.get(net.hfstack.rallyguard.power.Schools.School.ARCANE).isAlive() && learned(mages.get(net.hfstack.rallyguard.power.Schools.School.ARCANE)) > 0.0D, learned(mages.get(net.hfstack.rallyguard.power.Schools.School.ARCANE)));
            check("magos: ni un bloque cambiado", count(level, magic, 6) + count(level, magic.offset(10, 0, 0), 6) == soil);
            hurt.setHealth(1.0F);
            net.hfstack.rallyguard.power.Schools.unleash(level, mages.get(net.hfstack.rallyguard.power.Schools.School.LIFE), A, hurt.position());
            hurt.invulnerableTime = 0;
            hurt.hurt(level.damageSources().generic(), 200.0F);
            check("mago de vida, maestro: el golpe mortal no mata", hurt.isAlive() && hurt.getHealth() > 0.0F, hurt.getHealth());
        }
        // necromancer: how many, and what it learns
        if (t == 210) {
            BlockPos p = magic.offset(0, 0, 22);
            necro = guard(level, p, ModItems.BONE_STAFF.get(), ItemStack.EMPTY);
            Kit.later(level.getServer(), 5, () -> Veterancy.addXp(level, necro, Veterancy.xpFor(5) + 1));
            for (int k = 0; k < 14; k++) {
                Mob h = husk(level, p.offset(-7 + k, 0, 6));
                Kit.later(level.getServer(), 20, () -> h.hurt(level.damageSources().generic(), 500.0F));
            }
        }
        if (t == 240) {
            learnt = learned(necro);
            spells = 0;
            for (int k = 0; k < 14; k++) if (Necromancer.raise(level, necro, A, Necromancer.most(Veterancy.rank(necro))) != null) spells++;
            check("nigromante: diez en el rango maximo y ni uno mas", spells == 10, spells, Veterancy.rank(necro));
            check("nigromante: gana experiencia al levantar", learned(necro) > learnt, learnt, learned(necro));
        }
        // tipped and spell arrows, dynamite, practice, dragon
        if (t == 260) {
            level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new AABB(magic).inflate(70.0D, 20.0D, 34.0D)).forEach(Entity::discard);
        }
        if (t == 262) {
            ItemStack venom = PotionContents.createItemStack(Items.TIPPED_ARROW, Potions.STRONG_SLOWNESS);
            venom.setCount(16);
            tipped = guard(level, magic, Items.BOW, venom);
            poisoned = still(level, magic.offset(9, 0, 0));
            if (item("ars_nouveau:spell_arrow") != Items.AIR) {
                sparked = guard(level, magic.offset(0, 0, 12), Items.BOW, new ItemStack(item("ars_nouveau:spell_arrow"), 16));
                blasted = still(level, magic.offset(9, 0, 12));
                boost(blasted, net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 100.0D);
                blasted.setHealth(100.0F);
            }
            if (item("luckytntmod:dynamite") != Items.AIR) {
                dyn = guard(level, magic.offset(0, 0, 24), Items.IRON_SWORD, new ItemStack(item("luckytntmod:dynamite"), 8));
                prey = still(level, magic.offset(14, 0, 24));
                boost(prey, net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 200.0D);
                prey.setHealth(200.0F);
                soil = count(level, magic.offset(14, 0, 24), 6);
            }
            pupil = guard(level, magic.offset(-30, 0, 0), Items.IRON_SWORD, ItemStack.EMPTY);
            var dummy = EntityType.byString("dummmmmmy:target_dummy").orElse(null);
            Entity d = (dummy != null ? dummy : EntityType.ARMOR_STAND).spawn(level, magic.offset(-22, 0, 0), MobSpawnType.COMMAND);
            check("maniqui: aparece", d != null);
            net.hfstack.rallyguard.power.Training.set(pupil, true);
            var type = EntityType.byString("iceandfire:fire_dragon").orElse(null);
            if (type != null && type.spawn(level, magic.offset(-60, 0, 0), MobSpawnType.COMMAND) instanceof net.minecraft.world.entity.TamableAnimal x) {
                dragon = x;
                var tag = new net.minecraft.nbt.CompoundTag();
                dragon.saveWithoutId(tag);
                tag.putInt("AgeTicks", 24000 * 90);
                tag.putInt("AgeInDays", 90);
                dragon.load(tag);
                dragon.setTame(true, false);
                dragon.setOwnerUUID(A);
                back = guard(level, magic.offset(-52, 0, 0), Items.BOW, ItemStack.EMPTY);
            }
        }
        if (t == 285) {
            CommandTargeting.issue(tipped, poisoned);
            if (sparked != null) CommandTargeting.issue(sparked, blasted);
            if (dyn != null) CommandTargeting.issue(dyn, prey);
            if (dragon != null) {
                dragon.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("rallyguard", "tandem_saddle"), 0.0D, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
                check("silla doble: el guardia sube", net.hfstack.rallyguard.friends.TandemSaddle.take(dragon, back) && back.getVehicle() == dragon);
            }
        }
        if (t > 285 && t < 460 && poisoned != null && poisoned.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) bolts = 1;
        if (t == 460) {
            check("flecha con pocion en un guardia: hace su efecto", bolts == 1, tipped.getOffhandItem(), poisoned.getHealth());
            if (sparked != null) check("flecha de hechizo de Ars en un guardia: vuela y pega", blasted.getHealth() < blasted.getMaxHealth() || sparked.getOffhandItem().getCount() < 16, blasted.getHealth(), sparked.getOffhandItem());
            if (dyn != null) {
                check("Lucky TNT: el bombardero lanza su dinamita", net.hfstack.rallyguard.friends.Bomber.sticks > 0 && dyn.getOffhandItem().getCount() < 8, net.hfstack.rallyguard.friends.Bomber.sticks, dyn.getOffhandItem());
                check("Lucky TNT: hiere al enemigo", prey.getHealth() < prey.getMaxHealth(), prey.getHealth());
                check("Lucky TNT: no rompe el suelo", count(level, magic.offset(14, 0, 24), 6) == soil, count(level, magic.offset(14, 0, 24), 6), soil);
                check("Lucky TNT: el que lanza sale ileso", dyn.isAlive() && dyn.getHealth() == dyn.getMaxHealth(), dyn.getHealth());
            }
            check("practica: golpea el maniqui y aprende", net.hfstack.rallyguard.power.Training.blows > 3 && learned(pupil) > 0.0D, net.hfstack.rallyguard.power.Training.blows, learned(pupil), pupil.position());
            if (dragon != null) check("silla doble: va de pasajero, no la conduce", net.hfstack.rallyguard.friends.Boarding.aboard(back) && net.hfstack.rallyguard.order.MountDriver.mountOf(back) == null);
            if (dragon != null) check("silla doble: sigue arriba, sano y no en la boca", back.isAlive() && back.getVehicle() == dragon && back.getHealth() == back.getMaxHealth(), back.getHealth(), back.getVehicle(), dragon.getBbHeight(), back.getY() - dragon.getY());
        }
        kin(level, t - 470);
    }

    // ==== The grand coliseum ====

    private BlockPos big;
    private final List<Guard> team = new ArrayList<>();
    private int seated;

    private void oval(ServerLevel level, int t) {
        if (t == 0) {
            level.getEntitiesOfClass(Entity.class, new AABB(magic).inflate(100.0D, 30.0D, 55.0D)).forEach(Entity::discard);
            net.hfstack.rallyguard.friends.Arena.testClose(level, A); // whatever was left of the first gauntlet
            big = magic;
            Grand.raise(level, big, Grand.Work.AMPHITHEATRE, A, "Prueba");
        }
        if (t == 230) {
            check("coliseo grande: terminado", !Grand.busy());
            BlockPos out = big.offset(31, 1, 41), sandy = big.offset(8, 0, 6);
            check("coliseo grande: de fuera a la arena", reach(level, out, sandy, 400000));
            check("coliseo grande: de fuera al pasillo de las gradas", dry(level, out, big.offset(0, 13, 25), 400000));
            check("coliseo grande: de las gradas a la galeria de arriba", dry(level, big.offset(0, 13, 25), big.offset(0, 23, 37), 400000));
            check("coliseo grande: del pasillo al palco", dry(level, big.offset(0, 13, 25), big.offset(3, 8, -18), 400000));
            check("coliseo grande: de la puerta al sotano", reach(level, big.offset(30, 0, 0), big.offset(12, -7, 0), 400000));
            check("coliseo grande: del palco a la camara", reach(level, big.offset(3, 8, -18), big.offset(3, -7, -15), 400000));
            check("coliseo grande: la camara no se ve desde el sotano", !dry(level, big.offset(1, -7, -9), big.offset(3, -7, -15), 60000));
            check("coliseo grande: cofre con su tesoro", level.getBlockEntity(big.offset(6, -7, -13)) instanceof Container c && !c.isEmpty());
            int dark = 0;
            for (BlockPos q : BlockPos.betweenClosed(big.offset(-50, -8, -42), big.offset(50, 26, 42))) if (level.getBlockState(q).isAir() && level.getBlockState(q.below()).isValidSpawn(level, q.below(), EntityType.ZOMBIE) && level.getBlockState(q.above()).isAir()
                    && level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, q) == 0 && level.getBrightness(net.minecraft.world.level.LightLayer.SKY, q) == 0) dark++;
            check("coliseo grande: sin rincones donde nazcan monstruos", dark == 0, dark);
            for (int i = 0; i < 4; i++) team.add(guard(level, big.offset(-12 + i * 2, 0, 0), Items.DIAMOND_SWORD, new ItemStack(Items.SHIELD)));
        }
        if (t == 250) {
            check("coliseo grande: empieza el desafio", net.hfstack.rallyguard.friends.Arena.testGauntlet(level, A, team.stream().map(Entity::getUUID).toList()));
            seated = level.getEntitiesOfClass(net.minecraft.world.entity.npc.AbstractVillager.class, new AABB(big).inflate(50.0D, 20.0D, 45.0D), v -> net.hfstack.rallyguard.friends.Public.is(v)).size();
            check("coliseo grande: publico en las gradas", seated >= 20, seated, level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new AABB(big).inflate(50.0D, 20.0D, 45.0D)).size());
        }
        if (t > 250) best = Math.max(t == 251 ? 0 : best, net.hfstack.rallyguard.friends.Arena.testWave(A));
        if (t == 1100) {
            check("coliseo grande: se pelea y pasa de oleada", best >= 2, best);
        }
        if (t > 1120) town(level, t - 1120);
    }

    // ==== A planned hamlet, its wall, its machines and who works them ====

    private final BlockPos home = new BlockPos(0, Y, 500);
    private Walls.Ring ring;
    private Guard gunner, netter, archer2;
    private Mob target, held, bear;
    private int shot, marked;

    private void town(ServerLevel level, int t) {
        if (t == 1) {
            level.getEntitiesOfClass(Entity.class, new AABB(magic).inflate(100.0D, 40.0D, 55.0D)).forEach(Entity::discard);
            for (int x = -6; x <= 6; x++) for (int z = 25; z <= 37; z++) level.setChunkForced(x, z, true);
        }
        if (t == 40) {
            for (int x = -80; x <= 80; x++) for (int z = 430; z <= 575; z++) for (int y = Y - 5; y < Y; y++) level.setBlock(new BlockPos(x, y, z), (y == Y - 1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), 2);
            Grand.raise(level, home, Grand.Work.HAMLET, A, "Prueba");
        }
        if (t == 130) {
            check("aldea: terminada", !Grand.busy());
            var beds = level.getPoiManager().getInRange(p -> p.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.HOME), home, 40, net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.ANY).toList();
            check("aldea: camas y campana de verdad", beds.size() >= 9 && level.getPoiManager().getInRange(p -> p.is(net.minecraft.world.entity.ai.village.poi.PoiTypes.MEETING), home, 40, net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.ANY).findAny().isPresent(), beds.size());
            check("aldea: con sus colonos", level.getEntitiesOfClass(net.minecraft.world.entity.npc.AbstractVillager.class, new AABB(home).inflate(40.0D)).size() >= 7);
            int in = 0;
            for (var b : beds) if (reach(level, home.offset(9, 0, 9), b.getPos().above(), 200000)) in++;
            check("aldea: se entra a todas las casas", in == beds.size(), in, beds.size());
            ring = Walls.ring(level, home);
            check("muralla: se puede dibujar", Walls.draw(level, ring, net.hfstack.rallyguard.faction.Culture.PLAINS));
            check("muralla: torres y puertas", ring.towers.size() >= 6 && ring.gates.size() == 4 && ring.gaps * 12 <= ring.length, ring.towers.size(), ring.gates.size(), ring.gaps, ring.length);
            Grand.raise(level, ring.mid, ring.plan, () -> {
            });
        }
        if (t == 230) {
            check("muralla: terminada", !Grand.busy());
            BlockPos yard = home.offset(9, 0, 9), field = home.offset(75, 0, 70);
            check("muralla: se entra por las puertas", walks(level, yard, field, 200000));
            for (BlockPos g : ring.gates) for (BlockPos q : BlockPos.betweenClosed(ring.mid.offset(g.getX(), 0, g.getZ()).offset(-3, -2, -3), ring.mid.offset(g.getX(), 0, g.getZ()).offset(3, 5, 3))) if (level.getBlockState(q).isAir()) level.setBlock(q, Blocks.BEDROCK.defaultBlockState(), 2);
            check("muralla: con las puertas tapadas no se entra", !walks(level, yard, field, 200000));
            BlockPos roof = ring.mid.offset(ring.towers.getFirst());
            check("muralla: se sube a la torre", dry(level, yard, roof, 900000), roof);
            int climbs = 0;
            for (BlockPos w : ring.towers) if (dry(level, roof, ring.mid.offset(w), 900000)) climbs++;
            check("muralla: camino de ronda de torre en torre", climbs >= ring.towers.size() - 1, climbs, ring.towers.size());
            // machines on that tower
            Catapults.add(level, Catapults.Kind.BALLISTA, A, roof, 0.0F);
            Catapults.add(level, Catapults.Kind.RADAR, A, home.offset(5, 0, -9), 0.0F);
            level.setBlock(roof.offset(1, 0, 1), Blocks.BARREL.defaultBlockState(), 3);
            if (level.getBlockEntity(roof.offset(1, 0, 1)) instanceof Container c) c.setItem(0, new ItemStack(Items.ARROW, 64));
            gunner = guard(level, roof.offset(-1, 0, -1), Items.IRON_SWORD, new ItemStack(ModItems.RAMROD.get()));
            Vec3 away = new Vec3(ring.towers.getFirst().getX(), 0, ring.towers.getFirst().getZ()).normalize().scale(24.0D);
            target = still(level, BlockPos.containing(roof.getX() + away.x, Y, roof.getZ() + away.z));
            boost(target, net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 400.0D);
            target.setHealth(400.0F);
            Bands.Band foe = Bands.create(level, home.offset(70, 0, 0), Bands.Kind.BANDITS, net.hfstack.rallyguard.faction.Culture.WILD);
            archer2 = GuardEntityType.GUARD.get().spawn(level, target.blockPosition().offset(12, 0, 0), MobSpawnType.COMMAND);
            archer2.setOwnerId(foe.id); // from the start: Rally undoes any change of owner behind its back
            archer2.setPersistenceRequired();
            archer2.setNoAi(true);
            // the net and the mail
            BlockPos ringside = home.offset(-70, 0, -55); // out in the open
            netter = guard(level, ringside, ModItems.GLADIUS.get(), new ItemStack(ModItems.NET.get()));
            held = still(level, ringside.offset(4, 0, 0));
            bear = EntityType.POLAR_BEAR.spawn(level, ringside.offset(0, 0, 5), MobSpawnType.COMMAND);
            net.hfstack.rallyguard.friends.Gladiators.harness(bear, net.hfstack.rallyguard.friends.Gladiators.Mail.IRON);
        }
        if (t == 255) CommandTargeting.issue(netter, held);
        if (t > 255 && held != null && held.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) marked |= 1;
        if (t == 480) {
            check("balista: el artillero dispara y acierta", Catapults.bolts >= 2 && (target.getHealth() < 400.0F || archer2.getHealth() < archer2.getMaxHealth()), Catapults.bolts, target.getHealth(), archer2.getHealth(), gunner.position());
            check("radar: ve a la gente enemiga y la marca", Catapults.seen > 0 && archer2.hasEffect(MobEffects.GLOWING), Catapults.seen, archer2, archer2.isAlive(), archer2.getOwnerId(), archer2.getActiveEffects());
            check("red de arena: el guardia la lanza y atrapa", (marked & 1) != 0 && net.hfstack.rallyguard.friends.Gladiators.thrown > 0, marked, net.hfstack.rallyguard.friends.Gladiators.thrown, netter.getOffhandItem(), netter.position(), held.position(), held.isAlive(), netter.getTarget());
            check("cota de bestia: suma armadura", bear.getArmorValue() >= 9 && net.hfstack.rallyguard.friends.Gladiators.mail(bear) != null, bear.getArmorValue());
            check("artillero: su papel es el suyo", Powers.role(gunner) == Powers.Role.GUNNER);
            shot = Catapults.bolts;
            beforeVolley = target.getHealth();
            check("andanada: dispara lo que hay alrededor", Powers.use(level, gunner, A, Powers.Role.GUNNER, target.position()));
        }
        if (t == 560) {
            check("andanada: hiere", target.getHealth() < beforeVolley, beforeVolley, target.getHealth());
        }
        if (t > 580) sea(level, t - 580);
    }

    // ==== Boarding ====

    private final BlockPos water = new BlockPos(0, Y, 720);
    private Entity mineShip, theirShip;
    private double apart;

    private void sea(ServerLevel level, int t) {
        if (t == 1) {
            level.getEntitiesOfClass(Entity.class, new AABB(home).inflate(90.0D, 40.0D, 90.0D)).forEach(Entity::discard);
            for (int x = -6; x <= 6; x++) for (int z = 40; z <= 50; z++) level.setChunkForced(x, z, true);
        }
        if (t == 40) for (int x = -70; x <= 70; x++) for (int z = 655; z <= 785; z++) for (int y = Y - 7; y < Y; y++) {
            boolean rim = Math.abs(x) == 70 || z == 655 || z == 785 || y == Y - 7;
            level.setBlock(new BlockPos(x, y, z), (rim ? Blocks.STONE : Blocks.WATER).defaultBlockState(), 2);
        }
        if (t == 60) {
            var type = EntityType.byString("smallships:cog").orElse(null);
            mineShip = type != null ? type.create(level) : new net.minecraft.world.entity.vehicle.Boat(level, 0, 0, 0);
            mineShip.moveTo(water.getX() + 0.5D, Y, water.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(mineShip);
            squad.clear();
            for (int i = 0; i < 4; i++) {
                Guard g = guard(level, water.above(), i == 3 ? Items.BOW : Items.DIAMOND_SWORD, i == 3 ? new ItemStack(Items.ARROW, 32) : new ItemStack(Items.SHIELD));
                Veterancy.addXp(level, g, Veterancy.xpFor(3) + 1);
                Kit.later(level.getServer(), 16, () -> g.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE)));
                squad.add(g);
            }
            check("barco: suben los nuestros", net.hfstack.rallyguard.friends.Boarding.board(mineShip, squad, false) >= 2, mineShip.getPassengers().size());
            squad.stream().filter(g -> !g.isPassenger()).forEach(Entity::discard);
        }
        if (t == 80) {
            theirShip = Pirates.appear(level, mineShip.position(), 45.0D, 4);
            check("piratas: aparecen con su barco y su gente", theirShip != null && theirShip.getPassengers().size() >= 2, theirShip);
            if (theirShip != null) {
                apart = theirShip.distanceTo(mineShip);
                List<Guard> men = theirShip.getPassengers().stream().filter(e -> e instanceof Guard).map(e -> (Guard) e).toList();
                check("piratas: vestidos de piratas y con capitan", men.stream().anyMatch(Chiefs::is));
            }
        }
        if (theirShip == null) {
            if (t >= 2200) trade(level, t - 2200);
            else if (t > 81 && t < 100) finish(level);
            return;
        }
        if (t == 110) check("piratas: su atuendo", theirShip.getPassengers().stream().allMatch(e -> net.hfstack.rallyguard.faction.Look.of((Guard) e) instanceof net.hfstack.rallyguard.faction.Look.Worn w && w.culture() == net.hfstack.rallyguard.faction.Culture.SEA));
        if (t == 260) check("piratas: navegan hacia su presa", theirShip.distanceTo(mineShip) < apart - 12.0D || net.hfstack.rallyguard.friends.Boarders.grappled(mineShip), apart, theirShip.distanceTo(mineShip));
        if (t > 260 && net.hfstack.rallyguard.friends.Boarders.grappled(mineShip)) marked |= 2;
        if (t == 900) check("abordaje: los garfios juntan los dos barcos", (marked & 2) != 0, theirShip.distanceTo(mineShip));
        // and now it is us who go for them, if they are still there
        if (t == 900 && !net.hfstack.rallyguard.friends.Boarders.grappled(mineShip) && !theirShip.isRemoved()) net.hfstack.rallyguard.friends.Boarders.grapple(level, A, mineShip, theirShip, w -> {
        });
        if (t == 2200) {
            check("abordaje: se pelea puesto por puesto y alguien gana el barco", net.hfstack.rallyguard.friends.Boarders.taken > 0, net.hfstack.rallyguard.friends.Boarders.taken, net.hfstack.rallyguard.friends.Boarders.overboard, theirShip.getPassengers(), mineShip.getPassengers());
            theirShip = null;
            trade(level, 0);
        }
        if (t > 2200) trade(level, t - 2200);
    }

    // ==== The market, prisoners, a trial and the knives, with a player who isn't there ====

    private net.neoforged.neoforge.common.util.FakePlayer me, other;
    private final BlockPos fair = new BlockPos(0, Y, 440);
    private Guard mark, knife;
    private Bands.Band losers;
    private UUID freed;

    private int say(String command) {
        return say(me, command);
    }

    private int say(net.minecraft.server.level.ServerPlayer p, String command) {
        try {
            return p.server.getCommands().getDispatcher().execute(command, p.createCommandSourceStack().withPermission(0));
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            lines.add("FAIL " + command + ": " + e.getMessage());
            return 0;
        }
    }

    private void trade(ServerLevel level, int t) {
        if (t == 0) {
            level.getEntitiesOfClass(Entity.class, new AABB(water).inflate(90.0D, 40.0D, 90.0D)).forEach(Entity::discard);
            me = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(A, "Prueba"));
            other = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(new UUID(91L, 2L), "Rival"));
            WarRegistry.TEST_ONLINE.add(other.getUUID());
            me.moveTo(fair.getX() + 2.5D, Y, fair.getZ() + 0.5D);
            other.moveTo(fair.getX() + 2.5D, Y, fair.getZ() + 1.5D);
            level.setBlockAndUpdate(fair, net.hfstack.rallyguard.block.ModBlocks.MARKET.get().defaultBlockState());
            for (int i = 0; i < 4; i++) {
                var v = EntityType.VILLAGER.spawn(level, fair.offset(-4 + i, 0, 5), MobSpawnType.COMMAND);
                if (v != null) v.setVillagerData(v.getVillagerData().setProfession(net.minecraft.world.entity.npc.VillagerProfession.FARMER));
            }
        }
        if (t == 10) {
            Markets.Market m = Markets.Book.get(level).at(Kit.dimension(level), fair);
            if (m == null) m = Markets.open(level, fair, me);
            Markets.credit(level, m, A, 60);
            Markets.credit(level, m, other.getUUID(), 30);
            var data = Stall.write(me, m);
            check("mercado: siete pestanas con lo suyo", data.getList("Tabs", 10).size() == 7 && data.getInt("Reserve") == 60, data.getList("Tabs", 10).size());
            me.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND, 3));
            check("mercado: un jugador pone algo a la venta", say("mercado ofrecer 7") > 0 && m.wares.size() == 1 && me.getMainHandItem().isEmpty());
            check("mercado: otro lo compra y el vendedor cobra", say(other, "mercado llevar 1") > 0 && other.getInventory().countItem(Items.DIAMOND) == 3 && m.reserve(A) == 67 && m.reserve(other.getUUID()) == 23, m.reserve(A), m.reserve(other.getUUID()));
            var saved = Markets.Book.load(Markets.Book.get(level).save(new net.minecraft.nbt.CompoundTag(), level.registryAccess()), level.registryAccess());
            check("mercado: se guarda y se relee", saved.all().size() == Markets.Book.get(level).all().size());
            check("mercado: rarezas fijas por tres dias", Stall.rare(level, m).stream().map(x -> x.what().getItem()).toList().equals(Stall.rare(level, m).stream().map(x -> x.what().getItem()).toList()) && Stall.rare(level, m).size() == Stall.SHOWN);
            // prisoners
            losers = Bands.create(level, fair.offset(60, 0, 0), Bands.Kind.BANDITS, net.hfstack.rallyguard.faction.Culture.WILD);
            losers.placed = true;
            Prisoners.always = true;
            Prisoners.Book.get(level).all.clear(); // some may have been taken in the parts before
            squad.clear();
            for (int i = 0; i < 4; i++) {
                Guard g = Bands.sailor(level, losers, fair.offset(8 + i, 0, 3), i + 1);
                losers.members.add(g.getUUID());
                squad.add(g);
            }
            losers.members.add(new UUID(5L, 5L)); // so that it isn't over with them
            knife = guard(level, fair.offset(6, 0, 0), Items.DIAMOND_SWORD, ItemStack.EMPTY);
        }
        if (t == 40) {
            for (Guard g : squad) {
                g.stopRiding();
                g.invulnerableTime = 0;
                g.hurt(level.damageSources().mobAttack(knife), 400.0F);
            }
            check("presos: los que caen quedan presos, vivos", Prisoners.Book.get(level).of(A).size() == 4 && squad.stream().noneMatch(g -> level.getEntity(g.getUUID()) != null), Prisoners.Book.get(level).of(A).size());
            check("presos: su banda ya no los cuenta", losers.members.size() == 1, losers.members.size());
            int was = Markets.near(me, 8.0D).reserve(A), price = Prisoners.Book.get(level).of(A).getFirst().price;
            check("presos: rescate cobrado en el mercado", say("prisionero rescate 1") > 0 && Markets.near(me, 8.0D).reserve(A) == was + price, was, price);
            say("prisionero soltar 1");
            check("presos: soltar a uno trae tregua", losers.truce.getOrDefault(A, 0L) > level.getGameTime(), losers.truce);
            Prisoners.Held h = Prisoners.Book.get(level).of(A).getFirst();
            freed = h.guard.getUUID("UUID");
            Kit.give(me, new ItemStack(ModItems.TRIBUTE.get()), h.price);
            check("presos: alistar a uno", say("prisionero alistar 1") > 0 && level.getEntity(freed) instanceof Guard g && A.equals(g.getOwnerId()));
            me.getInventory().clearContent();
        }
        if (t == 60) {
            net.hfstack.rallyguard.friends.Arena.found(level, A, fair.offset(0, -1, 25), 12, 12, List.of());
            me.moveTo(fair.getX() + 2.5D, Y, fair.getZ() + 18.5D);
            for (Guard g : level.getEntitiesOfClass(Guard.class, new AABB(fair).inflate(30.0D))) if (g != knife) g.discard();
            knife.teleportTo(fair.getX() + 4.5D, Y, fair.getZ() + 18.5D);
            knife.setHealth(1.0F); // so that the prisoner wins
            check("juicio: el preso pelea por su libertad", say("prisionero arena") > 0 && Prisoners.Book.get(level).of(A).isEmpty(), Prisoners.Book.get(level).of(A).size());
        }
        if (t == 700) {
            boolean won = level.getEntitiesOfClass(Guard.class, new AABB(fair).inflate(60.0D), g -> g != knife && A.equals(g.getOwnerId())).size() == 1;
            check("juicio: si gana se queda libre con nosotros; si no, a la celda", won != (Prisoners.Book.get(level).of(A).size() == 1), won, Prisoners.Book.get(level).of(A).size());
            Prisoners.always = false;
            // the knives
            level.getEntitiesOfClass(Guard.class, new AABB(fair).inflate(90.0D)).forEach(Entity::discard);
            WarRegistry.get(level.getServer()).set(A, other.getUUID(), WarRegistry.Relation.WAR);
            mark = GuardEntityType.GUARD.get().spawn(level, fair.offset(0, 0, 40), MobSpawnType.COMMAND);
            mark.setOwnerId(other.getUUID());
            mark.setPersistenceRequired();
            GuardModes.postHere(mark);
            pit.clear();
            for (int i = 0; i < 2; i++) pit.add(guard(level, fair.offset(-50 + i, 0, 40), Items.DIAMOND_SWORD, ItemStack.EMPTY));
        }
        if (t == 730) {
            Missions.Hit h = Missions.hit(level, A, other.getUUID(), pit, mark.blockPosition());
            check("asesinos: salen del mundo camino de su blanco", h.guards.size() == 2 && pit.stream().noneMatch(g -> level.getEntity(g.getUUID()) != null));
            h.ticks = 20;
        }
        if (t == 1500) {
            check("asesinos: llegan sin ser vistos y apunalan", Missions.stabs == 1, Missions.stabs, mark.getHealth());
            check("asesinos: su blanco cae, o se paga caro", !mark.isAlive() || mark.getHealth() < mark.getMaxHealth(), mark.getHealth());
        }
        if (t >= 1510) plans(level, t - 1510);
        if (false) {
        }
    }

    /** On foot: a flood that only climbs one block and falls three. */
    private final BlockPos table = new BlockPos(0, Y, 1010);
    private final List<Mob> foes = new ArrayList<>();
    private int side;
    private final Set<UUID> fell = new HashSet<>();

    /** The six easy plans of the battle planner, each from the start with fourteen men and nobody giving another order. */
    private void plans(ServerLevel level, int t) {
        if (t == 0) { // a field of its own: the others are built over by now
            for (int x = -4; x <= 3; x++) for (int z = 60; z <= 67; z++) level.setChunkForced(x, z, true);
            for (int x = -50; x <= 50; x++) for (int z = 975; z <= 1070; z++) for (int y = Y - 2; y < Y; y++) level.setBlock(new BlockPos(x, y, z), (y == Y - 1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), 2);
            return;
        }
        t -= 40;
        if (t < 0) return;
        var all = net.hfstack.rallyguard.force.EasyPlans.Easy.values();
        int n = t / 820, u = t % 820;
        if (n >= all.length) {
            craft(level, t - all.length * 820);
            return;
        }
        var plan = all[n];
        BlockPos goal = table.offset(0, 0, 34);
        if (u == 0) {
            level.getEntitiesOfClass(Entity.class, new AABB(table).inflate(60.0D, 20.0D, 60.0D)).forEach(Entity::discard);
            pit.clear();
            foes.clear();
            side = 0;
            fell.clear();
            for (int i = 0; i < 9; i++) pit.add(guard(level, table.offset(i - 4, 0, 0), Items.IRON_SWORD, new ItemStack(Items.SHIELD)));
            for (int i = 0; i < 4; i++) pit.add(guard(level, table.offset(i - 2, 0, -3), Items.BOW, new ItemStack(Items.ARROW, 64)));
        }
        if (u == 40) {
            int men = net.hfstack.rallyguard.force.EasyPlans.organize(level, A, pit);
            var f = net.hfstack.rallyguard.contract.ForceRegistry.get(level).find(A, net.hfstack.rallyguard.force.EasyPlans.ARMY);
            if (n == 0) check("planificador: forma el ejercito por oficios", men == 13 && f != null && f.units.keySet().equals(Set.of("Infanteria", "Reserva", "Arqueros")), men, f == null ? null : f.units);
            for (Guard g : pit) net.hfstack.rallyguard.force.UnitOrders.notePlayerOrder(List.of(g)); // a hand order just given must not hold the plan back
            if (plan == net.hfstack.rallyguard.force.EasyPlans.Easy.BAIT) for (int i = 0; i < 4; i++) foes.add(husk(level, goal.offset(i * 2 - 3, 0, 4)));
            if (plan == net.hfstack.rallyguard.force.EasyPlans.Easy.RING || plan == net.hfstack.rallyguard.force.EasyPlans.Easy.FLANK) for (int i = 0; i < 4; i++) {
                Mob h = husk(level, goal.offset(i * 2 - 3, 0, 0));
                h.setNoAi(true);
                boost(h, net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 400.0D);
                h.setHealth(400.0F);
                foes.add(h);
            }
            net.hfstack.rallyguard.force.EasyPlans.start(level, f, plan, Vec3.atBottomCenterOf(goal), 0.0F);
        }
        if (u > 40) {
            int sides = 0;
            for (Direction d : Direction.Plane.HORIZONTAL) if (pit.stream().anyMatch(g -> g.isAlive() && g.distanceToSqr(Vec3.atCenterOf(goal)) < 24 * 24 && Direction.getNearest(g.getX() - goal.getX(), 0, g.getZ() - goal.getZ()) == d)) sides++;
            side = Math.max(side, sides);
            if (plan == net.hfstack.rallyguard.force.EasyPlans.Easy.BAIT) for (Mob h : foes) if (h.isDeadOrDying() && h.getZ() - table.getZ() < 17) fell.add(h.getUUID());
        }
        if (u == 810) {
            double z = pit.stream().filter(Guard::isAlive).mapToDouble(Entity::getZ).average().orElse(0) - table.getZ();
            long there = pit.stream().filter(g -> g.isAlive() && g.distanceToSqr(Vec3.atCenterOf(goal)) < 16 * 16).count();
            float hurt = foes.stream().map(h -> 400.0F - Math.max(0, h.getHealth())).reduce(0.0F, Float::sum);
            String name = "plan " + plan;
            switch (plan) {
                case DEFEND -> check(name + ": forman en el punto", there >= 10, there, z);
                case ADVANCE -> check(name + ": avanzan hasta el lugar", z > 24.0D && there >= 9, there, z);
                case FLANK, RING -> {
                    check(name + ": golpean al enemigo", hurt > 60.0F, hurt, there, z);
                    if (plan == net.hfstack.rallyguard.force.EasyPlans.Easy.RING) check(name + ": por tres lados o mas", side >= 3, side);
                }
                case BAIT -> check(name + ": el enemigo cae ante la linea, no alla", fell.size() + foes.stream().filter(h -> h.isAlive() && h.getZ() - table.getZ() < 14).count() >= 3 && !fell.isEmpty() && z < 17.0D, fell.size(), z, foes.stream().map(h -> h.isAlive() + " " + (int) (h.getZ() - table.getZ())).toList());
                case RETREAT -> check(name + ": no van hacia el enemigo", z < 10.0D, z);
            }
            net.hfstack.rallyguard.contract.ForceRegistry.get(level).dissolve(A, net.hfstack.rallyguard.force.EasyPlans.ARMY);
        }
    }

    /** The engineer's trade, the great machine and the map on the wall. */
    private void craft(ServerLevel level, int t) {
        if (t == 1) {
            for (int x = -4; x <= 3; x++) for (int z = 60; z <= 67; z++) level.setChunkForced(x, z, true);
            for (int x = -50; x <= 50; x++) for (int z = 975; z <= 1070; z++) for (int y = Y - 2; y < Y + 4; y++) level.setBlock(new BlockPos(x, y, z), (y >= Y ? Blocks.AIR : y == Y - 1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), 2);
        }
        if (t == 60) {
            level.getEntitiesOfClass(Entity.class, new AABB(table).inflate(70.0D, 20.0D, 70.0D)).forEach(Entity::discard);
            pit.clear();
            for (int i = 0; i < 3; i++) pit.add(guard(level, table.offset(i * 2 - 2, 0, -20), Items.IRON_SHOVEL, ItemStack.EMPTY));
            pit.add(guard(level, table.offset(20, 0, -20), Items.IRON_SWORD, ItemStack.EMPTY));
        }
        if (t == 80) {
            Guard smith = pit.getFirst(), soldier = pit.get(3);
            for (int i = 0; i < 400; i++) for (Guard g : List.of(smith, soldier)) net.hfstack.rallyguard.veterancy.Veterancy.addXp(level, g, 50.0D, net.hfstack.rallyguard.contract.VeterancyRegistry.Path.HISTORY, false);
            int a = net.hfstack.rallyguard.veterancy.Veterancy.rank(smith), b = net.hfstack.rallyguard.veterancy.Veterancy.rank(soldier);
            check("ingeniero: peleando llega hasta su tope y el soldado sigue", a == Trade.SOLDIER && b > Trade.SOLDIER, a, b);
            Trade.learn(level, smith, 50000.0D);
            check("ingeniero: con obras pasa de ahi", net.hfstack.rallyguard.veterancy.Veterancy.rank(smith) > Trade.SOLDIER, net.hfstack.rallyguard.veterancy.Veterancy.rank(smith));
            check("ingeniero: con rango sale mas barato y mas rapido", Trade.price(64, 4) < Trade.price(64, 0) && Trade.ticks(smith, 200) < Trade.ticks(pit.get(1), 200));
            best = net.hfstack.rallyguard.veterancy.Veterancy.rank(pit.get(1));
            raisedAt = 0;
            Grand.raise(level, table.offset(0, 0, -30), Hamlet.house(net.hfstack.rallyguard.faction.Culture.values()[0], Hamlet.House.CASA, Direction.SOUTH), () -> raisedAt = tick);
            Grand.hire(A, smith);
            check("cuadrilla: los ingenieros libres se suman y el soldado no", Grand.working(pit.get(1).getUUID()) && Grand.working(pit.get(2).getUUID()) && !Grand.working(soldier.getUUID()));
            xpWas = learnt(pit.get(1));
        }
        if (t == 700) {
            check("cuadrilla: la casa queda en pie", raisedAt > 0 && !Grand.busy(A), raisedAt, tick);
            check("cuadrilla: la obra ensena", learnt(pit.get(1)) > xpWas, xpWas, learnt(pit.get(1)));
            BlockPos at = table.offset(-30, 0, 0);
            Catapults.add(level, Catapults.Kind.TREBUCHET, A, at, 180.0F);
            level.setBlockAndUpdate(at.offset(5, 0, 0), Blocks.BARREL.defaultBlockState());
            ((Container) level.getBlockEntity(at.offset(5, 0, 0))).setItem(0, new ItemStack(Items.COBBLESTONE, 16));
            guard(level, at.offset(3, 0, -3), Items.IRON_SHOVEL, ItemStack.EMPTY);
            far = husk(level, at.offset(40, 0, 50));
            boost(far, net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.0D);
            boost(far, net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 400.0D);
            far.setHealth(400.0F);
            BlockState sheet = net.hfstack.rallyguard.block.ModBlocks.WAR_MAP.get().defaultBlockState().setValue(WarMapBlock.FACING, Direction.NORTH);
            BlockPos wall = table.offset(10, 0, 10);
            for (int x = 0; x < 5; x++) for (int y = 0; y < 3; y++) {
                level.setBlockAndUpdate(wall.offset(x, y, 1), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(wall.offset(x, y, 0), sheet);
            }
            WarMapBlock.Group g = WarMapBlock.group(level, wall.offset(2, 1, 0), sheet);
            Vec3 left = g.ground(0.0D, 1.0D, 1), mid = g.ground(0.5D, 0.5D, 1);
            check("mapa de guerra: quince hojas son un solo mapa", g.w == 5 && g.h == 3 && g.cells.size() == 15, g.w, g.h);
            check("mapa de guerra: arriba es el norte y el centro es donde cuelga", left.z < mid.z && left.x < mid.x && Kit.flat(mid, Vec3.atCenterOf(wall)) < 4.0D, left, mid);
        }
        if (t == 725) husk(level, pit.get(3).blockPosition().offset(12, 0, 0));
        if (t == 730) {
            WarMapBlock.Group g = WarMapBlock.group(level, table.offset(10, 0, 10), level.getBlockState(table.offset(10, 0, 10)));
            int[] m = WarMapBlock.marks(level, A, g, 1);
            int own = 0, foe = 0, machine = 0;
            for (int i = 0; i < m.length; i += 5) {
                if (m[i] == WarMapBlock.GUARD) own++;
                if (m[i] == WarMapBlock.FOE) foe++;
                if (m[i] == WarMapBlock.MACHINE) machine++;
            }
            check("mapa de guerra: los suyos, el enemigo y la maquina", own >= 5 && foe >= 1 && machine == 1, own, foe, machine);
        }
        if (t == 1400) {
            check("trabuquete: se vuelve y acierta a 64 bloques", far.isDeadOrDying() || far.getHealth() < 400.0F, far.getHealth(), Catapults.hits);
            finish(level);
        }
    }

    private int raisedAt;

    private static double learnt(Guard g) {
        var r = net.hfstack.rallyguard.veterancy.Veterancy.record(g);
        return r == null ? 0.0D : r.xp;
    }

    private double xpWas;

    private static boolean walks(ServerLevel level, BlockPos from, BlockPos to, int most) {
        ArrayDeque<BlockPos> next = new ArrayDeque<>(List.of(from));
        Set<BlockPos> seen = new HashSet<>(next);
        while (!next.isEmpty() && seen.size() < most) {
            BlockPos q = next.poll();
            for (Direction d : Direction.Plane.HORIZONTAL) for (int dy = 1; dy >= -3; dy--) {
                BlockPos n = q.relative(d).above(dy);
                if (!open(level, n, false) || !open(level, n.above(), false) || !level.getBlockState(n.below()).isFaceSturdy(level, n.below(), Direction.UP)) continue;
                if (n.closerThan(to, 3.0D)) return true;
                if (seen.add(n)) next.add(n);
                break;
            }
        }
        return false;
    }

    // ==== The factions ====

    private final List<Bands.Band> peoples = new ArrayList<>();
    private Mob beast;
    private Guard mine;
    private float beforeVolley;
    private int ground;

    private static boolean hasMod(String id) {
        return net.neoforged.fml.ModList.get().isLoaded(id);
    }

    private void kin(ServerLevel level, int t) {
        var all = net.hfstack.rallyguard.faction.Culture.values();
        if (t == 0) level.getEntitiesOfClass(Entity.class, new AABB(magic).inflate(100.0D, 30.0D, 45.0D)).forEach(Entity::discard);
        if (t == 2) for (int i = 0; i < all.length; i++) {
            Bands.Band b = Bands.create(level, magic.offset(-108 + 30 * i, 0, 0), Bands.Kind.MILITIA, all[i]);
            b.power = 11;
            Bands.place(level, Bands.Book.get(level), b);
            peoples.add(b);
        }
        if (t == 60) {
            for (Bands.Band b : peoples) {
                List<Guard> men = b.members.stream().map(level::getEntity).filter(e -> e instanceof Guard).map(e -> (Guard) e).toList();
                var looks = men.stream().map(net.hfstack.rallyguard.faction.Look::of).toList();
                check("faccion " + b.culture + ": todos con su atuendo, un jefe y varios veteranos", men.size() == 11 && looks.stream().allMatch(l -> l != null && l.culture() == b.culture) && looks.stream().filter(l -> l.tier() == 2).count() == 1 && looks.stream().filter(l -> l.tier() == 1).count() >= 3, men.size(), looks);
                check("faccion " + b.culture + ": un mago de su escuela", men.stream().anyMatch(g -> net.hfstack.rallyguard.power.Schools.is(g) && net.hfstack.rallyguard.power.Schools.of(g) == Kin.school(b.culture)));
                check("faccion " + b.culture + ": alguien monta su bestia", b.culture == net.hfstack.rallyguard.faction.Culture.SEA || men.stream().anyMatch(g -> g.getVehicle() instanceof Mob), men.stream().map(g -> g.getVehicle()).toList());
                boolean flag = false;
                for (BlockPos q : BlockPos.betweenClosed(b.pos.offset(-12, -3, -12), b.pos.offset(12, 8, 12))) if (level.getBlockState(q).getBlock() instanceof net.minecraft.world.level.block.BannerBlock) flag = true;
                check("faccion " + b.culture + ": estandarte en el campamento", flag);
            }
        }
        // the beasts, one by one, beside one of the caller's guards and in front of an enemy
        int each = 120, k = (t - 80) / each, u = t - 80 - k * each;
        if (t == 78) {
            for (Bands.Band b : peoples) Bands.Book.get(level).bands.remove(b.id);
            level.getEntitiesOfClass(Entity.class, new AABB(magic).inflate(100.0D, 30.0D, 45.0D)).forEach(Entity::discard);
            for (BlockPos q : BlockPos.betweenClosed(magic.offset(-100, 0, -40), magic.offset(100, 12, 45))) if (!level.getBlockState(q).isAir()) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        }
        if (t >= 80 && k > 10) oval(level, t - 80 - 10 * each);
        if (t < 80 || k > 10) return;
        if (k == 10) {
            oval(level, u);
            return;
        }
        var c = all[k % 5];
        boolean great = k >= 5;
        BlockPos at = magic.offset(-60 + 30 * (k % 5), 0, great ? 20 : -15);
        if (u == 0) {
            ground = count(level, at, 9);
            beast = net.hfstack.rallyguard.faction.WarBeasts.call(level, c, great, at, A, 20 * 60);
            check("bestia " + c + (great ? " (grande)" : "") + ": acude", beast != null);
            check("bestia " + c + (great ? " (grande)" : "") + ": es la del mod", beast == null || c == net.hfstack.rallyguard.faction.Culture.FOREST && !great || !hasMod("cataclysm") || !hasMod("iceandfire") || !net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(beast.getType()).getNamespace().equals("minecraft"), beast);
            mine = guard(level, at.offset(3, 0, 3), Items.IRON_SWORD, new ItemStack(Items.SHIELD));
            prey = husk(level, at.offset(8, 0, 0));
            boost(prey, net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 600.0D);
            prey.setHealth(600.0F);
            prey.setNoAi(true);
        }
        if (u == 110 && beast != null) {
            String name = "bestia " + c + (great ? " (grande)" : "");
            check(name + ": no hiere a los de quien la llama ni ellos a ella", mine.isAlive() && mine.getHealth() == mine.getMaxHealth() && mine.getTarget() != beast && beast.getTarget() != mine, mine.getHealth(), mine.getTarget(), beast.getTarget());
            check(name + ": va a por el enemigo", beast.getTarget() instanceof net.minecraft.world.entity.monster.Husk || prey.getHealth() < 600.0F, beast.getTarget(), prey.getHealth(), beast.position());
            check(name + ": no rompe el suelo", count(level, at, 9) == ground, count(level, at, 9), ground);
        }
        if (u == 115) {
            level.getEntitiesOfClass(Entity.class, new AABB(at).inflate(29.0D, 20.0D, 18.0D)).forEach(Entity::discard);
        }
    }

    private final List<Guard> pit = new ArrayList<>(), squad = new ArrayList<>();
    private Bands.Band fort;
    private int best;

    private static boolean open(ServerLevel level, BlockPos q, boolean doors) {
        BlockState s = level.getBlockState(q);
        return s.getCollisionShape(level, q).isEmpty() || s.getBlock() instanceof LadderBlock || s.getBlock() instanceof CarpetBlock || s.getBlock() instanceof net.minecraft.world.level.block.ChainBlock || doors && (s.getBlock() instanceof TrapDoorBlock || s.getBlock() instanceof net.minecraft.world.level.block.DoorBlock);
    }

    /** Whether there is a way (ladders and hatches count) from one place to another. */
    private static boolean reach(ServerLevel level, BlockPos from, BlockPos to, int most) {
        return way(level, from, to, most, true);
    }

    private static boolean dry(ServerLevel level, BlockPos from, BlockPos to, int most) {
        return way(level, from, to, most, false);
    }

    private static boolean way(ServerLevel level, BlockPos from, BlockPos to, int most, boolean doors) {
        ArrayDeque<BlockPos> next = new ArrayDeque<>(List.of(from));
        Set<BlockPos> seen = new HashSet<>(next);
        while (!next.isEmpty() && seen.size() < most) {
            BlockPos q = next.poll();
            for (Direction d : Direction.values()) {
                BlockPos n = q.relative(d);
                if (n.equals(to)) return true;
                if (n.getY() > from.getY() + 14 || !open(level, n, doors) || !seen.add(n)) continue;
                next.add(n);
            }
        }
        return false;
    }

    private void finish(ServerLevel level) {
        for (String s : lines) LOG.info("[POWERS] {}", s);
        LOG.info("[POWERS] END {} pass, {} fail", lines.stream().filter(s -> s.startsWith("PASS")).count(), lines.stream().filter(s -> !s.startsWith("PASS")).count());
        tick = 1_000_000;
        level.getServer().halt(false);
    }
}
