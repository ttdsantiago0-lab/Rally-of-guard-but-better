package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.power.Relics;
import net.hfstack.rallyguard.power.Sides;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * 2026-12-31: a catapult. An engineer builds it and then works it: with any engineer of its owner within four blocks it throws a
 * stone every seven seconds at the nearest enemy between 12 and 64 blocks, over walls and all. Stones come from a chest or
 * barrel within five blocks; TNT in there makes a burning shot. The ground is never broken. It is only seen (block displays),
 * so its place is kept with the world and it is put together again when somebody comes back.
 * <p>
 * Two more machines work the same way. A <b>ballista</b> ({@code /ingeniero torreta}), for the top of a tower: a heavy bolt every
 * three seconds, straight, at whoever it sees within 48 blocks, through the first it meets; bolts are made of the arrows in the chest. A
 * <b>radar</b> ({@code /ingeniero radar}): every four seconds it finds who is coming within 96 blocks, tells its owner how many and from where, and
 * marks them; machines within 48 blocks of it reach half as far again, and the ballistas shoot by themselves, slower, with
 * nobody at them. A <b>gunner</b> ({@link Gunner}) works any of them faster than an engineer.
 */
public final class Catapults {
    enum Kind {
        CATAPULT(12.0D, 64.0D, 140, 4), BALLISTA(3.0D, 48.0D, 60, 8), RADAR(0.0D, 96.0D, 80, 2);

        final double near, far;
        final int reload, most;

        Kind(double near, double far, int reload, int most) {
            this.near = near;
            this.far = far;
            this.reload = reload;
            this.most = most;
        }
    }

    static final double NEAR = 12.0D, FAR = 64.0D, LINKED = 48.0D, FARTHER = 1.5D;
    private static final String TAG = "rallyguard:catapult";

    static final class Machine {
        final Kind kind;
        final UUID owner;
        final String dimension;
        final BlockPos pos;
        float yaw;
        String told = "";
        long toldAt;
        final List<Entity> parts = new ArrayList<>();
        Entity arm, stone;
        long ready, swung;
        @Nullable
        Vec3 aim;
        long aimUntil;

        Machine(Kind kind, UUID owner, String dimension, BlockPos pos, float yaw) {
            this.kind = kind;
            this.owner = owner;
            this.dimension = dimension;
            this.pos = pos;
            this.yaw = yaw;
        }

        Vec3 at() {
            return Vec3.atBottomCenterOf(pos);
        }
    }

    private static final class Shot {
        ServerLevel level;
        UUID owner, by;
        Entity seen;
        Vec3 at, speed;
        boolean fire;
        double power = 1.0D;
        int age;
    }

    private static final List<Shot> SHOTS = new ArrayList<>();
    static int hits, bolts, seen;

    // ==== Building it ====

    static int build(ServerPlayer p, Guard g) {
        return build(p, g, Kind.CATAPULT);
    }

    /** On top of a tower the ballista goes where one stands: there is no room four blocks ahead. */
    static int build(ServerPlayer p, Guard g, Kind kind) {
        ServerLevel level = p.serverLevel();
        BlockPos at = null;
        for (int ahead : kind == Kind.CATAPULT ? new int[]{4} : new int[]{2, 1, 3, 0}) { // a tower's roof is small
            BlockPos mid = p.blockPosition().relative(p.getDirection(), ahead), q = Kit.ground(level, mid.getX(), mid.getZ());
            if (at == null && q != null && Math.abs(q.getY() - p.getBlockY()) <= (kind == Kind.CATAPULT ? 3 : 1) && level.getBlockState(q.below()).isFaceSturdy(level, q.below(), net.minecraft.core.Direction.UP)) at = q;
        }
        BlockPos spot = at;
        if (at == null) return Kit.fail(p, "craft.no_room");
        Book b = Book.get(level);
        if (b.all.stream().filter(m -> m.kind == kind && m.owner.equals(p.getUUID())).count() >= kind.most) return Kit.fail(p, "cat.many." + kind.name().toLowerCase(java.util.Locale.ROOT), kind.most);
        if (b.all.stream().anyMatch(m -> m.dimension.equals(Kit.dimension(level)) && m.pos.closerThan(spot, m.kind == Kind.CATAPULT || kind == Kind.CATAPULT ? 4.0D : 2.5D))) return Kit.fail(p, "craft.no_room");
        Component missing = switch (kind) {
            case CATAPULT -> Crafts.pay(p, g, Crafts.planks(32), Crafts.iron(6), Crafts.wool(2));
            case BALLISTA -> Crafts.pay(p, g, Crafts.planks(16), Crafts.iron(8), Crafts.wool(1));
            case RADAR -> Crafts.pay(p, g, Crafts.planks(12), Crafts.iron(16), Crafts.wool(2));
        };
        if (missing != null) return Kit.fail(p, "craft.missing", missing, 10);
        float yaw = p.getYRot();
        Crafts.start(g, p.getUUID(), kind == Kind.CATAPULT ? at.relative(p.getDirection().getOpposite(), 2) : p.blockPosition(), List.of(), 1, 120, () -> {
            add(level, kind, p.getUUID(), spot, yaw);
            Kit.ok(p, "cat.done." + kind.name().toLowerCase(java.util.Locale.ROOT));
        });
        return Kit.ok(p, "cat.start." + kind.name().toLowerCase(java.util.Locale.ROOT), g.getDisplayName());
    }

    static Machine add(ServerLevel level, Kind kind, UUID owner, BlockPos at, float yaw) {
        Machine m = new Machine(kind, owner, Kit.dimension(level), at, yaw);
        Book.get(level).all.add(m);
        Book.get(level).setDirty();
        return m;
    }

    @Nullable
    private static Machine nearest(ServerPlayer p, double reach) {
        return Book.get(p.serverLevel()).all.stream().filter(m -> m.owner.equals(p.getUUID()) && m.dimension.equals(Kit.dimension(p.serverLevel())) && m.at().distanceTo(p.position()) <= reach)
                .min(Comparator.comparingDouble(m -> m.at().distanceToSqr(p.position()))).orElse(null);
    }

    /** The block the commander looks at, for every catapult of theirs within 24 blocks, for twenty seconds. */
    static int fire(ServerPlayer p) {
        HitResult hit = p.pick(FAR * FARTHER + 24.0D, 1.0F, false);
        if (!(hit instanceof BlockHitResult) || hit.getType() != HitResult.Type.BLOCK) return Kit.fail(p, "cat.no_aim");
        int n = aimAll(p.serverLevel(), p.getUUID(), p.position(), 24.0D, hit.getLocation(), false);
        return n == 0 ? Kit.fail(p, "cat.none", (int) NEAR, (int) FAR) : Kit.ok(p, "cat.fire", n);
    }

    /** Every machine that reaches it aims there; {@code now}: and is loaded this moment. How many. */
    static int aimAll(ServerLevel level, UUID owner, Vec3 from, double within, Vec3 to, boolean now) {
        int n = 0;
        for (Machine m : Book.get(level).all) {
            if (m.kind == Kind.RADAR || !m.owner.equals(owner) || !m.dimension.equals(Kit.dimension(level)) || m.at().distanceTo(from) > within) continue;
            double d = Kit.flat(m.at(), to);
            if (d < m.kind.near || d > reach(level, m)) continue;
            m.aim = to;
            m.aimUntil = level.getGameTime() + 400;
            if (now && m.swung == 0) m.ready = 0;
            n++;
        }
        return n;
    }

    private static boolean linked(ServerLevel level, Machine m) {
        return Book.get(level).all.stream().anyMatch(r -> r.kind == Kind.RADAR && r.owner.equals(m.owner) && r.dimension.equals(m.dimension) && r.pos.closerThan(m.pos, LINKED));
    }

    private static double reach(ServerLevel level, Machine m) {
        return linked(level, m) ? m.kind.far * FARTHER : m.kind.far;
    }

    static int remove(ServerPlayer p) {
        Machine m = nearest(p, 8.0D);
        if (m == null) return Kit.fail(p, "cat.nobody");
        clear(m);
        Book.get(p.serverLevel()).all.remove(m);
        Book.get(p.serverLevel()).setDirty();
        Kit.give(p, new ItemStack(Items.OAK_PLANKS), 16);
        return Kit.ok(p, "cat.gone");
    }

    // ==== What is seen ====

    private static void show(ServerLevel level, Machine m) {
        clear(m);
        Vec3 at = m.at();
        BlockState beam = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), dark = Blocks.DARK_OAK_PLANKS.defaultBlockState(), iron = Blocks.IRON_BLOCK.defaultBlockState();
        BlockState lengthwise = beam.setValue(BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.Z), crosswise = beam.setValue(BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.X);
        BlockState wheel = Blocks.DARK_OAK_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.X);
        // z is ahead, where it throws
        if (m.kind == Kind.BALLISTA) {
            for (float[] f : new float[][]{{-0.55F, -0.5F}, {0.37F, -0.5F}, {-0.09F, 0.45F}}) part(level, m, at, beam, 0.18F, 0.95F, 0.18F, f[0], 0.0F, f[1]);
            part(level, m, at, crosswise, 1.1F, 0.16F, 1.1F, -0.55F, 0.85F, -0.5F);
            part(level, m, at, iron, 0.3F, 0.25F, 0.3F, -0.15F, 1.0F, -0.15F);
            part(level, m, at, lengthwise, 0.3F, 0.22F, 2.3F, -0.15F, 1.2F, -1.0F); // the stock
            part(level, m, at, dark, 0.16F, 0.1F, 2.2F, -0.08F, 1.42F, -0.9F);
            for (int side = -1; side <= 1; side += 2) { // the bow, in three pieces each arm, leaning back
                part(level, m, at, crosswise, 0.55F, 0.16F, 0.16F, side > 0 ? 0.12F : -0.67F, 1.28F, 1.02F);
                part(level, m, at, crosswise, 0.5F, 0.14F, 0.14F, side > 0 ? 0.6F : -1.1F, 1.29F, 0.88F);
                part(level, m, at, Blocks.IRON_BLOCK.defaultBlockState(), 0.12F, 0.2F, 0.12F, side > 0 ? 1.05F : -1.17F, 1.26F, 0.8F);
                part(level, m, at, Blocks.WHITE_WOOL.defaultBlockState(), 1.1F, 0.03F, 0.03F, side > 0 ? 0.02F : -1.12F, 1.35F, 0.78F);
            }
            part(level, m, at, dark, 0.9F, 0.7F, 0.08F, -1.05F, 1.05F, 1.2F); // two boards to stand behind
            part(level, m, at, dark, 0.9F, 0.7F, 0.08F, 0.15F, 1.05F, 1.2F);
            m.stone = part(level, m, at, Blocks.STRIPPED_BIRCH_LOG.defaultBlockState().setValue(BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.Z), 0.1F, 0.1F, 1.9F, -0.05F, 1.5F, -0.6F);
            turn(m);
            return;
        }
        if (m.kind == Kind.RADAR) {
            part(level, m, at, Blocks.POLISHED_ANDESITE.defaultBlockState(), 1.2F, 0.3F, 1.2F, -0.6F, 0.0F, -0.6F);
            part(level, m, at, iron, 0.7F, 0.25F, 0.7F, -0.35F, 0.3F, -0.35F);
            part(level, m, at, beam, 0.22F, 2.1F, 0.22F, -0.11F, 0.5F, -0.11F);
            part(level, m, at, Blocks.CUT_COPPER.defaultBlockState(), 0.4F, 0.3F, 0.4F, -0.2F, 2.5F, -0.2F);
            part(level, m, at, Blocks.CUT_COPPER.defaultBlockState(), 1.0F, 0.9F, 0.1F, -0.5F, 2.35F, 0.3F); // the dish: a middle and two leaning wings
            part(level, m, at, Blocks.CUT_COPPER.defaultBlockState(), 0.45F, 0.7F, 0.1F, -0.92F, 2.45F, 0.42F);
            part(level, m, at, Blocks.CUT_COPPER.defaultBlockState(), 0.45F, 0.7F, 0.1F, 0.47F, 2.45F, 0.42F);
            part(level, m, at, Blocks.CUT_COPPER.defaultBlockState(), 0.8F, 0.2F, 0.1F, -0.4F, 3.2F, 0.4F);
            part(level, m, at, iron, 0.08F, 0.08F, 0.7F, -0.04F, 2.7F, 0.35F);
            part(level, m, at, Blocks.REDSTONE_BLOCK.defaultBlockState(), 0.18F, 0.18F, 0.18F, -0.09F, 2.65F, 1.0F);
            part(level, m, at, Blocks.LIGHTNING_ROD.defaultBlockState(), 0.8F, 0.8F, 0.8F, -0.4F, 2.8F, -0.4F);
            turn(m);
            return;
        }
        for (float x : new float[]{-0.95F, 0.7F}) {
            part(level, m, at, lengthwise, 0.25F, 0.25F, 3.4F, x, 0.45F, -1.8F);
            part(level, m, at, beam, 0.22F, 1.75F, 0.22F, x, 0.6F, 0.35F);
            part(level, m, at, lengthwise, 0.14F, 0.14F, 1.5F, x + 0.05F, 1.25F, -0.7F);
        }
        for (float z : new float[]{-1.75F, 1.3F}) {
            part(level, m, at, crosswise, 1.9F, 0.2F, 0.2F, -0.95F, 0.48F, z);
            for (float x : new float[]{-1.18F, 1.0F}) { // three boxes make a round enough wheel
                part(level, m, at, wheel, 0.16F, 0.46F, 0.94F, x, 0.24F, z - 0.37F);
                part(level, m, at, wheel, 0.16F, 0.94F, 0.46F, x + 0.005F, 0.0F, z - 0.13F);
                part(level, m, at, wheel, 0.16F, 0.72F, 0.72F, x + 0.01F, 0.11F, z - 0.26F);
                part(level, m, at, Blocks.IRON_BLOCK.defaultBlockState(), 0.24F, 0.16F, 0.16F, x - 0.04F, 0.39F, z + 0.02F);
            }
        }
        part(level, m, at, crosswise, 1.9F, 0.24F, 0.24F, -0.95F, 2.2F, 0.34F); // what the arm hits
        part(level, m, at, Blocks.WHITE_WOOL.defaultBlockState(), 0.8F, 0.3F, 0.14F, -0.4F, 2.17F, 0.24F);
        part(level, m, at, crosswise, 1.7F, 0.16F, 0.16F, -0.85F, 0.72F, 0.1F);
        part(level, m, at, iron, 0.4F, 0.12F, 0.5F, -0.2F, 0.7F, -0.2F);
        m.arm = part(level, m, at.add(0.0D, 0.8D, 0.0D), lengthwise, 0.2F, 0.2F, 2.3F, -0.1F, -0.1F, -2.2F);
        m.stone = part(level, m, at.add(0.0D, 0.8D, 0.0D), Blocks.COBBLESTONE.defaultBlockState(), 0.55F, 0.55F, 0.55F, -0.28F, 0.1F, -2.3F);
        pose(m.arm, 0.0F, 0);
        pose(m.stone, 0.0F, 0);
        turn(m);
    }

    private static Entity part(ServerLevel level, Machine m, Vec3 at, BlockState s, float sx, float sy, float sz, float x, float y, float z) {
        Entity e = Relics.block(level, at, s, sx, sy, sz, x, y, z);
        if (e == null) return null;
        e.getPersistentData().putBoolean(TAG, true);
        e.getPersistentData().putFloat("tx", x);
        e.getPersistentData().putFloat("ty", y);
        e.getPersistentData().putFloat("tz", z);
        m.parts.add(e);
        return e;
    }

    /** Turns the arm (or the stone on it) around its axle, {@code degrees} up from lying back, in {@code ticks}. */
    private static void pose(@Nullable Entity e, float degrees, int ticks) {
        if (e == null) return;
        CompoundTag t = e.saveWithoutId(new CompoundTag());
        CompoundTag shape = t.getCompound("transformation");
        double a = Math.toRadians(-degrees); // around x, from behind over the top
        float x = e.getPersistentData().getFloat("tx"), y = e.getPersistentData().getFloat("ty"), z = e.getPersistentData().getFloat("tz");
        double c = Math.cos(-a), s = Math.sin(-a);
        shape.put("translation", floats(x, (float) (y * c - z * s), (float) (y * s + z * c)));
        shape.put("left_rotation", floats((float) Math.sin(-a / 2.0D), 0, 0, (float) Math.cos(-a / 2.0D)));
        t.put("transformation", shape);
        t.putInt("interpolation_duration", ticks);
        t.putInt("start_interpolation", 0);
        CompoundTag keep = e.getPersistentData().copy();
        e.load(t);
        e.getPersistentData().merge(keep);
    }

    /** The next stone in the cup, or an empty one. */
    private static void load(Machine m, boolean full) {
        if (m.stone == null || m.stone.isRemoved()) return;
        float[] size = m.kind == Kind.BALLISTA ? new float[]{0.1F, 0.1F, 1.9F} : new float[]{0.55F, 0.55F, 0.55F};
        CompoundTag t = m.stone.saveWithoutId(new CompoundTag()), keep = m.stone.getPersistentData().copy();
        t.getCompound("transformation").put("scale", full ? floats(size) : floats(0.0F, 0.0F, 0.0F));
        t.putInt("interpolation_duration", 0);
        m.stone.load(t);
        m.stone.getPersistentData().merge(keep);
    }

    private static ListTag floats(float... f) {
        ListTag l = new ListTag();
        for (float x : f) l.add(FloatTag.valueOf(x));
        return l;
    }

    private static void turn(Machine m) {
        for (Entity e : m.parts) e.setYRot(m.yaw);
    }

    private static void clear(Machine m) {
        m.parts.forEach(Entity::discard);
        m.parts.clear();
        m.arm = m.stone = null;
    }

    // ==== Working it ====

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        for (Shot s : SHOTS.isEmpty() ? List.<Shot>of() : List.copyOf(SHOTS)) fly(s);
        if (event.getServer().getTickCount() % 10 != 2) return;
        Book b = Book.get(event.getServer().overworld());
        for (Machine m : b.all.isEmpty() ? List.<Machine>of() : List.copyOf(b.all)) {
            ServerLevel level = Kit.level(event.getServer(), m.dimension);
            if (level == null) continue;
            if (!level.isPositionEntityTicking(m.pos)) {
                if (!m.parts.isEmpty()) clear(m);
                continue;
            }
            if (m.parts.isEmpty() || m.parts.getFirst().isRemoved()) show(level, m);
            work(level, m);
        }
    }

    /** A ballista's bolt: straight, a little drop, through the first it meets and a bit into the next. */
    private static void bolt(ServerLevel level, Machine m, @Nullable Guard crew, Vec3 to, int rank) {
        Vec3 from = m.at().add(0.0D, 1.55D, 0.0D), way = to.subtract(from);
        m.yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
        turn(m);
        from = from.add(way.normalize().scale(Math.min(over(level, m), way.length() * 0.5D)));
        var arrow = new net.minecraft.world.entity.projectile.Arrow(level, from.x, from.y, from.z, new ItemStack(Items.ARROW), null);
        arrow.setOwner(crew);
        arrow.getPersistentData().putUUID("rallyguard:bolt", m.owner);
        arrow.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;
        double d = way.horizontalDistance();
        arrow.shoot(way.x, way.y + d * d * 0.0028D, way.z, 3.2F, crew == null ? 2.5F : Math.max(0.4F, 1.6F - rank * 0.25F));
        arrow.setBaseDamage(3.4D + rank * 0.35D);
        ((net.hfstack.rallyguard.mixin.ArrowPierce) arrow).rallyguard$pierce((byte) 2);
        level.addFreshEntity(arrow);
        bolts++;
        load(m, false);
        Kit.later(level.getServer(), 30, () -> load(m, true));
        level.playSound(null, m.pos, SoundEvents.CROSSBOW_SHOOT, SoundSource.BLOCKS, 2.0F, 0.5F);
        level.sendParticles(ParticleTypes.CRIT, from.x, from.y, from.z, 8, 0.1D, 0.1D, 0.1D, 0.2D);
    }

    /** No bolt or stone of ours hurts our own. */
    @SubscribeEvent
    public void onHurt(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        Entity e = event.getSource().getDirectEntity();
        if (e != null && e.getPersistentData().hasUUID("rallyguard:bolt") && event.getEntity().level() instanceof ServerLevel level && Sides.friend(level, e.getPersistentData().getUUID("rallyguard:bolt"), event.getEntity())) event.setCanceled(true);
    }

    /** Whom a radar tells about: people and beasts of war, and monsters that are after somebody of ours. */
    private static void sweep(ServerLevel level, Machine m, long now) {
        m.yaw = (m.yaw + 12.0F) % 360.0F;
        turn(m);
        if (now < m.ready) return;
        m.ready = now + m.kind.reload;
        List<LivingEntity> found = level.getEntitiesOfClass(LivingEntity.class, new AABB(m.pos).inflate(m.kind.far, 40.0D, m.kind.far), e -> Sides.foe(level, m.owner, e) && !e.isInvisible() && Kit.flat(e.position(), m.at()) <= m.kind.far
                && (e instanceof Guard || e instanceof net.minecraft.world.entity.player.Player || net.hfstack.rallyguard.faction.WarBeasts.owner(e) != null || e instanceof net.minecraft.world.entity.raid.Raider
                || e instanceof net.minecraft.world.entity.Mob x && x.getTarget() != null && Sides.friend(level, m.owner, x.getTarget())));
        if (found.isEmpty()) {
            m.told = "";
            return;
        }
        seen += found.size();
        for (LivingEntity e : found) e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.GLOWING, m.kind.reload + 10, 0, false, false));
        LivingEntity near = found.stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(m.at()))).orElseThrow();
        String side = side(near.position().subtract(m.at()));
        String key = side + found.size() / 3;
        if (key.equals(m.told) || now - m.toldAt < 200) return;
        m.told = key;
        m.toldAt = now;
        level.playSound(null, m.pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 3.0F, 1.6F);
        Kit.tell(level.getServer(), m.owner, Kit.text("cat.radar", found.size(), Kit.text("side." + side), Math.round(Kit.flat(near.position(), m.at()))).withStyle(net.minecraft.ChatFormatting.RED));
    }

    private static String side(Vec3 v) {
        String[] names = {"s", "sw", "w", "nw", "n", "ne", "e", "se"};
        return names[Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(-v.x, v.z)) / 45.0D), 8)];
    }

    private static void work(ServerLevel level, Machine m) {
        long now = level.getGameTime();
        if (m.kind == Kind.RADAR) {
            sweep(level, m, now);
            return;
        }
        if (m.swung > 0 && now - m.swung >= 30) { // wound back
            m.swung = 0;
            pose(m.arm, 0.0F, 40);
            Kit.later(level.getServer(), 45, () -> load(m, true));
        }
        if (now < m.ready) return;
        Guard crew = level.getEntitiesOfClass(Guard.class, new AABB(m.pos).inflate(4.0D), g -> g.isAlive() && (Engineers.is(g) || Gunner.is(g)) && GuardOwnership.isOwnedBy(g, m.owner) && !Crafts.working(g.getUUID())).stream()
                .min(Comparator.comparingDouble(g -> (Gunner.is(g) ? 0.0D : 100.0D) + g.distanceToSqr(m.at()))).orElse(null);
        boolean gunner = crew != null && Gunner.is(crew);
        int rank = gunner ? net.hfstack.rallyguard.veterancy.Veterancy.rank(crew) : 0;
        if (m.kind == Kind.BALLISTA) {
            boolean alone = crew == null;
            if (alone && !linked(level, m)) return;
            Vec3 eye = m.at().add(0.0D, 1.6D, 0.0D);
            double far = reach(level, m);
            Vec3 at = m.aim != null && now < m.aimUntil ? m.aim : null;
            if (at == null) {
                LivingEntity foe = level.getEntitiesOfClass(LivingEntity.class, new AABB(m.pos).inflate(far, 32.0D, far), e -> Sides.foe(level, m.owner, e) && Kit.flat(e.position(), m.at()) <= far && Kit.flat(e.position(), m.at()) >= m.kind.near && clear(level, eye, e.getBoundingBox().getCenter(), over(level, m)))
                        .stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(m.at()))).orElse(null);
                if (foe != null) at = foe.getBoundingBox().getCenter().add(foe.getDeltaMovement().multiply(1, 0, 1).scale(foe.position().distanceTo(m.at()) / 3.2D));
            }
            if (at == null) return;
            Vec3 line = at;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(eye, line).inflate(0.8D), e -> e != crew && Sides.friend(level, m.owner, e))) if (e.getBoundingBox().inflate(0.4D).clip(eye.add(line.subtract(eye).normalize().scale(1.5D)), line).isPresent()) return;
            if (feed(level, m, s -> s.is(net.minecraft.tags.ItemTags.ARROWS)).isEmpty()) {
                m.ready = now + 100;
                if (now - m.toldAt > 1200) Kit.tell(level.getServer(), m.owner, Kit.text("cat.no_arrows"));
                if (now - m.toldAt > 1200) m.toldAt = now;
                return;
            }
            if (crew != null) {
                GuardModes.postKeepingWard(crew, crew.blockPosition());
                crew.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                if (gunner) net.hfstack.rallyguard.veterancy.VeterancyEvents.award(level, crew, 1.0D, net.hfstack.rallyguard.contract.VeterancyRegistry.Path.HISTORY);
            }
            m.ready = now + (alone ? 120 : gunner ? m.kind.reload - 5 * rank - 10 : m.kind.reload);
            bolt(level, m, crew, line, rank);
            return;
        }
        if (crew == null) return;
        double far = reach(level, m);
        Vec3 to = m.aim != null && now < m.aimUntil ? m.aim : null;
        if (to == null) {
            LivingEntity foe = level.getEntitiesOfClass(LivingEntity.class, new AABB(m.pos).inflate(far, 24.0D, far), e -> Sides.foe(level, m.owner, e) && e.onGround() && Kit.flat(e.position(), m.at()) >= NEAR && Kit.flat(e.position(), m.at()) <= far
                    && (e.hasLineOfSight(crew) || e instanceof Guard)).stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(m.at()))).orElse(null);
            if (foe != null) to = foe.position().add(foe.getDeltaMovement().multiply(1, 0, 1).scale(foe.distanceToSqr(m.at()) > 900.0D ? 30.0D : 20.0D));
        }
        if (to == null) return;
        Vec3 goal = to;
        if (!level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(goal, 9, 9, 9), e -> Sides.friend(level, m.owner, e)).isEmpty()) return; // never on our own
        ItemStack load = load(level, m);
        if (load.isEmpty()) {
            m.ready = now + 100;
            Kit.tell(level.getServer(), m.owner, Kit.text("cat.empty"));
            return;
        }
        m.yaw = (float) Math.toDegrees(Math.atan2(-(goal.x - m.at().x), goal.z - m.at().z));
        turn(m);
        boolean fire = load.is(Items.TNT);
        GuardModes.postKeepingWard(crew, crew.blockPosition());
        crew.getLookControl().setLookAt(m.at().add(0, 1, 0));
        crew.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        m.ready = now + m.kind.reload - (gunner ? 30 + rank * 8 : 0);
        if (gunner) net.hfstack.rallyguard.veterancy.VeterancyEvents.award(level, crew, 2.0D, net.hfstack.rallyguard.contract.VeterancyRegistry.Path.HISTORY);
        m.swung = now;
        Kit.later(level.getServer(), 12, () -> loose(level, m, crew.getUUID(), goal, fire));
        level.playSound(null, m.pos, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 1.0F, 0.6F);
    }

    /** On a roof the bolt starts past the battlements: they have embrasures made for it, even if one doesn't see them. */
    private static double over(ServerLevel level, Machine m) {
        return level.canSeeSky(m.pos.above(2)) ? 4.7D : 1.4D;
    }

    private static boolean clear(ServerLevel level, Vec3 a, Vec3 b, double from) {
        return level.clip(new net.minecraft.world.level.ClipContext(a.add(b.subtract(a).normalize().scale(Math.min(from, a.distanceTo(b) * 0.5D))), b, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())).getType() == HitResult.Type.MISS;
    }

    /** One of what it shoots, from a chest or barrel within five blocks (or six below: the tower's store). */
    private static ItemStack feed(ServerLevel level, Machine m, java.util.function.Predicate<ItemStack> what) {
        for (BlockPos q : BlockPos.betweenClosed(m.pos.offset(-4, -7, -4), m.pos.offset(4, 2, 4))) {
            if (!(level.getBlockEntity(q) instanceof Container c)) continue;
            for (int i = 0; i < c.getContainerSize(); i++) if (what.test(c.getItem(i))) {
                ItemStack s = c.removeItem(i, 1);
                c.setChanged();
                return s;
            }
        }
        ServerPlayer p = Kit.player(level.getServer(), m.owner);
        return p != null && p.hasInfiniteMaterials() ? new ItemStack(Items.ARROW) : ItemStack.EMPTY;
    }

    /** A gunner's own shot, with no machine at hand. */
    static void lob(ServerLevel level, UUID owner, Guard by, Vec3 goal) {
        Shot s = new Shot();
        s.level = level;
        s.owner = owner;
        s.by = by.getUUID();
        s.fire = true;
        s.at = by.getEyePosition().add(0.0D, 0.6D, 0.0D);
        s.power = 0.45D;
        s.speed = aim(s.at, goal);
        s.seen = Relics.block(level, s.at, Blocks.TNT.defaultBlockState(), 0.35F, 0.35F, 0.35F, -0.17F, -0.17F, -0.17F);
        SHOTS.add(s);
        level.playSound(null, by.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.5F, 0.6F);
    }

    /** Takes a stone, or TNT first, from a chest or barrel within five blocks. An operator in creative needs none (their machines are free). */
    private static ItemStack load(ServerLevel level, Machine m) {
        ServerPlayer p = Kit.player(level.getServer(), m.owner);
        Container from = null;
        int slot = -1;
        for (BlockPos q : BlockPos.betweenClosed(m.pos.offset(-5, -2, -5), m.pos.offset(5, 3, 5))) {
            if (!(level.getBlockEntity(q) instanceof Container c)) continue;
            for (int i = 0; i < c.getContainerSize(); i++) {
                ItemStack s = c.getItem(i);
                boolean tnt = s.is(Items.TNT);
                if (!tnt && !s.is(Tags.Items.COBBLESTONES) && !s.is(Tags.Items.STONES)) continue;
                if (from == null || tnt) {
                    from = c;
                    slot = i;
                }
                if (tnt) break;
            }
        }
        if (from != null) {
            ItemStack s = from.removeItem(slot, 1);
            from.setChanged();
            return s;
        }
        return p != null && p.hasInfiniteMaterials() ? new ItemStack(Items.COBBLESTONE) : ItemStack.EMPTY;
    }

    private static void loose(ServerLevel level, Machine m, UUID by, Vec3 goal, boolean fire) {
        if (m.parts.isEmpty()) return;
        pose(m.arm, 95.0F, 3);
        Shot s = new Shot();
        s.level = level;
        s.owner = m.owner;
        s.by = by;
        s.fire = fire;
        s.at = m.at().add(0.0D, 3.2D, 0.0D);
        s.speed = aim(s.at, goal);
        s.seen = Relics.block(level, s.at, (fire ? Blocks.TNT : Blocks.COBBLESTONE).defaultBlockState(), 0.7F, 0.7F, 0.7F, -0.35F, -0.35F, -0.35F);
        SHOTS.add(s);
        load(m, false);
        level.playSound(null, m.pos, SoundEvents.TRIDENT_THROW.value(), SoundSource.BLOCKS, 2.0F, 0.5F);
        level.playSound(null, m.pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 2.0F, 0.6F);
    }

    static final double GRAVITY = 0.05D;

    /** The speed that gets there on a high arc. */
    static Vec3 aim(Vec3 from, Vec3 to) {
        double d = Kit.flat(from, to);
        double ticks = 26.0D + d * 0.55D;
        return new Vec3((to.x - from.x) / ticks, (to.y - from.y) / ticks + GRAVITY * (ticks + 1.0D) / 2.0D, (to.z - from.z) / ticks);
    }

    private static void fly(Shot s) {
        Vec3 next = s.at.add(s.speed);
        s.speed = s.speed.add(0.0D, -GRAVITY, 0.0D);
        s.age++;
        var hit = s.level.clip(new net.minecraft.world.level.ClipContext(s.at, next, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
        boolean gone = s.age > 300 || !s.level.isLoaded(BlockPos.containing(next));
        if (hit.getType() == HitResult.Type.MISS && !gone) {
            s.at = next;
            if (s.seen != null) {
                s.seen.setPos(next);
                s.seen.setYRot(s.age * 20.0F);
            }
            if (s.fire) s.level.sendParticles(ParticleTypes.FLAME, next.x, next.y, next.z, 3, 0.2D, 0.2D, 0.2D, 0.01D);
            else if (s.age % 3 == 0) s.level.sendParticles(ParticleTypes.SMOKE, next.x, next.y, next.z, 1, 0.1D, 0.1D, 0.1D, 0.0D);
            return;
        }
        SHOTS.remove(s);
        if (s.seen != null) s.seen.discard();
        if (!gone) land(s, hit.getLocation());
    }

    private static void land(Shot s, Vec3 at) {
        double r = (s.fire ? 4.5D : 3.2D) * (s.power < 1.0D ? 0.7D : 1.0D), most = (s.fire ? 20.0D : 15.0D) * s.power;
        Entity by = s.level.getEntity(s.by);
        var how = by instanceof LivingEntity l ? s.level.damageSources().mobAttack(l) : s.level.damageSources().generic();
        for (LivingEntity e : s.level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, r * 2, r * 2, r * 2), x -> Sides.foe(s.level, s.owner, x))) {
            double d = e.position().distanceTo(at);
            if (d > r) continue;
            e.hurt(how, (float) (most * (1.0D - 0.6D * d / r)));
            e.knockback(1.2D, at.x - e.getX(), at.z - e.getZ());
            if (s.fire) e.igniteForSeconds(5.0F);
            hits++;
        }
        BlockState ground = s.level.getBlockState(BlockPos.containing(at.x, at.y - 0.3D, at.z));
        Block dust = ground.isAir() ? Blocks.COBBLESTONE : ground.getBlock();
        s.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, dust.defaultBlockState()), at.x, at.y + 0.3D, at.z, 90, 1.4D, 0.5D, 1.4D, 0.25D);
        s.level.sendParticles(s.fire ? ParticleTypes.EXPLOSION_EMITTER : ParticleTypes.EXPLOSION, at.x, at.y + 0.5D, at.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        s.level.playSound(null, BlockPos.containing(at), s.fire ? SoundEvents.GENERIC_EXPLODE.value() : SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.BLOCKS, 3.0F, 0.7F);
    }

    static boolean anyShot() {
        return !SHOTS.isEmpty();
    }

    /** One saved with the world by accident is not anybody's. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.loadedFromDisk() && event.getEntity().getPersistentData().contains(TAG)) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onStopping(ServerStoppingEvent event) {
        Book.get(event.getServer().overworld()).all.forEach(Catapults::clear);
        SHOTS.forEach(s -> {
            if (s.seen != null) s.seen.discard();
        });
        SHOTS.clear();
    }

    static final class Book extends SavedData {
        final List<Machine> all = new ArrayList<>();

        static Book get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Book::new, Book::load, null), "rallyguard_catapults");
        }

        static Book load(CompoundTag tag, HolderLookup.Provider registries) {
            Book b = new Book();
            for (Tag x : tag.getList("All", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                b.all.add(new Machine(Kind.values()[Math.clamp(t.getInt("Kind"), 0, Kind.values().length - 1)], t.getUUID("Owner"), t.getString("Dimension"), BlockPos.of(t.getLong("Pos")), t.getFloat("Yaw")));
            }
            return b;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag l = new ListTag();
            for (Machine m : all) {
                CompoundTag t = new CompoundTag();
                t.putInt("Kind", m.kind.ordinal());
                t.putUUID("Owner", m.owner);
                t.putString("Dimension", m.dimension);
                t.putLong("Pos", m.pos.asLong());
                t.putFloat("Yaw", m.yaw);
                l.add(t);
            }
            tag.put("All", l);
            return tag;
        }
    }
}
