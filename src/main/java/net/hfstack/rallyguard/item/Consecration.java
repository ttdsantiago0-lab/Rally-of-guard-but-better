package net.hfstack.rallyguard.item;

import com.mojang.serialization.Codec;
import net.hfstack.rallyguard.RallyOfTheGuard;
import net.hfstack.rallyguard.config.RallyConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Locale;

/**
 * F676 (TRIBUTO.md §1 and §9): a consecrated weapon. The data component {@code rallyguard:consecrated} holds the game
 * time the consecration ends; while it lasts {@code veterancy/WeaponMastery#level} reads full mastery for the guard
 * holding it (what {@code combat/MasteryEffects} does with it: cadence, aim, reach... never damage). It decays on its
 * own: once its hour has passed it gives nothing, and the component (and its glint) is taken off the next time the
 * server looks at the weapon - a guard's mastery read, or a player's inventory check every 5 s. Registered on the mod
 * bus from {@link RallyOfTheGuard}. APIs checked against the NeoForge 21.1.249 sources
 * ({@code DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ...)}, {@code registerComponentType},
 * {@code ItemTooltipEvent}, {@code PlayerTickEvent.Post}) and the 1.21.1 classes ({@code DataComponentType.Builder
 * persistent/networkSynchronized}, {@code DataComponents.ENCHANTMENT_GLINT_OVERRIDE}, {@code ByteBufCodecs.VAR_LONG}).
 */
public final class Consecration {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, RallyOfTheGuard.MOD_ID);

    /** Game time (ticks) the consecration ends. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> CONSECRATED =
            COMPONENTS.registerComponentType("consecrated", b -> b.persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG));

    public static final long DAY_TICKS = 24000L;
    private static final int PLAYER_CHECK_EVERY = 100;

    private Consecration() {
    }

    /** The altar's key: off = consecrated weapons give nothing (and the altar does nothing). */
    public static boolean on() {
        return RallyConfig.on(RallyConfig.ITEM_CONSECRATION_ALTAR);
    }

    /** {@code [items] consecrationDays} in ticks. */
    public static long duration() {
        return RallyConfig.i(RallyConfig.CONSECRATION_DAYS, 3) * DAY_TICKS;
    }

    /** Consecrates {@code weapon} until {@code now + ticks} (a renewed consecration starts over), with the glint. */
    public static void consecrate(ItemStack weapon, long now, long ticks) {
        if (weapon.isEmpty()) return;
        weapon.set(CONSECRATED.get(), now + Math.max(1L, ticks));
        weapon.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Boolean.TRUE);
    }

    /** True while {@code weapon} is consecrated; on the server an expired consecration is taken off here (decay). */
    public static boolean active(ItemStack weapon, Level level) {
        if (weapon.isEmpty()) return false;
        Long end = weapon.get(CONSECRATED.get());
        if (end == null) return false;
        if (level.getGameTime() >= end) {
            if (!level.isClientSide) expire(weapon);
            return false;
        }
        return on();
    }

    /** The raw component (no time check): for the simulation's decay proof. */
    public static boolean marked(ItemStack weapon) {
        return !weapon.isEmpty() && weapon.has(CONSECRATED.get());
    }

    private static void expire(ItemStack weapon) {
        weapon.remove(CONSECRATED.get());
        weapon.remove(DataComponents.ENCHANTMENT_GLINT_OVERRIDE); // the weapon's own enchantments keep their glint
    }

    /** "Consagrada · quedan N días" under a consecrated weapon (client side; reads the player's world time). */
    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        Long end = stack.get(CONSECRATED.get());
        Player p = event.getEntity();
        if (end == null || p == null) return;
        long left = end - p.level().getGameTime();
        if (left <= 0) return;
        event.getToolTip().add(Component.translatable("tooltip.rallyguard.consecrated",
                String.format(Locale.ROOT, "%.1f", left / (double) DAY_TICKS)).withStyle(ChatFormatting.GOLD));
    }

    /** A player's weapons decay too: every 5 s the server looks at their inventory once. */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide || (p.tickCount + p.getId()) % PLAYER_CHECK_EVERY != 0) return;
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (marked(st)) active(st, p.level());
        }
    }
}
