package net.hfstack.rallyguard.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * The game promises that whatever ticks has its eight neighbour chunks made; with the pack's chunk mods that isn't always so,
 * and a block entity that looks next door then stops the server for seconds until the chunk is generated. Seen with vaults
 * (3.8 s) and Cult of Azazel's totems (1.4 s) while four players explored.
 */
public final class Edge {
    private static ServerLevel level;
    private static long chunk, time = -1L;
    private static boolean ready;

    private Edge() {
    }

    /** Whether all eight chunks around this one exist now. The answer is kept for the rest of the tick: block entities come chunk by chunk. */
    public static boolean ready(ServerLevel l, BlockPos p) {
        int x = p.getX() >> 4, z = p.getZ() >> 4;
        long c = net.minecraft.world.level.ChunkPos.asLong(x, z), t = l.getGameTime();
        if (c == chunk && t == time && l == level) return ready;
        level = l;
        chunk = c;
        time = t;
        ready = true;
        for (int i = -1; i <= 1 && ready; i++) for (int k = -1; k <= 1 && ready; k++) if ((i != 0 || k != 0) && l.getChunkSource().getChunkNow(x + i, z + k) == null) ready = false;
        if (!ready && aboard(l, x, z)) ready = true;
        return ready;
    }

    private static java.lang.reflect.Method plots;
    private static Object sable;
    private static boolean looked;

    /**
     * 2027-01-01: the blocks of a ship (Sable, Create Aeronautics) are kept in chunks of their own with nothing around them, and
     * nothing ever will be: waiting for the neighbours stopped every engine, wheel and burner of every airship.
     */
    public static boolean aboard(ServerLevel l, int x, int z) {
        if (!looked) {
            looked = true;
            if (net.neoforged.fml.ModList.get().isLoaded("sable")) try {
                Class<?> c = Class.forName("dev.ryanhcode.sable.companion.SableCompanion");
                sable = c.getField("INSTANCE").get(null);
                plots = c.getMethod("isInPlotGrid", net.minecraft.world.level.Level.class, int.class, int.class);
            } catch (ReflectiveOperationException | LinkageError e) {
                plots = null;
            }
        }
        if (plots == null) return false;
        try {
            return (boolean) plots.invoke(sable, l, x, z);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }
}
