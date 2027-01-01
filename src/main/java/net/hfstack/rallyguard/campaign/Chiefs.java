package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.faction.Culture;
import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.power.RelicItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 2026-12-31: every band has somebody at its head, with a name, twice the life of its people and the relic of its culture, which
 * is whoever kills them to keep. Without a chief the rest lose heart. A big band also has a cellar under the camp fire's
 * hay, for what it doesn't want found.
 */
public final class Chiefs {
    static final int CELLAR = 7;
    private static final String TAG = "rallyguard:chief";
    private static final String[] NAMES = {"Rufina", "Anselmo", "Tadeo", "Casilda", "Hernando", "Úrsula", "Baltasar", "Jimena", "Ordoño", "Brianda", "Lope", "Mencía", "Gonzalo", "Aldonza", "Fadrique", "Urraca"};
    private static final Map<Culture, String[]> TITLES = Map.of(
            Culture.FOREST, new String[]{"de la Espesura", "Raíz Vieja", "el Musgo", "Ojo de Corteza"},
            Culture.DESERT, new String[]{"del Simún", "Sin Sombra", "Boca de Sal", "la Duna"},
            Culture.SNOW, new String[]{"Aliento Blanco", "de la Escarcha", "Manos Frías", "el Mudo"},
            Culture.PLAINS, new String[]{"de la Mesnada", "Tres Lanzas", "Pan Duro", "del Estandarte"},
            Culture.WILD, new String[]{"de los Lobos", "Diente Roto", "la Zurda", "Sin Perro"},
            Culture.SEA, new String[]{"Dos Mareas", "la Tuerta", "Barba de Sal", "del Arrecife"},
            Culture.ASH, new String[]{"Sangre de Lava", "el Calcinado", "Doce Cadenas", "de la Fragua"},
            Culture.VOID, new String[]{"del Otro Lado", "Ojo Blanco", "la que No Duerme", "sin Sombra"});
    private static final Map<Guard, ServerBossEvent> BARS = new HashMap<>();

    static RelicItem.Kind relic(Culture c) {
        return switch (c) {
            case FOREST -> RelicItem.Kind.ROOTS;
            case DESERT -> RelicItem.Kind.STORM;
            case SNOW -> RelicItem.Kind.FROST;
            case PLAINS -> RelicItem.Kind.STANDARD;
            case WILD -> RelicItem.Kind.PACK;
            case SEA -> RelicItem.Kind.TIDE;
            case ASH -> RelicItem.Kind.EMBER;
            case VOID -> RelicItem.Kind.RIFT;
        };
    }

    static boolean is(Guard g) {
        return g.getPersistentData().contains(TAG);
    }

    static void crown(ServerLevel level, Bands.Band b, Guard g) {
        RandomSource r = level.random;
        String[] titles = TITLES.get(b.culture);
        String name = NAMES[r.nextInt(NAMES.length)] + " " + titles[r.nextInt(titles.length)];
        g.getPersistentData().putString(TAG, b.culture.name());
        g.setCustomName(Component.literal(name).withStyle(ChatFormatting.GOLD));
        var health = g.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) health.setBaseValue(26.0D + b.power * 2.0D);
        g.setHealth(g.getMaxHealth());
        var size = g.getAttribute(Attributes.SCALE);
        if (size != null) size.setBaseValue(1.12D);
        Kit.later(level.getServer(), 16, () -> {
            if (!g.isAlive() || g.isRemoved()) return;
            Item blade = switch (b.culture) {
                case FOREST -> Items.IRON_AXE;
                case SNOW -> Items.DIAMOND_AXE;
                case WILD -> Items.IRON_SWORD;
                case ASH -> Items.NETHERITE_AXE;
                case VOID -> Items.NETHERITE_SWORD;
                default -> Items.DIAMOND_SWORD;
            };
            g.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(blade));
            g.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.relic(relic(b.culture))));
            Kin.dress(g, b, 0, false);
            Item[] kit = b.culture == Culture.ASH || b.culture == Culture.VOID ? new Item[]{Items.DIAMOND_HELMET, Items.NETHERITE_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS} : b.culture == Culture.PLAINS || b.culture == Culture.SNOW ? new Item[]{Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS}
                    : new Item[]{Items.LEATHER_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.LEATHER_BOOTS};
            EquipmentSlot[] on = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int i = 0; i < 4; i++) g.setItemSlot(on[i], new ItemStack(kit[i]));
        });
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Guard g) || !is(g) || !(g.level() instanceof ServerLevel level)) return;
        var by = event.getSource().getEntity();
        java.util.UUID killer = by instanceof Player p ? p.getUUID() : by == null ? null : GuardOwnership.getOwner(by);
        String who = killer == null || Bands.isBand(level, killer) ? "" : Chronicle.playerName(level.getServer(), killer);
        level.getServer().getPlayerList().broadcastSystemMessage((who.isEmpty() ? Kit.text("chief.dead", g.getName().getString()) : Kit.text("chief.killed", who, g.getName().getString())).withStyle(ChatFormatting.GOLD), false);
        if (!who.isEmpty()) Chronicle.add(level, "chief", who, g.getName().getString());
        java.util.UUID band = GuardOwnership.getOwner(g);
        List<Guard> rest = level.getEntitiesOfClass(Guard.class, g.getBoundingBox().inflate(32.0D), x -> x != g && x.isAlive() && GuardOwnership.isOwnedBy(x, band));
        for (Guard x : rest) net.hfstack.rallyguard.morale.Morale.allyDied(level, g, true);
    }

    /** The relic is always there; the rest of what they wear is as with anybody else. */
    @SubscribeEvent
    public void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Guard g) || !is(g) || !(g.level() instanceof ServerLevel level)) return;
        try {
            Item relic = ModItems.relic(relic(Culture.valueOf(g.getPersistentData().getString(TAG))));
            if (event.getDrops().stream().noneMatch(e -> e.getItem().is(relic))) {
                event.getDrops().add(new net.minecraft.world.entity.item.ItemEntity(level, g.getX(), g.getY() + 0.5D, g.getZ(), new ItemStack(relic)));
            }
        } catch (IllegalArgumentException ignored) {
            // written by a newer version
        }
    }

    /** A bar with the chief's name while somebody it fights is near. */
    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 10 != 6 || !RallyConfig.on(RallyConfig.BANDS)) return;
        for (Guard g : List.copyOf(BARS.keySet())) if (!g.isAlive() || g.isRemoved() || g.getTarget() == null) {
            BARS.remove(g).removeAllPlayers();
        }
        for (ServerLevel level : event.getServer().getAllLevels()) {
            if (level.players().isEmpty()) continue;
            for (Guard g : List.copyOf(net.hfstack.rallyguard.event.GuardStanceHandler.loaded(level.dimension()))) {
                if (!is(g) || !g.isAlive() || g.getTarget() == null) continue;
                ServerBossEvent bar = BARS.computeIfAbsent(g, k -> new ServerBossEvent(k.getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_6));
                bar.setProgress(Math.clamp(g.getHealth() / g.getMaxHealth(), 0.0F, 1.0F));
                for (ServerPlayer p : level.players()) {
                    if (p.distanceTo(g) < 40.0F) bar.addPlayer(p);
                    else bar.removePlayer(p);
                }
            }
        }
    }

    @SubscribeEvent
    public void onStopped(ServerStoppedEvent event) {
        BARS.clear();
    }

    // ==== The cellar ====

    /** A room of 5 x 5 five blocks down, under a hay bale two steps from the fire. Only dug in earth and stone. */
    static boolean cellar(ServerLevel level, Bands.Band b, BlockPos fire) {
        BlockPos top = Kit.ground(level, fire.getX() - 2, fire.getZ() - 1);
        if (top == null || Math.abs(top.getY() - fire.getY()) > 2) return false;
        BlockPos floor = top.below(6); // the room's lowest air
        for (BlockPos q : BlockPos.betweenClosed(floor.offset(-3, -1, -3), floor.offset(3, 3, 3))) {
            BlockState s = level.getBlockState(q);
            if (s.isAir() || !s.getFluidState().isEmpty() || level.getBlockEntity(q) != null || !(s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(BlockTags.TERRACOTTA)
                    || s.is(BlockTags.SNOW) || s.is(BlockTags.ICE) || s.is(net.neoforged.neoforge.common.Tags.Blocks.ORES) || s.is(net.neoforged.neoforge.common.Tags.Blocks.SANDSTONE_BLOCKS)
                    || s.is(net.neoforged.neoforge.common.Tags.Blocks.GRAVELS) || s.is(Blocks.CLAY) || s.is(Blocks.CALCITE) || s.is(Blocks.DRIPSTONE_BLOCK))) return false;
        }
        Block wall = switch (b.culture) {
            case FOREST -> Blocks.MOSSY_STONE_BRICKS;
            case DESERT -> Blocks.CUT_SANDSTONE;
            case SNOW -> Blocks.PACKED_ICE;
            case PLAINS -> Blocks.STONE_BRICKS;
            case WILD -> Blocks.COBBLED_DEEPSLATE;
            case SEA -> Blocks.PRISMARINE_BRICKS;
            case ASH -> Blocks.POLISHED_BLACKSTONE_BRICKS;
            case VOID -> Blocks.END_STONE_BRICKS;
        }, post = b.culture == Culture.DESERT ? Blocks.ACACIA_LOG : b.culture == Culture.PLAINS ? Blocks.OAK_LOG : Blocks.SPRUCE_LOG;
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) for (int y = -1; y <= 3; y++) {
            boolean shell = Math.abs(x) == 3 || Math.abs(z) == 3 || y == -1 || y == 3;
            boolean corner = Math.abs(x) == 2 && Math.abs(z) == 2;
            level.setBlock(floor.offset(x, y, z), (shell ? wall : corner ? post : Blocks.AIR).defaultBlockState(), 2);
        }
        // the way down: ladder in one corner of the shaft, a trapdoor flush with the ground, hay on top of it
        for (int y = 0; y <= 5; y++) {
            BlockPos q = floor.offset(0, y, 2);
            if (y >= 3) level.setBlock(q.south(), wall.defaultBlockState(), 2);
            else level.setBlock(q.south(), wall.defaultBlockState(), 2);
            level.setBlock(q, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH), 2);
        }
        BlockPos hatch = floor.offset(0, 5, 2);
        level.setBlock(hatch, Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.HALF, net.minecraft.world.level.block.state.properties.Half.TOP).setValue(TrapDoorBlock.FACING, Direction.NORTH), 2);
        level.setBlock(hatch.above(), Blocks.HAY_BLOCK.defaultBlockState(), 2);
        level.setBlock(floor.offset(0, 2, 0), (b.culture == Culture.SNOW || b.culture == Culture.WILD ? Blocks.SOUL_LANTERN : Blocks.LANTERN).defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true), 2);
        level.setBlock(floor.offset(2, 0, 0), Blocks.BARREL.defaultBlockState(), 2);
        level.setBlock(floor.offset(2, 0, -1), Blocks.CRAFTING_TABLE.defaultBlockState(), 2);
        level.setBlock(floor.offset(-2, 0, 0), Blocks.HAY_BLOCK.defaultBlockState(), 2);
        level.setBlock(floor.offset(-2, 0, 1), (b.culture == Culture.PLAINS ? Blocks.RED_CARPET : Blocks.BROWN_CARPET).defaultBlockState(), 2);
        BlockPos box = floor.offset(0, 0, -2);
        level.setBlock(box, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 2);
        RandomSource r = level.random;
        if (level.getBlockEntity(box) instanceof Container chest) {
            chest.setItem(4, new ItemStack(ModItems.TRIBUTE.get(), 4 + r.nextInt(4)));
            chest.setItem(10, new ItemStack(Items.EMERALD, 6 + r.nextInt(12)));
            chest.setItem(12, new ItemStack(ModItems.MINE.get(), 1 + r.nextInt(3)));
            chest.setItem(14, new ItemStack(Items.IRON_INGOT, 5 + r.nextInt(8)));
            chest.setItem(16, new ItemStack(Items.GOLDEN_APPLE, 1 + r.nextInt(2)));
            if (r.nextInt(4) == 0) chest.setItem(20, new ItemStack(ModItems.plan(net.hfstack.rallyguard.item.WorkPlanItem.WORKS[r.nextInt(net.hfstack.rallyguard.item.WorkPlanItem.WORKS.length)])));
            if (r.nextInt(3) == 0) chest.setItem(22, new ItemStack(ModItems.PARACHUTE.get()));
            if (r.nextInt(6) == 0) chest.setItem(21, new ItemStack(ModItems.BONE_STAFF.get()));
        }
        level.playSound(null, top, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 0.6F, 0.7F);
        return true;
    }
}
