package net.hfstack.rallyguard.campaign;

import com.mojang.serialization.MapCodec;
import net.hfstack.rallyguard.block.ModBlocks;
import net.hfstack.rallyguard.contract.ForceRegistry;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.force.EasyPlans;
import net.hfstack.rallyguard.force.Forces;
import net.hfstack.rallyguard.force.PlannerService;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.network.payload.WarMapS2CPayload;
import net.hfstack.rallyguard.power.Necromancer;
import net.hfstack.rallyguard.power.Sides;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 2026-12-31 (David): the war map. Sheets on a wall, a table or the ground that join into one, up to {@value #WIDE} by {@value #HIGH}: the bigger,
 * the more country on it. It is drawn from the ground itself and shows, as they move, one's guards, what they and the radars see, the
 * headquarters, the machines, the known camps and the plan under way. A click opens the battle planner at that very point; sneaking, it
 * changes the scale. North is up on a wall, and north itself on a table.
 */
public class WarMapBlock extends BaseEntityBlock {
    public static final MapCodec<WarMapBlock> CODEC = simpleCodec(WarMapBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final int WIDE = 8, HIGH = 6, PIXELS = 64;
    public static final int GUARD = 1, FOE = 2, ALLY = 3, HQ = 4, MACHINE = 5, RADAR = 6, PLAYER = 7, CAMP = 8, UNIT = 9, MARKET = 10, ARROW = 11;

    public WarMapBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case UP -> box(0, 0, 0, 16, 1, 16);
            case DOWN -> box(0, 15, 0, 16, 16, 16);
            case NORTH -> box(0, 0, 15, 16, 16, 16);
            case SOUTH -> box(0, 0, 0, 16, 16, 1);
            case WEST -> box(15, 0, 0, 16, 16, 16);
            case EAST -> box(0, 0, 0, 1, 16, 16);
        };
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        BlockState s = defaultBlockState().setValue(FACING, c.getClickedFace());
        Group g = group(c.getLevel(), c.getClickedPos(), s);
        return g.w > WIDE || g.h > HIGH ? null : s;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        if (!(level.getBlockEntity(pos) instanceof Sheet sheet) || level.isClientSide()) return;
        sheet.owner = by instanceof Player p ? p.getUUID() : null;
        Group g = group(level, pos, state);
        for (BlockPos q : g.cells) if (!q.equals(pos) && level.getBlockEntity(q) instanceof Sheet other) { // it joins what is there
            sheet.scale = other.scale;
            break;
        }
        sheet.tell();
    }

    // ==== Joined sheets ====

    public static Direction right(Direction facing) {
        return facing == Direction.UP ? Direction.EAST : facing == Direction.DOWN ? Direction.WEST : facing.getCounterClockWise();
    }

    public static Direction up(Direction facing) {
        return facing.getAxis() == Direction.Axis.Y ? Direction.NORTH : Direction.UP;
    }

    /** The rectangle a sheet belongs to. {@code corner}: bottom left, there or not; {@code lead}: the one that speaks for it. */
    public static final class Group {
        public BlockPos corner, lead;
        public int w, h;
        public Direction facing;
        public final Set<BlockPos> cells = new LinkedHashSet<>();

        /** Where on the ground a point of the map is: {@code u}, {@code v} from 0 to 1 from the bottom left. */
        public Vec3 ground(double u, double v, int scale) {
            return new Vec3(centre().x + (u - 0.5D) * w * PIXELS * scale, 0.0D, centre().z - (v - 0.5D) * h * PIXELS * scale);
        }

        public Vec3 centre() {
            return Vec3.atCenterOf(corner).add(Vec3.atLowerCornerOf(right(facing).getNormal()).scale((w - 1) / 2.0D)).add(Vec3.atLowerCornerOf(up(facing).getNormal()).scale((h - 1) / 2.0D));
        }
    }

    public static Group group(BlockGetter level, BlockPos pos, BlockState state) {
        Group g = new Group();
        g.facing = state.getValue(FACING);
        Direction r = right(g.facing), u = up(g.facing);
        ArrayDeque<BlockPos> next = new ArrayDeque<>(List.of(pos));
        g.cells.add(pos);
        int u0 = 0, u1 = 0, v0 = 0, v1 = 0;
        BlockPos lead = pos;
        long best = Long.MAX_VALUE;
        while (!next.isEmpty() && g.cells.size() <= 96) {
            BlockPos q = next.poll();
            int a = along(q.subtract(pos), r), b = along(q.subtract(pos), u);
            u0 = Math.min(u0, a);
            u1 = Math.max(u1, a);
            v0 = Math.min(v0, b);
            v1 = Math.max(v1, b);
            long rank = b * 1000L + a;
            if (rank < best) {
                best = rank;
                lead = q;
            }
            for (Direction d : new Direction[]{r, r.getOpposite(), u, u.getOpposite()}) {
                BlockPos n = q.relative(d);
                BlockState s = level.getBlockState(n);
                if (s.getBlock() instanceof WarMapBlock && s.getValue(FACING) == g.facing && g.cells.add(n)) next.add(n);
            }
        }
        g.corner = pos.relative(r, u0).relative(u, v0);
        g.lead = lead;
        g.w = u1 - u0 + 1;
        g.h = v1 - v0 + 1;
        return g;
    }

    public static int along(net.minecraft.core.Vec3i v, Direction d) {
        return v.getX() * d.getStepX() + v.getY() * d.getStepY() + v.getZ() * d.getStepZ();
    }

    // ==== A hand on it ====

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(player instanceof ServerPlayer p) || !(level.getBlockEntity(pos) instanceof Sheet sheet)) return InteractionResult.sidedSuccess(level.isClientSide());
        if (sheet.owner == null) {
            sheet.owner = p.getUUID();
            sheet.tell();
        }
        if (!sheet.owner.equals(p.getUUID())) {
            p.displayClientMessage(Kit.text("warmap.not_yours", Chronicle.playerName(p.server, sheet.owner)).withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.CONSUME;
        }
        Group g = group(level, pos, state);
        if (p.isShiftKeyDown()) {
            int scale = sheet.scale >= 4 ? 1 : sheet.scale * 2;
            for (BlockPos q : g.cells) if (level.getBlockEntity(q) instanceof Sheet s) {
                s.scale = scale;
                s.tell();
            }
            p.displayClientMessage(Kit.text("warmap.scale", g.w * PIXELS * scale, g.h * PIXELS * scale), true);
            return InteractionResult.CONSUME;
        }
        Vec3 in = hit.getLocation().subtract(Vec3.atCenterOf(g.corner));
        double u = (in.dot(Vec3.atLowerCornerOf(right(g.facing).getNormal())) + 0.5D) / g.w, v = (in.dot(Vec3.atLowerCornerOf(up(g.facing).getNormal())) + 0.5D) / g.h;
        PlannerService.open(p, g.ground(u, v, sheet.scale));
        return InteractionResult.CONSUME;
    }

    /** One's own war map within eight blocks: as good as the planner's table. */
    public static boolean near(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        BlockPos c = p.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-8, -3, -8), c.offset(8, 6, 8))) {
            if (level.getBlockState(q).getBlock() instanceof WarMapBlock && level.getBlockEntity(q) instanceof Sheet s && p.getUUID().equals(s.owner)) return true;
        }
        return false;
    }

    // ==== The sheet ====

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Sheet(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, ModBlocks.WAR_MAP_ENTITY.get(), (l, pos, s, sheet) -> {
            if ((l.getGameTime() + pos.asLong()) % 20 == 0) look((ServerLevel) l, pos, s, sheet);
        });
    }

    public static final class Sheet extends BlockEntity {
        @Nullable
        public UUID owner;
        public int scale = 2;
        /** Client: the rectangle it is part of, looked at again every second. */
        public Group seen;
        public long seenAt = -100L;

        public Sheet(BlockPos pos, BlockState state) {
            super(ModBlocks.WAR_MAP_ENTITY.get(), pos, state);
        }

        void tell() {
            setChanged();
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            if (owner != null) tag.putUUID("Owner", owner);
            tag.putInt("Scale", scale);
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
            scale = Math.clamp(tag.getInt("Scale"), 1, 4);
        }

        @Override
        public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
            return saveCustomOnly(registries);
        }

        @Override
        public ClientboundBlockEntityDataPacket getUpdatePacket() {
            return ClientboundBlockEntityDataPacket.create(this);
        }
    }

    // ==== What is on it ====

    private static void look(ServerLevel level, BlockPos pos, BlockState state, Sheet sheet) {
        if (sheet.owner == null) return;
        List<ServerPlayer> near = level.getPlayers(p -> p.distanceToSqr(Vec3.atCenterOf(pos)) < 48.0D * 48.0D);
        if (near.isEmpty()) return;
        Group g = group(level, pos, state);
        if (!g.lead.equals(pos)) return;
        WarMapS2CPayload data = new WarMapS2CPayload(pos, marks(level, sheet.owner, g, sheet.scale));
        for (ServerPlayer p : near) PacketDistributor.sendToPlayer(p, data);
    }

    /** Five numbers for each thing: what, where, and two more. */
    static int[] marks(ServerLevel level, UUID owner, Group g, int scale) {
        List<int[]> out = new ArrayList<>();
        Vec3 c = g.centre();
        double rx = g.w * PIXELS * scale / 2.0D, rz = g.h * PIXELS * scale / 2.0D;
        AABB in = new AABB(c.x - rx, level.getMinBuildHeight(), c.z - rz, c.x + rx, level.getMaxBuildHeight(), c.z + rz);
        String here = Kit.dimension(level);
        Catapults.Book.get(level).all.stream().filter(m -> m.owner.equals(owner) && m.dimension.equals(here)).forEach(m -> add(out, in, m.kind == Catapults.Kind.RADAR ? RADAR : MACHINE, m.at(), m.kind == Catapults.Kind.RADAR ? (int) m.kind.far : m.kind.ordinal(), (int) m.yaw));
        if (CreateRadars.installed()) CreateRadars.sites(level, owner).forEach((q, range) -> add(out, in, RADAR, Vec3.atCenterOf(q), range, 1));
        for (var h : HqRegistry.get(level).all()) if (h.dimension.equals(here) && (h.owner.equals(owner) || WarRegistry.allied(level, owner, h.owner))) add(out, in, HQ, Vec3.atCenterOf(h.pos), h.owner.equals(owner) ? 0 : 1, 0);
        for (Markets.Market m : Markets.Book.get(level).all()) if (m.dimension.equals(here)) add(out, in, MARKET, m.at(), 0, 0);
        long now = level.getServer().overworld().getGameTime();
        Bands.Book bands = Bands.Book.get(level);
        for (Bands.Band b : bands.bands.values()) if (b.dimension.equals(here) && b.known.contains(owner)) add(out, in, CAMP, Vec3.atCenterOf(b.pos), b.placed ? b.members.size() : b.power, Bands.hostileTo(bands, b, owner, now) ? 1 : 0);
        Set<LivingEntity> foes = new HashSet<>();
        for (Guard x : GuardStanceHandler.loaded(level.dimension())) {
            if (!x.isAlive()) continue;
            UUID who = GuardOwnership.getOwner(x);
            if (owner.equals(who)) {
                add(out, in, GUARD, x.position(), Necromancer.risen(x) ? 1 : 0, 0);
                if (x.getTarget() != null && x.getTarget().isAlive()) foes.add(x.getTarget());
            } else if (who != null && WarRegistry.allied(level, owner, who)) add(out, in, ALLY, x.position(), 0, 0);
        }
        List<Guard> eyes = GuardStanceHandler.loaded(level.dimension()).stream().filter(x -> x.isAlive() && owner.equals(GuardOwnership.getOwner(x)) && in.contains(x.position())).toList();
        for (int i = 0; i < eyes.size(); i += Math.max(1, eyes.size() / 12)) foes.addAll(level.getEntitiesOfClass(LivingEntity.class, eyes.get(i).getBoundingBox().inflate(Wings.flying(eyes.get(i)) ? 64.0D : 28.0D, Wings.flying(eyes.get(i)) ? 40.0D : 12.0D, Wings.flying(eyes.get(i)) ? 64.0D : 28.0D), e -> Sides.foe(level, owner, e)));
        foes.addAll(Catapults.seenBy(level, owner));
        if (CreateRadars.installed()) foes.addAll(CreateRadars.seen(level, owner, BlockPos.containing(c), 1.0E5D));
        for (LivingEntity f : foes) add(out, in, FOE, f.position(), f.getMaxHealth() >= 80.0F ? 1 : 0, 0);
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator()) continue;
            int side = p.getUUID().equals(owner) ? 0 : WarRegistry.allied(level, owner, p.getUUID()) ? 1 : foes.contains(p) ? 2 : -1;
            if (side >= 0) add(out, in, PLAYER, p.position(), side, (int) p.getYRot());
        }
        for (ForceRegistry.Force f : ForceRegistry.get(level).ownedBy(owner)) {
            for (Forces.UnitView u : Forces.units(level, f)) {
                if (u.members().isEmpty()) continue;
                Vec3 at = u.members().stream().map(LivingEntity::position).reduce(Vec3.ZERO, Vec3::add).scale(1.0D / u.members().size());
                add(out, in, UNIT, at, u.members().size(), EasyPlans.trade(u));
            }
            Vec3[] plan = EasyPlans.under(f);
            if (plan != null) add(out, in, ARROW, plan[0], (int) plan[1].x, (int) plan[1].z);
        }
        int[] flat = new int[Math.min(out.size(), 600) * 5];
        for (int i = 0; i < flat.length / 5; i++) System.arraycopy(out.get(i), 0, flat, i * 5, 5);
        return flat;
    }

    private static void add(List<int[]> out, AABB in, int what, Vec3 at, int a, int b) {
        if (in.contains(at.x, Math.clamp(at.y, in.minY + 1.0D, in.maxY - 1.0D), at.z)) out.add(new int[]{what, (int) Math.floor(at.x), (int) Math.floor(at.z), a, b});
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rallyguard.war_map").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.rallyguard.war_map.use").withStyle(ChatFormatting.DARK_GRAY));
    }
}
