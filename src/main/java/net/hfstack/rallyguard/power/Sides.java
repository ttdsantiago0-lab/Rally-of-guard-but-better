package net.hfstack.rallyguard.power;

import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.friends.Arena;
import net.hfstack.rallyguard.friends.Duels;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/** Who a relic or a power touches: the owner's own and allied people, and those it would be right to fight. */
public final class Sides {
    private Sides() {
    }

    @Nullable
    public static UUID of(LivingEntity e) {
        UUID id = e instanceof Player p ? p.getUUID() : GuardOwnership.getOwner(e);
        if (id == null && e instanceof OwnableEntity o) id = o.getOwnerUUID();
        if (id == null) id = Relics.packOwner(e);
        if (id == null) id = net.hfstack.rallyguard.faction.WarBeasts.owner(e);
        return id;
    }

    public static boolean friend(ServerLevel level, UUID owner, LivingEntity e) {
        UUID theirs = of(e);
        return owner.equals(theirs) || theirs != null && WarRegistry.allied(level, owner, theirs);
    }

    /** Monsters, and whoever is at war with this owner (a hostile band's people included); never somebody in a duel or in an arena. */
    public static boolean foe(ServerLevel level, UUID owner, LivingEntity e) {
        if (!e.isAlive() || e.isSpectator() || e instanceof Player p && p.isCreative() || Duels.inDuel(e) || Arena.fighting(e)) return false;
        UUID theirs = of(e);
        if (theirs != null) return !owner.equals(theirs) && WarRegistry.atWar(level, owner, theirs);
        if (e instanceof Enemy) return true;
        return e instanceof Mob m && m.getTarget() != null && friend(level, owner, m.getTarget());
    }

    static List<LivingEntity> friends(ServerLevel level, UUID owner, Vec3 at, double r) {
        return level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, r * 2, r * 2, r * 2), e -> e.isAlive() && e.position().distanceToSqr(at) <= r * r && friend(level, owner, e));
    }

    public static int count(ServerLevel level, UUID owner, Vec3 at, double r) {
        return friends(level, owner, at, r).size();
    }

    public static List<LivingEntity> foes(ServerLevel level, UUID owner, Vec3 at, double r) {
        return level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, r * 2, r * 2, r * 2), e -> e.position().distanceToSqr(at) <= r * r && foe(level, owner, e));
    }
}
