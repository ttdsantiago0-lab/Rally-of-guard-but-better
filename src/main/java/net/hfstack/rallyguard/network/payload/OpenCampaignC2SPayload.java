package net.hfstack.rallyguard.network.payload;

import net.hfstack.rallyguard.RallyOfTheGuard;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** 2026-12-31: the player opened the campaign panel (or it wants a fresh look). */
public record OpenCampaignC2SPayload() implements CustomPacketPayload {
    public static final Type<OpenCampaignC2SPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "open_campaign"));
    public static final StreamCodec<FriendlyByteBuf, OpenCampaignC2SPayload> STREAM_CODEC = StreamCodec.unit(new OpenCampaignC2SPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
