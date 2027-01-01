package net.hfstack.rallyguard.faction;

import net.hfstack.rallyguard.campaign.Kit;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.power.Relics;
import net.hfstack.rallyguard.power.Sides;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 2026-12-31 (David: calling a Cataclysm boss is a go). Every culture can call something big to fight on its side for a while: a
 * lesser one ({@code beast}) and a great one, L_Ender's Cataclysm bosses and Ice and Fire's hydra and cyclops (its trolls turn to stone by day) when those mods are there,
 * vanilla's ravager or golem when they aren't. Whoever is called hurts nobody of its caller's side, breaks no block, drops
 * nothing, and goes when its time is up.
 */
public final class WarBeasts {
    private static final String OWNER = "rallyguard:beastOwner", UNTIL = "rallyguard:beastUntil", BY = "rallyguard:beastBy";
    public static final int LASTS = 3 * 60 * 20;
    private static final Set<Mob> OUT = java.util.Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<Culture, String[]> LESSER = Map.of(
            Culture.FOREST, new String[]{"minecraft:iron_golem"},
            Culture.DESERT, new String[]{"cataclysm:kobolediator", "minecraft:ravager"},
            Culture.SNOW, new String[]{"cataclysm:aptrgangr", "minecraft:ravager"},
            Culture.PLAINS, new String[]{"cataclysm:ignited_revenant", "minecraft:iron_golem"},
            Culture.WILD, new String[]{"iceandfire:cyclops", "minecraft:ravager"},
            Culture.SEA, new String[]{"cataclysm:coralssus", "minecraft:ravager"},
            Culture.ASH, new String[]{"cataclysm:ignited_berserker", "minecraft:ravager"},
            Culture.VOID, new String[]{"cataclysm:ender_golem", "minecraft:iron_golem"});
    private static final Map<Culture, String[]> GREAT = Map.of(
            Culture.FOREST, new String[]{"iceandfire:hydra", "minecraft:ravager"},
            Culture.DESERT, new String[]{"cataclysm:ancient_remnant", "minecraft:ravager"},
            Culture.SNOW, new String[]{"cataclysm:maledictus", "minecraft:ravager"},
            Culture.PLAINS, new String[]{"cataclysm:ignis", "minecraft:iron_golem"},
            Culture.WILD, new String[]{"cataclysm:netherite_monstrosity", "minecraft:ravager"},
            Culture.SEA, new String[]{"cataclysm:scylla", "minecraft:ravager"},
            Culture.ASH, new String[]{"cataclysm:netherite_monstrosity", "minecraft:ravager"},
            Culture.VOID, new String[]{"cataclysm:ender_guardian", "minecraft:iron_golem"});

    @Nullable
    public static UUID owner(@Nullable Entity e) {
        return e != null && e.getPersistentData().hasUUID(OWNER) ? e.getPersistentData().getUUID(OWNER) : null;
    }

    /** Out of the ground, with noise. Null when there is no room or nothing to call. */
    @Nullable
    public static Mob call(ServerLevel level, Culture culture, boolean great, BlockPos at, UUID owner, int ticks) {
        Mob m = call(level, (great ? GREAT : LESSER).get(culture), great, at, owner, ticks);
        if (m != null && BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getNamespace().equals("minecraft")) m.setCustomName(Kit.text("beast.name." + culture.name().toLowerCase(java.util.Locale.ROOT)));
        return m;
    }

    /** The first of these creatures that the mods installed have. */
    @Nullable
    public static Mob call(ServerLevel level, String[] ids, boolean great, BlockPos at, UUID owner, int ticks) {
        for (String id : ids) {
            var type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(id)).orElse(null);
            if (type == null || !(type.create(level) instanceof Mob m)) continue;
            m.getPersistentData().putUUID(OWNER, owner); // before it joins, so nothing sees it without a side
            m.getPersistentData().putLong(UNTIL, level.getGameTime() + ticks);
            m.moveTo(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
            if (!level.noCollision(m)) {
                m.discard();
                return null;
            }
            net.neoforged.neoforge.event.EventHooks.finalizeMobSpawn(m, level, level.getCurrentDifficultyAt(at), MobSpawnType.MOB_SUMMONED, null);
            m.setPersistenceRequired();
            if (!level.addFreshEntity(m)) return null;
            if (id.startsWith("minecraft:")) { // vanilla's are ordinary animals: make them worth the call
                var health = m.getAttribute(Attributes.MAX_HEALTH);
                var size = m.getAttribute(Attributes.SCALE);
                if (health != null) health.setBaseValue(great ? 300.0D : 160.0D);
                if (size != null) size.setBaseValue(great ? 1.6D : 1.25D);
                m.setHealth(m.getMaxHealth());
            }
            Vec3 v = Vec3.atBottomCenterOf(at);
            Relics.ring(level, v, 4.0D, ParticleTypes.SOUL_FIRE_FLAME);
            level.sendParticles(ParticleTypes.EXPLOSION, v.x, v.y + 1.0D, v.z, 8, 1.5D, 1.0D, 1.5D, 0.0D);
            Relics.sound(level, v, SoundEvents.WARDEN_EMERGE, 0.8F);
            Relics.sound(level, v, SoundEvents.RAVAGER_ROAR, 0.6F);
            return m;
        }
        return null;
    }

    /** A lesser one that somebody's spell or staff brought: on that side from now on, without counting as the one a seal calls. */
    public static void adopt(Mob m, UUID owner, UUID by, int ticks) {
        m.getPersistentData().putUUID(OWNER, owner);
        m.getPersistentData().putUUID(BY, by);
        m.getPersistentData().putLong(UNTIL, m.level().getGameTime() + ticks);
        OUT.add(m);
    }

    /** How many of this caster's are still about. */
    public static int count(UUID by) {
        int n = 0;
        for (Mob m : OUT) if (m.isAlive() && !m.isRemoved() && m.getPersistentData().hasUUID(BY) && m.getPersistentData().getUUID(BY).equals(by)) n++;
        return n;
    }

    /** What came with a blow that was called off doesn't come either. */
    public static void spare(LivingEntity e) {
        MISSED.put(e, e.level().getGameTime());
    }

    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob m && owner(m) != null) OUT.add(m);
    }

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || OUT.isEmpty() || level.getGameTime() % 10 != 4) return;
        for (Mob m : List.copyOf(OUT)) {
            if (m.level() != level) continue;
            if (!m.isAlive() || m.isRemoved()) {
                OUT.remove(m);
                continue;
            }
            UUID owner = owner(m);
            if (owner == null || level.getGameTime() > m.getPersistentData().getLong(UNTIL)) {
                level.sendParticles(ParticleTypes.LARGE_SMOKE, m.getX(), m.getY(0.5D), m.getZ(), 60, m.getBbWidth() * 0.5D, m.getBbHeight() * 0.4D, m.getBbWidth() * 0.5D, 0.02D);
                Relics.sound(level, m.position(), SoundEvents.SOUL_ESCAPE.value(), 0.6F);
                OUT.remove(m);
                m.discard();
                continue;
            }
            if (m.getTarget() != null && (!m.getTarget().isAlive() || Sides.friend(level, owner, m.getTarget()))) m.setTarget(null);
            if (m.getTarget() != null) continue;
            LivingEntity foe = level.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(32.0D, 12.0D, 32.0D), e -> e != m && Sides.foe(level, owner, e)).stream().min(Comparator.comparingDouble(m::distanceToSqr)).orElse(null);
            if (foe != null) m.setTarget(foe);
            else if (level.getPlayerByUUID(owner) instanceof ServerPlayer p && m.distanceTo(p) > 12.0F && m.getNavigation().isDone()) m.getNavigation().moveTo(p, 1.1D); // behind whoever called it
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void onTarget(LivingChangeTargetEvent event) {
        UUID owner = owner(event.getEntity());
        LivingEntity t = event.getNewAboutToBeSetTarget();
        if (owner != null && t != null && event.getEntity().level() instanceof ServerLevel level && Sides.friend(level, owner, t)) event.setCanceled(true);
    }

    /** Whoever answers for a blow: the beast itself, or what it threw or left on the ground. */
    @Nullable
    private static UUID answers(@Nullable Entity e) {
        UUID o = owner(e);
        return o != null || !(e instanceof TraceableEntity t) || t.getOwner() == e ? o : owner(t.getOwner());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onHurt(LivingIncomingDamageEvent event) {
        if (OUT.isEmpty() || !(event.getEntity().level() instanceof ServerLevel level)) return;
        UUID by = answers(event.getSource().getEntity());
        if (by == null) by = answers(event.getSource().getDirectEntity());
        if (by == null || !Sides.friend(level, by, event.getEntity())) return;
        event.setCanceled(true);
        MISSED.put(event.getEntity(), level.getGameTime()); // nor the poison that comes with the blow
    }

    private static final Map<LivingEntity, Long> MISSED = new WeakHashMap<>();

    @SubscribeEvent
    public void onEffect(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable event) {
        Long at = MISSED.isEmpty() ? null : MISSED.get(event.getEntity());
        if (at != null && at == event.getEntity().level().getGameTime() && event.getEffectInstance() != null && !event.getEffectInstance().getEffect().value().isBeneficial()) event.setResult(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    @SubscribeEvent
    public void onGrief(EntityMobGriefingEvent event) {
        if (answers(event.getEntity()) != null) event.setCanGrief(false);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDrops(LivingDropsEvent event) {
        if (owner(event.getEntity()) != null) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onExperience(LivingExperienceDropEvent event) {
        if (owner(event.getEntity()) != null) event.setCanceled(true);
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        OUT.clear();
    }

    // ==== The seal: a player's call ====

    /** One use. The great seal (two of the same and Tribute) calls the great one. */
    public static final class SealItem extends net.minecraft.world.item.Item {
        private final Culture culture;
        private final boolean great;

        public SealItem(Culture culture, boolean great, Properties properties) {
            super(properties);
            this.culture = culture;
            this.great = great;
        }

        @Override
        public void appendHoverText(net.minecraft.world.item.ItemStack stack, TooltipContext context, List<Component> lines, net.minecraft.world.item.TooltipFlag flag) {
            lines.add(Component.translatable("tooltip.rallyguard.seal." + (great ? "great." : "") + culture.name().toLowerCase(java.util.Locale.ROOT)).withStyle(ChatFormatting.GOLD));
            lines.add(Component.translatable("tooltip.rallyguard.seal").withStyle(ChatFormatting.GRAY));
        }

        @Override
        public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
            return great;
        }

        @Override
        public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext c) {
            if (!(c.getLevel() instanceof ServerLevel level) || !(c.getPlayer() instanceof ServerPlayer p)) return net.minecraft.world.InteractionResult.SUCCESS;
            if (!RallyConfig.on(RallyConfig.POWERS)) return net.minecraft.world.InteractionResult.FAIL;
            BlockPos at = c.getClickedPos().relative(c.getClickedFace());
            if (OUT.stream().anyMatch(m -> m.isAlive() && !m.getPersistentData().hasUUID(BY) && p.getUUID().equals(owner(m)))) {
                p.displayClientMessage(Kit.text("beast.one").withStyle(ChatFormatting.GRAY), true);
                return net.minecraft.world.InteractionResult.FAIL;
            }
            Mob m = call(level, culture, great, at, p.getUUID(), LASTS);
            if (m == null) {
                p.displayClientMessage(Kit.text("beast.no_room").withStyle(ChatFormatting.GRAY), true);
                return net.minecraft.world.InteractionResult.FAIL;
            }
            if (!p.hasInfiniteMaterials()) c.getItemInHand().shrink(1);
            level.getServer().getPlayerList().broadcastSystemMessage(Kit.text("beast.called", p.getDisplayName(), m.getDisplayName()).withStyle(ChatFormatting.DARK_PURPLE), false);
            return net.minecraft.world.InteractionResult.CONSUME;
        }
    }
}
