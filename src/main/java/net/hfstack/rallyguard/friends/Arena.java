package net.hfstack.rallyguard.friends;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.order.CommanderSelection;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.morale.Surrender;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.joml.Vector3f;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.*;

/**
 * 2026-12-30 (D-0028, simple version): the arena. A banner is its centre ({@code /arena crear <radius>}, saved with the
 * world, one per player). Two teams, red and blue: guards of any players ({@code /arena equipo rojo|azul}) or, on the blue
 * side, creatures ({@code /arena criatura}, entity type tag {@code rallyguard:arena_creatures}; they drop nothing). Emeralds
 * can be bet on a side until the fight starts ({@code /arena apostar}); the server holds them.
 * <ul>
 *     <li>Nobody dies: the blow that would kill a guard takes it out of the fight, and everybody gets back the health they
 *     came with. Nobody outside can hurt or be hurt by the fighters, and fighters can't leave the ring.</li>
 *     <li>The last side standing wins; after {@link #TIME_LIMIT} ticks, the side with more health left (5 points apart).</li>
 *     <li>Winners share the pot in proportion to their bets. A draw, a cancelled fight, a restart, or nobody on the other
 *     side: everybody gets their own bet back. Whoever is offline is paid when they come back.</li>
 * </ul>
 */
public final class Arena {
    static final int COUNTDOWN = 100, TIME_LIMIT = 20 * 180, MAX_TEAM = 10, MAX_CREATURES = 8, MAX_BET = 640;
    static final int MIN_RADIUS = 6, MAX_RADIUS = 32;
    private static final double AUDIENCE = 24.0D;
    private static final String CREATURE = "rallyguard:arenaCreature";
    public static final TagKey<EntityType<?>> CREATURES =
            TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("rallyguard", "arena_creatures"));
    private static final int RED = 0, BLUE = 1;

    // ==== State ====

    /** {@code wide}: how far it reaches along x (an oval's long side; the radius when round). {@code seats}: where the public sits. */
    record Site(UUID owner, String dimension, BlockPos center, int radius, int wide, List<BlockPos> seats) {
        Site(UUID owner, String dimension, BlockPos center, int radius) {
            this(owner, dimension, center, radius, radius, List.of());
        }

        double audience() {
            return radius + (seats.isEmpty() ? AUDIENCE : wide > radius ? 40.0D : 26.0D);
        }
    }

    private static final class Fighter {
        final UUID id;
        final int team;
        /** Null for a creature. */
        @Nullable
        final UUID owner;
        float health;
        Vec3 from = Vec3.ZERO;
        boolean out;
        int missing;

        Fighter(UUID id, int team, @Nullable UUID owner) {
            this.id = id;
            this.team = team;
            this.owner = owner;
        }
    }

    private static final class Match {
        final Site site;
        final List<Fighter> fighters = new ArrayList<>();
        @Nullable
        EntityType<?> creature;
        int creatures;
        /** -1 while people sign up; the game time of the bell afterwards. */
        long bell = -1;
        @Nullable
        ServerBossEvent bar;
        List<Entity> people = List.of();
        /** Told who won, with whoever fought on the blue side, once everybody is back in place. */
        @Nullable
        java.util.function.IntConsumer after;
        /** The gauntlet: which wave this is, and who pays and is paid; 0 in any other match. */
        int wave;
        @Nullable
        UUID challenger;

        Match(Site site) {
            this.site = site;
        }

        boolean started() {
            return bell >= 0;
        }

        int count(int team) {
            int n = team == BLUE && !started() ? creatures : 0;
            for (Fighter f : fighters) if (f.team == team && !f.out) n++;
            return n;
        }
    }

    /** arena owner -> the match being prepared or fought. In memory: a restart cancels it and the bets go back. */
    private static final Map<UUID, Match> MATCHES = new LinkedHashMap<>();
    /** Everyone in a match that has started. */
    private static final Map<UUID, Match> ACTIVE = new HashMap<>();

    @Nullable
    private static Fighter fighter(@Nullable Entity e) {
        Match m = e == null || ACTIVE.isEmpty() ? null : ACTIVE.get(e.getUUID());
        if (m == null) return null;
        for (Fighter f : m.fighters) if (f.id.equals(e.getUUID())) return f;
        return null;
    }

    public static boolean fighting(@Nullable Entity e) {
        return e != null && !ACTIVE.isEmpty() && ACTIVE.containsKey(e.getUUID());
    }

    /** Both in the same match, on different sides, and neither is out. */
    public static boolean opponents(@Nullable Entity a, @Nullable Entity b) {
        if (a == null || b == null || a == b || ACTIVE.isEmpty()) return false;
        Match m = ACTIVE.get(a.getUUID());
        if (m == null || m != ACTIVE.get(b.getUUID())) return false;
        Fighter x = fighter(a), y = fighter(b);
        return x != null && y != null && x.team != y.team && !x.out && !y.out;
    }

    // ==== Commands ====

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("arena")
                .then(Commands.literal("crear").then(Commands.argument("radio", IntegerArgumentType.integer(MIN_RADIUS, MAX_RADIUS)).executes(Arena::create)))
                .then(Commands.literal("borrar").executes(Arena::delete))
                .then(Commands.literal("equipo")
                        .then(Commands.literal("rojo").executes(c -> join(c, RED)))
                        .then(Commands.literal("azul").executes(c -> join(c, BLUE))))
                .then(Commands.literal("salir").executes(Arena::leave))
                .then(Commands.literal("criatura").then(Commands.argument("tipo", ResourceLocationArgument.id())
                        .suggests((c, b) -> SharedSuggestionProvider.suggestResource(BuiltInRegistries.ENTITY_TYPE.stream()
                                .filter(t -> t.is(CREATURES)).map(EntityType::getKey), b))
                        .then(Commands.argument("cantidad", IntegerArgumentType.integer(1, MAX_CREATURES)).executes(Arena::creature))))
                .then(Commands.literal("apostar")
                        .then(Commands.literal("rojo").then(Commands.argument("esmeraldas", IntegerArgumentType.integer(1, MAX_BET)).executes(c -> bet(c, RED))))
                        .then(Commands.literal("azul").then(Commands.argument("esmeraldas", IntegerArgumentType.integer(1, MAX_BET)).executes(c -> bet(c, BLUE)))))
                .then(Commands.literal("empezar").executes(Arena::start))
                .then(Commands.literal("desafio").executes(Arena::gauntlet))
                .then(Commands.literal("cancelar").executes(Arena::cancel))
                .then(Commands.literal("estado").executes(Arena::status)));
    }

    private static int create(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        if (!RallyConfig.on(RallyConfig.ARENA)) return fail(me, "off");
        Match old = MATCHES.get(me.getUUID());
        if (old != null) return fail(me, "busy");
        BlockPos banner = null;
        for (BlockPos p : BlockPos.betweenClosed(me.blockPosition().offset(-5, -2, -5), me.blockPosition().offset(5, 4, 5))) {
            if (me.level().getBlockState(p).getBlock() instanceof AbstractBannerBlock && (banner == null
                    || p.distSqr(me.blockPosition()) < banner.distSqr(me.blockPosition()))) banner = p.immutable();
        }
        if (banner == null) return fail(me, "no_banner");
        Site site = new Site(me.getUUID(), me.level().dimension().location().toString(), banner, IntegerArgumentType.getInteger(c, "radio"));
        for (Site other : Book.get(me.serverLevel()).sites.values()) {
            if (!other.owner.equals(me.getUUID()) && other.dimension.equals(site.dimension)
                    && other.center.closerThan(site.center, other.radius + site.radius)) return fail(me, "overlap");
        }
        Book.get(me.serverLevel()).put(site);
        me.sendSystemMessage(text("created", site.radius));
        return 1;
    }

    /** 2026-12-31: a coliseum comes with its arena; the player's old one, if any, is given up. */
    public static void found(ServerLevel level, UUID owner, BlockPos center, int radius, int wide, List<BlockPos> seats) {
        Match old = MATCHES.get(owner);
        if (old != null) close(level.getServer(), old, -1);
        Book.get(level).put(new Site(owner, level.dimension().location().toString(), center, radius, wide, List.copyOf(seats)));
    }

    /** Self-test: starts this owner's gauntlet, and which wave it is on (0: none). */
    public static boolean testGauntlet(ServerLevel level, UUID owner, List<UUID> squad) {
        return wave(level, Book.get(level).sites.get(owner), owner, 1, squad);
    }

    public static void testClose(ServerLevel level, UUID owner) {
        Match m = MATCHES.get(owner);
        if (m != null) close(level.getServer(), m, -1);
    }

    public static int testWave(UUID owner) {
        Match m = MATCHES.get(owner);
        return m == null ? 0 : m.wave;
    }

    public static boolean has(ServerLevel level, UUID owner) {
        return Book.get(level).sites.containsKey(owner);
    }

    private static int delete(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        Match m = MATCHES.get(me.getUUID());
        if (m != null) close(me.server, m, -1);
        if (!Book.get(me.serverLevel()).remove(me.getUUID())) return fail(me, "none");
        me.sendSystemMessage(text("deleted"));
        return 1;
    }

    /** The arena the player is standing in or next to. */
    @Nullable
    private static Site here(ServerPlayer p) {
        String dim = p.level().dimension().location().toString();
        return Book.get(p.serverLevel()).sites.values().stream().filter(s -> s.dimension.equals(dim)
                        && flat(p.position(), s.center) <= s.audience())
                .min(Comparator.comparingDouble(s -> flat(p.position(), s.center))).orElse(null);
    }

    private static double flat(Vec3 at, BlockPos center) {
        double dx = at.x - center.getX() - 0.5D, dz = at.z - center.getZ() - 0.5D;
        return Math.sqrt(dx * dx + dz * dz);
    }

    private static int join(CommandContext<CommandSourceStack> c, int team) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        Site site = here(me);
        if (!RallyConfig.on(RallyConfig.ARENA)) return fail(me, "off");
        if (site == null) return fail(me, "none");
        Match m = MATCHES.computeIfAbsent(site.owner, k -> new Match(site));
        if (m.started()) return fail(me, "busy");
        for (Fighter f : m.fighters) if (me.getUUID().equals(f.owner) && f.team != team) return fail(me, "one_team");
        if (Book.get(me.serverLevel()).stakes.stream().anyMatch(s -> s.arena.equals(site.owner) && s.player.equals(me.getUUID()) && s.team != team)) {
            return fail(me, "bet_other");
        }
        if (team == BLUE && m.creatures > 0) return fail(me, "creatures_blue");
        Set<UUID> selected = CommanderSelection.of(me.getUUID());
        List<Guard> mine = me.serverLevel().getEntitiesOfClass(Guard.class, me.getBoundingBox().inflate(32.0D),
                g -> g.isAlive() && GuardOwnership.isOwnedBy(g, me.getUUID()) && !Duels.inDuel(g) && !Surrender.is(g)
                        && (selected.isEmpty() ? g.distanceToSqr(me) <= 100.0D : selected.contains(g.getUUID())));
        mine.sort(Comparator.comparingDouble(g -> g.distanceToSqr(me)));
        int added = 0;
        for (Guard g : mine) {
            if (m.count(team) >= MAX_TEAM) break;
            if (signedUp(g.getUUID())) continue;
            m.fighters.add(new Fighter(g.getUUID(), team, me.getUUID()));
            added++;
        }
        if (added == 0) return fail(me, "no_guards");
        refund(me.server, site.owner); // new fighters change the odds: whoever had bet decides again
        announce(me.serverLevel(), site, text("joined", me.getDisplayName(), added, name(team), m.count(RED), m.count(BLUE)));
        return added;
    }

    private static boolean signedUp(UUID guard) {
        for (Match m : MATCHES.values()) for (Fighter f : m.fighters) if (f.id.equals(guard)) return true;
        return false;
    }

    private static int leave(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        Site site = here(me);
        Match m = site == null ? null : MATCHES.get(site.owner);
        if (m == null) return fail(me, "none");
        if (m.started()) return fail(me, "busy");
        if (!m.fighters.removeIf(f -> me.getUUID().equals(f.owner))) return fail(me, "no_guards");
        refund(me.server, site.owner); // the sides changed: nobody is held to a bet on other fighters
        announce(me.serverLevel(), site, text("left", me.getDisplayName()));
        return 1;
    }

    private static int creature(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        Site site = here(me);
        if (!RallyConfig.on(RallyConfig.ARENA)) return fail(me, "off");
        if (site == null) return fail(me, "none");
        if (!site.owner.equals(me.getUUID())) return fail(me, "not_yours");
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocationArgument.getId(c, "tipo")).orElse(null);
        if (type == null || !type.is(CREATURES)) return fail(me, "bad_creature");
        Match m = MATCHES.computeIfAbsent(site.owner, k -> new Match(site));
        if (m.started()) return fail(me, "busy");
        for (Fighter f : m.fighters) if (f.team == BLUE) return fail(me, "creatures_blue");
        refund(me.server, site.owner);
        m.creature = type;
        m.creatures = IntegerArgumentType.getInteger(c, "cantidad");
        announce(me.serverLevel(), site, text("creatures", m.creatures, type.getDescription(), name(BLUE)));
        return 1;
    }

    private static int bet(CommandContext<CommandSourceStack> c, int team) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        Site site = here(me);
        Match m = site == null ? null : MATCHES.get(site.owner);
        if (!RallyConfig.on(RallyConfig.ARENA)) return fail(me, "off");
        if (m == null || m.count(RED) == 0 || m.count(BLUE) == 0) return fail(me, "no_match");
        if (m.started()) return fail(me, "bets_closed");
        for (Fighter f : m.fighters) if (me.getUUID().equals(f.owner) && f.team != team) return fail(me, "bet_other");
        Book book = Book.get(me.serverLevel());
        int already = 0;
        for (Stake s : book.stakes) {
            if (!s.arena.equals(site.owner) || !s.player.equals(me.getUUID())) continue;
            if (s.team != team) return fail(me, "bet_other");
            already += s.amount;
        }
        int n = IntegerArgumentType.getInteger(c, "esmeraldas");
        if (already + n > MAX_BET) return fail(me, "bet_max", MAX_BET);
        if (!me.hasInfiniteMaterials()) {
            if (me.getInventory().countItem(Items.EMERALD) < n) return fail(me, "poor", n);
            me.getInventory().clearOrCountMatchingItems(s -> s.is(Items.EMERALD), n, me.inventoryMenu.getCraftSlots());
            me.containerMenu.broadcastChanges();
        } else return fail(me, "creative");
        book.stakes.add(new Stake(site.owner, me.getUUID(), team, n));
        book.setDirty();
        announce(me.serverLevel(), site, text("bet", me.getDisplayName(), n, name(team), book.pot(site.owner, RED), book.pot(site.owner, BLUE)));
        return 1;
    }

    private static int start(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        Site site = here(me);
        Match m = site == null ? null : MATCHES.get(site.owner);
        if (m == null) return fail(me, "no_match");
        if (m.started()) return fail(me, "busy");
        if (!mayRun(me, m)) return fail(me, "not_yours");
        if (!begin(me.serverLevel(), m)) return fail(me, "no_match");
        announce(me.serverLevel(), site, text("starting", COUNTDOWN / 20, m.count(RED), m.count(BLUE)));
        return 1;
    }

    private static boolean mayRun(ServerPlayer p, Match m) {
        if (m.site.owner.equals(p.getUUID()) || p.hasPermissions(2)) return true;
        for (Fighter f : m.fighters) if (p.getUUID().equals(f.owner)) return true;
        return false;
    }

    private static int cancel(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        Site site = here(me);
        Match m = site == null ? null : MATCHES.get(site.owner);
        if (m == null) return fail(me, "no_match");
        // Under way, only the arena's owner stops it: a player who is losing can't call the bets off.
        if (m.started() ? !site.owner.equals(me.getUUID()) && !me.hasPermissions(2) : !mayRun(me, m)) return fail(me, "not_yours");
        close(me.server, m, -1);
        Public.leave(me.serverLevel(), m.people, 20);
        announce(me.serverLevel(), site, text("cancelled", me.getDisplayName()));
        return 1;
    }

    private static int status(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        Site site = here(me);
        if (site == null) return fail(me, "none");
        Match m = MATCHES.get(site.owner);
        Book book = Book.get(me.serverLevel());
        me.sendSystemMessage(text("status", site.radius, m == null ? 0 : m.count(RED), m == null ? 0 : m.count(BLUE), book.pot(site.owner, RED), book.pot(site.owner, BLUE)));
        return 1;
    }

    // ==== The fight ====

    private static boolean begin(ServerLevel level, Match m) {
        m.fighters.removeIf(f -> !(level.getEntity(f.id) instanceof Guard g) || !g.isAlive() || Duels.inDuel(g));
        if (m.count(RED) == 0 || m.count(BLUE) == 0) return false;
        int[] placed = new int[2];
        if (m.creature != null) {
            for (int i = 0; i < m.creatures; i++) {
                Vec3 at = place(level, m.site, BLUE, placed[BLUE]++);
                Entity e = m.creature.create(level);
                if (!(e instanceof Mob mob)) continue;
                mob.moveTo(at.x, at.y, at.z, 90.0F, 0.0F);
                mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.COMMAND, null);
                mob.setPersistenceRequired();
                mob.setCanPickUpLoot(false);
                mob.getPersistentData().putBoolean(CREATURE, true);
                Fighter f = new Fighter(mob.getUUID(), BLUE, null);
                f.health = mob.getHealth();
                m.fighters.add(f);
                ACTIVE.put(f.id, m); // before it joins: a creature of nobody's match is removed on sight
                if (!level.addFreshEntity(mob)) {
                    m.fighters.remove(f);
                    ACTIVE.remove(f.id);
                }
            }
            m.creatures = 0;
        }
        m.bell = level.getGameTime() + COUNTDOWN;
        for (Fighter f : m.fighters) {
            ACTIVE.put(f.id, m);
            if (!(level.getEntity(f.id) instanceof Guard g)) continue;
            f.health = g.getHealth();
            f.from = g.position();
            g.stopRiding();
            CommandTargeting.disengage(g);
            Vec3 at = place(level, m.site, f.team, placed[f.team]++);
            g.teleportTo(at.x, at.y, at.z);
        }
        if (m.count(RED) == 0 || m.count(BLUE) == 0) { // e.g. peaceful: no creature could appear
            m.bell = -1;
            for (Fighter f : m.fighters) ACTIVE.remove(f.id);
            m.fighters.removeIf(f -> f.owner == null);
            return false;
        }
        m.bar = new ServerBossEvent(text("bar", m.count(RED), m.count(BLUE)), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
        if (m.wave <= 1) m.people = Public.fill(level, m.site.center, m.site.seats);
        else m.people = PEOPLE.getOrDefault(m.site.owner, List.of());
        PEOPLE.put(m.site.owner, m.people);
        if (m.wave <= 1) publicBets(level, m);
        crowd(level, m.site, SoundEvents.VILLAGER_YES);
        return true;
    }

    /** Those in the seats of each arena now; a gauntlet keeps its public from wave to wave. */
    private static final Map<UUID, List<Entity>> PEOPLE = new HashMap<>();
    static final int TICKETS_A_DAY = 3;

    /** The public puts its money on whoever looks stronger, mostly, and pays the owner of the house for the seat. */
    private static void publicBets(ServerLevel level, Match m) {
        int n = Public.size(level, m.site.center, m.site.radius, m.people);
        if (n == 0) return;
        Book book = Book.get(level);
        double red = strength(level, m, RED), blue = strength(level, m, BLUE), share = red + blue <= 0.0D ? 0.5D : red / (red + blue);
        int players = book.pot(m.site.owner, RED) + book.pot(m.site.owner, BLUE), most = (int) (players * Public.MOST), r = 0, b = 0;
        for (int i = 0; i < n && r + b < most; i++) {
            int bet = Math.min(most - r - b, 1 + level.random.nextInt(4));
            if (level.random.nextDouble() < 0.15D + share * 0.7D) r += bet;
            else b += bet;
        }
        if (r > 0) book.stakes.add(new Stake(m.site.owner, Public.ID, RED, r));
        if (b > 0) book.stakes.add(new Stake(m.site.owner, Public.ID, BLUE, b));
        if (r + b > 0) announce(level, m.site, text("public_bets", n, r, name(RED), b, name(BLUE)));
        else if (!m.people.isEmpty()) announce(level, m.site, text("public", n));
        long day = level.getServer().overworld().getDayTime() / 24000L;
        long[] sold = SOLD.computeIfAbsent(m.site.owner, k -> new long[2]);
        if (sold[0] != day) {
            sold[0] = day;
            sold[1] = 0;
        }
        if (!m.people.isEmpty() && sold[1]++ < TICKETS_A_DAY) {
            int tickets = (n + 1) / 2;
            book.debts.merge(m.site.owner, tickets, Integer::sum);
            ServerPlayer owner = level.getServer().getPlayerList().getPlayer(m.site.owner);
            if (owner != null) {
                owner.sendSystemMessage(text("tickets", tickets));
                collect(owner);
            }
        }
        book.setDirty();
    }

    private static final Map<UUID, long[]> SOLD = new HashMap<>();

    private static double strength(ServerLevel level, Match m, int team) {
        double sum = 0.0D;
        for (Fighter f : m.fighters) if (f.team == team && level.getEntity(f.id) instanceof LivingEntity e) sum += e.getHealth() * (1.0D + e.getArmorValue() * 0.05D);
        return sum;
    }

    /** Red to the west and blue to the east of the banner, in a line, on the ground. */
    /** Distance on the sand of an oval, measured in its short side. */
    private static double inside(Vec3 at, Site s) {
        double dx = (at.x - s.center.getX() - 0.5D) * s.radius / s.wide, dz = at.z - s.center.getZ() - 0.5D;
        return Math.sqrt(dx * dx + dz * dz);
    }

    private static Vec3 place(ServerLevel level, Site s, int team, int i) {
        double gap = Math.min(2.0D, s.radius * 1.2D / MAX_TEAM);
        int x = s.center.getX() + (int) Math.round((team == RED ? -1 : 1) * s.wide * 0.55D);
        int z = s.center.getZ() + (int) Math.round((i % 2 == 0 ? 1 : -1) * ((i + 1) / 2) * gap);
        for (int dy = 0; dy <= 5; dy++) {
            for (int sign = 1; sign >= -1; sign -= 2) {
                BlockPos p = new BlockPos(x, s.center.getY() + dy * sign, z);
                if (level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)
                        && level.getBlockState(p).getCollisionShape(level, p).isEmpty()
                        && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()) return Vec3.atBottomCenterOf(p);
            }
        }
        return Vec3.atBottomCenterOf(s.center.above());
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (ACTIVE.isEmpty() || !(event.getLevel() instanceof ServerLevel level)) return;
        String dim = level.dimension().location().toString();
        for (Match m : List.copyOf(MATCHES.values())) if (m.started() && m.site.dimension.equals(dim)) tick(level, m);
    }

    private static void tick(ServerLevel level, Match m) {
        long t = level.getGameTime() - m.bell;
        Map<Fighter, Mob> alive = new LinkedHashMap<>();
        for (Fighter f : m.fighters) {
            if (f.out) continue;
            if (level.getEntity(f.id) instanceof Mob mob && mob.isAlive()) {
                f.missing = 0;
                alive.put(f, mob);
            } else if (++f.missing > 40 || f.owner == null) f.out = true; // unloaded, gone, or a creature that died
        }
        if (t < 0) {
            alive.values().forEach(mob -> {
                if (mob.getTarget() != null) mob.setTarget(null);
                mob.getNavigation().stop();
            });
            if (t % 20 == 0) {
                title(level, m.site, Component.literal(String.valueOf(-t / 20)));
                sound(level, m.site, SoundEvents.NOTE_BLOCK_HAT.value());
            }
            return;
        }
        if (t == 0) {
            title(level, m.site, text("fight"));
            sound(level, m.site, SoundEvents.BELL_BLOCK);
        }
        int red = m.count(RED), blue = m.count(BLUE);
        if (red == 0 || blue == 0) {
            finish(level, m, red == blue ? -1 : red > 0 ? RED : BLUE);
            return;
        }
        float share = share(m, alive);
        if (t >= TIME_LIMIT) {
            finish(level, m, Math.abs(share - 0.5F) < 0.05F ? -1 : share > 0.5F ? RED : BLUE);
            return;
        }
        if (t % 5 != 0) return;
        for (Map.Entry<Fighter, Mob> e : alive.entrySet()) {
            Mob mob = e.getValue();
            keepIn(level, m.site, mob);
            if (!opponents(mob, mob.getTarget())) {
                alive.entrySet().stream().filter(o -> o.getKey().team != e.getKey().team).map(Map.Entry::getValue)
                        .min(Comparator.comparingDouble(mob::distanceToSqr)).ifPresent(o -> {
                            if (mob instanceof Guard g) CommandTargeting.issue(g, o);
                            else mob.setTarget(o);
                        });
            }
            if (t % 20 == 0) {
                level.sendParticles(new DustParticleOptions(e.getKey().team == RED ? new Vector3f(0.9F, 0.15F, 0.1F) : new Vector3f(0.15F, 0.35F, 0.95F), 1.4F),
                        mob.getX(), mob.getY(1.25D), mob.getZ(), 4, 0.15D, 0.05D, 0.15D, 0.0D);
            }
        }
        if (t % 20 == 0 && m.bar != null) {
            m.bar.setName(text("bar", red, blue));
            m.bar.setProgress(Math.max(0.0F, Math.min(1.0F, share)));
            for (ServerPlayer p : level.players()) {
                if (flat(p.position(), m.site.center) <= m.site.audience()) m.bar.addPlayer(p);
                else m.bar.removePlayer(p);
            }
        }
    }

    /** Red's part of the fight: how much of its starting health each side has left, compared (a ravager and a guard weigh
     *  the same). 0.5 = even. */
    private static float share(Match m, Map<Fighter, Mob> alive) {
        float[] now = new float[2], first = new float[2];
        for (Fighter f : m.fighters) first[f.team] += f.health;
        alive.forEach((f, mob) -> now[f.team] += mob.getHealth());
        float red = first[RED] <= 0.0F ? 0.0F : now[RED] / first[RED], blue = first[BLUE] <= 0.0F ? 0.0F : now[BLUE] / first[BLUE];
        return red + blue <= 0.0F ? 0.5F : red / (red + blue);
    }

    private static void keepIn(ServerLevel level, Site s, Mob mob) {
        double d = inside(mob.position(), s);
        if (d <= s.radius + 1.0D && Math.abs(mob.getY() - s.center.getY()) <= 12.0D) return;
        double k = Math.max(0.0D, s.radius - 2.0D) / Math.max(d, 0.001D);
        double x = s.center.getX() + 0.5D + (mob.getX() - s.center.getX() - 0.5D) * Math.min(1.0D, k);
        double z = s.center.getZ() + 0.5D + (mob.getZ() - s.center.getZ() - 0.5D) * Math.min(1.0D, k);
        BlockPos p = BlockPos.containing(x, s.center.getY(), z);
        for (int dy = 0; dy <= 6; dy++) {
            BlockPos up = p.above(dy);
            if (level.getBlockState(up).getCollisionShape(level, up).isEmpty() && level.getBlockState(up.above()).getCollisionShape(level, up.above()).isEmpty()) {
                mob.teleportTo(x, up.getY(), z);
                mob.getNavigation().stop();
                return;
            }
        }
    }

    // ==== The gauntlet (2026-12-31): six waves, each worse than the last; whoever falls stays out ====

    static final int WAVES = 6, FEE = 6;
    private static final String[][] BEASTS = {{"minecraft:husk"}, {"minecraft:stray"}, {"minecraft:vindicator"}, {"alexsmobs:grizzly_bear", "minecraft:polar_bear"}, {"minecraft:wither_skeleton"}, {"minecraft:ravager"}};
    private static final double[] PER_GUARD = {1.5D, 1.0D, 0.8D, 0.7D, 1.0D, 0.4D};
    private static final int[] TRIBUTE = {0, 1, 2, 3, 5, 7}, EMERALDS = {3, 5, 8, 12, 18, 30};

    private static int gauntlet(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        Site site = here(me);
        if (!RallyConfig.on(RallyConfig.ARENA)) return fail(me, "off");
        if (site == null) return fail(me, "none");
        if (MATCHES.containsKey(site.owner)) return fail(me, "busy");
        List<UUID> squad = net.hfstack.rallyguard.campaign.Kit.chosen(me, 32.0D, MAX_TEAM).stream().filter(g -> !Surrender.is(g)).map(Entity::getUUID).toList();
        if (squad.isEmpty()) return fail(me, "no_guards");
        if (!me.hasInfiniteMaterials()) {
            if (me.getInventory().countItem(Items.EMERALD) < FEE) return fail(me, "poor", FEE);
            me.getInventory().clearOrCountMatchingItems(s -> s.is(Items.EMERALD), FEE, me.inventoryMenu.getCraftSlots());
            me.containerMenu.broadcastChanges();
        }
        if (!wave(me.serverLevel(), site, me.getUUID(), 1, squad)) return fail(me, "no_match");
        announce(me.serverLevel(), site, text("gauntlet", me.getDisplayName(), squad.size()));
        return 1;
    }

    /** Prisoners against the chosen guards, on the captor's own sand; null, or why not (a campaign message). */
    @Nullable
    public static String trial(ServerLevel level, ServerPlayer me, List<Guard> mine, List<CompoundTag> prisoners, java.util.function.BiConsumer<Boolean, List<Guard>> done) {
        Site site = here(me);
        if (!RallyConfig.on(RallyConfig.ARENA)) return "off";
        if (site == null || !site.owner.equals(me.getUUID())) return "prison.no_arena";
        if (MATCHES.containsKey(site.owner)) return "prison.busy";
        List<Guard> blue = new ArrayList<>();
        for (CompoundTag t : prisoners) {
            Guard g = net.hfstack.rallyguard.campaign.Travel.unpack(level, t, Vec3.atBottomCenterOf(site.center.above()));
            if (g != null) blue.add(g);
        }
        Match m = new Match(site);
        for (Guard g : mine) m.fighters.add(new Fighter(g.getUUID(), RED, me.getUUID()));
        for (Guard g : blue) m.fighters.add(new Fighter(g.getUUID(), BLUE, Public.ID));
        m.after = winner -> done.accept(winner == BLUE, blue);
        MATCHES.put(site.owner, m);
        if (begin(level, m)) return null;
        MATCHES.remove(site.owner);
        for (Guard g : blue) g.discard(); // their captor still has them written down
        return "prison.busy";
    }

    static boolean wave(ServerLevel level, Site site, UUID challenger, int n, List<UUID> squad) {
        if (MATCHES.containsKey(site.owner)) return false;
        Match m = new Match(site);
        m.wave = n;
        m.challenger = challenger;
        for (UUID id : squad) m.fighters.add(new Fighter(id, RED, challenger));
        for (String id : BEASTS[n - 1]) if (m.creature == null) m.creature = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(id)).orElse(null);
        m.creatures = Math.clamp((int) Math.ceil(squad.size() * PER_GUARD[n - 1]), 1, MAX_CREATURES);
        MATCHES.put(site.owner, m);
        if (begin(level, m)) return true;
        MATCHES.remove(site.owner);
        return false;
    }

    private static void next(ServerLevel level, Match m, boolean won) {
        if (!won) {
            announce(level, m.site, text("gauntlet_lost", m.wave));
            return;
        }
        ServerPlayer p = level.getServer().getPlayerList().getPlayer(m.challenger);
        int t = TRIBUTE[m.wave - 1], e = EMERALDS[m.wave - 1];
        Book book = Book.get(level);
        book.debts.merge(m.challenger, e, Integer::sum);
        book.setDirty();
        if (p != null) {
            collect(p);
            if (t > 0) net.hfstack.rallyguard.campaign.Kit.give(p, new ItemStack(net.hfstack.rallyguard.item.ModItems.TRIBUTE.get()), t);
        }
        announce(level, m.site, text("gauntlet_wave", m.wave, WAVES, e, t));
        if (p != null && (m.wave == 4 || m.wave >= WAVES)) { // the public throws down something to fight with
            Item[] prize = {net.hfstack.rallyguard.item.ModItems.GLADIUS.get(), net.hfstack.rallyguard.item.ModItems.FUSCINA.get(), net.hfstack.rallyguard.item.ModItems.NET.get()};
            ItemStack s = new ItemStack(prize[level.random.nextInt(prize.length)]);
            if (m.wave >= WAVES) s = net.minecraft.world.item.enchantment.EnchantmentHelper.enchantItem(level.random, s, 28, level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements().map(h -> (net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment>) h));
            net.hfstack.rallyguard.campaign.Kit.give(p, s, 1);
        }
        if (m.wave >= WAVES) {
            title(level, m.site, text("champions"));
            sound(level, m.site, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE);
            net.hfstack.rallyguard.campaign.Chronicle.add(level, "champions", net.hfstack.rallyguard.campaign.Chronicle.playerName(level.getServer(), m.challenger));
            return;
        }
        List<UUID> left = m.fighters.stream().filter(f -> f.owner != null && !f.out).map(f -> f.id).toList();
        net.hfstack.rallyguard.campaign.Kit.later(level.getServer(), 160, () -> {
            if (!wave(level, m.site, m.challenger, m.wave + 1, left)) {
                announce(level, m.site, text("gauntlet_lost", m.wave));
                Public.leave(level, PEOPLE.getOrDefault(m.site.owner, List.of()), 60);
            }
        });
    }

    private static void finish(ServerLevel level, Match m, int winner) {
        Component result = winner < 0 ? text("draw") : text("won", name(winner));
        announce(level, m.site, result);
        title(level, m.site, result);
        sound(level, m.site, winner < 0 ? SoundEvents.VILLAGER_NO : SoundEvents.PLAYER_LEVELUP);
        crowd(level, m.site, winner < 0 ? SoundEvents.VILLAGER_NO : SoundEvents.VILLAGER_CELEBRATE);
        if (winner >= 0) level.sendParticles(ParticleTypes.FIREWORK, m.site.center.getX() + 0.5D, m.site.center.getY() + 3.0D, m.site.center.getZ() + 0.5D, 120, 2.0D, 1.5D, 2.0D, 0.15D);
        if (m.wave > 0) {
            close(level.getServer(), m, winner);
            next(level, m, winner == RED);
            if (winner != RED || m.wave >= WAVES) Public.leave(level, m.people, 240);
            return;
        }
        Public.leave(level, m.people, 240);
        List<Fighter> winners = m.fighters.stream().filter(f -> f.team == winner && f.owner != null).toList();
        close(level.getServer(), m, winner);
        for (Fighter f : winners) if (level.getEntity(f.id) instanceof Guard g) net.hfstack.rallyguard.campaign.Chronicle.deed(level, g, "arena");
        if (winner >= 0) net.hfstack.rallyguard.campaign.Chronicle.record(level, "arena", name(winner).getString(), String.valueOf(winners.size()));
    }

    /** Everybody goes back as they came; bets paid ({@code winner} 0 or 1) or returned (-1). */
    private static void close(MinecraftServer server, Match m, int winner) {
        MATCHES.remove(m.site.owner, m);
        for (Fighter f : m.fighters) ACTIVE.remove(f.id, m);
        if (m.bar != null) m.bar.removeAllPlayers();
        for (ServerLevel level : server.getAllLevels()) {
            if (!m.started() || !level.dimension().location().toString().equals(m.site.dimension)) continue;
            for (Fighter f : m.fighters) {
                Entity e = level.getEntity(f.id);
                if (f.owner == null) {
                    if (e != null) e.discard();
                } else if (e instanceof Guard g && g.isAlive()) {
                    CommandTargeting.disengage(g);
                    g.setLastHurtByMob(null);
                    g.setLastHurtMob(null);
                    g.clearFire();
                    g.setHealth(Math.min(f.health, g.getMaxHealth()));
                    g.teleportTo(f.from.x, f.from.y, f.from.z);
                }
            }
        }
        if (winner < 0) refund(server, m.site.owner);
        else payOut(server, m.site.owner, winner);
        if (m.after != null) m.after.accept(winner);
    }

    // ==== Bets ====

    record Stake(UUID arena, UUID player, int team, int amount) {
    }

    private static void refund(MinecraftServer server, UUID arena) {
        settle(server, arena, -1);
    }

    private static void payOut(MinecraftServer server, UUID arena, int winner) {
        settle(server, arena, winner);
    }

    private static void settle(MinecraftServer server, UUID arena, int winner) {
        Book book = Book.get(server.overworld());
        List<Stake> mine = book.stakes.stream().filter(s -> s.arena.equals(arena)).toList();
        if (mine.isEmpty()) return;
        book.stakes.removeAll(mine);
        shares(mine, winner, arena).forEach((player, n) -> {
            if (player.equals(Public.ID)) return; // theirs goes home with them
            book.debts.merge(player, n, Integer::sum);
            ServerPlayer p = server.getPlayerList().getPlayer(player);
            if (p != null) p.sendSystemMessage(text(winner < 0 ? "refund" : "prize", n));
        });
        book.setDirty();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) collect(p);
    }

    /** Who gets how many emeralds. What the division leaves over goes to the arena's owner; the total is always the pot. */
    static Map<UUID, Integer> shares(List<Stake> stakes, int winner, UUID arenaOwner) {
        Map<UUID, Integer> out = new LinkedHashMap<>();
        int pot = 0, won = 0;
        for (Stake s : stakes) {
            pot += s.amount;
            if (s.team == winner) won += s.amount;
        }
        if (winner < 0 || won == 0 || won == pot) {
            for (Stake s : stakes) out.merge(s.player, s.amount, Integer::sum);
            return out;
        }
        int left = pot;
        for (Stake s : stakes) {
            if (s.team != winner) continue;
            int n = (int) ((long) s.amount * pot / won);
            out.merge(s.player, n, Integer::sum);
            left -= n;
        }
        if (left > 0) out.merge(arenaOwner, left, Integer::sum);
        return out;
    }

    /** Hands over what the server holds for this player. */
    private static void collect(ServerPlayer p) {
        Book book = Book.get(p.serverLevel());
        Integer n = book.debts.remove(p.getUUID());
        if (n == null) return;
        book.setDirty();
        for (int left = n; left > 0; left -= 64) {
            ItemStack stack = new ItemStack(Items.EMERALD, Math.min(64, left));
            if (!p.getInventory().add(stack) && !stack.isEmpty()) p.drop(stack, false);
        }
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Integer n = Book.get(p.serverLevel()).debts.get(p.getUUID());
        if (n == null) return;
        collect(p);
        p.sendSystemMessage(text("owed", n));
    }

    // ==== Nobody interferes, nobody dies ====

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onChangeTarget(LivingChangeTargetEvent event) {
        LivingEntity target = event.getNewAboutToBeSetTarget(), mob = event.getEntity();
        if (ACTIVE.isEmpty() || target == null || mob.level().isClientSide()) return;
        if ((fighting(mob) || fighting(target)) && !opponents(mob, target)) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (ACTIVE.isEmpty() || victim.level().isClientSide() || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        Entity attacker = event.getSource().getEntity(), direct = event.getSource().getDirectEntity();
        if (attacker == null) attacker = direct instanceof Projectile p ? p.getOwner() : direct;
        Match m = ACTIVE.get(victim.getUUID());
        if (m == null && !fighting(attacker)) return;
        if (attacker != null && attacker != victim && !opponents(attacker, victim)) {
            event.setCanceled(true);
            return;
        }
        Fighter f = fighter(victim);
        if (f != null && (f.out || victim.level().getGameTime() < m.bell)) event.setCanceled(true); // out, or before the bell
    }

    /** The blow that would kill a guard takes it out instead; creatures do die. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDamage(LivingDamageEvent.Pre event) {
        Fighter f = event.getEntity().level().isClientSide() ? null : fighter(event.getEntity());
        if (f == null || f.owner == null || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (!Duels.lethal(event.getEntity().getHealth(), event.getEntity().getAbsorptionAmount(), event.getNewDamage())) return;
        event.setNewDamage(0.0F);
        knockOut(event.getEntity(), f);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onDeath(LivingDeathEvent event) {
        Fighter f = event.getEntity().level().isClientSide() ? null : fighter(event.getEntity());
        if (f == null || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (f.owner == null) {
            f.out = true;
            return;
        }
        event.setCanceled(true);
        knockOut(event.getEntity(), f);
    }

    private static void knockOut(LivingEntity victim, Fighter f) {
        victim.setHealth(1.0F);
        if (f.out) return;
        f.out = true;
        Match m = ACTIVE.get(victim.getUUID());
        if (victim instanceof Guard g) CommandTargeting.disengage(g);
        if (m == null || !(victim.level() instanceof ServerLevel level)) return;
        for (Fighter o : m.fighters) if (level.getEntity(o.id) instanceof Mob mob && mob.getTarget() == victim) mob.setTarget(null);
        announce(level, m.site, text("out", victim.getDisplayName(), name(f.team)));
        crowd(level, m.site, SoundEvents.VILLAGER_CELEBRATE);
        level.sendParticles(ParticleTypes.POOF, victim.getX(), victim.getY(0.5D), victim.getZ(), 12, 0.3D, 0.5D, 0.3D, 0.02D);
        victim.teleportTo(f.from.x, f.from.y, f.from.z); // out of the ring, back where it came from
    }

    private static boolean isCreature(Entity e) {
        return e.getPersistentData().getBoolean(CREATURE);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onDrops(LivingDropsEvent event) {
        if (isCreature(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onExperience(LivingExperienceDropEvent event) {
        if (isCreature(event.getEntity())) event.setCanceled(true);
    }

    /** A creature left over from a fight that a crash cut short. */
    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob && isCreature(event.getEntity()) && !fighting(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        for (Match m : List.copyOf(MATCHES.values())) close(event.getServer(), m, -1);
        PEOPLE.values().forEach(l -> l.forEach(Entity::discard));
        PEOPLE.clear();
        SOLD.clear();
        MATCHES.clear();
        ACTIVE.clear();
    }

    // ==== Messages and public ====

    private static Component text(String key, Object... args) {
        return Component.translatable("message.rallyguard.arena." + key, args);
    }

    private static Component name(int team) {
        return text(team == RED ? "red" : "blue").copy().withStyle(team == RED ? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.BLUE);
    }

    private static int fail(ServerPlayer player, String key, Object... args) {
        player.sendSystemMessage(text(key, args));
        return 0;
    }

    private static void announce(ServerLevel level, Site s, Component message) {
        for (ServerPlayer p : level.players()) if (flat(p.position(), s.center) <= s.audience()) p.sendSystemMessage(message);
    }

    private static void title(ServerLevel level, Site s, Component message) {
        for (ServerPlayer p : level.players()) {
            if (flat(p.position(), s.center) <= s.audience()) p.connection.send(new ClientboundSetTitleTextPacket(message));
        }
    }

    private static void sound(ServerLevel level, Site s, SoundEvent sound) {
        level.playSound(null, s.center, sound, SoundSource.NEUTRAL, 3.0F, 1.0F);
    }

    /** The villagers around the ring (up to eight of them) react. */
    private static void crowd(ServerLevel level, Site s, SoundEvent sound) {
        int n = 0;
        List<AbstractVillager> all = new ArrayList<>(level.getEntitiesOfClass(AbstractVillager.class, new AABB(s.center).inflate(s.wide + 16.0D, 14.0D, s.radius + 16.0D)));
        Collections.shuffle(all);
        for (AbstractVillager v : all) {
            if (n++ >= 8) return;
            level.playSound(null, v.blockPosition(), sound, SoundSource.NEUTRAL, 1.0F, 0.9F + level.getRandom().nextFloat() * 0.2F);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, v.getX(), v.getY(1.1D), v.getZ(), 4, 0.3D, 0.2D, 0.3D, 0.0D);
        }
    }

    // ==== Saved ====

    /** Arenas, bets being held and emeralds owed; kept with the overworld. */
    static final class Book extends SavedData {
        private static final String DATA_ID = "rallyguard_arena";
        final Map<UUID, Site> sites = new LinkedHashMap<>();
        final List<Stake> stakes = new ArrayList<>();
        final Map<UUID, Integer> debts = new LinkedHashMap<>();

        static Book get(ServerLevel anyLevel) {
            return anyLevel.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Book::new, Book::load, null), DATA_ID);
        }

        void put(Site s) {
            sites.put(s.owner, s);
            setDirty();
        }

        boolean remove(UUID owner) {
            boolean had = sites.remove(owner) != null;
            if (had) setDirty();
            return had;
        }

        int pot(UUID arena, int team) {
            int n = 0;
            for (Stake s : stakes) if (s.arena.equals(arena) && s.team == team) n += s.amount;
            return n;
        }

        /** Bets still held when the world was saved belong to a fight that no longer exists: they are owed back. */
        static Book load(CompoundTag tag, HolderLookup.Provider registries) {
            Book b = new Book();
            for (Tag x : tag.getList("Sites", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                b.sites.put(t.getUUID("Owner"), new Site(t.getUUID("Owner"), t.getString("Dimension"), BlockPos.of(t.getLong("Center")), t.getInt("Radius"),
                        t.contains("Wide") ? t.getInt("Wide") : t.getInt("Radius"), Arrays.stream(t.getLongArray("Seats")).mapToObj(BlockPos::of).toList()));
            }
            for (Tag x : tag.getList("Debts", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                b.debts.merge(t.getUUID("Player"), t.getInt("Emeralds"), Integer::sum);
            }
            return b;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag s = new ListTag(), d = new ListTag();
            for (Site x : sites.values()) {
                CompoundTag t = new CompoundTag();
                t.putUUID("Owner", x.owner);
                t.putString("Dimension", x.dimension);
                t.putLong("Center", x.center.asLong());
                t.putInt("Radius", x.radius);
                t.putInt("Wide", x.wide);
                t.putLongArray("Seats", x.seats.stream().mapToLong(BlockPos::asLong).toArray());
                s.add(t);
            }
            debts.forEach((id, n) -> d.add(debt(id, n)));
            for (Stake x : stakes) if (!x.player.equals(Public.ID)) d.add(debt(x.player, x.amount));
            tag.put("Sites", s);
            tag.put("Debts", d);
            return tag;
        }

        private static CompoundTag debt(UUID player, int n) {
            CompoundTag t = new CompoundTag();
            t.putUUID("Player", player);
            t.putInt("Emeralds", n);
            return t;
        }
    }

    // ==== Self test (FriendsSelfTest) ====

    public static List<String> selfTest(ServerLevel level, BlockPos at) {
        List<String> out = new ArrayList<>();
        List<Entity> made = new ArrayList<>();
        UUID host = UUID.randomUUID(), p1 = UUID.randomUUID(), p2 = UUID.randomUUID(), p3 = UUID.randomUUID();
        Book book = Book.get(level);
        Match m = new Match(new Site(host, level.dimension().location().toString(), at, 12));
        try {
            List<Stake> bets = List.of(new Stake(host, p1, RED, 10), new Stake(host, p2, RED, 5), new Stake(host, p3, BLUE, 7));
            Map<UUID, Integer> red = shares(bets, RED, host), draw = shares(bets, -1, host), alone = shares(bets.subList(0, 2), RED, host);
            check(out, "winners share the pot by their bets", red.get(p1) == 14 && red.get(p2) == 7 && red.get(host) == 1 && !red.containsKey(p3));
            check(out, "a draw gives every bet back", draw.get(p1) == 10 && draw.get(p2) == 5 && draw.get(p3) == 7);
            check(out, "nobody on the other side gives every bet back", alone.get(p1) == 10 && alone.get(p2) == 5);
            book.stakes.addAll(bets);
            book.debts.put(p1, 3);
            Book again = Book.load(book.save(new CompoundTag(), level.registryAccess()), level.registryAccess());
            check(out, "a restart owes the bets back", again.stakes.isEmpty() && again.debts.get(p1) == 13 && again.debts.get(p3) == 7);
            book.debts.remove(p1);

            Guard a = guard(level, at.offset(-3, 0, 0), p1, made), b = guard(level, at.offset(-3, 0, 2), p2, made), c = guard(level, at.offset(20, 0, 0), p3, made);
            m.fighters.add(new Fighter(a.getUUID(), RED, p1));
            m.fighters.add(new Fighter(b.getUUID(), RED, p2));
            m.creature = EntityType.HUSK;
            m.creatures = 2;
            MATCHES.put(host, m);
            float before = a.getHealth();
            Vec3 from = a.position();
            check(out, "starts with both sides in the ring", begin(level, m) && m.count(RED) == 2 && m.count(BLUE) == 2);
            for (Fighter f : m.fighters) if (f.owner == null) made.add(level.getEntity(f.id));
            LivingEntity husk = (LivingEntity) made.get(made.size() - 1);
            check(out, "nobody is hurt before the bell", !a.hurt(level.damageSources().mobAttack(husk), 5.0F));
            m.bell = level.getGameTime();
            tick(level, m);
            check(out, "both sides take a target", opponents(a, a.getTarget()) && opponents(husk, ((Mob) husk).getTarget()));
            CommandTargeting.issue(c, (LivingEntity) husk);
            check(out, "an outsider can't join", c.getTarget() == null && !a.hurt(level.damageSources().mobAttack(c), 5.0F));
            a.hurt(level.damageSources().mobAttack(husk), 1000.0F);
            check(out, "a killing blow takes a guard out alive", a.isAlive() && a.getHealth() == 1.0F && m.count(RED) == 1 && a.position().distanceTo(from) < 1.0D);
            b.teleportTo(at.getX() + 40.0D, at.getY(), at.getZ());
            tick(level, m);
            check(out, "fighters can't leave the ring", flat(b.position(), at) <= 13.0D);
            for (Fighter f : m.fighters) if (f.owner == null && level.getEntity(f.id) instanceof LivingEntity l) l.hurt(level.damageSources().mobAttack(b), 100000.0F);
            boolean loot = !level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(24.0D)).isEmpty();
            tick(level, m);
            check(out, "last side standing wins, creatures drop nothing", !MATCHES.containsKey(host) && ACTIVE.isEmpty() && !loot);
            check(out, "health back, bets paid to people offline", a.getHealth() == before && book.stakes.isEmpty()
                    && Objects.equals(book.debts.get(p1), 14) && Objects.equals(book.debts.get(p2), 7) && !book.debts.containsKey(p3));
        } catch (RuntimeException e) {
            out.add("FAIL arena: " + e);
            com.mojang.logging.LogUtils.getLogger().warn("[FRIENDS] arena", e);
        } finally {
            MATCHES.remove(host);
            for (Fighter f : m.fighters) ACTIVE.remove(f.id);
            book.stakes.removeIf(s -> s.arena.equals(host));
            for (UUID id : List.of(host, p1, p2, p3)) book.debts.remove(id);
            book.setDirty();
            for (Entity e : made) if (e != null) e.discard();
        }
        return out;
    }

    /** Development: {@code guards} guards of {@code owner} against creatures, started now. */
    static void testMatch(ServerLevel level, BlockPos at, UUID owner, List<Guard> guards, EntityType<?> type, int n) {
        Match m = new Match(new Site(owner, level.dimension().location().toString(), at, 12));
        for (Guard g : guards) m.fighters.add(new Fighter(g.getUUID(), RED, owner));
        m.creature = type;
        m.creatures = n;
        MATCHES.put(owner, m);
        begin(level, m);
    }

    /** "red/blue" still standing, or "" once it is over. */
    static String testState(UUID owner) {
        Match m = MATCHES.get(owner);
        return m == null ? "" : m.count(RED) + "/" + m.count(BLUE);
    }

    private static Guard guard(ServerLevel level, BlockPos pos, UUID owner, List<Entity> made) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, pos, MobSpawnType.COMMAND);
        g.setOwnerId(owner);
        made.add(g);
        return g;
    }

    private static void check(List<String> out, String what, boolean ok) {
        out.add((ok ? "PASS" : "FAIL") + " arena: " + what);
    }
}
