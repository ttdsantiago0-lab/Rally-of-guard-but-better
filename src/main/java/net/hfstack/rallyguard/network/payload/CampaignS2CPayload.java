package net.hfstack.rallyguard.network.payload;

import net.hfstack.rallyguard.RallyOfTheGuard;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** 2026-12-31: everything the campaign panel shows ({@code campaign.Panel} writes it, {@code screen.CampaignScreen} draws it). */
public record CampaignS2CPayload(CompoundTag data) implements CustomPacketPayload {
    public static final Type<CampaignS2CPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, "campaign"));
    public static final StreamCodec<FriendlyByteBuf, CampaignS2CPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.COMPOUND_TAG.cast(), CampaignS2CPayload::data, CampaignS2CPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
