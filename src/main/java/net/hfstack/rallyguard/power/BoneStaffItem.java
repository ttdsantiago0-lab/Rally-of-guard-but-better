package net.hfstack.rallyguard.power;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** 2026-12-31: whoever holds it can raise those who have just died ({@link Necromancer}); a guard with it is a necromancer. */
public final class BoneStaffItem extends Item {
    public BoneStaffItem() {
        super(new Properties().durability(64).rarity(Rarity.RARE));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel s) {
            if (Necromancer.raise(s, player, player.getUUID(), Necromancer.PLAYER_MAX) == null) {
                player.displayClientMessage(Component.translatable("message.rallyguard.necro.nobody"), true);
                return InteractionResultHolder.fail(stack);
            }
            stack.hurtAndBreak(1, player, net.minecraft.world.entity.LivingEntity.getSlotForHand(hand));
        }
        player.getCooldowns().addCooldown(this, 100);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack with) {
        return with.is(Items.BONE_BLOCK);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.rallyguard.bone_staff").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.rallyguard.bone_staff.ritual").withStyle(ChatFormatting.DARK_GRAY));
    }
}
