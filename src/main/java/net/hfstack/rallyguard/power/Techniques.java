package net.hfstack.rallyguard.power;

import net.hfstack.rallyguard.campaign.Kit;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.hfstack.rallyguard.veterancy.WeaponMastery;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 2027-01-01 (David, D2 of 2026-10-09): what only a veteran does with the weapon they have mastered. From rank 2 and a fifth
 * of the mastery on, in a fight, every few seconds and by themselves: two or three arrows at once (one more with a dragon's
 * bow), a bolt that goes through a file of men, a whirl, a stab in the back, a blow that breaks a shield or the ground. Each
 * kind of weapon has its own; the name floats over the guard for a moment. Any mod's weapon falls in one by class or name.
 */
public final class Techniques {
    public static final int RANK = 2;
    private static final double MASTERY = 0.2D;
    private static final String SIGN = "rallyguard:technique";

    public enum Art { VOLLEY, PIERCE, MARK, WHIRL, BACKSTAB, CLEAVE, QUAKE, LUNGE, REAP }

    private static final Map<UUID, Long> READY = new HashMap<>(), MARKED = new HashMap<>();
    /** Self-test: how many of each were used. */
    public static final Map<Art, Integer> DONE = new HashMap<>();

    @Nullable
    public static Art of(ItemStack s) {
        if (s.isEmpty()) return null;
        String type = WeaponMastery.archetype(s), name = BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().toLowerCase(Locale.ROOT);
        switch (type) {
            case "bow" -> {
                return Art.VOLLEY;
            }
            case "crossbow" -> {
                return Art.PIERCE;
            }
            case "gun" -> {
                return Art.MARK;
            }
            case "trident" -> {
                return Art.LUNGE;
            }
            default -> {
            }
        }
        if (type.equals("ranged") || type.equals("shield") || type.equals("fist")) return null;
        if (has(name, "dagger", "knife", "athame", "sai", "claw")) return Art.BACKSTAB;
        if (has(name, "hammer", "mace", "club", "maul", "forge", "gauntlet")) return Art.QUAKE;
        if (has(name, "spear", "lance", "pike", "halberd", "glaive", "bardiche", "trident", "ortholance")) return Art.LUNGE;
        if (has(name, "scythe", "sickle", "reaper", "soul_render")) return Art.REAP;
        if (type.equals("axe")) return Art.CLEAVE;
        return type.equals("sword") ? Art.WHIRL : null;
    }

    private static boolean has(String name, String... any) {
        for (String a : any) if (name.contains(a)) return true;
        return false;
    }

    public static boolean knows(Guard g) {
        return !g.getPersistentData().getBoolean("rallyguard:plain") && Veterancy.rank(g) >= RANK && WeaponMastery.level(g) >= MASTERY && of(g.getMainHandItem()) != null;
    }

    public static Component name(Art a) {
        return Powers.text("technique." + a.name().toLowerCase(Locale.ROOT));
    }

    private static int rest(Guard g) {
        return (360 - 30 * Math.min(5, Veterancy.rank(g))) * (Veterancy.hasRare(g, net.hfstack.rallyguard.veterancy.RareTrait.WEAPON_MASTER) ? 3 : 4) / 4;
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 10 != 6 || !RallyConfig.on(RallyConfig.TECHNIQUES)) return;
        long now = level.getGameTime();
        for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) {
            LivingEntity t = g.getTarget();
            if (t == null || !t.isAlive() || !g.isAlive()) continue;
            long ready = READY.getOrDefault(g.getUUID(), 0L);
            if (now < ready || !knows(g)) continue;
            if (ready < now - 900L) { // never with the first blow: a fight has to be a fight first
                READY.put(g.getUUID(), now + 50 + level.random.nextInt(110));
                continue;
            }
            UUID owner = GuardOwnership.getOwner(g);
            if (owner == null || !g.hasLineOfSight(t)) continue;
            Art a = of(g.getMainHandItem());
            if (use(level, g, owner, t, a)) {
                READY.put(g.getUUID(), now + rest(g) + level.random.nextInt(40));
                DONE.merge(a, 1, Integer::sum);
                sign(level, g, name(a));
            }
        }
    }

    /** False when it isn't the moment. */
    public static boolean use(ServerLevel level, Guard g, UUID owner, LivingEntity t, Art a) {
        double d = g.distanceTo(t) - t.getBbWidth() / 2.0D;
        int rank = Veterancy.rank(g);
        float hit = (float) Math.max(4.0D, g.getAttributeValue(Attributes.ATTACK_DAMAGE));
        var by = level.damageSources().mobAttack(g);
        Vec3 at = g.position(), way = t.position().subtract(at).multiply(1, 0, 1).normalize();
        switch (a) {
            case VOLLEY, PIERCE -> {
                if (d < 5.0D || d > 40.0D || level.getEntitiesOfClass(LivingEntity.class, g.getBoundingBox().expandTowards(t.getEyePosition().subtract(g.getEyePosition())).inflate(0.6D), e -> e != g && e != g.getVehicle() && Sides.friend(level, owner, e)
                        && e.getBoundingBox().inflate(0.6D).clip(g.getEyePosition(), t.getEyePosition()).isPresent()).size() > 0) return false;
                ItemStack bow = g.getMainHandItem(), ammo = g.getProjectile(bow);
                if (!(ammo.getItem() instanceof ArrowItem)) ammo = new ItemStack(Items.ARROW);
                boolean bone = BuiltInRegistries.ITEM.getKey(bow.getItem()).getPath().contains("dragon");
                int n = a == Art.PIERCE ? 1 : (rank >= 4 ? 3 : 2) + (bone ? 1 : 0);
                for (int i = 0; i < n; i++) {
                    AbstractArrow arrow = ProjectileUtil.getMobArrow(g, ammo, 1.0F, bow);
                    arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
                    double dx = t.getX() - g.getX(), dz = t.getZ() - g.getZ(), dy = t.getY(0.45D) - arrow.getY(), flat = Math.sqrt(dx * dx + dz * dz);
                    float speed = a == Art.PIERCE ? 3.8F : bone ? 3.4F : 2.8F;
                    double lift = flat * flat * 0.025D / (speed * speed), turn = Math.toRadians((i - (n - 1) / 2.0D) * 2.2D);
                    arrow.shoot(dx * Math.cos(turn) - dz * Math.sin(turn), dy + lift, dx * Math.sin(turn) + dz * Math.cos(turn), speed, 0.6F);
                    if (a == Art.PIERCE) {
                        ((net.hfstack.rallyguard.mixin.ArrowPierce) arrow).rallyguard$pierce((byte) 3);
                        arrow.setBaseDamage(arrow.getBaseDamage() + rank * 0.4D);
                    }
                    arrow.setCritArrow(true);
                    level.addFreshEntity(arrow);
                }
                Relics.sound(level, at, a == Art.PIERCE ? SoundEvents.CROSSBOW_SHOOT : SoundEvents.ARROW_SHOOT, a == Art.PIERCE ? 0.6F : 1.3F);
                g.swing(InteractionHand.MAIN_HAND);
            }
            case MARK -> {
                if (d < 6.0D) return false;
                MARKED.put(g.getUUID(), level.getGameTime() + 100);
                t.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60));
                Relics.sound(level, at, SoundEvents.SPYGLASS_USE, 0.8F);
            }
            case WHIRL -> {
                List<LivingEntity> round = Sides.foes(level, owner, at, 3.4D);
                if (d > 3.0D || round.size() < 2 && level.random.nextInt(3) > 0) return false;
                for (int i = 0; i < 8; i++) {
                    int k = i;
                    Kit.later(level.getServer(), 1 + i / 2, () -> level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x + Math.cos(k * 0.785D) * 2.0D, at.y + 1.0D, at.z + Math.sin(k * 0.785D) * 2.0D, 1, 0, 0, 0, 0));
                }
                round = new java.util.ArrayList<>(round);
                round.sort(java.util.Comparator.comparingDouble(g::distanceToSqr));
                for (LivingEntity e : round.subList(0, Math.min(4, round.size()))) strike(g, e, hit * 0.55F, by, 0.7D);
                Relics.sound(level, at, SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F);
                g.swing(InteractionHand.MAIN_HAND);
            }
            case BACKSTAB -> {
                if (d > 5.0D || g.isPassenger()) return false;
                Vec3 back = t.position().subtract(t.getViewVector(1.0F).multiply(1, 0, 1).normalize().scale(1.4D + t.getBbWidth() / 2.0D));
                if (!level.noCollision(g, g.getDimensions(g.getPose()).makeBoundingBox(back)) || level.noCollision(g, g.getDimensions(g.getPose()).makeBoundingBox(back.add(0, -1, 0)))) return false;
                level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 1.0D, at.z, 14, 0.3D, 0.6D, 0.3D, 0.01D);
                g.teleportTo(back.x, back.y, back.z);
                g.lookAt(t, 180.0F, 90.0F);
                strike(g, t, hit * 1.6F, by, 0.2D);
                t.addEffect(new MobEffectInstance(MobEffects.POISON, 80 + rank * 10, 0), g);
                Relics.sound(level, back, SoundEvents.PLAYER_ATTACK_CRIT, 1.4F);
                g.swing(InteractionHand.MAIN_HAND);
            }
            case CLEAVE -> {
                if (d > 2.8D) return false;
                strike(g, t, hit * 1.15F, by, 0.6D);
                if (t instanceof Player p && p.isUsingItem()) p.disableShield();
                else if (t.isBlocking()) t.stopUsingItem();
                if (t instanceof Guard foe) foe.getPersistentData().putLong("rallyguard:broken", level.getGameTime() + 100);
                t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 0), g);
                for (int i = 1; i <= 3; i++) Kit.later(level.getServer(), i * 20, () -> {
                    if (t.isAlive()) t.hurt(level.damageSources().indirectMagic(g, g), 1.0F); // it bleeds
                });
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState()), t.getX(), t.getY(0.6D), t.getZ(), 24, 0.3D, 0.3D, 0.3D, 0.1D);
                Relics.sound(level, at, SoundEvents.SHIELD_BREAK, 0.8F);
                g.swing(InteractionHand.MAIN_HAND);
            }
            case QUAKE -> {
                if (d > 3.5D) return false;
                for (LivingEntity e : Sides.foes(level, owner, at, 4.5D)) {
                    strike(g, e, hit * 0.8F, by, 0.4D);
                    e.setDeltaMovement(e.getDeltaMovement().add(0.0D, 0.55D * (1.0D - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)), 0.0D));
                    e.hurtMarked = true;
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), g);
                }
                var under = level.getBlockState(g.getOnPos());
                for (int r = 1; r <= 4; r++) {
                    int k = r;
                    Kit.later(level.getServer(), r, () -> Relics.ring(level, at, k, under.isAir() ? ParticleTypes.POOF : new BlockParticleOption(ParticleTypes.BLOCK, under)));
                }
                Relics.sound(level, at, SoundEvents.MACE_SMASH_GROUND_HEAVY, 0.9F);
                g.swing(InteractionHand.MAIN_HAND);
            }
            case LUNGE -> {
                if (d < 2.0D || d > 7.0D || g.isPassenger()) return false;
                g.setDeltaMovement(way.x * 1.05D, 0.18D, way.z * 1.05D);
                g.hurtMarked = true;
                java.util.Set<UUID> run = new java.util.HashSet<>();
                for (int i = 0; i < 9; i++) Kit.later(level.getServer(), 1 + i, () -> {
                    if (!g.isAlive()) return;
                    for (LivingEntity e : Sides.foes(level, owner, g.position().add(way.scale(1.2D)), 1.9D)) if (run.add(e.getUUID())) strike(g, e, hit * 1.2F, by, 0.9D);
                    level.sendParticles(ParticleTypes.CRIT, g.getX() + way.x * 1.5D, g.getY() + 1.0D, g.getZ() + way.z * 1.5D, 3, 0.1D, 0.1D, 0.1D, 0.02D);
                });
                Relics.sound(level, at, SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.3F);
                g.swing(InteractionHand.MAIN_HAND);
            }
            case REAP -> {
                if (d > 3.5D) return false;
                float drained = 0.0F;
                for (LivingEntity e : Sides.foes(level, owner, at.add(way.scale(1.5D)), 3.2D)) {
                    float was = e.getHealth();
                    strike(g, e, hit, by, 0.3D);
                    drained += Math.max(0.0F, was - e.getHealth());
                    level.sendParticles(ParticleTypes.SOUL, e.getX(), e.getY(0.6D), e.getZ(), 6, 0.2D, 0.3D, 0.2D, 0.03D);
                }
                g.heal(Math.min(8.0F, drained * 0.4F));
                Relics.sound(level, at, SoundEvents.SOUL_ESCAPE.value(), 0.7F);
                g.swing(InteractionHand.MAIN_HAND);
            }
        }
        return true;
    }

    private static void strike(Guard g, LivingEntity e, float damage, net.minecraft.world.damagesource.DamageSource by, double push) {
        e.invulnerableTime = 0;
        if (!e.hurt(by, damage)) return;
        e.knockback(push, g.getX() - e.getX(), g.getZ() - e.getZ());
    }

    /** The marked shot. */
    @SubscribeEvent
    public void onHurt(LivingIncomingDamageEvent event) {
        if (MARKED.isEmpty() || !(event.getSource().getEntity() instanceof Guard g) || event.getSource().getDirectEntity() == g) return;
        Long until = MARKED.remove(g.getUUID());
        if (until != null && g.level().getGameTime() <= until) event.setAmount(event.getAmount() * 1.75F);
    }

    /** What they have just done, over their head, for a second and a half. */
    public static void sign(ServerLevel level, LivingEntity g, Component what) {
        if (Kit.nearestPlayer(level, g.position()) > 32.0D || !(EntityType.TEXT_DISPLAY.create(level) instanceof Entity e)) return;
        CompoundTag t = e.saveWithoutId(new CompoundTag());
        t.putString("text", Component.Serializer.toJson(what.copy().withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), level.registryAccess()));
        t.putString("billboard", "center");
        t.putInt("background", 0);
        t.putBoolean("shadow", true);
        t.putInt("teleport_duration", 10);
        e.load(t);
        e.moveTo(g.getX(), g.getY() + g.getBbHeight() + 0.55D, g.getZ());
        e.getPersistentData().putBoolean(SIGN, true);
        level.addFreshEntity(e);
        for (int i = 1; i <= 2; i++) Kit.later(level.getServer(), i * 10, () -> e.setPos(g.getX(), g.getY() + g.getBbHeight() + 0.75D, g.getZ()));
        Kit.later(level.getServer(), 30, e::discard);
    }

    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.loadedFromDisk() && event.getEntity().getPersistentData().getBoolean(SIGN)) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        READY.clear();
        MARKED.clear();
    }
}
