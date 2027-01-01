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
 * 2027-01-01: every spell written in the book counts, not only the chosen one. Each is read ({@link Glyphs}: what its glyphs
 * do; its form: how it goes out) and the moment picks: a cure for the hurt, blink or leap when somebody is on top, a helper
 * at the start of a fight, what spreads for a crowd, touch for whoever is close, projectiles for whoever is far. Never with
 * a friend on the line or within {@link #SAFETY} blocks of the target. The pause grows with the spell's own mana cost and
 * shrinks with the guard's rank. What breaks or places blocks, or moves items, is refused.
 */
public final class Mage {
    private static final Logger LOG = LogUtils.getLogger();
    static final double RANGE = 24.0D, SAFETY = 3.0D;
    private static final Map<Guard, Long> NEXT = new WeakHashMap<>();
    private static boolean looked;
    private static Method casterFrom, casterSpell, spellEmpty, spellCost, spellIds, livingFrom, cast, onHit, onEntity, onBlock, slots;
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
                    casterSpell = Class.forName(p + "spell.AbstractCaster").getMethod("getSpell", int.class);
                    slots = Class.forName(p + "spell.AbstractCaster").getMethod("getMaxSlots");
                    spellEmpty = spell.getMethod("isEmpty");
                    spellCost = spell.getMethod("getCost");
                    spellIds = spell.getMethod("serializeRecipe");
                    livingFrom = Class.forName(p + "spell.wrapped_caster.LivingCaster").getMethod("from", LivingEntity.class);
                    context = ctx.getConstructor(Level.class, spell, LivingEntity.class, wrapped);
                    resolver = Class.forName(p + "spell.EntitySpellResolver").getConstructor(ctx);
                    onHit = Class.forName(p + "spell.SpellResolver").getMethod("onResolveEffect", Level.class, net.minecraft.world.phys.HitResult.class);
                    onEntity = Class.forName(p + "spell.SpellResolver").getMethod("onCastOnEntity", ItemStack.class, net.minecraft.world.entity.Entity.class, InteractionHand.class);
                    onBlock = Class.forName(p + "spell.SpellResolver").getMethod("onCastOnBlock", net.minecraft.world.phys.BlockHitResult.class);
                    Glyphs.look();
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

    /** One spell of the book, read: how it goes out and what it is for. */
    private record Plan(int slot, Object spell, String form, List<String> glyphs, boolean harm, boolean support, boolean heal, boolean move, boolean summon, boolean area, boolean refused) {
        /** It acts where the caster stands. */
        boolean here() {
            return form.equals("self") || form.equals("underfoot");
        }

        String line() {
            return form + ">" + String.join("+", glyphs.subList(Math.min(1, glyphs.size()), glyphs.size()));
        }
    }

    private static final java.util.Set<String> AREA = java.util.Set.of("linger", "wall", "burst", "orbit", "aoe", "split", "chaining", "explosion", "firework", "cold_snap", "conflagrate", "flare", "discharge", "cavitate", "spores");
    /** What each mage's book says, read once: the written thing itself tells when it changed. */
    private record Shelf(Object caster, List<Plan> plans) {
    }

    private static final Map<Guard, Shelf> READ = new WeakHashMap<>();
    /** When each of a mage's slots may be used again. */
    private static final Map<Guard, Map<Integer, Long>> SLOTS = new WeakHashMap<>();
    /** Self-test and debugging: the last spell of each. */
    public static final Map<Guard, String> LAST = new WeakHashMap<>();

    public static boolean casting(Guard g) {
        return NEXT.containsKey(g);
    }

    private static Plan read(int slot, Object spell) throws ReflectiveOperationException {
        List<String> glyphs = new java.util.ArrayList<>();
        for (Object id : (List<?>) spellIds.invoke(spell)) glyphs.add(Glyphs.key((ResourceLocation) id));
        String form = "";
        boolean harm = false, support = false, heal = false, move = false, summon = false, area = false, refused = false;
        for (String s : glyphs) {
            area |= AREA.contains(Glyphs.bare(s));
            switch (Glyphs.kind(s)) {
                case FORM -> form = form.isEmpty() ? Glyphs.bare(s) : form;
                case HARM, UNKNOWN -> harm = true;
                case SUPPORT -> {
                    support = true;
                    heal |= Glyphs.heals(s);
                }
                case MOVE -> move = true;
                case SUMMON -> summon = true;
                case REFUSED -> refused = true;
                default -> {
                }
            }
        }
        if (form.equals("homing_projectile") && !refused) { // it goes for whoever is nearest, our own included: the mage aims it instead
            List<Object> parts = new java.util.ArrayList<>();
            for (String s : glyphs) parts.add(Glyphs.part(Glyphs.bare(s).equals("homing_projectile") ? "projectile" : s));
            if (!parts.contains(null)) spell = Class.forName("com.hollingsworth.arsnouveau.api.spell.Spell").getConstructor(List.class).newInstance(parts);
        }
        // thrown at somebody else, blink takes the caster to where it lands: a way into a fight, not out of one
        return new Plan(slot, spell, form, glyphs, harm, support, heal, move, summon, area, refused || form.isEmpty() || !harm && !support && !move && !summon);
    }

    /** Looks at every spell written in the book and casts the one the moment asks for; whether it did. */
    static boolean think(ServerLevel level, Guard g) {
        ItemStack book = casterIn(g.getMainHandItem()) ? g.getMainHandItem() : casterIn(g.getOffhandItem()) ? g.getOffhandItem() : ItemStack.EMPTY;
        UUID owner = GuardOwnership.getOwner(g);
        if (book.isEmpty() || owner == null || !available()) return false;
        try {
            Object caster = casterFrom.invoke(null, book);
            if (caster == null) return repertoire(level, g, owner);
            Shelf shelf = READ.get(g);
            if (shelf == null || shelf.caster != caster) {
                List<Plan> all = new java.util.ArrayList<>();
                for (int i = 0, n = Math.min(30, (int) slots.invoke(caster)); i < n; i++) {
                    Object spell = casterSpell.invoke(caster, i);
                    if (spell != null && !(boolean) spellEmpty.invoke(spell)) all.add(read(i, spell));
                }
                READ.put(g, shelf = new Shelf(caster, all));
                SLOTS.remove(g);
            }
            List<Plan> mine = shelf.plans;
            if (mine.isEmpty()) return repertoire(level, g, owner); // nothing written: what it knows
            long now = level.getGameTime();
            Map<Integer, Long> rest = SLOTS.computeIfAbsent(g, k -> new java.util.HashMap<>());
            Scene scene = scene(level, g, owner);
            Plan best = null;
            double top = 0.0D;
            for (Plan p : mine) {
                if (p.refused || now < rest.getOrDefault(p.slot, 0L)) continue;
                double worth = worth(level, g, owner, p, scene);
                if (worth > 0.0D) worth += level.random.nextInt(12);
                if (worth > top) {
                    top = worth;
                    best = p;
                }
            }
            return best != null && perform(level, g, owner, book, best, scene, rest);
        } catch (ReflectiveOperationException e) {
            LOG.warn("[rallyguard] a guard's spell failed, mages are off until restart: {}", String.valueOf(e.getCause() == null ? e : e.getCause()));
            cast = null;
            return false;
        } finally {
            Glyphs.end();
        }
    }

    /** What the mage sees: whom it fights and how far, who is hurt, who is on top of it, how many stand together. */
    private record Scene(@Nullable LivingEntity foe, double d, boolean clear, @Nullable LivingEntity hurt, @Nullable LivingEntity near, int crowd, int around) {
    }

    private static Scene scene(ServerLevel level, Guard g, UUID owner) {
        boolean duel = Duels.inDuel(g);
        LivingEntity t = duel || g.getTarget() == null || !g.getTarget().isAlive() || !g.hasLineOfSight(g.getTarget()) ? null : g.getTarget();
        List<LivingEntity> close = duel ? List.of() : net.hfstack.rallyguard.power.Sides.foes(level, owner, g.position(), 5.0D);
        LivingEntity near = close.stream().min(java.util.Comparator.comparingDouble(g::distanceToSqr)).orElse(null);
        if (t == null) t = near;
        return new Scene(t, t == null ? 99.0D : g.distanceTo(t), t != null && clear(level, g, owner, t), wounded(level, g, owner), near, t == null ? 0 : net.hfstack.rallyguard.power.Sides.foes(level, owner, t.position(), 5.0D).size(), close.size());
    }

    private static double reach(Plan p) {
        return switch (p.form) {
            case "touch" -> 3.2D;
            case "near_form" -> 2.6D;
            case "ray" -> 14.0D;
            case "pantomime" -> 8.0D;
            case "arc_projectile", "arc" -> 14.0D;
            case "missile" -> 18.0D;
            case "carian_phalanx" -> 14.0D;
            default -> RANGE;
        };
    }

    /** How much this spell is the one for now; 0, not at all. */
    private static double worth(ServerLevel level, Guard g, UUID owner, Plan p, Scene s) {
        boolean battle = s.foe != null;
        if (p.summon) return battle && s.d <= RANGE && net.hfstack.rallyguard.faction.WarBeasts.count(g.getUUID()) < 2 ? 75.0D : 0.0D;
        if (p.move) { // out from under somebody's blows; with harm in it, a leap into them is not for a mage
            if (!p.here()) return 0.0D;
            return s.near != null && g.distanceTo(s.near) < 4.0F ? 95.0D + (g.getHealth() < g.getMaxHealth() * 0.5F ? 10.0D : 0.0D) : 0.0D;
        }
        if (p.support && !p.harm) {
            if (p.heal) {
                LivingEntity who = p.form.equals("self") ? g.getHealth() < g.getMaxHealth() * 0.7F ? g : null : s.hurt;
                return who == null ? 0.0D : 90.0D + 20.0D * (1.0D - who.getHealth() / who.getMaxHealth());
            }
            if (p.glyphs.contains("dispel") || p.glyphs.contains("ars_elemental:cauterize")) return befriend(level, g, owner, p, s) == null ? 0.0D : 80.0D;
            return battle && s.d <= RANGE ? 55.0D : 0.0D; // a ward before the blows, once in a while
        }
        if (!battle) return 0.0D;
        double crowd = p.area && s.crowd >= 3 ? 30.0D : 0.0D;
        if (p.here()) {
            boolean acts = p.area || p.glyphs.stream().anyMatch(x -> Glyphs.AROUND.contains(x) || x.startsWith("cataclysm_nouveau:") || x.contains("propagat") || x.contains("chaining"));
            return acts && s.near != null ? 65.0D + 8.0D * s.around : 0.0D;
        }
        if (p.form.equals("nearby_allies")) return 0.0D; // harm on one's own
        if (p.form.equals("pantomime")) return 0.0D; // only ever finds a block
        if (p.form.equals("touch") || p.form.equals("near_form")) return s.d <= reach(p) ? 62.0D + crowd : s.d <= 9.0D ? 25.0D : 0.0D;
        if (p.form.equals("carian_phalanx")) return s.d <= reach(p) ? 58.0D : 0.0D; // they wait around the caster
        if (s.d > reach(p) || !s.clear) return 0.0D;
        if (s.d < 4.0D && (p.area || s.d < 2.0D && !p.form.equals("ray"))) return p.area ? 5.0D : 20.0D;
        return 50.0D + crowd;
    }

    /** Who a helping spell that isn't a cure goes to. */
    @Nullable
    private static LivingEntity befriend(ServerLevel level, Guard g, UUID owner, Plan p, Scene s) {
        boolean clean = p.glyphs.contains("dispel") || p.glyphs.contains("ars_elemental:cauterize");
        if (p.form.equals("self")) return clean && !ill(g) ? null : g;
        List<LivingEntity> ours = level.getEntitiesOfClass(LivingEntity.class, g.getBoundingBox().inflate(12.0D), e -> e.isAlive() && friend(level, owner, e) && !Duels.inDuel(e) && (e == g || g.hasLineOfSight(e)) && (clean ? ill(e) : e.getActiveEffects().isEmpty() || e == s.hurt));
        return ours.stream().min(java.util.Comparator.comparingDouble(e -> e.getHealth() / e.getMaxHealth() + (e == g ? 0.05D : 0.0D))).orElse(null);
    }

    private static boolean ill(LivingEntity e) {
        return e.getActiveEffects().stream().anyMatch(x -> x.getEffect().value().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL);
    }

    private static Object resolver(ServerLevel level, Guard g, Object spell) throws ReflectiveOperationException {
        return resolver.newInstance(context.newInstance(level, spell, g, livingFrom.invoke(null, g)));
    }

    private static boolean perform(ServerLevel level, Guard g, UUID owner, ItemStack book, Plan p, Scene s, Map<Integer, Long> rest) throws ReflectiveOperationException {
        InteractionHand hand = book == g.getMainHandItem() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        long now = level.getGameTime(), pause = 0L;
        boolean done;
        NEXT.putIfAbsent(g, now); // a mage from now on: its own blows are told apart from the first one
        Object made = resolver(level, g, p.spell);
        boolean helps = p.support && !p.harm;
        if (p.move) {
            Float away = escape(level, g, s.near);
            if (away == null) {
                rest.put(p.slot, now + 20L);
                return false; // cornered: another spell, next time round
            }
            g.setYRot(away);
            g.setYHeadRot(away);
            g.setYBodyRot(away);
            g.setXRot(-8.0F);
            Glyphs.begin(g, owner);
            done = (boolean) cast.invoke(made, book, level);
            g.hurtMarked = true;
            g.fallDistance = 0.0F;
            pause = 120L;
        } else if (helps) {
            LivingEntity at = p.heal ? p.form.equals("self") ? g : s.hurt : befriend(level, g, owner, p, s);
            if (at == null) {
                rest.put(p.slot, now + 60L);
                return false;
            }
            if (p.form.equals("nearby_allies")) { // its own idea of an ally doesn't know a guard's side
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, g.getBoundingBox().inflate(8.0D), e -> e != g && e.isAlive() && friend(level, owner, e))) onHit.invoke(resolver(level, g, p.spell), level, new net.minecraft.world.phys.EntityHitResult(e));
                done = true;
            } else if (p.here()) done = (boolean) cast.invoke(made, book, level);
            else {
                if (p.form.equals("touch") && at != g && g.distanceTo(at) > 3.5F) return step(g, at);
                if (at != g) g.lookAt(EntityAnchorArgument.Anchor.EYES, at.getBoundingBox().getCenter());
                onHit.invoke(made, level, new net.minecraft.world.phys.EntityHitResult(at)); // straight on the friend: a projectile would pass through it, like any friendly shot does here
                done = true;
            }
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, at.getX(), at.getY(0.6D), at.getZ(), 8, 0.4D, 0.5D, 0.4D, 0.0D);
            if (!p.heal) pause = 400L;
        } else {
            LivingEntity t = s.foe;
            net.minecraft.world.phys.Vec3 aim = t.getBoundingBox().getCenter();
            if (p.form.startsWith("arc")) aim = aim.add(0.0D, s.d * s.d * ARC, 0.0D); // it falls
            g.lookAt(EntityAnchorArgument.Anchor.EYES, aim);
            g.setYHeadRot(g.getYRot());
            net.hfstack.rallyguard.power.Arts.noFire(level, t.blockPosition(), 20);
            burns(level, owner, t);
            if (p.summon && !p.here() && !p.form.equals("carian_phalanx")) { // at its feet, whatever the form: nobody is called on top of the enemy
                net.minecraft.core.BlockPos below = g.blockPosition().relative(g.getDirection()).below();
                Glyphs.begin(g, owner);
                onHit.invoke(made, level, new net.minecraft.world.phys.BlockHitResult(below.getCenter().add(0.0D, 0.5D, 0.0D), net.minecraft.core.Direction.UP, below, false));
                done = true;
            } else if (p.form.equals("touch")) {
                if (s.d > reach(p)) return step(g, t);
                Glyphs.begin(g, owner);
                done = (boolean) onEntity.invoke(made, book, t, hand);
            } else {
                if (p.form.equals("near_form") && s.d > reach(p)) return step(g, t);
                Glyphs.begin(g, owner);
                done = (boolean) cast.invoke(made, book, level);
            }
            pause = p.summon ? 500L : p.form.equals("carian_phalanx") ? 160L : 0L;
        }
        if (!done) {
            rest.put(p.slot, now + 200L); // the mod's own rules don't take it
            return false;
        }
        casts++;
        LAST.put(g, p.line());
        g.swing(hand);
        double cost = Math.max(40.0D, Math.min(400.0D, 40.0D + (int) spellCost.invoke(p.spell) * 0.6D)) * Math.max(0.5D, 1.0D - 0.1D * Veterancy.rank(g));
        rest.put(p.slot, now + Math.max(pause, (long) cost));
        NEXT.put(g, now + (long) Math.min(cost, 100.0D)); // with several written, the next needn't wait for the dearest
        return true;
    }

    private static final double ARC = 0.012D;

    private static boolean step(Guard g, LivingEntity to) {
        g.getNavigation().moveTo(to, 1.15D);
        return false;
    }

    /** The way out: open, with ground under it, and away from whoever is on top. Null when there is none. */
    @Nullable
    private static Float escape(ServerLevel level, Guard g, @Nullable LivingEntity from) {
        if (from == null) return null;
        net.minecraft.world.phys.Vec3 away = g.position().subtract(from.position());
        float back = (float) Math.toDegrees(Math.atan2(-away.x, away.z));
        for (int turn : new int[]{0, 35, -35, 70, -70}) {
            net.minecraft.world.phys.Vec3 way = net.minecraft.world.phys.Vec3.directionFromRotation(0.0F, back + turn);
            boolean good = true;
            for (int i = 2; i <= 8 && good; i += 2) {
                net.minecraft.core.BlockPos q = net.minecraft.core.BlockPos.containing(g.position().add(way.scale(i)));
                boolean ground = false;
                for (int y = 1; y >= -3; y--) ground |= !level.getBlockState(q.above(y)).getCollisionShape(level, q.above(y)).isEmpty() && level.getFluidState(q.above(y)).isEmpty() && level.getFluidState(q.above(y + 1)).isEmpty();
                good = ground && level.getBlockState(q.above()).getCollisionShape(level, q.above()).isEmpty();
            }
            if (good) return back + turn;
        }
        return null;
    }

    /** What our fire spreads around the enemy doesn't burn ours. */
    private static void burns(ServerLevel level, UUID owner, LivingEntity at) {
        FIRES.removeIf(f -> f.until < level.getGameTime());
        FIRES.add(new Fire(level, at.position(), owner, level.getGameTime() + 160L));
        for (int wait : new int[]{12, 30, 50}) Kit.later(level.getServer(), wait, () -> {
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, at.getBoundingBox().inflate(8.0D), e -> e.isOnFire() && friend(level, owner, e))) e.clearFire();
        });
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
            // 2027-01-01: what Ars Elemental and Cataclysm & Nouveau teach, when they are there. Each of these was seen to hurt an enemy when a
            // guard casts it: many of Cataclysm's (arrays, rings, serpents, fireballs, the lightning spear) did nothing from a guard's hands in the test
            new Known(net.hfstack.rallyguard.power.Schools.School.ARCANE, 1, "seeker", "projectile", "cataclysm_nouveau:guardian_bullet"),
            new Known(net.hfstack.rallyguard.power.Schools.School.ARCANE, 3, "rune", "projectile", "cataclysm_nouveau:void_rune"),
            new Known(net.hfstack.rallyguard.power.Schools.School.ARCANE, 4, "phantom", "projectile", "cataclysm_nouveau:phantom_halberd"),
            new Known(net.hfstack.rallyguard.power.Schools.School.ARCANE, 5, "abyss", "projectile", "cataclysm_nouveau:abyss_orb"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FIRE, 1, "sear", "projectile", "ignite", "ars_elemental:conflagrate"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FIRE, 3, "jet", "projectile", "cataclysm_nouveau:flame_jet"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FIRE, 4, "ignis", "projectile", "ignite", "explosion", "amplify"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FIRE, 5, "rings", "projectile", "burst", "ignite", "flare"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FROST, 1, "squirt", "projectile", "ars_elemental:water_jet"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FROST, 3, "spear", "projectile", "cataclysm_nouveau:water_spear"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FROST, 4, "wave", "projectile", "cataclysm_nouveau:wave"),
            new Known(net.hfstack.rallyguard.power.Schools.School.FROST, 5, "tentacle", "projectile", "cataclysm_nouveau:abyss_mine"),
            new Known(net.hfstack.rallyguard.power.Schools.School.STORM, 1, "spark", "projectile", "ars_elemental:spark", "amplify"),
            new Known(net.hfstack.rallyguard.power.Schools.School.STORM, 3, "javelin", "projectile", "cataclysm_nouveau:bolt_strike"),
            new Known(net.hfstack.rallyguard.power.Schools.School.STORM, 4, "serpents", "projectile", "ars_elemental:spark", "ars_elemental:discharge"),
            new Known(net.hfstack.rallyguard.power.Schools.School.STORM, 5, "tempest", "projectile", "burst", "lightning"),
            new Known(net.hfstack.rallyguard.power.Schools.School.EARTH, 1, "spike", "projectile", "ars_elemental:spike"),
            new Known(net.hfstack.rallyguard.power.Schools.School.EARTH, 3, "amethyst", "projectile", "cataclysm_nouveau:ground_quake"),
            new Known(net.hfstack.rallyguard.power.Schools.School.EARTH, 4, "stele", "projectile", "cataclysm_nouveau:desert_stele"),
            new Known(net.hfstack.rallyguard.power.Schools.School.EARTH, 5, "steles", "projectile", "cataclysm_nouveau:cursed_sandstorm"),
            new Known(net.hfstack.rallyguard.power.Schools.School.LIFE, 2, "ward", "projectile", "ars_elemental:bubble_shield"),
            new Known(net.hfstack.rallyguard.power.Schools.School.LIFE, 0, "mend", "projectile", "heal", "amplify"));

    /** Whether the mods its glyphs come from are installed. */
    private static boolean taught(Known k) {
        for (String s : k.glyphs) if (s.contains(":") && !net.neoforged.fml.ModList.get().isLoaded(s.substring(0, s.indexOf(':')))) return false;
        return !MISSING.contains(k.name);
    }

    private static final Map<String, Integer> FAILED = new java.util.HashMap<>();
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

    /** Self-test: any glyphs at all, as if it knew them. */
    static boolean probe(ServerLevel level, Guard g, UUID owner, String... glyphs) {
        return knows() && speak(level, g, owner, new Known(net.hfstack.rallyguard.power.Schools.School.ARCANE, 0, String.join("+", glyphs), glyphs));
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
                NEXT.putIfAbsent(g, level.getGameTime());
                Glyphs.begin(g, owner);
                if (!(boolean) cast.invoke(made, book, level)) {
                    if (FAILED.merge(k.name, 1, Integer::sum) == 4) {
                        LOG.warn("[rallyguard] Ars Nouveau doesn't take the spell {}", k.name);
                        MISSING.add(k.name);
                    }
                    return false;
                }
                burns(level, owner, at);
            }
            casts++;
            USED.add(k.name);
            g.swing(InteractionHand.MAIN_HAND);
            net.hfstack.rallyguard.power.Techniques.sign(level, g, net.hfstack.rallyguard.power.Powers.text("ars." + k.name));
            NEXT.put(g, level.getGameTime() + (self ? 600L : 60L + 15L * k.glyphs.length - 8L * Veterancy.rank(g)));
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOG.warn("[rallyguard] the spell {} failed: {}", k.name, String.valueOf(e.getCause() == null ? e : e.getCause()));
            MISSING.add(k.name);
            return false;
        } finally {
            Glyphs.end();
        }
    }

    private static boolean casterIn(ItemStack s) {
        if (s.isEmpty()) return false;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(s.getItem());
        return switch (id.getNamespace()) {
            case "ars_nouveau" -> id.getPath().endsWith("spell_book") || id.getPath().endsWith("caster_tome");
            case "not_enough_glyphs", "ars_elemental", "ars_conflux", "ars_technica" -> id.getPath().endsWith("book") || id.getPath().endsWith("tome") || id.getPath().endsWith("binder");
            case "ars_zero" -> id.getPath().endsWith("spell_staff") || id.getPath().startsWith("staff_") || id.getPath().equals("spellcasting_circlet"); // three spells to a slot: each counts as its own
            default -> false;
        };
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
        return clear(level, g, owner, t) ? t : null;
    }

    /** Nobody of ours, and no villager, on the way or beside the target. */
    private static boolean clear(ServerLevel level, Guard g, UUID owner, LivingEntity t) {
        net.minecraft.world.phys.Vec3 from = g.getEyePosition(), to = t.getBoundingBox().getCenter();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(from, to).inflate(SAFETY),
                e -> e != g && e.isAlive() && (friend(level, owner, e) || e instanceof AbstractVillager && !net.hfstack.rallyguard.compat.McaMobCompat.standIn(e)))) {
            if (e.distanceTo(t) < SAFETY || e.getBoundingBox().inflate(0.4D).clip(from, to).isPresent()) return false;
        }
        return true;
    }

    /** Where a spell of ours has just set fire to something. */
    private record Fire(ServerLevel level, net.minecraft.world.phys.Vec3 at, UUID owner, long until) {
    }

    private static final java.util.List<Fire> FIRES = new java.util.ArrayList<>();

    private static final java.util.Set<String> MAGIC = java.util.Set.of("ars_nouveau", "ars_elemental", "ars_zero", "ars_technica", "ars_conflux", "not_enough_glyphs", "cataclysm_nouveau", "cataclysm");

    /** A spell that spreads spares the side of whoever cast it, and so does everything it threw or left behind. */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGH)
    public void onHurt(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        var source = event.getSource();
        LivingEntity who = event.getEntity();
        UUID side = Glyphs.owner(source.getDirectEntity());
        if (side == null) side = Glyphs.owner(source.getEntity());
        if (side == null && source.getEntity() instanceof Guard g && !source.is(net.minecraft.world.damagesource.DamageTypes.MOB_ATTACK) && NEXT.containsKey(g) && who != g) side = GuardOwnership.getOwner(g);
        if (side == null && source.getEntity() == null && !FIRES.isEmpty() && (source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE) || source.getDirectEntity() != null && MAGIC.contains(BuiltInRegistries.ENTITY_TYPE.getKey(source.getDirectEntity().getType()).getNamespace()))) {
            for (Fire f : FIRES) if (f.level == level && f.until >= level.getGameTime() && f.at.distanceToSqr(who.position()) <= 100.0D && friend(level, f.owner, who)) side = f.owner;
            if (side != null) who.clearFire();
        }
        if (side == null || !friend(level, side, who)) return;
        event.setCanceled(true);
        net.hfstack.rallyguard.faction.WarBeasts.spare(who);
    }

    private static boolean friend(ServerLevel level, UUID owner, LivingEntity e) {
        return net.hfstack.rallyguard.power.Sides.friend(level, owner, e); // its summons and its animals too
    }

    /** Self-test: a book with these spells, one in each slot. */
    static ItemStack testBook(List<List<String>> spells) {
        return testBook("ars_nouveau:novice_spell_book", spells);
    }

    static ItemStack testBook(String item, List<List<String>> spells) {
        if (!available()) return ItemStack.EMPTY;
        try {
            Class<?> spell = Class.forName("com.hollingsworth.arsnouveau.api.spell.Spell"), caster = Class.forName("com.hollingsworth.arsnouveau.api.spell.AbstractCaster");
            ItemStack book = BuiltInRegistries.ITEM.get(ResourceLocation.parse(item)).getDefaultInstance();
            Object written = casterFrom.invoke(null, book);
            for (int i = 0; i < spells.size(); i++) {
                List<Object> parts = new java.util.ArrayList<>();
                for (String s : spells.get(i)) {
                    Object part = Glyphs.part(s);
                    if (part == null) {
                        LOG.warn("[MAGE] no glyph {}", s);
                        return ItemStack.EMPTY;
                    }
                    parts.add(part);
                }
                written = caster.getMethod("setSpell", spell, int.class).invoke(written, spell.getConstructor(List.class).newInstance(parts), i);
            }
            caster.getMethod("saveToStack", ItemStack.class).invoke(written, book);
            return book;
        } catch (ReflectiveOperationException e) {
            LOG.warn("[MAGE] test book: {}", e.toString());
            return ItemStack.EMPTY;
        }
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
