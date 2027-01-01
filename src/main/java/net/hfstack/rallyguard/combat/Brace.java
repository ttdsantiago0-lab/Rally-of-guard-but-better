package net.hfstack.rallyguard.combat;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.power.Sides;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.UUID;

/**
 * 2027-01-01 (fights of seven against seven): every arrow a shield stopped still threw its bearer back, so a line of shields
 * under fire went backwards - from 21 blocks to 37 - and was shot to pieces without ever getting there. A guard behind a
 * shield stands its ground: the arrow stops, and so does the push. And bows, which won every one of those fights without a
 * loss, hurt guards and players somewhat less, and shoot slower with somebody at arm's length.
 */
@EventBusSubscriber(modid = "rallyguard")
public final class Brace {
    private static final String AT = "rallyguard:braced";

    private Brace() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        if (event.getBlocked() && event.getEntity() instanceof Guard g && !g.level().isClientSide() && event.getDamageSource().is(DamageTypeTags.IS_PROJECTILE))
            g.getPersistentData().putInt(AT, g.tickCount);
    }

    /** A bow is no use at arm's length. Monsters are left out: that fight was measured on its own, long ago. */
    public static boolean crowded(Guard g) {
        if (!RallyConfig.on(RallyConfig.CROWDED_ARCHERS) || !(g.level() instanceof ServerLevel level)) return false;
        UUID owner = GuardOwnership.getOwner(g);
        return owner != null && !level.getEntitiesOfClass(LivingEntity.class, g.getBoundingBox().inflate(3.0D), e -> e != g && e.isAlive() && (e instanceof Guard || e instanceof Player) && Sides.foe(level, owner, e)).isEmpty();
    }

    @SubscribeEvent
    public static void onArrow(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Guard || event.getEntity() instanceof Player) || !(event.getSource().getDirectEntity() instanceof AbstractArrow) || !(event.getSource().getEntity() instanceof Guard g) || !GuardOwnership.hasOwner(g)) return;
        event.setAmount((float) (event.getAmount() * RallyConfig.d(RallyConfig.ARROWS_AT_GUARDS, 0.75D)));
    }

    @SubscribeEvent
    public static void onKnockBack(LivingKnockBackEvent event) {
        if (event.getEntity() instanceof Guard g && !g.level().isClientSide() && g.getPersistentData().contains(AT) && g.getPersistentData().getInt(AT) == g.tickCount) event.setStrength(event.getStrength() * 0.1F);
    }
}
