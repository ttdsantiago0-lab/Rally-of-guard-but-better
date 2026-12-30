package net.hfstack.rallyguard.friends;

import net.hfstack.rallyguard.RallyOfTheGuard;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.order.MountDriver;
import net.hfstack.rallyguard.veterancy.RareTrait;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.List;

/**
 * 2026-12-30 (D-0037, David's column): three more rare traits with an effect. Unlike the E2A rule for ranks, D-0037 asks
 * for real statistics here. Provisional numbers.
 * <ul>
 *     <li>GUNSLINGER_HUNTER ("resistencia a proyectiles pasiva"): {@link #GUNNERS} kills of shooters with a gun; takes 25 %
 *     less from projectiles.</li>
 *     <li>BORN_RIDER ("boosteo progresivo a su montura y a él"): {@link #RIDER_KILLS} kills from the saddle; its mount is
 *     15 % faster while it rides, and it takes 10 % less in the saddle.</li>
 *     <li>SEA_WOLF ("que pudieran nadar o no pudieran ahogarse"): {@link #SEA_KILLS} kills aboard a boat or in the water;
 *     never drowns and swims faster.</li>
 * </ul>
 */
public final class RareEffects {
    static final int GUNNERS = 10;
    static final int RIDER_KILLS = 25;
    static final int SEA_KILLS = 10;
    private static final ResourceLocation RIDER_SPEED = ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "born_rider_speed");
    private static final ResourceLocation SEA_SPEED = ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "sea_wolf_swim");

    @SubscribeEvent
    public void onKill(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof Guard g) || !(g.level() instanceof ServerLevel level) || !GuardOwnership.hasOwner(g)) return;
        LivingEntity victim = event.getEntity();
        if (net.hfstack.rallyguard.compat.ScorchedGunsCompat.isGun(victim.getMainHandItem())) {
            Veterancy.countRare(level, g, "gunnerKills", GUNNERS, RareTrait.GUNSLINGER_HUNTER);
        }
        if (MountDriver.mountOf(g) != null) Veterancy.countRare(level, g, "riderKills", RIDER_KILLS, RareTrait.BORN_RIDER);
        if (g.isInWater() || (g.isPassenger() && Boarding.aboard(g))) Veterancy.countRare(level, g, "seaKills", SEA_KILLS, RareTrait.SEA_WOLF);
    }

    @SubscribeEvent
    public void onHurt(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Guard g) || g.level().isClientSide() || !GuardOwnership.hasOwner(g)) return;
        if (event.getSource().is(DamageTypeTags.IS_PROJECTILE) && Veterancy.hasRare(g, RareTrait.GUNSLINGER_HUNTER)) {
            event.setAmount(event.getAmount() * 0.75F);
        }
        if (MountDriver.mountOf(g) != null && Veterancy.hasRare(g, RareTrait.BORN_RIDER)) event.setAmount(event.getAmount() * 0.9F);
        if (event.getSource().is(DamageTypeTags.IS_DROWNING) && Veterancy.hasRare(g, RareTrait.SEA_WOLF)) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 40 != 13) return;
        for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) {
            if (g.isAlive()) refresh(g);
        }
    }

    static void refresh(Guard g) {
        boolean sea = Veterancy.hasRare(g, RareTrait.SEA_WOLF);
        if (sea && g.getAirSupply() < g.getMaxAirSupply()) g.setAirSupply(g.getMaxAirSupply());
        modifier(g, net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED, SEA_SPEED, sea ? 0.5D : 0.0D);
        LivingEntity mount = MountDriver.mountOf(g);
        if (mount != null) modifier(mount, Attributes.MOVEMENT_SPEED, RIDER_SPEED, Veterancy.hasRare(g, RareTrait.BORN_RIDER) ? 0.15D : 0.0D);
    }

    private static void modifier(LivingEntity e, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute,
                                 ResourceLocation id, double share) {
        AttributeInstance a = e.getAttribute(attribute);
        if (a == null || a.hasModifier(id) == share > 0.0D) return;
        if (share > 0.0D) a.addTransientModifier(new AttributeModifier(id, share, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        else a.removeModifier(id);
    }

    public static List<String> selfTest(ServerLevel level, net.minecraft.core.BlockPos at) {
        Guard g = tallestegg.guardvillagers.GuardEntityType.GUARD.get().spawn(level, at, net.minecraft.world.entity.MobSpawnType.COMMAND);
        g.setOwnerId(new java.util.UUID(14L, 1L));
        Veterancy.grantRare(level, g, RareTrait.GUNSLINGER_HUNTER);
        Veterancy.grantRare(level, g, RareTrait.SEA_WOLF);
        float full = g.getHealth();
        g.hurt(level.damageSources().drown(), 4.0F);
        boolean dry = g.getHealth() == full;
        g.setAirSupply(5);
        refresh(g);
        boolean air = g.getAirSupply() == g.getMaxAirSupply();
        g.discard();
        return List.of((dry && air ? "PASS " : "FAIL ") + "lobo de mar no se ahoga (" + dry + ", " + air + ")");
    }
}
