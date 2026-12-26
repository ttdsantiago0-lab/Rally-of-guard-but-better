package net.hfstack.rallyguard.item;

import net.hfstack.rallyguard.RallyOfTheGuard;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.List;

/**
 * F670: the spear - an iron {@link SwordItem} (so everything that sorts weapons treats it as melee: Rally's
 * {@code WeaponProfile.of} returns null for it, {@code GuardPack}, {@code WeaponMastery} "sword") with 5 attack damage
 * (the iron sword has 6), attack speed 1.4 (the sword 1.6), and +1 block of {@code Attributes.ENTITY_INTERACTION_RANGE}
 * in the main hand (1.21.1: the attribute that sets a player's melee reach, 3 by default; checked in the 1.21.1 sources
 * of {@code Attributes} and {@code Player#entityInteractionRange}). Guard Villagers' {@code GuardMeleeGoal} uses a fixed
 * reach constant ({@code DEFAULT_ATTACK_REACH}, read from the 2.4.11 jar), so a guard gets the damage, not the reach.
 */
public class SpearItem extends SwordItem {
    public static final ResourceLocation REACH_ID = ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "spear_reach");

    public SpearItem(Properties properties) {
        super(Tiers.IRON, properties.attributes(attributes()));
    }

    public static ItemAttributeModifiers attributes() {
        return SwordItem.createAttributes(Tiers.IRON, 2, -2.6F).withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE,
                new AttributeModifier(REACH_ID, 1.0D, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.rallyguard.spear").withStyle(ChatFormatting.GRAY));
    }
}
