package net.hfstack.rallyguard.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** A server without allow-flight throws out whoever is in the air for more than 4 s; somebody under a parachute isn't cheating. */
@Mixin(ServerGamePacketListenerImpl.class)
public interface AirTimeAccessor {
    @Accessor("aboveGroundTickCount")
    void rallyguard$setAirTime(int ticks);
}
