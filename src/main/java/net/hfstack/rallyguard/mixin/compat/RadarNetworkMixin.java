package net.hfstack.rallyguard.mixin.compat;

import net.hfstack.rallyguard.campaign.CreateRadars;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** 2026-12-31: a Create Radars network tells friend from foe as Rally does ({@link CreateRadars}). */
@Pseudo
@Mixin(targets = "com.happysg.radar.block.controller.networkcontroller.NetworkFiltererBlockEntity", remap = false)
public abstract class RadarNetworkMixin {
    @Shadow(remap = false)
    private List<Object> cachedTracks;

    @Inject(method = "headlessTick", remap = false, require = 0, at = @At(value = "INVOKE", remap = false,
            target = "Lcom/happysg/radar/block/controller/networkcontroller/NetworkFiltererBlockEntity;resolveSelectedTrack(Ljava/lang/String;)Lcom/happysg/radar/block/radar/track/RadarTrack;"))
    private void rallyguard$sides(ServerLevel level, CallbackInfo ci) {
        if (cachedTracks != null && !cachedTracks.isEmpty()) cachedTracks = new ArrayList<>(CreateRadars.contacts((BlockEntity) (Object) this, cachedTracks));
    }

    @ModifyVariable(method = "pickAutoTarget_PerCannon", remap = false, require = 0, at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Collection<Object> rallyguard$neverOurs(Collection<Object> tracks) {
        return CreateRadars.fair((BlockEntity) (Object) this, tracks);
    }
}
