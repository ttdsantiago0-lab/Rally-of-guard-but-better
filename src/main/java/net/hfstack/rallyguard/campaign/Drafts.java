package net.hfstack.rallyguard.campaign;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.hfstack.rallyguard.network.NetSafety;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** 2027-01-01 (David: villages and walls one can plan): what the planner's Works page can draw on the map, and how big it is. */
public enum Drafts {
    CASA(4, 4), HERRERIA(4, 4), TABERNA(4, 4), BIBLIOTECA(4, 4), GRANJA(4, 4), ESTABLO(4, 4), TALLER(4, 4),
    CASONA(5, 5), CUARTEL(5, 7), CAPILLA(4, 8), TORRE(3, 3), PUESTOS(6, 3), FUENTE(4, 4), HUERTO(5, 5),
    ALDEA(Hamlet.REACH, Hamlet.REACH), MERCADO(Bazaar.REACH, Bazaar.REACH), COLISEO_CHICO(Coliseum.REACH, Coliseum.REACH), COLISEO(Amphitheatre.REACH_X, Amphitheatre.REACH_Z), MURALLA(0, 0);

    public final int rx, rz;

    Drafts(int rx, int rz) {
        this.rx = rx;
        this.rz = rz;
    }

    /** From the planner. The engineer nearest to the player takes it on and walks there. */
    public static boolean order(ServerPlayer p, JsonObject a) {
        Drafts d;
        try {
            d = valueOf(a.get("work").getAsString().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return false;
        }
        if (d == MURALLA) {
            List<Vec3> points = new ArrayList<>();
            JsonArray l = a.has("points") ? a.getAsJsonArray("points") : new JsonArray();
            for (int i = 0; i + 1 < Math.min(l.size(), 32); i += 2) {
                Vec3 v = NetSafety.point(p, l.get(i).getAsDouble(), p.getY(), l.get(i + 1).getAsDouble());
                if (v != null) points.add(v);
            }
            if (points.size() < 3) return Kit.fail(p, "draft.points") > 0;
            Walls.Ring r = Walls.traced(p.serverLevel(), points, a.has("high") ? a.get("high").getAsInt() : Walls.HIGH, a.has("gates") ? a.get("gates").getAsInt() : 4);
            return Walls.order(p, r, r.mid) > 0;
        }
        Vec3 v = a.has("x") ? NetSafety.point(p, a.get("x").getAsDouble(), p.getY(), a.get("z").getAsDouble()) : null;
        if (v == null) return Kit.fail(p, "draft.where") > 0;
        Direction face = Direction.from2DDataValue(a.has("face") ? a.get("face").getAsInt() : 0);
        Hamlet.House house = d.ordinal() < ALDEA.ordinal() ? Hamlet.House.valueOf(d.name()) : null;
        Grand.Work w = switch (d) {
            case ALDEA -> Grand.Work.HAMLET;
            case MERCADO -> Grand.Work.BAZAAR;
            case COLISEO_CHICO -> Grand.Work.COLISEUM;
            case COLISEO -> Grand.Work.AMPHITHEATRE;
            default -> Grand.Work.HOUSE;
        };
        return Grand.order(p, w, house, BlockPos.containing(v), face.getOpposite()) > 0;
    }
}
