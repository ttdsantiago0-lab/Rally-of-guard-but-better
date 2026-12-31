package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.faction.Culture;
import net.hfstack.rallyguard.block.ModBlocks;
import net.hfstack.rallyguard.campaign.Grand.Plan;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.power.RelicItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.Optional;
import java.util.Random;
import java.util.UUID;

/**
 * 2026-12-31: the market as a place. An eight-sided square with a domed kiosk over the table, eight stalls with their awnings,
 * lamps and flower beds. Behind one stall's counter, under the rug, is another market: a smuggler who deals in relics, and
 * changes what he has every three days.
 */
public final class Bazaar {
    static final int REACH = 15;
    private static final int FLOOR = -6;
    private static final String SMUGGLER = "rallyguard:smuggler", SINCE = "rallyguard:stockDay";

    private static boolean inside(int x, int z, int r) {
        return Math.abs(x) <= r && Math.abs(z) <= r && Math.abs(x) + Math.abs(z) <= r * 14 / 10;
    }

    static Plan draw(Culture culture) {
        Stone s = Stone.of(culture);
        Plan p = new Plan();
        p.reach = REACH;
        for (int x = -REACH; x <= REACH; x++) for (int z = -REACH; z <= REACH; z++) {
            if (!inside(x, z, 14)) continue;
            for (int y = 0; y <= 13; y++) p.set(x, y, z, Blocks.AIR);
            boolean rim = !inside(x, z, 13);
            double r = Math.sqrt(x * x + z * z);
            Block b = rim ? s.trim() : x == 0 || z == 0 ? s.floor2() : Math.abs(r - 6.5D) < 0.55D || Math.abs(Math.abs(x) - Math.abs(z)) < 1 ? s.trim() : Math.floorMod(x + z, 2) == 0 ? s.floor() : s.wall();
            p.set(x, -1, z, b);
        }
        // the edge: low hedge between lamp posts, open on the four sides
        for (int x = -14; x <= 14; x++) for (int z = -14; z <= 14; z++) {
            if (!inside(x, z, 14) || inside(x, z, 13) || Math.abs(x) <= 2 || Math.abs(z) <= 2) continue;
            if (Math.floorMod(x * 3 + z, 5) == 0) {
                p.set(x, 0, z, s.trim());
                p.set(x, 1, z, s.fence());
                p.set(x, 2, z, s.fence());
                p.set(x, 3, z, s.light());
            } else p.set(x, 0, z, Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true));
        }
        for (int side = 0; side < 4; side++) arch(s, p, side);
        kiosk(s, p);
        // two stalls on each side of each way in
        int n = 0;
        for (int[] at : new int[][]{{9, 5}, {9, -5}, {-9, 5}, {-9, -5}, {5, 9}, {-5, 9}, {5, -9}, {-5, -9}}) stall(s, p, at[0], at[1], Math.abs(at[0]) > Math.abs(at[1]), n++);
        cellar(s, p);
        return p;
    }

    /** Two posts and a beam with a banner over each way in. */
    private static void arch(Stone s, Plan p, int side) {
        for (int v = -3; v <= 3; v++) {
            int x = side == 0 ? 14 : side == 1 ? -14 : v, z = side == 2 ? 14 : side == 3 ? -14 : v;
            Direction out = side == 0 ? Direction.EAST : side == 1 ? Direction.WEST : side == 2 ? Direction.SOUTH : Direction.NORTH;
            if (Math.abs(v) == 3) for (int y = 0; y <= 5; y++) p.set(x, y, z, y == 0 || y == 5 ? s.trim() : s.column());
            else {
                p.set(x, 5, z, s.wood());
                p.set(x, 6, z, Math.abs(v) <= 1 ? s.wood().defaultBlockState() : Stone.slab(s.woodSlab(), false));
                if (Math.abs(v) == 2) p.set(x, 4, z, Stone.stair(s.woodStairs(), side < 2 ? (v > 0 ? Direction.SOUTH : Direction.NORTH) : v > 0 ? Direction.EAST : Direction.WEST, true));
            }
            if (Math.abs(v) == 3) p.set(x, 6, z, s.light());
            if (v == 0) {
                p.set(x, 7, z, Stone.slab(s.woodSlab(), false));
                p.set(x + out.getStepX(), 5, z + out.getStepZ(), Blocks.YELLOW_WALL_BANNER.defaultBlockState().setValue(WallBannerBlock.FACING, out));
            }
        }
    }

    private static void kiosk(Stone s, Plan p) {
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            double r = Math.sqrt(x * x + z * z);
            if (r > 4.4D) continue;
            p.set(x, 0, z, r > 3.6D ? Stone.stair(s.trimStairs(), Stone.out(x, z).getOpposite(), false) : (r < 1.5D ? s.floor2() : s.floor()).defaultBlockState());
        }
        int[][] posts = {{3, 1}, {3, -1}, {-3, 1}, {-3, -1}, {1, 3}, {-1, 3}, {1, -3}, {-1, -3}};
        for (int[] c : posts) for (int y = 1; y <= 5; y++) p.set(c[0], y, c[1], y == 1 || y == 5 ? s.trim() : s.column());
        // a dome of copper, or of the country's wood where copper would look odd
        for (int y = 6; y <= 11; y++) {
            double r = y == 6 ? 4.7D : Math.sqrt(Math.max(0.0D, 4.3D * 4.3D - (y - 6.4D) * (y - 6.4D) * 1.15D));
            for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d > r || y > 6 && d < r - 1.35D && y < 10) continue;
                if (y == 6 && d < 2.6D) continue;
                p.set(x, y, z, y == 6 ? (d > 3.9D ? Stone.slab(s.trimSlab(), true) : s.trim().defaultBlockState()) : (Math.abs(x) == Math.abs(z) || x == 0 || z == 0 ? Blocks.WAXED_CUT_COPPER : Blocks.WAXED_OXIDIZED_CUT_COPPER).defaultBlockState());
            }
        }
        p.set(0, 11, 0, Blocks.GOLD_BLOCK);
        p.set(0, 12, 0, Blocks.LIGHTNING_ROD);
        for (int y = 9; y >= 7; y--) p.set(0, y, 0, Blocks.CHAIN);
        p.set(0, 6, 0, Blocks.CHAIN);
        p.set(0, 5, 0, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
        p.set(0, 1, 0, ModBlocks.MARKET.get()); // no owner from the drawing: finish() opens it
        p.set(2, 1, 2, Blocks.POTTED_BLUE_ORCHID);
        p.set(-2, 1, 2, Blocks.POTTED_RED_TULIP);
        p.set(2, 1, -2, Blocks.POTTED_CORNFLOWER);
        p.set(-2, 1, -2, Blocks.POTTED_ALLIUM);
    }

    private static final Block[][] GOODS = {{Blocks.MELON, Blocks.PUMPKIN}, {Blocks.HAY_BLOCK, Blocks.BARREL}, {Blocks.BARREL, Blocks.COMPOSTER}, {Blocks.LOOM, Blocks.WHITE_WOOL}, {Blocks.ANVIL, Blocks.GRINDSTONE},
            {Blocks.CAULDRON, Blocks.BREWING_STAND}, {Blocks.BOOKSHELF, Blocks.LECTERN}, {Blocks.DECORATED_POT, Blocks.FLOWER_POT}};
    private static final Block[] CLOTH = {Blocks.RED_WOOL, Blocks.YELLOW_WOOL, Blocks.GREEN_WOOL, Blocks.BLUE_WOOL, Blocks.ORANGE_WOOL, Blocks.PURPLE_WOOL, Blocks.CYAN_WOOL, Blocks.PINK_WOOL};
    private static final Block[] RUG = {Blocks.RED_CARPET, Blocks.YELLOW_CARPET, Blocks.GREEN_CARPET, Blocks.BLUE_CARPET, Blocks.ORANGE_CARPET, Blocks.PURPLE_CARPET, Blocks.CYAN_CARPET, Blocks.PINK_CARPET};

    /** Five wide, three deep, its counter towards the middle. {@code alongX}: it stands on the east or west side. */
    private static void stall(Stone s, Plan p, int cx, int cz, boolean alongX, int n) {
        int in = alongX ? -Integer.signum(cx) : -Integer.signum(cz); // towards the kiosk
        for (int a = -2; a <= 2; a++) for (int b = -1; b <= 2; b++) { // a along the counter, b away from it: -1 the counter's front
            int x = alongX ? cx - in * b : cx + a, z = alongX ? cz + a : cz - in * b;
            if (b == 2) { // the back wall, half height with goods on it
                p.set(x, 0, z, s.wood());
                p.set(x, 1, z, Math.abs(a) == 2 ? s.log() : s.fence());
                p.set(x, 2, z, Math.abs(a) == 2 ? s.log() : a == 0 ? s.light().defaultBlockState().getBlock() : Blocks.AIR);
                p.set(x, 3, z, s.log());
            } else if (b == 0 && Math.abs(a) < 2) {
                p.set(x, 0, z, a == 0 ? Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP) : Stone.slab(s.woodSlab(), true));
                if (a != 0) p.set(x, 1, z, a < 0 ? RUG[n] : Blocks.CANDLE);
            } else if (b == 0) for (int y = 0; y <= 2; y++) p.set(x, y, z, y == 0 ? s.log() : s.fence());
            else if (b == 1 && Math.abs(a) == 1) p.set(x, 0, z, GOODS[n][a < 0 ? 0 : 1]);
            else if (b == 1 && a == 0) p.set(x, 0, z, RUG[n]);
            // the awning slopes to the front in two colours
            int y = b == 2 ? 4 : b >= 0 ? 3 : 3;
            Block cloth = Math.floorMod(a, 2) == 0 ? CLOTH[n] : Blocks.WHITE_WOOL;
            if (b == -1) p.set(x, 2, z, Math.abs(a) <= 2 ? cloth : Blocks.AIR);
            else p.set(x, y, z, cloth);
        }
    }

    /** Under the purple stall's rug (the sixth). */
    private static void cellar(Stone s, Plan p) {
        int x = -5, z = 10; // behind its counter
        for (int i = -4; i <= 4; i++) for (int k = -3; k <= 5; k++) for (int y = FLOOR - 1; y <= FLOOR + 4; y++) {
            boolean shell = Math.abs(i) == 4 || k == -3 || k == 5 || y < FLOOR || y == FLOOR + 4;
            int bx = x + i, bz = z - 6 + k;
            p.set(bx, y, bz, shell ? (y < FLOOR ? s.wood() : s.dark()) : Math.abs(i) == 3 && (k == -2 || k == 1 || k == 4) ? s.log() : Blocks.AIR);
        }
        for (int y = FLOOR; y <= -2; y++) {
            p.set(x, y, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
            p.set(x, y, z + 1, s.dark());
            for (int i = -1; i <= 1; i += 2) p.set(x + i, y, z, s.dark());
            if (y >= FLOOR + 3) p.set(x, y, z - 1, s.dark());
            else p.set(x, y, z - 1, Blocks.AIR);
        }
        p.set(x, FLOOR - 1, z, s.wood());
        p.set(x, FLOOR - 1, z - 1, s.wood());
        p.set(x, -1, z, s.woodTrap(Direction.NORTH));
        int mz = z - 6;
        for (int i = -2; i <= 2; i++) p.set(x + i, FLOOR, mz, i == 0 ? Stone.slab(s.woodSlab(), true) : (Math.abs(i) == 2 ? Blocks.BARREL.defaultBlockState() : Stone.slab(s.woodSlab(), true)));
        for (int i = -2; i <= 2; i++) for (int k = 1; k <= 3; k++) p.set(x + i, FLOOR, mz + k, Math.abs(i) == 2 || k == 1 || k == 3 ? Blocks.PURPLE_CARPET : Blocks.BLACK_CARPET);
        p.set(x - 1, FLOOR + 1, mz, Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.CANDLES, 2).setValue(net.minecraft.world.level.block.CandleBlock.LIT, true));
        p.set(x + 1, FLOOR + 1, mz, Blocks.SKELETON_SKULL);
        for (int i = -2; i <= 2; i++) for (int y = 0; y < 3; y++) p.set(x + i, FLOOR + y, mz - 2, y == 2 ? Blocks.COBWEB : i == 0 ? Blocks.BOOKSHELF : y == 0 ? Blocks.BARREL : Blocks.CHISELED_BOOKSHELF);
        for (int i = -1; i <= 1; i++) p.set(x + i, FLOOR + 2, mz - 2, Blocks.AIR);
        p.set(x, FLOOR + 3, mz + 2, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        p.set(x, FLOOR + 3, mz - 1, Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
    }

    static void finish(ServerLevel level, BlockPos base, UUID owner, String name) {
        BlockPos table = base.above();
        Markets.open(level, table, owner, name);
        smuggler(level, base.offset(-5, FLOOR, 3));
        Kit.tell(level.getServer(), owner, Kit.text("work.bazaar_done").withStyle(ChatFormatting.GOLD));
        Kit.tell(level.getServer(), owner, Kit.text("work.bazaar_secret").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
    }

    static WanderingTrader smuggler(ServerLevel level, BlockPos at) {
        WanderingTrader t = EntityType.WANDERING_TRADER.spawn(level, at, MobSpawnType.EVENT);
        if (t == null) return null;
        t.setDespawnDelay(0); // he lives here
        t.setNoAi(true);
        t.setInvulnerable(true);
        t.setPersistenceRequired();
        t.setCustomName(Kit.text("smuggler").withStyle(ChatFormatting.DARK_PURPLE));
        t.getPersistentData().putBoolean(SMUGGLER, true);
        t.setYRot(0.0F);
        t.setYHeadRot(0.0F);
        stock(level, t);
        return t;
    }

    private static void sell(MerchantOffers o, int tribute, int emeralds, Item what, int n, int times) {
        ItemCost first = tribute > 0 ? new ItemCost(ModItems.TRIBUTE.get(), tribute) : new ItemCost(Items.EMERALD, emeralds);
        Optional<ItemCost> second = tribute > 0 && emeralds > 0 ? Optional.of(new ItemCost(Items.EMERALD, emeralds)) : Optional.empty();
        o.add(new MerchantOffer(first, second, new ItemStack(what, n), times, 0, 0.0F));
    }

    private static void stock(ServerLevel level, WanderingTrader t) {
        long day = level.getDayTime() / 24000L / 3L;
        t.getPersistentData().putLong(SINCE, day);
        Random r = new Random(t.getUUID().getLeastSignificantBits() ^ day * 341873128712L);
        MerchantOffers o = t.getOffers();
        o.clear();
        RelicItem.Kind[] all = RelicItem.Kind.values();
        int a = r.nextInt(all.length);
        sell(o, 7, 40, ModItems.relic(all[a]), 1, 1);
        sell(o, 7, 40, ModItems.relic(all[(a + 1 + r.nextInt(all.length - 1)) % all.length]), 1, 1);
        if (r.nextInt(3) != 0) sell(o, 7, 24, ModItems.BONE_STAFF.get(), 1, 1);
        sell(o, 0, 10, ModItems.PARACHUTE.get(), 1, 4);
        sell(o, 0, 6, ModItems.MINE.get(), 4, 6);
        sell(o, 0, 5, Items.TNT, 4, 8);
        sell(o, 3, 0, Items.GOLDEN_APPLE, 2, 4);
        sell(o, 0, 14, ModItems.TRIBUTE.get(), 1, 7);
        if (r.nextBoolean()) sell(o, 5, 0, Items.NETHERITE_SCRAP, 1, 2);
        else sell(o, 4, 0, Items.TOTEM_OF_UNDYING, 1, 1);
        o.add(new MerchantOffer(new ItemCost(ModItems.TRIBUTE.get(), 1), new ItemStack(Items.EMERALD, 7), 14, 0, 0.0F));
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onTalk(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel() instanceof ServerLevel level && event.getTarget() instanceof WanderingTrader t && t.getPersistentData().getBoolean(SMUGGLER)
                && t.getPersistentData().getLong(SINCE) != level.getDayTime() / 24000L / 3L && !t.isTrading()) stock(level, t);
    }
}
