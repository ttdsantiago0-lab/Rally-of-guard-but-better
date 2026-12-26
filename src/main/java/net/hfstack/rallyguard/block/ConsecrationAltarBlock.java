package net.hfstack.rallyguard.block;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.item.Consecration;
import net.hfstack.rallyguard.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.List;
import java.util.UUID;

/**
 * F676 (TRIBUTO.md §1, §9): the consecration altar. Right-click it with Tribute in hand: the clicking player's own guard
 * nearest the altar (within {@link #REACH} blocks of it) gets its main-hand weapon consecrated for
 * {@code [items] consecrationDays} ({@link Consecration}); one Tribute is spent. No guard, or a guard with an empty
 * hand: a chat line and nothing spent. Anything else in hand: the normal block interaction.
 * {@code useItemOn} signature checked against the 1.21.1 {@code BlockBehaviour}.
 */
public class ConsecrationAltarBlock extends Block {
    public static final double REACH = 4.0D;

    public ConsecrationAltarBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(ModItems.TRIBUTE.get())) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        if (!Consecration.on() || !RallyConfig.on(RallyConfig.ITEM_TRIBUTE)) {
            player.sendSystemMessage(Component.translatable("gui.rallyguard.altar.off").withStyle(ChatFormatting.GRAY));
            return ItemInteractionResult.CONSUME;
        }
        Vec3 at = Vec3.atCenterOf(pos);
        UUID me = player.getUUID();
        Guard best = null;
        for (Guard g : level.getEntitiesOfClass(Guard.class, new AABB(pos).inflate(REACH),
                g -> g.isAlive() && me.equals(GuardOwnership.getOwner(g)) && g.distanceToSqr(at) <= REACH * REACH)) {
            if (best == null || g.distanceToSqr(at) < best.distanceToSqr(at)) best = g;
        }
        if (best == null) {
            player.sendSystemMessage(Component.translatable("gui.rallyguard.altar.no_guard", (int) REACH).withStyle(ChatFormatting.GRAY));
            return ItemInteractionResult.CONSUME;
        }
        ItemStack weapon = best.getMainHandItem();
        if (weapon.isEmpty()) {
            player.sendSystemMessage(Component.translatable("gui.rallyguard.altar.no_weapon", best.getDisplayName()).withStyle(ChatFormatting.GRAY));
            return ItemInteractionResult.CONSUME;
        }
        Consecration.consecrate(weapon, level.getGameTime(), Consecration.duration());
        stack.consume(1, player); // not in creative
        level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        player.sendSystemMessage(Component.translatable("gui.rallyguard.altar.consecrated", best.getDisplayName(),
                weapon.getHoverName(), RallyConfig.i(RallyConfig.CONSECRATION_DAYS, 3)).withStyle(ChatFormatting.GOLD));
        return ItemInteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rallyguard.consecration_altar").withStyle(ChatFormatting.GRAY));
    }
}
