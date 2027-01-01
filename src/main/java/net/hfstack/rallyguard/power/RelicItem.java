package net.hfstack.rallyguard.power;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** 2026-12-31: what the chief of each culture carries, and drops. A player uses it by hand; a guard that holds one uses it in battle. */
public final class RelicItem extends Item {
    public enum Kind {ROOTS, STORM, FROST, STANDARD, PACK, TIDE, EMBER, RIFT}

    public static final int COOLDOWN = 20 * 90;
    public final Kind kind;

    public RelicItem(Kind kind) {
        super(new Properties().stacksTo(1).rarity(Rarity.RARE).fireResistant());
        this.kind = kind;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel s && !Relics.use(s, player, player.getUUID(), kind)) return InteractionResultHolder.fail(stack);
        player.getCooldowns().addCooldown(this, COOLDOWN);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        String id = kind.name().toLowerCase(java.util.Locale.ROOT);
        lines.add(Component.translatable("tooltip.rallyguard.relic." + id).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.rallyguard.relic.guard").withStyle(ChatFormatting.DARK_GRAY));
    }
}
