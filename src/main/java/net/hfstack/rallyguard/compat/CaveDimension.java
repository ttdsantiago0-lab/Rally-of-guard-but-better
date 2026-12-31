package net.hfstack.rallyguard.compat;

/** The last dimension noted for Alex's Caves, and by which thread: {@code mixin/compat/CaveDimensionMixin}. */
public final class CaveDimension {
    private record Note(Thread by, Object dimension) {
    }

    private static volatile Note last;

    private CaveDimension() {
    }

    /** True when this thread was the last one to note anything and it was this very dimension. */
    public static boolean noted(Object dimension) {
        Note n = last;
        Thread me = Thread.currentThread();
        if (n != null && n.by == me && n.dimension == dimension) return true;
        last = new Note(me, dimension);
        return false;
    }

    public static void forget() {
        last = null;
    }
}
