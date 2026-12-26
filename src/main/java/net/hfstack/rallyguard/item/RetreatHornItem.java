package net.hfstack.rallyguard.item;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.order.CommanderHotkeys;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * F670: the retreat horn. Using it runs exactly what Shift+H does on the server ({@code CommanderHotkeys.handle(player,
 * KEY_FIRE, sneaking = true)}): the selection - or the guards following within 64 blocks - retreats (marked point >
 * squad HQ > follow me) and {@code RetreatHorn} sounds the goat horn (its own {@code [orders] retreatHorn} switch and
 * 40-tick guard still apply). 3 s cooldown. With {@code [items] retreatHorn} off it does nothing.
 */
public class RetreatHornItem extends Item {
    public static final int COOLDOWN_TICKS = 60;

    public RetreatHornItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!RallyConfig.on(RallyConfig.ITEM_RETREAT_HORN)) return InteractionResultHolder.pass(stack);
        if (player instanceof ServerPlayer sp) CommanderHotkeys.handle(sp, CommanderHotkeys.KEY_FIRE, true);
        player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rallyguard.retreat_horn").withStyle(ChatFormatting.GRAY));
    }
}
