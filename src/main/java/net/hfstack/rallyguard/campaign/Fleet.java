package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.friends.Boarders;
import net.hfstack.rallyguard.friends.Boarding;
import net.hfstack.rallyguard.power.Relics;
import net.hfstack.rallyguard.power.Sides;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2027-01-01 (David's naval list of 2026-11-16). Guards aboard work the ship:
 * <ul>
 *     <li><b>Cannons</b> of Small Ships: a guard for each, loaded from the ship's hold, at ships and people of the enemy on
 *     their side. Never with one of ours in the way.</li>
 *     <li><b>Harpoon</b>: thrown by hand at a ship up to 30 blocks away, it makes fast and reels it in until it can be boarded;
 *     at a creature, it drags it.</li>
 *     <li><b>The helm</b>: {@code /timonel}: a guard steers when no player does: after you, to a place, or around the enemy,
 *     showing it the side with more cannons; without cannons, straight at it, hooks ready.</li>
 * </ul>
 */
public final class Fleet {
    private static final int RELOAD = 100;
    private static final double RANGE = 48.0D;

    enum Course {FOLLOW, HOLD, HUNT}

    private static final class Helm {
        UUID owner;
        Course course = Course.FOLLOW;
        Vec3 to;
        int stuck;
        Vec3 last = Vec3.ZERO;
    }

    private static final Map<UUID, Helm> HELMS = new HashMap<>();
    private static final Map<UUID, Map<Integer, Long>> LOADED = new HashMap<>();
    private static final Map<Class<?>, Method[]> WAYS = new HashMap<>();
    static int shots, harpoons;

    // ==== Small Ships, by name ====

    @Nullable
    private static Method[] guns(Entity ship) {
        return WAYS.computeIfAbsent(ship.getClass(), c -> {
            try {
                Method list = c.getMethod("getCannons"), ball = c.getMethod("canShoot");
                Class<?> cannon = Class.forName("com.talhanation.smallships.world.entity.cannon.ShipCannon");
                return new Method[]{list, ball, cannon.getMethod("isRightSided"), cannon.getMethod("getGlobalPosition"), cannon.getMethod("trigger", Vec3.class, double.class, LivingEntity.class, double.class, double.class)};
            } catch (ReflectiveOperationException e) {
                return new Method[0];
            }
        });
    }

    static int cannons(Entity ship) {
        Method[] m = guns(ship);
        if (m == null || m.length == 0) return 0;
        try {
            return ((List<?>) m[0].invoke(ship)).size();
        } catch (ReflectiveOperationException e) {
            return 0;
        }
    }

    private static List<Guard> crew(Entity ship) {
        List<Guard> out = new ArrayList<>();
        for (Entity e : ship.getPassengers()) if (e instanceof Guard g && g.isAlive()) out.add(g);
        return out;
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        if (!HELMS.isEmpty()) for (Map.Entry<UUID, Helm> x : List.copyOf(HELMS.entrySet())) steer(level, x.getKey(), x.getValue(), now);
        if (now % 20 != 9 || !RallyConfig.on(RallyConfig.SHIP_GUNS)) return;
        java.util.Set<Entity> ships = new java.util.HashSet<>();
        for (Guard g : net.hfstack.rallyguard.event.GuardStanceHandler.loaded(level.dimension())) if (g.isAlive() && g.getVehicle() != null && Boarding.isVessel(g.getVehicle())) ships.add(g.getVehicle());
        for (Entity ship : ships) {
            fire(level, ship, now);
            harpoon(level, ship);
        }
    }

    /** Ships first, then whoever else. */
    @Nullable
    private static Vec3 target(ServerLevel level, UUID owner, Entity ship, Vec3 from, Vec3 side) {
        Entity best = null;
        double near = RANGE * RANGE;
        for (Entity e : level.getEntities(ship, ship.getBoundingBox().inflate(RANGE, 20.0D, RANGE))) {
            boolean vessel = Boarding.isVessel(e) && e.getPassengers().stream().anyMatch(p -> p instanceof LivingEntity l && Sides.foe(level, owner, l));
            if (!vessel && !(e instanceof LivingEntity l && !l.isPassenger() && Sides.foe(level, owner, l))) continue;
            Vec3 way = e.position().subtract(from).multiply(1, 0, 1);
            double d = way.lengthSqr() * (vessel ? 0.4D : 1.0D);
            if (way.lengthSqr() < 25.0D || way.normalize().dot(side) < 0.72D || d >= near) continue;
            near = d;
            best = e;
        }
        if (best == null) return null;
        Vec3 v = best.getDeltaMovement().multiply(1, 0, 1);
        return best.getBoundingBox().getCenter().add(v.scale(best.position().distanceTo(from) / 2.6D));
    }

    private static void fire(ServerLevel level, Entity ship, long now) {
        Method[] m = guns(ship);
        List<Guard> men = crew(ship);
        if (m == null || m.length == 0 || men.isEmpty() || Boarders.grappled(ship)) return;
        UUID owner = GuardOwnership.getOwner(men.getFirst());
        if (owner == null) return;
        men.sort(Comparator.comparingInt((Guard g) -> Gunner.is(g) ? 0 : 1).thenComparingInt(g -> -Veterancy.rank(g)));
        try {
            boolean band = Bands.isBand(level, owner);
            if (!band && !(boolean) m[1].invoke(ship) && !hold(ship)) return;
            List<?> guns = (List<?>) m[0].invoke(ship);
            Map<Integer, Long> ready = LOADED.computeIfAbsent(ship.getUUID(), k -> new HashMap<>());
            int hands = men.size();
            for (int i = 0; i < guns.size() && hands > 0; i++) {
                if (now < ready.getOrDefault(i, 0L)) {
                    hands--; // somebody is loading it
                    continue;
                }
                Object gun = guns.get(i);
                boolean right = (boolean) m[2].invoke(gun);
                Vec3 side = Vec3.directionFromRotation(0.0F, ship.getYRot() + (right ? 90.0F : -90.0F)), from = ((Vec3) m[3].invoke(gun)).add(0.0D, 1.0D, 0.0D), to = target(level, owner, ship, from, side);
                if (to == null) continue;
                Vec3 way = to.subtract(from);
                if (!level.getEntities(ship, new AABB(from, to).inflate(1.0D), e -> e instanceof LivingEntity l && l.getVehicle() != ship && Sides.friend(level, owner, l) && l.getBoundingBox().inflate(1.0D).clip(from, to).isPresent()).isEmpty()) continue;
                Guard g = men.get(men.size() - hands);
                hands--;
                double flat = way.horizontalDistance(), speed = 2.6D, t = flat / speed;
                int rank = Veterancy.rank(g);
                m[4].invoke(gun, new Vec3(way.x, 0.0D, way.z), way.y + 0.5D * 0.05D * t * t * 1.15D, g, speed, Math.max(0.6D, 3.0D - rank * 0.4D));
                ready.put(i, now + RELOAD - 10L * rank - (Gunner.is(g) ? 25 : 0) + level.random.nextInt(15));
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, from.x + side.x, from.y, from.z + side.z, 8, 0.2D, 0.2D, 0.2D, 0.02D);
                Relics.sound(level, from, SoundEvents.GENERIC_EXPLODE.value(), 1.3F);
                g.swing(InteractionHand.MAIN_HAND);
                shots++;
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            WAYS.put(ship.getClass(), new Method[0]); // another version of the mod: leave its cannons alone
        }
    }

    /** With nobody at the helm the ship says it has no ammunition: look in the hold itself. */
    private static boolean hold(Entity ship) {
        if (!(ship instanceof net.minecraft.world.Container c)) return false;
        for (int i = 0; i < c.getContainerSize(); i++) if (net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(c.getItem(i).getItem()).getPath().contains("cannon_ball") || net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(c.getItem(i).getItem()).getPath().contains("cannonball")) {
            c.removeItem(i, 1);
            return true;
        }
        return false;
    }

    // ==== The helm ====

    private static void steer(ServerLevel level, UUID id, Helm h, long now) {
        Entity ship = level.getEntity(id);
        if (ship == null) return;
        List<Guard> men = crew(ship);
        if (men.stream().noneMatch(g -> h.owner.equals(GuardOwnership.getOwner(g)))) {
            HELMS.remove(id);
            return;
        }
        if (ship.getControllingPassenger() instanceof Player || Boarders.grappled(ship)) return;
        Entity prey = Boarders.prey(level, h.owner, ship, 56.0D);
        Vec3 to = null;
        float most = 0.26F;
        if (prey != null && h.course != Course.HOLD) {
            Vec3 way = prey.position().subtract(ship.position()).multiply(1, 0, 1);
            double d = way.length();
            if (cannons(ship) > 0 && RallyConfig.on(RallyConfig.SHIP_GUNS)) { // round it, our side to it
                Vec3 round = new Vec3(-way.z, 0.0D, way.x).normalize();
                if (round.dot(Vec3.directionFromRotation(0.0F, ship.getYRot())) < 0.0D) round = round.scale(-1.0D);
                to = ship.position().add(round.scale(12.0D)).add(way.normalize().scale(Math.clamp((d - 20.0D) * 0.8D, -10.0D, 14.0D)));
            } else {
                to = prey.position();
                if (now % 40 == 0 && d < 15.0D) Boarders.grapple(level, h.owner, ship, prey, won -> {
                    if (won) Kit.tell(level.getServer(), h.owner, Kit.text("board.won", prey.getName()).withStyle(ChatFormatting.GOLD));
                });
            }
        } else if (h.course == Course.FOLLOW) {
            ServerPlayer p = Kit.player(level.getServer(), h.owner);
            if (p != null && p.level() == level && Kit.flat(p.position(), ship.position()) > 12.0D + ship.getBbWidth()) to = p.position();
        } else if (h.to != null && Kit.flat(h.to, ship.position()) > 5.0D) to = h.to;
        if (to == null) {
            if (now % 10 == 0) Boarders.stop(ship);
            return;
        }
        if (now % 40 == 0) {
            h.stuck = ship.position().distanceToSqr(h.last) < 0.5D ? h.stuck + 1 : 0;
            h.last = ship.position();
        }
        if (h.stuck > 2) { // aground: back off
            to = ship.position().add(ship.position().subtract(to));
            if (h.stuck > 5) h.stuck = 0;
        }
        Boarders.sail(ship, to, most);
    }

    static int helm(ServerPlayer p, Course c) {
        ServerLevel level = p.serverLevel();
        Entity ship = p.getVehicle() != null && Boarding.isVessel(p.getVehicle()) ? p.getVehicle() : level.getEntities(p, p.getBoundingBox().inflate(48.0D), e -> Boarding.isVessel(e) && crew(e).stream().anyMatch(g -> GuardOwnership.isOwnedBy(g, p.getUUID())))
                .stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
        if (ship == null || crew(ship).isEmpty()) return Kit.fail(p, "board.no_crew");
        Helm h = new Helm();
        h.owner = p.getUUID();
        h.course = c;
        h.to = ship.position();
        HitResult hit = p.pick(160.0D, 1.0F, true);
        if (c == Course.HUNT && hit instanceof BlockHitResult && hit.getType() == HitResult.Type.BLOCK) h.to = hit.getLocation();
        HELMS.put(ship.getUUID(), h);
        return Kit.ok(p, "helm." + c.name().toLowerCase(java.util.Locale.ROOT), crew(ship).getFirst().getDisplayName());
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("timonel").executes(c -> order(c, Course.FOLLOW)).then(Commands.literal("seguir").executes(c -> order(c, Course.FOLLOW)))
                .then(Commands.literal("ir").executes(c -> order(c, Course.HUNT))).then(Commands.literal("quieto").executes(c -> order(c, Course.HOLD))));
    }

    private static int order(CommandContext<CommandSourceStack> c, Course what) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        return RallyConfig.on(RallyConfig.SHIP_GUNS) ? helm(p, what) : Kit.fail(p, "off");
    }

    // ==== The harpoon ====

    public static final class Harpoon extends Item {
        public Harpoon(Properties p) {
            super(p);
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
            ItemStack s = p.getItemInHand(hand);
            if (level instanceof ServerLevel l) {
                Vec3 from = p.getEyePosition(), dir = p.getViewVector(1.0F);
                Entity own = p.getRootVehicle();
                var hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(l, p, from, from.add(dir.scale(30.0D)), new AABB(from, from.add(dir.scale(30.0D))).inflate(1.5D), e -> e != p && e != own && e.isPickable() && e.getRootVehicle() != own, 0.6F);
                if (hit == null) return InteractionResultHolder.fail(s);
                cast(l, p.getUUID(), p, own == p ? null : own, hit.getEntity().getRootVehicle());
                s.hurtAndBreak(1, p, hand == InteractionHand.MAIN_HAND ? net.minecraft.world.entity.EquipmentSlot.MAINHAND : net.minecraft.world.entity.EquipmentSlot.OFFHAND);
                p.getCooldowns().addCooldown(this, 80);
            }
            return InteractionResultHolder.sidedSuccess(s, level.isClientSide());
        }

        @Override
        public void appendHoverText(ItemStack s, TooltipContext c, List<net.minecraft.network.chat.Component> out, TooltipFlag f) {
            out.add(net.minecraft.network.chat.Component.translatable("tooltip.rallyguard.harpoon").withStyle(ChatFormatting.GRAY));
        }
    }

    /** A guard with one in either hand throws it at the enemy's ship when it is near enough. */
    private static void harpoon(ServerLevel level, Entity ship) {
        if (Boarders.grappled(ship)) return;
        for (Guard g : crew(ship)) {
            if (!(g.getOffhandItem().getItem() instanceof Harpoon) && !(g.getMainHandItem().getItem() instanceof Harpoon)) continue;
            UUID owner = GuardOwnership.getOwner(g);
            Entity prey = owner == null ? null : Boarders.prey(level, owner, ship, 30.0D);
            if (prey == null || level.random.nextInt(3) > 0) return;
            g.swing(InteractionHand.MAIN_HAND);
            cast(level, owner, g, ship, prey);
            return;
        }
    }

    /** It flies, with its rope behind, and holds. */
    static void cast(ServerLevel level, UUID owner, LivingEntity by, @Nullable Entity from, Entity at) {
        harpoons++;
        Vec3 a = by.getEyePosition();
        int ticks = (int) Math.max(3, a.distanceTo(at.position()) / 2.2D);
        ItemStack look = new ItemStack(net.hfstack.rallyguard.item.ModItems.HARPOON.get());
        Entity seen = Relics.item(level, a, look, 1.2F, 0.0F);
        Relics.sound(level, a, SoundEvents.TRIDENT_THROW.value(), 0.7F);
        for (int i = 1; i <= ticks; i++) {
            double t = i / (double) ticks;
            Kit.later(level.getServer(), i, () -> {
                Vec3 b = by.getEyePosition().lerp(at.getBoundingBox().getCenter(), t);
                if (seen != null) seen.setPos(b);
                rope(level, by.getEyePosition(), b);
            });
        }
        Kit.later(level.getServer(), ticks + 1, () -> {
            if (seen != null) seen.discard();
            if (!at.isAlive()) return;
            Relics.sound(level, at.position(), SoundEvents.TRIDENT_HIT, 0.7F);
            if (Boarding.isVessel(at)) {
                if (from == null || !Boarders.grapple(level, owner, from, at, won -> {
                    if (won) Kit.tell(level.getServer(), owner, Kit.text("board.won", at.getName()).withStyle(ChatFormatting.GOLD));
                }, 34.0D)) return;
                Kit.tell(level.getServer(), owner, Kit.text("harpoon.fast", at.getName()).withStyle(ChatFormatting.GOLD));
            } else if (at instanceof LivingEntity l && (by instanceof Player || Sides.foe(level, owner, l))) {
                l.hurt(level.damageSources().thrown(by, by), 6.0F);
                for (int i = 0; i < 24; i++) Kit.later(level.getServer(), i, () -> { // and it drags
                    if (!l.isAlive() || !by.isAlive() || l.distanceTo(by) < 3.5F) return;
                    Vec3 v = by.position().subtract(l.position()).normalize().scale(0.55D * (1.0D - Math.min(0.9D, l.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE))));
                    l.setDeltaMovement(v.x, Math.max(l.getDeltaMovement().y, v.y + 0.05D), v.z);
                    l.hurtMarked = true;
                    rope(level, by.getEyePosition(), l.getBoundingBox().getCenter());
                });
            }
        });
    }

    private static void rope(ServerLevel level, Vec3 a, Vec3 b) {
        int n = (int) Math.max(3, a.distanceTo(b) * 1.5D);
        for (int i = 0; i <= n; i++) {
            Vec3 p = a.lerp(b, i / (double) n);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CHAIN.defaultBlockState()), p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        HELMS.clear();
        LOADED.clear();
    }
}
