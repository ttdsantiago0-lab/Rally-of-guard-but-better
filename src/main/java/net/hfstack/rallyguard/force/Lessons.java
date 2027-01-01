package net.hfstack.rallyguard.force;

import net.hfstack.rallyguard.campaign.Kit;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.power.Sides;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 2027-01-01 (David: what works and has no name yet gets written down, and becomes theirs). Every time an army carries a plan
 * out against somebody, how it went is kept: against whom, which plan, how many times well. The planner says what has served
 * best against those in front; and a plan that has gone well four times out of five against a kind of enemy becomes the
 * house's own: the army sets off at once, by heart. The bands of each culture learn in the same way how to raid
 * ({@code campaign/Bands}).
 */
public final class Lessons {
    private static final int LOOK = 90, OWN = 4;
    private static final double AROUND = 36.0D;

    private Lessons() {
    }

    /** What is over there, by what there is most of: a kind of creature, or whose guards. */
    @Nullable
    static String kind(ServerLevel level, UUID owner, Vec3 at) {
        Map<String, Integer> n = new HashMap<>();
        for (LivingEntity e : foes(level, owner, at)) {
            UUID o = e instanceof Guard ? GuardOwnership.getOwner(e) : null;
            n.merge(o == null ? BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString() : net.hfstack.rallyguard.campaign.Bands.isBand(level, o) ? "band" : "guards", 1, Integer::sum);
        }
        return n.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null);
    }

    private static List<LivingEntity> foes(ServerLevel level, UUID owner, Vec3 at) {
        return level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, AROUND * 2, 40.0D, AROUND * 2), e -> Sides.foe(level, owner, e));
    }

    private static MutableComponent name(String kind) {
        return kind.equals("band") || kind.equals("guards") ? Kit.text("lesson.foe." + kind) : Component.translatable(net.minecraft.Util.makeDescriptionId("entity", net.minecraft.resources.ResourceLocation.parse(kind)));
    }

    /** EasyPlans tells when a plan begins. */
    static void begin(ServerLevel level, UUID owner, EasyPlans.Easy plan, Vec3 at, List<Guard> men) {
        if (!RallyConfig.on(RallyConfig.LESSONS) || plan == EasyPlans.Easy.RETREAT || men.isEmpty()) return;
        String kind = kind(level, owner, at);
        if (kind == null) return;
        int f0 = foes(level, owner, at).size(), n0 = men.size();
        int[] s = Book.get(level).of(owner, kind, plan.name());
        if (known(s)) {
            for (Guard g : men) g.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 300, 0, true, false, true));
            Kit.tell(level.getServer(), owner, Kit.text("lesson.by_heart", plan(plan.name()), name(kind)).withStyle(net.minecraft.ChatFormatting.AQUA));
        }
        watch(level, owner, plan, kind, at, men, n0, f0, 0);
    }

    private static boolean known(int[] s) {
        return s[0] >= OWN && s[0] * 5 >= (s[0] + s[1]) * 4;
    }

    static MutableComponent plan(String plan) {
        return Component.translatable("gui.rallyguard.planner.easy." + plan.toLowerCase(java.util.Locale.ROOT));
    }

    private static void watch(ServerLevel level, UUID owner, EasyPlans.Easy plan, String kind, Vec3 at, List<Guard> men, int n0, int f0, int t) {
        long n1 = men.stream().filter(LivingEntity::isAlive).count();
        int f1 = foes(level, owner, at).size();
        if (f1 > 0 && n1 > 0 && t < LOOK) {
            Kit.later(level.getServer(), 20, () -> watch(level, owner, plan, kind, at, men, n0, f0, t + 1));
            return;
        }
        double took = (double) Math.max(0, f0 - f1) / f0, lost = (double) (n0 - n1) / n0;
        if (took < 0.15D && lost < 0.15D) return; // nothing really happened
        boolean well = took - lost > 0.25D;
        Book b = Book.get(level);
        int[] s = b.of(owner, kind, plan.name());
        boolean was = known(s);
        s[well ? 0 : 1]++;
        b.setDirty();
        if (!was && known(s)) Kit.tell(level.getServer(), owner, Kit.text("lesson.learnt", plan(plan.name()), name(kind), s[0], s[0] + s[1]).withStyle(net.minecraft.ChatFormatting.GOLD));
    }

    /** One line for the planner: what has served best against those ones, or against those nearby. */
    @Nullable
    static Component advice(ServerLevel level, UUID owner, Vec3 at) {
        if (!RallyConfig.on(RallyConfig.LESSONS)) return null;
        String kind = kind(level, owner, at);
        if (kind == null) return null;
        Map<String, int[]> m = Book.get(level).all.getOrDefault(owner, Map.of()).get(kind);
        if (m == null) return null;
        var best = m.entrySet().stream().filter(e -> e.getValue()[0] > 0).max(java.util.Comparator.comparingDouble(e -> (e.getValue()[0] + 0.5D) / (e.getValue()[0] + e.getValue()[1] + 1.0D))).orElse(null);
        return best == null ? null : Kit.text("lesson.advice", name(kind), plan(best.getKey()), best.getValue()[0], best.getValue()[0] + best.getValue()[1]);
    }

    // ==== For the bands ====

    /** Which of {@code ways} to try: mostly what has gone best, sometimes another. */
    public static int choose(ServerLevel level, UUID who, String against, int ways) {
        if (!RallyConfig.on(RallyConfig.LESSONS) || level.random.nextInt(4) == 0) return level.random.nextInt(ways);
        int best = 0;
        double most = -1.0D;
        for (int i = 0; i < ways; i++) {
            int[] s = Book.get(level).of(who, against, "way" + i);
            double d = (s[0] + 1.0D) / (s[0] + s[1] + 2.0D) + level.random.nextDouble() * 0.05D;
            if (d > most) {
                most = d;
                best = i;
            }
        }
        return best;
    }

    public static void result(ServerLevel level, UUID who, String against, int way, boolean well) {
        Book b = Book.get(level);
        b.of(who, against, "way" + way)[well ? 0 : 1]++;
        b.setDirty();
    }

    static final class Book extends SavedData {
        final Map<UUID, Map<String, Map<String, int[]>>> all = new HashMap<>();

        int[] of(UUID owner, String kind, String plan) {
            return all.computeIfAbsent(owner, k -> new HashMap<>()).computeIfAbsent(kind, k -> new HashMap<>()).computeIfAbsent(plan, k -> new int[2]);
        }

        static Book get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Book::new, Book::load, null), "rallyguard_lessons");
        }

        static Book load(CompoundTag tag, HolderLookup.Provider registries) {
            Book b = new Book();
            for (String o : tag.getAllKeys()) for (String k : tag.getCompound(o).getAllKeys()) for (String p : tag.getCompound(o).getCompound(k).getAllKeys()) {
                int[] s = tag.getCompound(o).getCompound(k).getIntArray(p);
                if (s.length == 2) System.arraycopy(s, 0, b.of(UUID.fromString(o), k, p), 0, 2);
            }
            return b;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            all.forEach((o, m) -> {
                CompoundTag t = new CompoundTag();
                m.forEach((k, x) -> {
                    CompoundTag u = new CompoundTag();
                    x.forEach((p, s) -> {
                        if (s[0] + s[1] > 0) u.putIntArray(p, s);
                    });
                    if (!u.isEmpty()) t.put(k, u);
                });
                if (!t.isEmpty()) tag.put(o.toString(), t);
            });
            return tag;
        }
    }
}
