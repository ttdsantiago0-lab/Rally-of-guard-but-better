package net.hfstack.rallyguard.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** 2026-12-31 (David: blueprints to trade in the market): the drawings of a great work. Whoever has them on them pays half for it; they aren't used up, so they are worth passing on. */
public final class WorkPlanItem extends Item {
    public static final String[] WORKS = {"amphitheatre", "coliseum", "bazaar", "hamlet", "wall"};
    public final String work;

    public WorkPlanItem(String work, Properties properties) {
        super(properties);
        this.work = work;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.rallyguard.work_plan").withStyle(ChatFormatting.GRAY));
    }
}
