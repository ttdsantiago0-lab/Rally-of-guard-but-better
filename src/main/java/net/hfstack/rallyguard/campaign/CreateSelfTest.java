package net.hfstack.rallyguard.campaign;

import com.mojang.logging.LogUtils;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.order.GuardModes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** Development only ({@code -Drally.createTest=true}): engineers with Create and Create Big Cannons in a real dedicated server. */
public final class CreateSelfTest {
    private static final Logger LOG = LogUtils.getLogger();
    private static final boolean ON = Boolean.getBoolean("rally.createTest");
    private static final UUID A = new UUID(41L, 1L), B = new UUID(41L, 2L);
    private static final int Y = 210;
    private final List<String> lines = new ArrayList<>();
    private int tick;

    private int turned;
    private final BlockPos model = new BlockPos(-40, Y, -30), site = new BlockPos(-20, Y, -30), crank = new BlockPos(0, Y, -30), auto = new BlockPos(20, Y, -30), big = new BlockPos(20, Y, 0);
    private final BlockPos turret = new BlockPos(60, Y, -30), desk = new BlockPos(52, Y, -24), radar = new BlockPos(52, Y, -36);
    private Guard mason, miller, gunner, bombardier, loader, operator, foe2, friend2;
    private Husk near, far;
    private Guard foe, friend;
    private ItemStack plan;
    private int planks, sees, may;

    private void check(String what, boolean ok, Object... seen) {
        lines.add((ok ? "PASS " : "FAIL ") + what + (ok ? "" : " " + Arrays.toString(seen)));
    }

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
    }

    private static Guard guard(ServerLevel level, BlockPos p, UUID owner) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, p, MobSpawnType.COMMAND);
        g.setOwnerId(owner);
        g.setPersistenceRequired();
        return g;
    }

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (!ON) return;
        ServerLevel level = event.getServer().overworld();
        tick++;
        try {
            run(level);
        } catch (Exception e) {
            LOG.error("[CREATE]", e);
            lines.add("FAIL tick " + tick + " threw " + e);
            finish(level);
        }
    }

    private void finish(ServerLevel level) {
        for (String s : lines) LOG.info("[CREATE] {}", s);
        LOG.info("[CREATE] END {} pass, {} fail", lines.stream().filter(s -> s.startsWith("PASS")).count(), lines.stream().filter(s -> s.startsWith("FAIL")).count());
        level.getServer().halt(false);
        tick = Integer.MIN_VALUE;
    }

    private void run(ServerLevel level) throws Exception {
        if (tick == 1) for (int x = -4; x <= 6; x++) for (int z = -6; z <= 2; z++) level.setChunkForced(x, z, true);
        if (tick == 40) {
            level.setDayTime(1000L);
            for (int x = -60; x <= 100; x++) for (int z = -95; z <= 30; z++) level.setBlock(new BlockPos(x, Y - 1, z), Blocks.STONE.defaultBlockState(), 2);
            WarRegistry.TEST_ONLINE.addAll(List.of(A, B));
            model(level);
            cannons(level);
            mason = guard(level, site.offset(-4, 0, 2), A);
            if (CreateRadars.installed()) turret(level);
            miller = guard(level, crank.offset(4, 0, 0), A);
            gunner = guard(level, auto.offset(-4, 0, 0), A);
            bombardier = guard(level, big.offset(-4, 0, 0), A);
        }
        if (tick == 60) {
            for (Guard g : List.of(mason, miller, gunner, bombardier)) {
                g.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SHOVEL));
                g.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            }
            plan(level);
            String why = Blueprints.start(level, mason, A, plan, false);
            check("plano: arranca", why == null, why);
            Duties.assign(level, miller, crank, false);
            Duties.assign(level, gunner, auto, true);
            Duties.assign(level, bombardier, big, true);
            near = husk(level, auto.offset(4, 0, -30)); // away from the turret: a round that misses breaks what it hits
            far = husk(level, big.offset(45, 0, 3));
        }
        if (tick > 60 && tick % 200 == 0) LOG.info("[CREATE] .. t={} obra={} canon={} | grande={} | {} {}", tick, Blueprints.working(mason.getUUID()), Duties.state(gunner), Duties.state(bombardier), near.getHealth(), far.getHealth());
        if (tick >= 200 && tick <= 500 && speed(level) != 0.0F) turned++; // most of the time: it may leave for a moment and come back
        if (CreateRadars.installed()) network(level);
        if (tick == 500) check("manivela: gira", turned > 150, turned, miller.position());
        if (tick == 900) {
            check("autocanon: carga, apunta y mata a 30 bloques", !near.isAlive() && chest(level, auto).countItem(item("createbigcannons:autocannon_cartridge")) < 64, near.getHealth(), chest(level, auto).countItem(item("createbigcannons:autocannon_cartridge")), Duties.state(gunner));
            check("canon grande: carga, apunta y mata a 45 bloques", !far.isAlive(), far.getHealth(), Duties.state(bombardier));
            if (!far.isAlive()) check("canon grande: gasta polvora y bala del cofre", chest(level, big).countItem(item("createbigcannons:solid_shot")) < 16
                    && chest(level, big).countItem(item("createbigcannons:powder_charge")) < 32);
            GuardModes.postAndMove(miller, Vec3.atBottomCenterOf(crank.offset(6, 0, 3)), 1.0D);
            foe = guard(level, big.offset(35, 0, -2), B);
            foe.setNoAi(true);
            friend = guard(level, big.offset(33, 0, -1), A);
            friend.setNoAi(true);
        }
        if (tick == 960) {
            check("manivela: otra orden la suelta", speed(level) == 0.0F, speed(level));
            WarRegistry.get(level.getServer()).set(A, B, WarRegistry.Relation.WAR);
        }
        if (tick == 1300) {
            check("canon: no dispara con un amigo al lado del enemigo", foe.isAlive() && foe.getHealth() >= foe.getMaxHealth() - 0.1F, foe.getHealth());
            friend.discard();
        }
        if (tick == 1500) LOG.info("[CREATE] enemigo: {}", Duties.why(level, bombardier, foe));
        if (tick == 1900) check("canon: en guerra, mata al guardia enemigo", !foe.isAlive(), foe.getHealth(), Duties.state(bombardier));
        if (tick == 1900) {
            check("plano: la obra es igual al modelo", !Blueprints.working(mason.getUUID()) && wrong(level).isEmpty(), Blueprints.last, wrong(level));
            check("plano: gasto justo", chest(level, site.offset(-4, 0, 0)).countItem(Items.OAK_PLANKS) == 64 - planks, chest(level, site.offset(-4, 0, 0)).countItem(Items.OAK_PLANKS), planks);
            int[] broken = {0};
            for (int i = 0; i < 3; i++) if (level.destroyBlock(site.offset(i, 1, 0), false)) broken[0]++;
            Container c = chest(level, site.offset(-4, 0, 0));
            for (int i = 0; i < c.getContainerSize(); i++) if (c.getItem(i).is(Items.OAK_PLANKS)) c.setItem(i, ItemStack.EMPTY);
            c.setItem(20, new ItemStack(Items.OAK_PLANKS, broken[0] - 1));
            Blueprints.start(level, mason, A, plan, false);
        }
        if (tick == 2300) {
            check("plano: repite y repara; dice lo que falta", wrong(level).size() == 1 && Blueprints.last.contains("oak_planks=1"), Blueprints.last, wrong(level));
            finish(level);
        }
    }

    /** A turret as a player would make it: an autocannon with automatic yaw, pitch and fire controllers, a radar and a network between them. */
    private void turret(ServerLevel level) {
        BlockState motor = block("create:creative_motor").defaultBlockState();
        level.setBlockAndUpdate(turret.below(2), motor.setValue(BlockStateProperties.FACING, Direction.UP));
        level.setBlockAndUpdate(turret.below(), block("create_radar:auto_yaw_controller").defaultBlockState().setValue(BlockStateProperties.FACING, Direction.DOWN));
        mount(level, turret, "createbigcannons.cannons.autocannon.AutocannonBlock", "cast_iron_autocannon_breech", "cast_iron_autocannon_recoil_spring", "cast_iron_autocannon_barrel", "cast_iron_autocannon_barrel");
        level.setBlockAndUpdate(turret.north(), block("create_radar:auto_pitch_controller").defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
        level.setBlockAndUpdate(turret.north(2), motor.setValue(BlockStateProperties.FACING, Direction.SOUTH));
        level.setBlockAndUpdate(turret.east(), block("create_radar:fire_controller").defaultBlockState());
        ((Container) level.getBlockEntity(turret.offset(0, 0, 2))).setItem(0, rounds());
        level.setBlockAndUpdate(desk, block("create_radar:network_filterer").defaultBlockState());
        level.setBlockAndUpdate(radar.below(), motor.setValue(BlockStateProperties.FACING, Direction.UP));
        level.setBlockAndUpdate(radar, block("create_radar:radar_bearing").defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
        level.setBlockAndUpdate(radar.above(), block("create_radar:radar_receiver_block").defaultBlockState().setValue(BlockStateProperties.FACING, Direction.EAST));
        level.setBlockAndUpdate(radar.above(2), block("create_radar:creative_radar_plate").defaultBlockState());
        CreateRadars.claim(level, radar, A);
        CreateRadars.claim(level, desk, A);
    }

    private void network(ServerLevel level) {
        if (tick == 64) for (BlockPos q : List.of(turret.below(2), turret.north(2), radar.below())) Reflect.call(Reflect.get(level.getBlockEntity(q), "generatedSpeed"), "setValue", q.equals(radar.below()) ? 64 : 128);
        if (tick == 62) level.setBlockAndUpdate(turret.west(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        if (tick == 70) {
            check("torreta de Create: armada", (boolean) Reflect.call(level.getBlockEntity(turret), "isRunning"));
            Object bearing = level.getBlockEntity(radar);
            Reflect.call(bearing, "assemble");
            check("radar de Create: gira", (boolean) Reflect.call(bearing, "isRunning"), Reflect.get(bearing, "lastException"), Reflect.call(bearing, "getSpeed"), Reflect.call(bearing, "getRange"));
            Object weapons = Reflect.callStatic(Reflect.type("com.happysg.radar.block.behavior.networks.WeaponNetworkData"), "get", level), gun = Reflect.call(weapons, "getOrCreateGroup", level.dimension(), turret);
            check("torreta de Create: controladores puestos", (boolean) Reflect.call(weapons, "tryMergeIntoGroup", gun, turret.below(), turret.north(), turret.east()));
            Object net = Reflect.callStatic(Reflect.type("com.happysg.radar.block.behavior.networks.NetworkData"), "get", level), group = Reflect.call(net, "getOrCreateGroup", level.dimension(), desk);
            Class<?> kind = Reflect.type("com.happysg.radar.block.behavior.networks.NetworkData$RadarKind");
            Reflect.call(net, "attachRadar", group, radar, java.util.Arrays.stream(kind.getEnumConstants()).filter(k -> k.toString().equals("BEARING")).findFirst().orElseThrow());
            Reflect.call(net, "attachWeaponEndpoint", group, turret.north(), turret);
            loader = guard(level, turret.offset(-3, 0, 2), A);
            operator = guard(level, desk.offset(2, 0, 0), A);
        }
        if (tick == 90) {
            loader.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(net.hfstack.rallyguard.item.ModItems.RAMROD.get()));
            operator.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SHOVEL));
            GuardModes.postHere(loader);
            GuardModes.postHere(operator);
        }
        if (tick == 110) check("operador: va al radar", Duties.volunteer(level, operator, true) && Duties.has(operator));
        if (tick == 700) check("artillero: va solo a la torreta y solo la carga", Duties.has(loader) && CreateRadars.selfAiming(level, turret), Duties.state(loader), Reflect.call(level.getBlockEntity(turret), "isRunning"), loader.position(), loader.getTarget(), loader.getMainHandItem());
        if (tick == 1000) {
            gunner.discard(); // only the turret is left on this side
            foe2 = guard(level, turret.offset(22, 0, -24), B);
            foe2.setNoAi(true);
            friend2 = guard(level, turret.offset(20, 0, -14), A);
            friend2.setNoAi(true);
        }
        if (tick == 1090) check("radar de Create: avisa y marca al enemigo, no al nuestro", foe2.hasEffect(net.minecraft.world.effect.MobEffects.GLOWING) && !friend2.hasEffect(net.minecraft.world.effect.MobEffects.GLOWING) || !foe2.isAlive(), foe2.getActiveEffects(),
                ((java.util.Collection<?>) Reflect.call(level.getBlockEntity(radar), "getTracks")).size(), Reflect.call(level.getBlockEntity(radar), "getRange"));
        if (tick > 1000 && tick < 1400 && tick % 40 == 0) LOG.info("[CREATE] .. torreta: {} blanco={} vida={} carga={} pistas={}", CreateRadars.picked, Reflect.get(level.getBlockEntity(desk), "activeTrackCache"), foe2.getHealth(), Duties.state(loader), ((java.util.Collection<?>) Reflect.get(level.getBlockEntity(desk), "cachedTracks")).size());
        if (tick > 1010 && tick < 1290) {
            var all = new java.util.ArrayList<Object>((java.util.Collection<?>) Reflect.call(level.getBlockEntity(radar), "getTracks"));
            String id = friend2.getUUID().toString();
            if (all.stream().anyMatch(t -> id.equals(Reflect.call(t, "id")))) sees++;
            if (CreateRadars.fair(level.getBlockEntity(desk), all).stream().anyMatch(t -> id.equals(Reflect.call(t, "id")))) may++;
        }
        if (tick == 1290) {
            check("operador: elige al enemigo de guerra", CreateRadars.picked > 0, CreateRadars.picked);
            check("torreta de Create: mata al guardia enemigo", !foe2.isAlive(), foe2.getHealth());
            check("torreta de Create: el nuestro sigue entero", friend2.isAlive() && friend2.getHealth() == friend2.getMaxHealth(), friend2.getHealth());
            check("torreta automatica: nunca elige a uno de los nuestros", sees > 20 && may == 0, sees, may);
        }
    }

    private static Husk husk(ServerLevel level, BlockPos p) {
        Husk h = EntityType.HUSK.spawn(level, p, MobSpawnType.COMMAND);
        h.setNoAi(true);
        h.setPersistenceRequired();
        return h;
    }

    private static Container chest(ServerLevel level, BlockPos near) {
        for (BlockPos q : BlockPos.betweenClosed(near.offset(-3, 0, -3), near.offset(3, 1, 3))) if (level.getBlockEntity(q) instanceof Container c && level.getBlockState(q).is(Blocks.BARREL)) return c;
        throw new IllegalStateException("no barrel at " + near);
    }

    private float speed(ServerLevel level) {
        return (float) Reflect.call(level.getBlockEntity(crank), "getSpeed");
    }

    private void model(ServerLevel level) {
        for (int x = 0; x < 6; x++) for (int z = 0; z < 5; z++) for (int y = 0; y < 3; y++) {
            boolean edge = x == 0 || x == 5 || z == 0 || z == 4;
            if (!edge || x == 2 && z == 0 && y < 2 && false) continue;
            level.setBlockAndUpdate(model.offset(x, y, z), Blocks.OAK_PLANKS.defaultBlockState());
        }
        // a door, a stair, a torch and a line of Create's shafts with a belt
        BlockState door = Blocks.OAK_DOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
        level.setBlock(model.offset(3, 0, 4), door, 2);
        level.setBlock(model.offset(3, 1, 4), door.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 2);
        level.setBlockAndUpdate(model.offset(1, 0, 1), Blocks.STONE_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
        level.setBlockAndUpdate(model.offset(4, 1, 1), Blocks.WALL_TORCH.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
        BlockState shaft = block("create:shaft").defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Z);
        level.setBlockAndUpdate(model.offset(1, 0, 3), shaft);
        level.setBlockAndUpdate(model.offset(4, 0, 3), shaft);
        Reflect.callStatic(Reflect.type("com.simibubi.create.content.kinetics.belt.item.BeltConnectorItem"), "createBelts", level, model.offset(1, 0, 3), model.offset(4, 0, 3));
        for (BlockPos q : BlockPos.betweenClosed(model, model.offset(5, 2, 4))) if (level.getBlockState(q).is(Blocks.OAK_PLANKS)) planks++;

        level.setBlockAndUpdate(site.offset(-5, 0, 0), Blocks.BARREL.defaultBlockState());
        Container c = (Container) level.getBlockEntity(site.offset(-5, 0, 0));
        c.setItem(0, new ItemStack(Items.OAK_PLANKS, 64));
        c.setItem(1, new ItemStack(Items.OAK_DOOR, 2));
        c.setItem(2, new ItemStack(Items.STONE_STAIRS, 2));
        c.setItem(3, new ItemStack(Items.TORCH, 4));
        c.setItem(4, new ItemStack(item("create:belt_connector"), 4));
        c.setItem(5, new ItemStack(item("create:shaft"), 8));

        level.setBlockAndUpdate(crank.below(), block("create:shaft").defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Y));
        level.setBlockAndUpdate(crank, block("create:hand_crank").defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
    }

    @SuppressWarnings("unchecked")
    private void plan(ServerLevel level) throws Exception {
        StructureTemplate t = new StructureTemplate();
        t.fillFromWorld(level, model, new BlockPos(6, 3, 5), true, Blocks.AIR);
        Path dir = (Path) staticField("com.simibubi.create.foundation.utility.CreatePaths", "UPLOADED_SCHEMATICS_DIR");
        Files.createDirectories(dir.resolve("Prueba"));
        NbtIo.writeCompressed(t.save(new CompoundTag()), dir.resolve("Prueba").resolve("casa.nbt"));
        plan = (ItemStack) Reflect.callStatic(Reflect.type("com.simibubi.create.content.schematics.SchematicItem"), "create", level, "casa.nbt", "Prueba");
        plan.set((DataComponentType<BlockPos>) staticField("com.simibubi.create.AllDataComponents", "SCHEMATIC_ANCHOR"), site);
        plan.set((DataComponentType<Boolean>) staticField("com.simibubi.create.AllDataComponents", "SCHEMATIC_DEPLOYED"), true);
    }

    private static Object staticField(String type, String name) throws ReflectiveOperationException {
        return Reflect.type(type).getField(name).get(null);
    }

    private List<String> wrong(ServerLevel level) {
        List<String> out = new ArrayList<>();
        for (BlockPos q : BlockPos.betweenClosed(BlockPos.ZERO, new BlockPos(5, 2, 4))) {
            BlockState want = level.getBlockState(model.offset(q)), is = level.getBlockState(site.offset(q));
            if (want != is) out.add(q.toShortString() + " " + want + " / " + is);
        }
        return out;
    }

    private void cannons(ServerLevel level) {
        mount(level, auto, "createbigcannons.cannons.autocannon.AutocannonBlock", "cast_iron_autocannon_breech", "cast_iron_autocannon_recoil_spring", "cast_iron_autocannon_barrel", "cast_iron_autocannon_barrel");
        mount(level, big, "createbigcannons.cannons.big_cannons.BigCannonBlock", "cast_iron_sliding_breech", "cast_iron_cannon_chamber", "cast_iron_cannon_chamber", "cast_iron_cannon_barrel", "cast_iron_cannon_barrel", "cast_iron_cannon_barrel");
        Container a = (Container) level.getBlockEntity(auto.offset(0, 0, 2)), b = (Container) level.getBlockEntity(big.offset(0, 0, 2));
        a.setItem(0, rounds());
        b.setItem(0, new ItemStack(item("createbigcannons:powder_charge"), 32));
        b.setItem(1, new ItemStack(item("createbigcannons:solid_shot"), 16));
    }

    /** Whole cartridges: a loose round is no use to an autocannon. */
    private static ItemStack rounds() {
        return ((ItemStack) Reflect.call(item("createbigcannons:ap_autocannon_round"), "getCreativeTabCartridgeItem")).copyWithCount(64);
    }

    private void mount(ServerLevel level, BlockPos at, String type, String... parts) {
        level.setBlockAndUpdate(at.offset(0, 0, 2), Blocks.BARREL.defaultBlockState());
        level.setBlockAndUpdate(at, block("createbigcannons:cannon_mount").defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST));
        for (int i = 0; i < parts.length; i++) {
            BlockPos q = at.offset(i - 1, 2, 0);
            BlockState s = block("createbigcannons:" + parts[i]).defaultBlockState();
            if (s.hasProperty(BlockStateProperties.FACING)) s = s.setValue(BlockStateProperties.FACING, Direction.EAST);
            level.setBlockAndUpdate(q, s);
            Reflect.callStatic(Reflect.type("rbasamoyai." + type), "onPlace", level, q);
        }
        if (at == turret) return; // put together with redstone, as a player would
        Object be = level.getBlockEntity(at);
        Reflect.call(be, "onRedstoneUpdate", true, false, false, false, 0);
        check("banco: canon armado en " + at.toShortString(), (boolean) Reflect.call(be, "isRunning"), Reflect.get(be, "lastException"));
    }
}
