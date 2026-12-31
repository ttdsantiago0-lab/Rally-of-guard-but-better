package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.combat.GuardPack;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.friends.GuardCrimes;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.*;

/**
 * 2026-12-30 (D-0022, simple version): missions for the selected guards. They go, do it, and come back by themselves.
 * <ul>
 *     <li>{@code explorar x z}: one guard leaves the loaded world, looks at one chunk and brings news: biome, structures,
 *     bands, other people's headquarters and markets.</li>
 *     <li>{@code quemar}: the block in sight; {@code saquear}: the container in sight, up to a backpack each;
 *     {@code secuestrar}: the villager in sight, who is carried home (MCA Crime books it on the owner);
 *     {@code rescatar}: the nearest captive ({@link Captives}).</li>
 * </ul>
 * A mission is given up when half the group has fallen or after {@value #LEG_TICKS} ticks on a leg. Protected land stays
 * protected: every block touched is asked for in the owner's name first, so claims and spawn protection say no.
 */
public final class Missions {
    enum Type {BURN, LOOT, KIDNAP, RESCUE, ASSASSIN}

    private static final int LEG_TICKS = 20 * 100, GROUP = 6;
    private static final double SIGHT = 64.0D, TRAVEL_SPEED = 4.0D;

    private static final class Mission {
        Type type;
        UUID owner;
        ServerLevel level;
        BlockPos target, home;
        @Nullable
        UUID victim;
        final List<UUID> group = new ArrayList<>();
        int sent, leg;
        boolean back, done;
        int taken;
        /** Assassins: who sent them from where, and whether the knife is already out. */
        BlockPos away;
        boolean struck;
        double near = 999.0D;
        long since;
        UUID foe;
    }

    private static final List<Mission> RUNNING = new ArrayList<>();

    // ==== Commands ====

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("batalla").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            if (!net.hfstack.rallyguard.force.PlannerService.inHqZone(p, p.blockPosition())) return Kit.fail(p, "battle_where");
            net.hfstack.rallyguard.force.PlannerService.open(p);
            return 1;
        }));
        event.getDispatcher().register(Commands.literal("mision")
                .then(Commands.literal("explorar").then(Commands.argument("x", IntegerArgumentType.integer(-29000000, 29000000))
                        .then(Commands.argument("z", IntegerArgumentType.integer(-29000000, 29000000)).executes(Missions::explore))))
                .then(Commands.literal("quemar").executes(c -> group(c, Type.BURN)))
                .then(Commands.literal("saquear").executes(c -> group(c, Type.LOOT)))
                .then(Commands.literal("secuestrar").executes(c -> group(c, Type.KIDNAP)))
                .then(Commands.literal("rescatar").executes(c -> group(c, Type.RESCUE)))
                .then(Commands.literal("asesinar").then(Commands.argument("jugador", net.minecraft.commands.arguments.EntityArgument.player()).executes(Missions::contract)))
                .then(Commands.literal("cancelar").executes(Missions::cancel)));
    }

    private static int group(CommandContext<CommandSourceStack> c, Type type) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        if (!RallyConfig.on(RallyConfig.MISSIONS)) return Kit.fail(p, "off");
        ServerLevel level = p.serverLevel();
        BlockPos target;
        UUID victim = null;
        if (type == Type.RESCUE) {
            AbstractVillager v = Captives.near(level, p.position(), SIGHT, p.getUUID());
            if (v == null) return Kit.fail(p, "mission.no_captive", (int) SIGHT);
            victim = v.getUUID();
            target = v.blockPosition();
        } else if (type == Type.KIDNAP) {
            Vec3 eye = p.getEyePosition(), far = eye.add(p.getViewVector(1.0F).scale(SIGHT));
            var hit = ProjectileUtil.getEntityHitResult(level, p, eye, far, p.getBoundingBox().inflate(SIGHT), e -> e instanceof AbstractVillager && e.isAlive() && !net.hfstack.rallyguard.compat.McaMobCompat.standIn(e));
            if (hit == null) return Kit.fail(p, "mission.no_villager");
            victim = hit.getEntity().getUUID();
            target = hit.getEntity().blockPosition();
        } else {
            HitResult hit = p.pick(SIGHT, 1.0F, false);
            if (!(hit instanceof BlockHitResult b) || hit.getType() != HitResult.Type.BLOCK) return Kit.fail(p, "mission.no_block");
            target = b.getBlockPos();
            if (type == Type.LOOT && !(level.getBlockEntity(target) instanceof Container)) return Kit.fail(p, "mission.no_chest");
            if (!mayTouch(p, target)) return Kit.fail(p, "protected");
            if (type == Type.BURN && !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return Kit.fail(p, "off");
        }
        List<Guard> g = Kit.chosen(p, 48.0D, GROUP);
        if (g.isEmpty()) return Kit.fail(p, "no_guards");
        send(level, p.getUUID(), type, target, victim, home(p), g);
        return Kit.ok(p, "mission.go." + type.name().toLowerCase(Locale.ROOT), g.size());
    }

    /** The nearest headquarters of the player within 160 blocks, else where the player stands. */
    private static BlockPos home(ServerPlayer p) {
        return HqRegistry.get(p.serverLevel()).ownedBy(p.getUUID()).stream().filter(h -> h.dimension.equals(Kit.dimension(p.serverLevel())) && h.pos.distSqr(p.blockPosition()) < 160 * 160)
                .min(Comparator.comparingDouble(h -> h.pos.distSqr(p.blockPosition()))).map(h -> h.pos).orElse(p.blockPosition());
    }

    static Mission send(ServerLevel level, UUID owner, Type type, BlockPos target, @Nullable UUID victim, BlockPos home, List<Guard> group) {
        Mission m = new Mission();
        m.type = type;
        m.owner = owner;
        m.level = level;
        m.target = target.immutable();
        m.victim = victim;
        m.home = home.immutable();
        for (Guard g : group) {
            CommandTargeting.disengage(g);
            Travel.setBusy(g, "mission");
            m.group.add(g.getUUID());
        }
        m.sent = group.size();
        RUNNING.add(m);
        return m;
    }

    private static int cancel(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        int n = 0;
        for (Mission m : List.copyOf(RUNNING)) {
            if (!m.owner.equals(p.getUUID())) continue;
            end(m, "mission.cancelled");
            n++;
        }
        return n == 0 ? Kit.fail(p, "mission.none") : n;
    }

    /** The owner's own right to touch that block, as any claim or protection mod sees it. */
    private static boolean mayTouch(ServerPlayer p, BlockPos pos) {
        ServerLevel level = p.serverLevel();
        if (!level.mayInteract(p, pos)) return false;
        var e = CommonHooks.onRightClickBlock(p, InteractionHand.MAIN_HAND, pos, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        return !e.isCanceled();
    }

    // ==== On foot ====

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 10 != 6) return;
        for (Mission m : List.copyOf(RUNNING)) step(m);
        if (server.getTickCount() % 20 == 6) {
            scouts(server);
            hits(server);
        }
    }

    static void step(Mission m) {
        m.leg += 10;
        List<Guard> alive = new ArrayList<>();
        for (UUID id : m.group) if (m.level.getEntity(id) instanceof Guard g && g.isAlive()) alive.add(g);
        ServerPlayer p = Kit.player(m.level.getServer(), m.owner);
        if (alive.isEmpty() || (alive.size() * 2 <= m.sent && m.sent > 1 && !m.back)) {
            if (alive.isEmpty()) {
                end(m, "mission.lost");
                return;
            }
            m.back = true; // half of them gone: home
            m.leg = 0;
        }
        if (m.type == Type.ASSASSIN && assassins(m, alive)) return;
        if (m.leg > LEG_TICKS) {
            end(m, "mission.late");
            return;
        }
        if (!m.back) {
            Entity victim = m.victim == null ? null : m.level.getEntity(m.victim);
            if (m.victim != null && (victim == null || !victim.isAlive())) {
                end(m, "mission.gone");
                return;
            }
            Vec3 to = victim != null ? victim.position() : Vec3.atCenterOf(m.target);
            Guard first = alive.stream().min(Comparator.comparingDouble(g -> g.distanceToSqr(to))).orElseThrow();
            if (first.position().distanceTo(to) < (victim == null ? 3.4D : m.type == Type.RESCUE ? 2.9D : 2.2D)) {
                boolean ok = switch (m.type) {
                    case BURN -> burn(m, p);
                    case LOOT -> loot(m, p, alive);
                    case KIDNAP -> kidnap(m, first, (LivingEntity) victim);
                    case RESCUE -> victim.startRiding(first, true);
                    case ASSASSIN -> false;
                };
                first.swing(InteractionHand.MAIN_HAND);
                m.done = ok;
                m.back = true;
                m.leg = 0;
                return;
            }
            march(m, alive, to);
            return;
        }
        Vec3 home = Vec3.atBottomCenterOf(m.home);
        if (alive.stream().allMatch(g -> Kit.flat(g.position(), home) < 5.0D)) {
            if (m.type == Type.LOOT) unload(m, alive);
            if (m.type == Type.RESCUE && m.done) {
                if (m.victim != null && m.level.getEntity(m.victim) instanceof LivingEntity v && v.isPassenger()) Captives.home(m.level, v, m.owner, m.home);
                else m.done = false; // lost on the way
            }
            end(m, m.done ? "mission.done." + m.type.name().toLowerCase(Locale.ROOT) : "mission.failed");
            return;
        }
        march(m, alive, home);
    }

    private static void march(Mission m, List<Guard> group, Vec3 to) {
        int i = 0;
        for (Guard g : group) {
            if (g.getTarget() != null && g.distanceToSqr(g.getTarget()) < 64.0D) continue; // it has to fight its way
            Vec3 spot = i == 0 ? to : to.add((i % 3 - 1) * 1.5D, 0.0D, (i / 3 + 1) * 1.2D);
            i++;
            BlockPos post = CommandTargeting.postOf(g);
            if (post == null || Vec3.atBottomCenterOf(post).distanceTo(spot) > 1.5D || g.getNavigation().isDone()) GuardModes.postAndMove(g, spot, 1.1D);
        }
    }

    private static boolean burn(Mission m, @Nullable ServerPlayer p) {
        if (p == null) return false;
        int lit = 0;
        for (BlockPos q : BlockPos.betweenClosed(m.target.offset(-1, 0, -1), m.target.offset(1, 2, 1))) {
            if (lit >= 6 || !m.level.getBlockState(q).isAir() || !BaseFireBlock.canBePlacedAt(m.level, q, Direction.UP)) continue;
            BlockSnapshot was = BlockSnapshot.create(m.level.dimension(), m.level, q);
            m.level.setBlockAndUpdate(q, BaseFireBlock.getState(m.level, q));
            if (EventHooks.onBlockPlace(p, was, Direction.UP)) {
                was.restore();
                continue;
            }
            lit++;
        }
        if (lit > 0) m.level.playSound(null, m.target, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        return lit > 0;
    }

    private static boolean loot(Mission m, @Nullable ServerPlayer p, List<Guard> group) {
        if (p == null || !mayTouch(p, m.target) || !(m.level.getBlockEntity(m.target) instanceof Container c)) return false;
        for (Guard g : group) {
            if (Kit.flat(g.position(), Vec3.atCenterOf(m.target)) > 8.0D) continue;
            SimpleContainer pack = GuardPack.of(m.level, g.getUUID());
            for (int i = 0; i < c.getContainerSize(); i++) {
                ItemStack s = c.getItem(i);
                if (s.isEmpty()) continue;
                int before = s.getCount();
                ItemStack left = pack.addItem(s.copy());
                if (left.getCount() == before) continue;
                m.taken += before - left.getCount();
                c.setItem(i, left);
            }
        }
        c.setChanged();
        return m.taken > 0;
    }

    /** Into the containers beside the home banner; what doesn't fit lies on the ground. */
    private static void unload(Mission m, List<Guard> group) {
        for (Guard g : group) {
            SimpleContainer pack = GuardPack.of(m.level, g.getUUID());
            for (int i = 0; i < pack.getContainerSize(); i++) {
                ItemStack s = pack.removeItemNoUpdate(i);
                for (BlockPos q : BlockPos.betweenClosed(m.home.offset(-5, -2, -5), m.home.offset(5, 3, 5))) {
                    if (s.isEmpty()) break;
                    if (m.level.getBlockEntity(q) instanceof Container c && !(c instanceof net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity)) s = put(c, s);
                }
                if (!s.isEmpty()) net.minecraft.world.Containers.dropItemStack(m.level, m.home.getX() + 0.5D, m.home.getY() + 1.0D, m.home.getZ() + 0.5D, s);
            }
            pack.setChanged();
        }
    }

    private static ItemStack put(Container c, ItemStack s) {
        for (int i = 0; i < c.getContainerSize() && !s.isEmpty(); i++) {
            ItemStack in = c.getItem(i);
            int cap = Math.min(s.getMaxStackSize(), c.getMaxStackSize());
            if (in.isEmpty() && c.canPlaceItem(i, s)) c.setItem(i, s.split(cap));
            else if (ItemStack.isSameItemSameComponents(in, s) && in.getCount() < cap) {
                int n = Math.min(cap - in.getCount(), s.getCount());
                in.grow(n);
                s.shrink(n);
            }
        }
        c.setChanged();
        return s;
    }

    private static boolean kidnap(Mission m, Guard g, LivingEntity victim) {
        victim.stopRiding();
        if (!victim.startRiding(g, true)) return false;
        Captives.hold(victim, m.owner);
        GuardCrimes.commit(g, victim, "kidnap");
        Chronicle.add(m.level, "kidnap", victim.getName().getString(), Chronicle.playerName(m.level.getServer(), m.owner));
        return true;
    }

    private static void end(Mission m, String how) {
        RUNNING.remove(m);
        for (UUID id : m.group) {
            if (!(m.level.getEntity(id) instanceof Guard g)) continue;
            if (m.type == Type.ASSASSIN) { // gone as they came
                g.removeAllEffects();
                CompoundTag tag = Travel.pack(g);
                if (tag != null) Travel.arrive(m.level, m.away, tag);
                continue;
            }
            g.ejectPassengers();
            Travel.setBusy(g, null);
            GuardModes.postHere(g);
        }
        Kit.tell(m.level.getServer(), m.owner, Kit.text(how, m.taken).withStyle(how.startsWith("mission.done") ? ChatFormatting.GOLD : ChatFormatting.GRAY));
    }

    @SubscribeEvent
    public void onStopping(ServerStoppingEvent event) {
        for (Mission m : List.copyOf(RUNNING)) end(m, "mission.cancelled");
        RUNNING.clear();
    }

    // ==== Assassins (2026-12-31, David: only while the other player is there) ====

    static final int KNIVES = 3, CONTRACT = 5;

    static final class Hit {
        UUID owner, foe;
        String dimension = "";
        BlockPos from = BlockPos.ZERO, to = BlockPos.ZERO;
        int ticks;
        final List<CompoundTag> guards = new ArrayList<>();
    }

    private static int contract(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException(), foe = net.minecraft.commands.arguments.EntityArgument.getPlayer(c, "jugador");
        if (!RallyConfig.on(RallyConfig.MISSIONS)) return Kit.fail(p, "off");
        ServerLevel level = p.serverLevel();
        if (foe == p || !net.hfstack.rallyguard.friends.WarRegistry.atWar(level, p.getUUID(), foe.getUUID())) return Kit.fail(p, "knife.no_war", foe.getDisplayName());
        HqRegistry.Hq seat = HqRegistry.get(level).ownedBy(foe.getUUID()).stream().filter(h -> h.dimension.equals(Kit.dimension(level))).min(Comparator.comparingDouble(h -> h.pos.distSqr(foe.blockPosition()))).orElse(null);
        if (seat == null) return Kit.fail(p, "knife.no_seat", foe.getDisplayName());
        List<Guard> g = Kit.chosen(p, 32.0D, KNIVES);
        if (g.isEmpty()) return Kit.fail(p, "no_guards");
        if (!p.hasInfiniteMaterials() && !Kit.pay(p, CONTRACT)) return Kit.fail(p, "prison.poor", CONTRACT);
        Hit h = hit(level, p.getUUID(), foe.getUUID(), g, seat.pos);
        return Kit.ok(p, "knife.go", h.guards.size(), Math.max(1, Math.round(h.ticks / 1200.0F)));
    }

    static Hit hit(ServerLevel level, UUID owner, UUID foe, List<Guard> group, BlockPos seat) {
        Hit h = new Hit();
        h.owner = owner;
        h.foe = foe;
        h.dimension = Kit.dimension(level);
        h.from = group.getFirst().blockPosition();
        h.to = seat;
        h.ticks = (int) (200 + Kit.flat(group.getFirst().position(), Vec3.atCenterOf(seat)) / TRAVEL_SPEED * 20.0D);
        for (Guard g : group) {
            Travel.setBusy(g, "mission");
            CompoundTag tag = Travel.pack(g);
            if (tag != null) h.guards.add(tag);
        }
        Book.get(level).hits.add(h);
        Book.get(level).setDirty();
        return h;
    }

    private static void hits(MinecraftServer server) {
        Book b = Book.get(server.overworld());
        for (Hit h : b.hits.isEmpty() ? List.<Hit>of() : List.copyOf(b.hits)) {
            h.ticks -= 20;
            b.setDirty();
            if (h.ticks > 0) continue;
            b.hits.remove(h);
            ServerLevel level = Kit.level(server, h.dimension);
            boolean there = server.getPlayerList().getPlayer(h.foe) != null || net.hfstack.rallyguard.friends.WarRegistry.TEST_ONLINE.contains(h.foe);
            if (level == null || !there || !level.isPositionEntityTicking(h.to) || !net.hfstack.rallyguard.friends.WarRegistry.atWar(level, h.owner, h.foe) || arrive(level, h) == null) {
                // nobody is touched while they are away: the knives come home
                for (CompoundTag t : h.guards) Travel.arrive(level == null ? server.overworld() : level, h.from, t);
                Kit.tell(server, h.owner, Kit.text("knife.nobody").withStyle(ChatFormatting.GRAY));
            }
        }
    }

    /** The best of their people round the headquarters; themselves only if they stand alone. */
    @Nullable
    private static LivingEntity mark(ServerLevel level, Hit h) {
        LivingEntity best = level.getEntitiesOfClass(Guard.class, new net.minecraft.world.phys.AABB(h.to).inflate(64.0D, 32.0D, 64.0D), g -> g.isAlive() && GuardOwnership.isOwnedBy(g, h.foe)).stream()
                .max(Comparator.comparingInt((Guard g) -> net.hfstack.rallyguard.veterancy.Veterancy.rank(g)).thenComparingDouble(Guard::getHealth)).orElse(null);
        ServerPlayer p = level.getServer().getPlayerList().getPlayer(h.foe);
        return best != null || p == null || p.serverLevel() != level || p.isCreative() || Kit.flat(p.position(), Vec3.atCenterOf(h.to)) > 64.0D ? best : p;
    }

    @Nullable
    private static Mission arrive(ServerLevel level, Hit h) {
        LivingEntity mark = mark(level, h);
        BlockPos at = null;
        for (int i = 0; i < 24 && at == null && mark != null; i++) {
            double a = level.random.nextDouble() * Math.PI * 2.0D, d = 38.0D - i * 0.5D;
            BlockPos q = BlockPos.containing(mark.getX() + Math.cos(a) * d, mark.getY(), mark.getZ() + Math.sin(a) * d);
            if (level.isPositionEntityTicking(q)) at = Kit.ground(level, q.getX(), q.getZ());
        }
        if (at == null) return null;
        List<Guard> men = new ArrayList<>();
        for (CompoundTag t : h.guards) {
            Guard g = Travel.unpack(level, t, Vec3.atBottomCenterOf(at).add(men.size() * 0.8D, 0.0D, 0.0D));
            if (g == null) {
                Travel.arrive(level, h.from, t);
                continue;
            }
            cloak(g, 60 * 20);
            men.add(g);
        }
        if (men.isEmpty()) return null;
        Mission m = send(level, h.owner, Type.ASSASSIN, mark.blockPosition(), mark.getUUID(), at, men);
        m.away = h.from;
        m.foe = h.foe;
        return m;
    }

    private static void cloak(Guard g, int ticks) {
        g.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.INVISIBILITY, ticks, 0, false, false));
        g.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, ticks, 0, false, false));
    }

    static int stabs;

    /** Creep up unseen, one blow in the back, and fight until it is done or it costs too much. False: the ordinary way home. */
    private static boolean assassins(Mission m, List<Guard> alive) {
        if (m.back) return false;
        LivingEntity mark = m.level.getEntity(m.victim) instanceof LivingEntity e && e.isAlive() ? e : null;
        if (mark == null) {
            m.done = m.struck;
            m.back = true;
            m.leg = 0;
            for (Guard g : alive) {
                CommandTargeting.disengage(g);
                cloak(g, 600);
            }
            if (m.done) {
                Kit.tell(m.level.getServer(), m.foe, Kit.text("knife.done_to").withStyle(ChatFormatting.DARK_RED));
                Chronicle.add(m.level, "assassin", Chronicle.playerName(m.level.getServer(), m.owner), Chronicle.playerName(m.level.getServer(), m.foe));
            }
            return true;
        }
        if (m.leg > 1500 || alive.stream().allMatch(g -> g.getHealth() < g.getMaxHealth() * 0.3F)) {
            m.back = true;
            m.leg = 0;
            for (Guard g : alive) {
                CommandTargeting.disengage(g);
                cloak(g, 400);
            }
            return true;
        }
        if (m.struck) {
            for (Guard g : alive) if (g.getTarget() != mark) CommandTargeting.issue(g, mark);
            return true;
        }
        Guard first = alive.stream().min(Comparator.comparingDouble(g -> g.distanceToSqr(mark))).orElseThrow();
        if (first.distanceTo(mark) < 2.4F + mark.getBbWidth() * 0.5F) {
            m.struck = true;
            stabs++;
            for (Guard g : alive) g.removeEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY);
            first.swing(InteractionHand.MAIN_HAND);
            mark.invulnerableTime = 0;
            mark.hurt(m.level.damageSources().mobAttack(first), 12.0F + 2.0F * net.hfstack.rallyguard.veterancy.Veterancy.rank(first));
            m.level.sendParticles(net.minecraft.core.particles.ParticleTypes.DAMAGE_INDICATOR, mark.getX(), mark.getY(0.7D), mark.getZ(), 12, 0.2D, 0.2D, 0.2D, 0.1D);
            m.level.playSound(null, mark.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.5F, 0.7F);
            Kit.tell(m.level.getServer(), m.foe, Kit.text("knife.alarm", mark.getDisplayName()).withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
            return true;
        }
        for (Guard g : alive) if (g.getTarget() != null) CommandTargeting.disengage(g); // nothing else matters
        double d = first.distanceTo(mark);
        long now = m.level.getGameTime();
        if (d < m.near - 2.0D || m.since == 0L) {
            m.near = Math.min(d, m.near);
            m.since = now;
        } else if (now - m.since > 160L) { // walls, water, a shut gate: they know how to get over one
            Vec3 to = mark.position().add(first.position().subtract(mark.position()).multiply(1.0D, 0.0D, 1.0D).normalize().scale(Math.max(4.0D, d * 0.45D)));
            for (int i = 0; i < 24; i++) {
                double r = i * 0.35D, a = i * 2.4D;
                BlockPos q = BlockPos.containing(to.x + Math.cos(a) * r, mark.getY() + 1.0D, to.z + Math.sin(a) * r);
                for (int y = 0; y < 5 && m.level.getBlockState(q.below()).getCollisionShape(m.level, q.below()).isEmpty(); y++) q = q.below();
                if (m.level.getBlockState(q.below()).getCollisionShape(m.level, q.below()).isEmpty() || !m.level.noCollision(first, first.getDimensions(first.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(q)))) continue;
                for (Guard g : alive) {
                    g.teleportTo(q.getX() + 0.5D, q.getY(), q.getZ() + 0.5D);
                    g.getNavigation().stop();
                }
                break;
            }
            m.near = 999.0D;
            m.since = now;
        }
        march(m, alive, mark.position());
        return true;
    }

    // ==== Scouts: out of the loaded world ====

    static final class Scout {
        UUID owner;
        String dimension = "", name = "";
        BlockPos from = BlockPos.ZERO, to = BlockPos.ZERO;
        int ticks;
        CompoundTag guard = new CompoundTag();
    }

    private static int explore(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        if (!RallyConfig.on(RallyConfig.MISSIONS)) return Kit.fail(p, "off");
        BlockPos to = new BlockPos(IntegerArgumentType.getInteger(c, "x"), 0, IntegerArgumentType.getInteger(c, "z"));
        double d = Kit.flat(p.position(), Vec3.atCenterOf(to));
        if (d > 5000.0D) return Kit.fail(p, "mission.far", 5000);
        List<Guard> g = Kit.chosen(p, 32.0D, 1);
        if (g.isEmpty()) return Kit.fail(p, "no_guards");
        Scout s = scout(p.serverLevel(), p.getUUID(), g.getFirst(), to);
        if (s == null) return Kit.fail(p, "no_guards");
        return Kit.ok(p, "mission.go.scout", s.name, Math.max(1, Math.round(s.ticks / 1200.0F)));
    }

    @Nullable
    static Scout scout(ServerLevel level, UUID owner, Guard g, BlockPos to) {
        Scout s = new Scout();
        s.owner = owner;
        s.name = g.getName().getString();
        s.dimension = Kit.dimension(level);
        s.from = g.blockPosition();
        s.to = to;
        s.ticks = (int) (200 + 2 * Kit.flat(g.position(), Vec3.atCenterOf(to)) / TRAVEL_SPEED * 20.0D);
        Travel.setBusy(g, "scout");
        CompoundTag tag = Travel.pack(g);
        if (tag == null) return null;
        s.guard = tag;
        Book.get(level).scouts.add(s);
        Book.get(level).setDirty();
        return s;
    }

    private static void scouts(MinecraftServer server) {
        Book b = Book.get(server.overworld());
        if (b.scouts.isEmpty()) return;
        b.setDirty();
        for (Scout s : List.copyOf(b.scouts)) {
            s.ticks -= 20;
            if (s.ticks > 0) continue;
            b.scouts.remove(s);
            ServerLevel level = Kit.level(server, s.dimension);
            if (level == null) level = server.overworld();
            Kit.tell(server, s.owner, report(level, s.owner, s.name, s.to));
            Travel.arrive(level, s.from, s.guard);
        }
    }

    /** What one look at one chunk tells. The chunk is generated if nobody has been there: one, once. */
    static Component report(ServerLevel level, UUID owner, String name, BlockPos to) {
        ChunkAccess chunk = level.getChunk(to.getX() >> 4, to.getZ() >> 4);
        int y = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, to.getX() & 15, to.getZ() & 15) + 1;
        BlockPos at = new BlockPos(to.getX(), y, to.getZ());
        Component biome = level.getBiome(at).unwrapKey().map(k -> (Component) Component.translatable("biome." + k.location().toLanguageKey())).orElse(Component.literal("?"));
        MutableComponent out = Kit.text("scout.title", name, to.getX(), to.getZ(), y, biome).withStyle(ChatFormatting.GOLD);
        var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Set<String> seen = new LinkedHashSet<>();
        chunk.getAllReferences().forEach((structure, refs) -> {
            var key = registry.getKey(structure);
            if (key != null && !refs.isEmpty()) seen.add(key.getPath().replace('_', ' '));
        });
        if (!seen.isEmpty()) out.append("\n").append(Kit.text("scout.structures", String.join(", ", seen)).withStyle(ChatFormatting.WHITE));
        Vec3 here = Vec3.atCenterOf(at);
        for (Bands.Band b : Bands.within(level, here, 200.0D)) {
            Bands.learn(level, b, owner);
            out.append("\n").append(Kit.text("scout.band", b.name, Kit.text("bands.kind." + b.kind.name().toLowerCase(Locale.ROOT)), b.placed ? b.members.size() : b.power,
                    b.pos.getX(), b.pos.getZ()).withStyle(ChatFormatting.RED));
        }
        for (HqRegistry.Hq h : HqRegistry.get(level).all()) {
            if (!h.owner.equals(owner) && h.dimension.equals(Kit.dimension(level)) && Kit.flat(here, Vec3.atCenterOf(h.pos)) < 128.0D) {
                out.append("\n").append(Kit.text("scout.hq", Chronicle.playerName(level.getServer(), h.owner), h.pos.getX(), h.pos.getZ()).withStyle(ChatFormatting.YELLOW));
            }
        }
        for (Markets.Market m : Markets.Book.get(level).all()) {
            if (m.dimension.equals(Kit.dimension(level)) && Kit.flat(here, m.at()) < 128.0D) out.append("\n").append(Kit.text("scout.market", m.name, m.pos.getX(), m.pos.getZ()).withStyle(ChatFormatting.YELLOW));
        }
        return out;
    }

    static final class Book extends SavedData {
        final List<Scout> scouts = new ArrayList<>();
        final List<Hit> hits = new ArrayList<>();

        static Book get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Book::new, Book::load, null), "rallyguard_scouts");
        }

        static Book load(CompoundTag tag, HolderLookup.Provider registries) {
            Book b = new Book();
            for (Tag x : tag.getList("Scouts", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                Scout s = new Scout();
                s.owner = t.getUUID("Owner");
                s.dimension = t.getString("Dimension");
                s.name = t.getString("Name");
                s.from = BlockPos.of(t.getLong("From"));
                s.to = BlockPos.of(t.getLong("To"));
                s.ticks = t.getInt("Ticks");
                s.guard = t.getCompound("Guard");
                b.scouts.add(s);
            }
            for (Tag x : tag.getList("Hits", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                Hit h = new Hit();
                h.owner = t.getUUID("Owner");
                h.foe = t.getUUID("Foe");
                h.dimension = t.getString("Dimension");
                h.from = BlockPos.of(t.getLong("From"));
                h.to = BlockPos.of(t.getLong("To"));
                h.ticks = t.getInt("Ticks");
                for (Tag g : t.getList("Guards", Tag.TAG_COMPOUND)) h.guards.add((CompoundTag) g);
                b.hits.add(h);
            }
            return b;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag l = new ListTag();
            for (Scout s : scouts) {
                CompoundTag t = new CompoundTag();
                t.putUUID("Owner", s.owner);
                t.putString("Dimension", s.dimension);
                t.putString("Name", s.name);
                t.putLong("From", s.from.asLong());
                t.putLong("To", s.to.asLong());
                t.putInt("Ticks", s.ticks);
                t.put("Guard", s.guard);
                l.add(t);
            }
            ListTag k = new ListTag();
            for (Hit h : hits) {
                CompoundTag t = new CompoundTag();
                t.putUUID("Owner", h.owner);
                t.putUUID("Foe", h.foe);
                t.putString("Dimension", h.dimension);
                t.putLong("From", h.from.asLong());
                t.putLong("To", h.to.asLong());
                t.putInt("Ticks", h.ticks);
                ListTag gs = new ListTag();
                gs.addAll(h.guards);
                t.put("Guards", gs);
                k.add(t);
            }
            tag.put("Hits", k);
            tag.put("Scouts", l);
            return tag;
        }
    }
}
