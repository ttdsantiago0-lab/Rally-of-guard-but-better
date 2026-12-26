package net.hfstack.rallyguard.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.hfstack.rallyguard.config.RallyConfig;
import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * F670: recipe condition {@code {"type": "rallyguard:item_enabled", "item": "mine"}} - true while that item's
 * {@code [items]} key is on (unknown name = true). Same shape as NeoForge's own {@code ModLoadedCondition}.
 */
public record ItemEnabledCondition(String item) implements ICondition {
    public static final MapCodec<ItemEnabledCondition> CODEC = RecordCodecBuilder.mapCodec(b -> b
            .group(Codec.STRING.fieldOf("item").forGetter(ItemEnabledCondition::item))
            .apply(b, ItemEnabledCondition::new));

    @Override
    public boolean test(IContext context) {
        return enabled(item);
    }

    /** The {@code [items]} switch for {@code item} (mine, sandbag, spear, retreat_horn, tribute, consecration_altar). */
    public static boolean enabled(String item) {
        return switch (item) {
            case "mine" -> RallyConfig.on(RallyConfig.ITEM_MINE);
            case "sandbag" -> RallyConfig.on(RallyConfig.ITEM_SANDBAG);
            case "spear" -> RallyConfig.on(RallyConfig.ITEM_SPEAR);
            case "retreat_horn" -> RallyConfig.on(RallyConfig.ITEM_RETREAT_HORN);
            case "tribute" -> RallyConfig.on(RallyConfig.ITEM_TRIBUTE); // F676
            case "consecration_altar" -> RallyConfig.on(RallyConfig.ITEM_CONSECRATION_ALTAR);
            default -> true;
        };
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }

    @Override
    public String toString() {
        return "rallyguard:item_enabled(\"" + item + "\")";
    }
}
