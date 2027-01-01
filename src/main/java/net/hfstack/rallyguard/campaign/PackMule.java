package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.combat.Ammo;
import net.hfstack.rallyguard.combat.GuardPack;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * 2027-01-01 (David, D6 of 2026-10-09: "burros con munición en campaña"): a donkey, a mule or a llama of the player's with a
 * chest, told to ({@code /acemila}), goes with the army and carries its arrows: whoever is running out comes to it, or takes
 * them as it goes by, also in the middle of a fight. It stays behind, and it can be killed: the chest falls where it dies.
 */
public final class PackMule {
    private static final String ON = "rallyguard:pack";
    private static final double HANDS = 4.5D, CALLS = 28.0D;
    private static final int LOW = 8, SHARE = 24;
    public static int served;

    public static boolean is(Entity e) {
        return e instanceof AbstractChestedHorse h && h.isAlive() && h.hasChest() && h.getPersistentData().getBoolean(ON);
    }

    public static void load(AbstractChestedHorse h, boolean on) {
        h.getPersistentData().putBoolean(ON, on);
        if (on) h.setPersistenceRequired();
    }

    private static List<SlotAccess> chest(AbstractChestedHorse h) {
        List<SlotAccess> out = new ArrayList<>();
        for (int i = 500; i < 530; i++) {
            SlotAccess s = h.getSlot(i);
            if (s == SlotAccess.NULL) break;
            out.add(s);
        }
        return out;
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 20 != 13 || !RallyConfig.on(RallyConfig.PACK_MULES)) return;
        List<Guard> all = List.copyOf(GuardStanceHandler.loaded(level.dimension()));
        List<AbstractChestedHorse> mules = new ArrayList<>();
        for (Entity e : level.getAllEntities()) if (is(e)) mules.add((AbstractChestedHorse) e);
        for (AbstractChestedHorse h : mules) {
            UUID owner = h.getOwnerUUID();
            if (owner == null || h.isVehicle() || h.isLeashed()) continue;
            List<Guard> men = all.stream().filter(g -> g.isAlive() && GuardOwnership.isOwnedBy(g, owner) && g.distanceToSqr(h) < CALLS * CALLS).sorted(Comparator.comparingDouble(h::distanceToSqr)).toList();
            Guard dry = null;
            for (Guard g : men) if (serve(level, h, g) && dry == null) dry = g;
            if (dry != null) h.getNavigation().moveTo(dry, 1.6D); // and it goes to whoever has nothing left
            else follow(level, h, owner, men);
        }
    }

    /** Behind its people, never among them: where the owner is, or else the nearest who isn't fighting. */
    private static void follow(ServerLevel level, AbstractChestedHorse h, UUID owner, List<Guard> men) {
        LivingEntity to = level.getPlayerByUUID(owner) instanceof ServerPlayer p && !p.isSpectator() && p.distanceToSqr(h) < 64.0D * 64.0D ? p : men.stream().filter(g -> g.getTarget() == null).findFirst().orElse(null);
        if (to == null) return;
        double d = h.distanceTo(to);
        if (d < 7.0D) h.getNavigation().stop();
        else h.getNavigation().moveTo(to, d > 20.0D ? 2.0D : 1.4D);
    }

    /** True while that one has nothing left and the mule isn't there yet. */
    private static boolean serve(ServerLevel level, AbstractChestedHorse h, Guard g) {
        Predicate<ItemStack> ammo = GuardPack.ammoFor(g.getMainHandItem());
        if (ammo == null || Ammo.count(g, ammo) >= LOW) return false;
        SlotAccess from = chest(h).stream().filter(s -> ammo.test(s.get())).findFirst().orElse(null);
        if (from == null) return false;
        if (g.distanceToSqr(h) > HANDS * HANDS) {
            if (Ammo.available(g, ammo)) return false;
            if (!g.isPassenger()) g.getNavigation().moveTo(h, 1.1D);
            return true;
        }
        ItemStack there = from.get(), some = there.copyWithCount(Math.min(SHARE, there.getCount()));
        int asked = some.getCount();
        if (g.getOffhandItem().isEmpty()) {
            g.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, some);
            some = ItemStack.EMPTY;
        } else {
            SimpleContainer pack = GuardPack.of(level, g.getUUID());
            some = pack.addItem(some);
        }
        int given = asked - some.getCount();
        if (given <= 0) return false;
        from.set(there.getCount() == given ? ItemStack.EMPTY : there.copyWithCount(there.getCount() - given));
        served++;
        level.playSound(null, h.blockPosition(), SoundEvents.ITEM_PICKUP, net.minecraft.sounds.SoundSource.NEUTRAL, 0.5F, 0.8F);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, g.getX(), g.getY() + 1.6D, g.getZ(), 4, 0.3D, 0.2D, 0.3D, 0.0D);
        return false;
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("acemila").executes(c -> toggle(c.getSource())));
    }

    private static int toggle(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer p = source.getPlayerOrException();
        AbstractChestedHorse h = p.serverLevel().getEntitiesOfClass(AbstractChestedHorse.class, p.getBoundingBox().inflate(10.0D), x -> x.isAlive() && p.getUUID().equals(x.getOwnerUUID())).stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
        if (h == null) return Kit.fail(p, "pack.none");
        if (!h.hasChest()) return Kit.fail(p, "pack.no_chest");
        boolean on = !is(h);
        load(h, on);
        h.getNavigation().stop();
        return Kit.ok(p, on ? "pack.on" : "pack.off", h.getDisplayName());
    }
}
