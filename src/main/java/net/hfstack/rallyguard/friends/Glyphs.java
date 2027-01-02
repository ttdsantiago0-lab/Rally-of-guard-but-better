package net.hfstack.rallyguard.friends;

import com.mojang.logging.LogUtils;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.faction.WarBeasts;
import net.hfstack.rallyguard.power.Sides;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.slf4j.Logger;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

/**
 * 2027-01-01 (David: "¿los magos de Ars Nouveau pueden usar todo tipo de glifos?"). What each glyph of Ars Nouveau, or of any
 * addon, is for in a guard's hands. Read from the glyph itself: the tags its author declared (Ars Conflux), what its class
 * implements (damage, potion) and what its code touches (blocks, items, summons); a short table corrects the few that
 * mislead. And, while a guard's spell resolves, the two promises are kept glyph by glyph: no harm to its own side, no
 * block changed - whatever form carried it there.
 */
public final class Glyphs {
    private static final Logger LOG = LogUtils.getLogger();

    /** FORM and AUGMENT; CARRY passes the spell on (linger, orbit, wall, delay, propagators, filters); the rest say what it does. */
    public enum Kind {
        FORM, AUGMENT, CARRY, HARM, SUPPORT, MOVE, SUMMON, REFUSED, UNKNOWN
    }

    private static final Set<String> CARRY = Set.of("linger", "wall", "burst", "orbit", "delay", "reset", "chaining", "reverse_direction", "momentum");
    /** Breaks, places or moves blocks, moves items, opens menus, or only makes sense in a player's hands. */
    private static final Set<String> REFUSED = Set.of("name", "craft", "ender_chest", "interact", "pickup", "toss", "wololo", "rotate", "rune", "ride", "discard_effect", "discard", "select_effect", "anchor_effect",
            "enlarge_effect", "sustain_effect", "effect_convergence", "effect_geometrize", "effect_conjure_blight", "conjure_voxel_effect", "redstone_signal", "insert", "telefeast", "pack", "carve", "polish", "press", "fuse", "whirl", "apply", "feed", "resize",
            "place_block", "phantom_block", "prestidigitation", "exchange", "break", "animate_block", "summon_steed", "summon_decoy", "mist", "grow", "ender_inventory");
    private static final Set<String> SUPPORT = Set.of("heal", "dispel", "infuse", "slowfall", "glide", "bounce", "invisibility", "sense_magic", "light", "bubble_shield", "life_link", "cauterize", "rewind", "conjure_arcane_shield_effect");
    private static final Set<String> HARM = Set.of("harm", "launch", "knockback", "gust", "pull", "gravity", "wind_shear", "wind_burst", "windburst", "bubble", "freeze", "cold_snap", "ignite", "flare", "lightning", "fangs", "firework", "explosion", "snare", "hex", "wither",
            "charm", "rage", "envenom", "spores", "oxidize", "geyser", "slipper", "zero_gravity_effect", "push_effect", "effect_beam", "obliterate", "flatten", "phantom", "conjure_water", "crush", "cut", "nullify_defense");
    private static final Set<String> MOVE = Set.of("blink", "leap");
    /** Harmful ones that, aimed at oneself, act around the caster. */
    static final Set<String> AROUND = Set.of("fangs", "windburst", "wind_burst", "explosion", "lightning", "firework");
    private static final Set<String> HEALS = Set.of("heal", "rewind", "cataclysm_nouveau:lava_absorption");
    /** Forms a guard has no way to aim: a marker for staves, and the two that only ever find a block. */
    private static final Set<String> LAME = Set.of("temporal_context_form", "overhead");

    private static final Map<String, Kind> KINDS = new HashMap<>();
    private static final Map<String, Boolean> BLOCKS = new HashMap<>();
    private static Map<?, ?> registry;
    private static Class<?> augment, form, damage, potion, filter;
    private static Method tags, name;

    static void look() throws ReflectiveOperationException {
        if (registry != null) return;
        String p = "com.hollingsworth.arsnouveau.api.spell.";
        augment = Class.forName(p + "AbstractAugment");
        form = Class.forName(p + "AbstractCastMethod");
        damage = Class.forName(p + "IDamageEffect");
        potion = Class.forName(p + "IPotionEffect");
        name = Class.forName(p + "AbstractSpellPart").getMethod("getRegistryName");
        try {
            filter = Class.forName("com.hollingsworth.arsnouveau.api.spell.IFilter");
        } catch (ClassNotFoundException e) {
            filter = null;
        }
        try {
            tags = Class.forName("dev.arsconflux.api.glyph.GlyphAbilities").getMethod("get", ResourceLocation.class);
        } catch (ClassNotFoundException e) {
            tags = null; // without Ars Conflux, what the glyph does has to do
        }
        registry = (Map<?, ?>) Class.forName("com.hollingsworth.arsnouveau.api.registry.GlyphRegistry").getMethod("getSpellpartMap").invoke(null);
        listen();
    }

    /** "harm" for Ars Nouveau's own, "ars_elemental:spark" for the others. */
    static String key(ResourceLocation id) {
        String s = id.getPath().startsWith("glyph_") ? id.getPath().substring(6) : id.getPath();
        return id.getNamespace().equals("ars_nouveau") ? s : id.getNamespace() + ":" + s;
    }

    static String bare(String key) {
        return key.substring(key.indexOf(':') + 1);
    }

    @Nullable
    static Object part(String key) throws ReflectiveOperationException {
        look();
        int i = key.indexOf(':');
        String ns = i < 0 ? "ars_nouveau" : key.substring(0, i), path = key.substring(i + 1);
        Object part = registry.get(ResourceLocation.fromNamespaceAndPath(ns, "glyph_" + path));
        if (part == null) part = registry.get(ResourceLocation.fromNamespaceAndPath(ns, path));
        if (part == null && ns.equals("any")) for (Map.Entry<?, ?> e : registry.entrySet()) if (bare(key((ResourceLocation) e.getKey())).equals(path)) return e.getValue(); // the self-test's shortcut
        return part;
    }

    public static Kind kind(String key) {
        Kind k = KINDS.get(key);
        if (k == null) {
            try {
                Object part = part(key);
                k = part == null ? Kind.UNKNOWN : read(key, part);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                k = Kind.UNKNOWN;
            }
            KINDS.put(key, k);
        }
        return k;
    }

    private static Kind read(String key, Object part) throws ReflectiveOperationException {
        String s = bare(key);
        Set<String> says = new java.util.HashSet<>(); // what its author says it is for
        if (tags != null) for (Object t : (Set<?>) tags.invoke(null, (ResourceLocation) name.invoke(part))) says.add(((ResourceLocation) t).getPath());
        if (augment.isInstance(part)) return says.contains("attack") ? Kind.HARM : Kind.AUGMENT; // Cataclysm & Nouveau's missiles: an augment that turns the projectile into something else
        if (form.isInstance(part)) return LAME.contains(s) ? Kind.REFUSED : Kind.FORM;
        if (filter != null && filter.isInstance(part) || s.startsWith("propagat") || s.startsWith("filter") || s.endsWith("_filter") || s.startsWith("contingency") || CARRY.contains(s)) return Kind.CARRY;
        if (REFUSED.contains(s)) return Kind.REFUSED;
        if (SUPPORT.contains(s)) return Kind.SUPPORT;
        if (MOVE.contains(s)) return Kind.MOVE;
        if (HARM.contains(s)) return Kind.HARM;
        if (!says.isEmpty()) {
            if (says.contains("player_only")) return Kind.REFUSED;
            if (says.contains("summoning")) return Kind.SUMMON;
            if (says.contains("attack") || says.contains("control")) return Kind.HARM;
            if (says.contains("healing") || says.contains("defense") || says.contains("receiver_ally") || says.contains("receiver_self")) return Kind.SUPPORT;
        }
        if (s.startsWith("summon") || touches(part, "summonLivingEntity")) return Kind.SUMMON;
        if (damage.isInstance(part) || potion.isInstance(part)) return Kind.HARM;
        if (changes(key, part) || touches(part, "ItemEntity", "InventoryManager", "IItemHandler")) return Kind.REFUSED;
        return Kind.UNKNOWN;
    }

    /** Whether this glyph's code can change, drop or carry off a block: when it can, a guard's never acts on one. */
    private static boolean changes(String key, Object part) {
        return BLOCKS.computeIfAbsent(key, k -> touches(part, "setBlock", "destroyBlock", "placeBlock", "attemptPlace", "BlockUtil", "FallingBlock", "canBlockBeHarvested", "BoneMeal"));
    }

    /** Whether the code of the glyph names any of these. */
    private static boolean touches(Object part, String... words) {
        Class<?> c = part.getClass();
        try (InputStream in = c.getResourceAsStream(c.getSimpleName() + ".class")) {
            if (in == null) return true; // can't tell: the careful answer
            String code = new String(in.readAllBytes(), StandardCharsets.ISO_8859_1);
            for (String w : words) if (code.contains(w)) return true;
            return false;
        } catch (java.io.IOException e) {
            return true;
        }
    }

    static boolean heals(String key) {
        return HEALS.contains(key);
    }

    /** For the self-test: every glyph there is, by mod and by what a guard makes of it. */
    public static Map<String, Map<Kind, List<String>>> table() {
        Map<String, Map<Kind, List<String>>> out = new TreeMap<>();
        try {
            look();
            registry.keySet().stream().map(o -> (ResourceLocation) o).sorted().forEach(id -> out.computeIfAbsent(id.getNamespace(), n -> new java.util.EnumMap<>(Kind.class)).computeIfAbsent(kind(key(id)), k -> new java.util.ArrayList<>()).add(bare(key(id))));
        } catch (ReflectiveOperationException e) {
            LOG.warn("[rallyguard] glyphs: {}", e.toString());
        }
        return out;
    }

    // ==== While it resolves ====

    /** Whose spell is acting right now: what it brings into the world is of that side. */
    record Cast(Guard by, UUID owner) {
    }

    @Nullable
    private static Cast now;
    private static final String SPELL = "rallyguard:spellOf";
    private static Field world, shooter, hit, effect;
    public static int spared, still;

    @SuppressWarnings("unchecked")
    private static void listen() throws ReflectiveOperationException {
        String p = "com.hollingsworth.arsnouveau.api.event.EffectResolveEvent";
        Class<?> base = Class.forName(p);
        world = base.getField("world");
        shooter = base.getField("shooter");
        hit = base.getField("rayTraceResult");
        effect = base.getField("resolveEffect");
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, false, (Class<Event>) Class.forName(p + "$Pre"), Glyphs::before);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, (Class<Event>) Class.forName(p + "$Post"), e -> now = null);
    }

    static void begin(Guard g, UUID owner) {
        now = new Cast(g, owner);
    }

    static void end() {
        now = null;
    }

    private static void before(Event event) {
        now = null;
        try {
            if (!(shooter.get(event) instanceof Guard g) || !(world.get(event) instanceof ServerLevel level)) return;
            UUID owner = GuardOwnership.getOwner(g);
            if (owner == null) return;
            Object part = effect.get(event);
            String key = key((ResourceLocation) name.invoke(part));
            Kind k = kind(key);
            HitResult at = (HitResult) hit.get(event);
            boolean no = k == Kind.REFUSED;
            if (!no && at instanceof BlockHitResult && k != Kind.SUMMON && k != Kind.MOVE && k != Kind.CARRY && changes(key, part)) {
                no = true;
                still++;
            }
            if (!no && at instanceof EntityHitResult e && e.getEntity() instanceof LivingEntity who) {
                boolean friend = who == g || Sides.friend(level, owner, who);
                if (friend && (k == Kind.HARM || k == Kind.UNKNOWN)) no = !(who == g && (AROUND.contains(key) || key.startsWith("cataclysm_nouveau:")));
                else if (!friend && k == Kind.SUPPORT && !(key.equals("heal") && who.isInvertedHealAndHarm()) && !key.equals("dispel") && Sides.foe(level, owner, who)) no = true;
                if (friend && no) spared++;
            }
            if (!no && SUMMONS.containsKey(key)) { // the mod only lets players summon
                bring(level, g, owner, SUMMONS.get(key), at.getLocation());
                no = true;
            }
            if (no) ((ICancellableEvent) event).setCanceled(true);
            else now = new Cast(g, owner);
        } catch (ReflectiveOperationException e) {
            LOG.warn("[rallyguard] a guard's glyph could not be read: {}", e.toString());
        }
    }

    private static final Map<String, Object[]> SUMMONS = Map.of("summon_wolves", new Object[]{"ars_nouveau:summon_wolf", 2}, "summon_vex", new Object[]{"ars_nouveau:ally_vex", 3}, "summon_undead", new Object[]{"ars_nouveau:summon_skeleton", 3},
            "ars_elemental:summon_bee", new Object[]{"ars_elemental:summon_bee", 3}, "ars_elemental:summon_slime", new Object[]{"ars_elemental:summon_slime", 3});
    private static final int STAYS = 800;

    /** The same creatures the glyph would bring for a player, on the mage's side, for as long as they last. */
    private static void bring(ServerLevel level, Guard g, UUID owner, Object[] what, net.minecraft.world.phys.Vec3 at) throws ReflectiveOperationException {
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse((String) what[0])).orElse(null);
        if (type == null) return;
        Class<?> summon = Class.forName("com.hollingsworth.arsnouveau.api.entity.ISummon");
        for (int i = 0; i < (int) what[1]; i++) {
            if (!(type.create(level) instanceof Mob m)) return;
            double a = Math.PI * 2.0D * i / (int) what[1];
            m.moveTo(at.x + Math.cos(a) * 0.7D, at.y + 0.1D, at.z + Math.sin(a) * 0.7D, g.getYRot(), 0.0F);
            if (!level.noCollision(m)) m.setPos(g.position());
            if (summon.isInstance(m)) {
                summon.getMethod("setTicksLeft", int.class).invoke(m, STAYS);
                summon.getMethod("setOwnerID", UUID.class).invoke(m, owner);
            }
            if (m instanceof net.minecraft.world.entity.monster.AbstractSkeleton) m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
            WarBeasts.adopt(m, owner, g.getUUID(), STAYS);
            level.addFreshEntity(m);
            if (g.getTarget() != null) m.setTarget(g.getTarget());
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, m.getX(), m.getY(0.5D), m.getZ(), 8, 0.3D, 0.3D, 0.3D, 0.02D);
        }
    }

    /** Whoever the spell brings fights for the caster's side; whatever it throws or leaves knows whose it is. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onJoin(EntityJoinLevelEvent event) {
        if (now == null || event.getLevel().isClientSide() || event.getEntity() instanceof Guard) return;
        Entity e = event.getEntity();
        if (e instanceof Mob m) {
            if (WarBeasts.owner(m) == null) WarBeasts.adopt(m, now.owner, now.by.getUUID(), 1200);
        } else e.getPersistentData().putUUID(SPELL, now.owner);
    }

    /** The side of a spell's own thing, if a guard of ours cast it. */
    @Nullable
    static UUID owner(@Nullable Entity e) {
        return e != null && e.getPersistentData().hasUUID(SPELL) ? e.getPersistentData().getUUID(SPELL) : null;
    }

    @SubscribeEvent
    public void onDetonate(net.neoforged.neoforge.event.level.ExplosionEvent.Detonate event) {
        if (spell(event.getExplosion())) event.getAffectedBlocks().clear();
    }

    /** A blast out of a guard's spell: it hurts, it does not dig. {@code mixin/compat/CraterMixin} asks too. */
    public static boolean spell(net.minecraft.world.level.Explosion x) {
        return now != null || owner(x.getDirectSourceEntity()) != null || x.getIndirectSourceEntity() instanceof Guard g && Mage.casting(g);
    }

    @SubscribeEvent
    public void onGrief(net.neoforged.neoforge.event.entity.EntityMobGriefingEvent event) {
        if (owner(event.getEntity()) != null) event.setCanGrief(false);
    }

    @SubscribeEvent
    public void onTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        now = null;
    }
}
