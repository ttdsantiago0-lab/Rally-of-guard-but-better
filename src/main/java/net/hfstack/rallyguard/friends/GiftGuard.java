package net.hfstack.rallyguard.friends;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.GuardRoster;
import net.hfstack.rallyguard.contract.SquadRegistry;
import net.hfstack.rallyguard.order.CommanderSelection;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2026-12-30: {@code /entregar <jugador>} offers one guard (the only one selected, or the nearest of yours within 8
 * blocks) to a player within 32 blocks, who accepts with {@code /entregar aceptar}. The guard keeps its name, rank,
 * traits and gear (all stored by the guard's own UUID); it leaves its squad and the giver's selection.
 */
public final class GiftGuard {
    private record Offer(UUID guard, UUID from, long until) {
    }

    /** receiver -> last offer. */
    private static final Map<UUID, Offer> OFFERS = new HashMap<>();

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("entregar")
                .then(Commands.literal("aceptar").executes(GiftGuard::accept))
                .then(Commands.argument("jugador", EntityArgument.player()).executes(GiftGuard::offer)));
    }

    private static int offer(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        ServerPlayer other = EntityArgument.getPlayer(c, "jugador");
        if (me == other || me.level() != other.level() || me.distanceToSqr(other) > 32.0D * 32.0D) {
            return say(me, Component.translatable("rallyguard.gift.far"));
        }
        Guard g = pick(me);
        if (g == null) return say(me, Component.translatable("rallyguard.gift.none"));
        OFFERS.put(other.getUUID(), new Offer(g.getUUID(), me.getUUID(), me.server.getTickCount() + 1200L));
        say(me, Component.translatable("rallyguard.gift.offered", g.getDisplayName(), other.getDisplayName()));
        other.sendSystemMessage(Component.translatable("rallyguard.gift.offer", me.getDisplayName(), g.getDisplayName())
                .withStyle(ChatFormatting.YELLOW).append(" ").append(Component.translatable("rallyguard.war.accept")
                        .withStyle(s -> s.withColor(ChatFormatting.GREEN).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/entregar aceptar")))));
        return 1;
    }

    private static Guard pick(ServerPlayer me) {
        ServerLevel level = me.serverLevel();
        var selected = CommanderSelection.of(me.getUUID());
        if (selected.size() == 1 && level.getEntity(selected.iterator().next()) instanceof Guard g && g.isAlive()
                && GuardOwnership.isOwnedBy(g, me.getUUID())) return g;
        return level.getEntitiesOfClass(Guard.class, me.getBoundingBox().inflate(8.0D),
                        g -> g.isAlive() && GuardOwnership.isOwnedBy(g, me.getUUID())).stream()
                .min(java.util.Comparator.comparingDouble(me::distanceToSqr)).orElse(null);
    }

    private static int accept(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer me = c.getSource().getPlayerOrException();
        Offer o = OFFERS.remove(me.getUUID());
        if (o == null || o.until() < me.server.getTickCount() || !(me.serverLevel().getEntity(o.guard()) instanceof Guard g)
                || !g.isAlive() || !GuardOwnership.isOwnedBy(g, o.from())) return say(me, Component.translatable("rallyguard.gift.expired"));
        int cap = RallyConfig.i(RallyConfig.MAX_GUARDS_PER_PLAYER, 20);
        if (cap > 0 && GuardRoster.get(me.serverLevel()).countOwnedBy(me.getUUID()) >= cap) {
            return say(me, Component.translatable("gui.rallyguard.hire.cap", cap));
        }
        transfer(me.serverLevel(), g, me.getUUID());
        me.server.getPlayerList().broadcastSystemMessage(Component.translatable("rallyguard.gift.done", g.getDisplayName(),
                me.getDisplayName()).withStyle(ChatFormatting.GREEN), false);
        return 1;
    }

    public static void transfer(ServerLevel level, Guard g, UUID to) {
        SquadRegistry.get(level).unassign(g.getUUID());
        CommanderSelection.forgetGuard(g.getUUID());
        net.hfstack.rallyguard.order.CommandTargeting.disengage(g);
        g.setFollowing(false);
        g.setOwnerId(to);
        GuardRoster.get(level).recordSnapshot(g.getUUID(), to, g.getName().getString(), false, GuardOwnership.describeMount(g),
                GuardOwnership.describeArmor(g), level.getGameTime(), level.dimension().location().toString(), g.blockPosition());
    }

    private static int say(ServerPlayer p, Component line) {
        p.sendSystemMessage(line.copy().withStyle(ChatFormatting.GRAY));
        return 0;
    }

    public static List<String> selfTest(ServerLevel level, net.minecraft.core.BlockPos at) {
        UUID a = new UUID(12L, 1L), b = new UUID(12L, 2L);
        Guard g = tallestegg.guardvillagers.GuardEntityType.GUARD.get().spawn(level, at, net.minecraft.world.entity.MobSpawnType.COMMAND);
        g.setOwnerId(a);
        SquadRegistry.get(level).assign(g.getUUID(), a, "Prueba");
        GuardRoster r = GuardRoster.get(level);
        int before = r.countOwnedBy(b);
        transfer(level, g, b);
        boolean ok = GuardOwnership.isOwnedBy(g, b) && SquadRegistry.get(level).squadOf(g.getUUID()).isEmpty()
                && r.countOwnedBy(b) == before + 1 && r.countOwnedBy(a) == 0;
        r.remove(g.getUUID());
        g.discard();
        return List.of((ok ? "PASS " : "FAIL ") + "entregar un guardia cambia dueno, escuadra y lista");
    }
}
