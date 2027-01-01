package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.order.CommanderHotkeys;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.order.GuardPosts;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 2027-01-01 (David, D-0019: "mínimo subir a los guardias a las naves"): the seats of Create. Sneak + G on a seat, or
 * {@code /abordo}, and the guards at your orders take the free ones around it: on a train, on any contraption, and on the
 * ships of Aeronautics, whose seats are the same block. They stay seated whatever you order, and shoot from there; sneak + G
 * again, or {@code /abordo bajar}, and off they get - with a parachute, also in mid air. No dependency on Create.
 */
public final class Seats {
    private static final double REACH = 16.0D;
    private static Class<?> contraption, seat;
    private static Method getContraption, getSeats, getMapping, addSitting, sitDown, occupied;
    private static boolean looked;

    public static boolean ready() {
        if (!RallyConfig.on(RallyConfig.SEATS) || !ModList.get().isLoaded("create")) return false;
        if (!looked) {
            looked = true;
            try {
                contraption = Class.forName("com.simibubi.create.content.contraptions.AbstractContraptionEntity");
                seat = Class.forName("com.simibubi.create.content.contraptions.actors.seat.SeatBlock");
                getContraption = contraption.getMethod("getContraption");
                Class<?> c = Class.forName("com.simibubi.create.content.contraptions.Contraption");
                getSeats = c.getMethod("getSeats");
                getMapping = c.getMethod("getSeatMapping");
                addSitting = contraption.getMethod("addSittingPassenger", Entity.class, int.class);
                sitDown = seat.getMethod("sitDown", Level.class, BlockPos.class, Entity.class);
                occupied = seat.getMethod("isSeatOccupied", Level.class, BlockPos.class);
            } catch (ReflectiveOperationException e) {
                contraption = null;
            }
        }
        return contraption != null;
    }

    public static boolean isSeat(BlockState s) {
        return ready() && seat.isInstance(s.getBlock());
    }

    public static boolean isContraption(Entity e) {
        return ready() && contraption.isInstance(e);
    }

    static List<Guard> waiting(ServerPlayer p) {
        List<Guard> out = new ArrayList<>();
        for (Guard g : CommanderHotkeys.scope(p)) if (!g.isPassenger() && g.distanceToSqr(p) <= REACH * REACH * 2 && !Travel.busy(g)) out.add(g);
        out.sort(Comparator.comparingDouble(g -> g.distanceToSqr(p)));
        return out;
    }

    private static void settle(Guard g) {
        g.getPersistentData().putBoolean("rallyguard:aboard", true);
        g.setFollowing(false);
        GuardPosts.unpost(g);
        g.getNavigation().stop();
    }

    /** That one, on that seat. */
    static boolean sit(ServerLevel level, BlockPos q, Guard g) {
        try {
            if (!ready() || (boolean) occupied.invoke(null, level, q)) return false;
            sitDown.invoke(null, level, q, g);
        } catch (ReflectiveOperationException e) {
            return false;
        }
        if (!g.isPassenger()) return false;
        settle(g);
        return true;
    }

    /** The free seats of a contraption, a train's carriage included. */
    static int board(Entity c, List<Guard> men) {
        int n = 0;
        try {
            Object k = getContraption.invoke(c);
            List<?> seats = (List<?>) getSeats.invoke(k);
            Set<Object> taken = new HashSet<>(((Map<?, ?>) getMapping.invoke(k)).values());
            for (int i = 0; i < seats.size() && !men.isEmpty(); i++) {
                if (taken.contains(i)) continue;
                Guard g = men.removeFirst();
                addSitting.invoke(c, g, i);
                if (g.getVehicle() != c) continue;
                settle(g);
                n++;
            }
        } catch (ReflectiveOperationException e) {
            return n;
        }
        return n;
    }

    /** The free seat blocks around one of them, wherever its blocks really are (a ship of Aeronautics keeps them elsewhere). */
    static int board(ServerLevel level, BlockPos at, List<Guard> men) {
        int n = 0;
        List<BlockPos> seats = new ArrayList<>();
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-10, -5, -10), at.offset(10, 5, 10))) if (isSeat(level.getBlockState(q))) seats.add(q.immutable());
        seats.sort(Comparator.comparingDouble(q -> q.distSqr(at)));
        try {
            for (BlockPos q : seats) {
                if (men.isEmpty()) break;
                if ((boolean) occupied.invoke(null, level, q)) continue;
                Guard g = men.removeFirst();
                sitDown.invoke(null, level, q, g);
                if (!g.isPassenger()) continue;
                settle(g);
                n++;
            }
        } catch (ReflectiveOperationException e) {
            return n;
        }
        return n;
    }

    /** True when it was about a seat. */
    public static boolean look(ServerPlayer p, HitResult hit) {
        if (!ready() || !(hit instanceof BlockHitResult b) || hit.getType() != HitResult.Type.BLOCK || !isSeat(p.level().getBlockState(b.getBlockPos()))) return false;
        List<Guard> men = waiting(p);
        if (men.isEmpty() && off(p) > 0) return true;
        int n = board(p.serverLevel(), b.getBlockPos(), men);
        if (n > 0) Kit.ok(p, "seats.on", n);
        else Kit.fail(p, men.isEmpty() ? "seats.nobody" : "seats.full");
        return true;
    }

    public static int all(ServerPlayer p) {
        if (!ready()) return Kit.fail(p, "seats.none");
        List<Guard> men = waiting(p);
        if (men.isEmpty()) return Kit.fail(p, "seats.nobody");
        ServerLevel level = p.serverLevel();
        int n = 0;
        List<Entity> near = new ArrayList<>(level.getEntities(p, p.getBoundingBox().inflate(REACH), Seats::isContraption));
        near.sort(Comparator.comparingDouble(e -> e == p.getVehicle() ? 0.0D : e.distanceToSqr(p)));
        for (Entity c : near) n += board(c, men);
        HitResult hit = p.pick(8.0D, 1.0F, false);
        if (!men.isEmpty() && hit instanceof BlockHitResult b && hit.getType() == HitResult.Type.BLOCK) n += board(level, b.getBlockPos(), men);
        if (!men.isEmpty() && n == 0) n += board(level, p.blockPosition(), men);
        return n == 0 ? Kit.fail(p, "seats.none") : Kit.ok(p, "seats.on", n);
    }

    public static int off(ServerPlayer p) {
        int n = 0;
        for (Guard g : p.serverLevel().getEntitiesOfClass(Guard.class, new AABB(p.blockPosition()).inflate(32.0D), g -> g.isPassenger() && GuardOwnership.isOwnedBy(g, p.getUUID()) && seated(g.getVehicle()))) {
            g.stopRiding();
            g.getPersistentData().remove("rallyguard:aboard");
            GuardModes.postHere(g);
            n++;
        }
        if (n > 0) Kit.ok(p, "seats.off", n);
        return n;
    }

    private static boolean seated(Entity v) {
        return v != null && (isContraption(v) || BuiltInRegistries.ENTITY_TYPE.getKey(v.getType()).toString().equals("create:seat"));
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("abordo").executes(Seats::go).then(Commands.literal("bajar").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            int n = off(p);
            return n > 0 ? n : Kit.fail(p, "seats.nobody_on");
        })));
    }

    private static int go(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        return all(c.getSource().getPlayerOrException());
    }
}
