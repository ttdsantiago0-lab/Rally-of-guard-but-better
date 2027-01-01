package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.compat.Claims;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2027-01-01 (David: "tampoco quiero que obligatoriamente toda base alguna vez sea raideada, pero quizá si está muy expuesta,
 * es muy grande o así"): how much a base calls for a raid, from 0 to 100, and why. What can be seen from outside makes it
 * attractive - size, wealth, lights, height -; a base with little of that is <b>never</b> raided, whoever lives near. Then
 * the neighbours count: how close the nearest enemies are, what they think of its owner, whether it went well for them
 * before. Walls, guards, allies and being out of sight take away. Everything is read from loaded chunks, a sample of the
 * ground every {@value #STEP} blocks, and only in the morning or when somebody asks.
 */
final class Exposure {
    static final int LOW = 25, HIGH = 55, WORTH = 18;
    private static final int R = 48, STEP = 3, NEAR = 1000;
    private static final long FRESH = 1200L;

    /** Where somebody lives: their headquarters or, without one, the bed they wake up in. */
    record Base(BlockPos pos, boolean hq) {
    }

    /** {@code why}: what weighs and how much, the heaviest first; {@code walls}: in which of 16 directions there is one. */
    record Report(int score, int pull, List<Map.Entry<String, Integer>> why, boolean[] walls, long at) {
        /** 0 nobody would bother, 1 perhaps, 2 sooner or later. */
        int level() {
            return score < LOW ? 0 : score < HIGH ? 1 : 2;
        }

        /** Percent each morning: nothing below {@link #LOW}, the configured chance half way up, twice that at the top. */
        double chance() {
            int set = RallyConfig.i(RallyConfig.RAID_CHANCE, 25);
            return score < LOW || set <= 0 ? 0.0D : set * 2.0D * (score - LOW + 2) / (102.0D - LOW);
        }

        /** The two heaviest reasons, those that explain the answer first. */
        List<String> reasons() {
            List<String> out = new ArrayList<>(why.stream().filter(e -> level() == 0 ? e.getValue() < 0 : e.getValue() > 0).map(Map.Entry::getKey).limit(2).toList());
            for (Map.Entry<String, Integer> e : why) if (out.size() < 2 && !out.contains(e.getKey()) && e.getValue() != 0) out.add(e.getKey());
            return out;
        }
    }

    private static final Map<UUID, Report> LAST = new HashMap<>();

    private Exposure() {
    }

    @Nullable
    static Base base(ServerLevel level, ServerPlayer p) {
        HqRegistry.Hq h = HqRegistry.get(level).ownedBy(p.getUUID()).stream().filter(x -> x.dimension.equals(Kit.dimension(level))).findFirst().orElse(null);
        if (h != null) return new Base(h.pos, true);
        return p.getRespawnPosition() != null && p.getRespawnDimension() == level.dimension() ? new Base(p.getRespawnPosition(), false) : null;
    }

    /** The last look at it, if it is recent or the place isn't loaded; null if nobody has ever seen it. */
    @Nullable
    static Report of(ServerLevel level, UUID owner, Base base, boolean now) {
        Report r = LAST.get(owner);
        if (!level.isPositionEntityTicking(base.pos)) return r;
        if (!now && r != null && Math.abs(level.getGameTime() - r.at) < FRESH) return r;
        r = look(level, owner, base.pos);
        LAST.put(owner, r);
        return r;
    }

    static boolean built(BlockState s) {
        return !Grand.natural(s) || s.hasBlockEntity() || s.is(Tags.Blocks.COBBLESTONES);
    }

    private static boolean buried(BlockState roof) {
        return !built(roof) && !roof.is(net.minecraft.tags.BlockTags.LOGS);
    }

    /** The first thing above the ground, or what closes the sky over it. */
    private static int top(ServerLevel level, int x, int z) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    static Report look(ServerLevel level, UUID owner, BlockPos c) {
        Map<String, Integer> why = new HashMap<>();
        int made = 0, lit = 0, tallest = 0;
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        List<Integer> ground = new ArrayList<>();
        int highest = Integer.MIN_VALUE;
        for (int x = -R; x <= R; x += STEP) for (int z = -R; z <= R; z += STEP) {
            q.set(c.getX() + x, c.getY(), c.getZ() + z);
            if (!level.isLoaded(q)) continue;
            int y = top(level, q.getX(), q.getZ());
            if (level.getBrightness(LightLayer.BLOCK, q.setY(y)) >= 8) lit++;
            if (built(level.getBlockState(q.setY(y - 1))) || built(level.getBlockState(q.setY(y)))) {
                made++;
                highest = Math.max(highest, y);
            } else ground.add(y);
        }
        if (made > 0 && !ground.isEmpty()) {
            ground.sort(Comparator.naturalOrder());
            tallest = highest - ground.get(ground.size() / 2);
        }
        int claimed = 0;
        if (Claims.installed()) for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) if (owner.equals(Claims.of(level, c.offset(x * 16, 0, z * 16)))) claimed++;
        int[] goods = goods(level, owner, c);

        // what is seen from outside
        int under = top(level, c.getX(), c.getZ()) - c.getY();
        boolean hidden = under >= 5 && buried(level.getBlockState(new BlockPos(c.getX(), c.getY() + under - 1, c.getZ()))); // earth or rock over their heads
        double seen = hidden ? 0.35D : 1.0D;
        int size = (int) Math.round(seen * Math.min(35.0D, made * STEP * STEP / 30.0D + Math.max(0, claimed - 4) * 0.5D));
        int wealth = (int) Math.round(seen * Math.min(28.0D, goods[0] / 4.0D + goods[1] / 3.0D));
        int light = (int) Math.round(seen * Math.min(12.0D, lit * 0.4D)), height = (int) Math.round(seen * Math.clamp((tallest - 8) * 0.8D, 0.0D, 10.0D));
        int pull = size + wealth + light + height;
        why.put("size", size);
        why.put("wealth", wealth);
        why.put("light", light);
        why.put("height", height);

        // who lives around
        long now = level.getServer().overworld().getGameTime();
        Bands.Book book = Bands.Book.get(level);
        Bands.Band near = Bands.within(level, Vec3.atCenterOf(c), NEAR).stream().filter(b -> b.parent == null && b.kind != Bands.Kind.MILITIA && b.hostileTo(owner, now)).min(Comparator.comparingDouble(b -> b.pos.distSqr(c))).orElse(null);
        if (near != null) {
            why.put("near", (int) Math.round(18.0D * (1.0D - Kit.flat(Vec3.atCenterOf(c), Vec3.atCenterOf(near.pos)) / NEAR)));
            int fame = Diplomacy.fame(level, owner, near.culture);
            if (fame < 0) why.put("hated", Math.min(15, -fame / 6));
            else if (fame > 5) why.put("liked", -Math.min(20, fame / 4));
        }
        int[] past = book.record.getOrDefault(owner, new int[2]); // beaten, sacked
        if (past[1] > 0) why.put("sacked", Math.min(16, past[1] * 8));
        if (past[0] > 0) why.put("beaten", -Math.min(18, past[0] * 5));

        // what keeps them away
        boolean[] walls = walls(level, c);
        int closed = 0;
        for (boolean w : walls) if (w) closed++;
        why.put("walls", -(int) Math.round(25.0D * closed / walls.length));
        double might = 0.0D;
        for (Guard g : GuardStanceHandler.loaded(level.dimension())) if (g.isAlive() && GuardOwnership.isOwnedBy(g, owner) && Kit.flat(g.position(), Vec3.atCenterOf(c)) < 64.0D) might += 1.0D + 0.4D * Veterancy.rank(g);
        why.put("guards", -(int) Math.round(Math.min(25.0D, might * 1.5D)));
        if (hidden) why.put("hidden", -20);
        if (book.bands.values().stream().anyMatch(b -> b.ally.getOrDefault(owner, 0L) > now)) why.put("ally", -10);

        int score = Math.clamp(why.values().stream().mapToInt(Integer::intValue).sum(), 0, 100);
        if (pull < WORTH) { // there is nothing there worth the walk, whoever lives near
            score = Math.min(score, LOW - 1);
            why.put("small", -40);
            if (wealth < 6) why.put("poor", -30);
        }
        if (near == null) {
            score = Math.min(score, LOW - 1);
            why.put("alone", -50);
        }
        List<Map.Entry<String, Integer>> order = new ArrayList<>(why.entrySet().stream().filter(e -> e.getValue() != 0).map(e -> Map.entry(e.getKey(), e.getValue())).toList());
        order.sort(Comparator.comparingInt((Map.Entry<String, Integer> e) -> -Math.abs(e.getValue())).thenComparing(Map.Entry::getKey));
        return new Report(score, pull, order, walls, level.getGameTime());
    }

    /** What is in the chests around (and in its owner's market), and how many there are. Chests nobody has opened yet stay that way. */
    private static int[] goods(ServerLevel level, UUID owner, BlockPos c) {
        int worth = 0, chests = 0;
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            LevelChunk chunk = level.getChunkSource().getChunkNow((c.getX() >> 4) + x, (c.getZ() >> 4) + z);
            if (chunk == null) continue;
            for (BlockEntity e : chunk.getBlockEntities().values()) {
                if (!(e instanceof BaseContainerBlockEntity box) || Math.abs(e.getBlockPos().getY() - c.getY()) > 48 || box instanceof RandomizableContainerBlockEntity r && r.getLootTable() != null) continue;
                chests++;
                for (int i = 0; i < box.getContainerSize(); i++) worth += value(box.getItem(i));
            }
        }
        for (Markets.Market m : Markets.Book.get(level).all()) if (m.dimension.equals(Kit.dimension(level)) && m.pos.closerThan(c, 64.0D)) worth += m.reserve(owner);
        return new int[]{worth, chests};
    }

    private static int value(ItemStack s) {
        if (s.isEmpty()) return 0;
        int each = s.is(ModItems.TRIBUTE.get()) || s.is(Items.DIAMOND) || s.is(Items.EMERALD_BLOCK) ? 1 : s.is(Items.NETHERITE_INGOT) || s.is(Items.DIAMOND_BLOCK) ? 9 : s.is(Items.GOLD_BLOCK) ? 2 : 0;
        return each > 0 ? each * s.getCount() : s.is(Items.GOLD_INGOT) || s.is(Items.EMERALD) ? s.getCount() / 4 : 0;
    }

    /** In which of 16 directions (0 is south, as the game counts) something three blocks high stands between it and the country: higher than the ground on both sides, so a house alone isn't a wall. */
    static boolean[] walls(ServerLevel level, BlockPos c) {
        boolean[] out = new boolean[16];
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2.0D * i / 16, dx = -Math.sin(a), dz = Math.cos(a);
            for (int r = 8; r <= R && !out[i]; r++) {
                int x = c.getX() + (int) Math.round(dx * r), z = c.getZ() + (int) Math.round(dz * r);
                if (!level.isLoaded(new BlockPos(x, c.getY(), z))) break;
                int y = top(level, x, z);
                if (!built(level.getBlockState(new BlockPos(x, y - 1, z)))) continue;
                out[i] = y - top(level, c.getX() + (int) Math.round(dx * (r + 4)), c.getZ() + (int) Math.round(dz * (r + 4))) >= 3
                        && y - top(level, c.getX() + (int) Math.round(dx * (r - 4)), c.getZ() + (int) Math.round(dz * (r - 4))) >= 2;
            }
        }
        return out;
    }

    /** Where a scout would tell them to come from, as a direction from the base: no wall (nobody climbs one), few guards, and the nearer to {@code dir} the better. */
    static Vec3 weakest(ServerLevel level, UUID owner, BlockPos c, Vec3 dir) {
        boolean[] walls = walls(level, c);
        List<Guard> men = level.getEntitiesOfClass(Guard.class, new net.minecraft.world.phys.AABB(c).inflate(R), g -> g.isAlive() && GuardOwnership.isOwnedBy(g, owner));
        Vec3 best = dir;
        double least = Double.MAX_VALUE;
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2.0D * i / 16;
            Vec3 v = new Vec3(-Math.sin(a), 0.0D, Math.cos(a));
            BlockPos at = BlockPos.containing(c.getX() + v.x * 48.0D, c.getY(), c.getZ() + v.z * 48.0D);
            if (!level.isPositionEntityTicking(at) || Kit.ground(level, at.getX(), at.getZ()) == null) continue; // water
            double cost = (walls[i] ? 30.0D : 0.0D) + (1.0D - v.dot(dir));
            for (Guard g : men) {
                Vec3 to = g.position().subtract(Vec3.atCenterOf(c)).multiply(1, 0, 1);
                if (to.length() > 3.0D && to.normalize().dot(v) > 0.7D) cost += 1.5D;
            }
            if (cost < least) {
                least = cost;
                best = v;
            }
        }
        return best;
    }

    // ==== Told ====

    /** One line: how likely it is and the two main reasons. */
    static MutableComponent line(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        if (!RallyConfig.on(RallyConfig.BANDS)) return Kit.text("off").withStyle(ChatFormatting.GRAY);
        Base b = base(level, p);
        if (b == null) return Kit.text(p.getRespawnPosition() != null || !HqRegistry.get(level).ownedBy(p.getUUID()).isEmpty() ? "risk.far" : "risk.no_base").withStyle(ChatFormatting.GRAY);
        Report r = of(level, p.getUUID(), b, false);
        if (r == null) return Kit.text("risk.far").withStyle(ChatFormatting.GRAY);
        return Kit.text("risk.line", Kit.text("risk." + r.level()), because(r)).withStyle(r.level() == 0 ? ChatFormatting.GREEN : r.level() == 1 ? ChatFormatting.YELLOW : ChatFormatting.RED);
    }

    static MutableComponent because(Report r) {
        List<String> two = r.reasons();
        if (two.isEmpty()) return Kit.text("risk.why.small");
        MutableComponent a = Kit.text("risk.why." + two.getFirst());
        return two.size() == 1 ? a : Kit.text("risk.and", a, Kit.text("risk.why." + two.get(1)));
    }

    static void clear() {
        LAST.clear();
    }
}
