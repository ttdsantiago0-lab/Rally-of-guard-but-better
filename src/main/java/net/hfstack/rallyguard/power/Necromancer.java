package net.hfstack.rallyguard.power;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.hfstack.rallyguard.campaign.Bands;
import net.hfstack.rallyguard.campaign.Chronicle;
import net.hfstack.rallyguard.campaign.Kit;
import net.hfstack.rallyguard.campaign.Markets;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.Stance;
import net.hfstack.rallyguard.contract.StanceRegistry;
import net.hfstack.rallyguard.event.GuardRosterCleanupHandler;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 2026-12-31 (David's necromancer). Two things. In battle, a guard with the bone staff raises somebody who died near it in the
 * last minute: it comes back with a skull for a face, fights for a minute and crumbles. And at a soul fire, for a good deal
 * of Tribute, one of YOUR guards who died can come back for good, one rank below what it was: {@code /nigromante caidos}.
 */
public final class Necromancer {
    private static final String MASTER = "rallyguard:raisedBy";
    public static final String RISEN = "rallyguard:risenUntil";
    static final int PLAYER_MAX = 3, LASTS = 20 * 60, FRESH = 20 * 60, REMEMBERED = 12;
    private static final double REACH = 18.0D;

    private record Corpse(Vec3 at, long when, String name, ItemStack hand) {
    }

    private static final Map<ServerLevel, List<Corpse>> DEAD = new HashMap<>();
    private static final Map<Guard, Long> NEXT = new WeakHashMap<>();

    public static boolean is(Guard g) {
        return g.getMainHandItem().is(ModItems.BONE_STAFF.get()) || g.getOffhandItem().is(ModItems.BONE_STAFF.get());
    }

    public static boolean risen(LivingEntity e) {
        return e.getPersistentData().contains(RISEN);
    }

    // ==== In battle ====

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onDeath(LivingDeathEvent event) {
        LivingEntity e = event.getEntity();
        if (!(e.level() instanceof ServerLevel level) || e instanceof Player || risen(e) || !RallyConfig.on(RallyConfig.POWERS)) return;
        // what the fallen kill counts for whoever raised them
        if (event.getSource().getEntity() instanceof Guard k && risen(k) && k.getPersistentData().hasUUID(MASTER) && level.getEntity(k.getPersistentData().getUUID(MASTER)) instanceof Guard n && n.isAlive()) {
            net.hfstack.rallyguard.veterancy.VeterancyEvents.award(level, n, Math.min(20.0D, 4.0D + e.getMaxHealth() * 0.3D), net.hfstack.rallyguard.contract.VeterancyRegistry.Path.HISTORY);
        }
        if (e.getBbWidth() > 1.6F || e.getBbHeight() < 0.9F) return; // people, and things about their size
        List<Corpse> all = DEAD.computeIfAbsent(level, l -> new ArrayList<>());
        all.removeIf(c -> level.getGameTime() - c.when > FRESH);
        if (all.size() > 48) all.removeFirst();
        ItemStack hand = e.getMainHandItem();
        all.add(new Corpse(e.position(), level.getGameTime(), e instanceof Guard && e.hasCustomName() ? e.getName().getString() : "", hand.getItem() instanceof net.minecraft.world.item.TieredItem ? new ItemStack(hand.getItem()) : ItemStack.EMPTY));
        if (e instanceof Guard g && g.getOwnerId() != null && !Bands.isBand(level, g.getOwnerId()) && !g.getPersistentData().contains("rallyguard:mercUntil"))
            Fallen.get(level).add(g.getOwnerId(), new Lost(g.getName().getString(), Veterancy.rank(g), level.getServer().overworld().getDayTime() / 24000L));
    }

    /** How many a necromancer of this rank keeps on their feet: 2, 3, 4, 6, 8 and, at the very top, 10 (David). */
    public static int most(int rank) {
        return new int[]{2, 3, 4, 6, 8, 10}[Math.clamp(rank, 0, 5)];
    }

    /** From rank 4 it calls what never was a person, and at rank 5 something worse (David: "un necromancer demasiado avanzado podría invocar ciertos mobs"). */
    static final int CALLS = 4;
    private static final String[][] THRALLS = {{"cataclysm:draugr", "iceandfire:dread_ghoul", "minecraft:wither_skeleton"}, {"iceandfire:dread_beast", "cataclysm:draugr", "minecraft:wither_skeleton"},
            {"cataclysm:elite_draugr", "iceandfire:dread_knight", "minecraft:wither_skeleton"}, {"iceandfire:dread_thrall", "cataclysm:elite_draugr", "minecraft:wither_skeleton"}};
    private static final String[][] HORRORS = {{"cataclysm:aptrgangr", "minecraft:ravager"}, {"cataclysm:royal_draugr", "iceandfire:dread_knight", "minecraft:ravager"}, {"cataclysm:ignited_revenant", "minecraft:ravager"}};

    /** Self-test: everything it may call. */
    public static java.util.Set<String> calls() {
        java.util.Set<String> out = new java.util.TreeSet<>();
        for (String[][] all : new String[][][]{THRALLS, HORRORS}) for (String[] some : all) out.addAll(List.of(some));
        return out;
    }

    private static final Map<Guard, long[]> CALLED = new WeakHashMap<>();
    public static int called;

    /** A creature of the dead at its side for a while: two lesser ones at a time; and, for the very best, a great one against many. */
    public static boolean conjure(ServerLevel level, Guard g, UUID owner, boolean now_) {
        int rank = Veterancy.rank(g);
        if (rank < CALLS || !RallyConfig.on(RallyConfig.POWERS)) return false;
        long now = level.getGameTime();
        long[] next = CALLED.computeIfAbsent(g, x -> new long[2]);
        List<LivingEntity> foes = Sides.foes(level, owner, g.position(), 28.0D);
        if (foes.isEmpty()) return false;
        boolean great = rank >= 5 && now >= next[1] && (foes.size() >= 5 || foes.stream().mapToDouble(LivingEntity::getHealth).sum() >= 150.0D);
        if (!great && now < next[0] && !(now_ && now >= next[0] - 300L)) return false;
        String[][] from = great ? HORRORS : THRALLS;
        for (int i = 0; i < 6; i++) {
            double a = level.random.nextDouble() * Math.PI * 2.0D, r = (great ? 4.0D : 2.5D) + i * 0.5D;
            BlockPos at = Kit.ground(level, g.getX() + Math.cos(a) * r, g.getZ() + Math.sin(a) * r);
            if (at == null || Math.abs(at.getY() - g.getY()) > 4.0D) continue;
            net.minecraft.world.entity.Mob m = net.hfstack.rallyguard.faction.WarBeasts.call(level, from[level.random.nextInt(from.length)], great, at, owner, great ? 1200 : 800);
            if (m == null) continue;
            net.hfstack.rallyguard.faction.WarBeasts.adopt(m, owner, g.getUUID(), great ? 1200 : 800);
            next[great ? 1 : 0] = now + (great ? 3600L : 480L);
            m.setTarget(foes.stream().min(Comparator.comparingDouble(m::distanceToSqr)).orElse(null));
            level.sendParticles(ParticleTypes.SCULK_SOUL, m.getX(), m.getY(0.5D), m.getZ(), 30, 0.6D, 0.8D, 0.6D, 0.03D);
            g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            Techniques.sign(level, g, Component.translatable(great ? "message.rallyguard.necro.horror" : "message.rallyguard.necro.thrall"));
            called++;
            return true;
        }
        return false;
    }

    @Nullable
    public static Guard raise(ServerLevel level, LivingEntity by, UUID owner, int max) {
        if (!RallyConfig.on(RallyConfig.POWERS)) return null;
        List<Corpse> all = DEAD.getOrDefault(level, List.of());
        long now = level.getGameTime();
        Corpse c = all.stream().filter(x -> now - x.when <= FRESH && x.at.distanceTo(by.position()) <= REACH).min(Comparator.comparingDouble(x -> x.at.distanceToSqr(by.position()))).orElse(null);
        if (c == null) return null;
        long mine = level.getEntitiesOfClass(Guard.class, by.getBoundingBox().inflate(48.0D), g -> g.isAlive() && risen(g) && g.getPersistentData().hasUUID(MASTER) && g.getPersistentData().getUUID(MASTER).equals(by.getUUID())).size(); // each master their own
        if (mine >= max) return null;
        Guard g = GuardEntityType.GUARD.get().spawn(level, BlockPos.containing(c.at.x, c.at.y + 0.2D, c.at.z), MobSpawnType.COMMAND);
        if (g == null) return null;
        all.remove(c);
        g.getPersistentData().putLong(RISEN, now + LASTS);
        g.setOwnerId(owner);
        g.setCustomName((c.name.isEmpty() ? Component.translatable("message.rallyguard.necro.risen") : Component.translatable("message.rallyguard.necro.risen_name", c.name)).withStyle(ChatFormatting.DARK_AQUA));
        var health = g.getAttribute(Attributes.MAX_HEALTH);
        int skill = by instanceof Guard n ? Veterancy.rank(n) : 1; // the better the master, the sturdier the dead
        if (health != null) health.setBaseValue(12.0D + skill * 3.0D);
        g.setHealth(g.getMaxHealth());
        StanceRegistry.get(level).setStance(g.getUUID(), Stance.AGGRESSIVE);
        GuardModes.postHere(g);
        Kit.later(level.getServer(), 12, () -> dress(g, c.hand, skill));
        LivingEntity foe = Sides.foes(level, owner, g.position(), 24.0D).stream().min(Comparator.comparingDouble(g::distanceToSqr)).orElse(null);
        if (foe != null) CommandTargeting.issue(g, foe);
        level.sendParticles(ParticleTypes.SOUL, c.at.x, c.at.y + 0.6D, c.at.z, 26, 0.4D, 0.7D, 0.4D, 0.03D);
        level.sendParticles(ParticleTypes.SCULK_SOUL, by.getX(), by.getY(0.7D), by.getZ(), 8, 0.3D, 0.3D, 0.3D, 0.02D);
        Relics.sound(level, c.at, SoundEvents.WITHER_SKELETON_AMBIENT, 0.7F);
        g.getPersistentData().putUUID(MASTER, by.getUUID());
        if (by instanceof Guard n) net.hfstack.rallyguard.veterancy.VeterancyEvents.award(level, n, 6.0D, net.hfstack.rallyguard.contract.VeterancyRegistry.Path.HISTORY);
        return g;
    }

    private static void dress(Guard g, ItemStack hand, int skill) {
        if (!g.isAlive() || g.isRemoved()) return;
        g.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.SKELETON_SKULL));
        for (var s : new Object[][]{{EquipmentSlot.CHEST, Items.LEATHER_CHESTPLATE}, {EquipmentSlot.LEGS, Items.LEATHER_LEGGINGS}, {EquipmentSlot.FEET, Items.LEATHER_BOOTS}}) {
            ItemStack rag = new ItemStack((Item) s[1]);
            rag.set(DataComponents.DYED_COLOR, new DyedItemColor(0x2B3438, false));
            g.setItemSlot((EquipmentSlot) s[0], rag);
        }
        g.setItemSlot(EquipmentSlot.MAINHAND, hand.isEmpty() ? new ItemStack(skill >= 4 ? Items.IRON_SWORD : Items.STONE_SWORD) : hand);
        if (skill >= 3) g.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.CHAINMAIL_CHESTPLATE));
        g.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 20 != 13 || !RallyConfig.on(RallyConfig.POWERS)) return;
        long now = level.getGameTime();
        for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) {
            if (!g.isAlive()) continue;
            if (risen(g)) {
                if (g.getPersistentData().getLong(RISEN) <= now) crumble(level, g);
                else level.sendParticles(ParticleTypes.SOUL, g.getX(), g.getY(0.4D), g.getZ(), 1, 0.2D, 0.3D, 0.2D, 0.01D);
                continue;
            }
            UUID owner = GuardOwnership.getOwner(g);
            if (!is(g) || owner == null || now < NEXT.getOrDefault(g, 0L)) continue;
            if (g.getTarget() == null && Sides.foes(level, owner, g.position(), 20.0D).isEmpty()) continue; // not for show
            conjure(level, g, owner, false);
            boolean done = raise(level, g, owner, most(Veterancy.rank(g))) != null;
            if (done) g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            NEXT.put(g, now + (done ? 140 - 20 * Math.min(4, Veterancy.rank(g)) : 20));
        }
    }

    private static void crumble(ServerLevel level, Guard g) {
        level.sendParticles(ParticleTypes.WHITE_ASH, g.getX(), g.getY(0.5D), g.getZ(), 40, 0.3D, 0.7D, 0.3D, 0.0D);
        Relics.sound(level, g.position(), SoundEvents.SKELETON_DEATH, 0.6F);
        GuardRosterCleanupHandler.forget(level, g.getUUID());
        g.discard();
    }

    @SubscribeEvent
    public void onDrops(LivingDropsEvent event) {
        if (risen(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.loadedFromDisk() && event.getEntity() instanceof Guard g && risen(g)) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        DEAD.clear();
        NEXT.clear();
    }

    // ==== The rite ====

    public record Lost(String name, int rank, long day) {
    }

    /** Self-test: the last one this owner lost, or null. */
    @Nullable
    public static Lost last(ServerLevel level, UUID owner) {
        List<Lost> mine = Fallen.get(level).all.getOrDefault(owner, List.of());
        return mine.isEmpty() ? null : mine.getFirst();
    }

    static int price(Lost l) {
        return 7 + 7 * l.rank;
    }

    /** Every player's dead, the last ones first. */
    static final class Fallen extends SavedData {
        final Map<UUID, List<Lost>> all = new HashMap<>();

        static Fallen get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Fallen::new, Fallen::load, null), "rallyguard_fallen");
        }

        void add(UUID owner, Lost l) {
            List<Lost> mine = all.computeIfAbsent(owner, k -> new ArrayList<>());
            mine.addFirst(l);
            while (mine.size() > REMEMBERED) mine.removeLast();
            setDirty();
        }

        static Fallen load(CompoundTag tag, HolderLookup.Provider registries) {
            Fallen f = new Fallen();
            for (Tag x : tag.getList("Owners", Tag.TAG_COMPOUND)) {
                CompoundTag t = (CompoundTag) x;
                List<Lost> mine = new ArrayList<>();
                for (Tag y : t.getList("Dead", Tag.TAG_COMPOUND)) mine.add(new Lost(((CompoundTag) y).getString("Name"), ((CompoundTag) y).getInt("Rank"), ((CompoundTag) y).getLong("Day")));
                f.all.put(t.getUUID("Owner"), mine);
            }
            return f;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag owners = new ListTag();
            all.forEach((id, mine) -> {
                CompoundTag t = new CompoundTag();
                t.putUUID("Owner", id);
                ListTag dead = new ListTag();
                for (Lost l : mine) {
                    CompoundTag y = new CompoundTag();
                    y.putString("Name", l.name);
                    y.putInt("Rank", l.rank);
                    y.putLong("Day", l.day);
                    dead.add(y);
                }
                t.put("Dead", dead);
                owners.add(t);
            });
            tag.put("Owners", owners);
            return tag;
        }
    }

    static MutableComponent text(String key, Object... args) {
        return Component.translatable("message.rallyguard.necro." + key, args);
    }

    @SubscribeEvent
    public void onRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("nigromante").then(Commands.literal("caidos").executes(Necromancer::list))
                .then(Commands.literal("revivir").then(Commands.argument("numero", IntegerArgumentType.integer(1, REMEMBERED)).executes(Necromancer::revive))));
    }

    /** For the campaign panel. */
    public static List<String[]> lines(ServerPlayer p) {
        List<String[]> out = new ArrayList<>();
        List<Lost> mine = Fallen.get(p.serverLevel()).all.getOrDefault(p.getUUID(), List.of());
        for (int i = 0; i < Math.min(5, mine.size()); i++) out.add(new String[]{mine.get(i).name, String.valueOf(mine.get(i).rank), String.valueOf(price(mine.get(i))), String.valueOf(i + 1)});
        return out;
    }

    private static int list(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        List<Lost> mine = Fallen.get(p.serverLevel()).all.getOrDefault(p.getUUID(), List.of());
        p.sendSystemMessage(text(mine.isEmpty() ? "none" : "head").withStyle(mine.isEmpty() ? ChatFormatting.GRAY : ChatFormatting.DARK_AQUA));
        for (int i = 0; i < mine.size(); i++) p.sendSystemMessage(text("line", mine.get(i).name, Veterancy.rankComponent(mine.get(i).rank), mine.get(i).day + 1).append(" ")
                .append(Kit.button(text("b.revive", price(mine.get(i))), "/nigromante revivir " + (i + 1), false)));
        return mine.size();
    }

    private static int no(ServerPlayer p, String key, Object... args) {
        p.sendSystemMessage(text(key, args).withStyle(ChatFormatting.GRAY));
        return 0;
    }

    private static int revive(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        ServerLevel level = p.serverLevel();
        if (!RallyConfig.on(RallyConfig.POWERS)) return no(p, "off");
        Fallen book = Fallen.get(level);
        List<Lost> mine = book.all.getOrDefault(p.getUUID(), List.of());
        int n = IntegerArgumentType.getInteger(c, "numero") - 1;
        if (n >= mine.size()) return no(p, "none");
        boolean staff = p.isHolding(ModItems.BONE_STAFF.get()) || !level.getEntitiesOfClass(Guard.class, p.getBoundingBox().inflate(10.0D), g -> g.isAlive() && is(g) && GuardOwnership.isOwnedBy(g, p.getUUID())).isEmpty();
        if (!staff) return no(p, "no_staff");
        BlockPos fire = null;
        for (BlockPos q : BlockPos.betweenClosed(p.blockPosition().offset(-8, -3, -8), p.blockPosition().offset(8, 3, 8))) {
            if (level.getBlockState(q).is(Blocks.SOUL_CAMPFIRE) || level.getBlockState(q).is(Blocks.SOUL_FIRE)) fire = q.immutable();
        }
        if (fire == null) return no(p, "no_fire");
        if (Kit.full(p, 1)) return no(p, "full");
        Lost l = mine.get(n);
        if (!p.hasInfiniteMaterials() && !Kit.pay(p, price(l))) return no(p, "poor", price(l), Kit.tribute(p));
        mine.remove(n);
        book.setDirty();
        p.sendSystemMessage(text("rite", l.name).withStyle(ChatFormatting.DARK_AQUA));
        BlockPos at = fire;
        Relics.sound(level, Vec3.atCenterOf(at), SoundEvents.SOUL_ESCAPE.value(), 0.5F);
        for (int i = 0; i < 8; i++) {
            int k = i;
            Kit.later(level.getServer(), 1 + i * 10, () -> {
                for (int a = 0; a < 12; a++) {
                    double w = Math.PI * 2.0D * a / 12 + k * 0.3D, r = 3.2D - k * 0.35D;
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.getX() + 0.5D + Math.cos(w) * r, at.getY() + 0.3D + k * 0.25D, at.getZ() + 0.5D + Math.sin(w) * r, 1, 0.0D, 0.05D, 0.0D, 0.0D);
                }
            });
        }
        Kit.later(level.getServer(), 85, () -> back(level, at, p.getUUID(), l));
        return 1;
    }

    public static Guard back(ServerLevel level, BlockPos fire, UUID owner, Lost l) {
        BlockPos at = fire.above();
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.Plane.HORIZONTAL) if (level.getBlockState(fire.relative(d)).getCollisionShape(level, fire.relative(d)).isEmpty()) at = fire.relative(d);
        Guard g = Markets.recruit(level, at, owner, l.name, Math.max(0, l.rank - 1), "");
        if (g == null) {
            Fallen.get(level).add(owner, l);
            return null;
        }
        level.sendParticles(ParticleTypes.SOUL, g.getX(), g.getY(0.5D), g.getZ(), 60, 0.5D, 1.0D, 0.5D, 0.05D);
        Relics.sound(level, g.position(), SoundEvents.TOTEM_USE, 0.7F);
        Kit.tell(level.getServer(), owner, text("back", l.name).withStyle(ChatFormatting.GOLD));
        for (Guard n : level.getEntitiesOfClass(Guard.class, g.getBoundingBox().inflate(12.0D), x -> x != g && is(x) && GuardOwnership.isOwnedBy(x, owner))) {
            net.hfstack.rallyguard.veterancy.VeterancyEvents.award(level, n, 40.0D, net.hfstack.rallyguard.contract.VeterancyRegistry.Path.HISTORY); // the rite is what a necromancer is for
        }
        Chronicle.add(level, "revived", l.name, Chronicle.playerName(level.getServer(), owner));
        return g;
    }
}
