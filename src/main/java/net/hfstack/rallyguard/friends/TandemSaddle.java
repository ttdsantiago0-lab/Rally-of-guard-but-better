package net.hfstack.rallyguard.friends;

import net.hfstack.rallyguard.RallyOfTheGuard;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.order.GuardModes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.Comparator;

/**
 * 2026-12-31 (David): a saddle for two, for Ice and Fire's dragons. The owner puts it on a tame dragon that can be ridden; from
 * then on somebody else gets on behind with an empty hand while the owner rides, or the owner takes a guard up (sneak and
 * click). Whoever sits behind can use a bow. The saddle is a modifier of nothing on the dragon's health: the game saves it
 * and tells every client about it by itself, which is all a saddle needs.
 */
public final class TandemSaddle {
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "tandem_saddle");

    public static boolean isDragon(Entity e) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());
        return id.getNamespace().equals("iceandfire") && id.getPath().endsWith("_dragon") && e instanceof TamableAnimal;
    }

    public static boolean saddled(LivingEntity e) {
        var health = e.getAttribute(Attributes.MAX_HEALTH);
        return health != null && health.hasModifier(ID);
    }

    private static boolean person(Entity e) {
        return e instanceof Player || e instanceof Guard;
    }

    /** Where the one behind sits; false when it isn't somebody sitting there (then it is prey, as always). Runs on both sides. */
    public static boolean seat(LivingEntity dragon, Entity passenger) {
        if (!person(passenger) || !saddled(dragon)) return false;
        Vec3 front;
        try {
            front = (Vec3) dragon.getClass().getMethod("getRiderPosition").invoke(dragon);
        } catch (ReflectiveOperationException e) {
            return false;
        }
        float yaw = dragon.yBodyRot * Mth.DEG_TO_RAD;
        double back = 0.95D + dragon.getBbWidth() * 0.09D;
        passenger.setPos(front.x + Mth.sin(yaw) * back, front.y + 1.8D - passenger.getBbHeight() * 0.0D, front.z - Mth.cos(yaw) * back);
        passenger.fallDistance = 0.0F;
        return true;
    }

    private static void say(Player p, String key, ChatFormatting color) {
        p.displayClientMessage(Component.translatable("message.rallyguard.tandem." + key).withStyle(color), true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getHand() == InteractionHand.MAIN_HAND && event.getTarget() instanceof TamableAnimal dragon && isDragon(dragon) && touch(event, event.getEntity(), dragon)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
        }
    }

    /** Head, neck, wings and tail are entities of their own, and send the click on past the game's events. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onPart(PlayerInteractEvent.EntityInteractSpecific event) {
        TamableAnimal dragon = event.getHand() == InteractionHand.MAIN_HAND ? whole(event.getTarget()) : null;
        if (dragon != null && touch(event, event.getEntity(), dragon)) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
        }
    }

    @org.jetbrains.annotations.Nullable
    private static TamableAnimal whole(Entity part) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(part.getType());
        if (!id.getNamespace().equals("iceandfire") || !id.getPath().contains("multipart")) return null;
        try {
            Object of = part.getClass().getMethod("getParentId").invoke(part);
            return part.level().getEntitiesOfClass(TamableAnimal.class, part.getBoundingBox().inflate(32.0D), e -> isDragon(e) && e.getUUID().equals(of)).stream().findFirst().orElse(null);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    /** Whether the click was ours. Runs on both sides. */
    private static boolean touch(PlayerInteractEvent event, Player p, TamableAnimal dragon) {
        boolean saddle = p.getMainHandItem().is(ModItems.TANDEM_SADDLE.get()), owner = dragon.isTame() && dragon.isOwnedBy(p);
        if (saddle) {
            if (!(event.getLevel() instanceof ServerLevel level)) return true;
            var health = dragon.getAttribute(Attributes.MAX_HEALTH);
            if (!owner || health == null) say(p, "not_yours", ChatFormatting.RED);
            else if (saddled(dragon)) say(p, "already", ChatFormatting.GRAY);
            else {
                health.addPermanentModifier(new AttributeModifier(ID, 0.0D, AttributeModifier.Operation.ADD_VALUE));
                if (!p.hasInfiniteMaterials()) p.getMainHandItem().shrink(1);
                level.playSound(null, dragon.blockPosition(), SoundEvents.HORSE_SADDLE, SoundSource.PLAYERS, 1.5F, 0.7F);
                say(p, "on", ChatFormatting.GOLD);
            }
            return true;
        }
        if (!p.getMainHandItem().isEmpty() || !saddled(dragon) || !dragon.isTame()) return false;
        boolean room = dragon.getPassengers().stream().noneMatch(e -> person(e) && !(e instanceof LivingEntity l && dragon.isOwnedBy(l)));
        if (owner) {
            if (!p.isShiftKeyDown()) return false; // the dragon's own business: getting on
            Guard up = dragon.getPassengers().stream().filter(e -> e instanceof Guard).map(e -> (Guard) e).findFirst().orElse(null);
            if (!(event.getLevel() instanceof ServerLevel level)) return up != null || guard(dragon, p) != null;
            if (up != null) {
                up.stopRiding();
                GuardModes.follow(up);
                return true;
            }
            Guard g = guard(dragon, p);
            if (g == null || !room) return false; // nobody to take up: Ice and Fire's own menu
            take(dragon, g);
            return true;
        }
        if (!(event.getLevel() instanceof ServerLevel) || !(p instanceof ServerPlayer)) return true;
        if (!room) say(p, "full", ChatFormatting.GRAY);
        else if (dragon.getPassengers().isEmpty()) say(p, "owner_first", ChatFormatting.GRAY); // alone it would not know who flies it
        else {
            p.setShiftKeyDown(false);
            p.startRiding(dragon, true);
        }
        return true;
    }

    /** The guard that would go up: the nearest of one's own beside the dragon. */
    @org.jetbrains.annotations.Nullable
    private static Guard guard(TamableAnimal dragon, Player p) {
        return p.level().getEntitiesOfClass(Guard.class, dragon.getBoundingBox().inflate(8.0D), x -> x.isAlive() && !x.isPassenger() && GuardOwnership.isOwnedBy(x, p.getUUID())).stream()
                .min(Comparator.comparingDouble(x -> x.distanceToSqr(p))).orElse(null);
    }

    public static boolean take(TamableAnimal dragon, Guard g) {
        g.setFollowing(false);
        net.hfstack.rallyguard.order.GuardPosts.unpost(g);
        g.getNavigation().stop();
        g.getPersistentData().putBoolean("rallyguard:aboard", true);
        return g.startRiding(dragon, true);
    }

    /** A dragon on guard duty doesn't go for whoever sits on it. */
    @SubscribeEvent
    public void onTarget(LivingChangeTargetEvent event) {
        LivingEntity t = event.getNewAboutToBeSetTarget();
        if (t != null && person(t) && event.getEntity().hasPassenger(t) && event.getEntity() instanceof OwnableEntity && saddled(event.getEntity())) event.setCanceled(true);
    }
}
