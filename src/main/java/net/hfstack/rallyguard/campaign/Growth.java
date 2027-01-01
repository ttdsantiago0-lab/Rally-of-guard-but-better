package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.compat.Claims;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2027-01-01 (David, D-0020): a village that is well kept grows. Every morning a village with a headquarters and three guards
 * or more prospers a little (more with a wall round it, more when friends of the neighbours), and a raid sets it back. Each time it
 * has enough, it builds itself another house, turned to its square, where there is level ground nobody has built on, and
 * somebody moves in: more people, more Tribute, and more to defend. Ten houses more at most.
 */
public final class Growth {
    static final int ENOUGH = 5, MOST = 10;

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 100 != 71 || !RallyConfig.on(RallyConfig.GROWTH) || !RallyConfig.on(RallyConfig.WORKS)) return;
        ServerLevel any = server.overworld();
        Book book = Book.get(any);
        long day = any.getDayTime() / 24000L;
        for (HqRegistry.Hq h : HqRegistry.get(any).all()) {
            ServerLevel level = Kit.level(server, h.dimension);
            if (level == null || !level.isPositionEntityTicking(h.pos)) continue;
            BlockPos heart = Walls.heart(level, h.pos, null);
            if (heart == null) continue;
            int[] s = book.towns.computeIfAbsent(heart.asLong(), k -> new int[]{0, 0, (int) day});
            if (s[2] == day) continue;
            s[2] = (int) day;
            book.setDirty();
            morning(level, h.owner, heart, s);
        }
    }

    private static final Hamlet.House[] NEXT = {Hamlet.House.CASA, Hamlet.House.HUERTO, Hamlet.House.HERRERIA, Hamlet.House.CASONA, Hamlet.House.BIBLIOTECA, Hamlet.House.PUESTOS, Hamlet.House.CASA, Hamlet.House.CAPILLA, Hamlet.House.TABERNA, Hamlet.House.GRANJA,
            Hamlet.House.CASONA, Hamlet.House.TALLER, Hamlet.House.FUENTE, Hamlet.House.CASA, Hamlet.House.ESTABLO, Hamlet.House.TORRE};

    /** Ten buildings; in a village whose bell stands on claimed land, as many as the land around it allows, up to 24. */
    private static int most(ServerLevel level, UUID owner, BlockPos heart) {
        if (!owner.equals(Claims.of(level, heart))) return MOST;
        int n = 0;
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) if (owner.equals(Claims.of(level, heart.offset(x * 16, 0, z * 16)))) n++;
        return Math.clamp(n / 2, 4, 24);
    }

    static boolean morning(ServerLevel level, UUID owner, BlockPos heart, int[] s) {
        long guards = level.getEntitiesOfClass(Guard.class, new AABB(heart).inflate(56.0D, 24.0D, 56.0D), g -> g.isAlive() && GuardOwnership.isOwnedBy(g, owner)).size();
        int people = level.getEntitiesOfClass(AbstractVillager.class, new AABB(heart).inflate(56.0D, 24.0D, 56.0D), v -> v.isAlive() && !net.hfstack.rallyguard.compat.McaMobCompat.standIn(v)).size();
        if (guards < 3 || people < 4 || s[1] >= most(level, owner, heart)) return false;
        s[0] += guards >= 8 ? 2 : 1;
        if (s[0] < ENOUGH) return false;
        Hamlet.House what = NEXT[s[1] % NEXT.length];
        if (!build(level, owner, heart, what)) return false;
        s[0] = 0;
        s[1]++;
        return true;
    }

    /** A raid that got through. */
    static void setback(ServerLevel level, BlockPos near) {
        Book b = Book.get(level);
        for (Map.Entry<Long, int[]> e : b.towns.entrySet()) if (BlockPos.of(e.getKey()).closerThan(near, 64.0D)) e.getValue()[0] = Math.max(-3, e.getValue()[0] - 3);
        b.setDirty();
    }

    static boolean build(ServerLevel level, UUID owner, BlockPos heart, Hamlet.House what) {
        boolean claimed = owner.equals(Claims.of(level, heart));
        for (int i = 0; i < 160; i++) {
            double a = i * 2.39996D, r = 14.0D + Math.sqrt(i) * 5.0D;
            BlockPos q = BlockPos.containing(heart.getX() + Math.cos(a) * r, 0, heart.getZ() + Math.sin(a) * r);
            if (!level.isPositionEntityTicking(q)) continue;
            UUID whose = Claims.of(level, q);
            if (claimed ? !owner.equals(whose) : whose != null && !owner.equals(whose)) continue; // on their own land, and never on somebody else's
            BlockPos base = plot(level, q, Math.max(what.rx, what.rz) + 2);
            if (base == null || Math.abs(base.getY() - heart.getY()) > 8) continue;
            Direction face = Direction.getNearest(heart.getX() - q.getX(), 0, heart.getZ() - q.getZ());
            Grand.raise(level, base, Hamlet.house(Bands.culture(level, base), what, face, base.asLong()), () -> {
                Hamlet.move(level, base.relative(face, what.rz + 2), what.people);
                Kit.tell(level.getServer(), owner, Kit.text("growth.house", Kit.text("house." + what.name().toLowerCase(java.util.Locale.ROOT))).withStyle(ChatFormatting.GREEN));
            });
            return true;
        }
        return false;
    }

    /** Level, dry and nobody's, five blocks each way and a little room around. */
    private static BlockPos plot(ServerLevel level, BlockPos q, int r) {
        int low = 999, high = -999;
        for (int x = -r; x <= r; x += 2) for (int z = -r; z <= r; z += 2) {
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, q.getX() + x, q.getZ() + z);
            var s = level.getBlockState(new BlockPos(q.getX() + x, y - 1, q.getZ() + z));
            if (!s.getFluidState().isEmpty() || !Grand.natural(s) || s.is(net.minecraft.tags.BlockTags.LOGS) || s.is(net.minecraft.tags.BlockTags.LEAVES) || s.is(net.minecraft.tags.BlockTags.CROPS)) return null;
            if (s.canBeReplaced()) y--;
            low = Math.min(low, y);
            high = Math.max(high, y);
        }
        return high - low > 2 ? null : new BlockPos(q.getX(), low + (high - low) / 2, q.getZ());
    }

    static final class Book extends SavedData {
        /** Bell -> prosperity, houses built, last morning. */
        final Map<Long, int[]> towns = new HashMap<>();

        static Book get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Book::new, Book::load, null), "rallyguard_growth");
        }

        static Book load(CompoundTag tag, HolderLookup.Provider registries) {
            Book b = new Book();
            for (String k : tag.getAllKeys()) if (tag.getIntArray(k).length == 3) b.towns.put(Long.parseLong(k), tag.getIntArray(k));
            return b;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            towns.forEach((k, v) -> tag.putIntArray(String.valueOf(k), v));
            return tag;
        }
    }
}
