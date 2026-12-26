package net.hfstack.rallyguard.demo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * F669: what {@code /rally demo} put in this level, per player - every block it placed (with the block that was there
 * before, in placing order), every entity it created, the HQ and squads it made, and how far the guide got. Its own
 * {@link SavedData} per level (not the overworld-wide registries), so {@code /rally demo limpiar} still restores
 * exactly that after a restart and never touches anything else.
 */
public final class DemoState extends SavedData {
    private static final String DATA_ID = "rallyguard_demo";
    public static final int STEPS = 7;

    /** Result of a step: not reached yet, completed, skipped with {@code siguiente}, or not built yet ("pending"). */
    public enum Result { NONE, DONE, SKIPPED, PENDING }

    public static final class Scene {
        public final UUID owner;
        public final BlockPos centre;
        public int step;
        public long stepStart;
        public final List<BlockPos> blocks = new ArrayList<>();
        public final List<BlockState> previous = new ArrayList<>();
        /** Every guard the demo ever created (re-armed squads add to it). */
        public final Set<UUID> guards = new LinkedHashSet<>();
        public final Set<UUID> lancers = new LinkedHashSet<>();
        public final Set<UUID> archers = new LinkedHashSet<>();
        public final Set<UUID> enemies = new LinkedHashSet<>();
        /** Other entities it made (the item frame with the scroll). */
        public final Set<UUID> others = new LinkedHashSet<>();
        @Nullable
        public UUID hqId;
        public String lancersName = "", archersName = "";
        public boolean lancersNew, archersNew;
        /** F671: step 4 made the two squads forces (the Battle Planner plans forces); limpiar dissolves those. */
        public boolean lancersForceNew, archersForceNew;
        public BlockPos refugeMin = BlockPos.ZERO, refugeMax = BlockPos.ZERO;
        @Nullable
        public BlockPos chest;
        /** F681: step 6's consecration altar (its block is in {@link #blocks} too). */
        @Nullable
        public BlockPos altar;
        public final Result[] result = new Result[STEPS + 1];

        // ==== In memory only (a restart starts the current step over) ====
        public long lineAt = Long.MIN_VALUE, retreatAt = Long.MIN_VALUE;
        public final Map<UUID, Vec3> startPos = new HashMap<>();
        /** Step 5: guards already inside the refuge when the retreat was ordered (they don't count as arriving). */
        public final Set<UUID> insideAtRetreat = new LinkedHashSet<>();
        public long lastBar;
        /** What the guide saw when each step completed (e.g. "4 guards at their post"), for the CI summary. */
        public final String[] detail = new String[STEPS + 1];
        /** F671 step 1: how many of each demo item ({@link DemoScene#chestItem}) the chest held when the step began (-1 = off). */
        public final int[] chestStart = new int[6];
        /** F671 step 4: the plan object last seen on each squad's force, and when it was first seen (MIN = none). */
        @Nullable
        public Object lancersPlan, archersPlan;
        public long lancersPlanAt = Long.MIN_VALUE, archersPlanAt = Long.MIN_VALUE;
        public boolean raidIn;
        public int raidSize;
        /** F674 step 4: each demo guard's stance before the raid made it AGGRESSIVE (put back when the step ends; not
         *  saved - after a restart the step starts over and the raid is armed again). */
        public final Map<UUID, net.hfstack.rallyguard.contract.Stance> stanceBefore = new HashMap<>();
        /** F671: demo mines / sandbags the owner placed in the scene (recorded in {@link #blocks} too), any step. */
        public int minesPlaced, sandbagsPlaced;
        public final List<BlockPos> mines = new ArrayList<>();
        /** F671 step 6: the Elite Marksman and the plain archer, their hits on the step's targets and summed distance. */
        @Nullable
        public UUID elite, plain;
        public final int[] hits = new int[2];
        public final double[] hitDistance = new double[2];
        /** F678 step 6: arrows each archer loosed in the step (counted up to DemoScene.RANGE_SHOTS) and when the last one
         *  counted left the bow (not saved: after a restart the step starts over). */
        public final int[] shots = new int[2];
        public final long[] lastShotAt = {Long.MIN_VALUE, Long.MIN_VALUE};
        /** F672 step 7: the band's size, each squad's living members when it began, trees planted (any time). */
        public int elfBand, lancersAtStart, archersAtStart, treesPlanted;
        /** F672 step 7: elves killed per demo guard (and its name), demo guards fallen in the fight (id -> name). */
        public final Map<UUID, Integer> elfKills = new HashMap<>();
        public final Map<UUID, String> elfNames = new HashMap<>();
        public final Map<UUID, String> elfFallen = new LinkedHashMap<>();
        /** F672 step 7: what the end of the fight showed - report lines sent, chronicle lines sent. */
        public int reportLines, chronicleLines;
        /** F672 step 7: how each elf died (damage type / killer type), for the CI summary. */
        public final Map<String, Integer> elfDeaths = new java.util.TreeMap<>();
        /** F681 step 6b: the Tribute-on-the-altar sub-step is running (after the shooting), when it began, its result. */
        public boolean sub6b;
        public long sub6bAt = Long.MIN_VALUE;
        public Result result6b = Result.NONE;
        @Nullable
        public String detail6b;

        public Scene(UUID owner, BlockPos centre) {
            this.owner = owner;
            this.centre = centre.immutable();
            java.util.Arrays.fill(result, Result.NONE);
        }

        public boolean inRefuge(double x, double y, double z) {
            return x >= refugeMin.getX() && x < refugeMax.getX() + 1 && z >= refugeMin.getZ() && z < refugeMax.getZ() + 1
                    && y >= refugeMin.getY() - 1 && y < refugeMax.getY() + 1;
        }

        /** Every entity id the demo is responsible for. */
        public Set<UUID> allEntities() {
            Set<UUID> all = new LinkedHashSet<>(guards);
            all.addAll(enemies);
            all.addAll(others);
            return all;
        }
    }

    private final Map<UUID, Scene> scenes = new LinkedHashMap<>();

    public static DemoState get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(DemoState::new, DemoState::load, null), DATA_ID);
    }

    @Nullable
    public Scene scene(UUID owner) {
        return scenes.get(owner);
    }

    public Iterable<Scene> scenes() {
        return new ArrayList<>(scenes.values());
    }

    public void put(Scene scene) {
        scenes.put(scene.owner, scene);
        setDirty();
    }

    public void remove(UUID owner) {
        scenes.remove(owner);
        setDirty();
    }

    private static DemoState load(CompoundTag tag, HolderLookup.Provider registries) {
        DemoState st = new DemoState();
        ListTag list = tag.getList("Scenes", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag t = list.getCompound(i);
            Scene s = new Scene(t.getUUID("Owner"), BlockPos.of(t.getLong("Centre")));
            s.step = t.getInt("Step");
            ListTag blocks = t.getList("Blocks", Tag.TAG_COMPOUND);
            for (int j = 0; j < blocks.size(); j++) {
                CompoundTag b = blocks.getCompound(j);
                s.blocks.add(BlockPos.of(b.getLong("Pos")));
                s.previous.add(NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), b.getCompound("Was")));
            }
            readIds(t, "Guards", s.guards);
            readIds(t, "Lancers", s.lancers);
            readIds(t, "Archers", s.archers);
            readIds(t, "Enemies", s.enemies);
            readIds(t, "Others", s.others);
            if (t.hasUUID("Hq")) s.hqId = t.getUUID("Hq");
            s.lancersName = t.getString("LancersName");
            s.archersName = t.getString("ArchersName");
            s.lancersNew = t.getBoolean("LancersNew");
            s.archersNew = t.getBoolean("ArchersNew");
            s.lancersForceNew = t.getBoolean("LancersForceNew");
            s.archersForceNew = t.getBoolean("ArchersForceNew");
            s.refugeMin = BlockPos.of(t.getLong("RefugeMin"));
            s.refugeMax = BlockPos.of(t.getLong("RefugeMax"));
            if (t.contains("Chest")) s.chest = BlockPos.of(t.getLong("Chest"));
            if (t.contains("Altar")) s.altar = BlockPos.of(t.getLong("Altar"));
            int[] res = t.getIntArray("Results");
            for (int j = 0; j < res.length && j <= STEPS; j++) {
                s.result[j] = Result.values()[Math.max(0, Math.min(Result.values().length - 1, res[j]))];
            }
            st.scenes.put(s.owner, s);
        }
        return st;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Scene s : scenes.values()) {
            CompoundTag t = new CompoundTag();
            t.putUUID("Owner", s.owner);
            t.putLong("Centre", s.centre.asLong());
            t.putInt("Step", s.step);
            ListTag blocks = new ListTag();
            for (int j = 0; j < s.blocks.size(); j++) {
                CompoundTag b = new CompoundTag();
                b.putLong("Pos", s.blocks.get(j).asLong());
                b.put("Was", NbtUtils.writeBlockState(s.previous.get(j)));
                blocks.add(b);
            }
            t.put("Blocks", blocks);
            writeIds(t, "Guards", s.guards);
            writeIds(t, "Lancers", s.lancers);
            writeIds(t, "Archers", s.archers);
            writeIds(t, "Enemies", s.enemies);
            writeIds(t, "Others", s.others);
            if (s.hqId != null) t.putUUID("Hq", s.hqId);
            t.putString("LancersName", s.lancersName);
            t.putString("ArchersName", s.archersName);
            t.putBoolean("LancersNew", s.lancersNew);
            t.putBoolean("ArchersNew", s.archersNew);
            t.putBoolean("LancersForceNew", s.lancersForceNew);
            t.putBoolean("ArchersForceNew", s.archersForceNew);
            t.putLong("RefugeMin", s.refugeMin.asLong());
            t.putLong("RefugeMax", s.refugeMax.asLong());
            if (s.chest != null) t.putLong("Chest", s.chest.asLong());
            if (s.altar != null) t.putLong("Altar", s.altar.asLong());
            int[] res = new int[STEPS + 1];
            for (int j = 0; j <= STEPS; j++) res[j] = s.result[j].ordinal();
            t.putIntArray("Results", res);
            list.add(t);
        }
        tag.put("Scenes", list);
        return tag;
    }

    private static void readIds(CompoundTag t, String key, Set<UUID> into) {
        ListTag l = t.getList(key, Tag.TAG_INT_ARRAY);
        for (int i = 0; i < l.size(); i++) into.add(NbtUtils.loadUUID(l.get(i)));
    }

    private static void writeIds(CompoundTag t, String key, Set<UUID> ids) {
        ListTag l = new ListTag();
        for (UUID id : ids) l.add(NbtUtils.createUUID(id));
        t.put(key, l);
    }
}
