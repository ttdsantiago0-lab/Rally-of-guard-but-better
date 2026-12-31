package net.hfstack.rallyguard.friends;

import com.mojang.logging.LogUtils;
import net.hfstack.rallyguard.compat.GunAmmo;
import net.hfstack.rallyguard.compat.ScorchedGunsCompat;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import tallestegg.guardvillagers.common.entities.Guard;
import tallestegg.guardvillagers.GuardEntityType;

import java.util.*;

/**
 * Development only ({@code -Drally.packTrace=id,id,...}): a few weapons and mounts, three copies each, far from each other,
 * and what every guard is doing every second. For the "sometimes yes, sometimes no" cases {@link PackSelfTest} finds.
 */
public final class PackTrace {
    private static final Logger LOG = LogUtils.getLogger();
    private static final String WANTED = System.getProperty("rally.packTrace", "");
    private static final UUID ME = new UUID(21L, 1L);
    private static final int COPIES = Integer.getInteger("rally.packCopies", 3), LENGTH = Integer.getInteger("rally.packLength", 500);

    private static final class Case {
        String id;
        Guard g;
        LivingEntity dummy;
        Mob mount;
        BlockPos to;
        ItemStack arm;
        int withTarget, lost, shots, mag;
        double start;
        final StringBuilder line = new StringBuilder();
        String last = "";
    }

    /** The ids asked for; {@code last:N} stands for the last N weapons of the pack. */
    private static List<String> wanted() {
        List<String> out = new ArrayList<>();
        for (String s : WANTED.split(",")) {
            if (!s.startsWith("last:")) out.add(s);
            else {
                List<ItemStack> all = PackSelfTest.all();
                for (ItemStack w : all.subList(Math.max(0, all.size() - Integer.parseInt(s.substring(5))), all.size())) out.add(BuiltInRegistries.ITEM.getKey(w.getItem()).toString());
            }
        }
        return out;
    }

    private List<String> ids = List.of();
    private final List<Case> cases = new ArrayList<>();
    private int tick;

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (WANTED.isEmpty() || FriendsSelfTest.running()) return;
        ServerLevel level = event.getServer().overworld();
        tick++;
        if (tick == 1) {
            ids = wanted();
            for (int x = 20; x <= 40; x++) for (int z = -12; z <= -11 + 24 * (ids.size() * COPIES / 7 + 2) / 16; z++) level.setChunkForced(x, z, true);
            for (int x = 320; x < 650; x++) for (int z = -190; z < -190 + 24 * (ids.size() * COPIES / 7 + 2); z++) level.setBlock(new BlockPos(x, 219, z), Blocks.STONE.defaultBlockState(), 2);
        }
        if (tick == 200) {
            List<Entity> old = new ArrayList<>(); // left by an earlier run in the same world: they would stop the bullets
            level.getAllEntities().forEach(e -> { if (e instanceof Mob) old.add(e); });
            old.forEach(Entity::discard);
            int n = 0;
            for (String id : ids) for (int c = 0; c < COPIES; c++, n++) spawn(level, id, new BlockPos(335 + 45 * (n % 7), 220, -180 + 24 * (n / 7)));
        }
        if (tick == 215) {
            for (Case c : cases) {
                c.g.setItemSlot(EquipmentSlot.MAINHAND, c.arm.copy());
                Item ammo = ScorchedGunsCompat.isGun(c.arm) ? GunAmmo.ammoFor(c.arm) : c.arm.getItem() instanceof ProjectileWeaponItem ? Items.ARROW : null;
                c.g.setItemSlot(EquipmentSlot.OFFHAND, ammo == null ? ItemStack.EMPTY : new ItemStack(ammo, ammo.getDefaultMaxStackSize()));
                if (c.dummy != null) CommandTargeting.issue(c.g, c.dummy);
                if (c.mount != null) net.hfstack.rallyguard.order.GuardModes.postAndMove(c.g, net.minecraft.world.phys.Vec3.atBottomCenterOf(c.to), 1.0D);
            }
        }
        if (tick > 215) {
            for (Case c : cases) {
                if (c.dummy != null) {
                    if (c.g.getTarget() == c.dummy) c.withTarget++;
                    else {
                        c.lost++;
                        if (c.g.getTarget() == null) CommandTargeting.issue(c.g, c.dummy);
                    }
                    int mag = GunAmmo.magazine(c.g.getMainHandItem());
                    if (mag < c.mag) c.shots++;
                    c.mag = mag;
                }
                if (tick % 20 == 0) {
                    String s = state(c);
                    if (!s.equals(c.last)) c.line.append("\n      t=").append(tick - 215).append(' ').append(s);
                    c.last = s;
                }
            }
        }
        if (tick == 215 + LENGTH) {
            for (Case c : cases) {
                boolean ok = c.dummy != null ? c.dummy.getHealth() < 1000.0F : Math.sqrt(c.mount.blockPosition().distSqr(c.to)) < c.start * 0.5D;
                LOG.info("[TRACE] {} {} {} blanco={} perdido={} disparos={}{}", ok ? "OK" : "MAL", c.id,
                        c.dummy != null ? "dano=" + Math.round(1000.0F - c.dummy.getHealth()) : "queda=" + Math.round(Math.sqrt(c.mount.blockPosition().distSqr(c.to))) + "/" + Math.round(c.start),
                        c.withTarget, c.lost, c.shots, ok && c.mount == null ? "" : c.line);
            }
            LOG.info("[TRACE] END");
            event.getServer().halt(false);
        }
    }

    private static String state(Case c) {
        StringBuilder goals = new StringBuilder();
        for (WrappedGoal w : c.g.goalSelector.getAvailableGoals()) if (w.isRunning()) goals.append(w.getGoal().getClass().getSimpleName()).append(' ');
        String s = "vida=" + Math.round(c.g.getHealth()) + " metas=" + goals;
        if (c.mount != null) {
            StringBuilder m = new StringBuilder();
            for (WrappedGoal w : c.mount.goalSelector.getAvailableGoals()) if (w.isRunning()) m.append(w.getGoal().getClass().getSimpleName()).append(' ');
            var path = c.mount.getNavigation().getPath();
            s += "| montado=" + (c.g.getVehicle() == c.mount) + " x=" + Math.round(c.mount.getX()) + "," + Math.round(c.mount.getZ()) + " hecho=" + c.mount.getNavigation().isDone()
                    + " ruta=" + (path == null ? "null" : path.getNodeCount()) + " vel=" + Math.round(c.mount.getSpeed() * 100) + " metasM=" + m + " post=" + (CommandTargeting.postOf(c.g) == null ? "null" : "si")
                    + " blancoM=" + (c.mount.getTarget() == null ? "-" : EntityType.getKey(c.mount.getTarget().getType()).getPath()) + " blancoG=" + (c.g.getTarget() == null ? "-" : EntityType.getKey(c.g.getTarget().getType()).getPath())
                    + (c.mount instanceof TamableAnimal t ? " pose=" + t.isInSittingPose() + " orden=" + t.isOrderedToSit() : "") + call(c.mount, "isSitting") + call(c.mount, "getCommand");
        } else {
            s += "| dist=" + Math.round(c.g.distanceTo(c.dummy)) + " cargador=" + GunAmmo.magazine(c.g.getMainHandItem()) + " otra=" + c.g.getOffhandItem().getCount() + " ve=" + c.g.getSensing().hasLineOfSight(c.dummy)
                    + " blanco=" + (c.g.getTarget() == null ? "-" : EntityType.getKey(c.g.getTarget().getType()).getPath());
        }
        return s;
    }

    private static String call(Object o, String name) {
        try {
            return " " + name + "=" + o.getClass().getMethod(name).invoke(o);
        } catch (ReflectiveOperationException e) {
            return "";
        }
    }

    private void spawn(ServerLevel level, String id, BlockPos at) {
        Case c = new Case();
        c.id = id;
        c.g = GuardEntityType.GUARD.get().spawn(level, at, MobSpawnType.COMMAND);
        c.g.setOwnerId(ME);
        c.g.setPersistenceRequired();
        c.g.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.ARROW, 64));
        ResourceLocation key = ResourceLocation.parse(id);
        if (BuiltInRegistries.ITEM.containsKey(key)) {
            c.arm = BuiltInRegistries.ITEM.get(key).getDefaultInstance();
            Husk h = EntityType.HUSK.spawn(level, at.offset(10, 0, 0), MobSpawnType.COMMAND);
            h.setBaby(false);
            h.setNoAi(true);
            h.setPersistenceRequired();
            h.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0D);
            h.setHealth(1000.0F);
            c.dummy = h;
        } else {
            c.arm = new ItemStack(Items.IRON_SWORD);
            Mob m = (Mob) BuiltInRegistries.ENTITY_TYPE.get(key).spawn(level, at, MobSpawnType.COMMAND);
            m.setPersistenceRequired();
            if (m instanceof AgeableMob a) a.setAge(0);
            if (m instanceof TamableAnimal t) {
                t.setTame(true, true);
                t.setOwnerUUID(ME);
                t.setOrderedToSit(false);
            }
            if (m instanceof net.minecraft.world.entity.animal.horse.AbstractHorse h) h.setTamed(true);
            c.g.startRiding(m, true);
            c.mount = m;
            c.to = at.offset(30, 0, 0);
            c.start = Math.sqrt(at.distSqr(c.to));
        }
        cases.add(c);
    }
}
