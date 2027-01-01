package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.contract.VeterancyRegistry;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.Map;

/**
 * 2026-12-31 (David): an engineer grows as a fighter up to a point, and the rest of the way by building. With a shovel in hand, fighting
 * takes them to rank {@value #SOLDIER} and no further; what they put up counts always. Each rank opens bigger things, works faster and
 * wastes less; having the drawings of a work counts as one rank more.
 */
public final class Trade {
    /** The last rank an engineer reaches by fighting. */
    public static final int SOLDIER = 2;
    private static final Map<String, Integer> NEEDS = Map.ofEntries(Map.entry("torreta", 1), Map.entry("radar", 1), Map.entry("barco", 1), Map.entry("muralla", 1), Map.entry("molino", 2), Map.entry("trabuquete", 2),
            Map.entry("mercado", 2), Map.entry("aldea", 2), Map.entry("coliseo_chico", 2), Map.entry("operar", 1), Map.entry("coliseo", 3));
    private static boolean building;

    private Trade() {
    }

    static int need(String work) {
        return NEEDS.getOrDefault(work, 0);
    }

    /** For {@link Veterancy#addXp}: what is left of this for somebody with a shovel. */
    public static double fighting(Guard g, double xp, double has) {
        return building || !Engineers.is(g) ? xp : Math.max(0.0D, Math.min(xp, Veterancy.xpFor(SOLDIER + 1) - 1.0D - has));
    }

    /** Experience of the trade: no cap by the minute, the works are their own. */
    static void learn(ServerLevel level, Guard g, double xp) {
        if (!Engineers.is(g)) return;
        building = true;
        try {
            Veterancy.addXp(level, g, xp, VeterancyRegistry.Path.HISTORY, false);
        } finally {
            building = false;
        }
    }

    /** {@code ticks} of work in these hands. */
    static int ticks(Guard g, int ticks) {
        return Math.max(20, Math.round(ticks * (1.0F - 0.13F * Veterancy.rank(g))));
    }

    /** What a work costs with this master in charge: a twentieth less for each rank. */
    static int price(int n, int rank) {
        return n == 0 ? 0 : Math.max(1, Math.round(n * (1.0F - 0.05F * rank)));
    }

    /** Null when they can; otherwise why not, already told. */
    static boolean able(ServerPlayer p, Guard g, String work, boolean drawings) {
        int need = need(work) - (drawings ? 1 : 0);
        if (p.hasInfiniteMaterials() || Veterancy.rank(g) >= need) return true;
        Kit.fail(p, "trade.rank", g.getDisplayName(), Veterancy.rankComponent(need), Component.literal(String.valueOf(need)));
        return false;
    }
}
