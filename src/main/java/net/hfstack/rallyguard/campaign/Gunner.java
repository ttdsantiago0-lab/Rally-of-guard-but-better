package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.power.Sides;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 2026-12-31 (David: the gunner's role): a guard with a ramrod. Any machine works faster in their hands - catapult, ballista, a Create
 * Big Cannons gun - and left alone within sixteen blocks of one with nobody at it, they go to it by themselves. With none
 * around they throw a small charge now and then. Their power (Alt+G) is the barrage.
 */
public final class Gunner {
    private static final Map<Guard, Long> NEXT = new WeakHashMap<>();

    public static boolean is(Guard g) {
        return g.getMainHandItem().is(ModItems.RAMROD.get()) || g.getOffhandItem().is(ModItems.RAMROD.get());
    }

    public static boolean barrage(ServerLevel level, Guard g, UUID owner, Vec3 to, int rank) {
        if (!level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(to, 9, 9, 9), e -> Sides.friend(level, owner, e)).isEmpty()) return false;
        int n = Catapults.aimAll(level, owner, g.position(), 32.0D, to, true);
        double d = Kit.flat(g.position(), to);
        if (d < 56.0D) for (int i = 0; i < 2 + rank / 2; i++) Kit.later(level.getServer(), 1 + i * 8, () -> {
            if (g.isAlive()) Catapults.lob(level, owner, g, to.add(level.random.nextDouble() * 4.0D - 2.0D, 0.0D, level.random.nextDouble() * 4.0D - 2.0D));
        });
        return n > 0 || d < 56.0D;
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 40 != 21) return;
        for (ServerLevel level : event.getServer().getAllLevels()) {
            long now = level.getGameTime();
            for (Guard g : List.copyOf(net.hfstack.rallyguard.event.GuardStanceHandler.loaded(level.dimension()))) {
                UUID owner = GuardOwnership.getOwner(g);
                if (owner == null || !g.isAlive() || !is(g) || g.isPassenger() || Travel.busy(g)) continue;
                List<Catapults.Machine> near = Catapults.Book.get(level).all.stream().filter(m -> m.kind != Catapults.Kind.RADAR && m.owner.equals(owner) && m.dimension.equals(Kit.dimension(level)) && m.at().distanceTo(g.position()) < 16.0D).toList();
                boolean serving = near.stream().anyMatch(m -> m.at().distanceTo(g.position()) <= 3.5D);
                if (!serving && !g.isFollowing() && !near.isEmpty()) {
                    near.stream().filter(m -> level.getEntitiesOfClass(Guard.class, new AABB(m.pos).inflate(3.5D), x -> x != g && is(x) && GuardOwnership.isOwnedBy(x, owner)).isEmpty())
                            .min(Comparator.comparingDouble(m -> m.at().distanceToSqr(g.position()))).ifPresent(m -> GuardModes.postAndMove(g, m.at().add(Vec3.directionFromRotation(0.0F, m.yaw).scale(-2.0D)), 1.0D));
                    continue;
                }
                if (!serving && near.isEmpty() && !g.isFollowing() && g.getTarget() == null && !Duties.has(g) && net.neoforged.fml.ModList.get().isLoaded("createbigcannons") && now % 200 < 40 && Duties.volunteer(level, g, false)) continue;
                if (Duties.has(g)) continue;
                LivingEntity t = g.getTarget();
                if (serving || t == null || !t.isAlive() || NEXT.getOrDefault(g, 0L) > now || net.hfstack.rallyguard.friends.Duels.inDuel(g) || net.hfstack.rallyguard.friends.Arena.fighting(g)) continue;
                double d = g.distanceTo(t);
                if (d < 9.0D || d > 34.0D || !level.getEntitiesOfClass(LivingEntity.class, t.getBoundingBox().inflate(4.0D), e -> Sides.friend(level, owner, e)).isEmpty()) continue;
                NEXT.put(g, now + 260 - 20L * Veterancy.rank(g));
                Catapults.lob(level, owner, g, t.position());
                g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            }
        }
    }
}
