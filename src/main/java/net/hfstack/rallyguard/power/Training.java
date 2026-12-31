package net.hfstack.rallyguard.power;

import net.hfstack.rallyguard.campaign.Kit;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.hfstack.rallyguard.veterancy.VeterancyEvents;
import net.hfstack.rallyguard.contract.VeterancyRegistry;
import net.minecraft.commands.Commands;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.Comparator;
import java.util.List;

/**
 * 2026-12-31 (David): practice. Guards told to train ({@code /entrenar}) hit the nearest target dummy (the MmmMmmMmmMmm mod's), or an
 * armour stand, within 20 blocks. It teaches up to the first rank and no further: the rest is learnt fighting.
 */
public final class Training {
    private static final String TAG = "rallyguard:training";
    static final double SEES = 20.0D;
    public static int blows;

    public static boolean is(Guard g) {
        return g.getPersistentData().getBoolean(TAG);
    }

    public static void set(Guard g, boolean on) {
        if (on) g.getPersistentData().putBoolean(TAG, true);
        else g.getPersistentData().remove(TAG);
    }

    private static boolean dummy(LivingEntity e) {
        return e.isAlive() && (e instanceof ArmorStand || BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().equals("dummmmmmy:target_dummy"));
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 10 != 8) return;
        for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) {
            if (!g.isAlive() || !is(g) || g.getTarget() != null || g.isPassenger() || Ambush.hidden(g)) continue;
            LivingEntity d = level.getEntitiesOfClass(LivingEntity.class, g.getBoundingBox().inflate(SEES), Training::dummy).stream().min(Comparator.comparingDouble(g::distanceToSqr)).orElse(null);
            if (d == null) continue;
            Powers.Role role = Powers.role(g);
            boolean far = role == Powers.Role.ARCHER;
            double dist = g.distanceTo(d);
            if (far ? dist > 12.0D || !g.hasLineOfSight(d) : dist > 2.7D) {
                if (level.getGameTime() % 40 == 8 || g.getNavigation().isDone()) {
                    double a = (g.getId() * 2.399D) % (Math.PI * 2.0D), r = far ? 9.0D : 1.9D; // each on its own side of it
                    GuardModes.postAndMove(g, d.position().add(Math.cos(a) * r, 0.0D, Math.sin(a) * r), 1.0D);
                }
                continue;
            }
            g.getLookControl().setLookAt(d);
            if ((level.getGameTime() / 10 + g.getId()) % (far ? 4 : 2) != 0) continue;
            if (far) {
                Arrow arrow = new Arrow(level, g, new ItemStack(Items.ARROW), null);
                Vec3 to = d.getBoundingBox().getCenter().subtract(arrow.position());
                arrow.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;
                arrow.setBaseDamage(0.5D);
                arrow.shoot(to.x, to.y + to.horizontalDistance() * 0.12D, to.z, 1.6F, 6.0F);
                level.addFreshEntity(arrow);
            } else if (!(d instanceof ArmorStand)) d.hurt(level.damageSources().mobAttack(g), 1.0F);
            g.swing(InteractionHand.MAIN_HAND);
            level.sendParticles(ParticleTypes.CRIT, d.getX(), d.getY(0.7D), d.getZ(), 3, 0.2D, 0.2D, 0.2D, 0.05D);
            blows++;
            if (Veterancy.rank(g) < 1) VeterancyEvents.award(level, g, 0.4D, VeterancyRegistry.Path.HISTORY);
        }
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("entrenar").executes(c -> order(c.getSource().getPlayerOrException())));
    }

    private static int order(ServerPlayer p) {
        List<Guard> group = Kit.chosen(p, 48.0D, 40);
        if (group.isEmpty()) return Kit.fail(p, "train.nobody");
        boolean stop = group.stream().allMatch(Training::is);
        if (!stop && p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(40.0D), Training::dummy).isEmpty()) return Kit.fail(p, "train.no_dummy");
        group.forEach(g -> set(g, !stop));
        return Kit.ok(p, stop ? "train.off" : "train.on", group.size());
    }
}
