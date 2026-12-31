package net.hfstack.rallyguard.power;

import net.hfstack.rallyguard.campaign.Kit;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * 2026-12-31 (David's idea 18): guards under the ground. {@code /emboscada}: the selected ones dig in where they stand, if it is
 * earth or sand, and nothing shows but turned soil now and then. The first enemy within five blocks of any of them
 * brings them all out at once, striking harder for a moment while the enemy is dazed. The order again calls them out.
 */
public final class Ambush {
    private static final String TAG = "rallyguard:ambush";
    static final int MOST = 12;
    static final double NEAR = 5.0D, TOGETHER = 26.0D;

    public static boolean hidden(LivingEntity e) {
        return e.getPersistentData().contains(TAG);
    }

    private static boolean soft(ServerLevel level, BlockPos p) {
        return level.getBlockState(p).is(BlockTags.MINEABLE_WITH_SHOVEL) && level.getBlockState(p.below()).isSolidRender(level, p.below());
    }

    /** False when it stands on something it can't dig into. */
    public static boolean hide(ServerLevel level, Guard g) {
        BlockPos feet = BlockPos.containing(g.getX(), g.getY() + 0.1D, g.getZ());
        if (hidden(g) || !g.onGround() || g.isPassenger() || g.getTarget() != null || Necromancer.risen(g) || !soft(level, feet.below())) return false;
        GuardModes.postHere(g);
        CompoundTag t = new CompoundTag();
        t.putDouble("Y", g.getY());
        g.getPersistentData().put(TAG, t);
        dust(level, g, 40);
        Relics.sound(level, g.position(), SoundEvents.ROOTED_DIRT_BREAK, 0.6F);
        g.setNoAi(true);
        g.setInvisible(true);
        g.setSilent(true);
        g.setInvulnerable(true);
        g.setDeltaMovement(0, 0, 0);
        g.moveTo(feet.getX() + 0.5D, g.getY() - 2.4D, feet.getZ() + 0.5D, g.getYRot(), 0.0F);
        return true;
    }

    public static void rise(ServerLevel level, Guard g, boolean strike) {
        if (!hidden(g)) return;
        double y = g.getPersistentData().getCompound(TAG).getDouble("Y");
        g.getPersistentData().remove(TAG);
        g.setNoAi(false);
        g.setInvisible(false);
        g.setSilent(false);
        g.setInvulnerable(false);
        g.moveTo(g.getX(), y, g.getZ(), g.getYRot(), 0.0F);
        g.setDeltaMovement(0.0D, 0.35D, 0.0D);
        dust(level, g, 60);
        Relics.sound(level, g.position(), SoundEvents.ROOTED_DIRT_BREAK, 0.8F);
        UUID owner = GuardOwnership.getOwner(g);
        if (!strike || owner == null) return;
        g.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 1));
        g.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1));
        List<LivingEntity> foes = Sides.foes(level, owner, g.position(), 7.0D);
        for (LivingEntity e : foes) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
            e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0));
        }
        foes.stream().min(Comparator.comparingDouble(g::distanceToSqr)).ifPresent(e -> CommandTargeting.issue(g, e));
    }

    private static void dust(ServerLevel level, Guard g, int n) {
        double y = hidden(g) ? g.getPersistentData().getCompound(TAG).getDouble("Y") : g.getY();
        BlockState soil = level.getBlockState(BlockPos.containing(g.getX(), y - 0.5D, g.getZ()));
        if (!soil.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, soil), g.getX(), y + 0.1D, g.getZ(), n, 0.4D, 0.15D, 0.4D, 0.08D);
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 5 != 2) return;
        for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) {
            if (!g.isAlive() || !hidden(g)) continue;
            UUID owner = GuardOwnership.getOwner(g);
            var top = new net.minecraft.world.phys.Vec3(g.getX(), g.getPersistentData().getCompound(TAG).getDouble("Y"), g.getZ());
            BlockPos lid = BlockPos.containing(top.x, top.y - 0.5D, top.z);
            boolean dug = level.getBlockState(lid).isAir(); // somebody dug it up
            if (owner == null || dug || !Sides.foes(level, owner, top, NEAR).isEmpty()) {
                for (Guard o : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) if (hidden(o) && (o == g || owner != null && GuardOwnership.isOwnedBy(o, owner) && o.distanceTo(g) <= TOGETHER)) rise(level, o, true);
                if (owner != null) Relics.sound(level, top, SoundEvents.RAID_HORN.value(), 1.5F);
                return;
            }
            if (level.random.nextInt(24) == 0) dust(level, g, 2);
        }
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("emboscada").executes(c -> order(c.getSource().getPlayerOrException())));
    }

    private static int order(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        if (!RallyConfig.on(RallyConfig.POWERS)) return 0;
        List<Guard> group = Kit.chosen(p, 48.0D, MOST);
        List<Guard> under = group.stream().filter(Ambush::hidden).toList();
        if (!under.isEmpty()) {
            under.forEach(g -> rise(level, g, false));
            return Kit.ok(p, "ambush.out", under.size());
        }
        int n = 0;
        for (Guard g : group) if (hide(level, g)) n++;
        return n == 0 ? Kit.fail(p, "ambush.none") : Kit.ok(p, "ambush.in", n);
    }
}
