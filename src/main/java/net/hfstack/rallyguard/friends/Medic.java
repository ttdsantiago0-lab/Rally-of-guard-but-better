package net.hfstack.rallyguard.friends;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 2026-12-30: the support guard. With splash (or lingering) potions of healing or regeneration in the off hand, an owned
 * guard throws one at the most wounded friend (its owner, the owner's guards, an ally's) within {@link #RANGE} blocks and
 * in sight that is under half health - the witch's own arc ({@code Witch#performRangedAttack}, 1.21.1) - every
 * {@link #COOLDOWN} ticks. The step before Ars Nouveau's support mage.
 */
public final class Medic {
    static final double RANGE = 10.0D;
    private static final long COOLDOWN = 100L;
    private static final Map<Guard, Long> LAST = new WeakHashMap<>();

    @SubscribeEvent
    public void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % 20 != 7 || !RallyConfig.on(RallyConfig.MEDIC)) return;
        for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) {
            if (g.isAlive() && healing(g.getOffhandItem())) treat(level, g);
        }
    }

    public static boolean healing(ItemStack stack) {
        if (!stack.is(Items.SPLASH_POTION) && !stack.is(Items.LINGERING_POTION)) return false;
        PotionContents contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        for (var effect : contents.getAllEffects()) {
            if (effect.is(MobEffects.HEAL) || effect.is(MobEffects.REGENERATION)) return true;
        }
        return false;
    }

    /** Throws one potion if a friend needs it; the thrown potion, or null. */
    static ThrownPotion treat(ServerLevel level, Guard g) {
        UUID owner = GuardOwnership.getOwner(g);
        long now = level.getGameTime();
        if (owner == null || now - LAST.getOrDefault(g, -COOLDOWN) < COOLDOWN) return null;
        LivingEntity patient = null;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, g.getBoundingBox().inflate(RANGE),
                e -> e.isAlive() && friend(level, owner, e) && e.getHealth() < e.getMaxHealth() * 0.5F && !Duels.inDuel(e))) {
            if ((patient == null || share(e) < share(patient)) && (e == g || g.hasLineOfSight(e))) patient = e;
        }
        if (patient == null) return null;
        ThrownPotion potion = new ThrownPotion(level, g);
        potion.setItem(g.getOffhandItem().copyWithCount(1));
        potion.setXRot(potion.getXRot() + 20.0F);
        double dx = patient.getX() + patient.getDeltaMovement().x - g.getX();
        double dy = patient.getEyeY() - 1.1D - g.getY();
        double dz = patient.getZ() + patient.getDeltaMovement().z - g.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        potion.shoot(dx, dy + flat * 0.2D, dz, 0.75F, 4.0F);
        level.addFreshEntity(potion);
        level.playSound(null, g.blockPosition(), SoundEvents.SPLASH_POTION_THROW, SoundSource.NEUTRAL, 1.0F, 1.0F);
        g.swing(net.minecraft.world.InteractionHand.OFF_HAND);
        g.getOffhandItem().shrink(1);
        LAST.put(g, now);
        return potion;
    }

    private static float share(LivingEntity e) {
        return e.getHealth() / e.getMaxHealth();
    }

    private static boolean friend(ServerLevel level, UUID owner, LivingEntity e) {
        UUID theirs = e instanceof net.minecraft.world.entity.player.Player p ? p.getUUID() : GuardOwnership.getOwner(e);
        return owner.equals(theirs) || WarRegistry.allied(level, owner, theirs);
    }

    public static List<String> selfTest(ServerLevel level, net.minecraft.core.BlockPos at) {
        UUID a = new UUID(13L, 1L);
        var type = tallestegg.guardvillagers.GuardEntityType.GUARD.get();
        Guard medic = type.spawn(level, at, net.minecraft.world.entity.MobSpawnType.COMMAND);
        Guard hurt = type.spawn(level, at.offset(4, 0, 0), net.minecraft.world.entity.MobSpawnType.COMMAND);
        medic.setOwnerId(a);
        hurt.setOwnerId(a);
        ItemStack potions = PotionContents.createItemStack(Items.SPLASH_POTION, net.minecraft.world.item.alchemy.Potions.HEALING);
        medic.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, potions);
        ThrownPotion none = treat(level, medic);
        hurt.setHealth(hurt.getMaxHealth() * 0.2F);
        ThrownPotion thrown = treat(level, medic);
        boolean ok = none == null && thrown != null && medic.getOffhandItem().isEmpty();
        if (thrown != null) thrown.discard();
        medic.discard();
        hurt.discard();
        return List.of((ok ? "PASS " : "FAIL ") + "el medico lanza solo si hay un herido y gasta la pocion");
    }
}
