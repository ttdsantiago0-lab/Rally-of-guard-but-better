package net.hfstack.rallyguard.campaign;

import com.mojang.serialization.Codec;
import net.hfstack.rallyguard.combat.GuardPack;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.item.Consecration;
import net.hfstack.rallyguard.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import tallestegg.guardvillagers.common.entities.Guard;

/**
 * 2026-12-30 (TRIBUTO.md §4): a consecrated weapon hits {@code [campaign] consecratedDamage} % harder while it has charge.
 * One Tribute is {@value #PER_TRIBUTE} charges and every hit (every bullet, too) spends one; empty, the weapon hits as
 * always, it never breaks. A guard refills it by itself from the Tribute in its backpack; anybody can at the altar.
 */
public final class ConsecratedPower {
    public static final int PER_TRIBUTE = 100, MAX = 700;
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CHARGE =
            Consecration.COMPONENTS.registerComponentType("tribute_charge", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** Loads the class, so the component is registered with the others. */
    public static void init() {
    }

    public static int charge(ItemStack weapon) {
        return weapon.getOrDefault(CHARGE.get(), 0);
    }

    /** Adds one Tribute's worth; false if it is full. */
    public static boolean feed(ItemStack weapon) {
        int c = charge(weapon);
        if (c + PER_TRIBUTE > MAX) return false;
        weapon.set(CHARGE.get(), c + PER_TRIBUTE);
        return true;
    }

    @SubscribeEvent
    public void onDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide() || !(event.getSource().getEntity() instanceof LivingEntity by) || event.getAmount() <= 0.0F) return;
        ItemStack weapon = event.getSource().getWeaponItem();
        if (weapon == null || weapon.isEmpty() || !Consecration.marked(weapon)) weapon = by.getMainHandItem();
        if (!Consecration.marked(weapon) || !Consecration.active(weapon, by.level())) return;
        int more = RallyConfig.i(RallyConfig.CONSECRATED_DAMAGE, 35);
        if (more <= 0) return;
        if (charge(weapon) <= 0 && !(by instanceof Guard g && refill(g, weapon))) return;
        weapon.set(CHARGE.get(), charge(weapon) - 1);
        event.setAmount(event.getAmount() * (1.0F + more / 100.0F));
    }

    private static boolean refill(Guard g, ItemStack weapon) {
        if (!(g.level() instanceof ServerLevel level)) return false;
        SimpleContainer pack = GuardPack.of(level, g.getUUID());
        for (int i = 0; i < pack.getContainerSize(); i++) {
            if (!pack.getItem(i).is(ModItems.TRIBUTE.get())) continue;
            pack.removeItem(i, 1);
            return feed(weapon);
        }
        return false;
    }

    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        if (!Consecration.marked(event.getItemStack())) return;
        event.getToolTip().add(Component.translatable("tooltip.rallyguard.charge", charge(event.getItemStack()), MAX).withStyle(ChatFormatting.YELLOW));
    }
}
