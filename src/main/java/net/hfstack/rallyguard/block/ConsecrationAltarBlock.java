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
        if (player.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND) return own(stack, level, pos, player);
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
        // 2026-12-30: a weapon that is already consecrated takes the Tribute as charge (ConsecratedPower) until it is full
        boolean already = Consecration.active(weapon, level);
        if (already && !net.hfstack.rallyguard.campaign.ConsecratedPower.feed(weapon)) {
            Consecration.consecrate(weapon, level.getGameTime(), Consecration.duration());
        } else if (!already) {
            Consecration.consecrate(weapon, level.getGameTime(), Consecration.duration());
            net.hfstack.rallyguard.campaign.ConsecratedPower.feed(weapon);
        }
        stack.consume(1, player); // not in creative
        level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        player.sendSystemMessage(Component.translatable("gui.rallyguard.altar.consecrated", best.getDisplayName(),
                weapon.getHoverName(), RallyConfig.i(RallyConfig.CONSECRATION_DAYS, 3)).withStyle(ChatFormatting.GOLD));
        return ItemInteractionResult.CONSUME;
    }

    /** What a player pays for their own weapon (David, 2026-11-07: dear, and it has to be kept up), for one day. */
    public static final int OWN_COST = 14;

    /** Sneaking, with the weapon in the off hand: the player's own weapon, for one day. */
    private static ItemInteractionResult own(ItemStack stack, Level level, BlockPos pos, Player player) {
        ItemStack weapon = player.getOffhandItem();
        if (weapon.isEmpty() || weapon.getMaxStackSize() > 1) {
            player.sendSystemMessage(Component.translatable("gui.rallyguard.altar.own_hand").withStyle(ChatFormatting.GRAY));
            return ItemInteractionResult.CONSUME;
        }
        if (!player.hasInfiniteMaterials() && !(player instanceof net.minecraft.server.level.ServerPlayer p && net.hfstack.rallyguard.campaign.Kit.pay(p, OWN_COST))) {
            player.sendSystemMessage(Component.translatable("gui.rallyguard.altar.own_cost", OWN_COST).withStyle(ChatFormatting.GRAY));
            return ItemInteractionResult.CONSUME;
        }
        Consecration.consecrate(weapon, level.getGameTime(), Consecration.DAY_TICKS);
        net.hfstack.rallyguard.campaign.ConsecratedPower.feed(weapon);
        level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        player.sendSystemMessage(Component.translatable("gui.rallyguard.altar.own", weapon.getHoverName()).withStyle(ChatFormatting.GOLD));
        return ItemInteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rallyguard.consecration_altar").withStyle(ChatFormatting.GRAY));
    }
}
