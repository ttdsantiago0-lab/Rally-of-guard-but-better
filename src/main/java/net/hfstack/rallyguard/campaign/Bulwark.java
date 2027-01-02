package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.compat.Claims;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.power.Relics;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2027-01-01 (David: "que algún ingeniero sea capaz de manipular los escudos y Lucky TNT, y que pueda proteger a una ciudad, con
 * mucha veteranía, contra bombas demasiado grandes").
 * <ul>
 *     <li><b>{@code /ingeniero escudo}</b>: an engineer works the nearest shield of ShieldGrid, or puts one together from a chest at
 *     hand that has the parts. It feeds the generators with whatever burns in the chests around, and adds energy of its own
 *     making. From rank {@value #DOME} on, as long as the shield is up and somebody works it, its reach is a whole town: 32 blocks, 48,
 *     64. A bomb of somebody who isn't a friend - TNT, any of Lucky TNT's, a shell of Big Cannons - that comes into it is swallowed,
 *     and the shield pays according to its size. What it can't pay goes off.</li>
 *     <li><b>A lit bomb</b> close to an engineer of rank {@value #DEFUSES}: it runs to it and puts it out, and keeps the bomb.</li>
 *     <li><b>{@code /ingeniero bomba}</b>: takes a bomb from its hand or a chest at hand, puts it where the player looks, lights it and runs.</li>
 * </ul>
 * ShieldGrid by reflection (1.1.6); without it, only the last two.
 */
public final class Bulwark {
    static final int DOME = 3, DEFUSES = 2;
    private static final String AT = "rallyguard:bulwark", BOMB = "rallyguard:bomb";
    private static final Map<String, Integer> SIZES = Map.ofEntries(Map.entry("tnt", 25), Map.entry("tnt_x5", 50), Map.entry("tnt_x20", 80), Map.entry("big_tnt", 80), Map.entry("tnt_x100", 160), Map.entry("cubic_tnt", 120), Map.entry("giant_tnt", 220),
            Map.entry("colossal_tnt", 350), Map.entry("tnt_x500", 320), Map.entry("tnt_x2000", 600), Map.entry("tnt_x10000", 1200), Map.entry("nuclear_tnt", 450), Map.entry("nuclear_waste_tnt", 250), Map.entry("hydrogen_bomb", 800), Map.entry("tsar_bomba", 1200),
            Map.entry("chicxulub", 1500), Map.entry("black_hole_tnt", 700), Map.entry("supernova", 1200), Map.entry("doomsday", 1500), Map.entry("lucky_doomsday", 1500), Map.entry("extinction", 1500), Map.entry("heat_death", 1500), Map.entry("global_disaster", 1200),
            Map.entry("vredefort", 1500), Map.entry("continental_drift", 1200), Map.entry("air_strike", 300), Map.entry("cluster_bomb", 250), Map.entry("meteor_tnt", 200), Map.entry("meteor_storm", 500), Map.entry("chunk_tnt", 400));

    private static final String AIR_WAR = "create_the_air_wars";
    private static final Map<String, Integer> AIR = Map.ofEntries(Map.entry("fab_1500", 350), Map.entry("fab_3000", 600), Map.entry("sc_250", 150), Map.entry("m_24", 30), Map.entry("tomahawk", 300), Map.entry("kh101", 350), Map.entry("x25ml", 180), Map.entry("vihr", 90),
            Map.entry("c75", 150), Map.entry("c_25", 90), Map.entry("c_25a", 110), Map.entry("aim9x", 90), Map.entry("rim_7", 90), Map.entry("nine_k_119m", 90), Map.entry("cannon_shell", 20));

    private static boolean looked;
    private static Class<?> controller, generator;
    private static Method active, energy, most, damage, fuel, placed, sync;
    private static Field durability, holder;
    public static int swallowed, failed, defused, planted;

    private record Dome(ServerLevel level, BlockPos pos, UUID owner, int rank) {
        double radius() {
            return 32.0D + 16.0D * Math.min(2, rank - DOME);
        }

        boolean covers(Vec3 p, double more) {
            return p.distanceToSqr(Vec3.atCenterOf(pos)) <= (radius() + more) * (radius() + more);
        }
    }

    private static final Map<BlockPos, Dome> DOMES = new HashMap<>();

    static boolean installed() {
        if (!looked) {
            looked = true;
            if (ModList.get().isLoaded("shieldgrid")) try {
                String p = "com.munur35.modum.block.entity.";
                Class<?> c = Class.forName(p + "KalkanBlockEntity");
                generator = Class.forName(p + "ShieldGeneratorBlockEntity");
                active = c.getMethod("isShieldActive");
                energy = c.getMethod("getDurability");
                most = c.getMethod("getMaxDurability");
                damage = c.getMethod("applyDamage", int.class);
                placed = c.getMethod("onPlaced", BlockState.class, LivingEntity.class, ItemStack.class);
                durability = c.getDeclaredField("durability");
                durability.setAccessible(true);
                holder = c.getDeclaredField("ownerUuid");
                holder.setAccessible(true);
                sync = c.getDeclaredMethod("syncToClients");
                sync.setAccessible(true);
                fuel = generator.getMethod("isFuel", ItemStack.class);
                controller = c;
            } catch (ReflectiveOperationException | LinkageError e) {
                controller = null;
                org.slf4j.LoggerFactory.getLogger("rallyguard").warn("[rallyguard] ShieldGrid found but it changed: engineers can't work its shields ({})", e.toString());
            }
        }
        return controller != null;
    }

    /** {@code mixin/compat/ShieldGridMixin}: the shield's own side goes in and out, and so do the townspeople. */
    public static boolean passes(Entity e, Object shield) {
        if (!(e.level() instanceof ServerLevel level) || !installed()) return false;
        if (e instanceof net.minecraft.world.entity.npc.AbstractVillager) return true;
        boolean thrown = e instanceof TraceableEntity && !(e instanceof LivingEntity); // arrows, shells, the trebuchet's powder
        if (!thrown && !(e instanceof LivingEntity)) return false;
        UUID who = thrown ? thrower(e) : e instanceof net.minecraft.world.entity.player.Player p ? p.getUUID() : GuardOwnership.getOwner((LivingEntity) e);
        if (who == null && e instanceof net.minecraft.world.entity.OwnableEntity pet) who = pet.getOwnerUUID();
        if (who == null && !thrown) who = e.getPassengers().stream().map(x -> x instanceof net.minecraft.world.entity.player.Player p ? p.getUUID() : x instanceof LivingEntity r ? GuardOwnership.getOwner(r) : null).filter(java.util.Objects::nonNull).findFirst().orElse(null);
        if (who == null) return false;
        try {
            BlockEntity be = level.getBlockEntity((BlockPos) shield.getClass().getMethod("sourcePos").invoke(shield));
            UUID owner = controller.isInstance(be) ? (UUID) holder.get(be) : null;
            return owner != null && (owner.equals(who) || WarRegistry.allied(level, owner, who));
        } catch (ReflectiveOperationException | RuntimeException x) {
            return false;
        }
    }

    static boolean has(Guard g) {
        return g.getPersistentData().contains(AT) || g.getPersistentData().contains(BOMB);
    }

    static void clear(Guard g) {
        g.getPersistentData().remove(AT);
        g.getPersistentData().remove(BOMB);
    }

    // ==== The shield ====

    static int order(ServerPlayer p, Guard g) {
        if (!installed()) return Kit.fail(p, "bulwark.no_mod");
        ServerLevel level = p.serverLevel();
        BlockPos at = null;
        for (BlockPos q : BlockPos.betweenClosed(p.blockPosition().offset(-20, -10, -20), p.blockPosition().offset(20, 12, 20))) if (controller.isInstance(level.getBlockEntity(q)) && (at == null || q.distSqr(p.blockPosition()) < at.distSqr(p.blockPosition()))) at = q.immutable();
        if (at == null) at = assemble(level, p, g);
        if (at == null) return Kit.fail(p, "bulwark.none");
        station(g, at);
        int rank = Veterancy.rank(g);
        return rank >= DOME ? Kit.ok(p, "bulwark.dome", g.getDisplayName(), (int) new Dome(level, at, p.getUUID(), rank).radius()) : Kit.ok(p, "bulwark.works", g.getDisplayName(), DOME);
    }

    static void station(Guard g, BlockPos at) {
        g.getPersistentData().putLong(AT, at.asLong());
        CommandTargeting.disengage(g);
        GuardModes.postAndMove(g, Vec3.atBottomCenterOf(net.hfstack.rallyguard.order.GuardPosts.standableNear(g.level(), Vec3.atBottomCenterOf(at).add(1.5D, 0.0D, 0.0D))), 1.0D);
    }

    /** From the parts in a chest at hand: a controller, a module and a stabilizer, with a generator and the batteries there are. */
    @Nullable
    private static BlockPos assemble(ServerLevel level, ServerPlayer p, Guard g) {
        List<Container> chests = stores(level, g.blockPosition(), null);
        chests.addFirst(p.getInventory());
        List<String> cores = List.of("netherite_shield_grid", "diamond_shield_grid", "iron_shield_grid");
        ItemStack core = cores.stream().map(c -> find(chests, c)).filter(s -> !s.isEmpty()).findFirst().orElse(ItemStack.EMPTY), module = find(chests, "shield_projector"), steady = find(chests, "shield_stabilizer"), motor = find(chests, "shield_generator");
        if (core.isEmpty() || module.isEmpty() || steady.isEmpty() || motor.isEmpty()) return null;
        BlockPos base = null;
        for (int i = 2; i <= 6 && base == null; i++) for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos q = Kit.ground(level, g.getX() + d.getStepX() * i, g.getZ() + d.getStepZ() * i);
            if (q == null || Math.abs(q.getY() - g.getY()) > 2) continue;
            boolean room = true;
            for (BlockPos x : BlockPos.betweenClosed(q.offset(-1, 0, -1), q.offset(1, 1, 1))) room &= level.getBlockState(x).canBeReplaced() && Grand.allowed(level, p, x);
            if (room) {
                base = q;
                break;
            }
        }
        if (base == null) return null;
        put(level, base.east(), module);
        put(level, base.west(), steady);
        put(level, base.south(), motor);
        put(level, base, core);
        for (BlockPos q : List.of(base.north(), base.north().east(), base.north().west())) {
            ItemStack more = find(chests, "shield_battery");
            if (!more.isEmpty()) put(level, q, more);
        }
        ItemStack far = find(chests, "shield_range_extender");
        if (!far.isEmpty()) put(level, base.south().east(), far);
        try {
            BlockEntity be = level.getBlockEntity(base);
            if (controller.isInstance(be)) placed.invoke(be, level.getBlockState(base), p, ItemStack.EMPTY);
        } catch (ReflectiveOperationException e) {
            // without an owner it works all the same
        }
        level.playSound(null, base, SoundEvents.SMITHING_TABLE_USE, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.9F);
        return base;
    }

    private static ItemStack find(List<Container> chests, String id) {
        for (Container c : chests) for (int i = 0; i < c.getContainerSize(); i++) if (BuiltInRegistries.ITEM.getKey(c.getItem(i).getItem()).toString().equals("shieldgrid:" + id)) return c.getItem(i);
        return ItemStack.EMPTY;
    }

    private static void put(ServerLevel level, BlockPos p, ItemStack s) {
        if (s.getItem() instanceof BlockItem b) {
            level.setBlockAndUpdate(p, b.getBlock().defaultBlockState());
            s.shrink(1);
        }
    }

    private static List<Container> stores(ServerLevel level, BlockPos c, @Nullable Class<?> not) {
        List<Container> out = new ArrayList<>();
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-7, -4, -7), c.offset(7, 4, 7))) if (level.getBlockEntity(q) instanceof Container x && (not == null || !not.isInstance(x))) out.add(x);
        return out;
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !RallyConfig.on(RallyConfig.ENGINEERS)) return;
        if (!DOMES.isEmpty()) watch(level);
        long now = level.getGameTime();
        if (now % 5 != 2) return;
        List<Guard> all = List.copyOf(GuardStanceHandler.loaded(level.dimension()));
        if (now % 20 == 2) DOMES.values().removeIf(d -> d.level == level);
        for (Guard g : all) {
            if (!g.isAlive() || !Engineers.is(g)) continue;
            CompoundTag t = g.getPersistentData();
            if (now % 20 == 2 && t.contains(AT)) work(level, g, BlockPos.of(t.getLong(AT)));
            if (t.contains(BOMB)) plant(level, g);
            else if (Veterancy.rank(g) >= DEFUSES && !g.isPassenger()) defuse(level, g);
        }
    }

    private static void work(ServerLevel level, Guard g, BlockPos at) {
        UUID owner = GuardOwnership.getOwner(g);
        if (owner == null || g.isFollowing() || !installed()) {
            g.getPersistentData().remove(AT); // another order
            return;
        }
        if (!level.isPositionEntityTicking(at)) return;
        BlockEntity be = level.getBlockEntity(at);
        if (!controller.isInstance(be)) {
            g.getPersistentData().remove(AT);
            return;
        }
        double far = g.distanceToSqr(Vec3.atCenterOf(at));
        BlockPos post = CommandTargeting.postOf(g);
        if (far > 12.0D && g.getTarget() == null && post != null) g.getNavigation().moveTo(post.getX() + 0.5D, post.getY(), post.getZ() + 0.5D, 1.0D); // it isn't for strolling around
        if (far > 196.0D) return; // on the way
        int rank = Veterancy.rank(g);
        try {
            List<Container> chests = null;
            for (BlockPos q : BlockPos.betweenClosed(at.offset(-6, -4, -6), at.offset(6, 4, 6))) if (generator.isInstance(level.getBlockEntity(q)) && level.getBlockEntity(q) instanceof Container c && c.getItem(0).getCount() < 8) {
                if (chests == null) chests = stores(level, at, generator);
                feed(c, chests);
            }
            int has = (int) energy.invoke(be), max = (int) most.invoke(be);
            if (has > 0 && has < max) {
                durability.setInt(be, Math.min(max, has + 2 + rank * 3)); // and what it makes with its own hands
                if (level.getGameTime() % 100 < 20) sync.invoke(be);
            }
            if (has < max && level.getGameTime() % 40 < 20) {
                g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.getX() + 0.5D, at.getY() + 1.0D, at.getZ() + 0.5D, 6, 0.4D, 0.3D, 0.4D, 0.02D);
            }
            if (rank >= DOME && (boolean) active.invoke(be)) DOMES.put(at, new Dome(level, at, owner, rank));
        } catch (ReflectiveOperationException e) {
            controller = null;
        }
    }

    private static void feed(Container into, List<Container> from) throws ReflectiveOperationException {
        for (Container c : from) for (int i = 0; i < c.getContainerSize(); i++) {
            ItemStack s = c.getItem(i), there = into.getItem(0);
            if (s.isEmpty() || !(boolean) fuel.invoke(null, s) || !there.isEmpty() && !ItemStack.isSameItemSameComponents(s, there)) continue;
            int n = Math.min(s.getCount(), Math.min(16, s.getMaxStackSize() - there.getCount()));
            if (n <= 0) continue;
            into.setItem(0, s.copyWithCount(there.getCount() + n));
            s.shrink(n);
            c.setChanged();
            return;
        }
    }

    // ==== The dome ====

    private static boolean bomb(Entity e) {
        if (e instanceof PrimedTnt) return true;
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
        if (id.getNamespace().equals(AIR_WAR)) return !(e instanceof LivingEntity) && AIR.containsKey(id.getPath()); // bombs and missiles from aircraft
        return id.getNamespace().equals("luckytntmod") && !(e instanceof LivingEntity) && !(e instanceof ItemEntity) && (e instanceof TraceableEntity || e.getClass().getName().startsWith("luckytnt"))
                || id.getNamespace().equals("createbigcannons") && id.getPath().matches(".*(shell|shot|mortar|grapeshot|smoke).*");
    }

    private static int size(Entity e) {
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
        if (id.getNamespace().equals(AIR_WAR)) return AIR.getOrDefault(id.getPath(), 120);
        if (id.getNamespace().equals("createbigcannons")) return 70;
        if (id.getNamespace().equals("minecraft")) return 25;
        return SIZES.getOrDefault(id.getPath(), id.getPath().contains("dynamite") ? 40 : 150);
    }

    @Nullable
    private static UUID thrower(Entity e) {
        Entity by = e instanceof TraceableEntity t ? t.getOwner() : null;
        if (by == null) try {
            by = (Entity) e.getClass().getMethod("getOwner").invoke(e);
        } catch (ReflectiveOperationException | ClassCastException ignored) {
            // nobody signs it
        }
        return by instanceof net.minecraft.world.entity.player.Player p ? p.getUUID() : by instanceof LivingEntity l ? GuardOwnership.getOwner(l) : null;
    }

    private static boolean ours(ServerLevel level, UUID owner, Entity e) {
        UUID by = thrower(e);
        return by != null && (by.equals(owner) || WarRegistry.allied(level, owner, by));
    }

    private static void watch(ServerLevel level) {
        for (Dome d : List.copyOf(DOMES.values())) {
            if (d.level != level) continue;
            for (Entity e : level.getEntitiesOfClass(Entity.class, new AABB(d.pos).inflate(d.radius() + 10.0D), Bulwark::bomb))
                if (!e.isRemoved() && d.covers(e.position(), Math.min(10.0D, size(e) / 40.0D)) && !e.getPersistentData().getBoolean("rallyguard:too_big") && !ours(level, d.owner, e)) swallow(d, e);
        }
    }

    private static void swallow(Dome d, Entity e) {
        int cost = cost(d, size(e));
        if (pay(d, cost)) {
            Vec3 at = e.position();
            show(d, at);
            e.discard();
            swallowed++;
            if (cost >= 60) Kit.tell(d.level.getServer(), d.owner, Kit.text("bulwark.swallowed", e.getType().getDescription(), cost, left(d)).withStyle(ChatFormatting.AQUA));
        } else {
            e.getPersistentData().putBoolean("rallyguard:too_big", true);
            failed++;
            Kit.tell(d.level.getServer(), d.owner, Kit.text("bulwark.too_big", e.getType().getDescription(), cost, left(d)).withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
        }
    }

    private static int cost(Dome d, int size) {
        return Math.max(1, Math.round(size * (d.rank >= 5 ? 0.6F : d.rank == 4 ? 0.8F : 1.0F)));
    }

    private static int left(Dome d) {
        try {
            BlockEntity be = d.level.getBlockEntity(d.pos);
            return controller.isInstance(be) ? (int) energy.invoke(be) : 0;
        } catch (ReflectiveOperationException e) {
            return 0;
        }
    }

    private static boolean pay(Dome d, int cost) {
        int has = left(d);
        if (has <= cost) return false;
        try {
            BlockEntity be = d.level.getBlockEntity(d.pos);
            durability.setInt(be, has - cost);
            sync.invoke(be);
            return true;
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    /** The piece of the dome that stopped it lights up. */
    private static void show(Dome d, Vec3 at) {
        Vec3 c = Vec3.atCenterOf(d.pos), out = at.subtract(c).normalize();
        Vec3 a = out.cross(Math.abs(out.y) > 0.9D ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize(), b = out.cross(a);
        double r = at.distanceTo(c);
        for (int ring = 0; ring <= 4; ring++) for (int i = 0; i < 6 + ring * 7; i++) {
            double t = Math.PI * 2.0D * i / (6 + ring * 7), w = ring * 1.6D;
            Vec3 p = c.add(out.scale(r).add(a.scale(Math.cos(t) * w)).add(b.scale(Math.sin(t) * w)).normalize().scale(r));
            int wait = ring * 2;
            Kit.later(d.level.getServer(), 1 + wait, () -> d.level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.01D));
        }
        Relics.sound(d.level, at, SoundEvents.BEACON_DEACTIVATE, 1.6F);
        Relics.sound(d.level, at, SoundEvents.AMETHYST_BLOCK_RESONATE, 0.7F);
    }

    /** What goes off within the dome without having come in as a bomb: the ground is spared as far as the energy goes. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onDetonate(ExplosionEvent.Detonate event) {
        if (DOMES.isEmpty() || !(event.getLevel() instanceof ServerLevel level) || event.getAffectedBlocks().isEmpty()) return;
        if (absorbs(level, event.getExplosion(), event.getExplosion().center(), event.getExplosion().radius())) event.getAffectedBlocks().clear();
    }

    /** {@code mixin/compat/LuckyBlastMixin} too. */
    public static boolean absorbs(ServerLevel level, Explosion x, Vec3 at, float radius) {
        if (DOMES.isEmpty() || controller == null) return false;
        LivingEntity by = x.getIndirectSourceEntity();
        for (Dome d : DOMES.values()) {
            if (d.level != level || !d.covers(at, Math.min(24.0D, radius * 0.5D))) continue;
            UUID who = by == null ? null : by instanceof net.minecraft.world.entity.player.Player p ? p.getUUID() : GuardOwnership.getOwner(by);
            if (who != null && (who.equals(d.owner) || WarRegistry.allied(level, d.owner, who))) continue;
            if (!pay(d, cost(d, Math.max(10, Math.round(radius * 6.0F))))) return false;
            show(d, at);
            swallowed++;
            return true;
        }
        return false;
    }

    // ==== Putting them out, and putting them ====

    private static void defuse(ServerLevel level, Guard g) {
        UUID owner = GuardOwnership.getOwner(g);
        if (owner == null) return;
        PrimedTnt lit = level.getEntitiesOfClass(PrimedTnt.class, g.getBoundingBox().inflate(12.0D, 6.0D, 12.0D), e -> e.getFuse() > 8 && !ours(level, owner, e)).stream().min(Comparator.comparingDouble(g::distanceToSqr)).orElse(null);
        if (lit == null) return;
        if (g.distanceToSqr(lit) > 7.0D) {
            // Guard Villagers calls any way finished for a guard standing on its very post: the first step has to be given by hand
            if (!g.getNavigation().moveTo(lit, 1.5D) && g.getNavigation().getPath() != null) g.setDeltaMovement(lit.position().subtract(g.position()).multiply(1.0D, 0.0D, 1.0D).normalize().scale(0.45D).add(0.0D, g.getDeltaMovement().y, 0.0D));
            return;
        }
        Block b = BuiltInRegistries.BLOCK.get(BuiltInRegistries.ENTITY_TYPE.getKey(lit.getType()));
        level.addFreshEntity(new ItemEntity(level, lit.getX(), lit.getY() + 0.3D, lit.getZ(), new ItemStack(b == Blocks.AIR ? lit.getBlockState().getBlock() : b)));
        level.sendParticles(ParticleTypes.LARGE_SMOKE, lit.getX(), lit.getY() + 0.8D, lit.getZ(), 10, 0.2D, 0.2D, 0.2D, 0.02D);
        level.playSound(null, lit.blockPosition(), SoundEvents.FIRE_EXTINGUISH, net.minecraft.sounds.SoundSource.NEUTRAL, 1.0F, 1.0F);
        lit.discard();
        g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        defused++;
        Kit.tell(level.getServer(), owner, Kit.text("bulwark.defused", g.getDisplayName()).withStyle(ChatFormatting.GREEN));
        net.hfstack.rallyguard.veterancy.VeterancyEvents.award(level, g, 6.0D, net.hfstack.rallyguard.contract.VeterancyRegistry.Path.HISTORY);
    }

    private static boolean charge(ItemStack s) {
        return s.getItem() instanceof BlockItem b && b.getBlock() instanceof TntBlock;
    }

    static int demolish(ServerPlayer p, Guard g) {
        ServerLevel level = p.serverLevel();
        HitResult hit = p.pick(48.0D, 1.0F, false);
        if (!(hit instanceof BlockHitResult b) || hit.getType() != HitResult.Type.BLOCK) return Kit.fail(p, "mission.no_block");
        BlockPos at = b.getBlockPos().relative(b.getDirection());
        UUID whose = Claims.of(level, at);
        if (whose != null && Claims.foreign(level, at, p.getUUID()) && !WarRegistry.atWar(level, p.getUUID(), whose) || !level.mayInteract(p, at)) return Kit.fail(p, "protected");
        if (!charge(g.getOffhandItem())) {
            ItemStack found = ItemStack.EMPTY;
            List<Container> chests = stores(level, g.blockPosition(), null);
            chests.addFirst(p.getInventory());
            for (Container c : chests) for (int i = 0; i < c.getContainerSize() && found.isEmpty(); i++) if (charge(c.getItem(i))) found = c.removeItem(i, 1);
            if (found.isEmpty()) return Kit.fail(p, "bulwark.no_bomb");
            if (!g.getOffhandItem().isEmpty()) g.spawnAtLocation(g.getOffhandItem().copy());
            g.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, found);
        }
        g.getPersistentData().putLong(BOMB, at.asLong());
        g.getPersistentData().putLong("rallyguard:bombHome", g.blockPosition().asLong());
        g.getPersistentData().putLong("rallyguard:bombUntil", level.getGameTime() + 1200L);
        CommandTargeting.disengage(g);
        GuardModes.postAndMove(g, Vec3.atBottomCenterOf(at), 1.1D);
        return Kit.ok(p, "bulwark.goes", g.getDisplayName(), g.getOffhandItem().getHoverName());
    }

    private static void plant(ServerLevel level, Guard g) {
        CompoundTag t = g.getPersistentData();
        BlockPos at = BlockPos.of(t.getLong(BOMB)), home = BlockPos.of(t.getLong("rallyguard:bombHome"));
        if (!charge(g.getOffhandItem()) || g.isFollowing() || level.getGameTime() > t.getLong("rallyguard:bombUntil")) {
            t.remove(BOMB);
            return;
        }
        if (g.distanceToSqr(Vec3.atCenterOf(at)) > 12.0D) {
            if (g.getNavigation().isDone()) g.getNavigation().moveTo(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D, 1.1D);
            return;
        }
        t.remove(BOMB);
        if (!level.getBlockState(at).canBeReplaced()) return;
        BlockState s = ((BlockItem) g.getOffhandItem().getItem()).getBlock().defaultBlockState();
        int size = SIZES.getOrDefault(BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath(), 150);
        g.getOffhandItem().shrink(1);
        level.setBlockAndUpdate(at, s);
        s.onCaughtFire(level, at, null, g);
        level.removeBlock(at, false);
        g.swing(net.minecraft.world.InteractionHand.OFF_HAND);
        planted++;
        level.playSound(null, at, SoundEvents.FLINTANDSTEEL_USE, net.minecraft.sounds.SoundSource.NEUTRAL, 1.0F, 1.0F);
        Vec3 away = Vec3.atBottomCenterOf(home);
        double far = size >= 300 ? 64.0D : size >= 50 ? 44.0D : 28.0D;
        if (away.distanceTo(Vec3.atCenterOf(at)) < far) away = Vec3.atCenterOf(at).add(g.position().subtract(Vec3.atCenterOf(at)).add(away.subtract(Vec3.atCenterOf(at))).multiply(1, 0, 1).normalize().scale(far));
        g.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 240, 2, false, false));
        Vec3 c = Vec3.atCenterOf(at), best = null;
        double most = 0.0D;
        for (float turn : new float[]{0.0F, 0.7F, -0.7F, 1.4F, -1.4F}) for (double share : new double[]{1.0D, 0.6D}) { // wherever the legs take it farthest
            Vec3 to = c.add(away.subtract(c).multiply(1, 0, 1).yRot(turn).scale(share));
            BlockPos q = Kit.ground(level, to.x, to.z);
            var path = q == null ? null : g.getNavigation().createPath(q, 1);
            if (path == null || path.getEndNode() == null) continue;
            double d = Vec3.atBottomCenterOf(path.getEndNode().asBlockPos()).distanceTo(c);
            if (d <= most + 1.0D) continue;
            most = d;
            best = Vec3.atBottomCenterOf(path.getEndNode().asBlockPos());
        }
        GuardModes.postAndMove(g, best == null ? away : best, 1.5D);
    }

    static void testDome(ServerLevel level, BlockPos pos, UUID owner, int rank) {
        DOMES.put(pos, new Dome(level, pos, owner, rank));
    }

    static int testEnergy(ServerLevel level, BlockPos pos, int set) throws ReflectiveOperationException {
        BlockEntity be = level.getBlockEntity(pos);
        if (set >= 0) durability.setInt(be, set);
        return (int) energy.invoke(be);
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        DOMES.clear();
    }
}
