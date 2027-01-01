package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.contract.VeterancyRegistry;
import net.hfstack.rallyguard.faction.Culture;
import net.hfstack.rallyguard.friends.WarRegistry;
import net.hfstack.rallyguard.order.CommandTargeting;
import net.hfstack.rallyguard.order.GuardModes;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.hfstack.rallyguard.veterancy.WeaponMastery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tallestegg.guardvillagers.GuardEntityType;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Development only ({@code -Drally.balanceTest=rounds}): fights of seven against seven on level ground, several at once, to
 * see who wins and with how many left. Each people's band against the same seven guards of a player; and the same guards with
 * and without the veterans' techniques, or with somebody else's special weapon.
 */
public final class BalanceTest {
    private static final Logger LOG = LoggerFactory.getLogger("Rally/Balance");
    private static final int ROUNDS = Integer.getInteger("rally.balanceTest", 0), Y = 200, SIDE = 7, LONG = 2600;

    private interface Side {
        Guard one(ServerLevel level, BlockPos at, UUID owner, int i);
    }

    private static final class Bout {
        final String name;
        final Side red, blue;
        final UUID a, b;
        final BlockPos at;
        List<Guard> reds = new ArrayList<>(), blues = new ArrayList<>();
        int won, lost, left, time;
        boolean over;

        Bout(String name, UUID a, Side red, UUID b, Side blue, int n) {
            this.name = name;
            this.red = red;
            this.blue = blue;
            this.a = a;
            this.b = b;
            at = new BlockPos(n % 5 * 112, Y, n / 5 * 112);
        }
    }

    private final List<Bout> bouts = new ArrayList<>();
    private int tick, round;

    private static ItemStack of(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
    }

    private static Guard plain(ServerLevel level, BlockPos at, UUID owner, int rank, ItemStack main, ItemStack off, Item head, Item chest, boolean techniques) {
        Guard g = GuardEntityType.GUARD.get().spawn(level, at, MobSpawnType.COMMAND);
        g.setOwnerId(owner);
        g.setPersistenceRequired();
        g.getPersistentData().putBoolean("rallyguard:plain", !techniques);
        net.hfstack.rallyguard.contract.StanceRegistry.get(level).setStance(g.getUUID(), net.hfstack.rallyguard.contract.Stance.AGGRESSIVE);
        GuardModes.postHere(g);
        VeterancyRegistry.Record r = Veterancy.edit(level, g.getUUID());
        r.rank = rank;
        r.xp = Veterancy.xpFor(rank) + 1;
        if (rank > 1) r.weaponXp.put(WeaponMastery.archetype(main), 1500.0D);
        Kit.later(level.getServer(), 14, () -> {
            g.setItemSlot(EquipmentSlot.MAINHAND, main);
            g.setItemSlot(EquipmentSlot.OFFHAND, off);
            g.setItemSlot(EquipmentSlot.HEAD, new ItemStack(head));
            g.setItemSlot(EquipmentSlot.CHEST, new ItemStack(chest));
            g.setItemSlot(EquipmentSlot.LEGS, ItemStack.EMPTY);
            g.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        });
        return g;
    }

    /** What a player who has played for an evening has: iron helmets, three shields, two bows, a crossbow and an axe. */
    private static Side company(int rank, boolean techniques) {
        return (level, at, owner, i) -> plain(level, at, owner, rank,
                new ItemStack(i < 3 ? Items.IRON_SWORD : i < 5 ? Items.BOW : i == 5 ? Items.CROSSBOW : Items.IRON_AXE),
                i < 3 ? new ItemStack(Items.SHIELD) : i < 6 ? new ItemStack(Items.ARROW, 64) : ItemStack.EMPTY, Items.IRON_HELMET, Items.IRON_CHESTPLATE, techniques);
    }

    private static Side all(int rank, String main, ItemStack off, boolean techniques) {
        return (level, at, owner, i) -> plain(level, at, owner, rank, of(main), off.copy(), Items.IRON_HELMET, Items.IRON_CHESTPLATE, techniques);
    }

    private static Side one(String main) {
        return (level, at, owner, i) -> plain(level, at, owner, 1, i == 0 ? of(main) : new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY, Items.IRON_HELMET, Items.IRON_CHESTPLATE, false);
    }

    private void setUp(ServerLevel level) {
        int n = 0;
        for (Culture c : Culture.values()) {
            UUID me = new UUID(96L, n);
            Bands.Band b = Bands.create(level, new BlockPos(20000 + 800 * n, 100, 20000), Bands.Kind.BANDITS, c);
            b.power = 7;
            bouts.add(new Bout("compañía r1 contra " + c, me, company(1, true), b.id, (l, at, owner, i) -> Bands.soldier(l, b, at, i % 2 + Bands.seasoned(c), i, false), n++));
        }
        String[][] pairs = {{"minecraft:iron_sword", ""}, {"minecraft:bow", "a"}, {"minecraft:crossbow", "a"}, {"minecraft:iron_axe", ""}, {"minecraft:trident", ""}};
        for (String[] p : pairs) {
            UUID x = new UUID(97L, n), y = new UUID(98L, n);
            ItemStack off = p[1].isEmpty() ? ItemStack.EMPTY : new ItemStack(Items.ARROW, 64);
            bouts.add(new Bout("técnicas sí/no r2 " + p[0].substring(10), x, all(2, p[0], off, true), y, all(2, p[0], off, false), n++));
        }
        UUID x = new UUID(97L, n), y = new UUID(98L, n);
        bouts.add(new Bout("espada contra arco r1", x, all(1, "minecraft:iron_sword", ItemStack.EMPTY, false), y, all(1, "minecraft:bow", new ItemStack(Items.ARROW, 64), false), n++));
        x = new UUID(97L, n);
        y = new UUID(98L, n);
        bouts.add(new Bout("espada y escudo contra arco r1", x, all(1, "minecraft:iron_sword", new ItemStack(Items.SHIELD), false), y, all(1, "minecraft:bow", new ItemStack(Items.ARROW, 64), false), n++));
        x = new UUID(97L, n);
        y = new UUID(98L, n);
        bouts.add(new Bout("espada contra ballesta r1", x, all(1, "minecraft:iron_sword", ItemStack.EMPTY, false), y, all(1, "minecraft:crossbow", new ItemStack(Items.ARROW, 64), false), n++));
        x = new UUID(97L, n);
        y = new UUID(98L, n);
        bouts.add(new Bout("arco contra ballesta r1", x, all(1, "minecraft:bow", new ItemStack(Items.ARROW, 64), false), y, all(1, "minecraft:crossbow", new ItemStack(Items.ARROW, 64), false), n++));
        Side bows = all(1, "minecraft:bow", new ItemStack(Items.ARROW, 64), false);
        bouts.add(new Bout("arco contra arco (sesgo)", new UUID(97L, n), bows, new UUID(98L, n), bows, n++));
        bouts.add(new Bout("compañía contra todo arcos", new UUID(97L, n), company(1, false), new UUID(98L, n), bows, n++));
        bouts.add(new Bout("compañía contra todo espadas", new UUID(97L, n), company(1, false), new UUID(98L, n), all(1, "minecraft:iron_sword", ItemStack.EMPTY, false), n++));
        bouts.add(new Bout("compañía contra espada y escudo", new UUID(97L, n), company(1, false), new UUID(98L, n), all(1, "minecraft:iron_sword", new ItemStack(Items.SHIELD), false), n++));
        for (String art : new String[]{"cataclysm:the_incinerator", "cataclysm:void_forge", "cataclysm:laser_gatling", "iceandfire:lich_staff"}) {
            if (of(art).isEmpty()) continue;
            x = new UUID(97L, n);
            y = new UUID(98L, n);
            bouts.add(new Bout("una " + art + " entre siete", x, one(art), y, all(1, "minecraft:iron_sword", ItemStack.EMPTY, false), n++));
        }
        for (Bout b : bouts) {
            WarRegistry.TEST_ONLINE.add(b.a);
            WarRegistry.TEST_ONLINE.add(b.b);
            if (Bands.byId(level, b.b) == null) WarRegistry.get(level.getServer()).set(b.a, b.b, WarRegistry.Relation.WAR);
            level.setChunkForced(b.at.getX() >> 4, b.at.getZ() >> 4, true);
            for (int cx = -2; cx <= 2; cx++) for (int cz = -2; cz <= 2; cz++) level.setChunkForced((b.at.getX() >> 4) + cx, (b.at.getZ() >> 4) + cz, true);
        }
    }

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        if (ROUNDS <= 0 || tick < 0) return;
        ServerLevel level = event.getServer().overworld();
        tick++;
        if (tick == 20) {
            setUp(level);
            level.setDayTime(6000L);
            event.getServer().tickRateManager().setTickRate(100.0F);
        }
        if (tick < 60) return;
        int t = (tick - 60) % (LONG + 40);
        if (t == 0) {
            if (round++ >= ROUNDS) {
                for (Bout b : bouts) LOG.info("[BALANCE] {}: gana {} pierde {} de {}, quedan de media {} ({} s)", b.name, b.won, b.lost, ROUNDS, String.format("%+.1f", b.left / (double) ROUNDS), b.time / 20 / ROUNDS);
                LOG.info("[BALANCE] END");
                event.getServer().halt(false);
                tick = -1_000_000_000;
                return;
            }
            for (Bout b : bouts) {
                level.getEntitiesOfClass(Entity.class, new AABB(b.at).inflate(50.0D)).forEach(Entity::discard);
                for (BlockPos q : BlockPos.betweenClosed(b.at.offset(-26, -2, -26), b.at.offset(26, 6, 26))) level.setBlock(q, (q.getY() < Y ? Blocks.GRASS_BLOCK : Math.max(Math.abs(q.getX() - b.at.getX()), Math.abs(q.getZ() - b.at.getZ())) == 26 && q.getY() < Y + 3 ? Blocks.STONE_BRICKS : Blocks.AIR).defaultBlockState(), 2);
                b.reds.clear();
                b.blues.clear();
                b.over = false;
                boolean flip = round % 2 == 0;
                for (int i = 0; i < SIDE; i++) {
                    b.reds.add(b.red.one(level, b.at.offset(i * 2 - 6, 0, flip ? 11 : -11), b.a, i));
                    b.blues.add(b.blue.one(level, b.at.offset(i * 2 - 6, 0, flip ? -11 : 11), b.b, i));
                }
            }
            return;
        }
        if (ROUNDS == 1 && t % 60 == 0 && t < LONG) for (Bout b : bouts) if (b.name.startsWith("espada y escudo") && !b.over) LOG.info("[BALANCE] .. {} {} | {}", t,
                b.reds.stream().filter(Guard::isAlive).map(g -> String.format("%.0f@%.0f%s", g.getHealth(), g.getTarget() == null ? -1.0F : g.distanceTo(g.getTarget()), g.isBlocking() ? "b" : "")).toList(), b.blues.stream().filter(Guard::isAlive).map(g -> String.format("%.0f", g.getHealth())).toList());
        if (t == 20) for (Bout b : bouts) { // an army that attacks isn't tied to a post
            b.reds.forEach(GuardModes::free);
            b.blues.forEach(GuardModes::free);
        }
        if (t < 30 || t % 20 != 0 || t > LONG) return;
        for (Bout b : bouts) {
            if (b.over) continue;
            int r = (int) b.reds.stream().filter(Guard::isAlive).count(), s = (int) b.blues.stream().filter(Guard::isAlive).count();
            if (r == 0 || s == 0 || t == LONG) {
                b.over = true;
                if (r > s) b.won++;
                else if (s > r) b.lost++;
                b.left += r - s;
                b.time += t;
                for (Guard g : b.reds) g.discard();
                for (Guard g : b.blues) g.discard();
                continue;
            }
            send(b.reds, b.blues);
            send(b.blues, b.reds);
        }
        if (bouts.stream().allMatch(b -> b.over)) tick += LONG + 40 - t - 1;
    }

    private static void send(List<Guard> us, List<Guard> them) {
        for (Guard g : us) if (g.isAlive() && (g.getTarget() == null || !g.getTarget().isAlive()))
            them.stream().filter(Guard::isAlive).min(Comparator.comparingDouble(g::distanceToSqr)).ifPresent(e -> CommandTargeting.issue(g, e));
    }
}
