package net.hfstack.rallyguard.power;

import net.hfstack.rallyguard.campaign.Kit;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.friends.Mage;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.hfstack.rallyguard.veterancy.VeterancyEvents;
import net.hfstack.rallyguard.contract.VeterancyRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.joml.Vector3f;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 2026-12-31 (David: mages should specialise with veterancy, by element, or cast over an area). A mage is a guard with the
 * apprentice's sceptre or an Ars Nouveau book. An apprentice throws plain bolts. From rank {@link #CHOOSES} its commander picks a school,
 * for good ({@code /mago escuela}, or the panel); from rank {@link #AREA} it also casts over an area, and from
 * {@link #MASTER} it has a master's spell. Nothing here changes a block, and nothing hurts the caster's side.
 */
public final class Schools {
    public enum School {
        ARCANE(0xB07CFF), FIRE(0xFF7A1F), FROST(0x8FDCFF), STORM(0xF4F07A), EARTH(0xB98A55), LIFE(0x7CFF9A);

        public final int color;

        School(int color) {
            this.color = color;
        }

        DustParticleOptions dust(float size) {
            return new DustParticleOptions(new Vector3f((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F), size);
        }
    }

    public static final int CHOOSES = 1, AREA = 2, MASTER = 3, CHANGE = 7;
    private static final String TAG = "rallyguard:school";
    private static final double RANGE = 26.0D;

    private static final class Bolt {
        ServerLevel level;
        UUID owner, by;
        School school;
        Vec3 at, speed;
        int age, rank;
    }

    /** Something that goes on for a while on a spot. */
    private static final class Field {
        ServerLevel level;
        UUID owner, by;
        School school;
        Vec3 at;
        double radius;
        long until;
        int rank;
        final List<Entity> props = new ArrayList<>();
    }

    private static final List<Bolt> BOLTS = new ArrayList<>();
    private static final List<Field> FIELDS = new ArrayList<>();
    private static final Map<Guard, long[]> NEXT = new WeakHashMap<>(); // bolt, area, master
    /** Those a master healer keeps from dying, until when. */
    private static final Map<LivingEntity, Long> SPARED = new WeakHashMap<>();
    public static int casts, areas, masters;

    public static boolean sceptre(Guard g) {
        return g.getMainHandItem().is(ModItems.SCEPTRE.get()) || g.getOffhandItem().is(ModItems.SCEPTRE.get());
    }

    public static boolean is(Guard g) {
        return sceptre(g) || Mage.book(g);
    }

    public static School of(Guard g) {
        try {
            return g.getPersistentData().contains(TAG) ? School.valueOf(g.getPersistentData().getString(TAG)) : School.ARCANE;
        } catch (IllegalArgumentException e) {
            return School.ARCANE;
        }
    }

    public static void set(Guard g, School s) {
        g.getPersistentData().putString(TAG, s.name());
    }

    public static Component name(School s) {
        return Component.translatable("message.rallyguard.school." + s.name().toLowerCase(Locale.ROOT)).withStyle(x -> x.withColor(s.color));
    }

    // ==== When ====

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        for (Bolt b : BOLTS.isEmpty() ? List.<Bolt>of() : List.copyOf(BOLTS)) if (b.level == level) fly(b);
        long now = level.getGameTime();
        if (now % 10 == 1) for (Field f : FIELDS.isEmpty() ? List.<Field>of() : List.copyOf(FIELDS)) if (f.level == level) burn(f, now);
        if (now % 10 != 6 || !RallyConfig.on(RallyConfig.POWERS)) return;
        for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) if (g.isAlive() && is(g)) think(level, g, now);
    }

    private static void think(ServerLevel level, Guard g, long now) {
        UUID owner = GuardOwnership.getOwner(g);
        if (owner == null || net.hfstack.rallyguard.morale.Surrender.is(g)) return;
        School s = of(g);
        int rank = Veterancy.rank(g);
        long[] next = NEXT.computeIfAbsent(g, k -> new long[3]);
        if (now % 20 == 6) level.sendParticles(s.dust(0.8F), g.getX(), g.getY() + 2.25D, g.getZ(), 1, 0.25D, 0.1D, 0.25D, 0.0D);
        boolean duel = net.hfstack.rallyguard.friends.Duels.inDuel(g) || net.hfstack.rallyguard.friends.Arena.fighting(g);
        if (s == School.LIFE) {
            List<LivingEntity> hurt = Sides.friends(level, owner, g.position(), 16.0D).stream().filter(e -> e.getHealth() < e.getMaxHealth() * 0.7F && !Necromancer.risen(e)).sorted(Comparator.comparingDouble(e -> e.getHealth() / e.getMaxHealth())).toList();
            if (rank >= MASTER && now >= next[2] && hurt.size() >= 3 && !duel) next[2] = now + (master(level, g, owner, s, rank, hurt.getFirst().position()) ? 1200 : 40);
            else if (rank >= AREA && now >= next[1] && hurt.size() >= 2 && !duel) next[1] = now + (area(level, g, owner, s, rank, hurt.getFirst().position()) ? 320 : 40);
            else if (!hurt.isEmpty() && now >= next[0] && sceptre(g)) {
                LivingEntity e = hurt.getFirst();
                e.heal(5.0F + rank * 1.5F);
                beam(level, g.getEyePosition(), e.getBoundingBox().getCenter(), s);
                level.sendParticles(ParticleTypes.HEART, e.getX(), e.getY(1.0D), e.getZ(), 3, 0.3D, 0.2D, 0.3D, 0.0D);
                Relics.sound(level, g.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F);
                VeterancyEvents.award(level, g, 2.0D, VeterancyRegistry.Path.HISTORY);
                next[0] = now + 60 - rank * 6L;
                casts++;
                g.swing(InteractionHand.MAIN_HAND);
                return;
            }
        }
        LivingEntity t = g.getTarget();
        if (t == null || !t.isAlive()) return;
        double d = g.distanceTo(t);
        if (d > RANGE || !g.hasLineOfSight(t)) return;
        g.getLookControl().setLookAt(t);
        if (!duel && s != School.LIFE && s != School.ARCANE) {
            int near = Sides.foes(level, owner, t.position(), 5.0D).size();
            boolean worth = near >= 3 || t.getMaxHealth() >= 60.0F;
            if (rank >= MASTER && now >= next[2] && worth && d > 5.0D && master(level, g, owner, s, rank, t.position())) {
                next[2] = now + 1200;
                next[0] = now + 60;
                return;
            }
            if (rank >= AREA && now >= next[1] && (worth || near >= 2) && d > 4.0D && area(level, g, owner, s, rank, t.position())) {
                next[1] = now + 320 - rank * 20L;
                next[0] = now + 40;
                return;
            }
        }
        if (now < next[0] || !sceptre(g)) return; // with a book, the plain cast is the book's own
        if (!duel && d > 4.0D && level.random.nextInt(5) < 3 && Mage.repertoire(level, g, owner)) { // a real spell of Ars Nouveau
            next[0] = now + 90 - rank * 8L;
            return;
        }
        bolt(level, g, owner, s, rank, t);
        next[0] = now + 50 - rank * 5L;
    }

    /** The commander's word (Alt+G): the strongest it knows, where they look; a book's own burst when it knows no school. */
    public static boolean unleash(ServerLevel level, Guard g, UUID owner, @Nullable Vec3 aim) {
        School s = of(g);
        int rank = Veterancy.rank(g);
        LivingEntity t = g.getTarget() != null && g.getTarget().isAlive() ? g.getTarget() : null;
        Vec3 to = aim != null && aim.distanceTo(g.position()) < RANGE + 6.0D ? aim : t != null ? t.position() : s == School.LIFE ? g.position() : null;
        if (to == null) return false;
        if (s != School.ARCANE && rank >= MASTER) return master(level, g, owner, s, rank, to);
        if (s != School.ARCANE && rank >= AREA) return area(level, g, owner, s, rank, to);
        if (t == null && s != School.LIFE) t = Sides.foes(level, owner, to, 6.0D).stream().min(Comparator.comparingDouble(g::distanceToSqr)).orElse(null);
        if (t == null) return false;
        LivingEntity at = t;
        for (int i = 0; i < 3; i++) Kit.later(level.getServer(), 1 + i * 7, () -> {
            if (!g.isAlive() || !at.isAlive()) return;
            if (sceptre(g)) bolt(level, g, owner, s, rank, at);
            else Mage.burst(level, g);
        });
        return true;
    }

    // ==== The bolt ====

    private static void bolt(ServerLevel level, Guard g, UUID owner, School s, int rank, LivingEntity t) {
        Vec3 from = g.getEyePosition().add(g.getViewVector(1.0F).scale(0.6D)), to = t.getBoundingBox().getCenter().add(t.getDeltaMovement().multiply(1, 0, 1).scale(from.distanceTo(t.position()) / 1.4D * 0.6D));
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(0.5D), e -> e != g && e != t && Sides.friend(level, owner, e))) if (e.getBoundingBox().inflate(0.3D).clip(from, to).isPresent()) return;
        Bolt b = new Bolt();
        b.level = level;
        b.owner = owner;
        b.by = g.getUUID();
        b.school = s;
        b.rank = rank;
        b.at = from;
        b.speed = to.subtract(from).normalize().scale(1.4D);
        BOLTS.add(b);
        casts++;
        g.swing(InteractionHand.MAIN_HAND);
        Relics.sound(level, from, s == School.FIRE ? SoundEvents.BLAZE_SHOOT : s == School.FROST ? SoundEvents.GLASS_PLACE : s == School.EARTH ? SoundEvents.STONE_PLACE : SoundEvents.ILLUSIONER_CAST_SPELL, s == School.STORM ? 1.8F : 1.3F);
    }

    private static void fly(Bolt b) {
        Vec3 next = b.at.add(b.speed);
        HitResult wall = b.level.clip(new ClipContext(b.at, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
        Vec3 end = wall.getType() == HitResult.Type.MISS ? next : wall.getLocation();
        LivingEntity hit = b.level.getEntitiesOfClass(LivingEntity.class, new AABB(b.at, end).inflate(0.6D), e -> Sides.foe(b.level, b.owner, e) && e.getBoundingBox().inflate(0.35D).clip(b.at, end).isPresent()).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(b.at))).orElse(null);
        for (int i = 0; i < 3; i++) {
            Vec3 p = b.at.lerp(end, i / 3.0D);
            b.level.sendParticles(b.school.dust(1.1F), p.x, p.y, p.z, 1, 0.04D, 0.04D, 0.04D, 0.0D);
        }
        ParticleOptions spark = switch (b.school) {
            case FIRE -> ParticleTypes.FLAME;
            case FROST -> ParticleTypes.SNOWFLAKE;
            case STORM -> ParticleTypes.ELECTRIC_SPARK;
            case EARTH -> new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DRIPSTONE_BLOCK.defaultBlockState());
            case LIFE -> ParticleTypes.HAPPY_VILLAGER;
            case ARCANE -> ParticleTypes.WITCH;
        };
        b.level.sendParticles(spark, end.x, end.y, end.z, 2, 0.05D, 0.05D, 0.05D, 0.01D);
        b.at = next;
        if (hit == null && wall.getType() == HitResult.Type.MISS && ++b.age < 24) return;
        BOLTS.remove(b);
        b.level.sendParticles(b.school.dust(1.4F), end.x, end.y, end.z, 10, 0.2D, 0.2D, 0.2D, 0.0D);
        if (hit == null) return;
        strike(b.level, b.by, hit, (b.school == School.EARTH ? 7.0F : b.school == School.LIFE ? 4.0F : 5.5F) + b.rank);
        touch(b.level, b.owner, b.by, b.school, hit, b.rank, b.speed);
    }

    private static void strike(ServerLevel level, UUID by, LivingEntity e, float damage) {
        Entity who = level.getEntity(by);
        e.invulnerableTime = Math.min(e.invulnerableTime, 10);
        e.hurt(who instanceof LivingEntity l ? level.damageSources().indirectMagic(l, l) : level.damageSources().magic(), damage);
    }

    /** What each element does to whoever it touches, on top of the damage. */
    private static void touch(ServerLevel level, UUID owner, UUID by, School s, LivingEntity e, int rank, Vec3 push) {
        switch (s) {
            case FIRE -> e.igniteForSeconds(3.0F + rank);
            case FROST -> {
                e.setTicksFrozen(Math.min(e.getTicksRequiredToFreeze() + 100, e.getTicksFrozen() + 90));
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60 + rank * 10, 1));
            }
            case STORM -> {
                Set<LivingEntity> done = new HashSet<>(Set.of(e));
                LivingEntity last = e;
                for (int i = 0; i < 1 + rank; i++) {
                    LivingEntity from = last;
                    LivingEntity n = Sides.foes(level, owner, from.position(), 5.0D).stream().filter(x -> !done.contains(x)).min(Comparator.comparingDouble(from::distanceToSqr)).orElse(null);
                    if (n == null) break;
                    beam(level, from.getBoundingBox().getCenter(), n.getBoundingBox().getCenter(), s);
                    strike(level, by, n, 3.0F + rank * 0.5F);
                    done.add(n);
                    last = n;
                }
            }
            case EARTH -> e.knockback(0.9D, -push.x, -push.z);
            case LIFE -> e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0));
            case ARCANE -> {
            }
        }
    }

    private static void beam(ServerLevel level, Vec3 a, Vec3 b, School s) {
        int n = (int) Math.max(3, a.distanceTo(b) * 3.0D);
        for (int i = 0; i <= n; i++) {
            Vec3 p = a.lerp(b, i / (double) n);
            level.sendParticles(s.dust(0.9F), p.x, p.y, p.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
        }
    }

    // ==== Over an area ====

    private static boolean area(ServerLevel level, Guard g, UUID owner, School s, int rank, Vec3 at) {
        double r = 3.5D + rank * 0.5D;
        Field f = new Field();
        f.level = level;
        f.owner = owner;
        f.by = g.getUUID();
        f.school = s;
        f.at = at;
        f.radius = r;
        f.rank = rank;
        f.until = level.getGameTime() + (s == School.EARTH ? 30 : 110);
        if (s == School.EARTH) for (int i = 0; i < 16; i++) { // spikes push up out of the ground
            double a = i * 2.4D, d = r * Math.sqrt((i + 0.5D) / 16.0D);
            float h = 0.8F + level.random.nextFloat() * 0.9F;
            BlockPos q = BlockPos.containing(at.x + Math.cos(a) * d, at.y, at.z + Math.sin(a) * d);
            Entity e = Relics.block(level, new Vec3(at.x + Math.cos(a) * d, q.getY(), at.z + Math.sin(a) * d), Blocks.POINTED_DRIPSTONE.defaultBlockState(), 0.9F, h, 0.9F, -0.45F, 0.0F, -0.45F);
            if (e != null) f.props.add(e);
        }
        FIELDS.add(f);
        areas++;
        g.swing(InteractionHand.MAIN_HAND);
        Relics.ring(level, at, r, s == School.FIRE ? ParticleTypes.FLAME : s == School.FROST ? ParticleTypes.SNOWFLAKE : s == School.LIFE ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.CRIT);
        Relics.sound(level, at, SoundEvents.EVOKER_PREPARE_ATTACK, 1.2F);
        if (s == School.EARTH) {
            Relics.sound(level, at, SoundEvents.DRIPSTONE_BLOCK_BREAK, 0.6F);
            for (LivingEntity e : Sides.foes(level, owner, at, r)) {
                strike(level, f.by, e, 8.0F + rank);
                e.setDeltaMovement(e.getDeltaMovement().add(0.0D, 0.55D, 0.0D));
                e.hurtMarked = true;
            }
        }
        burn(f, level.getGameTime());
        return true;
    }

    private static void burn(Field f, long now) {
        if (now >= f.until) {
            f.props.forEach(Entity::discard);
            FIELDS.remove(f);
            return;
        }
        if (f.school == School.EARTH) return;
        ParticleOptions what = switch (f.school) {
            case FIRE -> ParticleTypes.FLAME;
            case FROST -> ParticleTypes.SNOWFLAKE;
            case STORM -> ParticleTypes.ELECTRIC_SPARK;
            default -> ParticleTypes.HAPPY_VILLAGER;
        };
        f.level.sendParticles(what, f.at.x, f.at.y + (f.school == School.FIRE || f.school == School.FROST ? 3.0D : 0.4D), f.at.z, 26, f.radius * 0.5D, f.school == School.FROST ? 1.2D : 0.4D, f.radius * 0.5D, 0.02D);
        f.level.sendParticles(f.school.dust(1.3F), f.at.x, f.at.y + 0.5D, f.at.z, 14, f.radius * 0.5D, 0.3D, f.radius * 0.5D, 0.0D);
        if (f.school == School.LIFE) {
            for (LivingEntity e : Sides.friends(f.level, f.owner, f.at, f.radius + 1.5D)) if (e.getHealth() < e.getMaxHealth()) {
                e.heal(1.5F + f.rank * 0.5F);
                if (f.level.getEntity(f.by) instanceof Guard g) VeterancyEvents.award(f.level, g, 0.6D, VeterancyRegistry.Path.HISTORY);
            }
            return;
        }
        List<LivingEntity> in = Sides.foes(f.level, f.owner, f.at, f.radius);
        if (f.school == School.STORM) {
            if (in.isEmpty()) return;
            LivingEntity e = in.get(f.level.random.nextInt(in.size()));
            beam(f.level, e.position().add(0.0D, 7.0D, 0.0D), e.position(), f.school);
            strike(f.level, f.by, e, 5.0F + f.rank);
            Relics.sound(f.level, e.position(), SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.6F);
            return;
        }
        for (LivingEntity e : in) {
            if (now % 20 == 1) strike(f.level, f.by, e, 2.0F + f.rank * 0.5F);
            touch(f.level, f.owner, f.by, f.school, e, 0, Vec3.ZERO);
        }
    }

    // ==== The master's spell ====

    private static boolean master(ServerLevel level, Guard g, UUID owner, School s, int rank, Vec3 at) {
        if (s != School.LIFE) for (LivingEntity e : Sides.friends(level, owner, at, 5.0D)) if (e != g) return false;
        masters++;
        g.swing(InteractionHand.MAIN_HAND);
        Relics.sound(level, g.position(), SoundEvents.EVOKER_PREPARE_SUMMON, 0.9F);
        UUID by = g.getUUID();
        switch (s) {
            case FIRE -> { // a burning rock out of the sky
                Vec3 from = at.add(level.random.nextDouble() * 10.0D - 5.0D, 26.0D, level.random.nextDouble() * 10.0D - 5.0D);
                Entity rock = Relics.block(level, from, Blocks.MAGMA_BLOCK.defaultBlockState(), 2.2F, 2.2F, 2.2F, -1.1F, -1.1F, -1.1F);
                Relics.ring(level, at, 5.5D, ParticleTypes.FLAME);
                for (int i = 1; i <= 24; i++) {
                    int k = i;
                    Kit.later(level.getServer(), i, () -> {
                        Vec3 p = from.lerp(at, k / 24.0D);
                        if (rock != null) rock.setPos(p.x, p.y, p.z);
                        level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 12, 0.7D, 0.7D, 0.7D, 0.03D);
                        level.sendParticles(ParticleTypes.LARGE_SMOKE, p.x, p.y + 1.0D, p.z, 5, 0.5D, 0.5D, 0.5D, 0.01D);
                        if (k < 24) return;
                        if (rock != null) rock.discard();
                        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y + 0.5D, at.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                        level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.5D, at.z, 40, 2.0D, 0.5D, 2.0D, 0.0D);
                        Relics.sound(level, at, SoundEvents.GENERIC_EXPLODE.value(), 0.6F);
                        for (LivingEntity e : Sides.foes(level, owner, at, 5.5D)) {
                            strike(level, by, e, (float) ((18.0D + rank * 2.0D) * (1.0D - e.position().distanceTo(at) / 9.0D)));
                            e.igniteForSeconds(6.0F);
                            e.knockback(1.3D, at.x - e.getX(), at.z - e.getZ());
                        }
                    });
                }
            }
            case FROST -> { // up to four, shut in ice
                List<Entity> ice = new ArrayList<>();
                for (LivingEntity e : Sides.foes(level, owner, at, 6.0D).stream().limit(4).toList()) {
                    float w = e.getBbWidth() + 0.7F, h = e.getBbHeight() + 0.4F;
                    Entity block = Relics.block(level, e.position(), Blocks.ICE.defaultBlockState(), w, h, w, -w / 2, 0.0F, -w / 2);
                    if (block != null) ice.add(block);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 9));
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 4));
                    e.addEffect(new MobEffectInstance(MobEffects.JUMP, 100, 128, false, false));
                    e.setTicksFrozen(e.getTicksRequiredToFreeze() + 160);
                    strike(level, by, e, 6.0F + rank);
                }
                Relics.sound(level, at, SoundEvents.GLASS_BREAK, 0.5F);
                Kit.later(level.getServer(), 100, () -> ice.forEach(e -> {
                    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState()), e.getX(), e.getY() + 1.0D, e.getZ(), 30, 0.4D, 0.7D, 0.4D, 0.1D);
                    e.discard();
                }));
            }
            case STORM -> {
                List<LivingEntity> in = Sides.foes(level, owner, at, 7.0D);
                for (int i = 0; i < 5; i++) {
                    int k = i;
                    Kit.later(level.getServer(), 4 + i * 6, () -> {
                        LivingEntity e = in.isEmpty() ? null : in.get(k % in.size());
                        Vec3 p = e != null && e.isAlive() ? e.position() : at.add(level.random.nextDouble() * 8.0D - 4.0D, 0.0D, level.random.nextDouble() * 8.0D - 4.0D);
                        LightningBolt light = EntityType.LIGHTNING_BOLT.create(level);
                        if (light != null) {
                            light.moveTo(p);
                            light.setVisualOnly(true); // no fire, no charged creepers: the hit is ours
                            level.addFreshEntity(light);
                        }
                        for (LivingEntity x : Sides.foes(level, owner, p, 2.5D)) strike(level, by, x, 9.0F + rank);
                    });
                }
            }
            case EARTH -> { // the ground heaves in a ring that widens
                for (int ring = 1; ring <= 4; ring++) {
                    double r = ring * 1.9D;
                    Kit.later(level.getServer(), ring * 4, () -> {
                        for (int i = 0; i < r * 5.0D; i++) {
                            double a = Math.PI * 2.0D * i / (r * 5.0D);
                            BlockPos q = BlockPos.containing(at.x + Math.cos(a) * r, at.y - 0.5D, at.z + Math.sin(a) * r);
                            BlockState soil = level.getBlockState(q);
                            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, soil.isAir() ? Blocks.DIRT.defaultBlockState() : soil), q.getX() + 0.5D, at.y + 0.2D, q.getZ() + 0.5D, 8, 0.3D, 0.5D, 0.3D, 0.15D);
                        }
                        Relics.sound(level, at, SoundEvents.MACE_SMASH_GROUND_HEAVY, 0.6F);
                        for (LivingEntity e : Sides.foes(level, owner, at, r + 0.9D)) {
                            if (e.position().distanceTo(at) < r - 1.1D) continue;
                            strike(level, by, e, 11.0F + rank);
                            e.setDeltaMovement(e.getDeltaMovement().add(0.0D, 0.75D, 0.0D));
                            e.hurtMarked = true;
                        }
                    });
                }
            }
            case LIFE -> {
                for (LivingEntity e : Sides.friends(level, owner, g.position(), 12.0D)) {
                    if (Necromancer.risen(e)) continue;
                    e.heal(8.0F + rank * 2.0F);
                    SPARED.put(e, level.getGameTime() + 240);
                    e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 0));
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false));
                }
                Relics.ring(level, g.position(), 12.0D, ParticleTypes.HAPPY_VILLAGER);
                Relics.sound(level, g.position(), SoundEvents.BEACON_ACTIVATE, 1.3F);
            }
            case ARCANE -> {
            }
        }
        return true;
    }

    /** Under a master healer's care, the blow that would kill leaves one with a little life - once. */
    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        LivingEntity e = event.getEntity();
        Long until = SPARED.isEmpty() ? null : SPARED.get(e);
        if (until == null || !(e.level() instanceof ServerLevel level) || level.getGameTime() > until || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        SPARED.remove(e);
        event.setCanceled(true);
        e.setHealth(e.getMaxHealth() * 0.25F);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, e.getX(), e.getY(0.6D), e.getZ(), 40, 0.4D, 0.7D, 0.4D, 0.2D);
        Relics.sound(level, e.position(), SoundEvents.TOTEM_USE, 1.4F);
    }

    // ==== Choosing a school ====

    private static MutableComponent text(String key, Object... args) {
        return Component.translatable("message.rallyguard.school." + key, args);
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("mago").then(Commands.literal("escuela").then(Commands.argument("escuela", com.mojang.brigadier.arguments.StringArgumentType.word())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(School.values()).filter(s -> s != School.ARCANE).map(s -> s.name().toLowerCase(Locale.ROOT)), b))
                .executes(c -> choose(c.getSource().getPlayerOrException(), com.mojang.brigadier.arguments.StringArgumentType.getString(c, "escuela"))))));
    }

    /** The nearest selected mage that may choose takes it; one that already has a school pays to change. */
    private static int choose(ServerPlayer p, String what) {
        School s = Arrays.stream(School.values()).filter(x -> x.name().equalsIgnoreCase(what) && x != School.ARCANE).findFirst().orElse(null);
        List<Guard> mages = Kit.chosen(p, 48.0D, 40).stream().filter(Schools::is).toList();
        if (s == null || mages.isEmpty()) {
            p.sendSystemMessage(text("nobody").withStyle(ChatFormatting.GRAY));
            return 0;
        }
        Guard fresh = mages.stream().filter(g -> of(g) == School.ARCANE && Veterancy.rank(g) >= CHOOSES).findFirst().orElse(null);
        Guard g = fresh != null ? fresh : mages.stream().filter(x -> of(x) != School.ARCANE && of(x) != s).findFirst().orElse(null);
        if (g == null) {
            p.sendSystemMessage(text("young", Veterancy.rankComponent(CHOOSES)).withStyle(ChatFormatting.GRAY));
            return 0;
        }
        if (fresh == null && !p.hasInfiniteMaterials() && !Kit.pay(p, CHANGE)) {
            p.sendSystemMessage(text("poor", CHANGE).withStyle(ChatFormatting.GRAY));
            return 0;
        }
        set(g, s);
        p.serverLevel().sendParticles(s.dust(1.6F), g.getX(), g.getY(0.6D), g.getZ(), 60, 0.5D, 0.9D, 0.5D, 0.0D);
        Relics.sound(p.serverLevel(), g.position(), SoundEvents.ENCHANTMENT_TABLE_USE, 1.0F);
        p.sendSystemMessage(text("chosen", g.getDisplayName(), name(s)).withStyle(ChatFormatting.GOLD));
        return 1;
    }

    /** For the panel: selected mages by what they can do next. */
    public static int waiting(ServerPlayer p) {
        return (int) Kit.chosen(p, 48.0D, 40).stream().filter(g -> is(g) && of(g) == School.ARCANE && Veterancy.rank(g) >= CHOOSES).count();
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        BOLTS.clear();
        FIELDS.clear();
        NEXT.clear();
        SPARED.clear();
    }
}
