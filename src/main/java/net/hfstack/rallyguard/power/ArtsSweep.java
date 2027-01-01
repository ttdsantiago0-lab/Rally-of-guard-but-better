package net.hfstack.rallyguard.power;

import net.hfstack.rallyguard.friends.WarRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/** Development ({@code -Drally.artsSweep=ns,ns}): every item of those mods in a guard's hand through {@link Arts}; what it does goes to the log. */
public final class ArtsSweep {
    private static final Logger LOG = LoggerFactory.getLogger("Rally/Arts");
    private static final String ON = System.getProperty("rally.artsSweep", "");
    private static final UUID A = new UUID(93L, 1L);
    private static final int EACH = 130;
    private final List<Item> todo = new ArrayList<>();
    private int tick, next;
    private Guard user, friend;
    private Mob foe;
    private Item item;
    private double range;
    private float friendWas;
    private int ground;
    private final Map<String, Integer> born = new TreeMap<>();
    private final List<UUID> known = new ArrayList<>();
    private Vec3 from;

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (ON.isEmpty()) return;
        ServerLevel level = event.getServer().overworld();
        BlockPos at = new BlockPos(0, 120, 0);
        tick++;
        if (tick == 1) {
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) level.setChunkForced(x, z, true);
            WarRegistry.TEST_ONLINE.add(A);
            List<String> ns = List.of(ON.split(","));
            for (Item i : BuiltInRegistries.ITEM) {
                var id = BuiltInRegistries.ITEM.getKey(i);
                if (ns.contains("list") && Arts.of(new ItemStack(i)) != null) for (int k = 0; k < 2; k++) todo.add(i);
                if (!ns.contains(id.getNamespace()) && !ns.contains(id.toString()) || i instanceof BlockItem || i instanceof SpawnEggItem || i.getDefaultInstance().getFoodProperties(null) != null || i instanceof net.minecraft.world.item.ArmorItem) continue;
                if (i.getDefaultMaxStackSize() == 1) for (int k = 0; k < 2; k++) todo.add(i);
            }
            event.getServer().tickRateManager().setTickRate(100.0F);
            LOG.info("[ARTS] {} items", todo.size() / 2);
        }
        if (tick < 60) return;
        int u = (tick - 60) % EACH;
        if (u == 0) {
            if (item != null) report(level, at);
            level.getEntitiesOfClass(Entity.class, new AABB(at).inflate(60.0D), e -> !(e instanceof net.minecraft.world.entity.player.Player)).forEach(Entity::discard);
            if (next >= todo.size()) {
                LOG.info("[ARTS] END");
                event.getServer().halt(false);
                tick = -1_000_000;
                return;
            }
            for (BlockPos q : BlockPos.betweenClosed(at.offset(-14, -3, -14), at.offset(14, 10, 20))) level.setBlock(q, (q.getY() < at.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2);
            item = todo.get(next);
            range = next++ % 2 == 0 ? 7.0D : 2.2D;
            user = GuardEntityType.GUARD.get().spawn(level, at, MobSpawnType.COMMAND);
            friend = GuardEntityType.GUARD.get().spawn(level, at.offset(3, 0, 2), MobSpawnType.COMMAND);
            foe = EntityType.HUSK.spawn(level, at.offset(0, 0, (int) Math.ceil(range)), MobSpawnType.COMMAND);
            for (Mob m : List.of(user, friend, foe)) {
                m.setNoAi(true);
                m.setPersistenceRequired();
            }
            foe.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0D);
            foe.setHealth(1000.0F);
        }
        if (u == 15) {
            for (Guard g : List.of(user, friend)) {
                g.setOwnerId(A);
                g.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            }
            user.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(item));
            friend.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            friendWas = friend.getHealth();
            foe.setPos(at.getX() + 0.5D, at.getY(), at.getZ() + 0.5D + range);
            born.clear();
            known.clear();
            level.getEntitiesOfClass(Entity.class, new AABB(at).inflate(50.0D)).forEach(e -> known.add(e.getUUID()));
            from = user.position();
            ground = solid(level, at);
            user.setNoAi(false);
            try {
                Arts.Way w = Arts.of(new ItemStack(item));
                Arts.act(level, user, A, foe, w == null ? 30 : w.hold(), w == null ? "" : w.how());
            } catch (RuntimeException | LinkageError e) {
                born.put("THREW " + e.getClass().getSimpleName(), 1);
            }
        }
        if (u > 15 && u < 110) for (Entity e : level.getEntitiesOfClass(Entity.class, new AABB(at).inflate(50.0D))) if (!known.contains(e.getUUID())) {
            known.add(e.getUUID());
            born.merge(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(), 1, Integer::sum);
        }
    }

    private static int solid(ServerLevel level, BlockPos at) {
        int n = 0;
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-14, -3, -14), at.offset(14, 10, 20))) if (!level.getBlockState(q).isAir()) n++;
        return n;
    }

    private void report(ServerLevel level, BlockPos at) {
        float hurt = 1000.0F - Math.max(0, foe.getHealth());
        float ours = friendWas - friend.getHealth();
        double moved = user.position().distanceTo(from);
        int broke = ground - solid(level, at);
        if (broke != 0) for (BlockPos q : BlockPos.betweenClosed(at.offset(-14, -3, -14), at.offset(14, 10, 20))) if (level.getBlockState(q).isAir() == q.getY() < at.getY()) born.merge(q.toShortString() + " " + level.getBlockState(q).getBlock(), 1, Integer::sum);
        if (hurt > 0 || ours > 0 || !born.isEmpty() || moved > 1.0D || broke != 0 || !foe.getActiveEffects().isEmpty())
            LOG.info("[ARTS] {} @{} dmg {} friend {} moved {} blocks {} fx {} own {} born {}", BuiltInRegistries.ITEM.getKey(item), range, hurt, ours, String.format("%.1f", moved), broke, foe.getActiveEffects().stream().map(e -> e.getEffect().getRegisteredName()).toList(), user.getActiveEffects().stream().map(e -> e.getEffect().getRegisteredName()).toList(), born);
    }
}
