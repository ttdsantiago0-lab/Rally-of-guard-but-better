package net.hfstack.rallyguard.block;

import com.mojang.serialization.MapCodec;
import net.hfstack.rallyguard.RallyOfTheGuard;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * F670 (D-0027, David asked for them for the 3-Jan demo): Rally's first blocks - the mine and the sandbag - plus the
 * mine's block entity (who laid it) and the recipe condition {@code rallyguard:item_enabled} that drops a recipe when
 * its {@code [items]} key is off. Registered on the mod bus from {@link RallyOfTheGuard}. APIs checked against the
 * NeoForge 21.1.249 sources (DeferredRegister.createBlocks / DeferredBlock, NeoForgeRegistries.Keys.CONDITION_CODECS,
 * BlockEntityType.Builder.of(...).build(null)).
 */
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RallyOfTheGuard.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RallyOfTheGuard.MOD_ID);
    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, RallyOfTheGuard.MOD_ID);

    public static final DeferredBlock<MineBlock> MINE = BLOCKS.register("mine", () -> new MineBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).noCollission().noOcclusion().strength(0.5F)
                    .sound(SoundType.METAL).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<SandbagBlock> SANDBAG = BLOCKS.register("sandbag", () -> new SandbagBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(1.0F, 6.0F).sound(SoundType.WOOL)));
    /** F676: the consecration altar (TRIBUTO.md §1). */
    public static final DeferredBlock<ConsecrationAltarBlock> CONSECRATION_ALTAR = BLOCKS.register("consecration_altar",
            () -> new ConsecrationAltarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.0F, 6.0F)
                    .sound(SoundType.STONE).lightLevel(st -> 7)));

    /** 2026-12-30 ({@code campaign}): the sealed load of Tribute (no item), the market table and an engineer's plank (no item). */
    public static final DeferredBlock<net.hfstack.rallyguard.campaign.SealedTributeBlock> SEALED_TRIBUTE = BLOCKS.register("sealed_tribute",
            () -> new net.hfstack.rallyguard.campaign.SealedTributeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(3.0F, 12.0F)
                    .sound(SoundType.WOOD).pushReaction(PushReaction.BLOCK).noLootTable()));
    public static final DeferredBlock<net.hfstack.rallyguard.campaign.MarketBlock> MARKET = BLOCKS.register("market",
            () -> new net.hfstack.rallyguard.campaign.MarketBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F, 6.0F)
                    .sound(SoundType.WOOD).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<net.hfstack.rallyguard.campaign.WarMapBlock> WAR_MAP = BLOCKS.register("war_map",
            () -> new net.hfstack.rallyguard.campaign.WarMapBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.8F)
                    .sound(SoundType.WOOD).noOcclusion().noCollission()));
    public static final DeferredBlock<net.hfstack.rallyguard.campaign.PontoonBlock> PONTOON = BLOCKS.register("pontoon",
            () -> new net.hfstack.rallyguard.campaign.PontoonBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.8F, 1.0F)
                    .sound(SoundType.SCAFFOLDING).noLootTable()));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<net.hfstack.rallyguard.campaign.SealedTributeBlock.Crate>> SEALED_TRIBUTE_ENTITY =
            BLOCK_ENTITIES.register("sealed_tribute", () -> BlockEntityType.Builder.of(net.hfstack.rallyguard.campaign.SealedTributeBlock.Crate::new, SEALED_TRIBUTE.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<net.hfstack.rallyguard.campaign.WarMapBlock.Sheet>> WAR_MAP_ENTITY =
            BLOCK_ENTITIES.register("war_map", () -> BlockEntityType.Builder.of(net.hfstack.rallyguard.campaign.WarMapBlock.Sheet::new, WAR_MAP.get()).build(null));

    @SuppressWarnings("DataFlowIssue") // the vanilla idiom: no datafixer type for a mod block entity
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MineBlockEntity>> MINE_ENTITY =
            BLOCK_ENTITIES.register("mine", () -> BlockEntityType.Builder.of(MineBlockEntity::new, MINE.get()).build(null));

    public static final DeferredHolder<MapCodec<? extends ICondition>, MapCodec<ItemEnabledCondition>> ITEM_ENABLED =
            CONDITIONS.register("item_enabled", () -> ItemEnabledCondition.CODEC);

    private ModBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        CONDITIONS.register(modEventBus);
    }
}
