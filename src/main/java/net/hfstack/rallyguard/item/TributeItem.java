package net.hfstack.rallyguard.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * F676 (TRIBUTO.md §1/§3): Tribute - stacks to 7 and never goes inside a container item (vanilla bundles and shulker
 * boxes read {@code canFitInsideContainerItems}; Rally's guard packs don't check it). No recipe: how it is made is David's open decision, so for now it comes from
 * the creative tab only (the tooltip says so). Spent on the consecration altar.
 */
public class TributeItem extends Item {
    public TributeItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rallyguard.tribute").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.rallyguard.tribute.creative").withStyle(ChatFormatting.DARK_GRAY));
    }
}
