package net.hfstack.rallyguard.friends;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.command.CommandStructure;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.SquadRegistry;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.network.payload.UniformsS2CPayload;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BannerPatterns;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

/**
 * 2026-12-30 (David): uniforms. {@code /uniforme} with a banner in hand makes it the uniform of all your guards;
 * {@code /uniforme quitar} takes it off. Visual only. The server sends every client the complete list of uniforms (on
 * join and on change) and, every {@link #CAPTAINS_EVERY} ticks if it changed, which guards are captains. The drawing is
 * {@code client/UniformLayer}; this class never touches client classes.
 */
public final class Uniforms {
    private static final int CAPTAINS_EVERY = 100;

    /** Server: the captains last sent. */
    private static Set<UUID> sentCaptains = Set.of();
    /** Client copy (replaced whole by each payload, read by the render thread). */
    private static volatile Map<UUID, UniformRegistry.Uniform> clientUniforms = Map.of();
    private static volatile Set<UUID> clientCaptains = Set.of();

    public Uniforms() {
    }

    // ---- client copy ----

    public static void receive(UniformsS2CPayload payload) {
        Map<UUID, UniformRegistry.Uniform> map = new HashMap<>();
        for (UniformRegistry.Uniform u : payload.uniforms()) map.put(u.owner(), u);
        clientUniforms = map;
        clientCaptains = Set.copyOf(payload.captains());
    }

    /** Client side: the uniform a guard of {@code owner} wears, or null. */
    @Nullable
    public static UniformRegistry.Uniform worn(@Nullable UUID owner) {
        return owner == null ? null : clientUniforms.get(owner);
    }

    /** Client side: whether this guard is a squad captain. */
    public static boolean captain(UUID guard) {
        return clientCaptains.contains(guard);
    }

    // ---- server ----

    private static boolean on() {
        return RallyConfig.on(RallyConfig.UNIFORMS);
    }

    private static UniformsS2CPayload state(MinecraftServer server) {
        if (!on()) return new UniformsS2CPayload(List.of(), List.of());
        return new UniformsS2CPayload(List.copyOf(UniformRegistry.get(server.overworld()).all()), List.copyOf(sentCaptains));
    }

    @SubscribeEvent
    public void onJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) PacketDistributor.sendToPlayer(player, state(player.server));
    }

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % CAPTAINS_EVERY != 0 || !on() || server.getPlayerList().getPlayerCount() == 0) return;
        UniformRegistry registry = UniformRegistry.get(server.overworld());
        if (registry.all().isEmpty()) return;
        Set<UUID> now = new TreeSet<>();
        for (ServerLevel level : server.getAllLevels()) {
            Map<String, List<Guard>> units = new HashMap<>();
            SquadRegistry squads = SquadRegistry.get(level);
            for (Guard g : GuardStanceHandler.loaded(level.dimension())) {
                UUID owner = GuardOwnership.getOwner(g);
                if (owner == null || !g.isAlive() || registry.of(owner) == null) continue;
                String path = squads.pathOf(g.getUUID()).orElse("");
                if (!path.isEmpty()) units.computeIfAbsent(owner + "#" + path, k -> new ArrayList<>()).add(g);
            }
            for (List<Guard> unit : units.values()) {
                Guard captain = unit.size() < 2 ? null : CommandStructure.captainOf(unit);
                if (captain != null) now.add(captain.getUUID());
            }
        }
        for (ServerLevel level : server.getAllLevels()) for (Guard g : GuardStanceHandler.loaded(level.dimension())) {
            UUID owner = GuardOwnership.getOwner(g);
            if (owner != null && g.isAlive() && registry.of(owner) != null) Badge.pin(g, Badge.earned(g, now.contains(g.getUUID())));
        }
        if (now.equals(sentCaptains)) return;
        sentCaptains = now;
        PacketDistributor.sendToAllPlayers(state(server));
    }

    @SubscribeEvent
    public void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("uniforme")
                .executes(Uniforms::choose)
                .then(Commands.literal("quitar").executes(Uniforms::takeOff))
                .then(cuts())
                .then(Commands.literal("armadura").then(Commands.literal("encima").executes(c -> change(c, "over", u -> new UniformRegistry.Uniform(u.owner(), u.base(), u.patterns(), u.cut(), UniformRegistry.Armour.OVER, u.self()))))
                        .then(Commands.literal("oculta").executes(c -> change(c, "hidden", u -> new UniformRegistry.Uniform(u.owner(), u.base(), u.patterns(), u.cut(), UniformRegistry.Armour.HIDDEN, u.self()))))
                        .then(Commands.literal("debajo").executes(c -> change(c, "under", u -> new UniformRegistry.Uniform(u.owner(), u.base(), u.patterns(), u.cut(), UniformRegistry.Armour.UNDER, u.self())))))
                .then(Commands.literal("yo").executes(c -> change(c, "self", u -> new UniformRegistry.Uniform(u.owner(), u.base(), u.patterns(), u.cut(), u.armour(), !u.self())))));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> cuts() {
        var corte = Commands.literal("corte");
        String[] names = {"estandarte", "gala", "campana", "linea", "tactico"};
        for (int i = 0; i < names.length; i++) {
            UniformRegistry.Cut cut = UniformRegistry.Cut.values()[i];
            corte.then(Commands.literal(names[i]).executes(c -> change(c, cut.id(), u -> new UniformRegistry.Uniform(u.owner(), u.base(), u.patterns(), cut, u.armour(), u.self()))));
        }
        return corte;
    }

    private static int change(CommandContext<CommandSourceStack> c, String said, java.util.function.UnaryOperator<UniformRegistry.Uniform> how) throws CommandSyntaxException {
        ServerPlayer player = c.getSource().getPlayerOrException();
        UniformRegistry r = UniformRegistry.get(player.serverLevel());
        UniformRegistry.Uniform u = r.of(player.getUUID());
        if (u == null) { // no banner chosen yet: the one in hand, or plain white
            ItemStack held = player.getMainHandItem();
            r.set(player.getUUID(), held.getItem() instanceof BannerItem b ? b.getColor() : DyeColor.BLUE, held.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY));
            u = r.of(player.getUUID());
        }
        r.set(how.apply(u));
        PacketDistributor.sendToAllPlayers(state(player.server));
        c.getSource().sendSuccess(() -> Component.translatable("gui.rallyguard.uniform." + said), false);
        return 1;
    }

    private static int choose(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer player = c.getSource().getPlayerOrException();
        if (!on()) {
            c.getSource().sendFailure(Component.translatable("gui.rallyguard.uniform.off"));
            return 0;
        }
        ItemStack banner = player.getMainHandItem().getItem() instanceof BannerItem ? player.getMainHandItem() : player.getOffhandItem();
        if (!(banner.getItem() instanceof BannerItem item)) {
            c.getSource().sendFailure(Component.translatable("gui.rallyguard.uniform.need_banner"));
            return 0;
        }
        UniformRegistry.get(player.serverLevel()).set(player.getUUID(), item.getColor(),
                banner.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY));
        PacketDistributor.sendToAllPlayers(state(player.server));
        c.getSource().sendSuccess(() -> Component.translatable("gui.rallyguard.uniform.set"), false);
        return 1;
    }

    private static int takeOff(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer player = c.getSource().getPlayerOrException();
        if (!UniformRegistry.get(player.serverLevel()).remove(player.getUUID())) {
            c.getSource().sendFailure(Component.translatable("gui.rallyguard.uniform.none"));
            return 0;
        }
        PacketDistributor.sendToAllPlayers(state(player.server));
        c.getSource().sendSuccess(() -> Component.translatable("gui.rallyguard.uniform.removed"), false);
        return 1;
    }

    // ---- self test ----

    /** Saves a uniform with one pattern, reads it back from NBT and removes it. The world's registry is not touched. */
    public static List<String> selfTest(ServerLevel level, BlockPos at) {
        List<String> out = new ArrayList<>();
        try {
            HolderLookup.Provider registries = level.registryAccess();
            BannerPatternLayers patterns = new BannerPatternLayers.Builder()
                    .add(registries.lookupOrThrow(Registries.BANNER_PATTERN).getOrThrow(BannerPatterns.CROSS), DyeColor.YELLOW)
                    .build();
            UUID owner = UUID.randomUUID();
            UniformRegistry r = new UniformRegistry();
            r.set(owner, DyeColor.RED, patterns);
            r.set(new UniformRegistry.Uniform(owner, DyeColor.RED, patterns, UniformRegistry.Cut.LINE, UniformRegistry.Armour.HIDDEN, true));
            UniformRegistry back = UniformRegistry.load(r.save(new CompoundTag(), registries), registries);
            UniformRegistry.Uniform u = back.of(owner);
            out.add((u != null && u.base() == DyeColor.RED && u.patterns().equals(patterns) && u.cut() == UniformRegistry.Cut.LINE && u.armour() == UniformRegistry.Armour.HIDDEN && u.self() ? "PASS" : "FAIL")
                    + " uniforme: se guarda y se relee con color y dibujo (" + u + ")");
            boolean removed = back.remove(owner);
            UniformRegistry empty = UniformRegistry.load(back.save(new CompoundTag(), registries), registries);
            out.add((removed && empty.of(owner) == null && !empty.remove(owner) ? "PASS" : "FAIL") + " uniforme: se quita y no vuelve");
        } catch (RuntimeException e) {
            out.add("FAIL uniforme: " + e);
        }
        return out;
    }
}
