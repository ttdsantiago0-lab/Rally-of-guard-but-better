package net.hfstack.rallyguard.friends;

import net.hfstack.rallyguard.campaign.Kit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 2026-12-31 (David: villagers who bet). A coliseum with stands fills up when a fight is called: people in the seats, who
 * bet, pay their ticket and go home when it is over. They are scenery - no brain, no trade, nobody can hurt them - and none is
 * ever saved with the world. An arena without stands has the villagers who live around it.
 */
public final class Public {
    static final UUID ID = new UUID(0x52414C4C59L, 0x5055424C4943L);
    private static final String TAG = "rallyguard:public";
    /** Their bets are at most this many times what the players put in: a purse for the brave, not a mint. */
    static final double MOST = 1.5D;

    private Public() {
    }

    public static boolean is(Entity e) {
        return e.getPersistentData().getBoolean(TAG);
    }

    static List<Entity> fill(ServerLevel level, BlockPos center, List<BlockPos> seats) {
        List<Entity> out = new ArrayList<>();
        for (BlockPos seat : seats) {
            if (!level.isPositionEntityTicking(seat)) continue;
            // MCA swaps every Villager for a person of its own and writes them in its family tree for ever: this isn't exactly one
            Villager v = new Villager(EntityType.VILLAGER, level) {
            };
            var r = level.random;
            v.getPersistentData().putBoolean(TAG, true);
            v.setVillagerData(new VillagerData(BuiltInRegistries.VILLAGER_TYPE.getRandom(r).orElseThrow().value(), BuiltInRegistries.VILLAGER_PROFESSION.getRandom(r).orElseThrow().value(), 2));
            double dx = center.getX() - seat.getX(), dz = center.getZ() - seat.getZ();
            float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F + r.nextInt(31) - 15;
            v.moveTo(seat.getX() + 0.5D, seat.getY() - 0.5D, seat.getZ() + 0.5D, yaw, 0.0F); // on the lower half of the stair
            v.setYBodyRot(yaw);
            v.setYHeadRot(yaw);
            v.setNoAi(true);
            v.setSilent(true);
            v.setInvulnerable(true);
            if (level.addFreshEntity(v)) out.add(v);
        }
        return out;
    }

    /** After a while to clap. */
    static void leave(ServerLevel level, List<Entity> people, int after) {
        if (people.isEmpty()) return;
        Kit.later(level.getServer(), after, () -> people.forEach(Entity::discard));
    }

    /** How many would bet: those in the seats, or the villagers around. */
    static int size(ServerLevel level, BlockPos center, int radius, List<Entity> seated) {
        return !seated.isEmpty() ? seated.size() : Math.min(12, level.getEntitiesOfClass(AbstractVillager.class, new AABB(center).inflate(radius + 24.0D, 12.0D, radius + 24.0D), e -> e.isAlive() && !is(e)).size());
    }

    public static final class Events {
        /** One that a crash left behind doesn't come back. */
        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public void onJoin(EntityJoinLevelEvent event) {
            if (!event.getLevel().isClientSide() && event.loadedFromDisk() && is(event.getEntity())) event.setCanceled(true);
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public void onClick(PlayerInteractEvent.EntityInteract event) {
            if (is(event.getTarget())) event.setCanceled(true);
        }
    }
}
