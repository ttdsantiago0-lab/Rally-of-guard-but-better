package net.hfstack.rallyguard.faction;

import net.hfstack.rallyguard.RallyOfTheGuard;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import javax.annotation.Nullable;
import java.util.Locale;

/**
 * 2026-12-31 (David: each faction its own skin): what a guard wears of a faction, and how high it stands in it. Kept as a
 * maximum-health modifier worth nothing, whose NAME says it: the game saves modifiers and sends them to every client by itself,
 * so there is no packet, no list to keep in step and nothing to lose when a guard is unloaded. Drawn by {@code client/OutfitLayer}.
 */
public final class Look {
    /** Ranks of an outfit: troops, veterans and specialists, chief. */
    public static final int TROOP = 0, VETERAN = 1, CHIEF = 2;
    private static final String PATH = "look/";

    public record Worn(Culture culture, int tier, Mark mark) {
    }

    /** A ribbon on the arm that says whose side they are on: bandits red, guerrillas black, militia green, none for a player's own. */
    public enum Mark {
        NONE(0), BANDITS(0xFFB3261E), GUERRILLA(0xFF17171B), MILITIA(0xFF2FA34A);

        public final int color;

        Mark(int color) {
            this.color = color;
        }
    }

    private Look() {
    }

    public static void wear(LivingEntity e, Culture culture, int tier, Mark mark) {
        remove(e);
        var health = e.getAttribute(Attributes.MAX_HEALTH);
        if (health == null) return;
        String id = PATH + culture.name().toLowerCase(Locale.ROOT) + "/" + tier + "/" + mark.name().toLowerCase(Locale.ROOT);
        health.addPermanentModifier(new AttributeModifier(ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, id), 0.0D, AttributeModifier.Operation.ADD_VALUE));
    }

    public static boolean remove(LivingEntity e) {
        AttributeModifier m = find(e);
        if (m == null) return false;
        e.getAttribute(Attributes.MAX_HEALTH).removeModifier(m.id());
        return true;
    }

    @Nullable
    private static AttributeModifier find(LivingEntity e) {
        var health = e.getAttribute(Attributes.MAX_HEALTH);
        if (health == null) return null;
        for (AttributeModifier m : health.getModifiers()) if (m.id().getNamespace().equals(RallyOfTheGuard.MOD_ID) && m.id().getPath().startsWith(PATH)) return m;
        return null;
    }

    /** Both sides. */
    @Nullable
    public static Worn of(LivingEntity e) {
        AttributeModifier m = find(e);
        if (m == null) return null;
        String[] p = m.id().getPath().split("/");
        try {
            return new Worn(Culture.valueOf(p[1].toUpperCase(Locale.ROOT)), Math.clamp(Integer.parseInt(p[2]), 0, 2), Mark.valueOf(p[3].toUpperCase(Locale.ROOT)));
        } catch (RuntimeException x) {
            return null; // written by a newer version
        }
    }
}
