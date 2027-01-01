package net.hfstack.rallyguard.friends;

import net.hfstack.rallyguard.campaign.Kit;
import net.hfstack.rallyguard.contract.VeterancyRegistry;
import net.hfstack.rallyguard.faction.WarBeasts;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.power.Necromancer;
import net.hfstack.rallyguard.power.Sides;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.Predicate;

/** Development only ({@code -Drally.mageTest=true}): every spell a mage knows, every form in a written book, every glyph's use, the necromancer's call. */
public final class MageSelfTest {
    private static final Logger LOG = LoggerFactory.getLogger("Rally/Mage");
    private static final UUID A = new UUID(77L, 1L);
    private static final int Y = 200, STEP = 26, WIDE = 6;
    private static final BlockPos KNOWN = new BlockPos(0, Y, 0), FORMS = new BlockPos(0, Y, 400), NECRO = new BlockPos(400, Y, 0), PROBE = new BlockPos(400, Y, 400);
    /** {@code -Drally.mageProbe=p:cataclysm_nouveau:x,s:y...}: try these glyphs too, thrown (p) or on oneself (s), and say what each does. */
    private static final String[] TRY = System.getProperty("rally.mageProbe", "").isEmpty() ? new String[0] : System.getProperty("rally.mageProbe").split(",");
    private final List<String> lines = new ArrayList<>();
    private int tick;

    /** One mage, its enemies and its friend on their own piece of ground. */
    private static final class Ring {
        final String name;
        final BlockPos at;
        Guard mage, friend;
        final List<Mob> foes = new ArrayList<>();
        int[] soil;
        boolean out;
        float friendLost, foesLost;
        final TreeSet<String> foeIll = new TreeSet<>(), friendIll = new TreeSet<>(), cast = new TreeSet<>();
        double far;
        int pets;
        Case what;

        Ring(String name, BlockPos at) {
            this.name = name;
            this.at = at;
        }
    }

    /** A written book and the scene that should make the guard use it. */
    private record Case(String name, List<List<String>> book, int distance, int foes, boolean hurtSelf, boolean hurtFriend, Predicate<Ring> good) {
    }

    private final Map<String, Ring> rings = new TreeMap<>();
    private final List<Ring> forms = new ArrayList<>();

    private void check(String what, boolean ok, Object... seen) {
        lines.add((ok ? "PASS " : "FAIL ") + what + (ok ? "" : " " + Arrays.toString(seen)));
    }

    private static Guard guard(ServerLevel level, BlockPos p, ItemStack main, int rank) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, p, MobSpawnType.COMMAND);
        g.setOwnerId(A);
        g.setPersistenceRequired();
        GuardModes.postHere(g);
        Kit.later(level.getServer(), 14, () -> {
            for (EquipmentSlot s : EquipmentSlot.values()) g.setItemSlot(s, ItemStack.EMPTY);
            g.setItemSlot(EquipmentSlot.MAINHAND, main);
        });
        VeterancyRegistry.Record r = Veterancy.edit(level, g.getUUID());
        r.rank = rank;
        r.xp = Veterancy.xpFor(rank) + 1;
        return g;
    }

    private static Mob husk(ServerLevel level, BlockPos p, double health) {
        Mob h = EntityType.HUSK.spawn(level, p, MobSpawnType.COMMAND);
        h.setPersistenceRequired();
        h.setBaby(false);
        for (EquipmentSlot s : EquipmentSlot.values()) h.setItemSlot(s, ItemStack.EMPTY);
        h.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        h.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.0D);
        h.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(0.0D);
        h.getAttribute(Attributes.ARMOR).setBaseValue(0.0D);
        h.setHealth((float) health);
        return h;
    }

    private static void floor(ServerLevel level, BlockPos c, int rx, int rz) {
        for (int x = -rx; x <= rx; x++) for (int z = -rz; z <= rz; z++) for (int y = -3; y < 0; y++) level.setBlock(c.offset(x, y, z), (y == -1 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), 2);
    }

    private static int[] soil(ServerLevel level, BlockPos c) {
        int[] out = new int[21 * 21 * 9];
        int n = 0;
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-10, -3, -5), c.offset(10, 5, 15))) out[n++] = Block.getId(level.getBlockState(q));
        return out;
    }

    private static String changed(int[] a, int[] b) {
        TreeMap<String, Integer> out = new TreeMap<>();
        for (int i = 0; i < a.length; i++) if (a[i] != b[i]) out.merge(BuiltInRegistries.BLOCK.getKey(Block.stateById(a[i]).getBlock()).getPath() + ">" + BuiltInRegistries.BLOCK.getKey(Block.stateById(b[i]).getBlock()).getPath(), 1, Integer::sum);
        return out.toString();
    }

    private static List<String> s(String... x) {
        return List.of(x);
    }

    private List<Case> cases() {
        List<Case> out = new ArrayList<>();
        Predicate<Ring> hurts = r -> r.foesLost > 0.0F || !r.foeIll.isEmpty();
        out.add(new Case("self cura", List.of(s("self", "heal", "amplify")), 12, 1, true, false, r -> r.cast.stream().anyMatch(x -> x.startsWith("self>heal")) && r.mage.getHealth() > 6.0F));
        out.add(new Case("self blink escapa", List.of(s("self", "blink")), 2, 1, false, false, r -> r.cast.contains("self>blink") && r.far > 5.0D));
        out.add(new Case("self leap escapa", List.of(s("self", "leap")), 2, 1, false, false, r -> r.cast.contains("self>leap") && r.far > 4.0D));
        out.add(new Case("self burst dano", List.of(s("self", "burst", "harm")), 2, 3, false, false, hurts.and(r -> r.mage.getHealth() >= r.mage.getMaxHealth())));
        out.add(new Case("self escudo", List.of(s("self", "any:bubble_shield")), 10, 1, false, false, r -> r.cast.stream().anyMatch(x -> x.contains("bubble_shield"))));
        out.add(new Case("self lobos", List.of(s("self", "summon_wolves")), 10, 1, false, false, hurts.and(r -> r.pets > 0)));
        out.add(new Case("self vex", List.of(s("self", "summon_vex")), 10, 1, false, false, hurts.and(r -> r.pets > 0)));
        out.add(new Case("toque esqueletos", List.of(s("touch", "summon_undead")), 10, 1, false, false, hurts.and(r -> r.pets > 0)));
        out.add(new Case("toque abejas", List.of(s("touch", "any:summon_bee")), 10, 1, false, false, hurts.and(r -> r.pets > 0)));
        out.add(new Case("proyectil slimes", List.of(s("projectile", "any:summon_slime")), 10, 1, false, false, r -> r.pets > 0));
        out.add(new Case("toque dano se acerca", List.of(s("touch", "harm", "amplify")), 8, 1, false, false, hurts.and(r -> r.cast.contains("touch>harm+amplify"))));
        out.add(new Case("toque cura amigo", List.of(s("touch", "heal")), 12, 1, false, true, r -> r.cast.contains("touch>heal") && r.friend.getHealth() > 6.0F));
        out.add(new Case("proyectil cura amigo", List.of(s("projectile", "heal")), 12, 1, false, true, r -> r.friend.getHealth() > 6.0F));
        out.add(new Case("proyectil dano", List.of(s("projectile", "harm")), 10, 1, false, false, hurts));
        out.add(new Case("bajo los pies linger", List.of(s("underfoot", "linger", "harm")), 3, 3, false, false, hurts));
        out.add(new Case("orbita", List.of(s("self", "orbit", "harm")), 3, 1, false, false, hurts));
        out.add(new Case("muro", List.of(s("projectile", "wall", "harm")), 9, 3, false, false, hurts));
        out.add(new Case("linger", List.of(s("projectile", "linger", "harm")), 9, 3, false, false, hurts));
        out.add(new Case("cadena", List.of(s("projectile", "any:chaining", "harm")), 9, 3, false, false, hurts));
        out.add(new Case("homing", List.of(s("any:homing_projectile", "harm")), 10, 1, false, false, hurts));
        out.add(new Case("arco", List.of(s("any:arc_projectile", "harm")), 10, 1, false, false, hurts));
        out.add(new Case("falange", List.of(s("any:carian_phalanx", "harm")), 9, 1, false, false, hurts));
        out.add(new Case("misil", List.of(s("any:missile", "harm")), 10, 1, false, false, hurts));
        out.add(new Case("estela", List.of(s("any:trail", "harm")), 10, 1, false, false, hurts));
        out.add(new Case("rayo", List.of(s("any:ray", "harm")), 9, 1, false, false, hurts));
        out.add(new Case("near", List.of(s("any:near_form", "burst", "harm")), 6, 1, false, false, hurts));
        out.add(new Case("aliados cerca", List.of(s("any:nearby_allies", "heal")), 12, 1, false, true, r -> r.friend.getHealth() > 6.0F));
        out.add(new Case("rayo de Ars Zero", List.of(s("projectile", "any:effect_beam")), 9, 1, false, false, r -> !r.cast.isEmpty()));
        out.add(new Case("escudo arcano", List.of(s("self", "any:conjure_arcane_shield_effect")), 9, 1, false, false, r -> !r.cast.isEmpty()));
        out.add(new Case("explosion sin romper", List.of(s("projectile", "explosion", "amplify")), 10, 1, false, false, hurts));
        out.add(new Case("romper se niega", List.of(s("projectile", "break")), 10, 1, false, false, r -> r.cast.isEmpty()));
        out.add(new Case("lanzar al suelo no mueve bloques", List.of(s("underfoot", "burst", "sensitive", "launch")), 3, 1, false, false, r -> true));
        out.add(new Case("varios: cura, huye y ataca", List.of(s("projectile", "harm"), s("self", "blink"), s("self", "heal"), s("touch", "break")), 2, 1, true, false, r -> r.cast.size() == 3 && r.far > 5.0D));
        out.add(new Case("varios: grupo", List.of(s("projectile", "harm"), s("projectile", "burst", "harm", "amplify")), 9, 4, false, false, r -> r.cast.stream().anyMatch(x -> x.contains("burst"))));
        out.add(new Case("baston de Ars Zero", List.of(s("projectile", "harm"), s("any:temporal_context_form", "harm"), s("projectile", "ignite")), 10, 1, false, false, hurts.and(r -> r.cast.size() == 2)));
        out.add(new Case("diadema de Ars Zero", List.of(s("projectile", "harm")), 10, 1, false, false, hurts));
        return out;
    }

    @SubscribeEvent
    public void onHurt(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        for (List<Ring> all : List.of(new ArrayList<>(rings.values()), forms, probes)) for (Ring r : all) {
            if (event.getNewDamage() > 0.0F && event.getEntity() == r.friend || event.getNewDamage() > 0.0F && event.getEntity() == r.mage && !r.name.contains("necro")) {
                if (event.getEntity() == r.friend) r.friendLost += event.getNewDamage();
                LOG.info("[MAGE] nuestro {} {} {} por {} de {} / {}", tick, r.name, event.getNewDamage(), event.getSource().getMsgId(), event.getSource().getEntity(), event.getSource().getDirectEntity());
            }
            if (r.foes.contains(event.getEntity()) && tick >= 120 && !(event.getSource().getDirectEntity() == r.mage && event.getSource().is(net.minecraft.world.damagesource.DamageTypes.MOB_ATTACK))) r.foesLost += event.getNewDamage();
        }
    }

    private void watch(ServerLevel level, Ring r) {
        for (Mob m : r.foes) m.getActiveEffects().stream().filter(e -> e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL).forEach(e -> r.foeIll.add(e.getEffect().getRegisteredName()));
        for (LivingEntity f : List.of(r.friend)) f.getActiveEffects().stream().filter(e -> e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL && !e.is(net.minecraft.world.effect.MobEffects.HUNGER)).forEach(e -> r.friendIll.add(e.getEffect().getRegisteredName()));
        r.far = Math.max(r.far, Kit.flat(r.mage.position(), r.at.getBottomCenter()));
        if (Mage.LAST.get(r.mage) != null) r.cast.add(Mage.LAST.get(r.mage));
        r.pets = Math.max(r.pets, WarBeasts.count(r.mage.getUUID()));
    }

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (tick < 0) return;
        ServerLevel level = event.getServer().overworld();
        tick++;
        try {
            if (tick == 1) {
                for (BlockPos c : List.of(KNOWN, FORMS, NECRO, PROBE)) for (int x = -1; x <= 11; x++) for (int z = -1; z <= 12; z++) level.setChunkForced((c.getX() >> 4) + x, (c.getZ() >> 4) + z, true);
                event.getServer().tickRateManager().setTickRate(60.0F);
                level.setDayTime(4000L);
                level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false, event.getServer());
                WarRegistry.TEST_ONLINE.add(A);
                Glyphs.table().forEach((ns, kinds) -> {
                    LOG.info("[MAGE] TABLA {} {}", ns, kinds.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue().size()).toList());
                    kinds.forEach((k, all) -> LOG.info("[MAGE] TABLA   {} {}: {}", ns, k, String.join(" ", all)));
                });
            }
            if (tick == 20) for (BlockPos c : List.of(KNOWN, FORMS, NECRO, PROBE)) floor(level, c.offset(70, 0, 80), 88, 98);
            if (tick == 24) for (BlockPos c : List.of(KNOWN, FORMS, PROBE)) for (int x = -13; x <= 13 + WIDE * STEP; x++) for (int z = -10; z <= 16 + 7 * STEP; z++) {
                if (Math.floorMod(x + 13, STEP) == 0 || Math.floorMod(z + 10, STEP) == 0) for (int y = 0; y < 8; y++) level.setBlock(c.offset(x, y, z), Blocks.BARRIER.defaultBlockState(), 2); // each to its own
            }
            if (tick == 60) start(level);
            if (tick > 60) {
                known(level);
                forms(level);
                probe(level);
                necro(level);
            }
        } catch (Throwable e) {
            LOG.error("[MAGE]", e);
            lines.add("FAIL tick " + tick + " threw " + e);
            tick = 2600;
        }
        if (tick >= 2600) {
            for (String s : lines) LOG.info("[MAGE] {}", s);
            LOG.info("[MAGE] END {} pass, {} fail; salvados {} bloques quietos {}", lines.stream().filter(s -> s.startsWith("PASS")).count(), lines.stream().filter(s -> !s.startsWith("PASS")).count(), Glyphs.spared, Glyphs.still);
            tick = -1_000_000_000;
            event.getServer().halt(false);
        }
    }

    private void start(ServerLevel level) {
        int i = 0;
        for (String n : Mage.names()) {
            Ring r = new Ring(n, KNOWN.offset(i % WIDE * STEP, 0, i / WIDE * STEP));
            i++;
            r.mage = guard(level, r.at, ItemStack.EMPTY, 5);
            r.foes.add(husk(level, r.at.offset(0, 0, 9), 400.0D));
            r.friend = guard(level, r.at.offset(6, 0, 9), ItemStack.EMPTY, 0);
            r.mage.setNoAi(true);
            r.friend.setNoAi(true);
            rings.put(n, r);
        }
        i = 0;
        for (String n : TRY) {
            Ring r = new Ring(n, PROBE.offset(i % WIDE * STEP, 0, i / WIDE * STEP));
            i++;
            r.mage = guard(level, r.at, ItemStack.EMPTY, 5);
            r.foes.add(husk(level, r.at.offset(0, 0, n.startsWith("s:") ? 5 : 9), 400.0D));
            r.friend = guard(level, r.at.offset(6, 0, n.startsWith("s:") ? 5 : 9), ItemStack.EMPTY, 0);
            r.mage.setNoAi(true);
            r.friend.setNoAi(true);
            probes.add(r);
        }
        i = 0;
        for (Case c : cases()) {
            Ring r = new Ring(c.name, FORMS.offset(i % WIDE * STEP, 0, i / WIDE * STEP));
            i++;
            r.what = c;
            ItemStack book = c.name.startsWith("baston") ? Mage.testBook("ars_zero:mage_spell_staff", c.book) : c.name.startsWith("diadema") ? Mage.testBook("ars_zero:spellcasting_circlet", c.book) : Mage.testBook(c.book);
            if (book.isEmpty()) {
                LOG.info("[MAGE] aqui no hay glifos para: {}", c.name);
                i--;
                continue;
            }
            r.mage = guard(level, r.at, book, 3);
            for (int k = 0; k < c.foes; k++) r.foes.add(husk(level, r.at.offset(k == 0 ? 0 : k == 1 ? -2 : k == 2 ? 2 : 0, 0, c.distance + (k == 3 ? 2 : 0)), 300.0D));
            r.friend = guard(level, r.at.offset(7, 0, Math.min(c.distance, 6)), ItemStack.EMPTY, 0);
            r.friend.setNoAi(true);
            forms.add(r);
        }
    }

    private final List<Ring> probes = new ArrayList<>();

    private void probe(ServerLevel level) {
        if (tick == 110) for (Ring r : probes) r.soil = soil(level, r.at);
        if (tick == 130 || tick == 210) for (Ring r : probes) {
            CommandTargeting.issue(r.mage, r.foes.getFirst());
            r.out |= Mage.probe(level, r.mage, A, r.name.startsWith("s:") ? "self" : "projectile", r.name.substring(2));
        }
        if (tick > 120 && tick < 700 && tick % 5 == 0) for (Ring r : probes) watch(level, r);
        if (tick > 130 && tick < 500 && tick % 4 == 0) for (List<Ring> all : List.of(probes, new ArrayList<>(rings.values()))) for (Ring r : all)
            for (net.minecraft.world.entity.Entity e : level.getEntities((net.minecraft.world.entity.Entity) null, new AABB(r.at).inflate(12.0D, 8.0D, 12.0D), e -> !(e instanceof LivingEntity) && e.tickCount > 1)) r.cast.add(e.getType().toShortString());
        if (tick == 1400) for (Ring r : probes) LOG.info("[MAGE] PRUEBA {} sale {} dano {} {} amigo {} {} bloques {} cosas {}", r.name, r.out, r.foesLost, r.foeIll, r.friendLost, r.friendIll, changed(r.soil, soil(level, r.at)), r.cast);
    }

    // ==== What they know ====

    private void known(ServerLevel level) {
        if (tick == 110) for (Ring r : rings.values()) {
            r.soil = soil(level, r.at);
            if (r.name.equals("mend") || r.name.equals("ward")) r.friend.setHealth(4.0F);
        }
        if (tick == 120 || tick == 180 || tick == 240) for (Ring r : rings.values()) {
            r.foes.getFirst().teleportTo(r.at.getX() + 0.5D, Y, r.at.getZ() + 9.5D);
            if (r.name.equals("mend")) r.friend.setHealth(4.0F);
            CommandTargeting.issue(r.mage, r.foes.getFirst());
            r.out |= Mage.speak(level, r.mage, A, r.name);
        }
        if (tick > 120 && tick < 700 && tick % 5 == 0) for (Ring r : rings.values()) watch(level, r);
        if (tick == 420) for (Ring r : rings.values()) if (!changed(r.soil, soil(level, r.at)).equals("{}")) LOG.info("[MAGE] de momento {} {}", r.name, changed(r.soil, soil(level, r.at)));
        if (tick == 1400) for (Ring r : rings.values()) {
            boolean helps = r.name.equals("mend") || r.name.equals("ward");
            check("sabe " + r.name + ": sale", r.out);
            if (helps) check("sabe " + r.name + ": ayuda", r.friend.getHealth() > 4.0F || !r.friend.getActiveEffects().isEmpty(), r.friend.getHealth());
            else check("sabe " + r.name + ": hiere o frena", r.foesLost > 0.0F || !r.foeIll.isEmpty(), r.foesLost, r.foeIll);
            check("sabe " + r.name + ": ningun amigo", r.friendLost == 0.0F && r.friendIll.isEmpty(), r.friendLost, r.friendIll);
            String diff = changed(r.soil, soil(level, r.at));
            check("sabe " + r.name + ": ningun bloque", diff.equals("{}"), diff);
            LOG.info("[MAGE] .. {} dano {} efectos {} cosas {}", r.name, r.foesLost, r.foeIll, r.cast);
        }
    }

    // ==== What is written for them ====

    private void forms(ServerLevel level) {
        if (tick == 110) for (Ring r : forms) {
            r.soil = soil(level, r.at);
            if (r.what.hurtSelf) r.mage.setHealth(6.0F);
            if (r.what.hurtFriend) r.friend.setHealth(6.0F);
        }
        if (tick >= 110 && tick < 700 && tick % 20 == 0) for (Ring r : forms) if (r.foes.getFirst().isAlive() && r.mage.getTarget() == null) CommandTargeting.issue(r.mage, r.foes.getFirst());
        if (tick > 110 && tick < 700 && tick % 2 == 0) for (Ring r : forms) watch(level, r);
        if (tick == 1400) for (Ring r : forms) {
            check("forma " + r.name, r.what.good.test(r), r.cast, "dano " + r.foesLost, r.foeIll, "lejos " + r.far, "mascotas " + r.pets, "mago " + r.mage.getHealth(), "amigo " + r.friend.getHealth());
            check("forma " + r.name + ": ningun amigo", r.friendLost == 0.0F && r.friendIll.isEmpty(), r.friendLost, r.friendIll);
            String diff = changed(r.soil, soil(level, r.at));
            check("forma " + r.name + ": ningun bloque", diff.equals("{}"), diff);
            LOG.info("[MAGE] .. forma {} {} dano {} {} lejos {} mascotas {}", r.name, r.cast, r.foesLost, r.foeIll, String.format("%.1f", r.far), r.pets);
        }
    }

    // ==== The necromancer ====

    private final List<Ring> dark = new ArrayList<>();
    private final Map<Mob, String> beasts = new java.util.LinkedHashMap<>();
    private final Map<String, Integer> most = new TreeMap<>();
    private final TreeSet<String> kinds = new TreeSet<>();

    private void necro(ServerLevel level) {
        if (tick == 90) for (int i = 0; i < 2; i++) {
            Ring r = new Ring("necro " + (4 + i), NECRO.offset(20, 0, 20 + i * 80));
            r.mage = guard(level, r.at, new ItemStack(ModItems.BONE_STAFF.get()), 4 + i);
            r.mage.getAttribute(Attributes.MAX_HEALTH).setBaseValue(400.0D);
            r.mage.setHealth(400.0F);
            r.friend = guard(level, r.at.offset(5, 0, 6), ItemStack.EMPTY, 0);
            r.friend.setNoAi(true);
            r.soil = soil(level, r.at);
            for (int k = 0; k < 6; k++) r.foes.add(husk(level, r.at.offset(-5 + k * 2, 0, 11), 500.0D));
            dark.add(r);
        }
        // every creature it may call, each against one enemy, with a friend beside
        if (tick == 90) {
            int i = 0;
            for (String id : Necromancer.calls()) {
                BlockPos p = NECRO.offset(70 + i % 4 * 26, 0, 10 + i / 4 * 40);
                i++;
                if (BuiltInRegistries.ENTITY_TYPE.getOptional(net.minecraft.resources.ResourceLocation.parse(id)).isEmpty()) {
                    check("criatura " + id + ": existe", false);
                    continue;
                }
                Mob m = WarBeasts.call(level, new String[]{id}, false, p, A, 1200);
                check("criatura " + id + ": sale", m != null);
                if (m == null) continue;
                Ring r = new Ring("criatura " + id, p);
                r.mage = guard(level, p.offset(0, 0, -9), ItemStack.EMPTY, 0);
                r.mage.setNoAi(true);
                r.friend = guard(level, p.offset(3, 0, 5), ItemStack.EMPTY, 0);
                r.friend.setNoAi(true);
                r.foes.add(husk(level, p.offset(0, 0, 7), 500.0D));
                r.soil = soil(level, p);
                dark.add(r);
                beasts.put(m, r.name);
            }
        }
        if (tick > 110 && tick % 10 == 0) for (Ring r : dark) {
            if (r.name.startsWith("necro")) {
                int n = WarBeasts.count(r.mage.getUUID());
                most.merge(r.name, n, Math::max);
                for (Mob m : level.getEntitiesOfClass(Mob.class, new AABB(r.at).inflate(30.0D), m -> A.equals(WarBeasts.owner(m)))) {
                    kinds.add(r.name + " " + m.getType().toShortString());
                    if (m.getTarget() != null && Sides.friend(level, A, m.getTarget())) check(r.name + ": nunca contra los suyos", false, m);
                }
            }
            r.friendLost = Math.max(r.friendLost, r.friend.getMaxHealth() - r.friend.getHealth());
            for (Mob f : r.foes) r.foesLost = Math.max(r.foesLost, f.getMaxHealth() - f.getHealth());
        }
        if (tick == 1200) for (Ring r : dark) {
            check(r.name + ": hiere al enemigo", r.foesLost > 0.0F, r.foesLost);
            check(r.name + ": ni a un amigo", r.friendLost <= 0.0F, r.friendLost);
            LOG.info("[MAGE] .. {} dano {}", r.name, r.foesLost);
        }
        if (tick == 1400) {
            check("criaturas: se van a su hora", beasts.keySet().stream().noneMatch(m -> m.isAlive() && !m.isRemoved()), beasts.entrySet().stream().filter(e -> e.getKey().isAlive() && !e.getKey().isRemoved()).map(Map.Entry::getValue).toList());
            check("necro 4: llama", most.getOrDefault("necro 4", 0) >= 1 && most.get("necro 4") <= 2, most, kinds);
            check("necro 5: llama, y a uno grande", most.getOrDefault("necro 5", 0) >= 1 && most.get("necro 5") <= 3, most, kinds);
            LOG.info("[MAGE] .. necro {} {}", most, kinds);
            for (Ring r : dark) for (Mob f : r.foes) f.discard();
        }
        if (tick == 2590) {
            for (Ring r : dark) if (r.name.startsWith("necro")) check(r.name + ": al acabar no queda ninguna", WarBeasts.count(r.mage.getUUID()) == 0, WarBeasts.count(r.mage.getUUID()));
            for (Ring r : dark) check(r.name + ": ningun bloque", changed(r.soil, soil(level, r.at)).equals("{}"), changed(r.soil, soil(level, r.at)));
        }
    }
}
