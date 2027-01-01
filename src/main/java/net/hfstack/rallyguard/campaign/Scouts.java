package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.Stance;
import net.hfstack.rallyguard.contract.StanceRegistry;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.order.GuardModes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 2027-01-01: before a raid, a band that can spare somebody sends them to look. The scout stands 40 blocks out on the side
 * with no wall and the fewest guards, and a minute later the others come from there. The owner is told that somebody is
 * watching, and from where: without the scout they come blind, from the side of their camp.
 */
final class Scouts {
    static final int FROM = 6;
    private static final long LOOKS = 1300L;

    private record Scout(ServerLevel level, Bands.Band band, UUID guard, UUID target, BlockPos goal, Vec3 side, long due) {
    }

    private static final List<Scout> OUT = new ArrayList<>();

    private Scouts() {
    }

    /** The raid itself, now or in a minute; false if it can't be. */
    static boolean send(ServerLevel level, Bands.Band b, UUID target, BlockPos goal) {
        if (Bands.raided(target) || OUT.stream().anyMatch(s -> s.target.equals(target))) return false;
        if (!RallyConfig.on(RallyConfig.SCOUTS) || b.power < FROM) return Bands.raid(level, b, target, goal);
        Vec3 dir = Vec3.atCenterOf(b.pos).subtract(Vec3.atCenterOf(goal)).multiply(1, 0, 1).normalize(), side = Exposure.weakest(level, target, goal, dir);
        BlockPos at = null;
        for (int d = 42; d >= 30 && at == null; d -= 4) {
            BlockPos q = BlockPos.containing(goal.getX() + side.x * d, goal.getY(), goal.getZ() + side.z * d);
            if (level.isPositionEntityTicking(q)) at = Kit.ground(level, q.getX(), q.getZ());
        }
        Guard g = at == null ? null : Bands.soldier(level, b, at, 1, 2, true);
        if (g == null) return Bands.raid(level, b, target, goal);
        StanceRegistry.get(level).setStance(g.getUUID(), Stance.PASSIVE);
        GuardModes.postHere(g);
        g.getLookControl().setLookAt(Vec3.atCenterOf(goal));
        OUT.add(new Scout(level, b, g.getUUID(), target, goal, side, level.getGameTime() + LOOKS));
        Kit.tell(level.getServer(), target, Kit.text("scout.seen", Kit.heading(Vec3.atCenterOf(goal), Vec3.atCenterOf(at))).withStyle(ChatFormatting.YELLOW));
        return true;
    }

    /** Every second. */
    static void step() {
        for (Scout s : List.copyOf(OUT)) {
            Guard g = s.level.getEntity(s.guard) instanceof Guard x && x.isAlive() ? x : null;
            boolean online = s.level.getServer().getPlayerList().getPlayer(s.target) != null || WarRegistry.TEST_ONLINE.contains(s.target);
            if (online && s.level.getGameTime() < s.due) {
                if (g != null) g.getLookControl().setLookAt(Vec3.atCenterOf(s.goal));
                continue;
            }
            OUT.remove(s);
            if (g != null) Bands.leave(g); // back with the others
            if (!online || Bands.byId(s.level, s.band.id) == null) continue;
            if (!s.level.isPositionEntityTicking(s.goal)) continue; // their owner is far away: another day
            if (g == null) Kit.tell(s.level.getServer(), s.target, Kit.text("scout.blind", s.band.name).withStyle(ChatFormatting.GREEN));
            Bands.raid(s.level, s.band, s.target, s.goal, 0, g == null ? null : s.side);
        }
    }

    static boolean has(UUID guard) {
        return OUT.stream().anyMatch(s -> s.guard.equals(guard));
    }

    /** Self-test: who is looking at this player's base, and from where. */
    @Nullable
    static Guard scout(UUID target) {
        return OUT.stream().filter(s -> s.target.equals(target)).map(s -> s.level.getEntity(s.guard)).filter(e -> e instanceof Guard).map(e -> (Guard) e).findFirst().orElse(null);
    }

    static void clear() {
        for (Scout s : OUT) if (s.level.getEntity(s.guard) instanceof Guard g) Bands.leave(g);
        OUT.clear();
    }
}
