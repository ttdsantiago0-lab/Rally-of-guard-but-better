package net.hfstack.rallyguard.friends;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.saveddata.SavedData;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** 2026-12-30: each player's uniform - the banner (base colour + patterns) their guards wear. World-global. */
public final class UniformRegistry extends SavedData {
    private static final String DATA_ID = "rallyguard_uniforms";

    /** One owner's banner. */
    public record Uniform(UUID owner, DyeColor base, BannerPatternLayers patterns) {
        public static final Codec<Uniform> CODEC = RecordCodecBuilder.create(i -> i.group(
                UUIDUtil.CODEC.fieldOf("owner").forGetter(Uniform::owner),
                DyeColor.CODEC.fieldOf("base").forGetter(Uniform::base),
                BannerPatternLayers.CODEC.optionalFieldOf("patterns", BannerPatternLayers.EMPTY).forGetter(Uniform::patterns)
        ).apply(i, Uniform::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, Uniform> STREAM_CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, Uniform::owner,
                DyeColor.STREAM_CODEC, Uniform::base,
                BannerPatternLayers.STREAM_CODEC, Uniform::patterns,
                Uniform::new);
    }

    private static final Codec<List<Uniform>> LIST = Uniform.CODEC.listOf();

    private final Map<UUID, Uniform> uniforms = new LinkedHashMap<>();

    public static UniformRegistry get(ServerLevel anyLevel) {
        return anyLevel.getServer().overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(UniformRegistry::new, UniformRegistry::load, null), DATA_ID);
    }

    static UniformRegistry load(CompoundTag tag, HolderLookup.Provider registries) {
        UniformRegistry r = new UniformRegistry();
        Tag list = tag.get("Uniforms");
        if (list != null) {
            LIST.parse(registries.createSerializationContext(NbtOps.INSTANCE), list)
                    .resultOrPartial(e -> { })
                    .ifPresent(all -> all.forEach(u -> r.uniforms.put(u.owner(), u)));
        }
        return r;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        LIST.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), List.copyOf(uniforms.values()))
                .resultOrPartial(e -> { })
                .ifPresent(t -> tag.put("Uniforms", t));
        return tag;
    }

    @Nullable
    public Uniform of(UUID owner) {
        return uniforms.get(owner);
    }

    public Collection<Uniform> all() {
        return uniforms.values();
    }

    public void set(UUID owner, DyeColor base, BannerPatternLayers patterns) {
        uniforms.put(owner, new Uniform(owner, base, patterns));
        setDirty();
    }

    /** False if the player had none. */
    public boolean remove(UUID owner) {
        if (uniforms.remove(owner) == null) return false;
        setDirty();
        return true;
    }
}
