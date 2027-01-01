package net.hfstack.rallyguard.power;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.hfstack.rallyguard.campaign.Engineers;
import net.hfstack.rallyguard.campaign.Kit;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.friends.Medic;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 2026-12-31: a role is what a guard carries (D-0026), and each role has one power the commander calls for: Alt+G, the
 * campaign panel or {@code /poder}. It lasts seconds and rests a minute (less with rank), so the moment is the skill.
 */
public final class Powers {
    public enum Role {ENGINEER, NECROMANCER, MAGE, MEDIC, BOMBER, GUNNER, RIDER, SHIELD, ARCHER, SWORD}

    static final int REST = 20 * 60;
    private static final double REACH = 64.0D;
    private static final Map<UUID, Long> READY = new HashMap<>();

    public static Role role(Guard g) {
        if (Engineers.is(g)) return Role.ENGINEER;
        if (Necromancer.is(g)) return Role.NECROMANCER;
        if (Schools.is(g)) return Role.MAGE;
        if (Medic.healing(g.getOffhandItem())) return Role.MEDIC;
        if (net.hfstack.rallyguard.friends.Bomber.carries(g)) return Role.BOMBER;
        if (net.hfstack.rallyguard.campaign.Gunner.is(g)) return Role.GUNNER;
        if (g.getVehicle() instanceof LivingEntity) return Role.RIDER;
        if (g.getOffhandItem().getItem() instanceof ShieldItem) return Role.SHIELD;
        return shoots(g.getMainHandItem()) ? Role.ARCHER : Role.SWORD;
    }

    private static boolean shoots(ItemStack s) {
        return s.getItem() instanceof ProjectileWeaponItem || net.hfstack.rallyguard.combat.GuardPack.ammoFor(s) != null;
    }

    static int rest(Guard g) {
        return REST - 100 * Math.min(6, Veterancy.rank(g));
    }

    public static MutableComponent text(String key, Object... args) {
        return Component.translatable("message.rallyguard.power." + key, args);
    }

    public static Component name(Role r) {
        return text("role." + r.name().toLowerCase(Locale.ROOT));
    }

    /** The selected guards (or those within 10 blocks) use their power, all or one role; how many did. */
    public static int order(ServerPlayer p, @Nullable Role only) {
        ServerLevel level = p.serverLevel();
        if (!RallyConfig.on(RallyConfig.POWERS)) return 0;
        List<Guard> group = Kit.chosen(p, REACH, 40);
        HitResult hit = p.pick(REACH, 1.0F, false);
        Vec3 aim = hit instanceof BlockHitResult && hit.getType() == HitResult.Type.BLOCK ? hit.getLocation() : null;
        Map<Role, Integer> used = new EnumMap<>(Role.class);
        long soonest = Long.MAX_VALUE, now = level.getGameTime();
        int resting = 0;
        for (Guard g : group) {
            Role r = role(g);
            if (only != null && r != only || Necromancer.risen(g)) continue;
            long ready = READY.getOrDefault(g.getUUID(), 0L);
            if (ready > now) {
                resting++;
                soonest = Math.min(soonest, ready - now);
            } else if (use(level, g, p.getUUID(), r, aim)) {
                READY.put(g.getUUID(), now + rest(g));
                used.merge(r, 1, Integer::sum);
            }
        }
        MutableComponent line = Component.empty();
        used.forEach((r, n) -> line.append(line.getSiblings().isEmpty() ? "" : ", ").append(text("did", n, text("name." + r.name().toLowerCase(Locale.ROOT)))));
        if (resting > 0) line.append(line.getSiblings().isEmpty() ? "" : " · ").append(text("resting", resting, (soonest + 19) / 20).withStyle(ChatFormatting.GRAY));
        if (line.getSiblings().isEmpty()) line.append(text(group.isEmpty() ? "nobody" : "nothing").withStyle(ChatFormatting.GRAY));
        p.displayClientMessage(line.withStyle(ChatFormatting.GOLD), true);
        return used.values().stream().mapToInt(i -> i).sum();
    }

    /** False when it would be wasted. */
    public static boolean use(ServerLevel level, Guard g, UUID owner, Role role, @Nullable Vec3 aim) {
        int rank = Veterancy.rank(g);
        LivingEntity target = g.getTarget() != null && g.getTarget().isAlive() ? g.getTarget() : null;
        Vec3 at = g.position();
        switch (role) {
            case GUNNER -> { // The barrage: every machine around loaded at once on that spot, and a shot of their own
                Vec3 to = aim != null && aim.distanceTo(at) > 8.0D ? aim : target != null ? target.position() : null;
                return to != null && net.hfstack.rallyguard.campaign.Gunner.barrage(level, g, owner, to, rank);
            }
            case SHIELD -> { // The wall: whoever stands by it takes much less
                for (LivingEntity e : Sides.friends(level, owner, at, 4.5D)) e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160 + 20 * rank, 1));
                g.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 1));
                Relics.ring(level, at, 2.0D, ParticleTypes.CRIT);
                Relics.sound(level, at, SoundEvents.SHIELD_BLOCK, 0.6F);
            }
            case ARCHER -> { // A rain of arrows on the block the commander is looking at, or on the guard's own target
                Vec3 to = aim != null && aim.distanceTo(at) < REACH && aim.distanceTo(at) > 5.0D ? aim : target != null ? target.position() : null;
                if (to == null) return false;
                for (LivingEntity e : Sides.friends(level, owner, to, 4.0D)) if (e != g) return false; // never on our own
                for (int i = 0; i < 14 + rank * 2; i++) Kit.later(level.getServer(), 10 + i * 2, () -> {
                    if (!g.isAlive()) return;
                    double a = level.random.nextDouble() * Math.PI * 2.0D, r = Math.sqrt(level.random.nextDouble()) * 3.2D;
                    double x = to.x + Math.cos(a) * r, z = to.z + Math.sin(a) * r;
                    List<LivingEntity> under = Sides.foes(level, owner, to, 5.0D);
                    if (!under.isEmpty() && level.random.nextInt(5) < 3) { // most of them where somebody stands
                        LivingEntity e = under.get(level.random.nextInt(under.size()));
                        x = e.getX() + (level.random.nextDouble() - 0.5D) * 0.7D;
                        z = e.getZ() + (level.random.nextDouble() - 0.5D) * 0.7D;
                    }
                    Arrow arrow = new Arrow(level, x, to.y + 16.0D, z, new ItemStack(Items.ARROW), null);
                    arrow.setOwner(g);
                    arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
                    arrow.setBaseDamage(2.2D);
                    arrow.shoot(0.0D, -1.0D, 0.0D, 1.6F, 1.0F);
                    level.addFreshEntity(arrow);
                });
                g.getLookControl().setLookAt(to.x, to.y + 14.0D, to.z);
                Relics.ring(level, to, 3.2D, ParticleTypes.CRIT);
                Relics.sound(level, at, SoundEvents.CROSSBOW_SHOOT, 0.7F);
            }
            case RIDER -> { // The stampede: straight through whoever is in the way
                if (!(g.getVehicle() instanceof LivingEntity mount)) return false;
                Vec3 to = target != null ? target.position() : aim;
                if (to == null) return false;
                Vec3 dir = to.subtract(mount.position()).multiply(1, 0, 1).normalize();
                java.util.Set<UUID> hit = new java.util.HashSet<>();
                for (int i = 0; i < 24; i++) Kit.later(level.getServer(), 1 + i, () -> {
                    if (!g.isAlive() || g.getVehicle() != mount || !mount.isAlive()) return;
                    mount.setDeltaMovement(dir.x * 0.75D, Math.min(0.1D, mount.getDeltaMovement().y), dir.z * 0.75D);
                    mount.hurtMarked = true;
                    for (LivingEntity e : Sides.foes(level, owner, mount.position().add(dir), 2.4D)) {
                        if (!hit.add(e.getUUID())) continue;
                        e.hurt(level.damageSources().mobAttack(g), 7.0F + rank);
                        e.knockback(1.6D, -dir.x, -dir.z);
                    }
                    level.sendParticles(ParticleTypes.CLOUD, mount.getX(), mount.getY() + 0.1D, mount.getZ(), 2, 0.3D, 0.05D, 0.3D, 0.01D);
                });
                Relics.sound(level, at, SoundEvents.HORSE_GALLOP, 0.7F);
            }
            case SWORD -> { // The charge
                g.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120 + 20 * rank, 1));
                g.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120 + 20 * rank, 0));
                g.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 0));
                if (target != null && g.distanceTo(target) > 3.0F && g.distanceTo(target) < 12.0F && g.onGround()) {
                    Vec3 d = target.position().subtract(at).multiply(1, 0, 1).normalize();
                    g.setDeltaMovement(d.x * 0.9D, 0.42D, d.z * 0.9D);
                    g.hurtMarked = true;
                }
                level.sendParticles(ParticleTypes.ANGRY_VILLAGER, g.getX(), g.getEyeY() + 0.4D, g.getZ(), 3, 0.3D, 0.1D, 0.3D, 0.0D);
                Relics.sound(level, at, SoundEvents.RAVAGER_ROAR, 1.5F);
            }
            case MEDIC -> {
                List<LivingEntity> hurt = Sides.friends(level, owner, at, 9.0D).stream().filter(e -> e.getHealth() < e.getMaxHealth() * 0.95F).toList();
                if (hurt.isEmpty()) return false;
                for (LivingEntity e : hurt) {
                    e.heal(8.0F + 2.0F * rank);
                    for (var bad : List.copyOf(e.getActiveEffects())) if (bad.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) e.removeEffect(bad.getEffect());
                    level.sendParticles(ParticleTypes.HEART, e.getX(), e.getY(1.0D), e.getZ(), 5, 0.4D, 0.3D, 0.4D, 0.0D);
                }
                Relics.sound(level, at, SoundEvents.BREWING_STAND_BREW, 1.4F);
            }
            case BOMBER -> { // Smoke: the enemy loses sight of us
                Vec3 mid = target != null ? at.add(target.position().subtract(at).scale(0.5D)) : at;
                for (int i = 0; i < 12; i++) Kit.later(level.getServer(), 1 + i * 8, () -> level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, mid.x, mid.y + 1.0D, mid.z, 26, 2.6D, 0.8D, 2.6D, 0.004D));
                for (LivingEntity e : Sides.foes(level, owner, mid, 9.0D)) {
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 100, 0));
                    if (e instanceof Mob m) m.setTarget(null);
                }
                for (LivingEntity e : Sides.friends(level, owner, mid, 9.0D)) e.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 100, 0));
                Relics.sound(level, at, SoundEvents.FIRE_EXTINGUISH, 0.6F);
            }
            case ENGINEER -> { // Caltrops on the ground ahead for a while
                Vec3 to = aim != null && aim.distanceTo(at) < 16.0D ? aim : target != null ? target.position() : null;
                if (to == null) return false;
                java.util.List<net.minecraft.world.entity.Entity> spikes = new java.util.ArrayList<>();
                for (int i = 0; i < 9; i++) {
                    double a = i * 2.4D, r = 0.9D * Math.sqrt(i);
                    var s = Relics.block(level, to.add(Math.cos(a) * r, 0.0D, Math.sin(a) * r), net.minecraft.world.level.block.Blocks.POINTED_DRIPSTONE.defaultBlockState(), 0.5F, 0.5F, 0.5F, -0.25F, 0.0F, -0.25F);
                    if (s != null) spikes.add(s);
                }
                for (int i = 0; i < 40; i++) Kit.later(level.getServer(), 1 + i * 10, () -> {
                    for (LivingEntity e : Sides.foes(level, owner, to, 3.6D)) {
                        e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2));
                        e.hurt(level.damageSources().source(net.minecraft.world.damagesource.DamageTypes.CACTUS), 1.0F);
                    }
                });
                Kit.later(level.getServer(), 402, () -> spikes.forEach(net.minecraft.world.entity.Entity::discard));
                Relics.sound(level, at, SoundEvents.CHAIN_PLACE, 0.8F);
            }
            case NECROMANCER -> {
                int n = 0;
                while (n < 10 && Necromancer.raise(level, g, owner, Necromancer.most(rank) + 1) != null) n++;
                return Necromancer.conjure(level, g, owner, true) || n > 0;
            }
            case MAGE -> {
                if (!Schools.unleash(level, g, owner, aim)) return false;
                level.sendParticles(ParticleTypes.ENCHANT, g.getX(), g.getY(1.0D), g.getZ(), 40, 0.5D, 0.8D, 0.5D, 0.4D);
            }
        }
        return true;
    }

    /** For the panel: how many of each role are at the player's orders nearby. */
    public static Map<Role, Integer> count(ServerPlayer p) {
        Map<Role, Integer> out = new EnumMap<>(Role.class);
        for (Guard g : p.serverLevel().getEntitiesOfClass(Guard.class, p.getBoundingBox().inflate(REACH), x -> x.isAlive() && GuardOwnership.isOwnedBy(x, p.getUUID()) && !Necromancer.risen(x))) out.merge(role(g), 1, Integer::sum);
        return out;
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("poder").executes(c -> order(c.getSource().getPlayerOrException(), null))
                .then(Commands.argument("rol", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Role.values()).map(r -> r.name().toLowerCase(Locale.ROOT)), b))
                        .executes(c -> {
                            for (Role r : Role.values()) if (r.name().equalsIgnoreCase(StringArgumentType.getString(c, "rol"))) return order(c.getSource().getPlayerOrException(), r);
                            return 0;
                        })));
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        READY.clear();
    }
}
