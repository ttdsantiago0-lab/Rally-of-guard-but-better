package net.hfstack.rallyguard.friends;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.config.RallyConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 2026-12-30: {@code /guerra} for every player (no operator needed): {@code declarar}, {@code paz} and {@code alianza}
 * with another online player, and {@code estado}. War is declared by one side; peace and alliance are offered and the
 * other side accepts with the same command (or the chat button), within {@link #OFFER_TICKS}. Leaving an alliance is
 * one-sided ({@code neutral}). Also keeps allies from hurting each other's guards.
 */
public final class WarCommands {
    private static final int OFFER_TICKS = 2 * 60 * 20;

    private record Offer(WarRegistry.Relation relation, long until) {
    }

    /** from -> (to -> offer); gone on restart. */
    private static final Map<UUID, Map<UUID, Offer>> OFFERS = new HashMap<>();

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("guerra")
                .executes(WarCommands::status)
                .then(Commands.literal("estado").executes(WarCommands::status))
                .then(Commands.literal("declarar").then(Commands.argument("jugador", EntityArgument.player())
                        .executes(WarCommands::declare)))
                .then(Commands.literal("paz").then(Commands.argument("jugador", EntityArgument.player())
                        .executes(c -> offer(c, WarRegistry.Relation.NEUTRAL))))
                .then(Commands.literal("alianza").then(Commands.argument("jugador", EntityArgument.player())
                        .executes(c -> offer(c, WarRegistry.Relation.ALLY)))));
    }

    private static int declare(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        ServerPlayer other = EntityArgument.getPlayer(c, "jugador");
        if (refused(me, other)) return 0;
        WarRegistry wars = WarRegistry.get(me.server);
        if (wars.relation(me.getUUID(), other.getUUID()) == WarRegistry.Relation.WAR) {
            me.sendSystemMessage(Component.translatable("rallyguard.war.already", other.getDisplayName()).withStyle(ChatFormatting.GRAY));
            return 0;
        }
        wars.set(me.getUUID(), other.getUUID(), WarRegistry.Relation.WAR);
        forgetOffers(me.getUUID(), other.getUUID());
        me.server.getPlayerList().broadcastSystemMessage(Component.translatable("rallyguard.war.declared",
                me.getDisplayName(), other.getDisplayName()).withStyle(ChatFormatting.RED), false);
        horn(me);
        horn(other);
        return 1;
    }

    /** Peace or alliance: the first to ask offers, the second to ask the same accepts. */
    private static int offer(CommandContext<CommandSourceStack> c, WarRegistry.Relation wanted) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        ServerPlayer other = EntityArgument.getPlayer(c, "jugador");
        if (refused(me, other)) return 0;
        WarRegistry wars = WarRegistry.get(me.server);
        WarRegistry.Relation now = wars.relation(me.getUUID(), other.getUUID());
        if (now == wanted) {
            me.sendSystemMessage(Component.translatable("rallyguard.war.nothing", other.getDisplayName()).withStyle(ChatFormatting.GRAY));
            return 0;
        }
        if (wanted == WarRegistry.Relation.NEUTRAL && now == WarRegistry.Relation.ALLY) { // leaving an alliance is one-sided
            wars.set(me.getUUID(), other.getUUID(), WarRegistry.Relation.NEUTRAL);
            announce(me.server, "rallyguard.war.alliance_over", me, other, ChatFormatting.YELLOW);
            return 1;
        }
        long tick = me.server.getTickCount();
        Offer theirs = OFFERS.getOrDefault(other.getUUID(), Map.of()).get(me.getUUID());
        if (theirs != null && theirs.relation() == wanted && theirs.until() >= tick) {
            wars.set(me.getUUID(), other.getUUID(), wanted);
            forgetOffers(me.getUUID(), other.getUUID());
            announce(me.server, wanted == WarRegistry.Relation.ALLY ? "rallyguard.war.allied" : "rallyguard.war.peace", me, other,
                    ChatFormatting.GREEN);
            return 1;
        }
        OFFERS.computeIfAbsent(me.getUUID(), k -> new HashMap<>()).put(other.getUUID(), new Offer(wanted, tick + OFFER_TICKS));
        String word = wanted == WarRegistry.Relation.ALLY ? "alianza" : "paz";
        me.sendSystemMessage(Component.translatable("rallyguard.war.offered", other.getDisplayName()).withStyle(ChatFormatting.GRAY));
        MutableComponent accept = Component.translatable("rallyguard.war.accept").withStyle(s -> s.withColor(ChatFormatting.GREEN)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/guerra " + word + " " + me.getGameProfile().getName())));
        other.sendSystemMessage(Component.translatable("rallyguard.war.offer_" + (wanted == WarRegistry.Relation.ALLY ? "ally" : "peace"),
                me.getDisplayName()).withStyle(ChatFormatting.YELLOW).append(" ").append(accept));
        return 1;
    }

    private static int status(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        int shown = 0;
        for (var e : WarRegistry.get(me.server).all().entrySet()) {
            WarRegistry.Pair p = e.getKey();
            if (!p.a().equals(me.getUUID()) && !p.b().equals(me.getUUID())) continue;
            UUID them = p.a().equals(me.getUUID()) ? p.b() : p.a();
            me.sendSystemMessage(Component.translatable("rallyguard.war.status_" + e.getValue().name().toLowerCase(java.util.Locale.ROOT),
                    nameOf(me.server, them)).withStyle(e.getValue() == WarRegistry.Relation.WAR ? ChatFormatting.RED : ChatFormatting.GREEN));
            shown++;
        }
        if (shown == 0) me.sendSystemMessage(Component.translatable("rallyguard.war.status_none").withStyle(ChatFormatting.GRAY));
        return shown;
    }

    private static boolean refused(ServerPlayer me, ServerPlayer other) {
        String why = !RallyConfig.on(RallyConfig.WAR) ? "rallyguard.war.off" : me == other ? "rallyguard.war.self" : null;
        if (why == null) return false;
        me.sendSystemMessage(Component.translatable(why).withStyle(ChatFormatting.GRAY));
        return true;
    }

    private static void forgetOffers(UUID a, UUID b) {
        OFFERS.getOrDefault(a, new HashMap<>()).remove(b);
        OFFERS.getOrDefault(b, new HashMap<>()).remove(a);
    }

    private static void announce(MinecraftServer server, String key, ServerPlayer me, ServerPlayer other, ChatFormatting color) {
        server.getPlayerList().broadcastSystemMessage(Component.translatable(key, me.getDisplayName(), other.getDisplayName())
                .withStyle(color), false);
    }

    private static void horn(ServerPlayer p) {
        p.playNotifySound(SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 32.0F, 1.0F);
    }

    private static String nameOf(MinecraftServer server, UUID id) {
        return server.getProfileCache() == null ? id.toString().substring(0, 8)
                : server.getProfileCache().get(id).map(com.mojang.authlib.GameProfile::getName).orElse(id.toString().substring(0, 8));
    }

    /** An ally's guard is never a target (whatever goal or stance picks it), nor is the ally. */
    @SubscribeEvent
    public void onTarget(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Guard g && event.getNewAboutToBeSetTarget() != null
                && alliedSides(g, event.getNewAboutToBeSetTarget())) event.setCanceled(true);
    }

    /** Nor do stray arrows and sweeps between allied guards hurt (a duel does). */
    @SubscribeEvent
    public void onHurt(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof Guard g && alliedSides(g, event.getEntity())) event.setCanceled(true);
    }

    private static boolean alliedSides(Guard g, net.minecraft.world.entity.LivingEntity other) {
        if (Duels.opponents(g, other)) return false;
        UUID mine = net.hfstack.rallyguard.contract.GuardOwnership.getOwner(g);
        UUID theirs = other instanceof ServerPlayer p ? p.getUUID() : net.hfstack.rallyguard.contract.GuardOwnership.getOwner(other);
        return WarRegistry.allied(g.level(), mine, theirs);
    }
}
