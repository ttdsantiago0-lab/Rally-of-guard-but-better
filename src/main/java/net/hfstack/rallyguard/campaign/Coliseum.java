package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.faction.Culture;
import net.hfstack.rallyguard.campaign.Grand.Plan;
import net.hfstack.rallyguard.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

/**
 * 2026-12-31: the coliseum. A ring of 32 arches on two storeys around banks of seats, an awning over every other bay, four
 * gates (red to the west, blue to the east), a box with a throne over the west gate; and below, what the public doesn't see: a cross of
 * passages with eight cells, and - under the throne's carpet - the way down to a strongroom with its own tunnel to a well outside.
 */
final class Coliseum {
    static final int REACH = 30, ARENA = 13, BAYS = 32;
    private static final int TOP = 13;

    private Coliseum() {
    }

    static Plan draw(Culture culture) {
        Stone s = Stone.of(culture);
        Plan p = new Plan();
        p.reach = REACH;
        for (int x = -29; x <= 29; x++) for (int z = -29; z <= 29; z++) {
            double r = Math.sqrt(x * x + z * z);
            if (r > 29.2D) continue;
            for (int y = 0; y <= TOP + 5; y++) p.set(x, y, z, Blocks.AIR);
            if (r > 27.6D) {
                p.set(x, -1, z, Math.floorMod(x + z, 2) == 0 ? s.floor() : s.floor2()); // the pavement around it
                continue;
            }
            p.set(x, -1, z, r <= ARENA ? sand(s, x, z, r) : s.floor());
            if (r <= ARENA) p.set(x, -2, z, s.dark());
            else if (r <= 14.2D) podium(s, p, x, z);
            else if (r <= 24.6D) seats(s, p, x, z, r);
            if (r > 24.6D) front(s, p, x, z, r);
        }
        gates(s, p);
        box(s, p);
        awnings(s, p);
        below(s, p);
        vault(s, p);
        return p;
    }

    private static Block sand(Stone s, int x, int z, double r) {
        double a = Math.atan2(z, x);
        boolean star = r > 3.5D && r < 9.5D && Math.abs(Math.sin(a * 4.0D)) * r < 0.75D;
        if (r <= 1.5D || r > 2.4D && r <= 3.4D || star || r > 9.6D && r <= 10.5D) return s.sand2();
        return s.sand();
    }

    private static void podium(Stone s, Plan p, int x, int z) {
        for (int y = 0; y <= 2; y++) p.set(x, y, z, y == 0 ? s.trim() : y == 1 ? s.dark() : s.wall());
        p.set(x, 3, z, Stone.slab(s.trimSlab(), false));
    }

    private static int bank(double r) {
        return 2 + (int) Math.floor((r - 14.2D) * 0.8D);
    }

    /** Which of the eight aisles, or none. */
    private static boolean aisle(int x, int z) {
        double a = Math.atan2(z, x) + Math.PI / 8.0D, w = Math.PI / 4.0D, r = Math.sqrt(x * x + z * z);
        double d = a - Math.rint(a / w) * w;
        return Math.abs(d) * r < 0.85D;
    }

    private static void seats(Stone s, Plan p, int x, int z, double r) {
        int h = bank(r);
        Direction out = Stone.out(x, z);
        boolean step = bank(r - 0.95D) < h;
        boolean aisle = aisle(x, z);
        p.set(x, h, z, step ? Stone.stair(aisle ? s.aisle() : s.seat(), out, false) : (aisle ? s.trim() : s.wall(x, h, z)).defaultBlockState());
        p.set(x, h - 1, z, s.wall(x, h - 1, z));
        if (r < 17.6D) for (int y = 0; y < h - 1; y++) p.set(x, y, z, s.wall()); // solid under the first rows, a vaulted gallery under the rest
        else if (r < 18.6D) for (int y = 0; y < h - 1; y++) p.set(x, y, z, s.wall(x, y, z));
        else if (r > 21.0D && r < 22.0D && Math.floorMod((int) Math.round(Math.atan2(z, x) * 16.0D / Math.PI), 2) == 0 && h > 5) p.set(x, h - 2, z, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
    }

    /** Blocks along the front from the middle of the nearest arch. */
    private static double across(int x, int z, double r) {
        double w = Math.PI * 2.0D / BAYS, a = Math.atan2(z, x);
        return (a - Math.rint(a / w) * w) * r;
    }

    private static void front(Stone s, Plan p, int x, int z, double r) {
        double d = Math.abs(across(x, z, r));
        boolean wall = r > 25.6D && r <= 26.6D, inner = r <= 25.6D, pier = d > 1.75D;
        Direction out = Stone.out(x, z);
        if (inner) { // the walks behind the arches
            p.set(x, 5, z, s.floor());
            p.set(x, 11, z, s.trim());
            return;
        }
        if (!wall) { // pilasters and cornices stand out from it
            if (pier) {
                for (int y = 0; y <= 10; y++) if (y != 5) p.set(x, y, z, y == 0 || y == 6 ? s.trim() : s.column());
            }
            p.set(x, 5, z, Stone.stair(s.trimStairs(), out.getOpposite(), true));
            p.set(x, 11, z, Stone.stair(s.trimStairs(), out.getOpposite(), true));
            p.set(x, 12, z, Stone.slab(s.trimSlab(), false));
            return;
        }
        for (int y = 0; y <= TOP; y++) {
            int k = y < 6 ? y : y - 6;
            boolean open = y != 5 && y < 11 && (k <= 3 && d <= 1.75D || k == 4 && d <= 0.8D);
            if (open) continue;
            Block b = y == 5 || y == 11 ? s.trim() : k == 4 && d <= 1.75D ? s.trim() : s.wall(x, y, z);
            if (y == 12 && d <= 0.55D) b = s.dark();
            p.set(x, y, z, b);
        }
        if (d > 1.75D || d <= 0.55D) p.set(x, TOP + 1, z, s.trim()); // the crown
        else p.set(x, TOP + 1, z, Stone.slab(s.trimSlab(), false));
        // a parapet to lean on in the upper arches
        if (d <= 1.75D) p.set(x, 6, z, s.fence());
    }

    private static void gates(Stone s, Plan p) {
        for (int side = 0; side < 4; side++) {
            for (int u = 13; u <= 28; u++) for (int v = -2; v <= 2; v++) {
                int x = side == 0 ? u : side == 1 ? -u : v, z = side == 2 ? u : side == 3 ? -u : v;
                boolean edge = Math.abs(v) == 2;
                if (u > 27 && edge) continue;
                for (int y = 0; y <= 4; y++) {
                    boolean arch = y == 4 && Math.abs(v) == 1;
                    if (edge || arch) {
                        if (u < 27) p.set(x, y, z, y == 0 ? s.trim() : arch ? s.trim() : s.wall(x, y, z));
                    } else p.set(x, y, z, Blocks.AIR);
                }
                if (!edge) p.set(x, -1, z, v == 0 ? s.floor2() : s.floor());
                if (u < 25 && !edge && u > 14) p.set(x, 5, z, s.trim());
                if (edge && u % 4 == 0 && u < 27) {
                    Direction in = side < 2 ? (v > 0 ? Direction.NORTH : Direction.SOUTH) : (v > 0 ? Direction.WEST : Direction.EAST);
                    p.set(x + in.getStepX(), 2, z + in.getStepZ(), Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, in));
                }
            }
            // a raised grille over the way in to the sand, and the colour of who comes in there
            for (int v = -1; v <= 1; v++) {
                int x = side == 0 ? 14 : side == 1 ? -14 : v, z = side == 2 ? 14 : side == 3 ? -14 : v;
                p.set(x, 3, z, Blocks.IRON_BARS);
                p.set(x, 4, z, s.trim());
            }
            Direction in = side == 0 ? Direction.WEST : side == 1 ? Direction.EAST : side == 2 ? Direction.NORTH : Direction.SOUTH;
            Block flag = side == 1 ? Blocks.RED_WALL_BANNER : side == 0 ? Blocks.BLUE_WALL_BANNER : Blocks.YELLOW_WALL_BANNER;
            for (int v = -4; v <= 4; v += 8) {
                int x = side == 0 ? 12 : side == 1 ? -12 : v, z = side == 2 ? 12 : side == 3 ? -12 : v;
                p.set(x, 2, z, flag.defaultBlockState().setValue(WallBannerBlock.FACING, in));
            }
            Direction out = in.getOpposite();
            for (int v = -3; v <= 3; v += 6) {
                int x = side == 0 ? 28 : side == 1 ? -28 : v, z = side == 2 ? 28 : side == 3 ? -28 : v;
                p.set(x, 0, z, s.trim());
                p.set(x, 1, z, s.column());
                p.set(x, 2, z, s.column());
                p.set(x, 3, z, Blocks.CAMPFIRE);
            }
            int x = side == 0 ? 28 : side == 1 ? -28 : 0, z = side == 2 ? 28 : side == 3 ? -28 : 0;
            p.set(x, 9, z, flag.defaultBlockState().setValue(WallBannerBlock.FACING, out));
        }
    }

    /** Over the west gate: carpet, four posts with a canopy, and a throne; its carpet hides the way down. */
    private static void box(Stone s, Plan p) {
        for (int x = -20; x <= -14; x++) for (int z = -4; z <= 4; z++) {
            for (int y = 6; y <= 12; y++) p.set(x, y, z, Blocks.AIR);
            p.set(x, 5, z, Math.abs(z) == 4 || x == -14 || x == -20 ? s.trim() : s.wood());
            if (Math.abs(z) == 4 && x > -20 || x == -14) p.set(x, 6, z, x == -14 && Math.abs(z) < 4 ? s.glass() : s.fence());
            if (Math.abs(z) <= 1 && x > -20 && x < -14) p.set(x, 6, z, Blocks.RED_CARPET);
        }
        for (int x : new int[]{-19, -15}) for (int z = -3; z <= 3; z += 6) for (int y = 6; y <= 9; y++) p.set(x, y, z, s.log());
        for (int x = -20; x <= -14; x++) for (int z = -4; z <= 4; z++) {
            boolean rim = x == -20 || x == -14 || Math.abs(z) == 4;
            p.set(x, rim ? 9 : 10, z, rim ? (Math.floorMod(x + z, 2) == 0 ? s.cloth() : s.cloth2()) : s.cloth());
        }
        for (int x : new int[]{-19, -15}) for (int z = -3; z <= 3; z += 6) p.set(x, 9, z, s.log());
        p.set(-17, 11, 0, Blocks.GOLD_BLOCK);
        p.set(-17, 9, 0, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
        p.set(-19, 6, 0, Stone.stair(s.woodStairs(), Direction.WEST, false)); // the throne, facing the sand
        for (int z = -1; z <= 1; z += 2) {
            p.set(-19, 6, z, Blocks.GOLD_BLOCK);
            p.set(-19, 7, z, Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.LIT, true));
        }
        p.set(-20, 6, 0, s.wood());
        p.set(-20, 7, 0, s.wood());
        p.set(-20, 8, 0, Blocks.GOLD_BLOCK);
        for (int z = -1; z <= 1; z += 2) for (int y = 6; y <= 7; y++) p.set(-20, y, z, s.wood());
        // steps up to it from the seats on both sides
        for (int z = -5; z <= 5; z += 10) p.set(-18, 6, z, Blocks.AIR);
        for (int z = -4; z <= 4; z += 8) p.set(-18, 6, z, Blocks.AIR);
    }

    /** Cloth over every other bay, held by poles in the crown. */
    private static void awnings(Stone s, Plan p) {
        Grand.ring(18.5D, 26.6D, 29, c -> {
            int x = c[0], z = c[1];
            double r = Math.sqrt(x * x + z * z);
            int bay = Math.floorMod((int) Math.rint(Math.atan2(z, x) / (Math.PI * 2.0D / BAYS)), BAYS);
            if (x < 0 && Math.abs(z) < 7) return; // the box has its own
            if (bay % 4 == 1 || bay % 4 == 2) p.set(x, r > 24.5D ? TOP + 2 : r > 21.5D ? TOP + 1 : TOP, z, bay % 4 == 1 ? s.cloth() : s.cloth2());
        });
        Grand.ring(26.6D, 27.6D, 29, c -> {
            if (Math.abs(across(c[0], c[1], 27.0D)) > 2.1D && Math.floorMod((int) Math.rint(Math.atan2(c[1], c[0]) / (Math.PI * 2.0D / BAYS)), 4) == 0) {
                p.set(c[0], TOP, c[1], s.fence());
                p.set(c[0], TOP + 1, c[1], s.fence());
            }
        });
    }

    private static final int FLOOR = -7; // the first air of what is below

    private static void room(Plan p, Stone s, int x0, int z0, int x1, int z1, int high) {
        for (int x = Math.min(x0, x1) - 1; x <= Math.max(x0, x1) + 1; x++) for (int z = Math.min(z0, z1) - 1; z <= Math.max(z0, z1) + 1; z++) for (int y = FLOOR - 1; y <= FLOOR + high; y++) {
            boolean shell = x < Math.min(x0, x1) || x > Math.max(x0, x1) || z < Math.min(z0, z1) || z > Math.max(z0, z1) || y < FLOOR || y == FLOOR + high;
            BlockState was = p.at(x, y, z);
            if (shell && was != null && was.isAir()) continue; // never wall up another room
            p.set(x, y, z, shell ? (y < FLOOR ? s.floor() : s.dark()) : Blocks.AIR);
        }
    }

    private static void below(Stone s, Plan p) {
        for (int k = 0; k < 4; k++) { // cells in the four quarters, two and two
            int qx = k % 2 == 0 ? 1 : -1, qz = k < 2 ? 1 : -1;
            room(p, s, qx * 4, qz * 4, qx * 6, qz * 6, 3);
            room(p, s, qx * 8, qz * 4, qx * 10, qz * 6, 3);
        }
        room(p, s, -12, -1, 12, 1, 4);
        room(p, s, -1, -12, 1, 12, 4);
        for (int qx = -1; qx <= 1; qx += 2) for (int qz = -1; qz <= 1; qz += 2) for (int c = 4; c <= 8; c += 4) {
            for (int i = 0; i < 3; i++) { // bars towards the passage, a gap for the door
                for (int z = 2; z <= 3; z++) for (int y = 0; y < 3; y++) p.set(qx * (c + i), FLOOR + y, qz * z, z == 3 ? (i == 1 && y < 2 ? Blocks.AIR : Blocks.IRON_BARS) : Blocks.AIR);
            }
            p.set(qx * (c + 1), FLOOR, qz * 6, Blocks.HAY_BLOCK);
            p.set(qx * (c + 2), FLOOR, qz * 6, Blocks.CAULDRON);
            p.set(qx * c, FLOOR + 2, qz * 6, Blocks.CHAIN);
            p.set(qx * c, FLOOR + 1, qz * 6, Blocks.CHAIN);
        }
        for (int i = -11; i <= 11; i += 4) {
            if (i == 1 || i == -1) continue;
            p.set(i, FLOOR + 3, 0, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
            p.set(0, FLOOR + 3, i, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
        }
        // the lift in the middle: chains up to the sand, where the beasts used to come out
        for (int x = -1; x <= 1; x += 2) for (int z = -1; z <= 1; z += 2) for (int y = 0; y < 4; y++) p.set(x, FLOOR + y, z, Blocks.CHAIN);
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) p.set(x, FLOOR - 1, z, s.wood());
        // the armoury to the south, a rack and an anvil
        p.set(-1, FLOOR, 12, Blocks.SMITHING_TABLE);
        p.set(0, FLOOR, 12, Blocks.BARREL);
        p.set(1, FLOOR, 12, Blocks.GRINDSTONE);
        // the stairs everybody knows: from the north and south gates
        for (int side = -1; side <= 1; side += 2) {
            for (int y = FLOOR; y <= -1; y++) {
                p.set(-3, y, side * 16, s.dark());
                for (int w = -1; w <= 1; w++) p.set(-3 + w, y, side * 17, s.dark());
            }
        }
        for (int side = -1; side <= 1; side += 2) {
            room(p, s, 0, side * 13, 0, side * 17, 3);
            for (int y = FLOOR; y <= -2; y++) {
                p.set(1, y, side * 17, s.dark());
                p.set(-1, y, side * 17, s.dark());
                p.set(0, y, side * 18, s.dark());
                p.set(0, y, side * 17, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, side > 0 ? Direction.NORTH : Direction.SOUTH));
                if (y > FLOOR + 2) p.set(0, y, side * 16, s.dark());
            }
            p.set(0, -1, side * 17, s.woodTrap(side > 0 ? Direction.NORTH : Direction.SOUTH));
        }
    }

    /** What only its owner is told about: from the box straight down behind the west gate's wall, and out to a well. */
    private static void vault(Stone s, Plan p) {
        int x = -18, z = 3;
        room(p, s, -22, -2, -16, 5, 4);
        for (int y = FLOOR; y <= 5; y++) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockState was = p.at(x + d.getStepX(), y, z + d.getStepZ());
                if (y > FLOOR + 3 && (was == null || was.isAir()) && y < 5) p.set(x + d.getStepX(), y, z + d.getStepZ(), s.wall());
            }
            if (y >= FLOOR + 1) p.set(x, y, z + 1, y < FLOOR + 4 ? s.dark() : p.at(x, y, z + 1) == null || p.at(x, y, z + 1).isAir() ? s.wall() : p.at(x, y, z + 1).getBlock());
            p.set(x, y, z, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
        }
        p.set(x, FLOOR, z + 1, s.dark());
        p.set(x, 5, z, s.woodTrap(Direction.NORTH));
        for (int rx : new int[]{-18, -16}) for (int rz = -3; rz <= 3; rz += 6) p.set(rx, 6, rz, Blocks.RED_CARPET); // four rugs, and only one with something under it
        for (int cx = -21; cx <= -17; cx += 4) for (int cz = -1; cz <= 4; cz += 5) for (int y = FLOOR; y < FLOOR + 4; y++) if (cx != x || cz != z) p.set(cx, y, cz, s.column());
        p.set(-19, FLOOR + 3, 1, s.light().defaultBlockState().setValue(LanternBlock.HANGING, true));
        p.set(-22, FLOOR, 1, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST));
        p.set(-22, FLOOR, 2, Blocks.GOLD_BLOCK);
        p.set(-22, FLOOR, 0, Blocks.GOLD_BLOCK);
        p.set(-22, FLOOR + 1, 0, Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.CANDLES, 3).setValue(net.minecraft.world.level.block.CandleBlock.LIT, true));
        p.set(-22, FLOOR + 1, 2, Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.CANDLES, 3).setValue(net.minecraft.world.level.block.CandleBlock.LIT, true));
        p.set(-20, FLOOR, 0, Blocks.RED_CARPET);
        p.set(-20, FLOOR, 1, Blocks.RED_CARPET);
        p.set(-20, FLOOR, 2, Blocks.RED_CARPET);
        // a thin wall between the passages and here: cracked, for whoever looks closely
        for (int px = -15; px <= -13; px++) for (int y = FLOOR; y < FLOOR + 2; y++) p.set(px, y, 0, px == -14 ? Blocks.CRACKED_STONE_BRICKS : Blocks.AIR);
        // the tunnel, north-west to a dry well
        for (int i = -28; i < -22; i++) {
            for (int y = -1; y <= 2; y++) for (int w = -1; w <= 1; w++) {
                boolean in = w == 0 && y >= 0 && y < 2;
                p.set(i, FLOOR + y, 4 + w, in ? Blocks.AIR : s.dark());
            }
        }
        for (int y = FLOOR; y <= 0; y++) {
            for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) p.set(-28, y, 4, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.EAST));
                else if (!(a == 1 && b == 0 && y < FLOOR + 2)) p.set(-28 + a, y, 4 + b, y == 0 && Math.abs(a) + Math.abs(b) == 2 ? s.trim() : y == 0 ? s.wall() : s.dark());
            }
        }
        p.set(-28, 1, 4, s.woodTrap(Direction.EAST));
    }

    private static java.util.List<BlockPos> seats() {
        java.util.List<BlockPos> out = new java.util.ArrayList<>();
        for (int i = 0; i < 18; i++) {
            double a = i * 2.399963D, r = 15.5D + i % 5 * 1.6D;
            int x = (int) Math.round(Math.cos(a) * r), z = (int) Math.round(Math.sin(a) * r);
            if (Math.abs(x) < 4 || Math.abs(z) < 6 || aisle(x, z)) continue;
            out.add(new BlockPos(x, bank(Math.sqrt(x * x + z * z)) + 1, z));
        }
        return out;
    }

    static void finish(ServerLevel level, BlockPos base, UUID owner) {
        net.hfstack.rallyguard.friends.Arena.found(level, owner, base.below(), ARENA - 1, ARENA - 1, seats().stream().map(base::offset).toList());
        BlockPos box = base.offset(-22, FLOOR, 1);
        if (level.getBlockEntity(box) instanceof Container chest) {
            chest.setItem(11, new ItemStack(ModItems.TRIBUTE.get(), 7));
            chest.setItem(13, new ItemStack(ModItems.WAR_STANDARD.get()));
            chest.setItem(15, new ItemStack(Items.GOLDEN_APPLE, 3));
            chest.setItem(4, new ItemStack(Items.SPECTRAL_ARROW, 32));
        }
        Kit.tell(level.getServer(), owner, Kit.text("work.coliseum_done").withStyle(net.minecraft.ChatFormatting.GOLD));
        Kit.tell(level.getServer(), owner, Kit.text("work.coliseum_secret").withStyle(net.minecraft.ChatFormatting.DARK_PURPLE, net.minecraft.ChatFormatting.ITALIC));
    }
}
