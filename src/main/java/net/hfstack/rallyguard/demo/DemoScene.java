package net.hfstack.rallyguard.demo;

import net.hfstack.rallyguard.block.ModBlocks;
import net.hfstack.rallyguard.combat.GuardPack;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.ForceRegistry;
import net.hfstack.rallyguard.contract.GuardRoster;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.contract.SquadRegistry;
import net.hfstack.rallyguard.force.Plans;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.item.ScrollOfRallyingItem;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.order.GuardPosts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * F669: the demo's scene. Finds clear ground near the player (within {@link #SEARCH} blocks, every column of the
 * {@link #HALF}-block footprint within 1 block of the centre's height, no water or lava) and puts there: two named
 * squads of 6 ("Lanceros": iron sword + shield; "Arqueros": bow + 64 arrows in the pack), created like the simulation's
 * guards (no {@code finalizeSpawn}, so Guard Villagers never re-rolls their kit) and owned by the player; a refuge
 * house with an open door and the squads' HQ banner inside; a crafting table with the Scroll of Rallying in an item
 * frame; and an empty chest (step 1's slot, filled by a later ficha). Blocks go only into air or replaceable
 * plants; each one is recorded with the block it replaced, each entity by id, in {@link DemoState}. {@link #cleanup}
 * restores exactly those and removes exactly those - never anything else.
 */
public final class DemoScene {
    public static final int SEARCH = 32;
    public static final int HALF = 10;
    /** Restoring: tell clients, but no neighbour shape updates (a door's other half must not drop as an item). */
    private static final int RESTORE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private DemoScene() {
    }

    /** Builds the scene for {@code player}; returns an error to show, or null when built. */
    @Nullable
    public static Component build(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        DemoState state = DemoState.get(level);
        if (state.scene(player.getUUID()) != null) return Component.translatable("gui.rallyguard.demo.already");
        BlockPos centre = findSite(level, player.blockPosition());
        if (centre == null) return Component.translatable("gui.rallyguard.demo.no_site", SEARCH);
        DemoState.Scene s = new DemoState.Scene(player.getUUID(), centre);
        int cx = centre.getX(), y0 = centre.getY(), cz = centre.getZ();

        // The refuge: 7x7 outside, 5x5 inside, 3 high, roofed; an open door in the south wall (towards the field).
        BlockState wall = Blocks.OAK_PLANKS.defaultBlockState(), roof = Blocks.SPRUCE_PLANKS.defaultBlockState();
        int hz = cz - 6;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                boolean edge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
                boolean doorway = dx == 0 && dz == 3;
                if (edge && !doorway) {
                    for (int k = 0; k < 3; k++) place(level, s, new BlockPos(cx + dx, y0 + k, hz + dz), wall);
                }
                place(level, s, new BlockPos(cx + dx, y0 + 3, hz + dz), roof);
            }
        }
        BlockPos door = new BlockPos(cx, y0, hz + 3);
        BlockState d = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH).setValue(DoorBlock.OPEN, true);
        place(level, s, door, d.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        place(level, s, door.above(), d.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        place(level, s, door.above(2), wall); // the lintel
        s.refugeMin = new BlockPos(cx - 2, y0, hz - 2);
        s.refugeMax = new BlockPos(cx + 2, y0 + 2, hz + 2);
        // F673: on the refuge's floor. surface() here (after the roof) put the banner ON the roof, so the retreat's
        // flood fill (GuardPosts.reachableSpots from the HQ block) handed out roof spots and almost nobody got in.
        BlockPos banner = new BlockPos(cx, y0, hz - 1);
        place(level, s, banner, Blocks.WHITE_BANNER.defaultBlockState());

        // The table with the scroll, and the (still empty) chest of step 1.
        BlockPos table = new BlockPos(cx - 3, surface(level, cx - 3, cz + 6), cz + 6);
        if (place(level, s, table, Blocks.CRAFTING_TABLE.defaultBlockState())) {
            ItemFrame frame = new ItemFrame(level, table.above(), Direction.UP);
            frame.setItem(new ItemStack(ModItems.SCROLL_OF_RALLYING.get()), false);
            if (level.addFreshEntity(frame)) s.others.add(frame.getUUID());
        }
        BlockPos chest = new BlockPos(cx + 3, surface(level, cx + 3, cz + 6), cz + 6);
        if (place(level, s, chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH))) s.chest = chest;

        // The HQ and the two squads.
        HqRegistry.Hq hq = HqRegistry.get(level).create(player.getUUID(), "Refugio (demo)",
                level.dimension().location().toString(), banner);
        s.hqId = hq.id;
        SquadRegistry squads = SquadRegistry.get(level);
        s.lancersName = freeName(squads, player.getUUID(), "Lanceros");
        s.archersName = freeName(squads, player.getUUID(), "Arqueros");
        s.lancersNew = true;
        s.archersNew = true;
        state.put(s);
        spawnSquads(level, s);
        squads.setHqId(player.getUUID(), s.lancersName, hq.id);
        squads.setHqId(player.getUUID(), s.archersName, hq.id);
        state.setDirty();
        return null;
    }

    /** Six lancers and six archers in two blocks of 2 x 3 in the middle of the field, facing north (the refuge). */
    public static void spawnSquads(ServerLevel level, DemoState.Scene s) {
        int cx = s.centre.getX(), y0 = s.centre.getY(), cz = s.centre.getZ();
        for (int i = 0; i < 6; i++) {
            int x = cx - 6 + (i % 3) * 2, z = cz + 1 + (i / 3) * 2;
            Guard g = spawnGuard(level, s.owner, new Vec3(x + 0.5D, y0, z + 0.5D), false, s.lancersName);
            if (g != null) {
                s.guards.add(g.getUUID());
                s.lancers.add(g.getUUID());
            }
            x = cx + 2 + (i % 3) * 2;
            g = spawnGuard(level, s.owner, new Vec3(x + 0.5D, y0, z + 0.5D), true, s.archersName);
            if (g != null) {
                s.guards.add(g.getUUID());
                s.archers.add(g.getUUID());
            }
        }
        DemoState.get(level).setDirty();
    }

    @Nullable
    static Guard spawnGuard(ServerLevel level, UUID owner, Vec3 at, boolean archer, @Nullable String squad) {
        BlockPos pos = GuardPosts.standableNear(level, at);
        if (GuardPosts.isWet(level, pos)) return null;
        Guard g = GuardEntityType.GUARD.get().create(level);
        if (g == null) return null;
        g.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 180.0F, 0.0F);
        g.setYHeadRot(180.0F);
        g.getPersistentData().putBoolean("scguns:GunnerChecked", true); // Scorched Guns keeps its hands off the kit
        if (!level.addFreshEntity(g)) return null;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            g.setItemSlot(slot, ItemStack.EMPTY);
            g.setDropChance(slot, 0.0F);
        }
        g.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(archer ? Items.BOW : Items.IRON_SWORD));
        if (!archer) g.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        g.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        g.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        g.setOwnerId(owner);
        g.setPersistenceRequired();
        GuardModes.postHere(g);
        if (squad != null) SquadRegistry.get(level).assign(g.getUUID(), owner, squad);
        if (archer) GuardPack.of(level, g.getUUID()).setItem(0, new ItemStack(Items.ARROW, 64));
        return g;
    }

    /** Step 5's enemy: three pillagers with crossbows 14 blocks south of the field, set on the nearest demo guard. */
    public static void armEnemy(ServerLevel level, DemoState.Scene s) {
        int cx = s.centre.getX(), cz = s.centre.getZ();
        List<Guard> ours = aliveGuards(level, s);
        for (int i = -1; i <= 1; i++) {
            BlockPos pos = GuardPosts.standableNear(level, new Vec3(cx + i * 2 + 0.5D, s.centre.getY(), cz + 14 + 0.5D));
            if (GuardPosts.isWet(level, pos)) continue;
            Pillager p = EntityType.PILLAGER.create(level);
            if (p == null) continue;
            p.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 180.0F, 0.0F);
            p.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW));
            for (EquipmentSlot slot : EquipmentSlot.values()) p.setDropChance(slot, 0.0F);
            p.setPersistenceRequired();
            if (!level.addFreshEntity(p)) continue;
            s.enemies.add(p.getUUID());
            Guard nearest = null;
            for (Guard g : ours) if (nearest == null || g.distanceToSqr(p) < nearest.distanceToSqr(p)) nearest = g;
            if (nearest != null) p.setTarget(nearest);
        }
        DemoState.get(level).setDirty();
    }

    /** Removes the step's enemy (whatever of it is still alive), and first the arrows and bolts it shot (F672). */
    public static void disarmEnemy(ServerLevel level, DemoState.Scene s) {
        AABB box = new AABB(s.centre).inflate(HALF + 40, 24, HALF + 40);
        for (Projectile p : level.getEntitiesOfClass(Projectile.class, box)) {
            Entity owner = p.getOwner();
            if (owner != null && s.enemies.contains(owner.getUUID())) p.discard();
        }
        for (UUID id : s.enemies) {
            Entity e = level.getEntity(id);
            if (e != null) e.discard();
        }
        s.enemies.clear();
        DemoState.get(level).setDirty();
    }

    public static List<Guard> aliveGuards(ServerLevel level, DemoState.Scene s) {
        List<Guard> out = new ArrayList<>();
        for (UUID id : s.guards) if (level.getEntity(id) instanceof Guard g && g.isAlive()) out.add(g);
        return out;
    }

    public static int livingCount(ServerLevel level, Iterable<UUID> ids) {
        int n = 0;
        for (UUID id : ids) if (level.getEntity(id) instanceof net.minecraft.world.entity.LivingEntity e && e.isAlive()) n++;
        return n;
    }

    public static List<Guard> alive(ServerLevel level, Iterable<UUID> ids) {
        List<Guard> out = new ArrayList<>();
        for (UUID id : ids) if (level.getEntity(id) instanceof Guard g && g.isAlive()) out.add(g);
        return out;
    }

    // ==== F671: step 1 (the chest), step 4 (the table and its raid), step 6 (the shooting range) ====

    /** Step 1's chest: mine x8, sandbag x16, spear x2, retreat horn x1, tribute x1, consecration altar x1 (F681), in
     *  this order. */
    public static final int[] CHEST_COUNTS = {8, 16, 2, 1, 1, 1};

    public static Item chestItem(int i) {
        return switch (i) {
            case 0 -> ModItems.MINE.get();
            case 1 -> ModItems.SANDBAG.get();
            case 2 -> ModItems.SPEAR.get();
            case 3 -> ModItems.RETREAT_HORN.get();
            case 4 -> ModItems.TRIBUTE.get(); // F681
            default -> ModItems.CONSECRATION_ALTAR.get();
        };
    }

    /** Its {@code [items]} switch: an item that is off stays out of the chest (and the guide says so). */
    public static boolean chestOn(int i) {
        return RallyConfig.on(switch (i) {
            case 0 -> RallyConfig.ITEM_MINE;
            case 1 -> RallyConfig.ITEM_SANDBAG;
            case 2 -> RallyConfig.ITEM_SPEAR;
            case 3 -> RallyConfig.ITEM_RETREAT_HORN;
            case 4 -> RallyConfig.ITEM_TRIBUTE;
            default -> RallyConfig.ITEM_CONSECRATION_ALTAR;
        });
    }

    /** F681: step 6b (the Tribute on the altar) exists only with both keys on - the altar refuses otherwise. */
    public static boolean altarOn() {
        return RallyConfig.on(RallyConfig.ITEM_CONSECRATION_ALTAR) && RallyConfig.on(RallyConfig.ITEM_TRIBUTE);
    }

    /**
     * F681: step 6's altar, 2 blocks east and 1 north of the plain archer (nearer to it than to anyone: the elite stands
     * 12 blocks west). Placed once per scene and recorded like every demo block, so limpiar takes it away.
     */
    public static void placeAltar(ServerLevel level, DemoState.Scene s) {
        if (!altarOn() || (s.altar != null && level.getBlockState(s.altar).is(ModBlocks.CONSECRATION_ALTAR.get()))) return;
        int x = s.centre.getX() + RANGE_COLUMN + 2, z = s.centre.getZ() + 8;
        BlockPos at = new BlockPos(x, surface(level, x, z), z);
        if (place(level, s, at, ModBlocks.CONSECRATION_ALTAR.get().defaultBlockState())) s.altar = at;
        DemoState.get(level).setDirty();
    }

    /** F681: the altar stands and the plain archer is alive with a weapon in hand (step 6b can be done). */
    public static boolean altarReady(ServerLevel level, DemoState.Scene s) {
        return s.altar != null && level.getBlockState(s.altar).is(ModBlocks.CONSECRATION_ALTAR.get())
                && s.plain != null && level.getEntity(s.plain) instanceof Guard g && g.isAlive() && !g.getMainHandItem().isEmpty();
    }

    /**
     * F681: at 6b's start the plain archer goes back to its spot beside the altar - while shooting it walks some blocks
     * towards its targets (first rehearsal: ~6 b), out of the altar's reach. Same POST the Ledger's orders give.
     */
    public static void plainToAltar(ServerLevel level, DemoState.Scene s) {
        if (s.altar == null || s.plain == null || !(level.getEntity(s.plain) instanceof Guard g) || !g.isAlive()) return;
        if (g.distanceToSqr(Vec3.atCenterOf(s.altar)) <= 2.5D * 2.5D) return;
        net.hfstack.rallyguard.order.CommandTargeting.disengage(g);
        GuardModes.postAndMove(g, new Vec3(s.altar.getX() - 2 + 0.5D, s.altar.getY(), s.altar.getZ() + 1 + 0.5D), 0.8D);
    }

    /** F681: blocks between the plain archer and the altar's centre (-1 without either). */
    public static double plainToAltarDistance(ServerLevel level, DemoState.Scene s) {
        if (s.altar == null || s.plain == null || !(level.getEntity(s.plain) instanceof Guard g)) return -1.0D;
        return Math.sqrt(g.distanceToSqr(Vec3.atCenterOf(s.altar)));
    }

    /** F681: the plain archer's weapon carries {@code rallyguard:consecrated}. */
    public static boolean plainConsecrated(ServerLevel level, DemoState.Scene s) {
        return s.plain != null && level.getEntity(s.plain) instanceof Guard g
                && net.hfstack.rallyguard.item.Consecration.marked(g.getMainHandItem());
    }

    /** Empties the chest and puts in it the demo items that are on; records how many of each in {@code chestStart}. */
    public static void fillChest(ServerLevel level, DemoState.Scene s) {
        java.util.Arrays.fill(s.chestStart, -1);
        if (s.chest == null || !(level.getBlockEntity(s.chest) instanceof Container c)) return;
        c.clearContent();
        int slot = 0;
        for (int i = 0; i < CHEST_COUNTS.length; i++) {
            if (!chestOn(i)) continue;
            c.setItem(slot++, new ItemStack(chestItem(i), CHEST_COUNTS[i]));
            s.chestStart[i] = CHEST_COUNTS[i];
        }
        c.setChanged();
    }

    /** How many of demo item {@code i} the chest holds now (0 if the chest is gone). */
    public static int inChest(ServerLevel level, DemoState.Scene s, int i) {
        if (s.chest == null || !(level.getBlockEntity(s.chest) instanceof Container c)) return 0;
        Item item = chestItem(i);
        int n = 0;
        for (int k = 0; k < c.getContainerSize(); k++) if (c.getItem(k).is(item)) n += c.getItem(k).getCount();
        return n;
    }

    /**
     * Step 4: the two squads become forces (the Battle Planner plans a force; a squad that already was one is left as
     * it is), and the scroll in the table's frame becomes a laid planner sheet, so clicking it opens the table.
     */
    public static void armTable(ServerLevel level, DemoState.Scene s) {
        ForceRegistry forces = ForceRegistry.get(level);
        if (forces.find(s.owner, s.lancersName) == null) {
            forces.create(s.owner, s.lancersName);
            s.lancersForceNew = true;
        }
        if (forces.find(s.owner, s.archersName) == null) {
            forces.create(s.owner, s.archersName);
            s.archersForceNew = true;
        }
        forces.changed();
        net.hfstack.rallyguard.force.Leadership.invalidate();
        for (UUID id : s.others) {
            if (level.getEntity(id) instanceof ItemFrame frame && frame.getItem().getItem() instanceof ScrollOfRallyingItem
                    && !ScrollOfRallyingItem.isPlannerFrame(frame)) {
                ItemStack sheet = frame.getItem().copyWithCount(1);
                CustomData.update(DataComponents.CUSTOM_DATA, sheet, tag -> tag.putBoolean(ScrollOfRallyingItem.NBT_PLANNER, true));
                frame.setItem(sheet, false);
            }
        }
        DemoState.get(level).setDirty();
    }

    /** Ends the plans the table started on the demo's forces (the next steps give their own orders). */
    public static void endPlans(ServerLevel level, DemoState.Scene s) {
        ForceRegistry forces = ForceRegistry.get(level);
        for (String name : new String[] {s.lancersName, s.archersName}) {
            ForceRegistry.Force f = forces.find(s.owner, name);
            if (f != null && Plans.active(f) != null) Plans.cancel(f);
        }
        // F674: the raid's AGGRESSIVE stance goes back to what each guard had before it.
        if (!s.stanceBefore.isEmpty()) {
            net.hfstack.rallyguard.contract.StanceRegistry stances = net.hfstack.rallyguard.contract.StanceRegistry.get(level);
            s.stanceBefore.forEach(stances::setStance);
            s.stanceBefore.clear();
        }
    }

    /** Step 4's raid: four pillagers and three vindicators from the south (the side away from the refuge). */
    public static void armRaid(ServerLevel level, DemoState.Scene s) {
        int cx = s.centre.getX(), cz = s.centre.getZ();
        List<Guard> ours = aliveGuards(level, s);
        for (int i = 0; i < 7; i++) {
            boolean vindicator = i % 2 == 1;
            BlockPos pos = GuardPosts.standableNear(level, new Vec3(cx - 6 + i * 2 + 0.5D, s.centre.getY(), cz + 18 + 0.5D));
            if (GuardPosts.isWet(level, pos)) continue;
            net.minecraft.world.entity.monster.Monster m = vindicator ? EntityType.VINDICATOR.create(level) : EntityType.PILLAGER.create(level);
            if (m == null) continue;
            m.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 180.0F, 0.0F);
            m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(vindicator ? Items.IRON_AXE : Items.CROSSBOW));
            for (EquipmentSlot slot : EquipmentSlot.values()) m.setDropChance(slot, 0.0F);
            m.setPersistenceRequired();
            if (!level.addFreshEntity(m)) continue;
            s.enemies.add(m.getUUID());
            Guard nearest = null;
            for (Guard g : ours) if (nearest == null || g.distanceToSqr(m) < nearest.distanceToSqr(m)) nearest = g;
            if (nearest != null) m.setTarget(nearest);
        }
        // F674: with the default DEFENSIVE stance a guard only answers whoever hits it, so the last raider - shooting at
        // a guard whose morale broke (PASSIVE, falling back) - was never taken by the guards beside it (ensayo seed 3:
        // a pillager 5 b from a posted lancer for 80 s, every guard "sin blanco"). The raid is the line's fight: while it
        // lasts the demo squads stand AGGRESSIVE (they take any monster within their post leash); endPlans puts it back.
        net.hfstack.rallyguard.contract.StanceRegistry stances = net.hfstack.rallyguard.contract.StanceRegistry.get(level);
        for (Guard g : ours) {
            s.stanceBefore.putIfAbsent(g.getUUID(), stances.stanceOf(g.getUUID()));
            stances.setStance(g.getUUID(), net.hfstack.rallyguard.contract.Stance.AGGRESSIVE);
        }
        s.raidIn = true;
        s.raidSize = s.enemies.size();
        DemoState.get(level).setDirty();
    }

    /** Step 4: a raider that lost its target (it died, or got out of reach) is set on the nearest demo guard again. */
    public static void keepRaidOn(ServerLevel level, DemoState.Scene s, List<Guard> ours) {
        if (ours.isEmpty()) return;
        for (UUID id : s.enemies) {
            if (!(level.getEntity(id) instanceof net.minecraft.world.entity.Mob m) || !m.isAlive()) continue;
            if (m.getTarget() != null && m.getTarget().isAlive()) continue;
            Guard nearest = null;
            for (Guard g : ours) if (nearest == null || g.distanceToSqr(m) < nearest.distanceToSqr(m)) nearest = g;
            m.setTarget(nearest);
        }
    }

    /** Living enemies of the step: type, place (x, z from the centre) and whether they have a target - for the notes. */
    public static String enemiesLeft(ServerLevel level, DemoState.Scene s) {
        StringBuilder b = new StringBuilder();
        for (UUID id : s.enemies) {
            if (!(level.getEntity(id) instanceof net.minecraft.world.entity.Mob m) || !m.isAlive()) continue;
            b.append(b.length() == 0 ? "" : ", ").append(m.getType().toShortString())
                    .append(String.format(java.util.Locale.ROOT, " (%.0f, %.0f, y%+.0f)", m.getX() - s.centre.getX() - 0.5D,
                            m.getZ() - s.centre.getZ() - 0.5D, m.getY() - s.centre.getY()))
                    .append(m.getTarget() == null ? " sin blanco" : " con blanco");
        }
        return b.toString();
    }

    /**
     * F674: step 4's trace for the rehearsal's notes - each living raider (type, place, health), its target (what, how
     * far), and the nearest demo guard (how far, its own target, how far it stands from its post).
     */
    public static String raidTrace(ServerLevel level, DemoState.Scene s) {
        StringBuilder b = new StringBuilder();
        List<Guard> ours = aliveGuards(level, s);
        double ox = s.centre.getX() + 0.5D, oz = s.centre.getZ() + 0.5D;
        for (UUID id : s.enemies) {
            if (!(level.getEntity(id) instanceof net.minecraft.world.entity.Mob m) || !m.isAlive()) continue;
            net.minecraft.world.entity.LivingEntity t = m.getTarget();
            Guard near = null;
            for (Guard g : ours) if (near == null || g.distanceToSqr(m) < near.distanceToSqr(m)) near = g;
            b.append(b.length() == 0 ? "" : " | ").append(m.getType().toShortString())
                    .append(String.format(java.util.Locale.ROOT, " (%.0f, %.0f, y%+.0f) %.0f hp", m.getX() - ox, m.getZ() - oz,
                            m.getY() - s.centre.getY(), m.getHealth()))
                    .append(t == null ? " sin blanco" : String.format(java.util.Locale.ROOT, " -> %s%s a %.0f b",
                            t.getType().toShortString(), t.isAlive() ? "" : " muerto", Math.sqrt(t.distanceToSqr(m))));
            if (near != null) {
                BlockPos post = near.getPatrolPos();
                net.minecraft.world.entity.LivingEntity nt = near.getTarget();
                b.append(String.format(java.util.Locale.ROOT, "; guardia más cerca a %.0f b", Math.sqrt(near.distanceToSqr(m))))
                        .append(nt == null ? " sin blanco" : nt == m ? " con este blanco" : " con otro blanco")
                        .append(post == null || !near.isPatrolling() ? " sin puesto"
                                : String.format(java.util.Locale.ROOT, ", puesto a %.0f b de él y a %.0f b del asaltante",
                                Math.sqrt(near.distanceToSqr(Vec3.atBottomCenterOf(post))),
                                Math.sqrt(m.distanceToSqr(Vec3.atBottomCenterOf(post)))));
                b.append("; ").append(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(near.getMainHandItem().getItem()).getPath())
                        .append(net.hfstack.rallyguard.combat.GuardPack.isOutOfAmmo(near) ? " sin munición" : "")
                        .append(net.hfstack.rallyguard.order.CommandTargeting.wouldAccept(near, m) ? "" : " no lo acepta")
                        .append(near.getSensing().hasLineOfSight(m) ? "" : " sin línea de vista")
                        .append(net.hfstack.rallyguard.tactics.Tactics.isRetreating(near) ? " replegándose" : "")
                        .append(net.hfstack.rallyguard.contract.DirectiveRegistry.get(level).directiveOf(near.getUUID()).holdFire() ? " alto el fuego" : "")
                        .append(" postura ").append(net.hfstack.rallyguard.morale.Morale.limitStance(near.getUUID(),
                                net.hfstack.rallyguard.command.InstructionRunner.effectiveStance(near.getUUID(),
                                        net.hfstack.rallyguard.contract.StanceRegistry.get(level).stanceOf(near.getUUID()))))
                        .append(m.getTarget() == near ? " (es su blanco)" : "")
                        .append(m instanceof Pillager pl && pl.isChargingCrossbow() ? "; ballesta cargando" : "")
                        .append(t != null && m.getSensing().hasLineOfSight(t) ? "" : "; el asaltante no ve su blanco");
            }
        }
        return b.toString();
    }

    /**
     * F675: step 5's trace for the rehearsal's notes, one entry per living demo guard after the horn - where it stands
     * (inside the refuge or not), its Guard Villagers mode and post, its target, its squad and the squad's HQ, the
     * force of that squad (and whether its brain still runs an operation or a plan), the unit's newest directive, and
     * whether the player's order still shields it from automatic ones.
     */
    public static String refugeTrace(ServerLevel level, DemoState.Scene s) {
        StringBuilder b = new StringBuilder();
        double ox = s.centre.getX() + 0.5D, oz = s.centre.getZ() + 0.5D;
        SquadRegistry squads = SquadRegistry.get(level);
        ForceRegistry forces = ForceRegistry.get(level);
        for (Guard g : aliveGuards(level, s)) {
            b.append(b.length() == 0 ? "" : " | ")
                    .append(String.format(java.util.Locale.ROOT, "(%.0f, %.0f)", g.getX() - ox, g.getZ() - oz))
                    .append(s.inRefuge(g.getX(), g.getY(), g.getZ()) ? " dentro" : " fuera")
                    .append(g.isFollowing() ? " SIGUE" : g.isPatrolling() ? " PUESTO" : " LIBRE");
            BlockPos post = g.getPatrolPos();
            if (post != null && g.isPatrolling()) {
                b.append(String.format(java.util.Locale.ROOT, " en (%d, %d)%s a %.0f b", post.getX() - s.centre.getX(),
                        post.getZ() - s.centre.getZ(), s.inRefuge(post.getX() + 0.5D, post.getY(), post.getZ() + 0.5D) ? " dentro" : " fuera",
                        Math.sqrt(g.distanceToSqr(Vec3.atBottomCenterOf(post)))));
            }
            net.minecraft.world.level.pathfinder.Path path = g.getNavigation().getPath();
            if (g.getNavigation().isDone() || path == null) b.append("; quieto");
            else b.append(String.format(java.util.Locale.ROOT, "; camino a (%d, %d)%s", path.getTarget().getX() - s.centre.getX(),
                    path.getTarget().getZ() - s.centre.getZ(), path.canReach() ? "" : " sin llegar"));
            StringBuilder goals = new StringBuilder();
            g.goalSelector.getAvailableGoals().forEach(w -> {
                if (w.isRunning()) goals.append(goals.length() == 0 ? "" : ",").append(w.getGoal().getClass().getSimpleName());
            });
            if (goals.length() > 0) b.append(" [").append(goals).append(']');
            net.minecraft.world.entity.LivingEntity t = g.getTarget();
            b.append(t == null ? "; sin blanco" : String.format(java.util.Locale.ROOT, "; blanco %s a %.0f b",
                    t.getType().toShortString(), Math.sqrt(g.distanceToSqr(t))));
            net.minecraft.world.entity.LivingEntity hurt = g.getLastHurtByMob();
            if (hurt != null && hurt.isAlive()) b.append(" (le pegó ").append(hurt.getType().toShortString()).append(')');
            SquadRegistry.Squad sq = squads.squadOf(g.getUUID()).orElse(null);
            if (sq == null) {
                b.append("; sin escuadra");
            } else {
                b.append("; ").append(sq.name).append(sq.hqId == null ? " sin cuartel" : sq.hqId.equals(s.hqId) ? "" : " otro cuartel");
                ForceRegistry.Force f = forces.find(s.owner, sq.name);
                if (f != null) {
                    net.hfstack.rallyguard.force.Operations.Type op = net.hfstack.rallyguard.force.Operations.current(f);
                    b.append(", fuerza").append(op == null ? "" : " op " + op).append(Plans.active(f) != null ? " con plan" : "");
                }
            }
            String key = net.hfstack.rallyguard.force.UnitOrders.unitKeyOf(level, g);
            net.hfstack.rallyguard.force.UnitOrders.UnitOrder o = key == null ? null : net.hfstack.rallyguard.force.UnitOrders.current(key);
            if (o != null) b.append("; directiva ").append(o.kind()).append(' ').append(o.source()).append(" '").append(o.why()).append("' hace ")
                    .append((level.getGameTime() - o.issuedTick()) / 20).append(" s");
            b.append(net.hfstack.rallyguard.force.UnitOrders.underPlayerOrder(g) ? "; orden del jugador" : "; sin orden del jugador")
                    .append(net.hfstack.rallyguard.tactics.Tactics.isRetreating(g) ? "; replegándose" : "")
                    .append(" postura ").append(net.hfstack.rallyguard.morale.Morale.limitStance(g.getUUID(),
                            net.hfstack.rallyguard.command.InstructionRunner.effectiveStance(g.getUUID(),
                                    net.hfstack.rallyguard.contract.StanceRegistry.get(level).stanceOf(g.getUUID()))));
        }
        b.append(" || enemigos: ").append(enemiesLeft(level, s));
        return b.toString();
    }

    /** F678: blocks between each step-6 archer and its three targets (all at the same distance, side by side). */
    public static final int rangeDistance = 55; // F678: local sweep 45/55/65 b x 3 seeds - 55 gave the most separation
    /** F678: arrows each step-6 archer looses before it stops; hits are counted only for these. */
    public static final int RANGE_SHOTS = 12;
    /** F678: blocks east/west of the field's middle for each step-6 archer; its targets stand 2 b apart in its column. */
    public static final int RANGE_COLUMN = 6;
    /** F678: the targets' health - enough that twelve hits never fell one, so both archers shoot the same 12 arrows. */
    private static final double RANGE_TARGET_HEALTH = 200.0D;

    /**
     * Step 6: an Elite Marksman (the rare trait granted as {@code /rally debug raretrait} does) and a plain archer, same
     * bow and arrows, 12 blocks apart at the field's south edge facing south; three husks (zombies that don't burn in the
     * sun) slowed to a stand in front of each, side by side at {@link #rangeDistance} blocks. F678: the trait is aim at
     * range, so the targets stand far and take 200 health (none falls: both loose the same {@link #RANGE_SHOTS}).
     */
    public static void armRange(ServerLevel level, DemoState.Scene s) {
        disarmRange(level, s);
        int cx = s.centre.getX(), y0 = s.centre.getY(), cz = s.centre.getZ() + 9;
        for (int k = 0; k < 2; k++) {
            int x = cx + (k == 0 ? -RANGE_COLUMN : RANGE_COLUMN);
            Guard g = spawnGuard(level, s.owner, new Vec3(x + 0.5D, y0, cz + 0.5D), true, null);
            if (g == null) continue;
            g.setYRot(0.0F);
            g.setYHeadRot(0.0F);
            g.setCustomName(Component.translatable(k == 0 ? "gui.rallyguard.demo.elite_name" : "gui.rallyguard.demo.plain_name"));
            g.setCustomNameVisible(true);
            s.guards.add(g.getUUID());
            if (k == 0) {
                s.elite = g.getUUID();
                net.hfstack.rallyguard.veterancy.Veterancy.grantRare(level, g, net.hfstack.rallyguard.veterancy.RareTrait.ELITE_MARKSMAN);
            } else {
                s.plain = g.getUUID();
            }
            for (int dx = -2; dx <= 2; dx += 2) {
                BlockPos pos = GuardPosts.standableNear(level, new Vec3(x + dx + 0.5D, y0, cz + rangeDistance + 0.5D));
                if (GuardPosts.isWet(level, pos)) continue;
                net.minecraft.world.entity.monster.Husk h = EntityType.HUSK.create(level);
                if (h == null) continue;
                h.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 180.0F, 0.0F);
                for (EquipmentSlot slot : EquipmentSlot.values()) h.setDropChance(slot, 0.0F);
                h.setPersistenceRequired();
                net.minecraft.world.entity.ai.attributes.AttributeInstance hp = h.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
                if (hp != null) hp.setBaseValue(RANGE_TARGET_HEALTH);
                h.setHealth(h.getMaxHealth());
                h.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,
                        net.minecraft.world.effect.MobEffectInstance.INFINITE_DURATION, 9, false, false));
                if (level.addFreshEntity(h)) s.enemies.add(h.getUUID());
            }
        }
        java.util.Arrays.fill(s.hits, 0);
        java.util.Arrays.fill(s.hitDistance, 0.0D);
        java.util.Arrays.fill(s.shots, 0);
        java.util.Arrays.fill(s.lastShotAt, Long.MIN_VALUE);
        placeAltar(level, s); // F681
        DemoState.get(level).setDirty();
    }

    /** Takes step 6's two archers away (their ids stay in {@code guards}, so limpiar checks them too). */
    public static void disarmRange(ServerLevel level, DemoState.Scene s) {
        for (UUID id : new UUID[] {s.elite, s.plain}) {
            if (id != null && level.getEntity(id) instanceof Guard g) {
                GuardPack.of(level, g.getUUID()).clearContent();
                GuardRoster.get(level).remove(g.getUUID());
                g.discard();
            }
        }
        s.elite = null;
        s.plain = null;
    }

    // ==== F672: step 7 (the band of the treeline) ====

    /** Blocks south of the centre: the treeline, and the elves just in front of it (34 b from the refuge's middle). */
    public static final int TREELINE_DZ = 31, ELF_DZ = 28, ELF_COUNT = 7;

    /**
     * Step 7: a strip of nine oaks along the south treeline (recorded like every demo block, so limpiar takes them
     * away; planted once per scene - a tree stops where something is already there), then seven skeletons with bows
     * in front of it: "Elf of the treeline", green leather (the helmet unbreakable, so the sun never burns them),
     * set on the nearest demo guard. Vanilla AI: they shoot, and walk in to about 15 blocks when out of reach.
     */
    public static void armElves(ServerLevel level, DemoState.Scene s) {
        int cx = s.centre.getX(), cz = s.centre.getZ();
        if (s.treesPlanted == 0) {
            for (int i = 0; i < 9; i++) {
                int x = cx - 12 + i * 3, z = cz + TREELINE_DZ + (i % 2) * 2;
                if (plantTree(level, s, x, z)) s.treesPlanted++;
            }
        }
        List<Guard> ours = aliveGuards(level, s);
        for (int i = 0; i < ELF_COUNT; i++) {
            BlockPos pos = GuardPosts.standableNear(level, new Vec3(cx - 6 + i * 2 + 0.5D, s.centre.getY(), cz + ELF_DZ + 0.5D));
            if (GuardPosts.isWet(level, pos)) continue;
            net.minecraft.world.entity.monster.Skeleton e = EntityType.SKELETON.create(level);
            if (e == null) continue;
            e.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 180.0F, 0.0F);
            e.setYHeadRot(180.0F);
            e.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
            ItemStack helmet = green(Items.LEATHER_HELMET);
            helmet.set(DataComponents.UNBREAKABLE, new net.minecraft.world.item.component.Unbreakable(false));
            e.setItemSlot(EquipmentSlot.HEAD, helmet);
            e.setItemSlot(EquipmentSlot.CHEST, green(Items.LEATHER_CHESTPLATE));
            e.setItemSlot(EquipmentSlot.LEGS, green(Items.LEATHER_LEGGINGS));
            e.setItemSlot(EquipmentSlot.FEET, green(Items.LEATHER_BOOTS));
            for (EquipmentSlot slot : EquipmentSlot.values()) e.setDropChance(slot, 0.0F);
            e.setCustomName(Component.translatable("gui.rallyguard.demo.elf_name"));
            e.setPersistenceRequired();
            if (!level.addFreshEntity(e)) continue;
            s.enemies.add(e.getUUID());
            Guard nearest = null;
            for (Guard g : ours) if (nearest == null || g.distanceToSqr(e) < nearest.distanceToSqr(e)) nearest = g;
            if (nearest != null) e.setTarget(nearest);
        }
        s.elfBand = s.enemies.size();
        DemoState.get(level).setDirty();
    }

    private static ItemStack green(Item item) {
        ItemStack st = new ItemStack(item);
        st.set(DataComponents.DYED_COLOR, new net.minecraft.world.item.component.DyedItemColor(0x3B6E2A, false));
        return st;
    }

    /** One small oak: four logs and a crown of persistent leaves (they never decay); false if the trunk can't stand. */
    private static boolean plantTree(ServerLevel level, DemoState.Scene s, int x, int z) {
        int y = surface(level, x, z);
        BlockPos base = new BlockPos(x, y, z);
        if (!level.getFluidState(base.below()).isEmpty() || !level.getBlockState(base.below()).isFaceSturdy(level, base.below(), Direction.UP)) {
            return false;
        }
        if (!place(level, s, base, Blocks.OAK_LOG.defaultBlockState())) return false;
        for (int k = 1; k < 4; k++) place(level, s, base.above(k), Blocks.OAK_LOG.defaultBlockState());
        BlockState leaves = Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true);
        for (int dy = 2; dy <= 5; dy++) {
            int r = dy <= 3 ? 2 : 1;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx == 0 && dz == 0 && dy <= 3) continue; // the trunk
                    if (r == 2 && Math.abs(dx) == 2 && Math.abs(dz) == 2) continue; // round the corners
                    if (dy == 5 && dx != 0 && dz != 0) continue; // a plus on top
                    place(level, s, new BlockPos(x + dx, y + dy, z + dz), leaves);
                }
            }
        }
        return true;
    }

    /** A demo block (mine or sandbag) the owner placed inside the scene: recorded so limpiar puts back what was there. */
    public static void recordPlaced(ServerLevel level, DemoState.Scene s, BlockPos pos, BlockState was, BlockState placed) {
        boolean mine = placed.is(ModBlocks.MINE.get()), sandbag = placed.is(ModBlocks.SANDBAG.get());
        if (!mine && !sandbag) return;
        int dx = pos.getX() - s.centre.getX(), dz = pos.getZ() - s.centre.getZ();
        if (Math.abs(dx) > HALF + 16 || Math.abs(dz) > HALF + 16 || Math.abs(pos.getY() - s.centre.getY()) > 16) return;
        if (!s.blocks.contains(pos)) {
            s.blocks.add(pos.immutable());
            s.previous.add(was);
        }
        if (mine) {
            s.minesPlaced++;
            s.mines.add(pos.immutable());
        } else {
            s.sandbagsPlaced++;
        }
        DemoState.get(level).setDirty();
    }

    /** Mines the owner placed that are no longer there (set off - or broken). */
    public static int minesGone(ServerLevel level, DemoState.Scene s) {
        int n = 0;
        for (BlockPos p : s.mines) if (!level.getBlockState(p).is(ModBlocks.MINE.get())) n++;
        return n;
    }

    // ==== Cleanup ====

    /** What {@link #cleanup} left behind: blocks not back to what they were, demo entities still in the level. */
    public record Cleanup(int blocks, List<String> wrongBlocks, List<String> leftEntities) {
        public boolean clean() {
            return wrongBlocks.isEmpty() && leftEntities.isEmpty();
        }
    }

    /** Removes the scene's entities, restores its blocks (newest first), deletes its HQ and squads. */
    public static void cleanup(ServerLevel level, DemoState.Scene s) {
        for (UUID id : s.allEntities()) {
            Entity e = level.getEntity(id);
            if (e == null) continue;
            if (e instanceof Guard g) {
                // Empty its pack and drop its records first, so the roster handler neither drops arrows on the ground
                // nor reports a "lost guard" for every demo guard put away.
                GuardPack.of(level, g.getUUID()).clearContent();
                SquadRegistry.get(level).unassign(g.getUUID());
                GuardRoster.get(level).remove(g.getUUID());
            }
            e.discard();
        }
        // Arrows and bolts the demo's own guards and pillagers shot.
        AABB box = new AABB(s.centre).inflate(HALF + 40, 24, HALF + 40); // F672: the treeline is 31-33 b south
        for (Projectile p : level.getEntitiesOfClass(Projectile.class, box)) {
            Entity owner = p.getOwner();
            if (owner != null && s.allEntities().contains(owner.getUUID())) p.discard();
        }
        if (s.chest != null && level.getBlockEntity(s.chest) instanceof Container c) c.clearContent(); // nothing spills
        for (int i = s.blocks.size() - 1; i >= 0; i--) {
            level.setBlock(s.blocks.get(i), s.previous.get(i), RESTORE_FLAGS);
        }
        endPlans(level, s); // F671: the table's plans, and the forces step 4 made
        ForceRegistry forces = ForceRegistry.get(level);
        if (s.lancersForceNew && forces.dissolve(s.owner, s.lancersName)) net.hfstack.rallyguard.force.ForceBrain.forget(s.owner, s.lancersName);
        if (s.archersForceNew && forces.dissolve(s.owner, s.archersName)) net.hfstack.rallyguard.force.ForceBrain.forget(s.owner, s.archersName);
        SquadRegistry squads = SquadRegistry.get(level);
        if (s.lancersNew) squads.disband(s.owner, s.lancersName);
        if (s.archersNew) squads.disband(s.owner, s.archersName);
        HqRegistry hqs = HqRegistry.get(level);
        HqRegistry.Hq hq = hqs.byId(s.hqId);
        if (hq != null) hqs.delete(hq);
    }

    /** Checks, after {@link #cleanup}, that every recorded block is back and no demo entity is left. */
    public static Cleanup verify(ServerLevel level, DemoState.Scene s) {
        List<String> wrong = new ArrayList<>();
        for (int i = 0; i < s.blocks.size(); i++) {
            BlockPos pos = s.blocks.get(i);
            BlockState now = level.getBlockState(pos), was = s.previous.get(i);
            if (now != was) wrong.add(pos.toShortString() + " " + now.getBlock() + " (was " + was.getBlock() + ")");
        }
        List<String> left = new ArrayList<>();
        for (UUID id : s.allEntities()) {
            Entity e = level.getEntity(id);
            if (e != null && !e.isRemoved()) left.add(e.getType().toShortString() + " " + id);
        }
        return new Cleanup(s.blocks.size(), wrong, left);
    }

    // ==== Helpers ====

    /** Places {@code state} at {@code pos} if it holds air or a replaceable plant (no fluid, no block entity). */
    private static boolean place(ServerLevel level, DemoState.Scene s, BlockPos pos, BlockState state) {
        BlockState was = level.getBlockState(pos);
        boolean free = was.isAir() || (was.canBeReplaced() && !(was.getBlock() instanceof DoublePlantBlock));
        if (!free || !was.getFluidState().isEmpty() || level.getBlockEntity(pos) != null) return false;
        s.blocks.add(pos.immutable());
        s.previous.add(was);
        level.setBlock(pos, state, Block.UPDATE_ALL);
        return true;
    }

    /** The first free block above the ground (leaves don't count as ground). */
    private static int surface(ServerLevel level, int x, int z) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    @Nullable
    private static BlockPos findSite(ServerLevel level, BlockPos around) {
        List<int[]> offsets = new ArrayList<>();
        for (int dx = -SEARCH; dx <= SEARCH; dx += 2) {
            for (int dz = -SEARCH; dz <= SEARCH; dz += 2) {
                if (dx * dx + dz * dz <= SEARCH * SEARCH) offsets.add(new int[] {dx, dz});
            }
        }
        offsets.sort(java.util.Comparator.comparingInt(o -> o[0] * o[0] + o[1] * o[1]));
        for (int[] o : offsets) {
            int cx = around.getX() + o[0], cz = around.getZ() + o[1];
            if (clear(level, cx, cz)) return new BlockPos(cx, surface(level, cx, cz), cz);
        }
        return null;
    }

    private static boolean clear(ServerLevel level, int cx, int cz) {
        if (!level.hasChunkAt(new BlockPos(cx, 0, cz))) return false;
        int h0 = surface(level, cx, cz);
        for (int x = cx - HALF; x <= cx + HALF; x++) {
            for (int z = cz - HALF; z <= cz + HALF; z++) {
                if (!level.hasChunkAt(new BlockPos(x, 0, z))) return false;
                int h = surface(level, x, z);
                if (Math.abs(h - h0) > 1) return false;
                BlockPos at = new BlockPos(x, h, z);
                if (!level.getFluidState(at).isEmpty() || !level.getFluidState(at.below()).isEmpty()) return false;
            }
        }
        return true;
    }

    private static String freeName(SquadRegistry squads, UUID owner, String base) {
        List<String> taken = new ArrayList<>();
        for (SquadRegistry.Squad sq : squads.squadsOwnedBy(owner)) taken.add(sq.name.toLowerCase(java.util.Locale.ROOT));
        String name = base;
        for (int n = 2; taken.contains(name.toLowerCase(java.util.Locale.ROOT)); n++) name = base + " " + n;
        return name;
    }
}
