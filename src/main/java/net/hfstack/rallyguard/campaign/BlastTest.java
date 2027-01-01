package net.hfstack.rallyguard.campaign;

import com.mojang.authlib.GameProfile;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.UUID;

/**
 * Development only ({@code -Drally.blastTest=tnt_x100,nuclear_tnt,...}). David, 2027-01-01: "¿el mod de escudos energéticos protege
 * contra una TNT de Lucky TNT muy grande?". The same little town three times for each bomb, 24 blocks from its centre: with nothing,
 * with a full netherite shield and nobody at it, and with an engineer of rank 5 working it. Counts what is left.
 */
public final class BlastTest {
    private static final Logger LOG = LoggerFactory.getLogger("Rally/Blast");
    private static final String[] BOMBS = System.getProperty("rally.blastTest", "").split(",");
    private static final boolean ON = !BOMBS[0].isEmpty();
    private static final String[] MODES = {"nada", "escudo solo", "escudo con ingeniero"};
    private static final int R = 30, IN = 15;
    private int turn = -1, t;
    private BlockPos c;
    private int near, far;
    private long began;

    private static boolean house(int x, int z) {
        return Math.floorMod(x, 10) < 7 && Math.floorMod(z, 10) < 7 && (Math.floorMod(x, 10) % 6 == 0 || Math.floorMod(z, 10) % 6 == 0) && Math.max(Math.abs(x), Math.abs(z)) > 4;
    }

    private static int count(ServerLevel l, BlockPos c, int r, int not) {
        int n = 0;
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) if (Math.max(Math.abs(x), Math.abs(z)) > not) for (int y = -6; y < 5; y++) {
            BlockState s = l.getBlockState(c.offset(x, y, z));
            if (s.is(Blocks.STONE_BRICKS) || s.is(Blocks.DIRT) || s.is(Blocks.GRASS_BLOCK)) n++;
        }
        return n;
    }

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (!ON || turn >= BOMBS.length * MODES.length) return;
        ServerLevel l = event.getServer().overworld();
        int mode = Math.floorMod(turn, MODES.length);
        try {
            if (t == 0) {
                turn++;
                if (turn >= BOMBS.length * MODES.length) {
                    LOG.info("[BLAST] END");
                    event.getServer().halt(false);
                    return;
                }
                c = new BlockPos(turn * 700, 150, 3000);
                for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) l.setChunkForced((c.getX() >> 4) + x, (c.getZ() >> 4) + z, true);
            }
            t++;
            mode = turn % MODES.length;
            if (t == 20) {
                for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) for (int y = -6; y < 12; y++)
                    l.setBlock(c.offset(x, y, z), (y < -1 ? Blocks.DIRT : y == -1 ? Blocks.GRASS_BLOCK : y < 4 && house(x, z) ? Blocks.STONE_BRICKS : Blocks.AIR).defaultBlockState(), 2);
                if (mode > 0) {
                    Guard g = GuardEntityType.GUARD.get().spawn(l, c, MobSpawnType.COMMAND);
                    UUID a = new UUID(77L, 1L);
                    g.setOwnerId(a);
                    g.setPersistenceRequired();
                    Kit.later(event.getServer(), 15, () -> g.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SHOVEL)));
                    var r = Veterancy.edit(l, g.getUUID());
                    r.rank = 5;
                    l.setBlockAndUpdate(c.offset(0, 0, 3), Blocks.CHEST.defaultBlockState());
                    Container chest = (Container) l.getBlockEntity(c.offset(0, 0, 3));
                    String[] parts = {"netherite_shield_grid", "shield_projector", "shield_stabilizer", "shield_generator", "shield_battery"};
                    for (int i = 0; i < parts.length; i++) chest.setItem(i, new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("shieldgrid", parts[i])), i == 4 ? 3 : 1));
                    chest.setItem(9, new ItemStack(Items.COAL, 64));
                    var p = FakePlayerFactory.get(l, new GameProfile(a, "Prueba"));
                    p.setPos(Vec3.atBottomCenterOf(c.offset(0, 0, -2)));
                    int m = mode;
                    Kit.later(event.getServer(), 20, () -> {
                        Bulwark.order(p, g);
                        if (m == 1) g.discard();
                    });
                }
            }
            if (t == 90 && mode > 0) for (BlockPos q : BlockPos.betweenClosed(c.offset(-9, -1, -9), c.offset(9, 2, 9))) if (BuiltInRegistries.BLOCK.getKey(l.getBlockState(q).getBlock()).getPath().equals("netherite_shield_grid")) Bulwark.testEnergy(l, q.immutable(), 2200);
            if (t == 110) {
                near = count(l, c, IN, -1);
                far = count(l, c, R, IN);
                Entity e = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath("luckytntmod", BOMBS[turn / MODES.length])).create(l);
                e.setPos(c.getX() + 24.5D, c.getY() + 1, c.getZ() + 0.5D);
                if (e instanceof PrimedTnt p) p.setFuse(40);
                else e.getClass().getMethod("setTNTFuse", int.class).invoke(e, 40);
                l.addFreshEntity(e);
                began = System.currentTimeMillis();
            }
            if (t > 260 && t % 40 == 0) {
                boolean still = !l.getEntitiesOfClass(Entity.class, new AABB(c).inflate(200.0D), x -> BuiltInRegistries.ENTITY_TYPE.getKey(x.getType()).getNamespace().equals("luckytntmod")).isEmpty();
                if (still && t < 1400) return;
                int a = count(l, c, IN, -1), b = count(l, c, R, IN);
                LOG.info("[BLAST] {} | {} | ciudad {} % en pie | afueras {} % | {} s", BOMBS[turn / MODES.length], MODES[mode], Math.round(a * 100.0F / near), Math.round(b * 100.0F / far), (System.currentTimeMillis() - began) / 1000);
                l.getEntitiesOfClass(Entity.class, new AABB(c).inflate(200.0D), x -> !(x instanceof net.minecraft.world.entity.player.Player)).forEach(Entity::discard);
                for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) l.setChunkForced((c.getX() >> 4) + x, (c.getZ() >> 4) + z, false);
                t = 0;
            }
        } catch (ReflectiveOperationException | RuntimeException x) {
            LOG.error("[BLAST] {}", BOMBS[Math.max(0, turn) / MODES.length], x);
            t = 0;
        }
    }
}
