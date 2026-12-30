package net.hfstack.rallyguard.network.payload;

import net.hfstack.rallyguard.RallyOfTheGuard;
import net.hfstack.rallyguard.friends.UniformRegistry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.UUID;

/** 2026-12-30: every player's uniform, and the UUIDs of the guards that are captains right now (both complete lists). */
public record UniformsS2CPayload(List<UniformRegistry.Uniform> uniforms, List<UUID> captains) implements CustomPacketPayload {
    public static final Type<UniformsS2CPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "uniforms"));

    public static final StreamCodec<RegistryFriendlyByteBuf, UniformsS2CPayload> STREAM_CODEC = StreamCodec.composite(
            UniformRegistry.Uniform.STREAM_CODEC.apply(ByteBufCodecs.list()), UniformsS2CPayload::uniforms,
            UUIDUtil.STREAM_CODEC.<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list()), UniformsS2CPayload::captains,
            UniformsS2CPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
