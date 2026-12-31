package net.hfstack.rallyguard.friends;

import com.mojang.logging.LogUtils;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.slf4j.Logger;
import tallestegg.guardvillagers.common.entities.Guard;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 2026-12-30 (D-0028, D-0033): what your guards do to villagers and players is on you. With MCA Crime installed, a guard
 * that hurts or kills a villager - or kills a player its owner is not at war with - records that crime against its OWNER
 * (karma, heat, warrant and witnesses are MCA Crime's own). The victim must not have started it. Without this, a
 * commander could massacre a village through its guards for free. Reflection on {@code CrimeDetector.commitDirect}
 * (MCA Crime 0.7.5, read with javap); any other version just turns it off. The owner must be online: MCA Crime books a
 * crime on a ServerPlayer.
 */
public final class GuardCrimes {
    private static final Logger LOG = LogUtils.getLogger();
    private static final long HARM_COOLDOWN = 1200L; // one "harm" per owner and victim a minute

    private static Method commit;
    private static boolean looked;
    private static final Map<String, Long> LAST_HARM = new HashMap<>();
    /** Self-test: crimes booked since start. */
    static int booked;

    static boolean available() {
        if (!looked) {
            looked = true;
            try {
                if (ModList.get().isLoaded("mcacrime")) {
                    commit = Class.forName("dev.otectus.mcacrime.detect.CrimeDetector").getMethod("commitDirect", ServerPlayer.class,
                            ResourceLocation.class, LivingEntity.class, ServerLevel.class, boolean.class, int.class);
                    LOG.info("[rallyguard] MCA Crime found: guards' crimes against villagers count for their owner");
                }
            } catch (ReflectiveOperationException | LinkageError e) {
                LOG.warn("[rallyguard] MCA Crime found but its CrimeDetector.commitDirect changed: guards' crimes are not recorded ({})", e.toString());
            }
        }
        return commit != null && RallyConfig.on(RallyConfig.GUARD_CRIMES);
    }

    @SubscribeEvent
    public void onDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof Guard g)) return;
        LivingEntity victim = event.getEntity();
        if (net.hfstack.rallyguard.compat.McaMobCompat.standIn(victim)) return; // a guard under its MCA villager
        if (victim instanceof AbstractVillager) book(g, victim, "kill_villager");
        else if (victim instanceof Player p && !WarRegistry.atWar(g.level(), GuardOwnership.getOwner(g), p.getUUID())) book(g, victim, "murder_player");
    }

    @SubscribeEvent
    public void onHurt(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof Guard g) || !(event.getEntity() instanceof AbstractVillager victim)
                || !victim.isAlive() || event.getNewDamage() <= 0.0F || net.hfstack.rallyguard.compat.McaMobCompat.standIn(victim)) return;
        long now = g.level().getGameTime();
        String key = GuardOwnership.getOwner(g) + "/" + victim.getUUID();
        if (now - LAST_HARM.getOrDefault(key, -HARM_COOLDOWN) < HARM_COOLDOWN) return;
        if (LAST_HARM.size() > 512) LAST_HARM.clear();
        LAST_HARM.put(key, now);
        book(g, victim, "harm_villager");
    }

    /** A crime somebody ordered on purpose (2026-12-30: the kidnapping mission). */
    public static void commit(Guard g, LivingEntity victim, String crime) {
        book(g, victim, crime);
    }

    private static void book(Guard g, LivingEntity victim, String crime) {
        UUID owner = GuardOwnership.getOwner(g);
        if (owner == null || !(g.level() instanceof ServerLevel level) || !available()) return;
        if (victim.getLastHurtMob() == g || Duels.inDuel(g)) return; // the victim started it
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(owner);
        if (player == null) return;
        boolean witnessed = !level.getEntitiesOfClass(AbstractVillager.class, victim.getBoundingBox().inflate(16.0D),
                v -> v != victim && v.isAlive() && !net.hfstack.rallyguard.compat.McaMobCompat.standIn(v) && v.hasLineOfSight(victim)).isEmpty();
        try {
            commit.invoke(null, player, ResourceLocation.fromNamespaceAndPath("mcacrime", crime), victim, level, witnessed, 0);
            booked++;
        } catch (ReflectiveOperationException e) {
            LOG.warn("[rallyguard] MCA Crime refused a guard's crime: {}", String.valueOf(e.getCause()));
            commit = null; // never spam: off until restart
        }
    }
}
