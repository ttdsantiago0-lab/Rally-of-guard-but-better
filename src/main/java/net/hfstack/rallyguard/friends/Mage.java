package net.hfstack.rallyguard.friends;

import com.mojang.logging.LogUtils;
import net.hfstack.rallyguard.campaign.Kit;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.slf4j.Logger;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 2026-12-30 (D-0026, first role: the mage): an owned guard holding an Ars Nouveau caster (spell book, caster tome...) in
 * either hand casts the spell written in it - the item is the role, no button. The mod's own path for living casters is
 * used ({@code EntitySpellResolver} + {@code SpellContext} + {@code LivingCaster}, 5.11.4, read with javap), by
 * reflection, only when it is installed.
 * <ul>
 *     <li>SUPPORT: a spell with Heal, Dispel or Shield-like glyphs goes to the most wounded friend under 70 % health;</li>
 *     <li>ATTACK: any other spell goes to the guard's target, 4-24 blocks away and in sight, never with a friend near the
 *     line or within {@link #SAFETY} blocks of the target.</li>
 * </ul>
 * The pause grows with the spell's own mana cost and shrinks with the guard's rank. Block-changing glyphs are refused.
 */
public final class Mage {
    private static final Logger LOG = LogUtils.getLogger();
    static final double RANGE = 24.0D, SAFETY = 3.0D;
    private static final Map<Guard, Long> NEXT = new WeakHashMap<>();
    private static final java.util.Set<String> SUPPORT = java.util.Set.of("glyph_heal", "glyph_dispel", "glyph_infuse", "glyph_bubble");
    /** Glyphs that edit the world, move items or people between places, or summon: a guard never casts them. */
    private static final java.util.Set<String> REFUSED = java.util.Set.of("glyph_break", "glyph_explosion", "glyph_exchange", "glyph_place_block",
            "glyph_smelt", "glyph_fell", "glyph_harvest", "glyph_craft", "glyph_ender_chest", "glyph_conjure_water", "glyph_evaporate",
            "glyph_crush", "glyph_cut", "glyph_intangible", "glyph_name", "glyph_rune", "glyph_wololo", "glyph_animate_block");

    private static boolean looked;
    private static Method casterFrom, casterSpell, spellEmpty, spellCost, spellIds, livingFrom, cast, onHit;
    static int casts;
    private static Constructor<?> context, resolver;

    static boolean available() {
        if (!looked) {
            looked = true;
            try {
                if (ModList.get().isLoaded("ars_nouveau")) {
                    String p = "com.hollingsworth.arsnouveau.api.";
                    Class<?> spell = Class.forName(p + "spell.Spell"), ctx = Class.forName(p + "spell.SpellContext");
                    Class<?> wrapped = Class.forName(p + "spell.wrapped_caster.IWrappedCaster");
                    casterFrom = Class.forName(p + "registry.SpellCasterRegistry").getMethod("from", ItemStack.class);
                    casterSpell = Class.forName(p + "spell.AbstractCaster").getMethod("getSpell");
                    spellEmpty = spell.getMethod("isEmpty");
                    spellCost = spell.getMethod("getCost");
                    spellIds = spell.getMethod("serializeRecipe");
                    livingFrom = Class.forName(p + "spell.wrapped_caster.LivingCaster").getMethod("from", LivingEntity.class);
                    context = ctx.getConstructor(Level.class, spell, LivingEntity.class, wrapped);
                    resolver = Class.forName(p + "spell.EntitySpellResolver").getConstructor(ctx);
                    onHit = Class.forName(p + "spell.SpellResolver").getMethod("onResolveEffect", Level.class, net.minecraft.world.phys.HitResult.class);
                    cast = Class.forName(p + "spell.SpellResolver").getMethod("onCast", ItemStack.class, Level.class);
                    LOG.info("[rallyguard] Ars Nouveau found: a guard with a spell book casts the spell written in it");
                }
            } catch (ReflectiveOperationException | LinkageError e) {
                cast = null;
                LOG.warn("[rallyguard] Ars Nouveau found but its spell classes changed: guards don't cast ({})", e.toString());
            }
        }
        return cast != null && RallyConfig.on(RallyConfig.MAGE);
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 10 != 3 || !available()) return;
        long now = level.getGameTime();
        for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) {
            if (g.isAlive() && now >= NEXT.getOrDefault(g, 0L)) think(level, g);
        }
    }

    public static boolean book(Guard g) {
        return casterIn(g.getMainHandItem()) || casterIn(g.getOffhandItem());
    }

    /** 2026-12-31 (/poder): one cast now, whatever its pause. */
    public static void burst(ServerLevel level, Guard g) {
        NEXT.remove(g);
        think(level, g);
    }

    /** Casts once if there is a reason to; whether it did. */
    static boolean think(ServerLevel level, Guard g) {
        ItemStack book = casterIn(g.getMainHandItem()) ? g.getMainHandItem() : casterIn(g.getOffhandItem()) ? g.getOffhandItem() : ItemStack.EMPTY;
        UUID owner = GuardOwnership.getOwner(g);
        if (book.isEmpty() || owner == null || !available()) return false;
        try {
            Object spell = casterSpell.invoke(casterFrom.invoke(null, book));
            if (spell == null || (boolean) spellEmpty.invoke(spell)) return repertoire(level, g, owner); // nothing written: what it knows
            boolean support = false;
            for (Object id : (List<?>) spellIds.invoke(spell)) {
                String glyph = ((ResourceLocation) id).getPath();
                if (REFUSED.contains(glyph)) return false;
                support |= SUPPORT.contains(glyph);
            }
            LivingEntity at = support ? wounded(level, g, owner) : target(level, g, owner);
            if (at == null) return false;
            if (at == g) g.setXRot(80.0F); // a self-heal thrown at its own feet
            else g.lookAt(EntityAnchorArgument.Anchor.EYES, at.getBoundingBox().getCenter());
            Object made = resolver.newInstance(context.newInstance(level, spell, g, livingFrom.invoke(null, g)));
            boolean done;
            if (support) { // straight on the friend: the projectile would pass through it, like any friendly shot does here
                onHit.invoke(made, level, new net.minecraft.world.phys.EntityHitResult(at));
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, at.getX(), at.getY(0.6D), at.getZ(), 8, 0.4D, 0.5D, 0.4D, 0.0D);
                done = true;
            } else done = (boolean) cast.invoke(made, book, level);
            casts++;
            g.swing(book == g.getMainHandItem() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
            int cost = (int) spellCost.invoke(spell);
            double pause = Math.max(40.0D, Math.min(400.0D, 40.0D + cost * 0.6D)) * Math.max(0.5D, 1.0D - 0.1D * Veterancy.rank(g));
            NEXT.put(g, level.getGameTime() + (long) pause);
            return done;
        } catch (ReflectiveOperationException e) {
            LOG.warn("[rallyguard] a guard's spell failed, mages are off until restart: {}", String.valueOf(e.getCause() == null ? e : e.getCause()));
            cast = null;
            return false;
        }
    }

    // ==== What they know by themselves (2027-01-01, David: "que los magos realmente puedan utilizar los hechizos de Ars de manera divertida") ====

    /** School, rank from which it is known, its glyphs. None of them changes a block; real glyphs, with the mod's own colours and rules. */
    private record Known(net.hfstack.rallyguard.power.Schools.School school, int rank, String name, String... glyphs) {
    }

    private static final List<Known> KNOWN = List.of(
            new Known(net.hfstack.rallyguard.power.Schools.School.ARCANE, 0, "missile", "projectile", "harm", "amplify"),
            new Known(net.hfstack.rallyguard.power.Schools.School.ARCANE, 2, "volley", "projectile", "split", "split", "harm", "hex"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FIRE, 0, "flare", "projectile", "harm", "ignite", "flare"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FIRE, 2, "volcano", "projectile", "launch", "ignite", "delay", "flare", "aoe"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FROST, 0, "shard", "projectile", "freeze", "cold_snap"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FROST, 2, "prison", "projectile", "snare", "freeze", "cold_snap", "amplify"),
            new Known(net.hfstack.rallyguard.power.Schools.School.STORM, 0, "gust", "projectile", "launch", "amplify", "wind_shear"),
            new Known(net.hfstack.rallyguard.power.Schools.School.STORM, 2, "thunder", "projectile", "snare", "delay", "lightning"),
            new Known(net.hfstack.rallyguard.power.Schools.School.EARTH, 0, "stone", "projectile", "harm", "gust"),
            new Known(net.hfstack.rallyguard.power.Schools.School.EARTH, 2, "fall", "projectile", "launch", "amplify", "delay", "gravity", "harm"),
            new Known(net.hfstack.rallyguard.power.Schools.School.EARTH, 3, "fangs", "projectile", "fangs", "amplify"),
            // 2027-01-01: what Ars Elemental and Cataclysm & Nouveau teach, when they are there
            new Known(net.hfstack.rallyguard.power.Schools.School.ARCANE, 1, "seeker", "ars_elemental:homing_projectile", "harm", "amplify", "amplify"),
            new Known(net.hfstack.rallyguard.power.Schools.School.ARCANE, 3, "rune", "projectile", "cataclysm_nouveau:void_rune"),
            new Known(net.hfstack.rallyguard.power.Schools.School.ARCANE, 4, "phantom", "projectile", "cataclysm_nouveau:phantom_arrow"),
            new Known(net.hfstack.rallyguard.power.Schools.School.ARCANE, 5, "abyss", "projectile", "cataclysm_nouveau:abyss_orb_array"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FIRE, 1, "sear", "projectile", "ignite", "ars_elemental:conflagrate"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FIRE, 3, "jet", "projectile", "cataclysm_nouveau:flame_jet"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FIRE, 4, "ignis", "projectile", "cataclysm_nouveau:ignis_fireball"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FIRE, 5, "rings", "projectile", "cataclysm_nouveau:flame_ring"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FROST, 1, "squirt", "projectile", "ars_elemental:water_jet"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FROST, 3, "spear", "projectile", "cataclysm_nouveau:water_spear"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FROST, 4, "wave", "projectile", "cataclysm_nouveau:wave"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FROST, 5, "tentacle", "projectile", "cataclysm_nouveau:tidal_tentacle"),
            new Known(net.hfstack.rallyguard.power.Schools.School.STORM, 1, "spark", "projectile", "ars_elemental:spark", "amplify"),
            new Known(net.hfstack.rallyguard.power.Schools.School.STORM, 3, "javelin", "projectile", "cataclysm_nouveau:lightning_spear"),
            new Known(net.hfstack.rallyguard.power.Schools.School.STORM, 4, "serpents", "projectile", "cataclysm_nouveau:storm_serpent"),
            new Known(net.hfstack.rallyguard.power.Schools.School.STORM, 5, "tempest", "projectile", "cataclysm_nouveau:lightning_storm"),
            new Known(net.hfstack.rallyguard.power.Schools.School.EARTH, 1, "spike", "projectile", "ars_elemental:spike"),
            new Known(net.hfstack.rallyguard.power.Schools.School.EARTH, 3, "amethyst", "projectile", "cataclysm_nouveau:amethyst_cluster"),
            new Known(net.hfstack.rallyguard.power.Schools.School.EARTH, 4, "stele", "projectile", "cataclysm_nouveau:desert_stele"),
            new Known(net.hfstack.rallyguard.power.Schools.School.EARTH, 5, "steles", "projectile", "cataclysm_nouveau:desert_stele_array"),
            new Known(net.hfstack.rallyguard.power.Schools.School.LIFE, 2, "ward", "projectile", "ars_elemental:bubble_shield"),
            new Known(net.hfstack.rallyguard.power.Schools.School.LIFE, 0, "mend", "projectile", "heal", "amplify"));

    /** Whether the mods its glyphs come from are installed. */
    private static boolean taught(Known k) {
        for (String s : k.glyphs) if (s.contains(":") && !net.neoforged.fml.ModList.get().isLoaded(s.substring(0, s.indexOf(':')))) return false;
        return !MISSING.contains(k.name);
    }

    private static final java.util.Set<String> MISSING = new java.util.HashSet<>();

    private static boolean supports(Known k) {
        return k.name.equals("mend") || k.name.equals("ward");
    }

    private static Method glyph;
    private static Constructor<?> written;
    public static final java.util.Set<String> USED = new java.util.TreeSet<>();

    public static boolean knows() {
        return available() && RallyConfig.on(RallyConfig.ARS_REPERTOIRE);
    }

    /** Real spells of its school, the last it learnt more often; a friend's wounds first for a mage of life. */
    public static boolean repertoire(ServerLevel level, Guard g, UUID owner) {
        if (!knows()) return false;
        var school = net.hfstack.rallyguard.power.Schools.of(g);
        int rank = Veterancy.rank(g);
        List<Known> mine = KNOWN.stream().filter(k -> k.school == school && k.rank <= rank && taught(k)).sorted(java.util.Comparator.comparingInt(Known::rank)).toList();
        if (mine.isEmpty()) return false;
        Known k = mine.size() > 1 && level.random.nextInt(5) < 2 ? mine.getFirst() : mine.get(mine.size() - 1 - (mine.size() > 2 ? level.random.nextInt(Math.min(3, mine.size() - 1)) : 0));
        if (school == net.hfstack.rallyguard.power.Schools.School.LIFE && mine.size() > 1 && wounded(level, g, owner) == null) return false;
        return speak(level, g, owner, k);
    }

    public static List<String> names() {
        return KNOWN.stream().filter(Mage::taught).map(Known::name).toList();
    }

    public static boolean speak(ServerLevel level, Guard g, UUID owner, String name) {
        return KNOWN.stream().filter(k -> k.name.equals(name)).findFirst().map(k -> knows() && speak(level, g, owner, k)).orElse(false);
    }

    private static boolean speak(ServerLevel level, Guard g, UUID owner, Known k) {
        try {
            if (glyph == null) {
                glyph = Class.forName("com.hollingsworth.arsnouveau.api.registry.GlyphRegistry").getMethod("getSpellPart", ResourceLocation.class);
                written = Class.forName("com.hollingsworth.arsnouveau.api.spell.Spell").getConstructor(List.class);
            }
            List<Object> parts = new java.util.ArrayList<>();
            for (String s : k.glyphs) {
                Object part = glyph.invoke(null, s.contains(":") ? ResourceLocation.fromNamespaceAndPath(s.substring(0, s.indexOf(':')), "glyph_" + s.substring(s.indexOf(':') + 1)) : ResourceLocation.fromNamespaceAndPath("ars_nouveau", "glyph_" + s));
                if (part == null) {
                    LOG.warn("[rallyguard] Ars Nouveau has no glyph {}", s);
                    MISSING.add(k.name);
                    return false; // another version: that one isn't there
                }
                parts.add(part);
            }
            boolean heals = supports(k), self = k.glyphs[0].equals("self");
            LivingEntity at = heals ? wounded(level, g, owner) : target(level, g, owner);
            if (at == null) return false;
            g.lookAt(EntityAnchorArgument.Anchor.EYES, at.getBoundingBox().getCenter());
            Object made = resolver.newInstance(context.newInstance(level, written.newInstance(parts), g, livingFrom.invoke(null, g)));
            if (heals) onHit.invoke(made, level, new net.minecraft.world.phys.EntityHitResult(at));
            else {
                net.hfstack.rallyguard.power.Arts.noFire(level, at.blockPosition(), 20);
                ItemStack book = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("ars_nouveau", "novice_spell_book")).getDefaultInstance();
                cast.invoke(made, book, level);
                FIRES.removeIf(f -> f.until < level.getGameTime());
                FIRES.add(new Fire(level, at.position(), owner, level.getGameTime() + 80L));
                for (int wait : new int[]{12, 30, 50}) Kit.later(level.getServer(), wait, () -> { // what burns the enemy doesn't burn ours
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, at.getBoundingBox().inflate(8.0D), e -> e.isOnFire() && friend(level, owner, e))) e.clearFire();
                });
            }
            casts++;
            USED.add(k.name);
            g.swing(InteractionHand.MAIN_HAND);
            net.hfstack.rallyguard.power.Techniques.sign(level, g, net.hfstack.rallyguard.power.Powers.text("ars." + k.name));
            NEXT.put(g, level.getGameTime() + (self ? 600L : 60L + 15L * k.glyphs.length - 8L * Veterancy.rank(g)));
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOG.warn("[rallyguard] the spell {} failed: {}", k.name, String.valueOf(e.getCause() == null ? e : e.getCause()));
            return false;
        }
    }

    private static boolean casterIn(ItemStack s) {
        return !s.isEmpty() && BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("ars_nouveau")
                && BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().matches(".*(spell_book|caster_tome)");
    }

    @Nullable
    private static LivingEntity wounded(ServerLevel level, Guard g, UUID owner) {
        LivingEntity best = null;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, g.getBoundingBox().inflate(16.0D),
                e -> e.isAlive() && friend(level, owner, e) && e.getHealth() < e.getMaxHealth() * 0.7F && !Duels.inDuel(e))) {
            if ((best == null || e.getHealth() / e.getMaxHealth() < best.getHealth() / best.getMaxHealth()) && (e == g || g.hasLineOfSight(e))) best = e;
        }
        return best;
    }

    @Nullable
    private static LivingEntity target(ServerLevel level, Guard g, UUID owner) {
        LivingEntity t = g.getTarget();
        if (t == null || !t.isAlive() || Duels.inDuel(g)) return null;
        double d = g.distanceTo(t);
        if (d < 4.0D || d > RANGE || !g.hasLineOfSight(t)) return null;
        net.minecraft.world.phys.Vec3 from = g.getEyePosition(), to = t.getBoundingBox().getCenter();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(from, to).inflate(SAFETY),
                e -> e != g && e.isAlive() && (friend(level, owner, e) || e instanceof AbstractVillager && !net.hfstack.rallyguard.compat.McaMobCompat.standIn(e)))) {
            if (e.distanceTo(t) < SAFETY || e.getBoundingBox().inflate(0.4D).clip(from, to).isPresent()) return null;
        }
        return t;
    }

    /** Where a spell of ours has just set fire to something. */
    private record Fire(ServerLevel level, net.minecraft.world.phys.Vec3 at, UUID owner, long until) {
    }

    private static final java.util.List<Fire> FIRES = new java.util.ArrayList<>();

    /** A spell that spreads spares the side of whoever cast it. */
    @SubscribeEvent
    public void onHurt(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (!FIRES.isEmpty() && event.getSource().getEntity() == null && (event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_FIRE) || event.getSource().getDirectEntity() != null && BuiltInRegistries.ENTITY_TYPE.getKey(event.getSource().getDirectEntity().getType()).getNamespace().equals("ars_nouveau")) && event.getEntity().level() instanceof ServerLevel l) for (Fire f : FIRES) {
            if (f.level != l || f.until < l.getGameTime() || f.at.distanceToSqr(event.getEntity().position()) > 100.0D || !friend(l, f.owner, event.getEntity())) continue;
            event.getEntity().clearFire();
            event.setCanceled(true);
            return;
        }
        if (!(event.getSource().getEntity() instanceof Guard g) || event.getSource().is(net.minecraft.world.damagesource.DamageTypes.MOB_ATTACK) || !NEXT.containsKey(g) || !(g.level() instanceof ServerLevel level)) return;
        UUID owner = GuardOwnership.getOwner(g);
        if (owner != null && event.getEntity() != g && friend(level, owner, event.getEntity())) event.setCanceled(true);
    }

    private static boolean friend(ServerLevel level, UUID owner, LivingEntity e) {
        UUID theirs = e instanceof Player p ? p.getUUID() : GuardOwnership.getOwner(e);
        return owner.equals(theirs) || WarRegistry.allied(level, owner, theirs);
    }

    /** Self-test: an Ars Nouveau novice book with Projectile + the given effect class, or empty when that isn't possible. */
    static ItemStack testBook(String effect) {
        try {
            String p = "com.hollingsworth.arsnouveau.";
            Class<?> part = Class.forName(p + "api.spell.AbstractSpellPart");
            Object parts = java.lang.reflect.Array.newInstance(part, 2);
            java.lang.reflect.Array.set(parts, 0, Class.forName(p + "common.spell.method.MethodProjectile").getField("INSTANCE").get(null));
            java.lang.reflect.Array.set(parts, 1, Class.forName(p + "common.spell.effect." + effect).getField("INSTANCE").get(null));
            Class<?> spell = Class.forName(p + "api.spell.Spell");
            Object made = spell.getConstructor(parts.getClass()).newInstance(parts);
            ItemStack book = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("ars_nouveau", "novice_spell_book")).getDefaultInstance();
            Class<?> caster = Class.forName(p + "api.spell.AbstractCaster");
            Object written = caster.getMethod("setSpell", spell).invoke(casterFrom.invoke(null, book), made);
            caster.getMethod("saveToStack", ItemStack.class).invoke(written, book);
            return book;
        } catch (ReflectiveOperationException e) {
            LOG.warn("[PACK] mage test book: {}", e.toString());
            return ItemStack.EMPTY;
        }
    }
}
