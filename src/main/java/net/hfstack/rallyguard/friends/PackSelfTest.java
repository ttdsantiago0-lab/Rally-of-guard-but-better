package net.hfstack.rallyguard.friends;

import com.mojang.logging.LogUtils;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardPosts;
import net.hfstack.rallyguard.order.MountDriver;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Sweep of the modpack on a real server ({@code -Drally.packTest=true}): every modded weapon in a guard's hands against a
 * dummy (which ones do nothing?), every rideable animal of the pack under a guard (which ones carry it?) and every
 * boat-like entity. Logs {@code [PACK] ...} and stops the server. Does nothing without the property.
 */
public final class PackSelfTest {
    private static final Logger LOG = LogUtils.getLogger();
    static final boolean ON = Boolean.getBoolean("rally.packTest");
    private static final UUID ME = new UUID(21L, 1L);
    private static final int WEAPON_TICKS = 900, BATCH = 49, EACH = 150, MOUNT_TICKS = 300;

    private record Pen(String id, Guard guard, LivingEntity dummy, float full, ItemStack arma) {
    }

    private record Ride(String id, Guard guard, Entity mount, BlockPos to, double start) {
    }

    private final List<Ride> rides = new ArrayList<>();
    private int tick;

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (!ON || FriendsSelfTest.running()) return;
        ServerLevel level = event.getServer().overworld();
        tick++;
        if (tick == 1) {
            for (int x = 20; x <= 36; x++) for (int z = -7; z <= 7; z++) level.setChunkForced(x, z, true);
        }
        if (tick == 200) weapons(level);
        if (tick >= 200 && tick < 200 + WEAPON_TICKS && (tick - 200) % EACH == 0) {
            report();
            for (int k = 0; k < BATCH && next < todo.size(); k++, next++) pen(level, todo.get(next), k);
        }
        // A new guard puts on its own random sword or crossbow a moment after it appears: hand out the test's weapon later.
        if (tick > 200 && tick < 200 + WEAPON_TICKS && (tick - 200) % EACH == 12) live.forEach(PackSelfTest::arm);
        if (tick == 200 + WEAPON_TICKS + 12) {
            for (Ride r : rides) r.guard.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            if (healer != null) {
                healer.setItemSlot(EquipmentSlot.MAINHAND, Mage.testBook("EffectHeal"));
                war.setItemSlot(EquipmentSlot.MAINHAND, Mage.testBook("EffectHarm"));
                healed.setHealth(4.0F);
            }
        }
        if (healer != null && tick % 20 == 0) CommandTargeting.issue(war, struck);
        if (tick > 200 && tick < 200 + WEAPON_TICKS && tick % 20 == 0) {
            for (Pen p : live) if (p.guard.isAlive() && p.dummy.isAlive()) CommandTargeting.issue(p.guard, p.dummy);
        }
        if (tick == 200 + WEAPON_TICKS) {
            report();
            LOG.info("[PACK] ARMAS {} probadas, {} sin efecto", next, idle);
            mounts(level);
            boats(level);
            mages(level);
        }
        if (tick == 200 + WEAPON_TICKS + 60) {
            for (Ride r : rides) if (r.mount instanceof Mob m) seen.put(r.id, state(r.guard, m));
        }
        if (tick == 200 + WEAPON_TICKS + MOUNT_TICKS) {
            for (Ride r : rides) {
                boolean on = r.guard.isAlive() && r.guard.getVehicle() == r.mount;
                double left = Math.sqrt(r.mount.blockPosition().distSqr(r.to));
                LOG.info("[PACK] montura {} {} sigue={} avance={}/{} vida={} {}", on && left < r.start * 0.5D ? "OK" : "MAL", r.id, on,
                        Math.round(r.start - left), Math.round(r.start), Math.round(r.guard.getHealth()), seen.getOrDefault(r.id, ""));
                r.guard.discard();
                r.mount.discard();
            }
            if (healed != null) {
                LOG.info("[PACK] mago apoyo {} vida del herido {} -> {}", healed.getHealth() > 6.0F ? "OK" : "MAL", 4, Math.round(healed.getHealth()));
                LOG.info("[PACK] mago ataque {} dano={} hechizos={}", struck.getHealth() < 1000.0F ? "OK" : "MAL", Math.round(1000.0F - struck.getHealth()), Mage.casts);
            }
            LOG.info("[PACK] END");
            event.getServer().halt(false);
        }
    }

    private final List<Pen> live = new ArrayList<>();
    private final List<ItemStack> todo = new ArrayList<>();
    private int next, idle;

    private static void arm(Pen p) {
        p.guard.setItemSlot(EquipmentSlot.MAINHAND, p.arma.copy());
        if (net.hfstack.rallyguard.compat.ScorchedGunsCompat.isGun(p.arma)) {
            var ammo = net.hfstack.rallyguard.compat.GunAmmo.ammoFor(p.arma);
            p.guard.setItemSlot(EquipmentSlot.OFFHAND, ammo == null ? ItemStack.EMPTY : new ItemStack(ammo, Math.min(64, ammo.getDefaultMaxStackSize())));
        } else p.guard.setItemSlot(EquipmentSlot.OFFHAND, p.arma.getItem() instanceof ProjectileWeaponItem ? new ItemStack(Items.ARROW, 64) : ItemStack.EMPTY);
    }

    private void report() {
        for (Pen p : live) {
            float dealt = p.full - (p.dummy.isAlive() ? p.dummy.getHealth() : 0.0F);
            if (dealt <= 0.0F) idle++;
            var path = p.guard.getNavigation().getPath();
            LOG.info("[PACK] arma {} {} dano={} dist={} blanco={} camino={} puesto={} usa={} vida={} mano={}", dealt > 0.0F ? "OK" : "NADA", p.id, Math.round(dealt),
                    Math.round(p.guard.distanceTo(p.dummy)), p.guard.getTarget() == p.dummy, path == null ? "null" : path.getNodeCount(), CommandTargeting.postOf(p.guard),
                    p.guard.isUsingItem(), Math.round(p.guard.getHealth()), p.guard.getMainHandItem().getItem() + (net.hfstack.rallyguard.compat.ScorchedGunsCompat.isGun(p.arma) ? " municion=" + p.guard.getOffhandItem() + " cargador=" + net.hfstack.rallyguard.compat.GunAmmo.magazine(p.guard.getMainHandItem()) + " puede=" + net.hfstack.rallyguard.compat.GunAmmo.canFight(p.guard) + " mira=" + p.guard.hasLineOfSight(p.dummy) : ""));
            p.guard.discard();
            p.dummy.discard();
        }
        live.clear();
    }

    private final java.util.Map<String, String> seen = new java.util.HashMap<>();

    /** What a mount is doing 3 s after the order: enough to tell "no path" from "path but no movement". */
    private static String state(Guard g, Mob m) {
        String sit = "?";
        for (String name : new String[]{"isSitting", "isStanding", "isDancing"}) {
            try {
                if ((boolean) m.getClass().getMethod(name).invoke(m)) sit += name;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // not every animal has it
            }
        }
        var path = m.getNavigation().getPath();
        return "[nav=" + m.getNavigation().getClass().getSimpleName() + " path=" + (path == null ? "null" : path.getNextNodeIndex() + "/" + path.getNodeCount())
                + " move=" + m.getMoveControl().getClass().getSimpleName() + "/" + m.getMoveControl().hasWanted() + " zza=" + m.zza + " speed=" + m.getSpeed()
                + " suelo=" + m.onGround() + " y=" + Math.round(m.getY()) + " " + sit + " orden=" + (m instanceof TamableAnimal t && t.isOrderedToSit())
                + " puesto=" + g.isPatrolling() + CommandTargeting.postOf(g) + " bebe=" + m.isBaby() + " pose=" + (m instanceof TamableAnimal u && u.isInSittingPose()) + " vista=" + m.getAttributeValue(Attributes.FOLLOW_RANGE) + " sigue2=" + net.hfstack.rallyguard.order.MountDriver.mountOf(g) + " objetivo=" + (g.getTarget() == null ? "-" : EntityType.getKey(g.getTarget().getType())) + "]";
    }

    private static Guard guard(ServerLevel level, BlockPos at) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, at, MobSpawnType.COMMAND);
        g.setOwnerId(ME);
        g.setPersistenceRequired();
        g.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.ARROW, 64)); // an empty crossbow would send it back to restock
        return g;
    }

    private static boolean weapon(ItemStack s) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(s.getItem());
        if (id.getNamespace().equals("minecraft")) return false;
        if (s.getItem() instanceof ProjectileWeaponItem || net.hfstack.rallyguard.compat.ScorchedGunsCompat.isGun(s)) return true;
        if (s.getItem() instanceof net.minecraft.world.item.PickaxeItem || s.getItem() instanceof net.minecraft.world.item.ShovelItem
                || s.getItem() instanceof net.minecraft.world.item.HoeItem) return false;
        double[] sum = {0.0D};
        s.forEachModifier(EquipmentSlot.MAINHAND, (a, m) -> {
            if (a.is(Attributes.ATTACK_DAMAGE)) sum[0] += m.amount();
        });
        return sum[0] >= 2.0D || id.getPath().matches(".*(raygun|staff|dreadbow|launcher|laser|gauntlet|spell_).*") && s.getMaxStackSize() == 1
                && !(s.getItem() instanceof net.minecraft.world.item.BlockItem);
    }

    /** Every modded weapon of the pack, in registry order. */
    static List<ItemStack> all() {
        List<ItemStack> all = new ArrayList<>();
        for (var item : BuiltInRegistries.ITEM) {
            ItemStack s = item.getDefaultInstance();
            try {
                if (weapon(s)) all.add(s);
            } catch (RuntimeException e) {
                LOG.warn("[PACK] {} no se deja leer: {}", BuiltInRegistries.ITEM.getKey(item), e.toString());
            }
        }
        return all;
    }

    private void weapons(ServerLevel level) {
        List<ItemStack> all = all();
        LOG.info("[PACK] {} armas encontradas", all.size());
        for (int x = 325; x < 590; x++) for (int z = -110; z < 120; z++) level.setBlock(new BlockPos(x, 199, z), Blocks.STONE.defaultBlockState(), 2);
        todo.addAll(all);
    }

    private void pen(ServerLevel level, ItemStack s, int k) {
        BlockPos at = new BlockPos(330 + (k % 7) * 20, 200, -100 + (k / 7) * 20);
        String id = BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
        try {
            Husk dummy = EntityType.HUSK.spawn(level, at.offset(4, 0, 0), MobSpawnType.COMMAND);
            dummy.setNoAi(true);
            dummy.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0D);
            dummy.setHealth(1000.0F);
            Guard g = guard(level, at);
            live.add(new Pen(id, g, dummy, 1000.0F, s));
        } catch (RuntimeException e) {
            LOG.info("[PACK] arma ERROR {} {}", id, e.toString());
        }
    }

    private static final String[] MOUNTS = {"minecraft:horse", "minecraft:camel", "alexsmobs:grizzly_bear", "alexsmobs:elephant",
            "alexsmobs:komodo_dragon", "alexsmobs:tusklin", "alexsmobs:kangaroo", "alexsmobs:gorilla", "alexscaves:tremorsaurus", "alexscaves:candicorn",
            "alexscaves:atlatitan", "alexscaves:subterranodon", "iceandfire:hippogryph", "iceandfire:amphithere"};

    private void mounts(ServerLevel level) {
        int i = 0;
        for (String id : MOUNTS) {
            var type = EntityType.byString(id).orElse(null);
            if (type == null) continue;
            BlockPos at = new BlockPos(335, 200, -100 + 14 * i++);
            try {
                Entity m = type.spawn(level, at, MobSpawnType.COMMAND);
                if (!(m instanceof Mob mob)) {
                    LOG.info("[PACK] montura MAL {} no aparece", id);
                    continue;
                }
                mob.setPersistenceRequired();
                if (mob instanceof net.minecraft.world.entity.AgeableMob a) a.setAge(0);
                if (mob instanceof TamableAnimal t) {
                    t.setTame(true, true);
                    t.setOwnerUUID(ME);
                    t.setOrderedToSit(false);
                }
                if (mob instanceof net.minecraft.world.entity.animal.horse.AbstractHorse h) h.setTamed(true);
                Guard g = guard(level, at.offset(2, 0, 0));
                boolean up = g.startRiding(mob, true);
                if (!up || MountDriver.mountOf(g) == null) {
                    LOG.info("[PACK] montura MAL {} sube={} conducible={}", id, up, MountDriver.isDrivable(mob));
                    g.discard();
                    mob.discard();
                    continue;
                }
                BlockPos to = at.offset(30, 0, 0);
                net.hfstack.rallyguard.order.GuardModes.postAndMove(g, net.minecraft.world.phys.Vec3.atBottomCenterOf(to), 1.0D);
                rides.add(new Ride(id, g, mob, to, Math.sqrt(at.distSqr(to))));
            } catch (RuntimeException e) {
                LOG.info("[PACK] montura ERROR {} {}", id, e.toString());
            }
        }
    }

    private Guard healed, healer, war;
    private Husk struck;

    private void mages(ServerLevel level) {
        if (!Mage.available()) return;
        BlockPos a = new BlockPos(500, 200, 60), b = new BlockPos(540, 200, 60);
        healer = guard(level, a);
        healer.setItemSlot(EquipmentSlot.MAINHAND, Mage.testBook("EffectHeal"));
        healed = guard(level, a.offset(6, 0, 0));
        healed.setNoAi(true);
        healed.setHealth(4.0F);
        war = guard(level, b);
        war.setItemSlot(EquipmentSlot.MAINHAND, Mage.testBook("EffectHarm"));
        struck = EntityType.HUSK.spawn(level, b.offset(8, 0, 0), MobSpawnType.COMMAND);
        struck.setNoAi(true);
        struck.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0D);
        struck.setHealth(1000.0F);
        war.setNoAi(true); // it stays 8 blocks away; Mage doesn't need the goals
        CommandTargeting.issue(war, struck);
        LOG.info("[PACK] mago directo: cura={} dano={}", Mage.think(level, healer), Mage.think(level, war));
        LOG.info("[PACK] mago listo: libro cura={} dano={}", !healer.getMainHandItem().isEmpty(), !war.getMainHandItem().isEmpty());
    }

    private void boats(ServerLevel level) {
        int i = 0;
        for (var type : BuiltInRegistries.ENTITY_TYPE) {
            ResourceLocation id = EntityType.getKey(type);
            if (!id.getNamespace().equals("smallships")) continue;
            BlockPos at = new BlockPos(420 + 20 * (i % 6), 200, -90 + 20 * (i / 6));
            i++;
            try {
                Entity ship = type.create(level);
                if (ship == null || !Boarding.isVessel(ship)) {
                    LOG.info("[PACK] barco -- {} no es vehiculo", id);
                    continue;
                }
                ship.setPos(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D);
                level.addFreshEntity(ship);
                List<Guard> crew = new ArrayList<>();
                for (int k = 0; k < 12; k++) crew.add(guard(level, at.offset(k % 4, 0, 5 + k / 4)));
                int up = Boarding.board(ship, crew, true);
                for (Guard g : crew) GuardPosts.post(g, at.offset(10, 0, 10));
                long still = crew.stream().filter(g -> g.getVehicle() == ship).count();
                int off = Boarding.alight(ship, ME);
                LOG.info("[PACK] barco {} {} suben={} siguenTrasOrden={} bajan={}", up > 0 && still == up && off == up ? "OK" : "MAL", id, up, still, off);
                crew.forEach(Entity::discard);
                ship.discard();
            } catch (RuntimeException e) {
                LOG.info("[PACK] barco ERROR {} {}", id, e.toString());
            }
        }
    }
}
