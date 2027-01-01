package net.hfstack.rallyguard.network.payload;

import net.hfstack.rallyguard.RallyOfTheGuard;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** 2026-12-31: what moves on a war map ({@code campaign.WarMapBlock} writes it, {@code client.WarMapRenderer} draws it). */
public record WarMapS2CPayload(BlockPos lead, int[] marks) implements CustomPacketPayload {
    public static final Type<WarMapS2CPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "war_map"));
    public static final StreamCodec<FriendlyByteBuf, WarMapS2CPayload> STREAM_CODEC = StreamCodec.of((buf, p) -> {
        buf.writeBlockPos(p.lead);
        buf.writeVarIntArray(p.marks);
    }, buf -> new WarMapS2CPayload(buf.readBlockPos(), buf.readVarIntArray(3000)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
