package net.hfstack.rallyguard.faction;

import net.hfstack.rallyguard.contract.GuardOwnership;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** 2026-12-31: a faction's clothes, won from its veterans and chiefs. Put on one of your own guards; click again with shears to take them back. */
public final class OutfitItem extends Item {
    public final Culture culture;
    private final int tier;

    public OutfitItem(Culture culture, int tier, Properties properties) {
        super(properties);
        this.culture = culture;
        this.tier = tier;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.rallyguard.outfit").withStyle(ChatFormatting.GRAY));
    }

    public static final class Events {
        @SubscribeEvent
        public void onClick(PlayerInteractEvent.EntityInteract event) {
            if (!(event.getTarget() instanceof Guard g) || event.getHand() != InteractionHand.MAIN_HAND || !g.isAlive()) return;
            ItemStack hand = event.getEntity().getMainHandItem();
            boolean cut = hand.is(net.minecraft.world.item.Items.SHEARS) && Look.of(g) != null, put = hand.getItem() instanceof OutfitItem;
            if (!cut && !put) return;
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
            if (event.getLevel().isClientSide() || !GuardOwnership.isOwnedBy(g, event.getEntity().getUUID())) return;
            Look.Worn old = Look.of(g);
            if (old != null) {
                Look.remove(g);
                if (!g.getPersistentData().getBoolean("rallyguard:kin")) g.spawnAtLocation(new ItemStack(net.hfstack.rallyguard.item.ModItems.outfit(old.culture(), old.tier() == Look.CHIEF)));
            }
            if (put) {
                OutfitItem o = (OutfitItem) hand.getItem();
                Look.wear(g, o.culture, o.tier, Look.Mark.NONE);
                g.getPersistentData().remove("rallyguard:kin"); // these are yours, not what they came in
                if (!event.getEntity().hasInfiniteMaterials()) hand.shrink(1);
            }
            event.getLevel().playSound(null, g.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }

        @SubscribeEvent
        public void onRegister(RegisterCommandsEvent event) {
            event.getDispatcher().register(Commands.literal("atuendo").requires(s -> s.hasPermission(2)).then(Commands.argument("quien", EntityArgument.entities()).then(Commands.argument("cultura", com.mojang.brigadier.arguments.StringArgumentType.word())
                    .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Culture.values()).map(x -> x.name().toLowerCase(Locale.ROOT)), b))
                    .then(Commands.argument("rango", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 2)).executes(c -> {
                        Culture k = Arrays.stream(Culture.values()).filter(x -> x.name().equalsIgnoreCase(com.mojang.brigadier.arguments.StringArgumentType.getString(c, "cultura"))).findFirst().orElse(Culture.WILD);
                        int n = 0;
                        for (var e : EntityArgument.getEntities(c, "quien")) if (e instanceof Guard g) {
                            Look.wear(g, k, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "rango"), Look.Mark.BANDITS);
                            n++;
                        }
                        return n;
                    })))));
        }
    }
}
