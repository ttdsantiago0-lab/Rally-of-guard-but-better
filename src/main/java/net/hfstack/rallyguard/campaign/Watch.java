package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.combat.GuardPack;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.power.Schools;
import net.hfstack.rallyguard.power.Sides;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2027-01-01 (David: "¿hay roles? ¿algunos en la muralla, otros patrullando?"): everybody in a band's camp has a duty. Who
 * shoots is up on the wall or the tower; shields hold the gate; riders, or the two with the lightest feet, go round outside;
 * one walks the rounds within; the rest are about the fire, and at night two in three of those are asleep and see nothing.
 * Whoever sees an enemy blows the horn: the yard goes out at them, those outside come in from the side, the wall stays on the
 * wall and the chief with his own until it is his turn. Half a minute without anybody in sight and each goes back to their
 * own. The player's own guards can go the rounds too: {@code /ronda}.
 */
public final class Watch {
    enum Duty {CHIEF, WALL, GATE, ROUND, PATROL, GUNNER, YARD}

    private static final String DUTY = "rallyguard:watch", STEP = "rallyguard:dutyStep", SINCE = "rallyguard:dutySince", ROUND = "rallyguard:round", FROM_AT = "rallyguard:dutyFrom";
    private static final int CALM = 600;
    private static final Map<UUID, Long> ALARM = new HashMap<>();
    static int horns;

    static Duty duty(Guard g) {
        try {
            return Duty.valueOf(g.getPersistentData().getString(DUTY));
        } catch (IllegalArgumentException e) {
            return Duty.YARD;
        }
    }

    static boolean alarmed(ServerLevel level, UUID band) {
        return ALARM.getOrDefault(band, 0L) > level.getGameTime();
    }

    static boolean night(ServerLevel level) {
        long t = level.getDayTime() % 24000L;
        return level.dimension() == Level.OVERWORLD && t > 13000L && t < 23000L;
    }

    /** Of those about the fire, two in three sleep. */
    private static boolean sleeps(ServerLevel level, Guard g) {
        return night(level) && duty(g) == Duty.YARD && Math.floorMod(g.getUUID().hashCode(), 3) != 0;
    }

    private static boolean shoots(Guard g) {
        return GuardPack.ammoFor(g.getMainHandItem()) != null;
    }

    private static boolean wall(Bands.Band b) {
        return b.posts.size() == 6;
    }

    // ==== Who does what ====

    static void assign(ServerLevel level, Bands.Band b, List<Guard> men) {
        List<Guard> left = new ArrayList<>(men);
        for (Guard g : men) g.getPersistentData().putString(DUTY, Duty.YARD.name());
        for (Guard g : men) {
            if (Chiefs.is(g)) give(left, g, Duty.CHIEF);
            else if (g.getOffhandItem().is(ModItems.RAMROD.get())) give(left, g, Duty.GUNNER);
        }
        // the wall for those who shoot; whoever is there without a bow comes down
        List<BlockPos> posts = b.posts;
        List<Guard> eyes = left.stream().filter(g -> shoots(g) && !g.isPassenger()).sorted(Comparator.comparingInt(g -> -net.hfstack.rallyguard.veterancy.Veterancy.rank(g))).toList();
        List<Guard> up = new ArrayList<>(eyes.subList(0, Math.min(eyes.size(), posts.size())));
        for (Guard g : left) if (up.size() < Math.min(posts.size(), men.size() / 3) && !up.contains(g) && !g.isPassenger() && !Schools.sceptre(g)) up.add(g);
        for (int i = 0; i < up.size(); i++) {
            give(left, up.get(i), Duty.WALL);
            put(up.get(i), posts.get(i));
        }
        for (Guard g : left) if (posts.stream().anyMatch(q -> q.closerThan(g.blockPosition(), 3.0D))) {
            BlockPos q = Kit.ground(level, b.pos.getX() + 3.0D - g.getRandom().nextInt(7), b.pos.getZ() + 3.0D + g.getRandom().nextInt(5));
            if (q != null) put(g, q);
        }
        List<Guard> shields = left.stream().filter(g -> !shoots(g) && !g.isPassenger() && !Schools.sceptre(g)).sorted(Comparator.comparingInt(g -> g.getOffhandItem().canPerformAction(net.neoforged.neoforge.common.ItemAbilities.SHIELD_BLOCK) ? 0 : 1)).toList();
        if (men.size() >= 6) for (int i = 0; i < Math.min(2, shields.size()); i++) {
            Guard g = shields.get(i);
            BlockPos q = gate(level, b, i);
            if (q == null) continue;
            give(left, g, Duty.GATE);
            put(g, q);
        }
        for (Guard g : List.copyOf(left)) if (g.isPassenger() && left.size() > 1) give(left, g, Duty.PATROL);
        if (men.size() >= 7) for (long n = men.stream().filter(g -> duty(g) == Duty.PATROL).count(); n < 2 && left.size() > 1; n++) give(left, left.getFirst(), Duty.PATROL);
        if (men.size() >= 6 && left.size() > 1) give(left, left.getFirst(), Duty.ROUND);
        if (men.size() >= 16 && left.size() > 2) give(left, left.getFirst(), Duty.ROUND);
        for (Guard g : men) if (duty(g) == Duty.PATROL) { // they start out there: the gate is a long way round
            List<Vec3> way = circle(level, Vec3.atCenterOf(b.pos), out(b));
            if (!way.isEmpty()) put(g, BlockPos.containing(way.get(way.size() / 4)));
            g.getPersistentData().putInt(STEP, way.size() / 4);
        }
        b.posted = true;
        Bands.dirty(level);
    }

    private static int out(Bands.Band b) {
        return wall(b) ? Forts.R + 15 : Camps.RING + 10; // clear of the towers at the corners
    }

    private static void give(List<Guard> left, Guard g, Duty d) {
        g.getPersistentData().putString(DUTY, d.name());
        left.remove(g);
    }

    private static void put(Guard g, BlockPos q) {
        Entity e = g.getVehicle() == null ? g : g.getVehicle();
        e.moveTo(q.getX() + 0.5D, q.getY(), q.getZ() + 0.5D);
        GuardModes.postHere(g);
    }

    @javax.annotation.Nullable
    private static BlockPos gate(ServerLevel level, Bands.Band b, int i) {
        int out = wall(b) ? Forts.R + 3 : Camps.RING + 1;
        BlockPos q = Kit.ground(level, b.pos.getX() + (i == 0 ? -2 : 2), b.pos.getZ() + out);
        return q == null || Math.abs(q.getY() - b.pos.getY()) > 8 ? null : q;
    }

    // ==== Every second ====

    static void step(ServerLevel level, Bands.Band b) {
        List<Guard> men = new ArrayList<>();
        for (UUID id : b.members) if (level.getEntity(id) instanceof Guard g && g.isAlive()) men.add(g);
        if (men.isEmpty()) return;
        if (!RallyConfig.on(RallyConfig.DUTIES)) {
            for (Guard g : men) Bands.engage(level, b, g, 24.0D);
            return;
        }
        if (!b.posted && men.stream().allMatch(g -> g.tickCount > 45)) assign(level, b, men);
        boolean alarm = alarmed(level, b.id), dark = night(level);
        for (Guard g : men) Bands.engage(level, b, g, switch (duty(g)) {
            case WALL, GUNNER -> dark && !alarm ? 24.0D : 38.0D;
            case GATE, ROUND, PATROL -> dark && !alarm ? 18.0D : 28.0D;
            case CHIEF -> alarm ? 24.0D : 16.0D;
            case YARD -> alarm ? 40.0D : sleeps(level, g) ? 4.0D : 22.0D;
        });
        LivingEntity foe = null;
        for (Guard g : men) {
            LivingEntity t = g.getTarget();
            if (t != null && t.isAlive() && (t instanceof Player || GuardOwnership.getOwner(t) != null) && (foe == null || t.distanceToSqr(Vec3.atCenterOf(b.pos)) < foe.distanceToSqr(Vec3.atCenterOf(b.pos)))) foe = t;
        }
        long now = level.getGameTime();
        if (foe != null) {
            if (!alarm) horn(level, b, men, foe);
            ALARM.put(b.id, now + CALM);
            answer(level, b, men, foe);
            return;
        }
        if (alarm) return;
        if (ALARM.remove(b.id) != null) for (Guard g : men) back(level, b, g);
        for (Guard g : men) if (g.getTarget() == null) about(level, b, g, men);
    }

    private static void horn(ServerLevel level, Bands.Band b, List<Guard> men, LivingEntity foe) {
        horns++;
        Guard by = men.stream().filter(g -> g.getTarget() != null).findFirst().orElse(men.getFirst());
        level.playSound(null, by.blockPosition(), SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(Math.floorMod(b.id.hashCode(), 4)).value(), SoundSource.HOSTILE, 6.0F, 1.0F);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.ANGRY_VILLAGER, by.getX(), by.getY() + 2.4D, by.getZ(), 5, 0.3D, 0.2D, 0.3D, 0.0D);
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(by) < 64.0D * 64.0D) p.displayClientMessage(Kit.text("watch.horn", b.name).withStyle(ChatFormatting.RED), true);
        Vec3 c = Vec3.atCenterOf(b.pos), to = foe.position().subtract(c).multiply(1, 0, 1);
        int side = 1;
        for (Guard g : men) if (duty(g) == Duty.PATROL && g.getTarget() == null) { // round the side of whoever comes
            Vec3 at = foe.position().add(to.normalize().yRot((float) Math.PI / 2.0F * side).scale(13.0D));
            side = -side;
            if (level.isPositionEntityTicking(BlockPos.containing(at))) GuardModes.postAndMove(g, at, 1.3D);
            g.getPersistentData().putLong(SINCE, level.getGameTime());
        }
    }

    private static void answer(ServerLevel level, Bands.Band b, List<Guard> men, LivingEntity foe) {
        long now = level.getGameTime(), dead = b.members.size() - men.size();
        for (Guard g : men) {
            if (g.getTarget() != null && g.getTarget().isAlive()) continue;
            Duty d = duty(g);
            if (d == Duty.WALL || d == Duty.GUNNER) continue; // they don't leave it
            if (d == Duty.CHIEF && dead * 2 < b.members.size() && foe.distanceToSqr(g) > 18.0D * 18.0D) continue;
            if (d == Duty.PATROL && now - g.getPersistentData().getLong(SINCE) < 80L) continue;
            if (d == Duty.GATE && foe.distanceToSqr(g) > 20.0D * 20.0D) continue;
            if (foe.distanceToSqr(Vec3.atCenterOf(b.pos)) > 56.0D * 56.0D) continue; // not out to where they want us
            GuardModes.free(g);
            CommandTargeting.issue(g, foe);
        }
    }

    private static void back(ServerLevel level, Bands.Band b, Guard g) {
        Duty d = duty(g);
        g.getPersistentData().remove(SINCE);
        if (d == Duty.WALL || d == Duty.GUNNER || d == Duty.PATROL || d == Duty.ROUND) return;
        BlockPos q = d == Duty.GATE ? gate(level, b, Math.floorMod(g.getId(), 2)) : d == Duty.CHIEF && wall(b) ? b.pos.offset(0, 0, -8) : Kit.ground(level, b.pos.getX() + g.getRandom().nextInt(9) - 4, b.pos.getZ() + 2 + g.getRandom().nextInt(5));
        if (q != null) GuardModes.postAndMove(g, Vec3.atBottomCenterOf(q), 0.9D);
    }

    /** What they do when nothing happens. */
    private static void about(ServerLevel level, Bands.Band b, Guard g, List<Guard> men) {
        Duty d = duty(g);
        CompoundTag t = g.getPersistentData();
        if (d == Duty.YARD) {
            if (g.distanceToSqr(Vec3.atCenterOf(b.pos)) > 400.0D && level.getGameTime() % 100 < 20) back(level, b, g); // left behind by the chase
            if (sleeps(level, g) && level.getGameTime() % 100 < 20) level.sendParticles(net.minecraft.core.particles.ParticleTypes.WHITE_ASH, g.getX(), g.getY() + 1.8D, g.getZ(), 2, 0.1D, 0.1D, 0.1D, 0.0D);
            return;
        }
        if (d != Duty.ROUND && d != Duty.PATROL) return;
        List<Vec3> way = d == Duty.PATROL ? circle(level, Vec3.atCenterOf(b.pos), out(b)) : wall(b) ? walk(b) : circle(level, Vec3.atCenterOf(b.pos), Camps.RING - 2);
        List<Guard> pair = men.stream().filter(x -> duty(x) == d).toList();
        Guard first = pair.getFirst();
        if (d == Duty.PATROL && g != first) { // the second goes with the first
            if (g.distanceToSqr(first) > 9.0D && !home(level, b, g)) GuardModes.postAndMove(g, first.position().add(1.5D, 0.0D, 1.5D), 0.85D);
            return;
        }
        if (d == Duty.PATROL && home(level, b, g)) return;
        if (d == Duty.ROUND && g != first && !t.contains(STEP)) t.putInt(STEP, way.size() / 2);
        go(level, g, way, 0.7D);
    }

    /** A rider who ended within the walls goes out by the gate first. */
    private static boolean home(ServerLevel level, Bands.Band b, Guard g) {
        if (!wall(b) || Math.max(Math.abs(g.getX() - b.pos.getX()), Math.abs(g.getZ() - b.pos.getZ())) > Forts.R + 1.0D) return false;
        BlockPos q = gate(level, b, 0);
        if (q != null && (g.getNavigation().isDone() || level.getGameTime() % 100 < 20)) GuardModes.postAndMove(g, Vec3.atBottomCenterOf(q), 1.0D);
        return q != null;
    }

    /** The next point of the round, once at this one or after too long on the way. */
    static void go(ServerLevel level, Guard g, List<Vec3> way, double speed) {
        if (way.isEmpty()) return;
        CompoundTag t = g.getPersistentData();
        int i = Math.floorMod(t.getInt(STEP), way.size());
        long now = level.getGameTime(), since = t.getLong(SINCE);
        Vec3 to = way.get(i);
        if (since == 0L || now - since > 300L || g.position().distanceToSqr(to) < 7.0D) {
            if (since != 0L) i = (i + 1) % way.size();
            long was = t.getLong(FROM_AT);
            if (since != 0L && now - since > 300L && g.blockPosition().distSqr(BlockPos.of(was)) < 4.0D && g.getPersistentData().contains(DUTY) && level.getNearestPlayer(g, 32.0D) == null) { // caught somewhere for fifteen seconds, and nobody looking
                Vec3 free = Vec3.atBottomCenterOf(net.hfstack.rallyguard.order.GuardPosts.standableNear(level, way.get(i)));
                if (level.isPositionEntityTicking(BlockPos.containing(free))) (g.getVehicle() == null ? g : g.getVehicle()).moveTo(free);
            }
            t.putLong(FROM_AT, g.blockPosition().asLong());
            t.putInt(STEP, i);
            t.putLong(SINCE, now);
            to = way.get(i);
            if (level.isPositionEntityTicking(BlockPos.containing(to))) GuardModes.postAndMove(g, to, speed);
        } else if (g.getNavigation().isDone() && now % 60 < 20) g.getNavigation().moveTo(to.x, to.y, to.z, speed);
    }

    private static List<Vec3> walk(Bands.Band b) {
        int y = b.posts.get(4).getY(), r = Forts.R - 1;
        List<Vec3> out = new ArrayList<>();
        for (int[] p : new int[][]{{0, r}, {r, r}, {r, 0}, {r, -r}, {0, -r}, {-r, -r}, {-r, 0}, {-r, r}}) out.add(Vec3.atBottomCenterOf(new BlockPos(b.pos.getX() + p[0], y, b.pos.getZ() + p[1])));
        return out;
    }

    private static List<Vec3> circle(ServerLevel level, Vec3 c, int r) {
        List<Vec3> out = new ArrayList<>();
        int n = Math.max(6, r / 3);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0D * i / n;
            BlockPos q = BlockPos.containing(c.x + Math.cos(a) * r, c.y, c.z + Math.sin(a) * r);
            BlockPos g = level.isPositionEntityTicking(q) ? Kit.ground(level, q.getX(), q.getZ()) : null;
            if (g != null && Math.abs(g.getY() - c.y) < 14.0D) out.add(Vec3.atBottomCenterOf(g));
        }
        return out;
    }

    // ==== The player's own ====

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 20 != 9) return;
        for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) {
            int[] r = g.getPersistentData().getIntArray(ROUND);
            if (r.length != 4 || !g.isAlive()) continue;
            if (g.isFollowing()) { // another order
                g.getPersistentData().remove(ROUND);
                continue;
            }
            if (g.getTarget() == null && !g.isSleeping()) go(level, g, circle(level, new Vec3(r[0], r[1], r[2]), r[3]), 0.75D);
        }
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("ronda").executes(c -> rounds(c.getSource(), 24))
                .then(Commands.literal("parar").executes(c -> halt(c.getSource())))
                .then(Commands.argument("radio", IntegerArgumentType.integer(8, 64)).executes(c -> rounds(c.getSource(), IntegerArgumentType.getInteger(c, "radio")))));
    }

    private static int rounds(CommandSourceStack source, int r) throws CommandSyntaxException {
        ServerPlayer p = source.getPlayerOrException();
        List<Guard> men = Kit.chosen(p, 48.0D, 6);
        if (men.isEmpty()) return Kit.fail(p, "watch.nobody");
        int i = 0;
        for (Guard g : men) {
            GuardModes.postHere(g);
            g.getPersistentData().putIntArray(ROUND, new int[]{p.getBlockX(), p.getBlockY(), p.getBlockZ(), r});
            g.getPersistentData().putInt(STEP, i++ * Math.max(6, r / 3) / men.size()); // spread out, so that somebody is always near
            g.getPersistentData().remove(SINCE);
        }
        return Kit.ok(p, "watch.rounds", men.size(), r);
    }

    private static int halt(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer p = source.getPlayerOrException();
        int n = 0;
        for (Guard g : p.serverLevel().getEntitiesOfClass(Guard.class, p.getBoundingBox().inflate(96.0D), g -> GuardOwnership.isOwnedBy(g, p.getUUID()) && g.getPersistentData().contains(ROUND))) {
            g.getPersistentData().remove(ROUND);
            GuardModes.postHere(g);
            n++;
        }
        return n > 0 ? Kit.ok(p, "watch.halted", n) : Kit.fail(p, "watch.nobody");
    }

    static void clear() {
        ALARM.clear();
    }
}
