package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.combat.GuardPack;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.veterancy.Trait;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.hfstack.rallyguard.contract.VeterancyRegistry;
import net.hfstack.rallyguard.veterancy.WeaponMastery;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.Nameable;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 2027-01-01 (David, D6 to D8 of 2026-10-09; {@code docs/LOGISTICA_Y_EQUIPO.md} §3 to §5): spoils and the common store.
 * <p>
 * When a fight is over (eight seconds without an enemy) the guards who fought look once at what the fallen left within 24
 * blocks - only that: nothing a player threw, and nothing of a fallen player of their side -, share it out by nearness, and
 * each walks to its own. What is better than what they carry they put on; the rest that is worth something goes to the pack.
 * Back at their headquarters they empty the pack into its chests, and take from them as a community: what they lack before
 * what they would like, one weapon and one piece of armour a visit, never the last of something somebody needs more. Which
 * weapon they like is their own: what they are good at, what suits their trait, and a taste each one has. A container named
 * "privado" or "private" is never touched, nor anything with a name of its own.
 */
public final class Spoils {
    private static final String FALLEN = "rallyguard:spoils";
    private static final int CALM = 160, WINDOW = 1200, RADIUS = 24, VISIT = 6000, DEPOT = 12;

    private static final class Errand {
        ItemEntity item;
        BlockPos chest;
        Vec3 back;
        boolean follows;
        long until, asked;
    }

    private static final Map<UUID, Long> FOUGHT = new HashMap<>(), VISITED = new HashMap<>();
    private static final Map<UUID, Integer> SPARRED = new HashMap<>();
    private static final Map<UUID, Errand> ERRANDS = new HashMap<>();
    private static final Set<UUID> CLAIMED = new HashSet<>();
    /** Who left the last one of each thing in each chest: it goes in the story of whoever takes it. */
    private static final Map<String, String> LEFT = new HashMap<>();
    static int picked, left, taken;

    public static boolean busy(Guard g) {
        return ERRANDS.containsKey(g.getUUID());
    }

    // ==== What lies on the field ====

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDrops(LivingDropsEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide()) return;
        UUID whose = e instanceof Player p ? p.getUUID() : GuardOwnership.getOwner(e);
        for (ItemEntity i : event.getDrops()) {
            if (e instanceof Player) i.getPersistentData().putUUID(FALLEN + "_of", whose);
            i.getPersistentData().putLong(FALLEN, e.level().getGameTime());
        }
    }

    private static boolean free(ItemEntity i, ServerLevel level, UUID owner) {
        if (!i.isAlive() || !i.getPersistentData().contains(FALLEN) || CLAIMED.contains(i.getUUID())) return false;
        if (!i.getPersistentData().hasUUID(FALLEN + "_of")) return true;
        UUID of = i.getPersistentData().getUUID(FALLEN + "_of");
        return net.hfstack.rallyguard.friends.WarRegistry.atWar(level, owner, of); // a friend's things wait for the friend
    }

    // ==== What a thing is worth to this one ====

    static double power(ItemStack s) {
        double[] d = {0.0D};
        s.forEachModifier(EquipmentSlot.MAINHAND, (a, m) -> {
            if (a.is(Attributes.ATTACK_DAMAGE)) d[0] += m.amount();
        });
        if (s.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem) d[0] = 5.0D + Math.min(4.0D, s.getMaxDamage() / 400.0D);
        var enchants = s.get(DataComponents.ENCHANTMENTS);
        if (enchants != null) for (var x : enchants.entrySet()) d[0] += 0.5D * x.getIntValue();
        return d[0] * (s.isDamageableItem() ? 0.6D + 0.4D * (1.0D - (double) s.getDamageValue() / s.getMaxDamage()) : 1.0D);
    }

    static boolean weapon(ItemStack s) {
        if (s.isEmpty() || s.getMaxStackSize() > 1 || s.getItem() instanceof ArmorItem || s.getItem() instanceof ShieldItem) return false;
        String type = WeaponMastery.archetype(s);
        return !type.equals("melee") && !type.equals("fist") && !type.equals("shield") || type.equals("melee") && power(s) >= 4.0D && !(s.getItem() instanceof net.minecraft.world.item.DiggerItem);
    }

    private static double armour(ItemStack s, EquipmentSlot slot) {
        if (s.isEmpty()) return 0.0D;
        double[] d = {0.0D};
        s.forEachModifier(slot, (a, m) -> {
            if (a.is(Attributes.ARMOR)) d[0] += m.amount();
            if (a.is(Attributes.ARMOR_TOUGHNESS)) d[0] += m.amount() * 0.5D;
        });
        var enchants = s.get(DataComponents.ENCHANTMENTS);
        if (enchants != null) for (var x : enchants.entrySet()) d[0] += 0.3D * x.getIntValue();
        return d[0];
    }

    static boolean valuable(ItemStack s) {
        return s.is(Items.EMERALD) || s.is(Items.DIAMOND) || s.is(Items.GOLD_INGOT) || s.is(Items.IRON_INGOT) || s.is(Items.NETHERITE_SCRAP) || s.is(Items.NETHERITE_INGOT) || s.is(Items.EMERALD_BLOCK) || s.is(Items.GOLD_BLOCK)
                || s.is(Items.DIAMOND_BLOCK) || s.is(Items.ENDER_PEARL) || s.is(Items.BLAZE_ROD) || s.is(Items.ENCHANTED_BOOK) || s.getRarity().ordinal() >= 1 && !(s.getItem() instanceof PotionItem);
    }

    static boolean supply(Guard g, ItemStack s) {
        var ammo = GuardPack.ammoFor(g.getMainHandItem());
        return ammo != null && ammo.test(s) || s.is(Items.TOTEM_OF_UNDYING) || s.is(Items.GOLDEN_APPLE) || s.is(Items.ENCHANTED_GOLDEN_APPLE) || s.getFoodProperties(g) != null && s.getFoodProperties(g).nutrition() >= 5 && !s.is(ItemTags.COALS) || s.getItem() instanceof PotionItem;
    }

    /** Affinity, habit, quality and a taste of their own: two guards before the same chest don't choose the same. */
    static double interest(Guard g, ItemStack s) {
        if (!weapon(s)) return -1.0D;
        String type = WeaponMastery.archetype(s);
        double d = Math.min(14.0D, power(s)) / 10.0D;
        d += switch (type) {
            case "bow", "crossbow", "gun", "ranged" -> Veterancy.has(g, Trait.MARKSMAN) ? 0.35D : Veterancy.has(g, Trait.DUELIST) ? -0.2D : 0.0D;
            case "sword" -> Veterancy.has(g, Trait.DUELIST) ? 0.35D : 0.0D;
            case "axe" -> Veterancy.has(g, Trait.TANK) ? 0.35D : 0.0D;
            case "trident", "melee" -> Veterancy.has(g, Trait.RIDER) || Veterancy.has(g, Trait.ASSAULT) ? 0.25D : 0.0D;
            default -> 0.0D;
        };
        d += ((g.getUUID().hashCode() * 31 + type.hashCode() * 17 >>> 4) & 31) / 31.0D * 0.22D * (1.0D - Veterancy.rank(g) / 6.0D); // the young ones try things
        VeterancyRegistry.Record r = Veterancy.record(g);
        Double xp = r == null ? null : r.weaponXp.get(type);
        if (xp != null) d += Math.min(0.6D, xp / 250.0D); // what the hand already knows
        return d;
    }

    /** What it takes off the ground: to wear, to use, to bring home; 0 = leave it. */
    static double worth(Guard g, ItemStack s) {
        if (s.isEmpty()) return 0.0D;
        if (wears(g, s)) return 5.0D;
        if (weapon(s)) return interest(g, s) > interest(g, g.getMainHandItem()) + 0.15D && sameRole(g, s) ? 6.0D : 2.0D;
        if (s.is(net.hfstack.rallyguard.item.ModItems.TRIBUTE.get())) return 0.0D; // it has its own rules
        if (supply(g, s)) return 4.0D;
        if (s.getItem() instanceof ArmorItem || s.getItem() instanceof ShieldItem || valuable(s)) return 3.0D;
        return 0.0D;
    }

    private static boolean wears(Guard g, ItemStack s) {
        if (s.getItem() instanceof ShieldItem) return g.getOffhandItem().isEmpty() && GuardPack.ammoFor(g.getMainHandItem()) == null;
        if (!(s.getItem() instanceof ArmorItem a)) return false;
        EquipmentSlot slot = a.getEquipmentSlot();
        ItemStack on = g.getItemBySlot(slot);
        return !(on.getItem() instanceof net.hfstack.rallyguard.faction.OutfitItem) && armour(s, slot) > armour(on, slot) + 0.9D && !EnchantmentHelper.has(on, net.minecraft.world.item.enchantment.EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
    }

    /** A shooter stays a shooter and a blade a blade on the field; at home, with time to choose, they may change. */
    private static boolean sameRole(Guard g, ItemStack s) {
        return (GuardPack.ammoFor(s) == null) == (GuardPack.ammoFor(g.getMainHandItem()) == null) && ordinary(g.getMainHandItem());
    }

    /** Staffs, books, spyglasses, shovels, banners: what makes somebody what they are is not for changing. */
    private static boolean ordinary(ItemStack s) {
        return s.isEmpty() || weapon(s) && !(s.getItem() instanceof net.hfstack.rallyguard.power.BoneStaffItem) && !s.has(DataComponents.CUSTOM_NAME) && !(s.getItem() instanceof net.minecraft.world.item.ShovelItem)
                && !net.hfstack.rallyguard.item.Consecration.marked(s);
    }

    // ==== The pack ====

    /** Into the pack, or its backpack; what didn't fit. */
    static ItemStack stow(ServerLevel level, Guard g, ItemStack s) {
        SimpleContainer pack = GuardPack.of(level, g.getUUID());
        for (int i = 0; i < pack.getContainerSize() && !s.isEmpty(); i++) {
            var bag = GuardPack.backpackOf(pack.getItem(i));
            if (bag != null) s = net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(bag, s, false);
        }
        return s.isEmpty() ? s : pack.addItem(s);
    }

    /** Puts it on or takes it in hand, and keeps what it replaces. */
    private static void equip(ServerLevel level, Guard g, ItemStack s, EquipmentSlot slot) {
        ItemStack was = g.getItemBySlot(slot).copy();
        g.setItemSlot(slot, s);
        g.setDropChance(slot, 1.0F);
        if (!was.isEmpty()) {
            ItemStack over = stow(level, g, was);
            if (!over.isEmpty()) g.spawnAtLocation(over);
        }
    }

    private static boolean take(ServerLevel level, Guard g, ItemStack s) {
        if (wears(g, s)) {
            EquipmentSlot slot = s.getItem() instanceof ArmorItem a ? a.getEquipmentSlot() : EquipmentSlot.OFFHAND;
            equip(level, g, s.split(1), slot);
            return true;
        }
        if (weapon(s) && sameRole(g, s) && interest(g, s) > interest(g, g.getMainHandItem()) + 0.15D) {
            equip(level, g, s.split(1), EquipmentSlot.MAINHAND);
            return true;
        }
        int was = s.getCount();
        ItemStack rest = stow(level, g, s.copy());
        s.setCount(rest.getCount());
        return s.getCount() < was;
    }

    // ==== Going and coming ====

    private static boolean idle(Guard g) {
        return g.isAlive() && g.getTarget() == null && !g.isPassenger() && !Travel.busy(g) && !Duties.has(g) && !Grand.working(g.getUUID()) && !Crafts.working(g.getUUID()) && !Blueprints.working(g.getUUID())
                && !net.hfstack.rallyguard.friends.Duels.inDuel(g) && !net.hfstack.rallyguard.friends.Arena.fighting(g) && !net.hfstack.rallyguard.power.Necromancer.risen(g);
    }

    private static void send(Guard g, Vec3 to, Errand e) {
        e.follows = g.isFollowing();
        e.back = g.position();
        ERRANDS.put(g.getUUID(), e);
        GuardModes.postAndMove(g, to, 1.1D);
    }

    private static void end(ServerLevel level, UUID id, Errand e) {
        ERRANDS.remove(id);
        if (e.item != null) CLAIMED.remove(e.item.getUUID());
        if (!(level.getEntity(id) instanceof Guard g) || !g.isAlive()) return;
        if (e.follows) GuardModes.follow(g);
        else GuardModes.postAndMove(g, e.back, 1.0D);
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !RallyConfig.on(RallyConfig.SPOILS)) return;
        long now = level.getGameTime();
        if (now % 10 == 3) for (Map.Entry<UUID, Errand> x : List.copyOf(ERRANDS.entrySet())) errand(level, x.getKey(), x.getValue(), now);
        if (now % 20 != 13) return;
        List<Guard> ready = new ArrayList<>();
        for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) {
            UUID id = g.getUUID();
            if (!g.isAlive()) continue;
            if (g.getTarget() != null) {
                FOUGHT.put(id, now);
                SPARRED.merge(id, 1, Integer::sum);
                continue;
            }
            Long last = FOUGHT.get(id);
            if (ERRANDS.containsKey(id) || GuardOwnership.getOwner(g) == null || !idle(g)) continue;
            if (last != null && now - last > CALM) {
                if (now - last > WINDOW) {
                    FOUGHT.remove(id);
                    SPARRED.remove(id);
                } else if (SPARRED.getOrDefault(id, 0) >= 3) ready.add(g);
            } else if (last == null && (now / 20 + id.hashCode()) % 15 == 0 && now - VISITED.getOrDefault(id, -100_000L) > VISIT) home(level, g, now);
        }
        if (!ready.isEmpty()) share(level, ready, now);
    }

    /** One look at the field for all of them; each gets the nearest thing that is of use to them. */
    private static void share(ServerLevel level, List<Guard> men, long now) {
        List<Guard> todo = new ArrayList<>(men);
        while (!todo.isEmpty()) {
            Guard first = todo.getFirst();
            UUID owner = GuardOwnership.getOwner(first);
            List<Guard> group = todo.stream().filter(g -> owner.equals(GuardOwnership.getOwner(g)) && g.distanceToSqr(first) < RADIUS * RADIUS).toList();
            todo.removeAll(group);
            List<ItemEntity> there = new ArrayList<>(level.getEntitiesOfClass(ItemEntity.class, new AABB(first.blockPosition()).inflate(RADIUS, 8.0D, RADIUS), i -> free(i, level, owner)));
            if (there.size() > 64) there = new ArrayList<>(there.subList(0, 64));
            boolean any = false;
            for (Guard g : group) {
                ItemEntity best = there.stream().filter(i -> worth(g, i.getItem()) > 0.0D && room(level, g, i.getItem())).max(Comparator.comparingDouble(i -> worth(g, i.getItem()) * 4.0D - g.distanceTo(i))).orElse(null);
                if (best == null) {
                    FOUGHT.remove(g.getUUID()); // nothing more for this one
                    SPARRED.remove(g.getUUID());
                    continue;
                }
                there.remove(best);
                CLAIMED.add(best.getUUID());
                Errand e = new Errand();
                e.item = best;
                e.until = now + 200;
                send(g, best.position(), e);
                any = true;
            }
            if (!any) continue;
        }
    }

    private static boolean room(ServerLevel level, Guard g, ItemStack s) {
        if (wears(g, s)) return true;
        SimpleContainer pack = GuardPack.of(level, g.getUUID());
        if (pack.canAddItem(s)) return true;
        for (int i = 0; i < pack.getContainerSize(); i++) {
            var bag = GuardPack.backpackOf(pack.getItem(i));
            if (bag != null && net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(bag, s.copy(), true).getCount() < s.getCount()) return true;
        }
        return false;
    }

    private static void errand(ServerLevel level, UUID id, Errand e, long now) {
        if (!(level.getEntity(id) instanceof Guard g)) {
            if (now > e.until + 200) {
                ERRANDS.remove(id);
                if (e.item != null) CLAIMED.remove(e.item.getUUID());
            }
            return;
        }
        if (!g.isAlive() || g.getTarget() != null || now > e.until || e.item != null && !e.item.isAlive()) {
            if (e.item != null && now > e.until) e.item.getPersistentData().remove(FALLEN); // out of reach: nobody else tries
            boolean fights = g.getTarget() != null;
            end(level, id, e);
            if (fights) FOUGHT.put(id, now);
            return;
        }
        if (g.isFollowing()) { // a new order from the commander: that comes first
            ERRANDS.remove(id);
            if (e.item != null) CLAIMED.remove(e.item.getUUID());
            return;
        }
        Vec3 to = e.item != null ? e.item.position() : Vec3.atCenterOf(e.chest);
        if (g.distanceToSqr(to) > (e.item != null ? 3.2D : 6.5D)) {
            if (now - e.asked >= 40) {
                e.asked = now;
                GuardModes.postAndMove(g, to, 1.1D);
            }
            return;
        }
        if (e.item != null) {
            ItemStack s = e.item.getItem().copy();
            if (take(level, g, s)) {
                g.take(e.item, 1);
                level.playSound(null, g.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.4F, 1.2F);
                picked++;
                if (s.isEmpty()) e.item.discard();
                else e.item.setItem(s);
            } else e.item.getPersistentData().remove(FALLEN);
        } else visit(level, g);
        end(level, id, e);
    }

    // ==== The store at home ====

    @Nullable
    private static HqRegistry.Hq hq(ServerLevel level, Guard g) {
        UUID owner = GuardOwnership.getOwner(g);
        String here = Kit.dimension(level);
        for (HqRegistry.Hq h : HqRegistry.get(level).ownedBy(owner)) if (h.dimension.equals(here) && h.pos.closerToCenterThan(g.position(), 24.0D)) return h;
        return null;
    }

    private static boolean closed(BlockEntity b) {
        String name = b instanceof Nameable n && n.getCustomName() != null ? n.getCustomName().getString().toLowerCase(Locale.ROOT) : "";
        return name.contains("privado") || name.contains("private") || b instanceof BaseContainerBlockEntity c && c.saveWithoutMetadata(c.getLevel().registryAccess()).contains("Lock");
    }

    private static List<BlockPos> stores(ServerLevel level, BlockPos hq) {
        List<BlockPos> out = new ArrayList<>();
        for (BlockPos q : BlockPos.betweenClosed(hq.offset(-DEPOT, -4, -DEPOT), hq.offset(DEPOT, 5, DEPOT))) {
            BlockEntity b = level.getBlockEntity(q);
            if (b instanceof Container c && c.getContainerSize() >= 27 && !closed(b) && !(b instanceof net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity r && r.getLootTable() != null)) out.add(q.immutable());
        }
        return out;
    }

    private static void home(ServerLevel level, Guard g, long now) {
        HqRegistry.Hq h = hq(level, g);
        if (h == null) return;
        VISITED.put(g.getUUID(), now);
        List<BlockPos> all = stores(level, h.pos);
        if (all.isEmpty()) return;
        boolean load = false;
        SimpleContainer pack = GuardPack.of(level, g.getUUID());
        for (int i = 0; i < pack.getContainerSize(); i++) if (spare(g, pack.getItem(i))) load = true;
        BlockPos best = null;
        for (BlockPos q : all) if (best == null || q.distSqr(g.blockPosition()) < best.distSqr(g.blockPosition())) if (load || wanted(level, g, h, (Container) level.getBlockEntity(q)) >= 0) best = q;
        if (best == null) return;
        Errand e = new Errand();
        e.chest = best;
        e.until = now + 300;
        send(g, Vec3.atBottomCenterOf(best), e);
    }

    /** What it doesn't need for the next fight. */
    private static boolean spare(Guard g, ItemStack s) {
        return !s.isEmpty() && GuardPack.backpackOf(s) == null && !supply(g, s) && !sidearm(g, s) && !s.is(net.hfstack.rallyguard.item.ModItems.PARACHUTE.get()) && !s.has(DataComponents.CUSTOM_NAME) && (weapon(s) || s.getItem() instanceof ArmorItem || s.getItem() instanceof ShieldItem || valuable(s));
    }

    /** A shooter keeps the best blade it carries for when it runs dry. */
    private static boolean sidearm(Guard g, ItemStack s) {
        if (!weapon(s) || GuardPack.ammoFor(s) != null || GuardPack.ammoFor(g.getMainHandItem()) == null || !(g.level() instanceof ServerLevel level)) return false;
        SimpleContainer pack = GuardPack.of(level, g.getUUID());
        for (int i = 0; i < pack.getContainerSize(); i++) {
            ItemStack o = pack.getItem(i);
            if (o != s && weapon(o) && GuardPack.ammoFor(o) == null && power(o) > power(s)) return false;
        }
        return true;
    }

    private static List<Guard> comrades(ServerLevel level, Guard g, HqRegistry.Hq h) {
        UUID owner = GuardOwnership.getOwner(g);
        return level.getEntitiesOfClass(Guard.class, new AABB(h.pos).inflate(28.0D), x -> x.isAlive() && owner.equals(GuardOwnership.getOwner(x)));
    }

    /** The slot of what this one may take, as one of a community, or -1. */
    private static int wanted(ServerLevel level, Guard g, HqRegistry.Hq h, Container c) {
        int best = -1;
        double most = 0.0D;
        List<Guard> others = comrades(level, g, h);
        for (int i = 0; i < c.getContainerSize(); i++) {
            ItemStack s = c.getItem(i);
            if (s.isEmpty() || s.has(DataComponents.CUSTOM_NAME) || net.hfstack.rallyguard.item.Consecration.marked(s)) continue;
            double d = 0.0D;
            if (wears(g, s)) {
                EquipmentSlot slot = s.getItem() instanceof ArmorItem a ? a.getEquipmentSlot() : EquipmentSlot.OFFHAND;
                double mine = slot == EquipmentSlot.OFFHAND ? 0.0D : armour(g.getItemBySlot(slot), slot);
                if (others.stream().anyMatch(o -> o != g && wears(o, s) && (slot == EquipmentSlot.OFFHAND ? 0.0D : armour(o.getItemBySlot(slot), slot)) < mine - 0.1D)) continue; // somebody has worse
                d = 2.0D + armour(s, slot) - mine;
            } else if (weapon(s) && ordinary(g.getMainHandItem())) {
                double more = interest(g, s) - interest(g, g.getMainHandItem());
                if (more < 0.18D || GuardPack.ammoFor(s) != null && !feeds(c, s)) continue;
                String type = WeaponMastery.archetype(s);
                if (others.stream().anyMatch(o -> o != g && ordinary(o.getMainHandItem()) && WeaponMastery.archetype(o.getMainHandItem()).equals(type) && interest(o, s) - interest(o, o.getMainHandItem()) > more + 0.1D)) continue; // better in other hands
                d = 1.0D + more;
            } else if (s.is(Items.TOTEM_OF_UNDYING) && !has(level, g, s) && !g.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) d = 1.5D;
            else if (s.is(Items.GOLDEN_APPLE) && !has(level, g, s)) d = 0.5D;
            if (d > most) {
                most = d;
                best = i;
            }
        }
        return best;
    }

    private static boolean feeds(Container c, ItemStack weapon) {
        var ammo = GuardPack.ammoFor(weapon);
        for (int i = 0; i < c.getContainerSize(); i++) if (ammo != null && ammo.test(c.getItem(i))) return true;
        return !RallyConfig.on(RallyConfig.FINITE_ARROWS) && ammo != null && ammo.test(new ItemStack(Items.ARROW));
    }

    private static boolean has(ServerLevel level, Guard g, ItemStack s) {
        SimpleContainer pack = GuardPack.of(level, g.getUUID());
        for (int i = 0; i < pack.getContainerSize(); i++) if (pack.getItem(i).is(s.getItem())) return true;
        return false;
    }

    private static String key(BlockPos at, ItemStack s) {
        return at.asLong() + ":" + s.getItemHolder().getRegisteredName();
    }

    private static void visit(ServerLevel level, Guard g) {
        Errand e = ERRANDS.get(g.getUUID());
        HqRegistry.Hq h = hq(level, g);
        if (e == null || h == null || !(level.getBlockEntity(e.chest) instanceof Container c)) return;
        String me = g.getDisplayName().getString();
        g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        level.playSound(null, e.chest, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.5F, 1.0F);
        SimpleContainer pack = GuardPack.of(level, g.getUUID());
        for (int i = 0; i < pack.getContainerSize(); i++) {
            ItemStack s = pack.getItem(i);
            if (!spare(g, s)) continue;
            LEFT.put(key(e.chest, s), me);
            ItemStack over = put(c, s.copy());
            if (over.getCount() < s.getCount()) left++;
            pack.setItem(i, over);
        }
        boolean arm = false, blade = false;
        for (int k = 0; k < 3; k++) {
            int i = wanted(level, g, h, c);
            if (i < 0) break;
            ItemStack s = c.getItem(i);
            boolean isBlade = weapon(s), isArmour = s.getItem() instanceof ArmorItem || s.getItem() instanceof ShieldItem;
            if (isBlade && blade || isArmour && arm) break;
            blade |= isBlade;
            arm |= isArmour;
            ItemStack one = c.removeItem(i, 1);
            if (one.isEmpty()) break;
            String from = LEFT.remove(key(e.chest, one));
            taken++;
            if (isBlade) {
                String was = WeaponMastery.archetype(g.getMainHandItem()), type = WeaponMastery.archetype(one);
                Kit.tell(level.getServer(), GuardOwnership.getOwner(g), Kit.text(from == null || from.equals(me) ? "spoils.took" : "spoils.took_from", g.getDisplayName(), one.getHoverName(), from == null ? "" : from).withStyle(ChatFormatting.GRAY));
                if (!was.equals(type) && Veterancy.rank(g) >= 1) Kit.tell(level.getServer(), GuardOwnership.getOwner(g), Kit.text("spoils.changed", g.getDisplayName()).withStyle(ChatFormatting.DARK_GRAY));
                equip(level, g, one, EquipmentSlot.MAINHAND);
                Veterancy.edit(level, g.getUUID()).rareCounts.merge("took:" + type, 1, Integer::sum);
            } else if (isArmour) equip(level, g, one, one.getItem() instanceof ArmorItem a ? a.getEquipmentSlot() : EquipmentSlot.OFFHAND);
            else if (one.is(Items.TOTEM_OF_UNDYING) && g.getOffhandItem().isEmpty()) g.setItemSlot(EquipmentSlot.OFFHAND, one);
            else {
                ItemStack over = stow(level, g, one);
                if (!over.isEmpty()) put(c, over);
            }
        }
        // what it has just taken off stays in the store too
        for (int i = 0; i < pack.getContainerSize(); i++) if (spare(g, pack.getItem(i))) {
            LEFT.put(key(e.chest, pack.getItem(i)), me);
            pack.setItem(i, put(c, pack.getItem(i).copy()));
        }
        c.setChanged();
        pack.setChanged();
    }

    static ItemStack put(Container c, ItemStack s) {
        for (int pass = 0; pass < 2; pass++) for (int i = 0; i < c.getContainerSize() && !s.isEmpty(); i++) {
            ItemStack in = c.getItem(i);
            if (pass == 0 && !in.isEmpty() && ItemStack.isSameItemSameComponents(in, s) && in.getCount() < in.getMaxStackSize()) {
                int n = Math.min(s.getCount(), in.getMaxStackSize() - in.getCount());
                in.grow(n);
                s.shrink(n);
            } else if (pass == 1 && in.isEmpty() && c.canPlaceItem(i, s)) {
                c.setItem(i, s.copy());
                s = ItemStack.EMPTY;
            }
        }
        return s;
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        FOUGHT.clear();
        SPARRED.clear();
        VISITED.clear();
        ERRANDS.clear();
        CLAIMED.clear();
        LEFT.clear();
    }

    /** Self-test. */
    static void hurry(UUID id) {
        VISITED.remove(id);
        FOUGHT.remove(id);
    }
}
