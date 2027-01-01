package net.hfstack.rallyguard.campaign;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.hfstack.rallyguard.compat.Claims;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Predicate;

/**
 * 2027-01-01 (David: "mejora logística"): the quartermaster. {@code /intendente} names a guard; {@code /intendente origen}
 * and {@code /intendente destino} mark what you look at: where he takes from, and what has to be kept supplied. What a place
 * asks for is what you hold when you mark it, or what its name or its kind says (an armoury, a kitchen, a furnace, a shield
 * generator, a blaze burner), or else what it already has. {@code /intendente anden ...} marks a platform: whatever train
 * or mule stops there is loaded or unloaded. He carries one load at a time, on foot and in sight, in his other hand. Only on
 * land of his owner's, and never to or from anything called "private".
 */
public final class Quartermaster {
    private static final String TAG = "rallyguard:stock", JOB = "stock";
    private static final int MOST = 8, RANGE = 64, PLATFORM = 9;
    static int delivered;

    /** One marked place. */
    static final class Mark {
        boolean from, platform;
        BlockPos pos;
        /** fuel, food, ammo, or nothing: then {@link #items}. */
        String kind = "";
        final List<Item> items = new ArrayList<>();
        int amount = 64;

        boolean wants(ItemStack s) {
            return !s.isEmpty() && (kind.isEmpty() ? items.contains(s.getItem()) : is(kind, s));
        }

        MutableComponent asks() {
            if (!kind.isEmpty()) return Kit.text("stock.kind." + kind);
            MutableComponent out = Component.empty();
            for (int i = 0; i < Math.min(3, items.size()); i++) out.append(i == 0 ? "" : ", ").append(items.get(i).getDescription());
            return items.size() > 3 ? out.append("…") : out;
        }

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putBoolean("From", from);
            t.putBoolean("Platform", platform);
            t.putLong("Pos", pos.asLong());
            t.putString("Kind", kind);
            t.putInt("Amount", amount);
            ListTag l = new ListTag();
            for (Item i : items) l.add(StringTag.valueOf(BuiltInRegistries.ITEM.getKey(i).toString()));
            t.put("Items", l);
            return t;
        }

        static Mark load(CompoundTag t) {
            Mark m = new Mark();
            m.from = t.getBoolean("From");
            m.platform = t.getBoolean("Platform");
            m.pos = BlockPos.of(t.getLong("Pos"));
            m.kind = t.getString("Kind");
            m.amount = Math.max(1, t.getInt("Amount"));
            for (Tag i : t.getList("Items", Tag.TAG_STRING)) {
                ResourceLocation id = ResourceLocation.tryParse(i.getAsString());
                if (id != null && BuiltInRegistries.ITEM.containsKey(id)) m.items.add(BuiltInRegistries.ITEM.get(id));
            }
            return m;
        }
    }

    private static final class Store {
        final List<Mark> marks = new ArrayList<>();
        BlockPos home;
        /** His own things while he has a load in that hand. */
        ItemStack own = ItemStack.EMPTY;
        boolean carries;
        // the errand
        Mark to, from;
        Item item;
        int missing;
        long asked, until, look;
        final Map<Mark, Long> skip = new HashMap<>();
        boolean told;
    }

    private static final Map<UUID, Store> STORES = new HashMap<>();

    static boolean is(Guard g) {
        return g.getPersistentData().contains(TAG);
    }

    private static boolean is(String kind, ItemStack s) {
        return switch (kind) {
            case "fuel" -> s.is(ItemTags.COALS) || s.is(Items.COAL_BLOCK);
            case "food" -> s.has(DataComponents.FOOD) && s.get(DataComponents.FOOD).nutrition() >= 3 && s.get(DataComponents.FOOD).effects().isEmpty();
            case "ammo" -> s.is(ItemTags.ARROWS) || BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().matches(".*(cannon_?ball|cartridge|bullet|ammo|(^|_)shell($|_)).*");
            default -> false;
        };
    }

    // ==== A place that holds things ====

    private abstract static class Hold {
        Vec3 at;
        double reach = 3.4D;

        abstract int count(Predicate<ItemStack> what);

        /** What is left of it. */
        abstract ItemStack put(ItemStack s, boolean try_);

        abstract ItemStack take(Predicate<ItemStack> what, int n, boolean try_);
    }

    private static final class Shelf extends Hold {
        final IItemHandler h;

        Shelf(IItemHandler h, Vec3 at, double reach) {
            this.h = h;
            this.at = at;
            this.reach = reach;
        }

        @Override
        int count(Predicate<ItemStack> what) {
            int n = 0;
            for (int i = 0; i < h.getSlots(); i++) if (what.test(h.getStackInSlot(i))) n += h.getStackInSlot(i).getCount();
            return n;
        }

        @Override
        ItemStack put(ItemStack s, boolean try_) {
            return ItemHandlerHelper.insertItemStacked(h, s, try_);
        }

        @Override
        ItemStack take(Predicate<ItemStack> what, int n, boolean try_) {
            ItemStack out = ItemStack.EMPTY;
            for (int i = 0; i < h.getSlots() && out.getCount() < n; i++) {
                ItemStack s = h.getStackInSlot(i);
                if (!what.test(s) || !out.isEmpty() && !ItemStack.isSameItemSameComponents(s, out)) continue;
                ItemStack got = h.extractItem(i, Math.min(n, s.getMaxStackSize()) - out.getCount(), try_);
                if (got.isEmpty()) continue;
                if (out.isEmpty()) out = got.copy();
                else out.grow(got.getCount());
            }
            return out;
        }
    }

    /** A blaze burner eats: what it has is the time it will still burn, in coals. */
    private static final class Burner extends Hold {
        final ServerLevel level;
        final BlockEntity be;

        Burner(ServerLevel level, BlockEntity be) {
            this.level = level;
            this.be = be;
            this.at = Decks.world(level, be.getBlockPos());
        }

        @Override
        int count(Predicate<ItemStack> what) {
            return (int) Reflect.call(be, "getRemainingBurnTime") / 1600;
        }

        @Override
        ItemStack put(ItemStack s, boolean try_) {
            ItemStack left = s.copy();
            for (int i = 0; i < (try_ ? 1 : 8) && !left.isEmpty(); i++) {
                int had = left.getCount();
                var r = (InteractionResultHolder<?>) Reflect.callStatic(be.getBlockState().getBlock().getClass(), "tryInsert", be.getBlockState(), level, be.getBlockPos(), left, false, false, try_);
                if (!r.getResult().consumesAction()) break;
                if (left.getCount() == had) left.shrink(1);
            }
            return left;
        }

        @Override
        ItemStack take(Predicate<ItemStack> what, int n, boolean try_) {
            return ItemStack.EMPTY;
        }
    }

    private static final class Mule extends Hold {
        final AbstractChestedHorse h;
        final List<SlotAccess> slots;

        Mule(AbstractChestedHorse h) {
            this.h = h;
            this.at = h.position();
            this.slots = PackMule.chest(h);
        }

        @Override
        int count(Predicate<ItemStack> what) {
            return slots.stream().map(SlotAccess::get).filter(what).mapToInt(ItemStack::getCount).sum();
        }

        @Override
        ItemStack put(ItemStack s, boolean try_) {
            ItemStack left = s.copy();
            for (int pass = 0; pass < 2; pass++) for (SlotAccess a : slots) {
                ItemStack there = a.get();
                if (left.isEmpty() || (pass == 0 ? !ItemStack.isSameItemSameComponents(there, left) : !there.isEmpty())) continue;
                int n = Math.min(left.getCount(), left.getMaxStackSize() - there.getCount());
                if (n <= 0) continue;
                if (!try_) a.set(left.copyWithCount(there.getCount() + n));
                left.shrink(n);
            }
            return left;
        }

        @Override
        ItemStack take(Predicate<ItemStack> what, int n, boolean try_) {
            for (SlotAccess a : slots) {
                ItemStack s = a.get();
                if (!what.test(s)) continue;
                int k = Math.min(n, s.getCount());
                ItemStack out = s.copyWithCount(k);
                if (!try_) a.set(s.getCount() == k ? ItemStack.EMPTY : s.copyWithCount(s.getCount() - k));
                return out;
            }
            return ItemStack.EMPTY;
        }
    }

    /** With claims installed, his owner's land or an ally's; without them there is no such thing as somebody's land. */
    private static boolean ours(ServerLevel level, Vec3 at, UUID owner) {
        if (!Claims.installed()) return true;
        BlockPos p = BlockPos.containing(at);
        return Claims.of(level, p) != null && !Claims.foreign(level, p, owner);
    }

    @Nullable
    private static IItemHandler handler(ServerLevel level, BlockEntity b) {
        IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, b.getBlockPos(), b instanceof AbstractFurnaceBlockEntity ? Direction.NORTH : null);
        if (h == null) h = level.getCapability(Capabilities.ItemHandler.BLOCK, b.getBlockPos(), Direction.UP);
        return h == null && b instanceof Container c ? new InvWrapper(c) : h;
    }

    private static boolean burner(BlockEntity b) {
        return BuiltInRegistries.BLOCK.getKey(b.getBlockState().getBlock()).toString().equals("create:blaze_burner");
    }

    @Nullable
    private static Hold hold(ServerLevel level, BlockPos pos, UUID owner) {
        if (!level.isLoaded(pos)) return null;
        BlockEntity b = level.getBlockEntity(pos);
        if (b == null || Spoils.closed(b)) return null;
        Object ship = Decks.at(level, pos);
        Vec3 at = Decks.world(level, pos);
        if (!ours(level, at, owner)) return null;
        if (burner(b)) return new Burner(level, b);
        IItemHandler h = handler(level, b);
        return h == null ? null : new Shelf(h, at, ship == null ? 3.4D : 6.0D); // over the rail of a ship
    }

    private static boolean stopped(Entity e) {
        return Math.abs(e.getX() - e.xo) + Math.abs(e.getZ() - e.zo) < 0.02D;
    }

    /** What a mark gives on to now: one container, or everything that stands at the platform. */
    private static List<Hold> holds(ServerLevel level, Mark m, UUID owner) {
        List<Hold> out = new ArrayList<>();
        if (!m.platform) {
            Hold h = hold(level, m.pos, owner);
            if (h != null) out.add(h);
            return out;
        }
        if (!level.isLoaded(m.pos) || !ours(level, Vec3.atCenterOf(m.pos), owner)) return out;
        for (Entity e : level.getEntities((Entity) null, new AABB(m.pos).inflate(PLATFORM, 5.0D, PLATFORM), x -> x instanceof AbstractChestedHorse || Seats.isContraption(x))) {
            if (!e.isAlive() || !stopped(e)) continue;
            if (e instanceof AbstractChestedHorse h) {
                if (h.hasChest() && owner.equals(h.getOwnerUUID())) out.add(new Mule(h));
                continue;
            }
            try {
                UUID whose = trainOwner(e);
                if (whose != null && !whose.equals(owner) && !WarRegistry.allied(level, owner, whose)) continue;
                IItemHandler h = (IItemHandler) Reflect.call(Reflect.call(Reflect.call(e, "getContraption"), "getStorage"), "getAllItems");
                Vec3 c = Vec3.atBottomCenterOf(m.pos); // the near side of it
                AABB b = e.getBoundingBox();
                if (h.getSlots() > 0) out.add(new Shelf(h, new Vec3(Math.clamp(c.x, b.minX, b.maxX), Math.max(c.y, b.minY), Math.clamp(c.z, b.minZ, b.maxZ)), 5.0D));
            } catch (RuntimeException | LinkageError x) {
                continue; // nothing in it, or another version
            }
        }
        return out;
    }

    @Nullable
    private static UUID trainOwner(Entity e) {
        if (!e.getClass().getSimpleName().equals("CarriageContraptionEntity")) return null;
        Object c = Reflect.call(e, "getCarriage");
        return c == null ? null : (UUID) Reflect.get(Reflect.get(c, "train"), "owner");
    }

    // ==== The work ====

    private static Store store(ServerLevel level, Guard g) {
        return STORES.computeIfAbsent(g.getUUID(), k -> {
            Store s = new Store();
            CompoundTag t = g.getPersistentData().getCompound(TAG);
            for (Tag m : t.getList("Marks", Tag.TAG_COMPOUND)) s.marks.add(Mark.load((CompoundTag) m));
            s.home = t.contains("Home") ? BlockPos.of(t.getLong("Home")) : g.blockPosition();
            s.carries = t.getBoolean("Carries");
            s.own = ItemStack.parseOptional(level.registryAccess(), t.getCompound("Own"));
            return s;
        });
    }

    private static void save(ServerLevel level, Guard g, Store s) {
        CompoundTag t = new CompoundTag();
        ListTag l = new ListTag();
        for (Mark m : s.marks) l.add(m.save());
        t.put("Marks", l);
        t.putLong("Home", s.home.asLong());
        t.putBoolean("Carries", s.carries);
        if (!s.own.isEmpty()) t.put("Own", s.own.save(level.registryAccess()));
        g.getPersistentData().put(TAG, t);
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 10 != 7 || !RallyConfig.on(RallyConfig.STOREKEEPERS)) return;
        for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) if (g.isAlive() && is(g)) work(level, g, store(level, g), level.getGameTime());
    }

    private static void work(ServerLevel level, Guard g, Store s, long now) {
        UUID owner = GuardOwnership.getOwner(g);
        if (owner == null || g.isFollowing()) { // a new order: that comes first
            resign(level, g);
            Kit.tell(level.getServer(), owner, Kit.text("stock.left", g.getDisplayName()).withStyle(ChatFormatting.GRAY));
            return;
        }
        if (g.getTarget() != null || g.isPassenger() || g.isSleeping()) return;
        s.skip.values().removeIf(t -> t < now);
        if (s.carries) {
            deliver(level, g, s, owner, now);
            return;
        }
        if (s.from == null) {
            if (now < s.look) return;
            if (!plan(level, g, s, owner, now)) {
                s.look = now + 60;
                if (Kit.flat(g.position(), Vec3.atCenterOf(s.home)) > 3.0D && g.getNavigation().isDone()) GuardModes.postAndMove(g, Vec3.atBottomCenterOf(s.home), 1.0D);
                return;
            }
        }
        List<Hold> there = holds(level, s.from, owner);
        Hold h = there.stream().filter(x -> x.count(k -> k.is(s.item)) > 0).min(Comparator.comparingDouble(x -> x.at.distanceToSqr(g.position()))).orElse(null);
        if (h == null) {
            s.from = null;
            return;
        }
        if (!at(level, g, s, s.from, h, now)) return;
        int load = Math.min(s.missing, 16 + 12 * Veterancy.rank(g));
        ItemStack got = h.take(k -> k.is(s.item), load, false);
        s.from = null;
        if (got.isEmpty()) return;
        s.own = g.getOffhandItem().copy();
        g.setItemSlot(EquipmentSlot.OFFHAND, got);
        s.carries = true;
        s.until = 0;
        hands(level, g, h);
        save(level, g, s);
    }

    /** What is missing most, and where there is some. */
    private static boolean plan(ServerLevel level, Guard g, Store s, UUID owner, long now) {
        for (Mark to : s.marks) {
            if (to.from || s.skip.containsKey(to)) continue;
            for (Hold h : holds(level, to, owner)) {
                int amount = h instanceof Burner ? Math.min(4, to.amount) : to.amount;
                List<Predicate<ItemStack>> asks = new ArrayList<>();
                if (to.kind.isEmpty()) for (Item i : to.items) asks.add(k -> k.is(i));
                else asks.add(to::wants);
                for (Predicate<ItemStack> ask : asks) {
                    int missing = amount - h.count(ask);
                    if (missing < Math.clamp(amount / 4, 1, 16)) continue;
                    for (Mark from : s.marks) {
                        if (!from.from || s.skip.containsKey(from) || from.platform == to.platform && from.pos.equals(to.pos)) continue;
                        for (Hold src : holds(level, from, owner)) {
                            ItemStack some = src.take(ask, 1, true);
                            if (some.isEmpty() || !h.put(some.copyWithCount(1), true).isEmpty()) continue;
                            s.to = to;
                            s.from = from;
                            s.item = some.getItem();
                            s.missing = missing;
                            s.until = s.asked = 0;
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private static void deliver(ServerLevel level, Guard g, Store s, UUID owner, long now) {
        ItemStack load = g.getOffhandItem();
        if (load.isEmpty()) {
            done(level, g, s);
            return;
        }
        Mark best = null;
        Hold into = null;
        List<Mark> order = new ArrayList<>(s.marks);
        if (s.to != null && order.remove(s.to)) order.addFirst(s.to);
        for (int pass = 0; pass < 2 && into == null; pass++) for (Mark m : order) { // where it is wanted; or else back where such things come from
            if (into != null) break;
            if (m.from == (pass == 0) || s.skip.containsKey(m) || pass == 0 && !m.wants(load)) continue;
            for (Hold h : holds(level, m, owner)) if (h.put(load.copyWithCount(1), true).isEmpty()) {
                best = m;
                into = h;
                break;
            }
        }
        if (into == null) return; // the train left: he waits with it
        if (!at(level, g, s, best, into, now)) return;
        int had = load.getCount();
        ItemStack left = into.put(load.copy(), false);
        g.setItemSlot(EquipmentSlot.OFFHAND, left);
        hands(level, g, into);
        if (!best.from) delivered += had - left.getCount();
        s.until = s.asked = 0;
        if (left.isEmpty()) done(level, g, s);
        else s.skip.put(best, now + 100); // full
    }

    private static void done(ServerLevel level, Guard g, Store s) {
        g.setItemSlot(EquipmentSlot.OFFHAND, s.own);
        s.own = ItemStack.EMPTY;
        s.carries = false;
        s.to = s.from = null;
        s.look = 0;
        save(level, g, s);
    }

    private static void hands(ServerLevel level, Guard g, Hold h) {
        g.getLookControl().setLookAt(h.at.x, h.at.y, h.at.z);
        g.swing(InteractionHand.OFF_HAND);
        level.playSound(null, g.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.5F, 0.8F);
    }

    /** True once he is there; walks otherwise, and gives that place a rest when it can't be reached. */
    private static boolean at(ServerLevel level, Guard g, Store s, Mark m, Hold h, long now) {
        if (Kit.flat(g.position(), h.at) <= h.reach && Math.abs(g.getY() - h.at.y) < h.reach + 1.0D) return true;
        if (s.until == 0) s.until = now + 700;
        if (now > s.until) {
            s.skip.put(m, now + 1200);
            s.until = 0;
            s.from = null;
            if (!s.told) Kit.tell(level.getServer(), GuardOwnership.getOwner(g), Kit.text("stock.no_way", g.getDisplayName(), BlockPos.containing(h.at).toShortString()).withStyle(ChatFormatting.YELLOW));
            s.told = true;
            return false;
        }
        if (s.asked == 0 || now - s.asked >= 40) {
            s.asked = now;
            GuardModes.postAndMove(g, h.at, 1.1D);
        }
        return false;
    }

    static void resign(ServerLevel level, Guard g) {
        Store s = store(level, g);
        if (s.carries) {
            ItemStack load = g.getOffhandItem().copy();
            g.setItemSlot(EquipmentSlot.OFFHAND, s.own);
            if (!load.isEmpty()) Containers.dropItemStack(level, g.getX(), g.getY(), g.getZ(), load);
        }
        STORES.remove(g.getUUID());
        g.getPersistentData().remove(TAG);
        if (JOB.equals(g.getPersistentData().getString(Travel.BUSY))) Travel.setBusy(g, null);
    }

    /** Killed with a load: it falls where he falls, and his own things with it. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Guard g) || !(g.level() instanceof ServerLevel level) || !is(g)) return;
        resign(level, g);
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        STORES.clear();
    }

    // ==== Orders ====

    @Nullable
    static Guard mine(ServerPlayer p) {
        return p.serverLevel().getEntitiesOfClass(Guard.class, p.getBoundingBox().inflate(RANGE), g -> g.isAlive() && is(g) && GuardOwnership.isOwnedBy(g, p.getUUID())).stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
    }

    @Nullable
    static Guard name(ServerPlayer p) {
        Guard g = mine(p);
        if (g != null) return g;
        g = Kit.chosen(p, 32.0D, 40).stream().filter(x -> !x.isPassenger() && !Duties.has(x) && !net.hfstack.rallyguard.power.Necromancer.risen(x)).findFirst().orElse(null);
        if (g == null) {
            Kit.fail(p, "stock.nobody");
            return null;
        }
        GuardModes.postHere(g);
        Travel.setBusy(g, JOB);
        STORES.remove(g.getUUID());
        g.getPersistentData().put(TAG, new CompoundTag());
        Store s = store(p.serverLevel(), g);
        save(p.serverLevel(), g, s);
        Kit.ok(p, "stock.named", g.getDisplayName());
        return g;
    }

    private static int off(ServerPlayer p) {
        Kit.fail(p, "off");
        return 0;
    }

    static int show(ServerPlayer p) {
        if (!RallyConfig.on(RallyConfig.STOREKEEPERS)) return off(p);
        Guard g = name(p);
        if (g == null) return 0;
        Store s = store(p.serverLevel(), g);
        if (s.marks.isEmpty()) {
            p.sendSystemMessage(Kit.text("stock.how").withStyle(ChatFormatting.GRAY));
            return 1;
        }
        for (int i = 0; i < s.marks.size(); i++) {
            Mark m = s.marks.get(i);
            MutableComponent line = Kit.text(m.from ? "stock.line_from" : "stock.line_to", i + 1, place(p.serverLevel(), m), m.asks(), m.amount);
            p.sendSystemMessage(line.append(" ").append(Kit.button(Component.literal("x"), "/intendente borrar " + (i + 1), false)));
        }
        return 1;
    }

    private static Component place(ServerLevel level, Mark m) {
        BlockPos at = BlockPos.containing(m.platform ? Vec3.atCenterOf(m.pos) : Decks.world(level, m.pos));
        BlockEntity b = m.platform || !level.isLoaded(m.pos) ? null : level.getBlockEntity(m.pos);
        Component name = m.platform ? Kit.text("stock.platform") : b instanceof Nameable n ? n.getDisplayName() : level.isLoaded(m.pos) ? level.getBlockState(m.pos).getBlock().getName() : Component.literal("?");
        return Component.empty().append(name).append(" (" + at.toShortString() + ")");
    }

    static int mark(ServerPlayer p, boolean from, boolean platform, int amount) {
        HitResult hit = p.pick(8.0D, 1.0F, false);
        BlockPos at = platform ? p.blockPosition() : hit instanceof BlockHitResult b && hit.getType() == HitResult.Type.BLOCK ? b.getBlockPos() : null;
        return at == null ? Kit.fail(p, "stock.look") : mark(p, at, from, platform, amount);
    }

    static int mark(ServerPlayer p, BlockPos at, boolean from, boolean platform, int amount) {
        if (!RallyConfig.on(RallyConfig.STOREKEEPERS)) return off(p);
        ServerLevel level = p.serverLevel();
        Mark m = new Mark();
        m.from = from;
        m.platform = platform;
        m.pos = at.immutable();
        m.amount = amount;
        if (!ours(level, platform ? Vec3.atCenterOf(at) : Decks.world(level, at), p.getUUID())) return Kit.fail(p, "stock.land");
        BlockEntity b = platform ? null : level.getBlockEntity(at);
        if (!platform) {
            if (b == null || !burner(b) && handler(level, b) == null) return Kit.fail(p, "stock.look");
            if (Spoils.closed(b)) return Kit.fail(p, "stock.private");
        }
        if (!from) {
            asks(level, m, b, p.getMainHandItem());
            if (m.kind.isEmpty() && m.items.isEmpty()) return Kit.fail(p, "stock.what");
        }
        Guard g = name(p);
        if (g == null) return 0;
        Store s = store(level, g);
        s.marks.removeIf(x -> x.pos.equals(m.pos) && x.platform == m.platform && x.from == m.from);
        if (s.marks.size() >= MOST) return Kit.fail(p, "stock.many", MOST);
        s.marks.add(m);
        s.look = 0;
        s.told = false;
        if (!s.carries) s.from = null;
        save(level, g, s);
        Kit.ok(p, from ? "stock.from" : "stock.to", g.getDisplayName(), place(level, m), m.asks(), m.amount);
        if (s.marks.stream().noneMatch(x -> x.from != from)) p.sendSystemMessage(Kit.text(from ? "stock.now_to" : "stock.now_from").withStyle(ChatFormatting.GRAY));
        return 1;
    }

    /** What you hold; or what its name says; or what it burns; or what it has. */
    private static void asks(ServerLevel level, Mark m, @Nullable BlockEntity b, ItemStack held) {
        if (!held.isEmpty()) {
            m.items.add(held.getItem());
            return;
        }
        if (b == null) return;
        String name = b instanceof Nameable n && n.getCustomName() != null ? n.getCustomName().getString().toLowerCase(Locale.ROOT) : "";
        if (name.matches(".*(armer|arsenal|munici|ammo|armour|armor).*")) m.kind = "ammo";
        else if (name.matches(".*(comida|cocina|despensa|cozinha|food|kitchen|pantry).*")) m.kind = "food";
        else if (name.matches(".*(carb[oó]n|carv[aã]o|combust|coal|fuel).*") || b instanceof AbstractFurnaceBlockEntity || burner(b)) m.kind = "fuel";
        if (!m.kind.isEmpty()) return;
        IItemHandler h = handler(level, b);
        if (h == null) return;
        for (int i = 0; i < h.getSlots() && m.items.size() < 9; i++) if (!h.getStackInSlot(i).isEmpty() && !m.items.contains(h.getStackInSlot(i).getItem())) m.items.add(h.getStackInSlot(i).getItem());
        if (h.getSlots() < 9 && (m.items.isEmpty() || m.items.stream().allMatch(i -> is("fuel", new ItemStack(i)))) && ItemHandlerHelper.insertItem(h, new ItemStack(Items.COAL), true).isEmpty()) { // a machine that burns
            m.items.clear();
            m.kind = "fuel";
        }
    }

    private static int erase(ServerPlayer p, int n) {
        Guard g = mine(p);
        if (g == null) return Kit.fail(p, "stock.none");
        Store s = store(p.serverLevel(), g);
        if (n > s.marks.size()) return Kit.fail(p, "stock.none");
        if (n <= 0) s.marks.clear();
        else s.marks.remove(n - 1);
        if (!s.carries) s.from = null;
        save(p.serverLevel(), g, s);
        return Kit.ok(p, "stock.erased");
    }

    private static int free(ServerPlayer p) {
        Guard g = mine(p);
        if (g == null) return Kit.fail(p, "stock.none");
        resign(p.serverLevel(), g);
        GuardModes.postHere(g);
        return Kit.ok(p, "stock.free", g.getDisplayName());
    }

    private interface Order {
        int run(ServerPlayer p, int n);
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> order(String name, String arg, int least, Order o) {
        return Commands.literal(name).executes(c -> o.run(c.getSource().getPlayerOrException(), 64 * (least > 0 ? 1 : 0)))
                .then(Commands.argument(arg, IntegerArgumentType.integer(1, 2304)).executes(c -> o.run(c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, arg))));
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("intendente").executes(c -> show(c.getSource().getPlayerOrException()))
                .then(Commands.literal("origen").executes(c -> mark(c.getSource().getPlayerOrException(), true, false, 64)))
                .then(order("destino", "cantidad", 1, (p, n) -> mark(p, false, false, n)))
                .then(Commands.literal("anden").then(Commands.literal("descargar").executes(c -> mark(c.getSource().getPlayerOrException(), true, true, 64)))
                        .then(order("cargar", "cantidad", 1, (p, n) -> mark(p, false, true, n))))
                .then(order("borrar", "numero", 0, Quartermaster::erase))
                .then(Commands.literal("libre").executes(c -> free(c.getSource().getPlayerOrException()))));
    }
}
