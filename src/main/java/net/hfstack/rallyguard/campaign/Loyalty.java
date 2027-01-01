package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * 2027-01-01 (David, D-0013 and "traición" in {@code docs/GUERRILLAS_Y_DIPLOMACIA.md} §4.3): how much each guard is its
 * owner's, 0 to 100. It goes up with the pay, with victories and rewards, and with the years; down with unpaid mornings,
 * with comrades who fall beside it and with the owner's own blows. Below 30 it says so, once a day, and there is still time:
 * {@code /lealtad premiar}. Below 15, some morning, it goes: over to an enemy of its owner who is at war and online, or,
 * when three or more leave together, they make a band of their own with what they carry; otherwise, it just walks away.
 * Veterans of rank 4 never sell themselves. It only happens with the owner online.
 */
public final class Loyalty {
    private static final String TAG = "rallyguard:loyalty", TOLD = "rallyguard:loyaltyTold";
    private static final int START = 70, MUTTERS = 30, LEAVES = 15;
    static int left;

    public static int of(Guard g) {
        return g.getPersistentData().contains(TAG) ? g.getPersistentData().getInt(TAG) : START;
    }

    public static void set(Guard g, int n) {
        g.getPersistentData().putInt(TAG, Math.clamp(n, 0, 100));
    }

    public static void change(Guard g, int by) {
        if (RallyConfig.on(RallyConfig.LOYALTY)) set(g, of(g) + by);
    }

    private static boolean counts(ServerLevel level, Guard g) {
        UUID o = GuardOwnership.getOwner(g);
        return o != null && !Bands.isBand(level, o) && !net.hfstack.rallyguard.power.Necromancer.risen(g) && !g.getPersistentData().contains("rallyguard:mercUntil");
    }

    private static boolean iron(Guard g) {
        return Veterancy.rank(g) >= 4 || Veterancy.hasRare(g, net.hfstack.rallyguard.veterancy.RareTrait.IRON_HEART);
    }

    static List<Guard> men(ServerLevel level, UUID owner) {
        return GuardStanceHandler.loaded(level.dimension()).stream().filter(g -> g.isAlive() && GuardOwnership.isOwnedBy(g, owner) && counts(level, g)).toList();
    }

    /** VillageTribute, each morning once the wages are settled. */
    public static void payday(ServerLevel level, UUID owner, boolean paid, int unpaidDays) {
        if (!RallyConfig.on(RallyConfig.LOYALTY)) return;
        List<Guard> men = men(level, owner), going = new ArrayList<>();
        for (Guard g : men) {
            if (paid) change(g, of(g) < 90 ? 3 : 0);
            else change(g, iron(g) ? -3 : -6 - 2 * Math.min(4, unpaidDays));
            long day = level.getServer().overworld().getDayTime() / 24000L;
            if (of(g) < LEAVES && !iron(g) && !Travel.busy(g) && level.random.nextInt(3) > 0) going.add(g);
            else if (of(g) < MUTTERS && g.getPersistentData().getLong(TOLD) != day) {
                g.getPersistentData().putLong(TOLD, day);
                Kit.tell(level.getServer(), owner, Kit.text("loyal.mutters", g.getDisplayName()).withStyle(ChatFormatting.YELLOW).append(" ").append(Kit.button(Kit.text("loyal.b.reward"), "/lealtad premiar", false)));
            }
        }
        if (!going.isEmpty() && (Kit.player(level.getServer(), owner) != null || WarRegistry.TEST_ONLINE.contains(owner))) leave(level, owner, going);
    }

    static void leave(ServerLevel level, UUID owner, List<Guard> going) {
        ServerPlayer rival = level.getServer().getPlayerList().getPlayers().stream().filter(p -> !p.getUUID().equals(owner) && WarRegistry.atWar(level, owner, p.getUUID()) && !Kit.full(p, 1)).findFirst().orElse(null);
        String whose = Chronicle.playerName(level.getServer(), owner);
        left += going.size();
        if (rival != null) {
            for (Guard g : going) {
                if (Kit.full(rival, 1)) break;
                turn(level, g, rival.getUUID());
                Kit.tell(level.getServer(), owner, Kit.text("loyal.sold", g.getDisplayName(), rival.getDisplayName()).withStyle(ChatFormatting.DARK_RED));
                Kit.tell(level.getServer(), rival.getUUID(), Kit.text("loyal.joins", g.getDisplayName(), whose).withStyle(ChatFormatting.GREEN));
            }
            Chronicle.add(level, "turncoats", whose, rival.getGameProfile().getName(), String.valueOf(going.size()));
            return;
        }
        if (going.size() >= 3) {
            Guard head = going.stream().max(Comparator.comparingInt(Veterancy::rank)).orElseThrow();
            Bands.Band b = Bands.found(level, head.position(), Bands.Kind.BANDITS);
            if (b != null) {
                b.name = Kit.text("loyal.band", head.getDisplayName()).getString();
                b.power = Math.clamp(going.size() + 2L, 4, 10);
                Bands.learn(level, b, owner);
                Bands.dirty(level);
                Kit.tell(level.getServer(), owner, Kit.text("loyal.mutiny", going.size(), head.getDisplayName(), b.name).withStyle(ChatFormatting.DARK_RED));
                Chronicle.add(level, "mutiny", whose, b.name);
                going.forEach(g -> away(level, g));
                return;
            }
        }
        for (Guard g : going) {
            Kit.tell(level.getServer(), owner, Kit.text("loyal.left", g.getDisplayName()).withStyle(ChatFormatting.RED));
            away(level, g);
        }
    }

    /** Changes hands on the spot: out of its squad, with its gear and its history. */
    static void turn(ServerLevel level, Guard g, UUID to) {
        net.hfstack.rallyguard.contract.SquadRegistry.get(level).unassign(g.getUUID());
        net.hfstack.rallyguard.order.CommandTargeting.disengage(g);
        g.setOwnerId(to);
        set(g, 50);
        GuardModes.postHere(g);
        level.sendParticles(ParticleTypes.SMOKE, g.getX(), g.getY(1.0D), g.getZ(), 12, 0.3D, 0.5D, 0.3D, 0.01D);
    }

    private static void away(ServerLevel level, Guard g) {
        g.stopRiding();
        Travel.setBusy(g, "leaving");
        net.hfstack.rallyguard.contract.SquadRegistry.get(level).unassign(g.getUUID());
        Vec3 to = g.position().add(new Vec3(1, 0, 0).yRot(level.random.nextFloat() * 6.28F).scale(28.0D));
        net.minecraft.core.BlockPos q = Kit.ground(level, to.x, to.z);
        GuardModes.postAndMove(g, q == null ? to : Vec3.atBottomCenterOf(q), 1.0D);
        Kit.later(level.getServer(), 400, () -> {
            if (!g.isAlive() || g.isRemoved()) return;
            level.sendParticles(ParticleTypes.POOF, g.getX(), g.getY(0.5D), g.getZ(), 12, 0.3D, 0.5D, 0.3D, 0.01D);
            net.hfstack.rallyguard.event.GuardRosterCleanupHandler.forget(level, g.getUUID());
            g.discard();
        });
    }

    // ==== What moves it ====

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level) || !RallyConfig.on(RallyConfig.LOYALTY)) return;
        if (event.getEntity() instanceof Guard dead) {
            UUID owner = GuardOwnership.getOwner(dead);
            if (owner == null || Bands.isBand(level, owner)) return;
            for (Guard g : level.getEntitiesOfClass(Guard.class, dead.getBoundingBox().inflate(16.0D), x -> x != dead && GuardOwnership.isOwnedBy(x, owner))) if (level.random.nextInt(3) == 0) change(g, -1);
        }
        if (event.getSource().getEntity() instanceof Guard k && event.getEntity().getMaxHealth() >= 100.0F) for (Guard g : level.getEntitiesOfClass(Guard.class, k.getBoundingBox().inflate(24.0D), x -> GuardOwnership.isOwnedBy(x, GuardOwnership.getOwner(k)))) change(g, 4); // the day we killed the beast
        else if (event.getSource().getEntity() instanceof Guard k && level.random.nextInt(4) == 0) change(k, 1);
    }

    @SubscribeEvent
    public void onHurt(LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof Guard g && event.getSource().getEntity() instanceof ServerPlayer p && GuardOwnership.isOwnedBy(g, p.getUUID()) && event.getNewDamage() > 0) change(g, -5);
    }

    // ==== Commands ====

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("lealtad").executes(Loyalty::list).then(Commands.literal("premiar").executes(Loyalty::reward)));
    }

    public static ChatFormatting colour(int n) {
        return n < MUTTERS ? ChatFormatting.RED : n < 55 ? ChatFormatting.YELLOW : ChatFormatting.GREEN;
    }

    private static int list(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        List<Guard> men = new ArrayList<>(men(p.serverLevel(), p.getUUID()));
        if (men.isEmpty()) return Kit.fail(p, "loyal.nobody");
        men.sort(Comparator.comparingInt(Loyalty::of));
        p.sendSystemMessage(Kit.text("loyal.title", men.size(), Math.round(men.stream().mapToInt(Loyalty::of).average().orElse(0))).withStyle(ChatFormatting.GOLD));
        for (Guard g : men.subList(0, Math.min(10, men.size()))) p.sendSystemMessage(Kit.text("loyal.line", g.getDisplayName(), Veterancy.rankComponent(Veterancy.rank(g)), of(g)).withStyle(colour(of(g))));
        p.sendSystemMessage(Kit.button(Kit.text("loyal.b.reward"), "/lealtad premiar", false));
        return men.size();
    }

    /** One Tribute each, the least loyal first: the selected ones, or those nearby. */
    private static int reward(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        List<Guard> men = Kit.chosen(p, 32.0D, 40).stream().filter(g -> counts(p.serverLevel(), g) && of(g) < 95).sorted(Comparator.comparingInt(Loyalty::of)).toList();
        if (men.isEmpty()) return Kit.fail(p, "loyal.nobody");
        int n = p.hasInfiniteMaterials() ? men.size() : Math.min(men.size(), Kit.tribute(p));
        if (n == 0 || !p.hasInfiniteMaterials() && !Kit.pay(p, n)) return Kit.fail(p, "loyal.poor");
        for (Guard g : men.subList(0, n)) {
            change(g, 15);
            p.serverLevel().sendParticles(ParticleTypes.HAPPY_VILLAGER, g.getX(), g.getY(1.0D), g.getZ(), 5, 0.3D, 0.3D, 0.3D, 0.0D);
        }
        return Kit.ok(p, "loyal.rewarded", n);
    }

    /** The least loyal of somebody's who can be bought, for a spy. */
    @Nullable
    static Guard weakest(ServerLevel level, UUID owner) {
        return men(level, owner).stream().filter(g -> of(g) < 55 && !iron(g)).min(Comparator.comparingInt(Loyalty::of)).orElse(null);
    }
}
