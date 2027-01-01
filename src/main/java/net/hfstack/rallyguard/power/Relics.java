package net.hfstack.rallyguard.power;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.effect.ModEffects;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 2026-12-31: what the five relics do. Roots (forest) hold everybody hostile around; the simoom (desert, David's idea) is a
 * sandstorm nobody can fly in and few can see through; the frost heart (snow) freezes; the standard (plains) steadies whoever
 * fights around it; the pack totem (wild) calls wolves. Nothing here breaks blocks or touches somebody the owner isn't fighting.
 */
public final class Relics {
    private static final String PROP = "rallyguard:prop", PACK = "rallyguard:pack", UNTIL = "rallyguard:packUntil";
    static final int STORM_TICKS = 20 * 40, STANDARD_TICKS = 20 * 30, PACK_TICKS = 20 * 45;
    static final double STORM = 24.0D, STANDARD = 12.0D;
    private static final int GUARD_COOLDOWN = 20 * 60;

    private static final class Zone {
        final ServerLevel level;
        final RelicItem.Kind kind;
        final UUID owner;
        final Vec3 at;
        final long until;
        final List<Entity> props = new ArrayList<>();

        Zone(ServerLevel level, RelicItem.Kind kind, UUID owner, Vec3 at, int ticks) {
            this.level = level;
            this.kind = kind;
            this.owner = owner;
            this.at = at;
            this.until = level.getGameTime() + ticks;
        }
    }

    private static final List<Zone> ZONES = new ArrayList<>();
    /** Things that vanish by themselves: roots around somebody's feet, a parachute... */
    private static final Map<Entity, Long> PASSING = new WeakHashMap<>();
    private static final Map<Guard, Long> NEXT = new WeakHashMap<>();
    static int guardUses;

    /** False when there is nothing it could do here (and then it isn't spent). */
    public static boolean use(ServerLevel level, LivingEntity by, UUID owner, RelicItem.Kind kind) {
        if (!RallyConfig.on(RallyConfig.POWERS)) return false;
        Vec3 at = by.position();
        switch (kind) {
            case ROOTS -> {
                for (LivingEntity e : Sides.foes(level, owner, at, 11.0D)) {
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 110, 6), by);
                    e.addEffect(new MobEffectInstance(MobEffects.JUMP, 110, 128, false, false), by); // too heavy to jump out
                    e.hurt(level.damageSources().indirectMagic(by, by), 2.0F);
                    if (e.isPassenger() && e.getVehicle() instanceof Mob m) m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 110, 6), by);
                    float w = Math.max(0.9F, e.getBbWidth() * 1.3F);
                    Entity roots = block(level, e.position(), Blocks.MANGROVE_ROOTS.defaultBlockState(), w, 0.8F, w, -w / 2, 0.0F, -w / 2);
                    if (roots != null) PASSING.put(roots, level.getGameTime() + 100);
                    level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()), e.getX(), e.getY() + 0.2D, e.getZ(), 24, 0.5D, 0.2D, 0.5D, 0.1D);
                }
                ring(level, at, 11.0D, ParticleTypes.HAPPY_VILLAGER);
                sound(level, at, SoundEvents.RAID_HORN.value(), 0.7F);
                sound(level, at, SoundEvents.ROOTED_DIRT_BREAK, 0.6F);
            }
            case STORM -> {
                ZONES.removeIf(z -> z.kind == kind && z.owner.equals(owner));
                ZONES.add(new Zone(level, kind, owner, at, STORM_TICKS));
                sound(level, at, SoundEvents.ELYTRA_FLYING, 0.6F);
            }
            case FROST -> {
                for (LivingEntity e : Sides.foes(level, owner, at, 10.0D)) {
                    e.setTicksFrozen(Math.max(e.getTicksFrozen(), e.getTicksRequiredToFreeze() + 160));
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 140, 3), by);
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 140, 0), by);
                    e.hurt(level.damageSources().freeze(), 5.0F);
                    level.sendParticles(ParticleTypes.SNOWFLAKE, e.getX(), e.getY(0.5D), e.getZ(), 30, 0.4D, 0.6D, 0.4D, 0.02D);
                }
                for (LivingEntity e : Sides.friends(level, owner, at, 10.0D)) e.clearFire();
                BlockPos c = by.blockPosition();
                for (BlockPos q : BlockPos.betweenClosed(c.offset(-7, -1, -7), c.offset(7, 0, 7))) {
                    if (q.closerThan(c, 7.5D) && level.getBlockState(q).is(Blocks.WATER) && level.getFluidState(q).isSource() && level.getBlockState(q.above()).isAir()
                            && by instanceof Player p && level.mayInteract(p, q)) {
                        level.setBlockAndUpdate(q, Blocks.FROSTED_ICE.defaultBlockState()); // melts by itself, like frost walker's
                        level.scheduleTick(q.immutable(), Blocks.FROSTED_ICE, 200 + level.random.nextInt(100));
                    }
                }
                ring(level, at, 4.0D, ParticleTypes.SNOWFLAKE);
                ring(level, at, 9.0D, ParticleTypes.SNOWFLAKE);
                sound(level, at, SoundEvents.GLASS_BREAK, 0.5F);
                sound(level, at, SoundEvents.POWDER_SNOW_PLACE, 0.6F);
            }
            case STANDARD -> {
                ZONES.removeIf(z -> {
                    if (z.kind != kind || !z.owner.equals(owner)) return false;
                    z.props.forEach(Entity::discard);
                    return true;
                });
                Zone z = new Zone(level, kind, owner, at, STANDARD_TICKS);
                Entity pole = block(level, at, Blocks.STRIPPED_OAK_LOG.defaultBlockState(), 0.14F, 3.4F, 0.14F, -0.07F, 0.0F, -0.07F), cloth = block(level, at, Blocks.RED_WOOL.defaultBlockState(), 1.0F, 1.5F, 0.06F, 0.07F, 1.8F, -0.03F),
                        cross = block(level, at, Blocks.GOLD_BLOCK.defaultBlockState(), 0.24F, 0.24F, 0.24F, -0.12F, 3.35F, -0.12F), mark = block(level, at, Blocks.YELLOW_WOOL.defaultBlockState(), 0.4F, 0.5F, 0.1F, 0.37F, 2.3F, -0.05F);
                for (Entity e : new Entity[]{pole, cloth, cross, mark}) if (e != null) z.props.add(e);
                ZONES.add(z);
                sound(level, at, SoundEvents.RAID_HORN.value(), 1.2F);
                ring(level, at, STANDARD, ParticleTypes.WAX_ON);
            }
            case EMBER -> { // the ground burns under them and never under one's own
                for (LivingEntity e : Sides.friends(level, owner, at, 12.0D)) e.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 600, 0));
                for (int i = 0; i < 8; i++) {
                    double r = 2.0D + i * 1.2D;
                    net.hfstack.rallyguard.campaign.Kit.later(level.getServer(), 1 + i * 3, () -> {
                        ring(level, at, r, ParticleTypes.LAVA);
                        ring(level, at, r, ParticleTypes.FLAME);
                        for (LivingEntity e : Sides.foes(level, owner, at, r + 0.8D)) if (e.position().distanceTo(at) > r - 1.6D) {
                            e.igniteForSeconds(6.0F);
                            e.hurt(level.damageSources().indirectMagic(by, by), 4.0F);
                            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 0), by);
                        }
                    });
                }
                sound(level, at, SoundEvents.BLAZE_SHOOT, 0.5F);
                sound(level, at, SoundEvents.LAVA_POP, 0.6F);
            }
            case RIFT -> { // the enemy is scattered, one's own come together
                int n = 0;
                for (LivingEntity e : Sides.foes(level, owner, at, 12.0D)) {
                    if (e.getMaxHealth() > 150.0F || e.isPassenger()) continue;
                    for (int i = 0; i < 12; i++) {
                        double a = level.random.nextDouble() * Math.PI * 2.0D, r = 14.0D + level.random.nextDouble() * 8.0D;
                        if (e.randomTeleport(at.x + Math.cos(a) * r, at.y + level.random.nextInt(7) - 3, at.z + Math.sin(a) * r, true)) break;
                    }
                    e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0), by);
                    e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0), by);
                    if (e instanceof Mob m) m.setTarget(null);
                    n++;
                }
                for (LivingEntity e : Sides.friends(level, owner, at, 40.0D)) {
                    if (e == by || e.position().distanceTo(at) < 10.0D || e.isPassenger() || !(e instanceof Guard)) continue;
                    for (int i = 0; i < 6; i++) if (e.randomTeleport(at.x + level.random.nextInt(9) - 4, at.y + 1.0D, at.z + level.random.nextInt(9) - 4, true)) break;
                }
                ring(level, at, 3.0D, ParticleTypes.REVERSE_PORTAL);
                ring(level, at, 8.0D, ParticleTypes.PORTAL);
                sound(level, at, SoundEvents.ENDERMAN_TELEPORT, 0.5F);
                sound(level, at, SoundEvents.END_PORTAL_SPAWN, 1.6F);
                if (n == 0 && by instanceof Guard) return false;
            }
            case TIDE -> { // a wave out of the shell: throws them back, puts fires out, and one's own breathe and swim
                for (LivingEntity e : Sides.foes(level, owner, at, 10.0D)) {
                    Vec3 push = e.position().subtract(at).multiply(1, 0, 1).normalize().scale(1.5D * (1.0D - e.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE)));
                    if (e.isPassenger() && !(e instanceof Player)) e.stopRiding();
                    e.setDeltaMovement(push.x, 0.55D, push.z);
                    e.hurtMarked = true;
                    e.hurt(level.damageSources().indirectMagic(by, by), 5.0F);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), by);
                }
                for (LivingEntity e : Sides.friends(level, owner, at, 12.0D)) {
                    e.clearFire();
                    e.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 1200, 0));
                    e.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 400, 0));
                }
                for (int i = 1; i <= 5; i++) {
                    double r = i * 2.0D;
                    net.hfstack.rallyguard.campaign.Kit.later(level.getServer(), i * 2, () -> {
                        ring(level, at, r, ParticleTypes.SPLASH);
                        ring(level, at.add(0.0D, 0.7D, 0.0D), r, ParticleTypes.FALLING_WATER);
                    });
                }
                sound(level, at, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 0.6F);
                sound(level, at, SoundEvents.CONDUIT_ACTIVATE, 1.2F);
            }
            case PACK -> {
                for (int i = 0; i < 4; i++) {
                    double a = Math.PI * i / 2.0D + 0.6D;
                    BlockPos q = BlockPos.containing(at.x + Math.cos(a) * 2.0D, at.y + 0.2D, at.z + Math.sin(a) * 2.0D);
                    Wolf w = EntityType.WOLF.spawn(level, level.getBlockState(q).getCollisionShape(level, q).isEmpty() ? q : by.blockPosition(), MobSpawnType.MOB_SUMMONED);
                    if (w == null) continue;
                    w.getPersistentData().putUUID(PACK, owner);
                    w.getPersistentData().putLong(UNTIL, level.getGameTime() + PACK_TICKS);
                    w.setAge(0);
                    level.sendParticles(ParticleTypes.POOF, w.getX(), w.getY(0.5D), w.getZ(), 12, 0.3D, 0.3D, 0.3D, 0.02D);
                    PASSING.put(w, level.getGameTime() + PACK_TICKS);
                }
                sound(level, at, SoundEvents.WOLF_HOWL, 1.0F);
            }
        }
        level.gameEvent(by, net.minecraft.world.level.gameevent.GameEvent.ITEM_INTERACT_FINISH, by.blockPosition());
        return true;
    }

    @Nullable
    static UUID packOwner(Entity e) {
        return e instanceof Wolf && e.getPersistentData().hasUUID(PACK) ? e.getPersistentData().getUUID(PACK) : null;
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        if (now % 5 == 1 && !PASSING.isEmpty()) {
            for (Entity e : List.copyOf(PASSING.keySet())) {
                if (e.level() != level || PASSING.getOrDefault(e, 0L) > now) continue;
                if (e instanceof LivingEntity) level.sendParticles(ParticleTypes.POOF, e.getX(), e.getY(0.5D), e.getZ(), 10, 0.3D, 0.3D, 0.3D, 0.02D);
                e.discard();
                PASSING.remove(e);
            }
        }
        if (now % 10 == 4) {
            for (Zone z : List.copyOf(ZONES)) if (z.level == level) zone(z, now);
            if (!PASSING.isEmpty()) for (Entity e : List.copyOf(PASSING.keySet())) if (e instanceof Wolf w && w.level() == level && w.isAlive()) hunt(level, w);
        }
        if (now % 10 == 9 && RallyConfig.on(RallyConfig.POWERS)) for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) {
            RelicItem r = g.getOffhandItem().getItem() instanceof RelicItem a ? a : g.getMainHandItem().getItem() instanceof RelicItem b ? b : null;
            if (r == null || !g.isAlive() || now < NEXT.getOrDefault(g, 0L)) continue;
            LivingEntity t = g.getTarget();
            UUID owner = GuardOwnership.getOwner(g);
            if (t == null || !t.isAlive() || owner == null || g.distanceTo(t) > (r.kind == RelicItem.Kind.STORM ? 20.0D : 9.0D) || !Sides.foe(level, owner, t)) continue;
            NEXT.put(g, now + (use(level, g, owner, r.kind) ? GUARD_COOLDOWN : 100));
            g.swing(g.getOffhandItem().getItem() == r ? net.minecraft.world.InteractionHand.OFF_HAND : net.minecraft.world.InteractionHand.MAIN_HAND);
            guardUses++;
        }
    }

    private static void zone(Zone z, long now) {
        if (now > z.until) {
            z.props.forEach(Entity::discard);
            ZONES.remove(z);
            return;
        }
        if (z.kind == RelicItem.Kind.STANDARD) {
            for (LivingEntity e : Sides.friends(z.level, z.owner, z.at, STANDARD)) {
                e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 50, 0, true, false, true));
                e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, true, false, true));
                if (e instanceof Guard g) net.hfstack.rallyguard.morale.Morale.steady(g);
            }
            if (now % 40 < 10) ring(z.level, z.at, STANDARD, ParticleTypes.WAX_ON);
            return;
        }
        for (LivingEntity e : Sides.foes(z.level, z.owner, z.at, STORM)) {
            e.addEffect(new MobEffectInstance(ModEffects.SANDSTORM, 60, 0, false, false, true));
            if (e instanceof Player p) {
                if (p.isFallFlying()) p.stopFallFlying();
                if (p.getAbilities().flying && !p.isCreative() && !p.isSpectator()) {
                    p.getAbilities().flying = false;
                    p.onUpdateAbilities();
                }
            } else if (e instanceof Mob m && m.getTarget() != null && m.distanceTo(m.getTarget()) > 7.0D && z.level.random.nextInt(3) == 0) m.setTarget(null); // lost from sight
            if (e.getY() > z.at.y + 6.0D && !e.onGround()) e.setDeltaMovement(e.getDeltaMovement().add(0.0D, -0.35D, 0.0D)); // pressed down out of the air
            e.hurtMarked = true;
        }
        var sand = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
        for (int i = 0; i < 26; i++) {
            double a = z.level.random.nextDouble() * Math.PI * 2.0D, r = Math.sqrt(z.level.random.nextDouble()) * STORM;
            z.level.sendParticles(sand, z.at.x + Math.cos(a) * r, z.at.y + 1.0D + z.level.random.nextDouble() * 7.0D, z.at.z + Math.sin(a) * r, 3, 1.5D, 0.8D, 1.5D, 0.2D);
        }
        if (now % 60 < 10) sound(z.level, z.at, SoundEvents.ELYTRA_FLYING, 0.5F);
    }

    static boolean stormy(ServerLevel level, Vec3 at) {
        return ZONES.stream().anyMatch(z -> z.level == level && z.kind == RelicItem.Kind.STORM && z.at.distanceTo(at) <= STORM);
    }

    private static void hunt(ServerLevel level, Wolf w) {
        UUID owner = packOwner(w);
        if (owner == null || w.getTarget() != null && w.getTarget().isAlive() && Sides.foe(level, owner, w.getTarget())) return;
        LivingEntity foe = Sides.foes(level, owner, w.position(), 20.0D).stream().min(Comparator.comparingDouble(w::distanceToSqr)).orElse(null);
        w.setPersistentAngerTarget(foe == null ? null : foe.getUUID());
        if (foe != null) w.startPersistentAngerTimer();
        w.setTarget(foe);
    }

    /** The pack never turns on its own side, and nobody's guard goes for its own pack. */
    @SubscribeEvent
    public void onTarget(LivingChangeTargetEvent event) {
        LivingEntity t = event.getNewAboutToBeSetTarget();
        if (t == null || !(event.getEntity().level() instanceof ServerLevel level)) return;
        UUID pack = packOwner(event.getEntity()), prey = packOwner(t);
        if (pack != null && Sides.friend(level, pack, t)) event.setCanceled(true);
        else if (prey != null && event.getEntity() instanceof Guard g && GuardOwnership.getOwner(g) != null && Sides.friend(level, prey, g)) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !event.loadedFromDisk()) return;
        CompoundTag t = event.getEntity().getPersistentData();
        if (t.contains(PROP) || t.contains(PACK)) event.setCanceled(true); // their moment is over
    }

    @SubscribeEvent
    public void onStopping(ServerStoppingEvent event) {
        for (Zone z : ZONES) z.props.forEach(Entity::discard);
        ZONES.clear();
        List.copyOf(PASSING.keySet()).forEach(Entity::discard);
        PASSING.clear();
        NEXT.clear();
    }

    // ==== Bits ====

    public static void ring(ServerLevel level, Vec3 at, double r, net.minecraft.core.particles.ParticleOptions what) {
        int n = (int) (r * 6.0D);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0D * i / n;
            level.sendParticles(what, at.x + Math.cos(a) * r, at.y + 0.3D, at.z + Math.sin(a) * r, 1, 0.1D, 0.2D, 0.1D, 0.0D);
        }
    }

    public static void sound(ServerLevel level, Vec3 at, SoundEvent what, float pitch) {
        level.playSound(null, at.x, at.y, at.z, what, SoundSource.NEUTRAL, 2.0F, pitch);
    }

    /** A block that is only seen: size and corner in blocks, relative to {@code at}. */
    @Nullable
    public static Entity block(ServerLevel level, Vec3 at, BlockState s, float sx, float sy, float sz, float x, float y, float z) {
        CompoundTag t = new CompoundTag();
        t.put("block_state", NbtUtils.writeBlockState(s));
        return display(level, EntityType.BLOCK_DISPLAY, at, t, sx, sy, sz, x, y, z);
    }

    @Nullable
    public static Entity item(ServerLevel level, Vec3 at, ItemStack s, float size, float y) {
        CompoundTag t = new CompoundTag();
        t.put("item", s.save(level.registryAccess()));
        t.putString("item_display", "fixed");
        return display(level, EntityType.ITEM_DISPLAY, at, t, size, size, size, 0.0F, y, 0.0F);
    }

    @Nullable
    private static Entity display(ServerLevel level, EntityType<?> type, Vec3 at, CompoundTag t, float sx, float sy, float sz, float x, float y, float z) {
        Entity e = type.create(level);
        if (e == null) return null;
        CompoundTag shape = new CompoundTag();
        shape.put("translation", floats(x, y, z));
        shape.put("scale", floats(sx, sy, sz));
        shape.put("left_rotation", floats(0, 0, 0, 1));
        shape.put("right_rotation", floats(0, 0, 0, 1));
        t.put("transformation", shape);
        t.putInt("teleport_duration", 2);
        t.putFloat("view_range", 1.5F);
        e.load(t);
        e.setPos(at);
        e.getPersistentData().putBoolean(PROP, true);
        return level.addFreshEntity(e) ? e : null;
    }

    private static ListTag floats(float... f) {
        ListTag l = new ListTag();
        for (float x : f) l.add(FloatTag.valueOf(x));
        return l;
    }
}
