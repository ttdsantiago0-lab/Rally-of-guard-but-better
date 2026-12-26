package net.hfstack.rallyguard.combat;

import net.hfstack.rallyguard.block.MineBlockEntity;
import net.hfstack.rallyguard.block.ModBlocks;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.order.GuardPosts;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * F680: an owned guard told to HOLD (posted where it stands: {@code HoldOrder}, and the sim's opening posting in
 * {@code SimRunner#organize}) lays up to {@link #MAX} mines 2-4 blocks ahead of its post, towards the order's facing
 * (the commander's yaw for HoldOrder, the guard's own in the sim). Each one goes on air over ground the mine can stand on
 * ({@code MineBlock#canSurvive}), never on a block or another mine, and belongs to the guard's owner (the same owner a
 * player's mine has: never goes off under us). Mines come from the off hand first, then Rally's pack and any backpack in
 * it (the slots ammo is paid from), and are spent. Once per post: a new HOLD less than 4 blocks from the last spot that
 * got mines lays none. Key {@code [items] guardsPlaceMines} (and {@code [items] mine}); sim tags {@code guard:mines} /
 * {@code off:guardMines} force it. Sim telemetry {@code minesPlaced}.
 */
public final class GuardMines {
    private GuardMines() {
    }

    public static final int MAX = 2;
    private static final double SAME_SPOT_SQR = 16.0D;
    private static final Map<UUID, BlockPos> LAST = new HashMap<>();

    /** Set by SimExtras.begin: TRUE = tag {@code guard:mines}, FALSE = tag {@code off:guardMines}, null = config key. */
    public static Boolean simForce = null;

    private static boolean on() {
        if (!RallyConfig.on(RallyConfig.ITEM_MINE)) return false;
        Boolean forced = net.hfstack.rallyguard.debug.sim.SimExtras.running() ? simForce : null;
        return forced != null ? forced : RallyConfig.on(RallyConfig.ITEM_GUARDS_PLACE_MINES);
    }

    /** The guard was just posted where it stands by a HOLD; {@code yaw} = the order's facing. Returns mines laid. */
    public static int onHold(Guard guard, float yaw) {
        if (guard == null || !(guard.level() instanceof ServerLevel level) || !guard.isAlive()) return 0;
        UUID owner = GuardOwnership.getOwner(guard);
        if (owner == null || !on()) return 0;
        if (net.hfstack.rallyguard.morale.Surrender.is(guard)) return 0;
        List<Ammo.Slot> slots = sources(guard);
        int have = 0;
        for (Ammo.Slot s : slots) if (isMine(s.peek())) have += s.peek().getCount();
        if (have <= 0) return 0;
        BlockPos base = GuardPosts.standableNear(level, Vec3.atBottomCenterOf(guard.blockPosition()));
        BlockPos last = LAST.get(guard.getUUID());
        if (last != null && last.distSqr(base) < SAME_SPOT_SQR) return 0;
        double rad = Math.toRadians(yaw);
        double fx = -Math.sin(rad), fz = Math.cos(rad); // forward, the project's yaw convention
        double rx = -fz, rz = fx; // a side step (either side is tried)
        BlockState mine = ModBlocks.MINE.get().defaultBlockState();
        int want = Math.min(MAX, have), laid = 0;
        int[] ahead = {3, 2, 4};
        int[] side = {0, 1, -1};
        for (int d : ahead) {
            for (int l : side) {
                if (laid >= want) break;
                BlockPos p = BlockPos.containing(base.getX() + 0.5D + fx * d + rx * l, base.getY(), base.getZ() + 0.5D + fz * d + rz * l);
                if (!level.isLoaded(p) || !level.getBlockState(p).isAir() || !mine.canSurvive(level, p)) continue;
                if (!take(slots)) break;
                level.setBlock(p, mine, Block.UPDATE_ALL);
                if (level.getBlockEntity(p) instanceof MineBlockEntity be) be.setOwner(owner);
                level.playSound(null, p, mine.getSoundType(level, p, guard).getPlaceSound(), SoundSource.BLOCKS, 0.8F, 1.0F);
                laid++;
                if (net.hfstack.rallyguard.debug.sim.SimExtras.running()) net.hfstack.rallyguard.debug.sim.SimExtras.count("minesPlaced");
            }
        }
        if (laid > 0) LAST.put(guard.getUUID(), base);
        return laid;
    }

    private static boolean isMine(ItemStack s) {
        return !s.isEmpty() && s.is(ModItems.MINE.get());
    }

    /** Off hand, then pack and backpacks. */
    private static List<Ammo.Slot> sources(Guard guard) {
        List<Ammo.Slot> out = new ArrayList<>();
        out.add(new Ammo.Slot() {
            @Override
            public ItemStack peek() {
                return guard.getItemBySlot(EquipmentSlot.OFFHAND);
            }

            @Override
            public int take(int n) {
                ItemStack s = guard.getItemBySlot(EquipmentSlot.OFFHAND);
                int k = Math.min(n, s.getCount());
                if (k <= 0) return 0;
                ItemStack rest = s.copy();
                rest.shrink(k);
                guard.setItemSlot(EquipmentSlot.OFFHAND, rest.isEmpty() ? ItemStack.EMPTY : rest);
                return k;
            }
        });
        GuardPack.addAmmoSlots(guard, out);
        return out;
    }

    private static boolean take(List<Ammo.Slot> slots) {
        for (Ammo.Slot s : slots) if (isMine(s.peek()) && s.take(1) == 1) return true;
        return false;
    }

    public static void forget(UUID guard) {
        LAST.remove(guard);
    }

    public static void clearAll() {
        LAST.clear();
    }
}
