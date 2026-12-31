package net.hfstack.rallyguard.power;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.EnumSet;

/** 2026-12-31: whoever fights with spells keeps out of arm's reach: 7 to 16 blocks from the enemy, stepping back when one comes close. */
public final class CasterGoal extends Goal {
    private static final double NEAR = 6.0D, FAR = 16.0D;
    private final Guard guard;
    private int pause;

    public CasterGoal(Guard guard) {
        this.guard = guard;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean caster() {
        return (Schools.sceptre(guard) || Necromancer.is(guard)) && !Necromancer.risen(guard) && !guard.isPassenger();
    }

    @Override
    public boolean canUse() {
        LivingEntity t = guard.getTarget();
        return t != null && t.isAlive() && caster();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity t = guard.getTarget();
        if (t == null) return;
        guard.getLookControl().setLookAt(t, 30.0F, 30.0F);
        double d = guard.distanceTo(t);
        if (d < 1.9D && guard.tickCount % 20 == 0) { // cornered: the staff is also a stick
            guard.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            guard.doHurtTarget(t);
        }
        if (pause-- > 0) return;
        pause = 8;
        if (d < NEAR) {
            Vec3 to = DefaultRandomPos.getPosAway(guard, 9, 4, t.position());
            if (to != null && to.distanceToSqr(t.position()) > d * d) guard.getNavigation().moveTo(to.x, to.y, to.z, 1.0D);
            pause = 14;
        } else if (d > FAR || !guard.hasLineOfSight(t)) guard.getNavigation().moveTo(t, 0.8D);
        else guard.getNavigation().stop();
    }

    @Override
    public void stop() {
        guard.getNavigation().stop();
    }

    public static final class Hook {
        @SubscribeEvent
        public void onJoin(EntityJoinLevelEvent event) {
            if (event.getLevel().isClientSide() || !(event.getEntity() instanceof Guard g)) return;
            if (g.goalSelector.getAvailableGoals().stream().noneMatch(w -> w.getGoal() instanceof CasterGoal)) g.goalSelector.addGoal(2, new CasterGoal(g));
        }
    }
}
