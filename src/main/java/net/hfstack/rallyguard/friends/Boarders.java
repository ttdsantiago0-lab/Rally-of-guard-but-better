package net.hfstack.rallyguard.friends;

import net.hfstack.rallyguard.campaign.Chronicle;
import net.hfstack.rallyguard.campaign.Kit;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.power.Powers;
import net.hfstack.rallyguard.power.Relics;
import net.hfstack.rallyguard.power.Sides;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * 2026-12-31 (David): boarding. Hooks hold two vessels together for {@value #LASTS} ticks and draw them side to side. Then it is fought
 * seat by seat: whoever jumps over takes an empty place, or struggles with somebody for theirs - and one of the two goes back, or
 * overboard. When nobody of the other side is left aboard, the ship has changed hands, with whatever it carries.
 * {@code /abordar}, or sneak + G on a ship with enemies. Any vessel guards can sit in: vanilla boats, Small Ships'.
 */
public final class Boarders {
    static final double THROW = 16.0D, SNAPS = 26.0D;
    static final int LASTS = 1200;

    private static final class Fight {
        ServerLevel level;
        Entity ours, theirs;
        UUID owner;
        long until;
        double snaps;
        Consumer<Boolean> done;
        final Map<UUID, Long> rest = new HashMap<>();
    }

    private static final List<Fight> FIGHTS = new ArrayList<>();
    public static int overboard, taken;

    // ==== Vessels, whoever makes them ====

    private static final Map<Class<?>, Method> SPEED = new HashMap<>();

    /** Small Ships keep their speed apart from their motion. */
    private static void speed(Entity v, float s) {
        Method m = SPEED.computeIfAbsent(v.getClass(), c -> {
            try {
                return c.getMethod("setSpeed", float.class);
            } catch (ReflectiveOperationException e) {
                return null;
            }
        });
        if (m == null) return;
        try {
            m.invoke(v, s);
        } catch (ReflectiveOperationException ignored) {
            // it just drifts
        }
    }

    /** Steers a vessel nobody's client moves towards a place; turns before it goes. */
    public static void sail(Entity v, Vec3 to, float most) {
        Vec3 way = to.subtract(v.position()).multiply(1, 0, 1);
        float want = (float) Math.toDegrees(Math.atan2(-way.x, way.z)), off = net.minecraft.util.Mth.wrapDegrees(want - v.getYRot());
        v.setYRot(v.getYRot() + net.minecraft.util.Mth.clamp(off, -2.5F, 2.5F));
        float s = most * (Math.abs(off) > 70.0F ? 0.25F : Math.abs(off) > 25.0F ? 0.6F : 1.0F);
        speed(v, s);
        if (SPEED.get(v.getClass()) == null) {
            Vec3 ahead = Vec3.directionFromRotation(0.0F, v.getYRot()).scale(s);
            v.setDeltaMovement(ahead.x, v.getDeltaMovement().y, ahead.z);
        }
        v.hurtMarked = true;
    }

    public static void stop(Entity v) {
        speed(v, 0.0F);
    }

    private static boolean steered(Entity v) {
        return v.getControllingPassenger() instanceof Player;
    }

    static List<LivingEntity> crew(ServerLevel level, Entity v, UUID owner, boolean foes) {
        List<LivingEntity> out = new ArrayList<>();
        for (Entity e : v.getPassengers()) if (e instanceof LivingEntity l && l.isAlive() && (foes ? Sides.foe(level, owner, l) : Sides.friend(level, owner, l))) out.add(l);
        return out;
    }

    /** The nearest vessel with enemies aboard. */
    @Nullable
    public static Entity prey(ServerLevel level, UUID owner, Entity from, double reach) {
        return level.getEntities(from, from.getBoundingBox().inflate(reach), e -> Boarding.isVessel(e) && !crew(level, e, owner, true).isEmpty()).stream().min(Comparator.comparingDouble(from::distanceToSqr)).orElse(null);
    }

    public static boolean grappled(Entity v) {
        return FIGHTS.stream().anyMatch(f -> f.ours == v || f.theirs == v);
    }

    /** {@code done}: told whether it was taken. */
    public static boolean grapple(ServerLevel level, UUID owner, Entity ours, Entity theirs, Consumer<Boolean> done) {
        return grapple(level, owner, ours, theirs, done, THROW);
    }

    /** {@code reach}: hooks are thrown from near, a harpoon from further. */
    public static boolean grapple(ServerLevel level, UUID owner, Entity ours, Entity theirs, Consumer<Boolean> done, double reach) {
        if (ours == theirs || grappled(ours) || grappled(theirs) || ours.distanceTo(theirs) > reach + (ours.getBbWidth() + theirs.getBbWidth()) * 0.5F) return false;
        Fight f = new Fight();
        f.level = level;
        f.owner = owner;
        f.ours = ours;
        f.theirs = theirs;
        f.until = level.getGameTime() + LASTS;
        f.done = done;
        f.snaps = Math.max(SNAPS, reach + 10.0D);
        FIGHTS.add(f);
        Relics.sound(level, theirs.position(), SoundEvents.CHAIN_PLACE, 0.6F);
        Relics.sound(level, ours.position(), SoundEvents.RAID_HORN.value(), 1.3F);
        return true;
    }

    // ==== The player's word ====

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("abordar").executes(c -> order(c.getSource().getPlayerOrException(), null)));
    }

    public static int order(ServerPlayer p, @Nullable Entity at) {
        if (!Boarding.on()) return Kit.fail(p, "off");
        ServerLevel level = p.serverLevel();
        Entity ours = p.getVehicle() != null && Boarding.isVessel(p.getVehicle()) ? p.getVehicle()
                : level.getEntities(p, p.getBoundingBox().inflate(12.0D), e -> Boarding.isVessel(e) && e != at && !crew(level, e, p.getUUID(), false).isEmpty()).stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
        if (ours == null) return Kit.fail(p, "board.no_ship");
        Entity theirs = at != null ? at : prey(level, p.getUUID(), ours, THROW + 8.0D);
        if (theirs == null) return Kit.fail(p, "board.nobody", (int) THROW);
        if (crew(level, ours, p.getUUID(), false).stream().noneMatch(e -> e instanceof Guard)) return Kit.fail(p, "board.no_crew");
        String name = p.getGameProfile().getName();
        if (!grapple(level, p.getUUID(), ours, theirs, won -> {
            if (!won) {
                Kit.tell(level.getServer(), p.getUUID(), Kit.text("board.lost").withStyle(ChatFormatting.GRAY));
                return;
            }
            Kit.tell(level.getServer(), p.getUUID(), Kit.text("board.won", theirs.getName()).withStyle(ChatFormatting.GOLD));
            Chronicle.record(level, "boarded", name, theirs.getName().getString());
        })) return Kit.fail(p, "board.far", (int) THROW);
        return Kit.ok(p, "board.hooks", theirs.getName());
    }

    // ==== The fight ====

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (FIGHTS.isEmpty() || !(event.getLevel() instanceof ServerLevel level)) return;
        for (Fight f : List.copyOf(FIGHTS)) if (f.level == level) step(f, level.getGameTime());
    }

    private static void end(Fight f, boolean won) {
        FIGHTS.remove(f);
        Relics.sound(f.level, f.theirs.position(), SoundEvents.CHAIN_BREAK, 0.8F);
        f.done.accept(won);
    }

    private static void step(Fight f, long now) {
        if (f.ours.isRemoved() || f.theirs.isRemoved() || now > f.until || f.ours.distanceTo(f.theirs) > f.snaps) {
            end(f, false);
            return;
        }
        hold(f, now);
        if (now % 10 != 0) return;
        List<LivingEntity> foes = crew(f.level, f.theirs, f.owner, true);
        if (foes.isEmpty()) {
            f.theirs.getPersistentData().remove("rallyguard:pirate");
            taken++;
            end(f, true);
            return;
        }
        double gap = gap(f);
        List<Guard> men = new ArrayList<>();
        for (Entity v : new Entity[]{f.ours, f.theirs}) for (LivingEntity e : crew(f.level, v, f.owner, false)) if (e instanceof Guard g) men.add(g);
        if (men.isEmpty()) {
            end(f, false);
            return;
        }
        int stay = 0;
        for (Guard g : men) {
            if (f.rest.getOrDefault(g.getUUID(), 0L) > now) continue;
            LivingEntity foe = foes.stream().filter(LivingEntity::isAlive).min(Comparator.comparingDouble(g::distanceToSqr)).orElse(null);
            if (foe == null) return;
            if (g.getVehicle() == f.theirs) { // among them already: blow for blow
                blow(g, foe);
                if (foe instanceof Guard x && x.isAlive() && f.level.random.nextInt(3) > 0) blow(x, g);
                f.rest.put(g.getUUID(), now + 20);
                continue;
            }
            Powers.Role r = Powers.role(g);
            boolean shoots = r == Powers.Role.ARCHER || r == Powers.Role.MAGE || r == Powers.Role.MEDIC || r == Powers.Role.NECROMANCER || r == Powers.Role.GUNNER || r == Powers.Role.BOMBER;
            if (shoots || g.getHealth() < g.getMaxHealth() * 0.3F && men.size() > 1 && stay++ < men.size() - 1) {
                if (g.getTarget() == null) CommandTargeting.issue(g, foe);
                continue;
            }
            if (gap > 2.5D) continue;
            jump(f, g, foes);
            f.rest.put(g.getUUID(), now + 45);
        }
    }

    private static double gap(Fight f) {
        return Kit.flat(f.ours.position(), f.theirs.position()) - (f.ours.getBbWidth() + f.theirs.getBbWidth()) * 0.5D;
    }

    /** Side to side; whoever has a player at the helm is the one that doesn't get moved. */
    private static void hold(Fight f, long now) {
        double gap = gap(f);
        Vec3 way = f.ours.position().subtract(f.theirs.position()).multiply(1, 0, 1).normalize();
        for (Entity v : new Entity[]{f.ours, f.theirs}) {
            if (steered(v)) continue;
            speed(v, 0.0F);
            v.setDeltaMovement(0.0D, v.getDeltaMovement().y, 0.0D);
            if (gap > 0.6D) v.move(MoverType.SELF, way.scale((v == f.ours ? -1.0D : 1.0D) * Math.min(0.14D, gap * 0.25D)));
            v.hurtMarked = true;
        }
        if (now % 4 == 0) for (int k = -1; k <= 1; k++) { // the ropes
            Vec3 side = new Vec3(-way.z, 0.0D, way.x).scale(k * 1.1D), a = f.ours.position().add(side).add(0.0D, 1.3D, 0.0D), b = f.theirs.position().add(side).add(0.0D, 1.1D, 0.0D);
            int n = (int) Math.max(4, a.distanceTo(b) * 2.5D);
            for (int i = 0; i <= n; i++) {
                double t = i / (double) n;
                Vec3 p = a.lerp(b, t).subtract(0.0D, Math.sin(t * Math.PI) * 0.35D, 0.0D);
                f.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CHAIN.defaultBlockState()), p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
    }

    private static void blow(LivingEntity a, LivingEntity b) {
        a.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, b.getEyePosition());
        a.swing(InteractionHand.MAIN_HAND);
        b.invulnerableTime = Math.min(b.invulnerableTime, 10);
        a.doHurtTarget(b);
    }

    private static boolean board(Guard g, Entity v) {
        g.stopRiding();
        ((net.hfstack.rallyguard.mixin.BoardingAccessor) g).rallyguard$setBoardingCooldown(0);
        if (!g.startRiding(v)) return false;
        g.getPersistentData().putBoolean("rallyguard:aboard", true);
        return true;
    }

    /** Over the side: an empty place, or somebody's. */
    private static void jump(Fight f, Guard g, List<LivingEntity> foes) {
        Vec3 mid = f.ours.position().add(f.theirs.position()).scale(0.5D);
        f.level.sendParticles(ParticleTypes.SWEEP_ATTACK, mid.x, mid.y + 1.6D, mid.z, 2, 0.3D, 0.3D, 0.3D, 0.0D);
        Relics.sound(f.level, mid, SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F);
        if (board(g, f.theirs)) return;
        List<LivingEntity> seated = foes.stream().filter(e -> !(e instanceof Player) && e.isAlive() && e.getVehicle() == f.theirs).toList();
        if (seated.isEmpty()) {
            board(g, f.ours);
            return;
        }
        LivingEntity foe = seated.get(f.level.random.nextInt(seated.size()));
        int theirs = foe instanceof Guard x ? Veterancy.rank(x) : 0;
        double odds = Math.clamp(0.5D + (Veterancy.rank(g) - theirs) * 0.08D + (g.getHealth() - foe.getHealth()) / 60.0D, 0.2D, 0.85D);
        blow(g, foe);
        if (f.level.random.nextDouble() < odds && foe.isAlive()) { // overboard
            foe.stopRiding();
            Vec3 out = foe.position().subtract(f.ours.position()).multiply(1, 0, 1).normalize();
            foe.teleportTo(f.theirs.getX() + out.x * (f.theirs.getBbWidth() * 0.5D + 1.5D), f.theirs.getY() + 0.6D, f.theirs.getZ() + out.z * (f.theirs.getBbWidth() * 0.5D + 1.5D));
            foe.setDeltaMovement(out.x * 0.4D, 0.3D, out.z * 0.4D);
            foe.hurtMarked = true;
            foe.getPersistentData().putBoolean("rallyguard:overboard", true);
            f.level.sendParticles(ParticleTypes.SPLASH, foe.getX(), foe.getY(), foe.getZ(), 40, 0.6D, 0.2D, 0.6D, 0.1D);
            Relics.sound(f.level, foe.position(), SoundEvents.PLAYER_SPLASH, 0.8F);
            overboard++;
            if (board(g, f.theirs)) return;
        } else if (foe.isAlive()) blow(foe, g);
        if (g.isAlive() && !g.isPassenger()) board(g, f.ours);
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        FIGHTS.clear();
    }
}
