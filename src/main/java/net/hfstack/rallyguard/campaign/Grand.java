package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.faction.Culture;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * 2026-12-31: the two great works, {@code /obra coliseo} and {@code /obra mercado}. Drawn by code ({@link Coliseum},
 * {@link Bazaar}) in the stone of the country, raised layer by layer in a few seconds, only on natural ground: nothing
 * anybody built is ever touched, and the land has to be the player's to build on.
 */
public final class Grand {
    static final int FAST = 700;

    /** A drawing: blocks by position relative to the middle of the ground floor. */
    static final class Plan {
        final Map<BlockPos, BlockState> blocks = new HashMap<>();
        int reach;

        void set(int x, int y, int z, BlockState s) {
            blocks.put(new BlockPos(x, y, z), s);
        }

        void set(int x, int y, int z, Block b) {
            set(x, y, z, b.defaultBlockState());
        }

        BlockState at(int x, int y, int z) {
            return blocks.get(new BlockPos(x, y, z));
        }

        void box(int x0, int y0, int z0, int x1, int y1, int z1, Block b) {
            for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) set(x, y, z, b);
        }
    }

    private static final class Site {
        final ServerLevel level;
        final BlockPos base;
        final List<Map.Entry<BlockPos, BlockState>> todo;
        final Runnable done;
        int next;

        Site(ServerLevel level, BlockPos base, Plan plan, Runnable done) {
            this.level = level;
            this.base = base;
            this.done = done;
            todo = new ArrayList<>(plan.blocks.entrySet());
            todo.sort(Comparator.<Map.Entry<BlockPos, BlockState>>comparingInt(e -> e.getKey().getY()).thenComparingDouble(e -> Math.atan2(e.getKey().getZ(), e.getKey().getX())));
        }
    }

    private static final List<Site> SITES = new ArrayList<>();

    static boolean busy() {
        return !SITES.isEmpty();
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("obra").then(Commands.literal("coliseo").executes(c -> order(c, Work.AMPHITHEATRE)).then(Commands.literal("chico").executes(c -> order(c, Work.COLISEUM))))
                .then(Commands.literal("mercado").executes(c -> order(c, Work.BAZAAR)))
                .then(Commands.literal("aldea").executes(c -> order(c, Work.HAMLET)))
                .then(Commands.literal("muralla").executes(c -> RallyConfig.on(RallyConfig.WORKS) ? Walls.order(c.getSource().getPlayerOrException()) : Kit.fail(c.getSource().getPlayerOrException(), "off")))
                .then(Commands.literal("casa").then(Commands.argument("tipo", com.mojang.brigadier.arguments.StringArgumentType.word())
                        .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(Arrays.stream(Hamlet.House.values()).map(h -> h.name().toLowerCase(java.util.Locale.ROOT)), b)).executes(c -> order(c, Work.HOUSE)))));
    }

    enum Work {
        AMPHITHEATRE(Amphitheatre.REACH_X, Amphitheatre.REACH_Z, 128, 28), COLISEUM(Coliseum.REACH, Coliseum.REACH, 64, 14), BAZAAR(Bazaar.REACH, Bazaar.REACH, 24, 7),
        HAMLET(Hamlet.REACH, Hamlet.REACH, 96, 14), HOUSE(4, 4, 12, 1);

        final int rx, rz, emeralds, tribute;

        Work(int rx, int rz, int emeralds, int tribute) {
            this.rx = rx;
            this.rz = rz;
            this.emeralds = emeralds;
            this.tribute = tribute;
        }
    }

    private static int order(CommandContext<CommandSourceStack> c, Work w) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        if (!RallyConfig.on(RallyConfig.WORKS)) return Kit.fail(p, "off");
        ServerLevel level = p.serverLevel();
        var ahead = p.getDirection();
        BlockPos mid = p.blockPosition().relative(ahead, (ahead.getAxis() == net.minecraft.core.Direction.Axis.X ? w.rx : w.rz) + 3);
        int half = drawings(p, w.name().toLowerCase(java.util.Locale.ROOT)) ? 2 : 1, emeralds = w.emeralds / half, tribute = (w.tribute + half - 1) / half;
        Hamlet.House house = w == Work.HOUSE ? Arrays.stream(Hamlet.House.values()).filter(h -> h.name().equalsIgnoreCase(com.mojang.brigadier.arguments.StringArgumentType.getString(c, "tipo"))).findFirst().orElse(Hamlet.House.CASA) : null;
        for (int x = -w.rx - 6; x <= w.rx + 6; x += 8) for (int z = -w.rz - 6; z <= w.rz + 6; z += 8) if (!level.isLoaded(mid.offset(x, 0, z))) return Kit.fail(p, "work.far");
        Integer y = ground(level, mid, w.rx, w.rz);
        if (y == null) return Kit.fail(p, "work.uneven", w.rx * 2 + 1);
        BlockPos base = new BlockPos(mid.getX(), y, mid.getZ());
        BlockPos bad = built(level, base, w.rx, w.rz);
        if (bad != null) return Kit.fail(p, "work.built", bad.getX(), bad.getY(), bad.getZ());
        for (int x = -w.rx; x <= w.rx; x += w.rx) for (int z = -w.rz; z <= w.rz; z += w.rz) if (!allowed(level, p, base.offset(x, -1, z))) return Kit.fail(p, "protected");
        if (!charge(p, emeralds, tribute)) return Kit.fail(p, "work.poor", emeralds, tribute);
        if (w == Work.HOUSE) {
            UUID owner = p.getUUID();
            raise(level, base, Hamlet.house(Bands.culture(level, base), house, ahead.getOpposite()), () -> Hamlet.settle(level, base.relative(ahead.getOpposite(), 6), owner, house == Hamlet.House.ESTABLO ? 0 : house == Hamlet.House.CASA ? 2 : 1));
            return Kit.ok(p, "work.house");
        }
        raise(level, base, w, p.getUUID(), p.getGameProfile().getName());
        Chronicle.add(level, w == Work.BAZAAR ? "bazaar" : w == Work.HAMLET ? "hamlet" : "coliseum", p.getGameProfile().getName());
        return Kit.ok(p, w == Work.BAZAAR ? "work.bazaar" : w == Work.HAMLET ? "work.hamlet" : "work.coliseum");
    }

    /** With the drawings of it on you, half. */
    static boolean drawings(ServerPlayer p, String work) {
        return p.getInventory().hasAnyMatching(s -> s.getItem() instanceof net.hfstack.rallyguard.item.WorkPlanItem w && w.work.equals(work));
    }

    static boolean charge(ServerPlayer p, int emeralds, int tribute) {
        if (p.hasInfiniteMaterials()) return true;
        if (p.getInventory().countItem(Items.EMERALD) < emeralds || Kit.tribute(p) < tribute) return false;
        p.getInventory().clearOrCountMatchingItems(s -> s.is(Items.EMERALD), emeralds, p.inventoryMenu.getCraftSlots());
        Kit.pay(p, tribute);
        return true;
    }

    static void raise(ServerLevel level, BlockPos base, Plan plan, Runnable done) {
        roots(level, base, plan);
        SITES.add(new Site(level, base, plan, done));
    }

    static void raise(ServerLevel level, BlockPos base, Work w, UUID owner, String name) {
        Culture stone = Bands.culture(level, base);
        Plan plan = switch (w) {
            case AMPHITHEATRE -> Amphitheatre.draw(stone);
            case COLISEUM -> Coliseum.draw(stone);
            case BAZAAR -> Bazaar.draw(stone);
            case HAMLET, HOUSE -> Hamlet.draw(stone);
        };
        roots(level, base, plan);
        SITES.add(new Site(level, base, plan, () -> {
            switch (w) {
                case AMPHITHEATRE -> Amphitheatre.finish(level, base, owner);
                case COLISEUM -> Coliseum.finish(level, base, owner);
                case BAZAAR -> Bazaar.finish(level, base, owner, name);
                case HAMLET, HOUSE -> Hamlet.settle(level, base, owner, 8);
            }
        }));
    }

    /** The commonest height of the ground, when it varies little enough to build on. */
    private static Integer ground(ServerLevel level, BlockPos mid, int rx, int rz) {
        int[] h = new int[81];
        int n = 0;
        for (int i = -4; i <= 4; i++) for (int k = -4; k <= 4; k++) {
            int x = mid.getX() + i * rx / 5, z = mid.getZ() + k * rz / 5;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            while (y > level.getMinBuildHeight() + 1 && (level.getBlockState(new BlockPos(x, y - 1, z)).is(BlockTags.LOGS) || level.getBlockState(new BlockPos(x, y - 1, z)).is(BlockTags.LEAVES))) y--;
            h[n++] = y;
        }
        Arrays.sort(h);
        return h[74] - h[6] > 8 ? null : h[45];
    }

    static boolean natural(BlockState s) {
        return s.isAir() || s.canBeReplaced() || s.is(BlockTags.LEAVES) || s.is(BlockTags.LOGS) || s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.TERRACOTTA)
                || s.is(BlockTags.SNOW) || s.is(BlockTags.ICE) || s.is(BlockTags.FLOWERS) || s.is(BlockTags.SAPLINGS) || s.is(BlockTags.CROPS) || !s.getFluidState().isEmpty()
                || s.is(net.neoforged.neoforge.common.Tags.Blocks.ORES) || s.is(net.neoforged.neoforge.common.Tags.Blocks.SANDSTONE_BLOCKS) || s.is(net.neoforged.neoforge.common.Tags.Blocks.GRAVELS)
                || s.is(net.neoforged.neoforge.common.Tags.Blocks.OBSIDIANS) || s.is(net.neoforged.neoforge.common.Tags.Blocks.STONES) || s.is(net.neoforged.neoforge.common.Tags.Blocks.COBBLESTONES)
                || s.is(BlockTags.WALL_POST_OVERRIDE) || s.is(BlockTags.CAVE_VINES) || s.is(BlockTags.SWORD_EFFICIENT)
                || java.util.Set.of("clay", "calcite", "tuff", "dripstone_block", "pointed_dripstone", "moss_block", "moss_carpet", "cactus", "sugar_cane", "bamboo", "pumpkin", "melon", "mushroom_stem", "red_mushroom_block",
                "brown_mushroom_block", "bee_nest", "glow_lichen", "amethyst_block", "budding_amethyst", "smooth_basalt", "vine", "brown_mushroom", "red_mushroom", "azalea", "flowering_azalea", "spore_blossom")
                .contains(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath());
    }

    /** Something here that somebody made, or null. */
    private static BlockPos built(ServerLevel level, BlockPos base, int rx, int rz) {
        for (int x = -rx; x <= rx; x++) for (int z = -rz; z <= rz; z++) {
            int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, base.getX() + x, base.getZ() + z);
            for (int y = base.getY() - 8; y < Math.min(top, base.getY() + 20); y++) {
                BlockPos q = new BlockPos(base.getX() + x, y, base.getZ() + z);
                BlockState s = level.getBlockState(q);
                if (!natural(s) || s.hasBlockEntity() && !s.is(net.minecraft.world.level.block.Blocks.BEE_NEST)) return q;
            }
        }
        return null;
    }

    static boolean allowed(ServerLevel level, ServerPlayer p, BlockPos q) {
        return level.mayInteract(p, q) && !NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, q, level.getBlockState(q), p)).isCanceled();
    }

    /** Walls that would hang over a dip go down to the ground. */
    private static void roots(ServerLevel level, BlockPos base, Plan plan) {
        for (Map.Entry<BlockPos, BlockState> e : List.copyOf(plan.blocks.entrySet())) {
            if (e.getKey().getY() != -1 || e.getValue().isAir()) continue;
            for (int y = -2; y >= -8; y--) {
                BlockPos r = e.getKey().atY(y);
                if (plan.blocks.containsKey(r) || !level.getBlockState(base.offset(r)).getCollisionShape(level, base.offset(r)).isEmpty()) break;
                plan.blocks.put(r, net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState());
            }
        }
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        for (Site s : SITES.isEmpty() ? List.<Site>of() : List.copyOf(SITES)) work(s, FAST);
    }

    private static void work(Site s, int most) {
        BlockPos last = null;
        for (int i = 0; i < most && s.next < s.todo.size(); s.next++) {
            var e = s.todo.get(s.next);
            BlockPos q = s.base.offset(e.getKey());
            if (level(s, q).equals(e.getValue())) continue;
            s.level.setBlock(q, e.getValue(), 2 | 16);
            if (!e.getValue().isAir()) last = q;
            i++;
        }
        if (last != null && s.level.getGameTime() % 2 == 0) {
            s.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s.level.getBlockState(last)), last.getX() + 0.5D, last.getY() + 1.0D, last.getZ() + 0.5D, 12, 1.0D, 0.4D, 1.0D, 0.05D);
            s.level.playSound(null, last, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 1.5F, 0.7F + s.level.random.nextFloat() * 0.3F);
        }
        if (s.next < s.todo.size()) return;
        SITES.remove(s);
        // fences, bars and walls look at their neighbours once everything is there
        for (var e : s.todo) {
            if (!(e.getValue().getBlock() instanceof net.minecraft.world.level.block.CrossCollisionBlock) && !(e.getValue().getBlock() instanceof net.minecraft.world.level.block.WallBlock)
                    && !(e.getValue().getBlock() instanceof net.minecraft.world.level.block.StairBlock)) continue;
            BlockPos q = s.base.offset(e.getKey());
            BlockState now = s.level.getBlockState(q), then = Block.updateFromNeighbourShapes(now, s.level, q);
            if (then != now && !then.isAir()) s.level.setBlock(q, then, 2 | 16);
        }
        s.done.run();
    }

    private static BlockState level(Site s, BlockPos q) {
        return s.level.getBlockState(q);
    }

    /** Nothing half built: a server that stops finishes first. */
    @SubscribeEvent
    public void onStopping(ServerStoppingEvent event) {
        for (Site s : List.copyOf(SITES)) work(s, Integer.MAX_VALUE);
    }

    static void ring(double from, double to, int reach, Consumer<int[]> what) {
        for (int x = -reach; x <= reach; x++) for (int z = -reach; z <= reach; z++) {
            double r = Math.sqrt(x * x + z * z);
            if (r >= from && r < to) what.accept(new int[]{x, z});
        }
    }
}
