package net.hfstack.rallyguard.campaign;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.compat.Claims;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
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

/** Development only ({@code -Drally.airTest=true}): a small levitite airship with a guard at its wheel, and the quartermaster's rounds. */
public final class AirSelfTest {
    private static final Logger LOG = LoggerFactory.getLogger("Rally/Air");
    private static final boolean ON = Boolean.getBoolean("rally.airTest");
    private static final UUID A = new UUID(98L, 1L);
    private static final int Y = 150, END = 5200;
    private static final BlockPos SHIP = new BlockPos(8, Y, 8), HOME = new BlockPos(8, Y, 150);
    private final List<String> lines = new ArrayList<>();
    private int tick;

    private void check(String what, boolean ok, Object... seen) {
        String s = (ok ? "PASS " : "FAIL ") + what + " " + Arrays.toString(seen);
        LOG.info("[AIR] .. {} {}", tick, s);
        lines.add(s);
    }

    private static boolean put(ServerLevel level, BlockPos p, String state) {
        try {
            return level.setBlock(p, BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), state, false).blockState(), 18);
        } catch (CommandSyntaxException e) {
            LOG.warn("[AIR] {}: {}", state, e.getMessage());
            return false;
        }
    }

    private static Guard guard(ServerLevel level, BlockPos p, int rank) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, p, MobSpawnType.COMMAND);
        g.setOwnerId(A);
        g.setPersistenceRequired();
        GuardModes.postHere(g);
        var r = Veterancy.edit(level, g.getUUID());
        r.rank = rank;
        r.xp = Veterancy.xpFor(rank) + 1;
        Kit.later(level.getServer(), 14, () -> {
            g.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            g.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        });
        return g;
    }

    private static void floor(ServerLevel level, BlockPos c, int rx, int rz) {
        for (int x = -rx; x <= rx; x++) for (int z = -rz; z <= rz; z++) level.setBlock(c.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 2);
    }

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (!ON || tick < 0) return;
        ServerLevel level = event.getServer().overworld();
        tick++;
        try {
            if (tick == 1) {
                for (int x = -8; x <= 8; x++) for (int z = -16; z <= 12; z++) level.setChunkForced(x, z, true);
                event.getServer().tickRateManager().setTickRate(60.0F);
                level.setDayTime(4000L);
                level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT).set(false, event.getServer());
                level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false, event.getServer());
                WarRegistry.TEST_ONLINE.add(A);
                me = FakePlayerFactory.get(level, new GameProfile(A, "Prueba"));
                Kit.TEST_PLAYERS.put(A, me);
            }
            stock(level);
            if (Pilots.ready()) ship(level);
            else if (tick == 60) check("sin Aeronautics: no hay pilotos y no pasa nada", Pilots.sit(me) == 0 && Pilots.order(me, Pilots.Course.FOLLOW, null) == 0);
        } catch (RuntimeException | LinkageError e) {
            LOG.error("[AIR]", e);
            lines.add("FAIL tick " + tick + " threw " + e);
            tick = END;
        }
        if (tick >= (Pilots.ready() ? END : 2400)) {
            for (String s : lines) LOG.info("[AIR] {}", s);
            LOG.info("[AIR] END {} pass, {} fail", lines.stream().filter(s -> s.startsWith("PASS")).count(), lines.stream().filter(s -> !s.startsWith("PASS")).count());
            tick = -1_000_000_000;
            event.getServer().halt(false);
        }
    }

    // ==== The ship ====

    private ServerPlayer me;
    private Object ship;
    private BlockPos anchor, wheel, hold;
    private Guard pilot;
    private double close = 999.0D;

    private BlockPos aboard(BlockPos p) {
        return p.subtract(SHIP).offset(anchor);
    }

    private void build(ServerLevel level) {
        List<BlockPos> all = new ArrayList<>();
        for (int x = -4; x <= 4; x++) for (int z = -5; z <= 7; z++) {
            put(level, SHIP.offset(x, 0, z), (x + z) % 2 == 0 ? "aeronautics:levitite" : "minecraft:spruce_planks");
            all.add(SHIP.offset(x, 0, z));
        }
        List<Object[]> list = new ArrayList<>(Arrays.asList(new Object[][]{
                {0, 1, 1, "simulated:steering_wheel[facing=south,on_floor=true]"}, {0, 1, 2, "create:red_seat"},
                {0, 1, 3, "create:creative_motor[facing=south]"}, {0, 1, 4, "simulated:analog_transmission[axis=z]"}, {0, 1, 5, "simulated:throttle_lever[face=floor,facing=north]"},
                {3, 1, -4, "aeronautics:adjustable_burner"}, {2, 1, -4, "simulated:throttle_lever[face=floor,facing=north]"}, {-3, 1, -4, "minecraft:barrel"}}));
        for (int s = -1; s <= 1; s += 2) { // a comparator reads each side of the wheel; that side's signal parts that side's propeller from the engine
            list.add(new Object[]{s, 1, 4, "create:cogwheel[axis=z]"});
            list.add(new Object[]{2 * s, 1, 4, "create:cogwheel[axis=z]"});
            list.add(new Object[]{2 * s, 1, 5, "create:shaft[axis=z]"});
            list.add(new Object[]{2 * s, 1, 6, "create:clutch[axis=z]"});
            list.add(new Object[]{2 * s, 1, 7, "aeronautics:wooden_propeller[facing=south]"});
            list.add(new Object[]{s, 1, 1, "minecraft:comparator[facing=" + (s < 0 ? "east" : "west") + "]"});
            list.add(new Object[]{2 * s, 1, 1, "minecraft:repeater[facing=" + (s < 0 ? "east" : "west") + "]"});
            list.add(new Object[]{3 * s, 1, 1, "minecraft:redstone_wire"});
            for (int z = 1; z <= 6; z++) list.add(new Object[]{4 * s, 1, z, "minecraft:redstone_wire"});
            list.add(new Object[]{3 * s, 1, 6, "minecraft:redstone_wire"});
        }
        for (Object[] o : list) {
            BlockPos p = SHIP.offset((int) o[0], (int) o[1], (int) o[2]);
            if (!put(level, p, (String) o[3])) check("nave: pieza " + o[3], false);
            all.add(p);
        }
        for (BlockPos p : all) level.setBlock(p, net.minecraft.world.level.block.Block.updateFromNeighbourShapes(level.getBlockState(p), level, p), 18);
        for (BlockPos p : all) level.updateNeighborsAt(p, level.getBlockState(p).getBlock());
        Reflect.call(Reflect.get(level.getBlockEntity(SHIP.offset(0, 1, 3)), "generatedSpeed"), "setValue", 256);
        blocks = all;
    }

    private List<BlockPos> blocks;

    private void assemble(ServerLevel level) {
        try {
            Class<?> box = Reflect.type("dev.ryanhcode.sable.companion.math.BoundingBox3i"), ic = Reflect.type("dev.ryanhcode.sable.companion.math.BoundingBox3ic");
            Object b = box.getConstructor(int.class, int.class, int.class, int.class, int.class, int.class).newInstance(SHIP.getX() - 4, SHIP.getY(), SHIP.getZ() - 5, SHIP.getX() + 4, SHIP.getY() + 1, SHIP.getZ() + 7);
            ship = Reflect.type("dev.ryanhcode.sable.api.SubLevelAssemblyHelper").getMethod("assembleBlocks", ServerLevel.class, BlockPos.class, Iterable.class, ic).invoke(null, level, SHIP, blocks, b);
            anchor = (BlockPos) Reflect.call(Reflect.call(ship, "getPlot"), "getCenterBlock");
            wheel = aboard(SHIP.offset(0, 1, 1));
            hold = aboard(SHIP.offset(-3, 1, -4));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e.getCause() == null ? e : e.getCause());
        }
    }

    private void log(ServerLevel level) {
        Pilots.Helm h = pilot == null ? null : Pilots.HELMS.get(pilot.getUUID());
        Vec3 c = Decks.centre(ship);
        LOG.info("[AIR] .. {} nave {} rumbo {} {}", tick, String.format("%.1f %.1f %.1f", c.x, c.y, c.z), String.format("%.0f", h == null ? 0.0D : h.yaw), h == null ? "sin piloto" : String.format("%s avance %.2f quiere %.2f gas %.2f timon %.2f (signo %d, proa %d) giro %.2f libre %.0f alza %.2f sube %.2f", h.course, h.ahead, h.wanted, h.power, h.ask, h.turn, h.nose, h.rate, h.free, h.lift, h.climb));
    }

    private void gears(ServerLevel level) {
        StringBuilder out = new StringBuilder();
        for (int[] p : new int[][]{{0, 3}, {0, 4}, {-1, 4}, {-2, 4}, {-2, 6}, {-2, 7}, {2, 6}, {2, 7}}) {
            BlockEntity b = level.getBlockEntity(aboard(SHIP.offset(p[0], 1, p[1])));
            out.append(b == null ? "nada" : BuiltInRegistries.BLOCK.getKey(b.getBlockState().getBlock()).getPath() + "=" + Reflect.call(b, "getSpeed")).append(' ');
            if (p[1] == 7 && b != null) out.append("empuje ").append(Reflect.call(b, "getThrust")).append(' ');
        }
        var k = level.getChunkAt(wheel);
        LOG.info("[AIR] .. {} plot {} estado {} entidades {} late {} borde {}", tick, k.getPos(), k.getFullStatus(), level.areEntitiesLoaded(k.getPos().toLong()), level.shouldTickBlocksAt(k.getPos().toLong()), level.getWorldBorder().isWithinBounds(wheel));
        LOG.info("[AIR] .. {} maquina {} palanca {} volante {} de {} masa {}", tick, out, state(level, SHIP.offset(0, 1, 5)), Reflect.call(level.getBlockEntity(wheel), "getAngle"), Reflect.get(level.getBlockEntity(wheel), "targetAngleToUpdate"), Reflect.call(Reflect.call(ship, "getMassTracker"), "getMass"));
    }

    private int state(ServerLevel level, BlockPos p) {
        return (int) Reflect.call(level.getBlockEntity(aboard(p)), "getState");
    }

    private void ship(ServerLevel level) {
        if (tick == 60) build(level);
        if (tick == 90) {
            assemble(level);
            check("nave: Sable la arma", ship != null && Decks.at(level, wheel) == ship && Decks.machines(level, ship).size() > 8, Decks.centre(ship), Decks.machines(level, ship).size());
        }
        if (tick < 90) return;
        if (tick % 100 == 0) log(level);
        if (tick % 400 == 199 || tick == 340) gears(level);
        if (tick == 200) {
            Vec3 c = Decks.centre(ship);
            check("nave: flota sola", Math.abs(c.y - Y) < 6.0D, c);
            floor(level, SHIP.offset(11, 0, 0), 4, 4);
            me.setPos(Vec3.atBottomCenterOf(SHIP.offset(9, 0, 2)));
            pilot = guard(level, SHIP.offset(9, 0, 0), 5);
        }
        if (tick == 240) {
            me.getInventory().clearContent();
            int ok = Pilots.sit(me);
            Pilots.Helm h = Pilots.HELMS.get(pilot.getUUID());
            check("piloto: se sienta al timon", ok == 1 && pilot.isPassenger() && h != null, ok, pilot.position(), pilot.getVehicle());
            check("piloto: sabe que palanca es el gas y cual la altura", h != null && h.levers.size() == 2 && h.has(Pilots.Works.THRUST) && h.has(Pilots.Works.LIFT), h == null ? 0 : h.levers.size());
        }
        if (tick == 230) check("nave: sus maquinas andan (Edge no las para)", Math.abs((float) Reflect.call(level.getBlockEntity(aboard(SHIP.offset(0, 1, 3))), "getSpeed")) > 200.0F, Reflect.call(level.getBlockEntity(aboard(SHIP.offset(0, 1, 3))), "getSpeed"));
        if (tick == 260) check("piloto: cierra el gas al tomarla", state(level, SHIP.offset(0, 1, 5)) == 15, state(level, SHIP.offset(0, 1, 5)));
        if (tick == 300) {
            for (BlockPos q : BlockPos.betweenClosed(SHIP.offset(4, -1, -5), SHIP.offset(16, -1, 5))) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
            check("piloto: va en su asiento, con la nave", Decks.world(level, pilot.position()).distanceTo(Decks.world(level, wheel)) < 3.5D, pilot.position(), Decks.world(level, wheel));
            Vec3 c = Decks.centre(ship);
            start = c;
            check("piloto: /piloto ir", Pilots.order(me, Pilots.Course.GO, new Vec3(70.0D, Y, -90.0D)) == 1);
        }
        if (tick == 1900) {
            Vec3 c = Decks.centre(ship);
            Pilots.Helm h = Pilots.HELMS.get(pilot.getUUID());
            check("piloto: llega volando con sus mandos", Kit.flat(c, new Vec3(70.0D, 0, -90.0D)) < 22.0D, c, Kit.flat(c, start));
            check("piloto: y se queda", h != null && h.course == Pilots.Course.HOLD && h.speed < 1.0D, h == null ? "-" : h.course + " " + h.speed);
            // a wall in the way home
            for (int x = -30; x <= 110; x++) for (int y = -12; y <= 20; y++) level.setBlock(new BlockPos(x, Y + y, -20), Blocks.STONE.defaultBlockState(), 2);
            Pilots.order(me, Pilots.Course.GO, new Vec3(40.0D, Y, 60.0D));
        }
        if (tick > 1900 && tick < 3400) close = Math.min(close, Decks.bounds(ship).minZ > -19.0D ? -1.0D : -20.0D - Decks.bounds(ship).maxZ);
        if (tick == 3400) {
            Pilots.Helm h = Pilots.HELMS.get(pilot.getUUID());
            check("piloto: se para antes del muro", close > 0.5D && h != null && h.speed < 0.6D, close, Decks.centre(ship), h == null ? "-" : h.speed);
            check("piloto: pide altura con la otra palanca para pasarlo", state(level, SHIP.offset(2, 1, -4)) > 8, state(level, SHIP.offset(2, 1, -4)));
            for (int x = -30; x <= 110; x++) for (int y = -12; y <= 20; y++) level.setBlock(new BlockPos(x, Y + y, -20), Blocks.AIR.defaultBlockState(), 2);
            me.setPos(Decks.centre(ship).add(-60.0D, 0.0D, 30.0D));
            check("piloto: /piloto seguir", Pilots.order(me, Pilots.Course.FOLLOW, null) == 1);
        }
        if (tick == 4700) {
            Vec3 c = Decks.centre(ship);
            check("piloto: sigue a su dueño", Kit.flat(c, me.position()) < 30.0D, c, me.position());
            Pilots.order(me, Pilots.Course.HOLD, null);
        }
        if (tick == 5000) {
            check("piloto: quieto", Pilots.HELMS.get(pilot.getUUID()).speed < 0.6D, Pilots.HELMS.get(pilot.getUUID()).speed);
            pilot.stopRiding();
        }
        if (tick == 5010) check("piloto: si deja el asiento, el gas se cierra y suelta el timon", !Pilots.HELMS.containsKey(pilot.getUUID()) && state(level, SHIP.offset(0, 1, 5)) == 15 && !(boolean) Reflect.get(level.getBlockEntity(wheel), "held"), state(level, SHIP.offset(0, 1, 5)));
    }

    private Vec3 start = Vec3.ZERO;

    // ==== The quartermaster ====

    private Guard keeper;
    private Mule mule;
    private boolean seen;

    private Container box(ServerLevel level, int x, int z) {
        return (Container) level.getBlockEntity(HOME.offset(x, 0, z));
    }

    private static int count(Container c, Item i) {
        return c.countItem(i);
    }

    private void claim(ServerLevel level) {
        if (Claims.installed()) try {
            Object api = Class.forName("xaero.pac.common.server.api.OpenPACServerAPI").getMethod("get", net.minecraft.server.MinecraftServer.class).invoke(null, level.getServer());
            Object man = api.getClass().getMethod("getServerClaimsManager").invoke(api);
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) Class.forName("xaero.pac.common.server.claims.api.IServerClaimsManagerAPI").getMethod("claim", net.minecraft.resources.ResourceLocation.class, UUID.class, int.class, int.class, int.class, boolean.class)
                    .invoke(man, level.dimension().location(), A, -1, (HOME.getX() >> 4) + x, (HOME.getZ() >> 4) + z, false);
        } catch (ReflectiveOperationException e) {
            check("claims: se pueden poner en la prueba", false, e);
        }
    }

    private void named(ServerLevel level, int x, int z, String name) {
        BlockPos p = HOME.offset(x, 0, z);
        level.setBlockAndUpdate(p, Blocks.BARREL.defaultBlockState());
        BlockEntity b = level.getBlockEntity(p);
        b.applyComponents(net.minecraft.core.component.DataComponentMap.builder().set(DataComponents.CUSTOM_NAME, Component.literal(name)).build(), net.minecraft.core.component.DataComponentPatch.EMPTY);
    }

    private void stock(ServerLevel level) {
        boolean burner = ModList.get().isLoaded("create"), grid = ModList.get().isLoaded("shieldgrid");
        if (tick == 60) {
            floor(level, HOME, 24, 24);
            keeper = guard(level, HOME, 3);
            named(level, -8, 0, "Almacén");
            named(level, 8, 0, "Armería");
            named(level, 8, 4, "privado");
            named(level, 0, 9, "Cocina");
            level.setBlockAndUpdate(HOME.offset(-4, 0, 8), Blocks.FURNACE.defaultBlockState());
            if (burner) put(level, HOME.offset(4, 0, -8), "create:blaze_burner[blaze=smouldering]");
            if (grid) put(level, HOME.offset(-4, 0, -8), "shieldgrid:shield_generator");
            Container a = box(level, -8, 0);
            a.setItem(0, new ItemStack(Items.ARROW, 64));
            a.setItem(1, new ItemStack(Items.ARROW, 64));
            a.setItem(2, new ItemStack(Items.COAL, 64));
            a.setItem(3, new ItemStack(Items.COAL, 64));
            a.setItem(4, new ItemStack(Items.BREAD, 40));
            a.setItem(5, new ItemStack(Items.DIAMOND, 7));
            a.setItem(6, new ItemStack(Items.COAL, 64));
            mule = EntityType.MULE.spawn(level, HOME.offset(14, 0, 14), MobSpawnType.COMMAND);
            mule.setTamed(true);
            mule.setOwnerUUID(A);
            mule.getSlot(499).set(new ItemStack(Items.CHEST));
            mule.setNoAi(true);
            mule.setPersistenceRequired();
        }
        if (tick == 100) {
            me.setPos(Vec3.atBottomCenterOf(HOME.offset(0, 0, 2)));
            me.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            if (Claims.installed()) check("intendente: en tierra de nadie no", Quartermaster.mark(me, HOME.offset(-8, 0, 0), true, false, 64) == 0);
            claim(level);
            check("intendente: marca el almacen", Quartermaster.mark(me, HOME.offset(-8, 0, 0), true, false, 64) == 1 && Quartermaster.is(keeper));
            check("intendente: lo privado no se toca", Quartermaster.mark(me, HOME.offset(8, 0, 4), false, false, 64) == 0);
            check("intendente: armeria, cocina y horno saben lo que piden", Quartermaster.mark(me, HOME.offset(8, 0, 0), false, false, 96) == 1 && Quartermaster.mark(me, HOME.offset(0, 0, 9), false, false, 32) == 1 && Quartermaster.mark(me, HOME.offset(-4, 0, 8), false, false, 16) == 1);
            if (burner) check("intendente: quemador de blaze", Quartermaster.mark(me, HOME.offset(4, 0, -8), false, false, 64) == 1);
            if (grid) check("intendente: generador de escudos", Quartermaster.mark(me, HOME.offset(-4, 0, -8), false, false, 32) == 1);
            me.setPos(Vec3.atBottomCenterOf(HOME.offset(13, 0, 13)));
            me.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COAL));
            check("intendente: anden para cargar la mula", Quartermaster.mark(me, me.blockPosition(), false, true, 32) == 1);
            me.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
        if (tick > 100 && tick < 2200 && keeper.getOffhandItem().is(Items.ARROW)) seen = true;
        if (tick > 100 && tick < 2200 && tick % 200 == 0) LOG.info("[AIR] .. {} intendente {} lleva {} entregado {}", tick, keeper.blockPosition(), keeper.getOffhandItem(), Quartermaster.delivered);
        if (tick == 2200) {
            Container a = box(level, -8, 0);
            check("intendente: la armeria tiene sus flechas", count(box(level, 8, 0), Items.ARROW) >= 80, count(box(level, 8, 0), Items.ARROW));
            check("intendente: la carga se le ve en la mano", seen);
            check("intendente: la cocina tiene pan", count(box(level, 0, 9), Items.BREAD) >= 24, count(box(level, 0, 9), Items.BREAD));
            check("intendente: el horno tiene carbon en su sitio", box(level, -4, 8).getItem(1).is(Items.COAL) && box(level, -4, 8).getItem(0).isEmpty(), box(level, -4, 8).getItem(1));
            if (burner) check("intendente: el quemador arde", (int) Reflect.call(level.getBlockEntity(HOME.offset(4, 0, -8)), "getRemainingBurnTime") > 0, Reflect.call(level.getBlockEntity(HOME.offset(4, 0, -8)), "getRemainingBurnTime"));
            if (grid) check("intendente: el generador tiene carbon", box(level, -4, -8).getItem(0).is(Items.COAL), box(level, -4, -8).getItem(0));
            int onMule = PackMule.chest(mule).stream().filter(s -> s.get().is(Items.COAL)).mapToInt(s -> s.get().getCount()).sum();
            check("intendente: la mula del anden sale cargada", onMule >= 24, onMule);
            check("intendente: lo que nadie pide no se mueve", count(a, Items.DIAMOND) == 7 && count(box(level, 8, 4), Items.ARROW) == 0);
            int arrows = count(a, Items.ARROW) + count(box(level, 8, 0), Items.ARROW) + (keeper.getOffhandItem().is(Items.ARROW) ? keeper.getOffhandItem().getCount() : 0);
            check("intendente: ni se pierde ni se inventa nada", arrows == 128, arrows);
            check("intendente: al acabar recupera su escudo", keeper.getOffhandItem().is(Items.SHIELD), keeper.getOffhandItem());
            Quartermaster.resign(level, keeper);
            check("intendente: se puede retirar", !Quartermaster.is(keeper) && !Travel.busy(keeper));
        }
    }
}
