package net.hfstack.rallyguard.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.fml.ModList;

import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.UUID;

/** 2027-01-01: whose chunk it is, as Open Parties and Claims (the one Xaero's map draws) has it. By reflection: without it, nobody's. */
public final class Claims {
    private static boolean looked;
    private static Method api, manager, at, owner;

    private Claims() {
    }

    public static boolean installed() {
        if (!looked) {
            looked = true;
            if (ModList.get().isLoaded("openpartiesandclaims")) try {
                Class<?> a = Class.forName("xaero.pac.common.server.api.OpenPACServerAPI");
                api = a.getMethod("get", MinecraftServer.class);
                manager = a.getMethod("getServerClaimsManager");
                at = Class.forName("xaero.pac.common.claims.api.IClaimsManagerAPI").getMethod("get", ResourceLocation.class, BlockPos.class);
                owner = Class.forName("xaero.pac.common.claims.player.api.IPlayerChunkClaimAPI").getMethod("getPlayerId");
            } catch (ReflectiveOperationException | LinkageError e) {
                owner = null;
            }
        }
        return owner != null;
    }

    @Nullable
    public static UUID of(ServerLevel level, BlockPos p) {
        if (!installed()) return null;
        try {
            Object claim = at.invoke(manager.invoke(api.invoke(null, level.getServer())), level.dimension().location(), p);
            return claim == null ? null : (UUID) owner.invoke(claim);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    /** Somebody else's ground. */
    public static boolean foreign(ServerLevel level, BlockPos p, UUID who) {
        UUID theirs = of(level, p);
        return theirs != null && !theirs.equals(who) && !net.hfstack.rallyguard.friends.WarRegistry.allied(level, who, theirs);
    }
}
