package net.hfstack.rallyguard.campaign;

import com.mojang.logging.LogUtils;
import net.hfstack.rallyguard.combat.GuardPack;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.*;

/**
 * 2026-12-31: an engineer posted at one of Create's machines. {@code /ingeniero manivela}: turns the nearest hand crank for
 * as long as it stays there. {@code /ingeniero canon}: crews the nearest Create Big Cannons mount - loads it from its
 * backpack and the containers around it, aims at the enemies it can see and fires; with Create Radars' automatic controllers on the mount it only keeps it loaded. {@code /ingeniero operar}: at a radar's
 * network controller, it picks the targets ({@link CreateRadars}). The machine does what the machine does;
 * the guard only works it. The duty is kept with the guard (it survives a restart) and ends with its next order.
 */
public final class Duties {
    private static final Logger LOG = LogUtils.getLogger();
    private static final String TAG = "rallyguard:duty";
    static final double REACH = 96.0D;
    /** Nobody fires a gun with friends this close to where it lands, or to its line. */
    private static final double SPLASH = 6.0D;

    private enum Kind {CRANK, CANNON, RADAR}

    private static final class Post {
        final Kind kind;
        final BlockPos machine, stand;
        LivingEntity target;
        float yaw, pitch;
        boolean aimed, firing;
        int wait, silent, off, looked;
        /** The mount aims by itself (Create Radars): only load it. */
        boolean loader;

        Post(Kind kind, BlockPos machine, BlockPos stand) {
            this.kind = kind;
            this.machine = machine;
            this.stand = stand;
        }
    }

    private static final Map<Guard, Post> ON = new HashMap<>();

    static boolean has(Guard g) {
        return g.getPersistentData().contains(TAG);
    }

    // ==== Orders ====

    static int order(ServerPlayer p, Guard g, boolean cannon) {
        String id = cannon ? "createbigcannons:cannon_mount" : "create:hand_crank";
        BlockPos machine = find(p.serverLevel(), p.blockPosition(), id);
        if (machine == null) return Kit.fail(p, cannon ? "duty.no_cannon" : "duty.no_crank");
        if (cannon && contraption(p.serverLevel(), machine) == null) return Kit.fail(p, "duty.not_assembled");
        assign(p.serverLevel(), g, machine, cannon);
        return Kit.ok(p, cannon ? "duty.cannon" : "duty.crank", g.getDisplayName());
    }

    /** At a Create Radars network: chooses whom its turrets go for. */
    static int operate(ServerPlayer p, Guard g) {
        if (!CreateRadars.installed()) return Kit.fail(p, "radar.no_mod");
        BlockPos at = find(p.serverLevel(), p.blockPosition(), "create_radar:network_filterer");
        if (at == null) return Kit.fail(p, "radar.no_network");
        CreateRadars.claim(p.serverLevel(), at, p.getUUID());
        assign(p.serverLevel(), g, at, Kind.RADAR);
        return Kit.ok(p, "radar.operating", g.getDisplayName());
    }

    /** A gunner with nothing to do goes to the nearest gun with nobody at it; an engineer who knows how, to the radar. */
    static boolean volunteer(ServerLevel level, Guard g, boolean radar) {
        BlockPos at = find(level, g.blockPosition(), radar ? "create_radar:network_filterer" : "createbigcannons:cannon_mount");
        if (at == null || !radar && contraption(level, at) == null || radar && !java.util.Objects.equals(CreateRadars.owner(level, at), GuardOwnership.getOwner(g))) return false;
        assign(level, g, at, radar ? Kind.RADAR : Kind.CANNON);
        return true;
    }

    @Nullable
    private static BlockPos find(ServerLevel level, BlockPos from, String id) {
        BlockPos best = null;
        for (BlockPos q : BlockPos.betweenClosed(from.offset(-10, -5, -10), from.offset(10, 6, 10))) {
            if (!BuiltInRegistries.BLOCK.getKey(level.getBlockState(q).getBlock()).toString().equals(id)) continue;
            boolean taken = ON.values().stream().anyMatch(x -> x.machine.equals(q));
            if (!taken && (best == null || q.distSqr(from) < best.distSqr(from))) best = q.immutable();
        }
        return best;
    }

    static void assign(ServerLevel level, Guard g, BlockPos machine, boolean cannon) {
        assign(level, g, machine, cannon ? Kind.CANNON : Kind.CRANK);
    }

    private static void assign(ServerLevel level, Guard g, BlockPos machine, Kind kind) {
        BlockPos stand = null;
        for (int r = 1; r <= 2 && stand == null; r++) {
            for (int dy = 1; dy >= -2 && stand == null; dy--) {
                double best = Double.MAX_VALUE;
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    BlockPos q = machine.relative(d, r).above(dy);
                    if (!level.getBlockState(q).getCollisionShape(level, q).isEmpty() || !level.getBlockState(q.above()).getCollisionShape(level, q.above()).isEmpty()
                            || !level.getBlockState(q.below()).isFaceSturdy(level, q.below(), Direction.UP) || q.distSqr(g.blockPosition()) >= best) continue;
                    best = q.distSqr(g.blockPosition());
                    stand = q;
                }
            }
        }
        if (stand == null) stand = g.blockPosition();
        CommandTargeting.disengage(g);
        BlockPos post = GuardModes.postAndMove(g, Vec3.atBottomCenterOf(stand), 1.1D);
        CompoundTag t = new CompoundTag();
        t.putBoolean("Cannon", kind == Kind.CANNON);
        t.putBoolean("Radar", kind == Kind.RADAR);
        t.putLong("Machine", machine.asLong());
        t.putLong("Post", (post == null ? stand : post).asLong());
        g.getPersistentData().put(TAG, t);
        ON.put(g, new Post(kind, machine, post == null ? stand : post));
    }

    static void clear(Guard g) {
        g.getPersistentData().remove(TAG);
        Post p = ON.remove(g);
        if (p != null && p.firing && g.level() instanceof ServerLevel level) trigger(level, p, false);
    }

    // ==== Work ====

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        int t = event.getServer().getTickCount();
        if (t % 40 == 3) for (ServerLevel l : event.getServer().getAllLevels()) for (Guard g : GuardStanceHandler.loaded(l.dimension())) resume(g);
        if (ON.isEmpty()) return;
        for (Guard g : List.copyOf(ON.keySet())) {
            Post p = ON.get(g);
            if (g.isRemoved() || !g.isAlive()) {
                ON.remove(g); // a guard that only unloaded still carries the tag and resumes
                if (p.firing && g.level() instanceof ServerLevel level) trigger(level, p, false);
                continue;
            }
            BlockPos post = CommandTargeting.postOf(g);
            // any later order ends it; but MCA Mob Compat drops the post for a moment and GuardModes puts it back within a second
            p.off = p.stand.equals(post) ? 0 : p.off + 1;
            if (p.off > (post == null && !g.isFollowing() ? 60 : 0)) {
                clear(g);
                continue;
            }
            try {
                if (p.kind == Kind.CRANK) crank(g, p, t);
                else if (p.kind == Kind.RADAR) radar((ServerLevel) g.level(), g, p, t);
                else gun((ServerLevel) g.level(), g, p, t);
            } catch (RuntimeException e) {
                LOG.warn("[rallyguard] a machine could not be worked", e);
                clear(g);
            }
        }
    }

    private static void resume(Guard g) {
        if (!has(g) || ON.containsKey(g) || !g.isAlive()) return;
        CompoundTag t = g.getPersistentData().getCompound(TAG);
        ON.put(g, new Post(t.getBoolean("Cannon") ? Kind.CANNON : t.getBoolean("Radar") ? Kind.RADAR : Kind.CRANK, BlockPos.of(t.getLong("Machine")), BlockPos.of(t.getLong("Post"))));
    }

    private static boolean there(Guard g, Post p) {
        return g.position().distanceToSqr(Vec3.atCenterOf(p.machine)) < 16.0D;
    }

    private static void radar(ServerLevel level, Guard g, Post p, int t) {
        if (t % 10 != 0 || !level.isLoaded(p.machine) || !there(g, p) || g.getTarget() != null && g.distanceToSqr(g.getTarget()) < 36.0D) return;
        if (g.getTarget() != null) CommandTargeting.disengage(g); // the turrets do the fighting
        g.getLookControl().setLookAt(Vec3.atCenterOf(p.machine));
        if (!CreateRadars.operate(level, g, p.machine)) clear(g);
    }

    private static void crank(Guard g, Post p, int t) {
        if (t % 5 != 0 || g.getTarget() != null || !there(g, p)) return;
        BlockEntity be = g.level().getBlockEntity(p.machine);
        if (be == null || !Reflect.is(be, "HandCrankBlockEntity")) {
            clear(g);
            return;
        }
        Reflect.call(be, "turn", false);
        g.getLookControl().setLookAt(Vec3.atCenterOf(p.machine));
        if (t % 10 == 0) g.swing(InteractionHand.MAIN_HAND);
    }

    // ==== The gun ====

    /** The mounted cannon's entity, or null while the mount hasn't put it together. */
    @Nullable
    private static Entity contraption(ServerLevel level, BlockPos mount) {
        BlockEntity be = level.getBlockEntity(mount);
        if (be == null || !Reflect.is(be, "CannonMountBlockEntity") || !(boolean) Reflect.call(be, "isRunning")) return null;
        return (Entity) Reflect.call(be, "getContraption");
    }

    private static void gun(ServerLevel level, Guard g, Post p, int t) {
        if (!level.isLoaded(p.machine)) return;
        BlockEntity mount = level.getBlockEntity(p.machine);
        if (mount == null) {
            clear(g);
            return;
        }
        Entity cannon = contraption(level, p.machine);
        if (cannon == null || !there(g, p) || g.getTarget() != null && g.distanceToSqr(g.getTarget()) < 36.0D) { // someone at arm's length first
            if (p.firing) trigger(level, p, false);
            return;
        }
        Object works = Reflect.call(cannon, "getContraption");
        boolean auto = Reflect.is(works, "MountedAutocannonContraption");
        if (!auto && !Reflect.is(works, "MountedBigCannonContraption")) return;
        if (g.getTarget() != null) CommandTargeting.disengage(g); // it fights with the gun, not on foot
        if (p.wait > 0) p.wait--;
        if (p.silent > 0) p.silent--;
        Vec3 pivot = (Vec3) Reflect.call(cannon, "toGlobalVector", Vec3.atCenterOf(BlockPos.ZERO), 0.0F);
        if (t % 10 == 0) {
            float[] shot = shot(works, auto);
            if (shot == null) { // empty: load it
                if (p.firing) trigger(level, p, false);
                if (p.wait <= 0) {
                    if (load(level, g, p, cannon, works, auto)) {
                        if (!auto) p.wait = Math.max(40, 120 - 20 * Veterancy.rank(g)); // ramming it home
                    } else if (p.silent <= 0) {
                        p.silent = 20 * 60;
                        Kit.tell(level.getServer(), GuardOwnership.getOwner(g), Kit.text(auto ? "duty.no_rounds" : "duty.no_powder", g.getDisplayName()).withStyle(net.minecraft.ChatFormatting.YELLOW));
                    }
                }
                shot = shot(works, auto);
            }
            if (p.looked-- <= 0) {
                p.looked = 10;
                p.loader = CreateRadars.selfAiming(level, p.machine);
            }
            p.target = shot == null || p.loader ? null : pick(level, g, p, pivot, auto ? 4.0D : 14.0D);
            p.aimed = p.target != null && aim(p, pivot, shot, (float) Reflect.call(cannon, "maximumDepression"), (float) Reflect.call(cannon, "maximumElevation"));
        }
        if (!p.aimed || p.target == null || !p.target.isAlive()) {
            if (p.firing) trigger(level, p, false);
            return;
        }
        float yaw = (float) Reflect.get(mount, "cannonYaw"), pitch = (float) Reflect.get(mount, "cannonPitch");
        float dy = Mth.wrapDegrees(p.yaw - yaw), dp = p.pitch - pitch, step = 2.0F + 0.5F * Veterancy.rank(g);
        Reflect.call(mount, "setYaw", yaw + Mth.clamp(dy, -step, step));
        Reflect.call(mount, "setPitch", pitch + Mth.clamp(dp, -step, step));
        boolean on = Math.abs(dy) <= 1.0F && Math.abs(dp) <= 0.6F;
        g.getLookControl().setLookAt(p.target);
        if (auto) {
            if (on != p.firing) trigger(level, p, on);
        } else if (on && p.wait <= 0) {
            Reflect.call(works, "fireShot", level, cannon);
            g.swing(InteractionHand.MAIN_HAND);
            p.wait = 20;
            fired++;
        }
    }

    /** Holds or releases the trigger of an autocannon (its redstone input, as a lever would). */
    private static void trigger(ServerLevel level, Post p, boolean on) {
        p.firing = on;
        Entity cannon = level.isLoaded(p.machine) ? contraption(level, p.machine) : null;
        if (cannon == null) return;
        Object works = Reflect.call(cannon, "getContraption");
        if (Reflect.is(works, "MountedAutocannonContraption")) Reflect.call(works, "onRedstoneUpdate", level, cannon, true, on ? 12 : 0, level.getBlockEntity(p.machine));
        if (on) fired++;
    }

    /** {muzzle speed, gravity, barrel length} of what is loaded, or null when the gun is empty. */
    @Nullable
    private static float[] shot(Object works, boolean auto) {
        Map<?, ?> parts = (Map<?, ?>) Reflect.get(works, "presentBlockEntities");
        BlockPos at = (BlockPos) Reflect.get(works, "startPos");
        Direction out = (Direction) Reflect.call(works, "initialOrientation");
        if (auto) {
            Object breech = parts.get(at);
            if (breech == null || !(boolean) Reflect.call(breech, "isInputFull") && ((Collection<?>) Reflect.call(breech, "getInputBuffer")).isEmpty() && magazine(breech).isEmpty()) return null;
            Object props = Reflect.call(Reflect.get(works, "cannonMaterial"), "properties");
            float speed = (float) Reflect.call(props, "baseSpeed"), more = (float) Reflect.call(props, "speedIncreasePerBarrel");
            int most = (int) Reflect.call(props, "maxSpeedIncreases"), n = 0;
            for (BlockPos q = at.relative(out); parts.get(q) != null; q = q.relative(out)) if (++n <= most) speed += more;
            return new float[]{speed, 0.025F, n};
        }
        float power = 0.0F;
        boolean ball = false;
        int n = 0;
        for (BlockPos q = at; parts.get(q) != null; q = q.relative(out), n++) {
            StructureTemplate.StructureBlockInfo in = (StructureTemplate.StructureBlockInfo) Reflect.call(Reflect.call(parts.get(q), "cannonBehavior"), "block");
            if (in.state().isAir()) continue;
            if (Reflect.is(in.state().getBlock(), "ProjectileBlock")) ball = true;
            else if (Reflect.is(in.state().getBlock(), "BigCannonPropellantBlock")) power += (float) Reflect.call(in.state().getBlock(), "getChargePower", in);
        }
        return ball && power > 0.0F ? new float[]{power, 0.05F, n} : null;
    }

    private static ItemStack magazine(Object breech) {
        try {
            return (ItemStack) Reflect.call(breech, "getMagazine");
        } catch (IllegalStateException e) {
            return ItemStack.EMPTY;
        }
    }

    private static List<Container> stores(ServerLevel level, Guard g, BlockPos c) {
        List<Container> out = new ArrayList<>();
        out.add(GuardPack.of(level, g.getUUID()));
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-6, -4, -6), c.offset(6, 4, 6))) if (level.getBlockEntity(q) instanceof Container x) out.add(x);
        return out;
    }

    private static boolean load(ServerLevel level, Guard g, Post p, Entity cannon, Object works, boolean auto) {
        List<Container> stores = stores(level, g, p.machine);
        if (auto) {
            for (Container c : stores) {
                for (int i = 0; i < c.getContainerSize(); i++) {
                    ItemStack s = c.getItem(i);
                    if (s.isEmpty() || !Reflect.is(s.getItem(), "AutocannonAmmoItem")) continue;
                    ItemStack rest = (ItemStack) Reflect.call(works, "insertItemIntoCannon", s.copy(), false);
                    if (rest.getCount() == s.getCount()) continue;
                    c.setItem(i, rest.copy());
                    c.setChanged();
                    return true;
                }
            }
            return false;
        }
        Map<?, ?> parts = (Map<?, ?>) Reflect.get(works, "presentBlockEntities");
        BlockPos at = (BlockPos) Reflect.get(works, "startPos");
        Direction out = (Direction) Reflect.call(works, "initialOrientation");
        int room = 0;
        for (BlockPos q = at; parts.get(q) != null; q = q.relative(out), room++) {
            if (!((StructureTemplate.StructureBlockInfo) Reflect.call(Reflect.call(parts.get(q), "cannonBehavior"), "block")).state().isAir()) return false; // the player left something in it
        }
        int safe = Math.min(2, Math.min(room - 1, (int) Reflect.call(works, "getMaxSafeCharges")));
        ItemStack ball = null;
        List<ItemStack> powder = new ArrayList<>();
        Container ballFrom = null;
        int ballSlot = -1;
        Map<Container, List<Integer>> powderFrom = new IdentityHashMap<>();
        for (Container c : stores) {
            for (int i = 0; i < c.getContainerSize(); i++) {
                ItemStack s = c.getItem(i);
                if (!(s.getItem() instanceof BlockItem b)) continue;
                if (ball == null && Reflect.is(b.getBlock(), "ProjectileBlock") && !Reflect.is(b.getBlock(), "DropMortarShellBlock")) {
                    ball = s.copyWithCount(1);
                    ballFrom = c;
                    ballSlot = i;
                } else if (Reflect.is(b.getBlock(), "PowderChargeBlock")) {
                    for (int k = 0; k < s.getCount() && powder.size() < safe; k++) {
                        powder.add(s.copyWithCount(1));
                        powderFrom.computeIfAbsent(c, x -> new ArrayList<>()).add(i);
                    }
                }
            }
        }
        if (ball == null || powder.isEmpty()) return false;
        ballFrom.removeItem(ballSlot, 1);
        ballFrom.setChanged();
        powderFrom.forEach((c, slots) -> {
            for (int i : slots) c.removeItem(i, 1);
            c.setChanged();
        });
        Set<BlockPos> changed = new HashSet<>();
        BlockPos q = at;
        powder.add(ball);
        for (ItemStack s : powder) {
            Object info = Reflect.call(((BlockItem) s.getItem()).getBlock(), "getHandloadingInfo", s, q, out, level.registryAccess());
            Reflect.call(Reflect.call(parts.get(q), "cannonBehavior"), "loadBlock", info);
            changed.add(q);
            q = q.relative(out);
        }
        Reflect.callStatic(Reflect.type("rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBlock"), "writeAndSyncMultipleBlockData", changed, cannon, works);
        level.playSound(null, p.machine, net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_NETHERITE.value(), net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.6F);
        g.swing(InteractionHand.MAIN_HAND);
        return true;
    }

    // ==== Aiming ====

    @Nullable
    private static LivingEntity pick(ServerLevel level, Guard g, Post p, Vec3 pivot, double nearest) {
        UUID mine = GuardOwnership.getOwner(g);
        List<LivingEntity> told = mine == null ? List.of() : CreateRadars.seen(level, mine, p.machine, 72.0D); // a radar of ours calls them out from further away
        List<LivingEntity> foes = level.getEntitiesOfClass(LivingEntity.class, new AABB(pivot, pivot).inflate(REACH, 32.0D, REACH),
                o -> o != g && o.isAlive() && enemy(level, g, o) && Kit.flat(o.position(), pivot) >= nearest && Kit.flat(o.position(), pivot) <= REACH);
        for (LivingEntity o : told) if (!foes.contains(o) && Kit.flat(o.position(), pivot) >= nearest && Kit.flat(o.position(), pivot) <= REACH * 1.6D) foes.add(o);
        foes.sort(Comparator.comparingDouble(o -> o == p.target ? 0.0D : o.distanceToSqr(pivot) * (told.contains(o) ? 0.5D : 1.0D)));
        int looked = 0;
        for (LivingEntity o : foes) {
            if (++looked > 12) break;
            Vec3 body = o.getBoundingBox().getCenter(), dir = body.subtract(pivot).normalize();
            if (level.clip(new ClipContext(pivot.add(dir.scale(3.0D)), body, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, g)).getType() != HitResult.Type.MISS) continue;
            if (friends(level, g, pivot, body)) continue;
            return o;
        }
        return null;
    }

    private static boolean enemy(ServerLevel level, Guard g, LivingEntity o) {
        UUID mine = GuardOwnership.getOwner(g);
        if (o instanceof Guard x) {
            UUID theirs = GuardOwnership.getOwner(x);
            return theirs != null && !theirs.equals(mine) && WarRegistry.atWar(level, mine, theirs);
        }
        return o instanceof Enemy && o.distanceToSqr(g) < 56.0D * 56.0D && !(o instanceof net.minecraft.world.entity.monster.EnderMan) && !(o instanceof net.minecraft.world.entity.monster.ZombifiedPiglin)
                && CommandTargeting.wouldAccept(g, o);
    }

    static boolean friends(ServerLevel level, Guard g, Vec3 from, Vec3 to) {
        Vec3 line = to.subtract(from);
        double length = line.lengthSqr();
        for (LivingEntity o : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(SPLASH), x -> x != g && x.isAlive() && !enemy(level, g, x))) {
            boolean ours = o instanceof Player q && !q.isSpectator() || o instanceof Guard || o instanceof net.minecraft.world.entity.npc.AbstractVillager
                    || o instanceof OwnableEntity pet && pet.getOwnerUUID() != null;
            if (!ours || net.hfstack.rallyguard.compat.McaMobCompat.standIn(o)) continue;
            Vec3 c = o.getBoundingBox().getCenter();
            if (c.distanceTo(to) < SPLASH) return true;
            double k = Mth.clamp(c.subtract(from).dot(line) / length, 0.0D, 1.0D);
            if (k > 0.03D && c.distanceTo(from.add(line.scale(k))) < 2.0D) return true;
        }
        return false;
    }

    private static boolean aim(Post p, Vec3 pivot, float[] shot, float down, float up) {
        Vec3 to = p.target.getBoundingBox().getCenter();
        Vec3 v = p.target.getDeltaMovement();
        double flight = Kit.flat(pivot, to) / Math.max(0.5D, shot[0]);
        if (p.target.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4D) to = to.add(v.x * flight, 0.0D, v.z * flight);
        p.yaw = (float) Math.toDegrees(Math.atan2(-(to.x - pivot.x), to.z - pivot.z));
        Float e = elevation(Kit.flat(pivot, to), to.y - pivot.y, shot[0], shot[1], shot[2], -down, up);
        if (e != null) p.pitch = e;
        return e != null;
    }

    /** The flattest elevation (degrees) that lands within a block of the target, with the mod's own flight: 1 % drag, then gravity. */
    @Nullable
    static Float elevation(double range, double rise, float speed, float gravity, float barrel, float low, float high) {
        Float best = null;
        double miss = 1.0D;
        for (float e = low; e <= high; e += 0.25F) {
            double off = Math.abs(height(range, e, speed, gravity, barrel) - rise);
            if (off < miss) {
                miss = off;
                best = e;
            } else if (best != null && off > miss + 0.5D) break; // the low arc is enough
        }
        return best;
    }

    private static double height(double range, float e, float speed, float gravity, float barrel) {
        double rad = Math.toRadians(e), x = Math.cos(rad) * barrel, y = Math.sin(rad) * barrel, vx = Math.cos(rad) * speed, vy = Math.sin(rad) * speed;
        for (int i = 0; i < 400; i++) {
            if (x + vx >= range) return y + vy * Math.max(0.0D, range - x) / Math.max(1.0E-6D, vx);
            x += vx;
            y += vy;
            vx *= 0.99D;
            vy = vy * 0.99D - gravity;
        }
        return -1000.0D;
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        ON.clear();
    }

    /** Development: shots since the server started. */
    static int fired;

    static String why(ServerLevel level, Guard g, LivingEntity o) {
        Vec3 from = Vec3.atCenterOf(ON.get(g).machine).add(0.0D, 2.0D, 0.0D), to = o.getBoundingBox().getCenter();
        StringBuilder near = new StringBuilder();
        for (LivingEntity x : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(SPLASH), x -> x != g && x.isAlive() && !enemy(level, g, x))) near.append(x).append(' ');
        return "alive=" + o.isAlive() + " enemy=" + enemy(level, g, o) + " range=" + Kit.flat(from, to) + " friends=" + friends(level, g, from, to) + " near=" + near
                + " clip=" + level.clip(new ClipContext(from.add(to.subtract(from).normalize().scale(3.0D)), to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, g)).getLocation();
    }

    static String state(Guard g) {
        Post p = ON.get(g);
        return p == null ? "none" : p.kind + " target=" + (p.target == null ? "-" : Math.round(p.target.distanceTo(g))) + " aimed=" + p.aimed + " wait=" + p.wait + " yaw=" + p.yaw + " pitch=" + p.pitch;
    }
}
