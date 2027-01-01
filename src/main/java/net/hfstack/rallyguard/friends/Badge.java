package net.hfstack.rallyguard.friends;

import net.hfstack.rallyguard.RallyOfTheGuard;
import net.hfstack.rallyguard.contract.VeterancyRegistry;
import net.hfstack.rallyguard.power.Powers;
import net.hfstack.rallyguard.veterancy.RareTrait;
import net.hfstack.rallyguard.veterancy.Trait;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.Locale;

/**
 * 2027-01-01 (David: "que veteranos o roles especiales como el sniper tengan su distinción"): what a uniform says about who wears
 * it - rank, trade and medals. Carried like {@code faction/Look}, in the name of a health modifier of zero, which the game already
 * sends to everybody who sees the guard. Drawn by {@code client/Tailor}.
 */
public record Badge(int rank, Trade trade, int medals, boolean captain) {
    public enum Trade {NONE, SNIPER, ENGINEER, NECROMANCER, MAGE, MEDIC, BOMBER, GUNNER, RIDER, SHIELD, ARCHER, SWORD, INSTRUCTOR}

    public static final Badge PLAIN = new Badge(0, Trade.NONE, 0, false);
    private static final String PATH = "badge/";

    /** Server side: what this guard has earned. */
    static Badge earned(Guard g, boolean captain) {
        int rank = Veterancy.rank(g);
        VeterancyRegistry.Record r = Veterancy.record(g);
        Powers.Role role = Powers.role(g);
        boolean shoots = role == Powers.Role.ARCHER || role == Powers.Role.RIDER;
        Trade t = shoots && (Veterancy.hasRare(g, RareTrait.ELITE_MARKSMAN) || Veterancy.has(g, Trait.MARKSMAN)) ? Trade.SNIPER
                : role == Powers.Role.SWORD && Veterancy.hasRare(g, RareTrait.INSTRUCTOR) ? Trade.INSTRUCTOR : Trade.valueOf(role.name());
        int kills = r == null ? 0 : r.killsMelee + r.killsRanged + r.killsGun;
        int medals = (r == null ? 0 : Math.min(3, r.rareTraits.size())) + (kills >= 10 ? 1 : 0) + (kills >= 50 ? 1 : 0) + (r != null && r.battles >= 10 ? 1 : 0);
        return new Badge(rank, t, medals, captain);
    }

    private String path() {
        return PATH + rank + "/" + trade.name().toLowerCase(Locale.ROOT) + "/" + medals + "/" + (captain ? 1 : 0);
    }

    static void pin(LivingEntity e, Badge b) {
        AttributeModifier had = find(e);
        if (had != null && had.id().getPath().equals(b.path())) return;
        var health = e.getAttribute(Attributes.MAX_HEALTH);
        if (health == null) return;
        if (had != null) health.removeModifier(had.id());
        health.addPermanentModifier(new AttributeModifier(ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, b.path()), 0.0D, AttributeModifier.Operation.ADD_VALUE));
    }

    @Nullable
    private static AttributeModifier find(LivingEntity e) {
        var health = e.getAttribute(Attributes.MAX_HEALTH);
        if (health == null) return null;
        for (AttributeModifier m : health.getModifiers()) if (m.id().getNamespace().equals(RallyOfTheGuard.MOD_ID) && m.id().getPath().startsWith(PATH)) return m;
        return null;
    }

    /** Both sides; {@link #PLAIN} for who has none. */
    public static Badge of(LivingEntity e) {
        AttributeModifier m = find(e);
        if (m == null) return PLAIN;
        String[] p = m.id().getPath().split("/");
        try {
            return new Badge(Math.clamp(Integer.parseInt(p[1]), 0, 5), Trade.valueOf(p[2].toUpperCase(Locale.ROOT)), Math.clamp(Integer.parseInt(p[3]), 0, 6), p[4].equals("1"));
        } catch (RuntimeException x) {
            return PLAIN;
        }
    }
}
