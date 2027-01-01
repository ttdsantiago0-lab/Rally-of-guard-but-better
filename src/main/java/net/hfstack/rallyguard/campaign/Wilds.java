package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 2027-01-01 (David: "puede que alguien no construya HQ y aún debería poder encontrarse con facciones"): the bands of the open
 * country. From the third day on, whoever travels finds them ahead, 180 to 320 blocks away: a record until somebody comes near,
 * like all of them. Nobody is told in a menu: a column of smoke by day, a horn at dawn and at dusk, a patrol that crosses the
 * road - the hostile ones only see those who let themselves be seen from close -, two bands fighting, or a peddler who has
 * heard things. Nothing of
 * this happens near where somebody lives.
 */
public final class Wilds {
    private static final int AWAY = 250, APART = 600, PARTIES_AT_ONCE = 2;
    private static final long REST = 9000L, LASTS = 3600L;

    static final class Party {
        ServerLevel level;
        @Nullable
        Bands.Band band;
        UUID player, trader;
        final Set<UUID> men = new LinkedHashSet<>();
        Vec3 to, last;
        long until;
        boolean hailed, turned;
        /** The rivals they have met: they fight it out. */
        @Nullable
        Party foe;
    }

    static final List<Party> PARTIES = new ArrayList<>();
    private static final Map<UUID, Vec3> WAS = new HashMap<>();
    private static final Map<UUID, Long> NEXT = new HashMap<>();
    private static final Map<UUID, Long> HEARD = new HashMap<>();

    static boolean awake(long day) {
        return RallyConfig.on(RallyConfig.WILDS) && day >= RallyConfig.i(RallyConfig.FIRST_DAY, 2);
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        int t = server.getTickCount();
        if (t % 20 != 11 || !RallyConfig.on(RallyConfig.BANDS)) return;
        for (Party x : List.copyOf(PARTIES)) step(x);
        ServerLevel level = server.overworld();
        long day = level.getDayTime() / 24000L;
        Bands.Book book = Bands.Book.get(level);
        for (ServerPlayer p : List.copyOf(level.players())) {
            if (p.isSpectator()) continue;
            if (t % 40 == 11) smoke(level, book, p);
            if (t % 200 == 11) horn(level, book, p, level.getDayTime());
            if (t % 1200 == 11 && awake(day)) travel(level, book, p.getUUID(), p, p.position());
        }
    }

    // ==== Who travels finds somebody ====

    /** Once a minute for each player. The band found or met, or null. */
    @Nullable
    static Bands.Band travel(ServerLevel level, Bands.Book book, UUID id, @Nullable ServerPlayer p, Vec3 at) {
        Vec3 was = WAS.put(id, at);
        if (was == null || home(level, book, at)) return null;
        Vec3 way = at.subtract(was).multiply(1, 0, 1);
        boolean walks = way.length() > 50.0D;
        if (Bands.around(level, book, at, APART).isEmpty() && Bands.around(level, book, at, 1000.0D).size() < 3 && level.random.nextFloat() < 0.35F && Bands.room(level, book)) {
            BlockPos q = Bands.site(level, at, walks ? way.normalize() : null, 180, 320);
            if (q != null) return Bands.create(level, q, Bands.next(Bands.around(level, book, at, 1200.0D).stream().map(b -> b.kind).toList(), level.random), Bands.culture(level, q));
        }
        if (!walks || p == null || !RallyConfig.on(RallyConfig.ENCOUNTERS) || PARTIES.size() >= PARTIES_AT_ONCE || NEXT.getOrDefault(id, 0L) > level.getGameTime() || level.random.nextFloat() >= 0.3F) return null;
        int what = level.random.nextInt(6);
        Party x = what == 0 && PARTIES.isEmpty() ? skirmish(level, book, p, way.normalize()) : null;
        if (x == null) x = what < 3 ? peddler(level, book, p, way.normalize()) : patrol(level, book, p, way.normalize());
        if (x == null) return null;
        NEXT.put(id, level.getGameTime() + REST);
        return x.band;
    }

    /** Near where anybody lives nothing of this happens. */
    private static boolean home(ServerLevel level, Bands.Book book, Vec3 at) {
        String dim = Kit.dimension(level);
        return HqRegistry.get(level).all().stream().anyMatch(h -> h.dimension.equals(dim) && Kit.flat(at, Vec3.atCenterOf(h.pos)) < AWAY)
                || book.homes.values().stream().anyMatch(h -> h.dimension().equals(dim) && Kit.flat(at, Vec3.atCenterOf(h.pos())) < AWAY)
                || net.hfstack.rallyguard.compat.Claims.of(level, BlockPos.containing(at)) != null;
    }

    /** Ahead, out of sight if the land allows it. */
    @Nullable
    private static BlockPos ahead(ServerLevel level, ServerPlayer p, Vec3 way) {
        for (int i = 0; i < 14; i++) {
            Vec3 v = way.yRot((level.random.nextFloat() - 0.5F) * 1.6F).scale(50.0D + level.random.nextInt(18));
            BlockPos q = BlockPos.containing(p.getX() + v.x, p.getY(), p.getZ() + v.z);
            if (!level.isPositionEntityTicking(q) || (q = Kit.ground(level, q.getX(), q.getZ())) == null || Math.abs(q.getY() - p.getY()) > 24) continue;
            boolean seen = level.clip(new ClipContext(p.getEyePosition(), Vec3.atBottomCenterOf(q).add(0.0D, 1.6D, 0.0D), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS;
            if (!seen || i >= 9) return q;
        }
        return null;
    }

    @Nullable
    static Party patrol(ServerLevel level, Bands.Book book, ServerPlayer p, Vec3 way) {
        Bands.Band b = Bands.around(level, book, p.position(), 900.0D).stream().min(Comparator.comparingDouble(x -> x.pos.distSqr(p.blockPosition()))).orElse(null);
        BlockPos at = b == null ? null : ahead(level, p, way);
        if (at == null) return null;
        // two people; four if whoever they meet doesn't travel alone
        long with = level.getEntitiesOfClass(Guard.class, p.getBoundingBox().inflate(32.0D), g -> GuardOwnership.isOwnedBy(g, p.getUUID())).size();
        Party x = party(level, b, p, at, with >= 3 ? 4 : 2);
        // across the road, not straight at anybody
        Vec3 side = p.position().add(way.scale(20.0D)).add(way.yRot((float) Math.PI / 2.0F * (level.random.nextBoolean() ? 1.0F : -1.0F)).scale(18.0D));
        x.to = side;
        return x;
    }

    /** Two bands of different kinds that run into each other: whoever passes by can watch, help or go round. */
    @Nullable
    static Party skirmish(ServerLevel level, Bands.Book book, ServerPlayer p, Vec3 way) {
        List<Bands.Band> near = new ArrayList<>(Bands.around(level, book, p.position(), 900.0D));
        near.sort(Comparator.comparingDouble(b -> b.pos.distSqr(p.blockPosition())));
        Bands.Band one = near.isEmpty() ? null : near.getFirst(), other = near.stream().filter(b -> one != null && b.kind != one.kind).findFirst().orElse(null);
        BlockPos at = other == null ? null : ahead(level, p, way);
        if (at == null) return null;
        Vec3 side = way.yRot((float) Math.PI / 2.0F).scale(16.0D);
        BlockPos over = BlockPos.containing(at.getX() + side.x, at.getY(), at.getZ() + side.z);
        if (!level.isPositionEntityTicking(over) || (over = Kit.ground(level, over.getX(), over.getZ())) == null) return null;
        Party x = party(level, one, p, at, 3), y = party(level, other, p, over, 3);
        x.foe = y;
        y.foe = x;
        x.to = Vec3.atBottomCenterOf(over);
        y.to = Vec3.atBottomCenterOf(at);
        return x;
    }

    /** A peddler, with two of the nearest peaceful militia if there is one. */
    @Nullable
    static Party peddler(ServerLevel level, Bands.Book book, ServerPlayer p, Vec3 way) {
        BlockPos at = ahead(level, p, way);
        if (at == null) return null;
        long now = level.getGameTime();
        Bands.Band b = Bands.around(level, book, p.position(), 1500.0D).stream().filter(x -> x.kind == Bands.Kind.MILITIA && !Bands.hostileTo(book, x, p.getUUID(), now)).findFirst().orElse(null);
        WanderingTrader t = EntityType.WANDERING_TRADER.spawn(level, at, MobSpawnType.EVENT);
        if (t == null) return null;
        t.setCustomName(Kit.text("wilds.peddler"));
        t.setDespawnDelay((int) LASTS * 2);
        t.getOffers().add(new MerchantOffer(new ItemCost(Items.EMERALD, 10), new ItemStack(ModItems.TRIBUTE.get()), 7, 0, 0.0F));
        t.getOffers().add(new MerchantOffer(new ItemCost(ModItems.TRIBUTE.get(), 1), new ItemStack(Items.EMERALD, 6), 7, 0, 0.0F));
        t.getOffers().add(new MerchantOffer(new ItemCost(Items.EMERALD, 1), new ItemStack(Items.ARROW, 16), 8, 0, 0.0F));
        t.getOffers().add(new MerchantOffer(new ItemCost(Items.EMERALD, 1), new ItemStack(Items.BREAD, 6), 8, 0, 0.0F));
        Party x = party(level, b, p, at, b == null ? 0 : 2);
        x.trader = t.getUUID();
        x.to = p.position().add(way.scale(10.0D));
        t.setWanderTarget(BlockPos.containing(x.to));
        return x;
    }

    private static Party party(ServerLevel level, @Nullable Bands.Band b, ServerPlayer p, BlockPos at, int men) {
        Party x = new Party();
        x.level = level;
        x.band = b;
        x.player = p.getUUID();
        x.until = level.getGameTime() + LASTS;
        for (int i = 0; i < men && b != null; i++) {
            BlockPos q = Kit.ground(level, at.getX() + 2 * (i % 2) + 1, at.getZ() + 2 * (i / 2) + 1);
            Guard g = Bands.soldier(level, b, q == null ? at : q, 0, i + 2, true);
            if (g != null) x.men.add(g.getUUID());
        }
        PARTIES.add(x);
        return x;
    }

    /** Every second: they walk, and see what there is to see. */
    static void step(Party x) {
        ServerLevel level = x.level;
        List<Guard> men = x.men.stream().map(level::getEntity).filter(e -> e instanceof Guard g && g.isAlive()).map(e -> (Guard) e).toList();
        WanderingTrader t = x.trader != null && level.getEntity(x.trader) instanceof WanderingTrader w && w.isAlive() ? w : null;
        Vec3 at = t != null ? t.position() : men.isEmpty() ? null : men.getFirst().position();
        if (at != null) x.last = at;
        long now = level.getGameTime();
        double near = at == null ? 0.0D : Kit.nearestPlayer(level, at);
        boolean fights = men.stream().anyMatch(g -> g.getTarget() != null);
        if (at == null || near > 110.0D || now > x.until && !fights && near > 32.0D || now > x.until + LASTS) {
            PARTIES.remove(x);
            for (Guard g : men) Bands.leave(g);
            if (t != null && (near > 110.0D || now > x.until)) t.discard();
            if (at == null && x.trader == null && x.last != null && level.isPositionEntityTicking(BlockPos.containing(x.last)) && x.band != null && !x.band.placed && Bands.byId(level, x.band.id) != null) { // none came back; those left behind in an unloaded chunk did
                x.band.power = Math.max(3, x.band.power - 1);
                Bands.dirty(level);
            }
            return;
        }
        ServerPlayer p = Kit.player(level.getServer(), x.player);
        if (!x.hailed && p != null && p.level() == level && Kit.flat(p.position(), at) < (t != null ? 14.0D : 44.0D)) hail(x, p, t, at);
        for (Guard g : men) {
            Bands.engage(level, x.band, g, 16.0D); // one can let them go by
            if (g.getTarget() != null) continue;
            if (x.foe != null) {
                Guard enemy = x.foe.men.stream().map(level::getEntity).filter(e -> e instanceof Guard o && o.isAlive() && o.distanceTo(g) < 32.0F).map(e -> (Guard) e).min(Comparator.comparingDouble(g::distanceToSqr)).orElse(null);
                if (enemy != null) {
                    CommandTargeting.issue(g, enemy);
                    continue;
                }
            }
            if (t != null) {
                if (g.distanceToSqr(t) > 25.0D) GuardModes.postAndMove(g, t.position().add(1.5D, 0.0D, 1.5D), 0.9D);
            } else if (now / 20L % 3 == 0) walk(level, g, x.to);
        }
        if (t == null && !x.turned && Kit.flat(at, x.to) < 8.0D) { // and back to their own
            x.turned = true;
            x.to = Vec3.atCenterOf(x.band.pos);
        }
    }

    private static void walk(ServerLevel level, Guard g, Vec3 to) {
        Vec3 way = to.subtract(g.position()).multiply(1, 0, 1), next = way.length() > 20.0D ? g.position().add(way.normalize().scale(20.0D)) : to;
        BlockPos f = level.isPositionEntityTicking(BlockPos.containing(next)) ? Kit.ground(level, next.x, next.z) : null;
        if (f != null) GuardModes.postAndMove(g, Vec3.atBottomCenterOf(f), 0.8D);
    }

    private static void hail(Party x, ServerPlayer p, @Nullable WanderingTrader t, Vec3 at) {
        x.hailed = true;
        if (t != null) {
            Component what = Bands.rumour(p);
            p.sendSystemMessage(Component.literal("<").append(t.getDisplayName()).append("> ").append(what == null ? Kit.text("wilds.quiet") : what).withStyle(ChatFormatting.ITALIC));
            return;
        }
        if (x.foe != null) {
            x.foe.hailed = true;
            p.sendSystemMessage(Kit.text("wilds.skirmish", x.band.name, x.foe.band.name, Kit.heading(p.position(), at)).withStyle(ChatFormatting.GOLD));
            return;
        }
        if (Bands.hostileTo(Bands.Book.get(x.level), x.band, p.getUUID(), x.level.getServer().overworld().getGameTime())) {
            x.level.playSound(null, BlockPos.containing(at), SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(Math.floorMod(x.band.id.hashCode(), 4)).value(), SoundSource.HOSTILE, 3.0F, 1.0F);
            p.sendSystemMessage(Kit.text("wilds.patrol", x.band.name, Kit.heading(p.position(), at)).withStyle(ChatFormatting.RED));
        } else {
            Bands.learn(x.level, x.band, p.getUUID());
            p.sendSystemMessage(Component.literal("<" + x.band.name + "> ").append(Kit.text("wilds.greet", Kit.heading(p.position(), Vec3.atCenterOf(x.band.pos)))).withStyle(ChatFormatting.ITALIC));
        }
    }

    // ==== What is seen and heard of them from far ====

    /** Smoke over a camp, by day, from 70 to 200 blocks away. */
    private static void smoke(ServerLevel level, Bands.Book book, ServerPlayer p) {
        if (Watch.night(level)) return;
        for (Bands.Band b : book.bands.values()) {
            double d = Kit.flat(p.position(), Vec3.atCenterOf(b.pos));
            if (b.parent != null || d < 70.0D || d > 200.0D || !b.dimension.equals(Kit.dimension(level)) || !level.isLoaded(b.pos)) continue;
            BlockPos q = Kit.ground(level, b.pos.getX(), b.pos.getZ());
            if (q == null) continue;
            for (int i = 0; i < 3; i++) level.sendParticles(p, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, q.getX() + 0.5D, q.getY() + 4.0D + i * 3.0D, q.getZ() + 0.5D, 0, 0.0D, 0.08D, 0.0D, 1.0D);
        }
    }

    /** A horn far off, at dawn and at dusk, from a camp this player doesn't know. */
    @Nullable
    static Bands.Band horn(ServerLevel level, Bands.Book book, ServerPlayer p, long time) {
        long t = time % 24000L, half = time / 12000L;
        if (t % 12000L < 300L || t % 12000L > 1500L || HEARD.getOrDefault(p.getUUID(), -1L) == half) return null;
        Bands.Band b = Bands.around(level, book, p.position(), 450.0D).stream().filter(x -> !x.known.contains(p.getUUID()) && Kit.flat(p.position(), Vec3.atCenterOf(x.pos)) > 90.0D)
                .min(Comparator.comparingDouble(x -> x.pos.distSqr(p.blockPosition()))).orElse(null);
        if (b == null) return null;
        HEARD.put(p.getUUID(), half);
        Vec3 from = p.position().add(Vec3.atCenterOf(b.pos).subtract(p.position()).multiply(1, 0, 1).normalize().scale(14.0D));
        if (p.connection != null) p.connection.send(new ClientboundSoundPacket(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(Math.floorMod(b.id.hashCode(), 4)), SoundSource.AMBIENT, from.x, p.getY(), from.z, 0.6F, 0.85F, level.random.nextLong()));
        p.sendSystemMessage(Kit.text("wilds.horn", Kit.heading(p.position(), Vec3.atCenterOf(b.pos))).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        return b;
    }

    static boolean has(UUID guard) {
        return PARTIES.stream().anyMatch(x -> x.men.contains(guard));
    }

    static void clear() {
        for (Party x : PARTIES) {
            for (UUID id : x.men) if (x.level.getEntity(id) instanceof Guard g) Bands.leave(g);
            if (x.trader != null && x.level.getEntity(x.trader) instanceof WanderingTrader t) t.discard();
        }
        PARTIES.clear();
        WAS.clear();
        NEXT.clear();
        HEARD.clear();
    }
}
