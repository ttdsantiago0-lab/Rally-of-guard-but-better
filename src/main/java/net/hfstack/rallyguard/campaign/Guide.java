package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.List;
import java.util.function.Predicate;

/**
 * 2026-12-30: the first ten minutes, in the chat. {@code /guia} shows the step the player is on; each one is noticed when it
 * is done and the next one appears. {@code /guia todo} lists every command as buttons, {@code /guia saltar} turns it off.
 * A player who joins for the first time gets the first step by itself.
 */
public final class Guide {
    private static final String STEP = "rallyguard:guide";
    private static final int OFF = 99;

    private static final List<Predicate<ServerPlayer>> STEPS = List.of(
            p -> !guards(p).isEmpty(),
            p -> guards(p).stream().anyMatch(g -> CommandTargeting.postOf(g) != null || g.isFollowing()),
            p -> !HqRegistry.get(p.serverLevel()).ownedBy(p.getUUID()).isEmpty(),
            p -> Markets.Book.get(p.serverLevel()).all().stream().anyMatch(m -> m.owner.equals(p.getUUID())),
            p -> Markets.Book.get(p.serverLevel()).all().stream().anyMatch(m -> m.reserve(p.getUUID()) > 0),
            p -> !Bands.Book.get(p.serverLevel()).bands.values().stream().filter(b -> b.known.contains(p.getUUID())).toList().isEmpty());

    private static List<Guard> guards(ServerPlayer p) {
        return p.serverLevel().getEntitiesOfClass(Guard.class, p.getBoundingBox().inflate(48.0D), g -> GuardOwnership.isOwnedBy(g, p.getUUID()));
    }

    private static CompoundTag data(Player p) {
        CompoundTag all = p.getPersistentData();
        if (!all.contains(Player.PERSISTED_NBT_TAG)) all.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return all.getCompound(Player.PERSISTED_NBT_TAG); // survives death
    }

    private static void show(ServerPlayer p, int step) {
        if (step >= STEPS.size()) {
            p.sendSystemMessage(Kit.text("guide.end").withStyle(ChatFormatting.GOLD).append(" ").append(Kit.button(Kit.text("guide.b.all"), "/guia todo", false)).append(" ").append(Kit.text("guide.panel", Component.keybind("key.rallyguard.campaign")).withStyle(ChatFormatting.AQUA)));
            return;
        }
        p.sendSystemMessage(Kit.text("guide.head", step + 1, STEPS.size()).withStyle(ChatFormatting.GOLD).append(" ").append(Kit.text("guide." + (step + 1)).withStyle(ChatFormatting.WHITE)));
    }

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !RallyConfig.on(RallyConfig.GUIDE) || data(p).contains(STEP)) return;
        data(p).putInt(STEP, 0);
        p.sendSystemMessage(Kit.text("guide.hello").withStyle(ChatFormatting.GOLD).append(" ").append(Kit.button(Kit.text("guide.b.skip"), "/guia saltar", false)));
        p.sendSystemMessage(Kit.text("guide.panel", Component.keybind("key.rallyguard.campaign")).withStyle(ChatFormatting.AQUA));
        show(p, 0);
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 40 != 21 || !RallyConfig.on(RallyConfig.GUIDE)) return;
        for (ServerPlayer p : event.getServer().getPlayerList().getPlayers()) advance(p);
    }

    /** Moves the player on if the step they are on is done; whether it did. */
    static boolean advance(ServerPlayer p) {
        CompoundTag d = data(p);
        int step = d.contains(STEP) ? d.getInt(STEP) : OFF;
        if (step >= STEPS.size() || !STEPS.get(step).test(p)) return false;
        d.putInt(STEP, step + 1 >= STEPS.size() ? OFF : step + 1);
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.6F, 1.2F);
        show(p, step + 1);
        return true;
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("guia").executes(Guide::now)
                .then(Commands.literal("todo").executes(Guide::all))
                .then(Commands.literal("saltar").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    data(p).putInt(STEP, OFF);
                    return Kit.ok(p, "guide.off");
                }))
                .then(Commands.literal("reiniciar").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    data(p).putInt(STEP, 0);
                    show(p, 0);
                    return 1;
                })));
    }

    private static int now(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        int step = data(p).getInt(STEP);
        if (step >= STEPS.size()) return all(c);
        show(p, step);
        return 1;
    }

    private static final String[][] ALL = {{"war", "/guerra estado", "/guerra declarar "}, {"arena", "/arena estado", "/arena crear 12"}, {"duel", "/duelo "}, {"market", "/mercado"}, {"caravan", "/caravana lista"},
            {"mission", "/mision explorar ", "/mision quemar", "/mision saquear", "/mision secuestrar", "/mision rescatar", "/mision asesinar "}, {"engineer", "/ingeniero puente", "/ingeniero parapeto", "/ingeniero trinchera", "/ingeniero plano", "/ingeniero manivela", "/ingeniero canon", "/ingeniero catapulta", "/ingeniero torreta", "/ingeniero radar", "/ingeniero trabuquete", "/ingeniero operar", "/ingeniero barco ", "/ingeniero muelle", "/ingeniero molino"}, {"powers", "/poder", "/emboscada", "/nigromante caidos", "/entrenar", "/mago escuela "}, {"battle", "/batalla"}, {"bounty", "/recompensa poner "}, {"sea", "/abordar"}, {"prisoners", "/prisionero rescate ", "/prisionero alistar ", "/prisionero soltar ", "/prisionero arena"}, {"works", "/obra coliseo", "/obra mercado", "/obra aldea", "/obra casa ", "/obra muralla", "/arena desafio"}, {"bands", "/faccion lista"},
            {"uniform", "/uniforme"}, {"gift", "/entregar "}, {"chronicle", "/cronica"}};

    private static int all(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        for (String[] line : ALL) {
            MutableComponent out = Kit.text("guide.all." + line[0]).withStyle(ChatFormatting.WHITE);
            for (int i = 1; i < line.length; i++) out.append(" ").append(Kit.button(Component.literal(line[i].strip()), line[i], line[i].endsWith(" ") || line[i].contains("crear")));
            p.sendSystemMessage(out);
        }
        return ALL.length;
    }
}
