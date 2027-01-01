package net.hfstack.rallyguard.friends;

import net.hfstack.rallyguard.RallyOfTheGuard;
import net.hfstack.rallyguard.campaign.Kit;
import net.hfstack.rallyguard.contract.DirectiveRegistry;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.contract.HqRegistry;
import net.hfstack.rallyguard.contract.VeterancyRegistry;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.veterancy.RareTrait;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.hfstack.rallyguard.veterancy.VeterancyEvents;
import net.hfstack.rallyguard.veterancy.WeaponMastery;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.List;
import java.util.UUID;

/**
 * 2027-01-01 (D-0037): the nine rare traits that had only a name. Won by what the guard does, never lost, three each at most.
 * <ul>
 *     <li><b>Dragonslayer</b>: was there, fighting, when a dragon fell. A third more against dragons, half the harm from them and from fire.</li>
 *     <li><b>Iron heart</b>: took {@value #BLOWS} blows. Three hearts more, and hard to push.</li>
 *     <li><b>Weapon master</b>: knows two kinds of weapon well. A tenth more with any of them, and techniques come back sooner.</li>
 *     <li><b>Instructor</b>: a veteran of rank 3 whose novices came out of {@value #PUPILS} fights alive. At ease, teaches those around, one rank below their own at most.</li>
 *     <li><b>Giant hunter</b>: {@value #GIANTS} kills of beasts of 80 health or more. A quarter more against the big.</li>
 *     <li><b>Breacher</b>: {@value #INSIDE} kills inside an enemy's camp or headquarters. There, a fifth more and faster.</li>
 *     <li><b>Bait</b>: {@value #ALONE} times with four or more on them, and alive. Draws those who go for others, and takes less the more there are.</li>
 *     <li><b>Wall</b>: {@value #STOPPED} blows stopped with the shield. Standing at a post, a fifth less harm, and not a step back.</li>
 *     <li><b>Escort</b>: {@value #GUARDED} kills beside the one they protect. Beside them, takes a third of their harm.</li>
 * </ul>
 */
public final class RareDeeds {
    static final int BLOWS = 250, PUPILS = 8, GIANTS = 5, INSIDE = 8, ALONE = 12, STOPPED = 120, GUARDED = 15;
    private static final ResourceLocation HEART = id("iron_heart"), FIRM = id("firm"), BREACH = id("breacher");
    public static int lessons, pulled, shared;

    private static ResourceLocation id(String s) {
        return ResourceLocation.fromNamespaceAndPath(RallyOfTheGuard.MOD_ID, s);
    }

    private static boolean has(Guard g, RareTrait t) {
        return Veterancy.hasRare(g, t);
    }

    private static boolean dragon(LivingEntity e) {
        String s = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
        return s.contains("dragon") && !s.contains("dragonfly") && e.getMaxHealth() >= 40.0F;
    }

    /** Inside what an enemy of theirs calls home. */
    private static boolean inside(ServerLevel level, Guard g, UUID owner) {
        for (HqRegistry.Hq h : HqRegistry.get(level).all()) if (!h.owner.equals(owner) && h.dimension.equals(Kit.dimension(level)) && h.pos.closerThan(g.blockPosition(), 40.0D) && WarRegistry.atWar(level, owner, h.owner)) return true;
        return Kit.enemyCamp(level, g.position(), owner, 26.0D);
    }

    private static LivingEntity ward(ServerLevel level, Guard g, UUID owner) {
        UUID id = DirectiveRegistry.get(level).directiveOf(g.getUUID()).ward();
        Entity e = id == null ? level.getPlayerByUUID(owner) : level.getEntity(id);
        return e instanceof LivingEntity l && l.isAlive() && (id != null || g.isFollowing()) ? l : null;
    }

    // ==== How they are won ====

    @SubscribeEvent
    public void onKill(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel level)) return;
        if (dragon(victim)) for (Guard g : level.getEntitiesOfClass(Guard.class, victim.getBoundingBox().inflate(40.0D), g -> g.isAlive() && GuardOwnership.hasOwner(g) && g.getTarget() == victim)) Veterancy.grantRare(level, g, RareTrait.DRAGONSLAYER);
        if (!(event.getSource().getEntity() instanceof Guard g)) return;
        UUID owner = GuardOwnership.getOwner(g);
        if (owner == null) return;
        if (victim.getMaxHealth() >= 80.0F && !(victim instanceof Player)) Veterancy.countRare(level, g, "giants", GIANTS, RareTrait.GIANT_HUNTER);
        if (inside(level, g, owner)) Veterancy.countRare(level, g, "inside", INSIDE, RareTrait.BREACHER);
        LivingEntity w = ward(level, g, owner);
        if (w != null && w.distanceToSqr(g) < 64.0D) Veterancy.countRare(level, g, "guarded", GUARDED, RareTrait.ESCORT);
        VeterancyRegistry.Record r = Veterancy.record(g);
        if (r != null && !r.rareTraits.contains(RareTrait.WEAPON_MASTER.name()) && r.weaponXp.entrySet().stream().filter(x -> !x.getKey().equals("fist") && !x.getKey().equals("shield") && x.getValue() >= 400.0D).count() >= 2) Veterancy.grantRare(level, g, RareTrait.WEAPON_MASTER);
    }

    @SubscribeEvent
    public void onBlock(LivingShieldBlockEvent event) {
        if (event.getBlocked() && event.getEntity() instanceof Guard g && g.level() instanceof ServerLevel level && GuardOwnership.hasOwner(g)) Veterancy.countRare(level, g, "stopped", STOPPED, RareTrait.WALL);
    }

    // ==== What they do ====

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onHurt(LivingIncomingDamageEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level) || event.getAmount() <= 0.0F) return;
        LivingEntity hit = event.getEntity();
        if (event.getSource().getEntity() instanceof Guard by && by != hit && GuardOwnership.hasOwner(by)) {
            float k = 1.0F;
            if (has(by, RareTrait.DRAGONSLAYER) && dragon(hit)) k += 0.35F;
            if (has(by, RareTrait.WEAPON_MASTER)) k += 0.1F;
            if (has(by, RareTrait.GIANT_HUNTER) && hit.getMaxHealth() >= 60.0F) k += 0.25F;
            if (has(by, RareTrait.BREACHER) && inside(level, by, GuardOwnership.getOwner(by))) k += 0.2F;
            if (k > 1.0F) event.setAmount(event.getAmount() * k);
        }
        if (hit instanceof Guard g && GuardOwnership.hasOwner(g)) {
            if (event.getSource().getEntity() != null) Veterancy.countRare(level, g, "blows", BLOWS, RareTrait.IRON_HEART);
            if (has(g, RareTrait.DRAGONSLAYER) && (event.getSource().is(DamageTypeTags.IS_FIRE) || event.getSource().getEntity() instanceof LivingEntity e && dragon(e))) event.setAmount(event.getAmount() * 0.5F);
            if (has(g, RareTrait.WALL) && g.isPatrolling() && g.getDeltaMovement().horizontalDistanceSqr() < 0.004D) event.setAmount(event.getAmount() * 0.8F);
            if (has(g, RareTrait.BAIT)) event.setAmount(event.getAmount() * (1.0F - 0.08F * Math.min(5, on(level, g))));
            if (has(g, RareTrait.ESCORT)) return;
        }
        // the escort puts itself in between
        if (!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) && event.getSource().getEntity() != null)
            for (Guard g : level.getEntitiesOfClass(Guard.class, hit.getBoundingBox().inflate(6.0D), g -> g.isAlive() && has(g, RareTrait.ESCORT) && g.getHealth() > 6.0F)) {
                UUID owner = GuardOwnership.getOwner(g);
                if (owner == null || ward(level, g, owner) != hit) continue;
                float part = event.getAmount() / 3.0F;
                event.setAmount(event.getAmount() - part);
                g.hurt(level.damageSources().generic(), part);
                level.sendParticles(ParticleTypes.ENCHANTED_HIT, hit.getX(), hit.getY(0.7D), hit.getZ(), 6, 0.3D, 0.4D, 0.3D, 0.1D);
                shared++;
                return;
            }
    }

    private static int on(ServerLevel level, Guard g) {
        return level.getEntitiesOfClass(Mob.class, g.getBoundingBox().inflate(12.0D), m -> m.isAlive() && m.getTarget() == g).size();
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 20 != 7) return;
        for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) {
            VeterancyRegistry.Record r = g.isAlive() && GuardOwnership.hasOwner(g) ? Veterancy.record(g) : null;
            if (r == null) continue;
            long now = level.getGameTime() + g.getId() * 20L;
            if (g.getTarget() != null && on(level, g) >= 4) Veterancy.countRare(level, g, "alone", ALONE, RareTrait.BAIT);
            if (r.rareTraits.isEmpty()) continue;
            refresh(g);
            if (has(g, RareTrait.BAIT) && g.getTarget() != null && now % 100 < 20) pull(level, g);
            if (has(g, RareTrait.INSTRUCTOR) && now % 400 < 20 && g.getTarget() == null && !g.isSleeping()) teach(level, g, r.rank);
        }
    }

    /** Called when a fight is over, for those who were in it. */
    public static void fought(ServerLevel level, Guard g) {
        if (Veterancy.rank(g) < 3 || g.getHealth() <= 0.0F) return;
        UUID owner = GuardOwnership.getOwner(g);
        if (owner != null && !level.getEntitiesOfClass(Guard.class, g.getBoundingBox().inflate(20.0D), x -> x != g && x.isAlive() && GuardOwnership.isOwnedBy(x, owner) && Veterancy.rank(x) <= 1).isEmpty()) Veterancy.countRare(level, g, "pupils", PUPILS, RareTrait.INSTRUCTOR);
    }

    static void refresh(Guard g) {
        modifier(g, Attributes.MAX_HEALTH, HEART, has(g, RareTrait.IRON_HEART) ? 6.0D : 0.0D, AttributeModifier.Operation.ADD_VALUE);
        modifier(g, Attributes.KNOCKBACK_RESISTANCE, FIRM, has(g, RareTrait.WALL) ? 1.0D : has(g, RareTrait.IRON_HEART) ? 0.4D : 0.0D, AttributeModifier.Operation.ADD_VALUE);
        modifier(g, Attributes.MOVEMENT_SPEED, BREACH, has(g, RareTrait.BREACHER) && g.getTarget() != null && g.level() instanceof ServerLevel level && inside(level, g, GuardOwnership.getOwner(g)) ? 0.15D : 0.0D, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    private static void modifier(LivingEntity e, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, ResourceLocation id, double much, AttributeModifier.Operation how) {
        AttributeInstance a = e.getAttribute(attribute);
        if (a == null) return;
        AttributeModifier had = a.getModifier(id);
        if (had == null ? much == 0.0D : had.amount() == much) return;
        a.removeModifier(id);
        if (much != 0.0D) a.addTransientModifier(new AttributeModifier(id, much, how));
    }

    static void pull(ServerLevel level, Guard g) {
        int n = 0;
        for (Mob m : level.getEntitiesOfClass(Mob.class, g.getBoundingBox().inflate(10.0D), m -> m.isAlive() && m.getTarget() instanceof Guard x && x != g && GuardOwnership.isOwnedBy(x, GuardOwnership.getOwner(g)) && x.getHealth() < g.getHealth())) {
            if (n++ >= 3) break;
            m.setTarget(g);
            pulled++;
        }
        if (n > 0) level.sendParticles(ParticleTypes.ANGRY_VILLAGER, g.getX(), g.getY() + 2.1D, g.getZ(), 2, 0.2D, 0.1D, 0.2D, 0.0D);
    }

    static void teach(ServerLevel level, Guard g, int rank) {
        UUID owner = GuardOwnership.getOwner(g);
        List<Guard> pupils = level.getEntitiesOfClass(Guard.class, g.getBoundingBox().inflate(10.0D), x -> x != g && x.isAlive() && x.getTarget() == null && !x.isSleeping() && GuardOwnership.isOwnedBy(x, owner) && Veterancy.rank(x) < Math.min(rank, 3) && !VeterancyEvents.inFight(x));
        if (pupils.isEmpty()) return;
        g.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        g.getLookControl().setLookAt(pupils.getFirst());
        int i = 0;
        for (Guard x : pupils.subList(0, Math.min(6, pupils.size()))) {
            Veterancy.addXp(level, x, 4.0D + rank);
            x.getLookControl().setLookAt(g);
            Kit.later(level.getServer(), 6 + 3 * i++, () -> {
                if (!x.isAlive()) return;
                x.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                Vec3 p = x.position();
                level.sendParticles(ParticleTypes.ENCHANT, p.x, p.y + 1.8D, p.z, 6, 0.3D, 0.3D, 0.3D, 0.2D);
            });
            lessons++;
        }
    }
}
