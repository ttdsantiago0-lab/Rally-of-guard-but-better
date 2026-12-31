package net.hfstack.rallyguard.friends;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.morale.Surrender;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.CommanderSelection;
import net.hfstack.rallyguard.order.KamikazeOrder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 2026-12-30 (friends' version): duels. {@code /duelo <player>} challenges, {@code /duelo aceptar} accepts,
 * {@code /duelo cancelar} withdraws (or stops the duel under way); no operator needed. Each player sends the selected
 * guard (nearest one within {@link #PLAYER_RANGE}), else their nearest guard within {@link #GUARD_RANGE}. After 3 s they
 * fight until a blow would kill: the loser stays at 1 health and the duel ends, so nobody dies. Nobody else can hurt or
 * target the two, and they can hurt nobody else. Both get back the health they came with. {@link #TIME_LIMIT} ticks:
 * whoever has more health (in %) wins; less than 5 points apart is a draw. In memory only: a restart forgets it.
 * <p>
 * Guard Villagers refuses a guard as a target unless {@code Factions.enemies}; {@link #opponents} lets that rule (and
 * the ones built on it) accept the rival even when the two owners are allies.
 */
public final class Duels {
    public static final double PLAYER_RANGE = 32.0D;
    public static final double GUARD_RANGE = 10.0D;
    public static final int COUNTDOWN = 60;
    public static final int TIME_LIMIT = 20 * 90;
    private static final long CHALLENGE_TICKS = 20L * 60L;
    private static final double AUDIENCE = 64.0D;
    /** After a duel the other side doesn't chase the duellists over it ({@code combat/HostileMemory} lasts 60 s). */
    private static final long GRACE_TICKS = 1200L;

    private record Challenge(UUID from, long until) {
    }

    private record Grace(UUID otherOwner, long until) {
    }

    private static final class Duel {
        final ResourceKey<Level> level;
        final UUID a, b, ownerA, ownerB;
        final float healthA, healthB;
        final long start;
        /** Ticks in a row the two could not target each other. */
        int stuck;
        @Nullable
        UUID loser;

        Duel(ResourceKey<Level> level, Guard a, Guard b, long start) {
            this.level = level;
            this.a = a.getUUID();
            this.b = b.getUUID();
            this.ownerA = GuardOwnership.getOwner(a);
            this.ownerB = GuardOwnership.getOwner(b);
            this.healthA = a.getHealth();
            this.healthB = b.getHealth();
            this.start = start;
        }
    }

    /** challenged player -> who challenged them. */
    private static final Map<UUID, Challenge> CHALLENGES = new HashMap<>();
    /** guard -> its duel (both guards point at the same one). */
    private static final Map<UUID, Duel> BY_GUARD = new HashMap<>();
    private static final Map<UUID, Grace> GRACE = new HashMap<>();

    public static boolean inDuel(Entity e) {
        return !BY_GUARD.isEmpty() && BY_GUARD.containsKey(e.getUUID()) || Arena.fighting(e); // the arena follows the same rules
    }

    /** True while {@code a} and {@code b} are fighting (or about to fight) each other in a duel. */
    public static boolean opponents(@Nullable Entity a, @Nullable Entity b) {
        if (Arena.opponents(a, b)) return true;
        if (a == null || b == null || a == b || BY_GUARD.isEmpty()) return false;
        Duel d = BY_GUARD.get(a.getUUID());
        return d != null && d == BY_GUARD.get(b.getUUID());
    }

    // ==== Commands ====

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("duelo")
                .then(Commands.literal("aceptar").executes(Duels::accept))
                .then(Commands.literal("cancelar").executes(Duels::cancel))
                .then(Commands.argument("jugador", EntityArgument.player()).executes(Duels::challenge)));
    }

    private static int challenge(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        ServerPlayer other = EntityArgument.getPlayer(c, "jugador");
        if (!RallyConfig.on(RallyConfig.DUELS)) return fail(me, "off");
        if (me == other) return fail(me, "self");
        if (!near(me, other)) return fail(me, "far", (int) PLAYER_RANGE);
        Guard mine = fighter(me);
        if (mine == null) return fail(me, "no_guard", (int) GUARD_RANGE);
        CHALLENGES.put(other.getUUID(), new Challenge(me.getUUID(), me.serverLevel().getGameTime() + CHALLENGE_TICKS));
        me.sendSystemMessage(text("sent", other.getDisplayName(), mine.getDisplayName()));
        other.sendSystemMessage(text("received", me.getDisplayName(), mine.getDisplayName()));
        return 1;
    }

    private static int accept(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        if (!RallyConfig.on(RallyConfig.DUELS)) return fail(me, "off");
        Challenge ch = CHALLENGES.get(me.getUUID());
        ServerPlayer other = ch == null ? null : me.server.getPlayerList().getPlayer(ch.from());
        long now = me.serverLevel().getGameTime();
        if (other == null || now > ch.until()) {
            CHALLENGES.remove(me.getUUID());
            return fail(me, "none");
        }
        if (!near(me, other)) return fail(me, "far", (int) PLAYER_RANGE);
        Guard mine = fighter(me), theirs = fighter(other);
        if (mine == null) return fail(me, "no_guard", (int) GUARD_RANGE);
        if (theirs == null) return fail(me, "no_rival", other.getDisplayName());
        if (mine.distanceToSqr(theirs) > PLAYER_RANGE * PLAYER_RANGE) return fail(me, "far", (int) PLAYER_RANGE);
        CHALLENGES.remove(me.getUUID());
        begin(theirs, mine, now);
        announce(me.serverLevel(), mine.position(), text("start", theirs.getDisplayName(), other.getDisplayName(),
                mine.getDisplayName(), me.getDisplayName()));
        return 1;
    }

    private static int cancel(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        UUID id = me.getUUID();
        boolean any = CHALLENGES.remove(id) != null;
        any |= CHALLENGES.values().removeIf(ch -> ch.from().equals(id));
        for (Duel d : List.copyOf(Set.copyOf(BY_GUARD.values()))) {
            if (!id.equals(d.ownerA) && !id.equals(d.ownerB)) continue;
            ServerLevel level = me.server.getLevel(d.level);
            if (level != null) {
                stop(level, d);
                announce(level, me.position(), text("cancelled", me.getDisplayName()));
            }
            any = true;
        }
        if (!any) return fail(me, "none");
        me.sendSystemMessage(text("withdrawn"));
        return 1;
    }

    private static boolean near(ServerPlayer a, ServerPlayer b) {
        return a.level() == b.level() && a.distanceToSqr(b) < PLAYER_RANGE * PLAYER_RANGE;
    }

    /** The player's nearest selected guard, else their nearest guard within {@link #GUARD_RANGE}. */
    @Nullable
    private static Guard fighter(ServerPlayer player) {
        Set<UUID> selected = CommanderSelection.of(player.getUUID());
        List<Guard> mine = player.serverLevel().getEntitiesOfClass(Guard.class, player.getBoundingBox().inflate(PLAYER_RANGE),
                g -> g.isAlive() && GuardOwnership.isOwnedBy(g, player.getUUID()) && !inDuel(g) && !Surrender.is(g)
                        && !KamikazeOrder.isRunning(g)
                        && (selected.contains(g.getUUID()) || g.distanceToSqr(player) <= GUARD_RANGE * GUARD_RANGE));
        return mine.stream().min(Comparator.<Guard>comparingInt(g -> selected.contains(g.getUUID()) ? 0 : 1)
                .thenComparingDouble(g -> g.distanceToSqr(player))).orElse(null);
    }

    // ==== The duel ====

    private static Duel begin(Guard a, Guard b, long now) {
        Duel d = new Duel(a.level().dimension(), a, b, now);
        BY_GUARD.put(d.a, d);
        BY_GUARD.put(d.b, d);
        CommandTargeting.disengage(a);
        CommandTargeting.disengage(b);
        return d;
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (BY_GUARD.isEmpty() || !(event.getLevel() instanceof ServerLevel level)) return;
        for (Duel d : List.copyOf(Set.copyOf(BY_GUARD.values()))) {
            if (d.level.equals(level.dimension())) tick(level, d);
        }
    }

    private static void tick(ServerLevel level, Duel d) {
        Guard a = level.getEntity(d.a) instanceof Guard g && g.isAlive() ? g : null;
        Guard b = level.getEntity(d.b) instanceof Guard g && g.isAlive() ? g : null;
        if (a == null || b == null) { // unloaded, another dimension, or killed by /kill or the void
            Guard left = a != null ? a : b;
            stop(level, d);
            if (left != null) announce(level, left.position(), text("broken"));
            return;
        }
        if (d.loser != null) {
            finish(level, d, a, b, d.loser.equals(d.a) ? b : a);
            return;
        }
        long t = level.getGameTime() - d.start;
        if (t < COUNTDOWN) {
            face(a, b);
            face(b, a);
            if (t % 20 == 0) {
                title(level, a.position(), Component.literal(String.valueOf((COUNTDOWN - t) / 20)));
                level.playSound(null, a.blockPosition(), SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.NEUTRAL, 2.0F, 1.0F);
            }
            return;
        }
        if (t == COUNTDOWN) {
            title(level, a.position(), text("fight"));
            level.playSound(null, a.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.NEUTRAL, 2.0F, 1.0F);
        }
        if (t >= COUNTDOWN + TIME_LIMIT) {
            float pa = a.getHealth() / a.getMaxHealth(), pb = b.getHealth() / b.getMaxHealth();
            finish(level, d, a, b, Math.abs(pa - pb) < 0.05F ? null : pa > pb ? a : b);
            return;
        }
        if (t % 5 != 0) return;
        // Stances, posts and hold fire clear or swap targets on their own; the duel sets them back, as an order.
        if (a.getTarget() != b) CommandTargeting.issue(a, b);
        if (b.getTarget() != a) CommandTargeting.issue(b, a);
        d.stuck = a.getTarget() == b || b.getTarget() == a ? 0 : d.stuck + 5;
        if (d.stuck >= 100) { // e.g. both on the same scoreboard team: they'd stand there for 90 s
            stop(level, d);
            announce(level, a.position(), text("refuse"));
        }
    }

    private static void face(Guard g, Guard other) {
        if (g.getTarget() != null) CommandTargeting.disengage(g);
        g.getNavigation().stop();
        g.getLookControl().setLookAt(other, 30.0F, 30.0F);
    }

    private static void finish(ServerLevel level, Duel d, Guard a, Guard b, @Nullable Guard winner) {
        Vec3 where = a.position();
        stop(level, d);
        if (winner == null) {
            announce(level, where, text("draw", a.getDisplayName(), b.getDisplayName()));
            return;
        }
        Guard loser = winner == a ? b : a;
        ServerPlayer owner = level.getServer().getPlayerList().getPlayer(winner == a ? d.ownerA : d.ownerB);
        announce(level, where, owner == null ? text("won_alone", winner.getDisplayName(), loser.getDisplayName())
                : text("won", winner.getDisplayName(), owner.getDisplayName(), loser.getDisplayName()));
        level.playSound(null, winner.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 1.0F, 1.0F);
    }

    /** Ends it without a result: targets and grudges dropped, health back to what each came with. */
    private static void stop(ServerLevel level, Duel d) {
        BY_GUARD.remove(d.a, d);
        BY_GUARD.remove(d.b, d);
        long until = level.getGameTime() + GRACE_TICKS;
        restore(level, d.a, d.healthA, d.ownerB, until);
        restore(level, d.b, d.healthB, d.ownerA, until);
    }

    private static void restore(ServerLevel level, UUID id, float health, @Nullable UUID otherOwner, long until) {
        if (!(level.getEntity(id) instanceof Guard g) || !g.isAlive()) return;
        CommandTargeting.disengage(g);
        g.setLastHurtByMob(null);
        g.setLastHurtMob(null);
        g.clearFire();
        g.setHealth(Math.min(health, g.getMaxHealth()));
        if (otherOwner != null) GRACE.put(id, new Grace(otherOwner, until));
        if (GRACE.size() > 256) GRACE.values().removeIf(x -> level.getGameTime() > x.until());
        // Mates that had locked on (a goal's target set before the duel started) let go too.
        for (Guard mate : GuardStanceHandler.loaded(level.dimension())) {
            if (mate.getTarget() == g && otherOwner != null && GuardOwnership.isOwnedBy(mate, otherOwner)) {
                CommandTargeting.disengage(mate);
            }
        }
    }

    // ==== Nobody interferes, nobody dies ====

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onChangeTarget(LivingChangeTargetEvent event) {
        LivingEntity target = event.getNewAboutToBeSetTarget(), mob = event.getEntity();
        if (target == null || mob.level().isClientSide()) return;
        if (!BY_GUARD.isEmpty() && (inDuel(mob) || inDuel(target))) {
            if (!opponents(mob, target)) event.setCanceled(true);
            return;
        }
        if (GRACE.isEmpty() || !(mob instanceof Guard) || CommandTargeting.isIssuing()) return;
        Grace grace = GRACE.get(target.getUUID());
        if (grace == null) return;
        if (mob.level().getGameTime() > grace.until()) GRACE.remove(target.getUUID());
        // Only while it isn't fighting anybody: a duellist that goes back to war is fair game.
        else if (GuardOwnership.isOwnedBy(mob, grace.otherOwner()) && target instanceof Guard g && g.getTarget() == null
                && target != mob.getLastHurtByMob()) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (BY_GUARD.isEmpty() || event.getEntity().level().isClientSide()) return;
        LivingEntity victim = event.getEntity();
        Entity attacker = event.getSource().getEntity(), direct = event.getSource().getDirectEntity();
        if (attacker == null) attacker = direct instanceof Projectile p ? p.getOwner() : direct;
        boolean duellist = inDuel(victim);
        if (!duellist && (attacker == null || !inDuel(attacker))) return;
        // A third party (or a duellist's stray shot at somebody else); the world itself (falls, lava) still hurts.
        if (attacker != null && attacker != victim && !opponents(attacker, victim)) {
            event.setCanceled(true);
            return;
        }
        Duel d = BY_GUARD.get(victim.getUUID());
        if (d != null && attacker != null && (d.loser != null || victim.level().getGameTime() - d.start < COUNTDOWN)) {
            event.setCanceled(true); // before the bell, or already over
        }
    }

    /** The blow that would kill (after armour, before absorption) leaves the loser at 1 health. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDamage(LivingDamageEvent.Pre event) {
        LivingEntity victim = event.getEntity();
        if (BY_GUARD.isEmpty() || victim.level().isClientSide()) return;
        Duel d = BY_GUARD.get(victim.getUUID());
        if (d == null || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (!lethal(victim.getHealth(), victim.getAbsorptionAmount(), event.getNewDamage())) return;
        event.setNewDamage(0.0F);
        victim.setHealth(1.0F);
        if (d.loser == null) d.loser = victim.getUUID();
    }

    /** Safety net for damage that skips the event above. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (BY_GUARD.isEmpty() || victim.level().isClientSide()) return;
        Duel d = BY_GUARD.get(victim.getUUID());
        if (d == null || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        event.setCanceled(true);
        victim.setHealth(1.0F);
        if (d.loser == null) d.loser = victim.getUUID();
    }

    /** Would this damage leave less than 1 health? */
    static boolean lethal(float health, float absorption, float damage) {
        return health + absorption - damage < 1.0F;
    }

    @SubscribeEvent
    public void onServerStopped(ServerStoppedEvent event) {
        CHALLENGES.clear();
        BY_GUARD.clear();
        GRACE.clear();
    }

    // ==== Messages ====

    private static Component text(String key, Object... args) {
        return Component.translatable("message.rallyguard.duel." + key, args);
    }

    private static int fail(ServerPlayer player, String key, Object... args) {
        player.sendSystemMessage(text(key, args));
        return 0;
    }

    private static void announce(ServerLevel level, Vec3 at, Component message) {
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(at) <= AUDIENCE * AUDIENCE) p.sendSystemMessage(message);
        }
    }

    private static void title(ServerLevel level, Vec3 at, Component message) {
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(at) <= AUDIENCE * AUDIENCE) p.connection.send(new ClientboundSetTitleTextPacket(message));
        }
    }

    // ==== Self test (FriendsSelfTest) ====

    public static List<String> selfTest(ServerLevel level, BlockPos at) {
        List<String> out = new ArrayList<>();
        List<Entity> made = new ArrayList<>();
        try {
            check(out, "duel: lethal blow", lethal(4.0F, 0.0F, 4.0F) && lethal(4.0F, 0.0F, 3.5F)
                    && !lethal(4.0F, 0.0F, 3.0F) && !lethal(4.0F, 4.0F, 6.0F));
            Guard a = spawn(level, at, made), b = spawn(level, at.offset(3, 0, 0), made), c = spawn(level, at.offset(5, 0, 0), made);
            if (a == null || b == null || c == null) {
                out.add("FAIL duel: could not spawn guards");
                return out;
            }
            float before = b.getHealth();
            // Started in the past, so the countdown is over: everything below happens in this one tick.
            Duel d = begin(a, b, level.getGameTime() - COUNTDOWN - 1);
            CommandTargeting.issue(a, b);
            CommandTargeting.issue(b, a);
            check(out, "duel: both take each other as target", a.getTarget() == b && b.getTarget() == a);
            CommandTargeting.issue(c, a);
            check(out, "duel: a third guard can't join", c.getTarget() == null);
            boolean outside = b.hurt(level.damageSources().mobAttack(c), 5.0F);
            check(out, "duel: a third guard can't hurt", !outside && b.getHealth() == before);
            b.hurt(level.damageSources().mobAttack(a), 1000.0F);
            check(out, "duel: the killing blow leaves 1 health", b.isAlive() && b.getHealth() == 1.0F && b.getUUID().equals(d.loser));
            finish(level, d, a, b, a);
            check(out, "duel: over, health back, no targets", !inDuel(a) && !inDuel(b) && b.getHealth() == before
                    && a.getTarget() == null && b.getTarget() == null);
        } finally {
            for (Entity e : made) {
                BY_GUARD.remove(e.getUUID());
                GRACE.remove(e.getUUID());
                e.discard();
            }
        }
        return out;
    }

    /** One guard per made-up owner: the three are of three different sides. */
    @Nullable
    private static Guard spawn(ServerLevel level, BlockPos pos, List<Entity> made) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, pos, MobSpawnType.COMMAND);
        if (g != null) {
            g.setOwnerId(UUID.randomUUID());
            made.add(g);
        }
        return g;
    }

    private static void check(List<String> out, String what, boolean ok) {
        out.add((ok ? "PASS " : "FAIL ") + what);
    }
}
