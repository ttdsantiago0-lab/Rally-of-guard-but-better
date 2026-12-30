package net.hfstack.rallyguard.block;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

/**
 * F670: the mine - a plate one pixel high that nothing collides with (like a pressure plate, so {@code entityInside}
 * runs for whatever stands on it). A hostile mob ({@link Enemy}) or an enemy guard stepping on it sets it off:
 * {@code Level#explode} with {@code ExplosionInteraction.NONE} (no block is broken). Never its owner, the owner's
 * guards, pets or mounts carrying them (the same friend rules as {@code CommandTargeting#wouldAccept}). A guard of
 * another owner counts as an enemy only while it targets the owner or one of the owner's guards
 * ({@code CommandTargeting#isHostileGuard}'s rule). With {@code [items] mine} off it never goes off.
 */
public class MineBlock extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 1.0D, 14.0D);
    /** Explosion power: a little more than a creeper's 3 would break, but nothing breaks (NONE). */
    public static final float POWER = 2.5F;

    public MineBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return canSupportRigidBlock(level, below) || canSupportCenter(level, below, Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        return direction == Direction.DOWN && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MineBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide || placer == null) return;
        UUID owner = placer instanceof Guard g && GuardOwnership.getOwner(g) != null ? GuardOwnership.getOwner(g) : placer.getUUID();
        if (level.getBlockEntity(pos) instanceof MineBlockEntity be) be.setOwner(owner);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || !RallyConfig.on(RallyConfig.ITEM_MINE)) return;
        UUID owner = level.getBlockEntity(pos) instanceof MineBlockEntity be ? be.owner() : null;
        if (!triggers(owner, entity)) return;
        level.removeBlock(pos, false);
        if (net.hfstack.rallyguard.debug.sim.SimExtras.running()) net.hfstack.rallyguard.debug.sim.SimExtras.count("minesTriggered"); // F680
        // F682: Level#explode runs the explosion synchronously on this thread (ExplosionEvent.Detonate is posted inside
        // Explosion#explode), so the owner is set only for the length of this call and the handler knows the blast is ours.
        UUID before = detonating;
        detonating = owner;
        try {
            level.explode(null, pos.getX() + 0.5D, pos.getY() + 0.1D, pos.getZ() + 0.5D, POWER, Level.ExplosionInteraction.NONE);
        } finally {
            detonating = before;
        }
    }

    /** Whether {@code e} sets off a mine laid by {@code owner} (null = nobody's: only hostile mobs). */
    public static boolean triggers(@Nullable UUID owner, Entity e) {
        if (!(e instanceof LivingEntity living) || !living.isAlive() || e.isSpectator()) return false;
        if (owner != null) {
            if (friendOf(owner, e)) return false;
            for (Entity passenger : e.getPassengers()) if (friendOf(owner, passenger)) return false;
            if (e instanceof Guard g) {
                UUID theirs = GuardOwnership.getOwner(g);
                LivingEntity target = g.getTarget();
                if (net.hfstack.rallyguard.friends.WarRegistry.allied(e.level(), owner, theirs)) return false; // 2026-12-30
                if (net.hfstack.rallyguard.friends.WarRegistry.atWar(e.level(), owner, theirs)) return true;
                return theirs != null && target != null
                        && (target.getUUID().equals(owner) || GuardOwnership.isOwnedBy(target, owner));
            }
        }
        return e instanceof Enemy && !(e instanceof Guard);
    }

    /** F682: the owner of the mine whose explosion is running right now (null = none, or a mine nobody owns). */
    @Nullable
    private static UUID detonating = null;

    /** Set by SimExtras.begin: TRUE = tag {@code mine:spares}, FALSE = tag {@code off:mineSpares}, null = config key. */
    public static Boolean simSparesOwner = null;

    private static boolean sparesOwner() {
        Boolean forced = net.hfstack.rallyguard.debug.sim.SimExtras.running() ? simSparesOwner : null;
        return forced != null ? forced : RallyConfig.on(RallyConfig.ITEM_MINE_SPARES_OWNER);
    }

    /**
     * F682 ({@code [items] mineSparesOwner}): the blast of an owned mine leaves out the owner, the owner's guards and pets
     * (the same {@link #friendOf} rule that keeps them from setting it off). NeoForge 1.21.1 posts Detonate with the very
     * list {@code Explosion#explode} then hurts and pushes, so taking an entity out of it spares it. Sim telemetry
     * {@code mineFriendSpared}.
     */
    public static void onDetonate(net.neoforged.neoforge.event.level.ExplosionEvent.Detonate event) {
        UUID owner = detonating;
        if (owner == null || event.getLevel().isClientSide() || !sparesOwner()) return;
        int spared = 0;
        java.util.Iterator<Entity> it = event.getAffectedEntities().iterator();
        while (it.hasNext()) {
            if (friendOf(owner, it.next())) {
                it.remove();
                spared++;
            }
        }
        if (spared > 0 && net.hfstack.rallyguard.debug.sim.SimExtras.running())
            for (int i = 0; i < spared; i++) net.hfstack.rallyguard.debug.sim.SimExtras.count("mineFriendSpared");
    }

    private static boolean friendOf(UUID owner, Entity e) {
        if (e.getUUID().equals(owner)) return true;
        if (GuardOwnership.isOwnedBy(e, owner)) return true;
        return e instanceof OwnableEntity pet && owner.equals(pet.getOwnerUUID());
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rallyguard.mine").withStyle(ChatFormatting.GRAY));
    }
}
