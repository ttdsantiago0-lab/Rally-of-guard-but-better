package net.hfstack.rallyguard.campaign;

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

    private void run(ServerLevel level) {
        if (tick == 1) for (int x = -9; x <= 12; x++) for (int z = -9; z <= 12; z++) level.setChunkForced(x, z, true);
        if (tick == 40) {
            level.setDayTime(1000L);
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
            Catapults.add(level, A, siegeAt, 0.0F);
            level.setBlockAndUpdate(siegeAt.offset(3, 0, 0), Blocks.BARREL.defaultBlockState());
            ((Container) level.getBlockEntity(siegeAt.offset(3, 0, 0))).setItem(0, new ItemStack(Items.COBBLESTONE, 8));
            far = husk(level, siegeAt.offset(38, 0, 6));
            far.addEffect(new net.minecraft.world.effect.MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 9999, 6));
        }
        if (tick == 490) check("paracaidas: se abre", jumper.hasEffect(MobEffects.SLOW_FALLING) || jumper.fallDistance < 6.0F && jumper.getY() < Y + 59, jumper.getY(), jumper.fallDistance);
        if (tick > 480 && tick < 1100) lowest = Math.min(lowest, faller.getHealth());
        // chiefs, their relic and their cellar
        if (tick == 500) {
            band = Bands.create(level, new BlockPos(-60, Y, -60), Bands.Kind.BANDITS, Bands.Culture.DESERT);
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
            if (chief != null) chief.hurt(level.damageSources().genericKill(), 1000.0F);
        }
        if (tick == 542) {
            check("jefe: deja la reliquia", level.getEntitiesOfClass(ItemEntity.class, new AABB(band.pos).inflate(30.0D), e -> e.getItem().is(ModItems.SIMOOM_JAR.get())).size() == 1);
            for (UUID id : List.copyOf(band.members)) if (level.getEntity(id) != null) level.getEntity(id).discard();
            arena = new BlockPos(110, Y, 0);
            Grand.raise(level, arena, true, A, "Prueba");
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
            Grand.raise(level, square, false, A, "Prueba");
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
            fort = Bands.create(level, new BlockPos(110, Y, -70), Bands.Kind.BANDITS, Bands.Culture.PLAINS);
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
            finish(level);
        }
    }

    private final List<Guard> pit = new ArrayList<>(), squad = new ArrayList<>();
    private Bands.Band fort;
    private int best;

    private static boolean open(ServerLevel level, BlockPos q, boolean doors) {
        BlockState s = level.getBlockState(q);
        return s.getCollisionShape(level, q).isEmpty() || s.getBlock() instanceof LadderBlock || s.getBlock() instanceof CarpetBlock || s.getBlock() instanceof net.minecraft.world.level.block.ChainBlock || doors && s.getBlock() instanceof TrapDoorBlock;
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
