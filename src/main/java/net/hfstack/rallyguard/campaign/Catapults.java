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
 */
public final class Catapults {
    static final double NEAR = 12.0D, FAR = 64.0D;
    static final int RELOAD = 140, MAX_EACH = 4;
    private static final String TAG = "rallyguard:catapult";

    static final class Machine {
        final UUID owner;
        final String dimension;
        final BlockPos pos;
        float yaw;
        final List<Entity> parts = new ArrayList<>();
        Entity arm, stone;
        long ready, swung;
        @Nullable
        Vec3 aim;
        long aimUntil;

        Machine(UUID owner, String dimension, BlockPos pos, float yaw) {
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
        int age;
    }

    private static final List<Shot> SHOTS = new ArrayList<>();
    static int hits;

    // ==== Building it ====

    static int build(ServerPlayer p, Guard g) {
        ServerLevel level = p.serverLevel();
        BlockPos mid = p.blockPosition().relative(p.getDirection(), 4), at = Kit.ground(level, mid.getX(), mid.getZ());
        if (at == null || Math.abs(at.getY() - p.getBlockY()) > 3) return Kit.fail(p, "craft.no_room");
        Book b = Book.get(level);
        if (b.all.stream().filter(m -> m.owner.equals(p.getUUID())).count() >= MAX_EACH) return Kit.fail(p, "cat.many", MAX_EACH);
        if (b.all.stream().anyMatch(m -> m.dimension.equals(Kit.dimension(level)) && m.pos.closerThan(at, 4.0D))) return Kit.fail(p, "craft.no_room");
        Component missing = Crafts.pay(p, g, Crafts.planks(32), Crafts.iron(6), Crafts.wool(2));
        if (missing != null) return Kit.fail(p, "craft.missing", missing, 10);
        float yaw = p.getYRot();
        Crafts.start(g, p.getUUID(), at.relative(p.getDirection().getOpposite(), 2), List.of(), 1, 120, () -> {
            add(level, p.getUUID(), at, yaw);
            Kit.ok(p, "cat.done");
        });
        return Kit.ok(p, "cat.start", g.getDisplayName());
    }

    static Machine add(ServerLevel level, UUID owner, BlockPos at, float yaw) {
        Machine m = new Machine(owner, Kit.dimension(level), at, yaw);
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
        HitResult hit = p.pick(FAR + 24.0D, 1.0F, false);
        if (!(hit instanceof BlockHitResult) || hit.getType() != HitResult.Type.BLOCK) return Kit.fail(p, "cat.no_aim");
        int n = 0;
        for (Machine m : Book.get(p.serverLevel()).all) {
            if (!m.owner.equals(p.getUUID()) || !m.dimension.equals(Kit.dimension(p.serverLevel())) || m.at().distanceTo(p.position()) > 24.0D) continue;
            double d = Kit.flat(m.at(), hit.getLocation());
            if (d < NEAR || d > FAR) continue;
            m.aim = hit.getLocation();
            m.aimUntil = p.serverLevel().getGameTime() + 400;
            n++;
        }
        return n == 0 ? Kit.fail(p, "cat.none", (int) NEAR, (int) FAR) : Kit.ok(p, "cat.fire", n);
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
        CompoundTag t = m.stone.saveWithoutId(new CompoundTag()), keep = m.stone.getPersistentData().copy();
        t.getCompound("transformation").put("scale", full ? floats(0.55F, 0.55F, 0.55F) : floats(0.0F, 0.0F, 0.0F));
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

    private static void work(ServerLevel level, Machine m) {
        long now = level.getGameTime();
        if (m.swung > 0 && now - m.swung >= 30) { // wound back
            m.swung = 0;
            pose(m.arm, 0.0F, 40);
            Kit.later(level.getServer(), 45, () -> load(m, true));
        }
        if (now < m.ready) return;
        Guard crew = level.getEntitiesOfClass(Guard.class, new AABB(m.pos).inflate(4.0D), g -> g.isAlive() && Engineers.is(g) && GuardOwnership.isOwnedBy(g, m.owner) && !Crafts.working(g.getUUID())).stream()
                .min(Comparator.comparingDouble(g -> g.distanceToSqr(m.at()))).orElse(null);
        if (crew == null) return;
        Vec3 to = m.aim != null && now < m.aimUntil ? m.aim : null;
        if (to == null) {
            LivingEntity foe = level.getEntitiesOfClass(LivingEntity.class, new AABB(m.pos).inflate(FAR, 24.0D, FAR), e -> Sides.foe(level, m.owner, e) && e.onGround() && Kit.flat(e.position(), m.at()) >= NEAR && Kit.flat(e.position(), m.at()) <= FAR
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
        m.ready = now + RELOAD;
        m.swung = now;
        Kit.later(level.getServer(), 12, () -> loose(level, m, crew.getUUID(), goal, fire));
        level.playSound(null, m.pos, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 1.0F, 0.6F);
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
        double r = s.fire ? 4.5D : 3.2D, most = s.fire ? 20.0D : 15.0D;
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
                b.all.add(new Machine(t.getUUID("Owner"), t.getString("Dimension"), BlockPos.of(t.getLong("Pos")), t.getFloat("Yaw")));
            }
            return b;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag l = new ListTag();
            for (Machine m : all) {
                CompoundTag t = new CompoundTag();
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
