package net.hfstack.rallyguard.friends;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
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

    /** 2027-01-01: the banner hanging on the chest, as until now, or a whole dress in its colours ({@code client/Tailor}). */
    public enum Cut {
        BANNER, DRESS, FIELD, LINE, TACTICAL;

        public String id() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }

        public static Cut byName(String s) {
            for (Cut c : values()) if (c.id().equals(s)) return c;
            return BANNER;
        }
    }

    /** With a suit of armour on: the uniform over it, the armour not drawn (it protects the same), or the uniform below it. */
    public enum Armour {
        OVER, HIDDEN, UNDER;

        public String id() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }

        public static Armour byName(String s) {
            for (Armour c : values()) if (c.id().equals(s)) return c;
            return OVER;
        }
    }

    /** One owner's banner, how it is worn, and whether the owner wears it too. */
    public record Uniform(UUID owner, DyeColor base, BannerPatternLayers patterns, Cut cut, Armour armour, boolean self) {
        public static final Codec<Uniform> CODEC = RecordCodecBuilder.create(i -> i.group(
                UUIDUtil.CODEC.fieldOf("owner").forGetter(Uniform::owner),
                DyeColor.CODEC.fieldOf("base").forGetter(Uniform::base),
                BannerPatternLayers.CODEC.optionalFieldOf("patterns", BannerPatternLayers.EMPTY).forGetter(Uniform::patterns),
                Codec.STRING.optionalFieldOf("cut", "banner").xmap(Cut::byName, Cut::id).forGetter(Uniform::cut),
                Codec.STRING.optionalFieldOf("armour", "over").xmap(Armour::byName, Armour::id).forGetter(Uniform::armour),
                Codec.BOOL.optionalFieldOf("self", false).forGetter(Uniform::self)
        ).apply(i, Uniform::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, Uniform> STREAM_CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, Uniform::owner,
                DyeColor.STREAM_CODEC, Uniform::base,
                BannerPatternLayers.STREAM_CODEC, Uniform::patterns,
                ByteBufCodecs.STRING_UTF8.map(Cut::byName, Cut::id), Uniform::cut,
                ByteBufCodecs.STRING_UTF8.map(Armour::byName, Armour::id), Uniform::armour,
                ByteBufCodecs.BOOL, Uniform::self,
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
        Uniform had = uniforms.get(owner);
        set(had == null ? new Uniform(owner, base, patterns, Cut.DRESS, Armour.OVER, false) : new Uniform(owner, base, patterns, had.cut, had.armour, had.self));
    }

    public void set(Uniform u) {
        uniforms.put(u.owner(), u);
        setDirty();
    }

    /** False if the player had none. */
    public boolean remove(UUID owner) {
        if (uniforms.remove(owner) == null) return false;
        setDirty();
        return true;
    }
}
