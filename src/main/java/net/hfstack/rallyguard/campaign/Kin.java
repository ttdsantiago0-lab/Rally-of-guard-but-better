package net.hfstack.rallyguard.campaign;

import net.hfstack.rallyguard.contract.GuardOwnership;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.faction.Culture;
import net.hfstack.rallyguard.faction.Look;
import net.hfstack.rallyguard.faction.WarBeasts;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.power.Schools;
import net.hfstack.rallyguard.power.Sides;
import net.hfstack.rallyguard.veterancy.Veterancy;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BannerPatterns;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import tallestegg.guardvillagers.common.entities.Guard;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 2026-12-31: what makes each faction itself - its people's clothes ({@link Look}), a trait that whoever wears its veterans'
 * clothes has (your guards too, if you win the clothes), a caster of its own school, riders on its own beast, its banner and
 * totem, and the beast its strongest chiefs call. Numbers are small on purpose: a faction should feel different, not unfair.
 */
public final class Kin {
    static final int CASTER = 6, RIDERS = 7, HEALER = 11, CALLS = Forts.FROM, CALLS_GREAT = 18;
    private static final String CALLED = "rallyguard:called", SEAL = "rallyguard:hasSeal";

    static Schools.School school(Culture c) {
        return switch (c) {
            case FOREST -> Schools.School.EARTH;
            case DESERT -> Schools.School.FIRE;
            case SNOW -> Schools.School.FROST;
            case PLAINS -> Schools.School.LIFE;
            case WILD, SEA -> Schools.School.STORM;
            case ASH -> Schools.School.FIRE;
            case VOID -> Schools.School.ARCANE;
        };
    }

    private static Look.Mark mark(Bands.Kind k) {
        return switch (k) {
            case BANDITS -> Look.Mark.BANDITS;
            case GUERRILLA -> Look.Mark.GUERRILLA;
            case MILITIA -> Look.Mark.MILITIA;
        };
    }

    private static boolean caster(Bands.Band b, int i) {
        return i == 2 && b.power >= CASTER || i == 6 && b.power >= HEALER;
    }

    private static boolean elite(Bands.Band b, int i) {
        return i % 5 == 3 && b.power >= RIDERS;
    }

    // ==== Riders ====

    /** What they ride, the first that exists. Horses for those whose own beast isn't in the pack. */
    private static final java.util.Map<Culture, String[]> MOUNTS = java.util.Map.of(
            Culture.FOREST, new String[]{"alexsmobs:moose", "minecraft:horse"},
            Culture.DESERT, new String[]{"minecraft:camel"},
            Culture.SNOW, new String[]{"minecraft:polar_bear"},
            Culture.PLAINS, new String[]{"minecraft:horse"},
            Culture.WILD, new String[]{"alexsmobs:grizzly_bear", "minecraft:horse"},
            Culture.SEA, new String[]{"minecraft:horse"},
            Culture.ASH, new String[]{"minecraft:zombie_horse"},
            Culture.VOID, new String[]{"iceandfire:hippogryph", "minecraft:skeleton_horse"});

    /** Every other desert rider is on a horse, the rest on camels; elsewhere only the elite rides. */
    static boolean rides(Bands.Band b, int i) {
        return b.culture == Culture.DESERT ? i % 2 == 0 && i > 0 : b.culture != Culture.SEA && elite(b, i);
    }

    @Nullable
    static Mob mount(ServerLevel level, Culture c, BlockPos at, int i) {
        String[] ids = c == Culture.DESERT && i % 4 == 0 ? new String[]{"minecraft:horse"} : MOUNTS.get(c);
        for (String id : ids) {
            var type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(id)).orElse(null);
            if (type == null || !(type.spawn(level, at, MobSpawnType.COMMAND) instanceof PathfinderMob m)) continue;
            m.setPersistenceRequired();
            m.setBaby(false);
            m.getPersistentData().putBoolean("rallyguard:bandMount", true);
            if (m instanceof AbstractHorse h) {
                h.setTamed(true);
                if (c == Culture.PLAINS) h.setBodyArmorItem(new ItemStack(Items.IRON_HORSE_ARMOR));
                else if (c == Culture.DESERT) h.setBodyArmorItem(new ItemStack(Items.GOLDEN_HORSE_ARMOR));
            }
            if (c == Culture.SNOW || c == Culture.WILD || c == Culture.FOREST) net.hfstack.rallyguard.friends.Gladiators.harness(m, net.hfstack.rallyguard.friends.Gladiators.Mail.IRON);
            var size = m.getAttribute(Attributes.SCALE);
            if (size != null && m.getBbWidth() < 1.5F && c == Culture.SNOW) size.setBaseValue(1.15D);
            return m;
        }
        return null;
    }

    // ==== Clothes and arms ====

    static void dress(Guard g, Bands.Band b, int i, boolean raider) {
        if (!g.isAlive() || g.isRemoved()) return;
        g.getPersistentData().putBoolean("rallyguard:kin", true);
        if (b.culture == Culture.ASH) g.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE, -1, 0, false, false)); // fire is home
        boolean chief = Chiefs.is(g), bomber = b.kind == Bands.Kind.GUERRILLA && i == 1, caster = !chief && !bomber && caster(b, i), elite = !chief && !bomber && !caster && elite(b, i);
        Look.wear(g, b.culture, chief ? Look.CHIEF : elite || caster ? Look.VETERAN : Look.TROOP, mark(b.kind));
        if (chief) { // Chiefs arms them
            if (b.power >= CALLS || g.getRandom().nextInt(4) == 0) g.getPersistentData().putBoolean(SEAL, true);
            return;
        }
        if (caster) {
            Schools.set(g, i == 6 ? Schools.School.LIFE : school(b.culture));
            if (g.level() instanceof ServerLevel level && Veterancy.rank(g) < 2) Veterancy.addXp(level, g, Veterancy.xpFor(2) + 1);
            arm(g, new ItemStack(ModItems.SCEPTRE.get()), ItemStack.EMPTY, Items.AIR, Items.LEATHER_CHESTPLATE, Items.AIR, Items.AIR);
            return;
        }
        if (elite) {
            switch (b.culture) {
                case FOREST -> {
                    ItemStack venom = PotionContents.createItemStack(Items.TIPPED_ARROW, Potions.POISON);
                    venom.setCount(24);
                    arm(g, new ItemStack(Items.BOW), venom, Items.LEATHER_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS);
                }
                case DESERT -> arm(g, new ItemStack(Items.IRON_SWORD), new ItemStack(Items.GOLDEN_SWORD), Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS);
                case SNOW -> arm(g, new ItemStack(Items.IRON_AXE), new ItemStack(Items.SHIELD), Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS);
                case PLAINS -> arm(g, new ItemStack(Items.IRON_SWORD), new ItemStack(Items.SHIELD), Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);
                case SEA -> arm(g, new ItemStack(ModItems.GLADIUS.get()), new ItemStack(ModItems.NET.get()), Items.AIR, Items.CHAINMAIL_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS);
                case ASH -> arm(g, new ItemStack(Items.NETHERITE_AXE), new ItemStack(Items.GOLDEN_APPLE, 2), Items.IRON_HELMET, Items.DIAMOND_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);
                case VOID -> arm(g, new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.GOLDEN_APPLE, 2), Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);
                case WILD -> arm(g, new ItemStack(Items.IRON_AXE), new ItemStack(Items.STONE_AXE), Items.AIR, Items.CHAINMAIL_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS);
            }
            return;
        }
        Item hand = bomber ? Items.STONE_SWORD : switch (b.culture) {
            case FOREST -> i % 2 == 0 ? Items.STONE_AXE : Items.BOW;
            case DESERT -> i % 2 == 0 ? Items.BOW : Items.IRON_SWORD;
            case SNOW -> i % 2 == 0 ? Items.IRON_AXE : Items.CROSSBOW;
            case PLAINS -> i % 3 == 0 ? Items.CROSSBOW : Items.IRON_SWORD;
            case WILD -> i % 2 == 0 ? Items.STONE_SWORD : Items.BOW;
            case SEA -> i % 3 == 0 ? Items.CROSSBOW : i % 3 == 1 ? Items.IRON_SWORD : Items.STONE_SWORD;
            case ASH -> i % 3 == 0 ? Items.CROSSBOW : i % 3 == 1 ? Items.DIAMOND_AXE : Items.IRON_SWORD;
            case VOID -> i % 2 == 0 ? Items.BOW : Items.DIAMOND_SWORD;
        };
        boolean shoots = hand == Items.BOW || hand == Items.CROSSBOW;
        ItemStack off = bomber ? new ItemStack(Items.TNT, 4) : shoots ? new ItemStack(Items.ARROW, 48) : b.culture == Culture.PLAINS && i % 6 == 1 || b.culture == Culture.VOID && i % 4 == 1 ? new ItemStack(Items.SHIELD) : ItemStack.EMPTY;
        Item[] kit = switch (b.culture) {
            case SNOW, FOREST -> new Item[]{Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE};
            case PLAINS -> new Item[]{Items.LEATHER_HELMET, Items.CHAINMAIL_CHESTPLATE};
            case DESERT -> new Item[]{Items.LEATHER_HELMET, Items.CHAINMAIL_CHESTPLATE};
            case WILD, SEA -> new Item[]{Items.AIR, Items.LEATHER_CHESTPLATE};
            case ASH, VOID -> new Item[]{Items.IRON_HELMET, Items.IRON_CHESTPLATE};
        };
        arm(g, new ItemStack(hand), off, kit[0], kit[1], Items.AIR, Items.AIR);
    }

    private static void arm(Guard g, ItemStack main, ItemStack off, Item head, Item chest, Item legs, Item feet) {
        g.setItemSlot(EquipmentSlot.MAINHAND, main);
        g.setItemSlot(EquipmentSlot.OFFHAND, off);
        g.setItemSlot(EquipmentSlot.HEAD, new ItemStack(head));
        g.setItemSlot(EquipmentSlot.CHEST, new ItemStack(chest));
        g.setItemSlot(EquipmentSlot.LEGS, new ItemStack(legs));
        g.setItemSlot(EquipmentSlot.FEET, new ItemStack(feet));
    }

    // ==== The trait: whoever wears the veterans' clothes ====

    @Nullable
    private static Culture trait(@Nullable LivingEntity e) {
        Look.Worn w = e instanceof Guard ? Look.of(e) : null;
        return w == null || w.tier() == Look.TROOP ? null : w.culture();
    }

    @SubscribeEvent
    public void onHit(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof Guard g) || event.getNewDamage() <= 0.0F || event.getEntity() == g) return;
        Culture c = trait(g);
        if (c == null) return;
        LivingEntity e = event.getEntity();
        switch (c) {
            case FOREST -> e.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), g);
            case DESERT -> g.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1));
            case SNOW -> {
                e.setTicksFrozen(Math.min(e.getTicksRequiredToFreeze() + 60, e.getTicksFrozen() + 60));
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0), g);
            }
            case ASH -> e.igniteForSeconds(4.0F);
            case VOID -> {
                if (g.getRandom().nextInt(4) == 0) e.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 30, 1), g);
            }
            case PLAINS, WILD, SEA -> {
            }
        }
    }

    /** The host holds together: a sixth less damage with three of theirs at their side. The wolves are worst when they bleed. */
    @SubscribeEvent
    public void onHurt(LivingIncomingDamageEvent event) {
        Culture own = trait(event.getEntity());
        if (own == Culture.ASH && event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) event.setCanceled(true); // born in it
        if (own == Culture.VOID && event.getEntity() instanceof Guard v && !v.isPassenger() && event.getSource().getEntity() != null && v.getRandom().nextInt(5) == 0) { // it wasn't there any more
            for (int i = 0; i < 6; i++) if (v.randomTeleport(v.getX() + v.getRandom().nextInt(13) - 6, v.getY() + v.getRandom().nextInt(3), v.getZ() + v.getRandom().nextInt(13) - 6, true)) {
                event.setCanceled(true);
                return;
            }
        }
        if (own == Culture.PLAINS && event.getEntity().level() instanceof ServerLevel level) {
            var owner = GuardOwnership.getOwner(event.getEntity());
            if (owner != null && level.getEntitiesOfClass(Guard.class, event.getEntity().getBoundingBox().inflate(6.0D), x -> x.isAlive() && x != event.getEntity() && GuardOwnership.isOwnedBy(x, owner)).size() >= 3) event.setAmount(event.getAmount() * 0.84F);
        }
        if (event.getSource().getEntity() instanceof Guard g && g.getHealth() < g.getMaxHealth() * 0.5F && trait(g) == Culture.WILD) event.setAmount(event.getAmount() * 1.3F);
        if (event.getSource().getEntity() instanceof Guard g && (g.isInWaterOrRain() || g.getVehicle() instanceof net.minecraft.world.entity.vehicle.VehicleEntity) && trait(g) == Culture.SEA) event.setAmount(event.getAmount() * 1.25F); // at home on the water
    }

    // ==== The beast ====

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 20 != 9) return;
        for (ServerLevel level : event.getServer().getAllLevels()) {
            if (level.players().isEmpty() && !Boolean.getBoolean("rally.powersTest")) continue;
            for (Guard g : List.copyOf(GuardStanceHandler.loaded(level.dimension()))) {
                if (!Chiefs.is(g) || !g.isAlive() || g.getTarget() == null || g.getHealth() > g.getMaxHealth() * 0.6F || g.getPersistentData().getBoolean(CALLED)) continue;
                Bands.Band b = Bands.byId(level, GuardOwnership.getOwner(g));
                if (b != null && b.power >= CALLS) call(level, b, g);
            }
        }
    }

    /** Once in a chief's life, when it is losing. */
    static boolean call(ServerLevel level, Bands.Band b, Guard g) {
        g.getPersistentData().putBoolean(CALLED, true);
        for (int i = 0; i < 12; i++) {
            BlockPos q = Kit.ground(level, g.getX() + level.random.nextInt(13) - 6, g.getZ() + level.random.nextInt(13) - 6);
            if (q == null || Math.abs(q.getY() - g.getY()) > 4.0D) continue;
            Mob m = WarBeasts.call(level, b.culture, b.power >= CALLS_GREAT, q, b.id, WarBeasts.LASTS);
            if (m == null) continue;
            for (var p : level.players()) if (p.distanceTo(g) < 80.0F) p.sendSystemMessage(Kit.text("beast.chief", g.getName().getString(), m.getDisplayName()).withStyle(ChatFormatting.DARK_RED));
            return true;
        }
        return false;
    }

    /** Veterans' clothes now and then; a chief's always, and the seal of those strong enough to call. */
    @SubscribeEvent
    public void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Guard g) || !(g.level() instanceof ServerLevel level)) return;
        Look.Worn w = Look.of(g);
        if (w == null) return;
        Bands.Band b = Bands.byId(level, GuardOwnership.getOwner(g));
        boolean own = b == null && !g.getPersistentData().getBoolean("rallyguard:kin"), chief = w.tier() == Look.CHIEF;
        if (own || chief || w.tier() == Look.VETERAN && level.random.nextInt(6) == 0) drop(event, g, new ItemStack(ModItems.outfit(w.culture(), chief)));
        if (g.getPersistentData().getBoolean(SEAL)) drop(event, g, new ItemStack(ModItems.seal(w.culture(), false)));
    }

    private static void drop(LivingDropsEvent event, Guard g, ItemStack s) {
        event.getDrops().add(new net.minecraft.world.entity.item.ItemEntity(g.level(), g.getX(), g.getY() + 0.5D, g.getZ(), s));
    }

    // ==== Banner and totem ====

    record Arms(DyeColor base, Object[] layers) {
    }

    private static Arms arms(Culture c) {
        return switch (c) {
            case FOREST -> new Arms(DyeColor.GREEN, new Object[]{BannerPatterns.GRADIENT_UP, DyeColor.BLACK, BannerPatterns.STRIPE_CENTER, DyeColor.BROWN, BannerPatterns.FLOWER, DyeColor.LIME});
            case DESERT -> new Arms(DyeColor.ORANGE, new Object[]{BannerPatterns.STRIPE_BOTTOM, DyeColor.YELLOW, BannerPatterns.TRIANGLES_BOTTOM, DyeColor.RED, BannerPatterns.CIRCLE_MIDDLE, DyeColor.YELLOW});
            case SNOW -> new Arms(DyeColor.WHITE, new Object[]{BannerPatterns.GRADIENT, DyeColor.LIGHT_BLUE, BannerPatterns.CROSS, DyeColor.CYAN, BannerPatterns.RHOMBUS_MIDDLE, DyeColor.WHITE});
            case PLAINS -> new Arms(DyeColor.RED, new Object[]{BannerPatterns.HALF_VERTICAL, DyeColor.WHITE, BannerPatterns.STRAIGHT_CROSS, DyeColor.YELLOW, BannerPatterns.BORDER, DyeColor.YELLOW});
            case WILD -> new Arms(DyeColor.GRAY, new Object[]{BannerPatterns.STRIPE_DOWNLEFT, DyeColor.BLACK, BannerPatterns.STRIPE_DOWNRIGHT, DyeColor.BLACK, BannerPatterns.SKULL, DyeColor.WHITE});
            case ASH -> new Arms(DyeColor.BLACK, new Object[]{BannerPatterns.GRADIENT_UP, DyeColor.RED, BannerPatterns.TRIANGLE_BOTTOM, DyeColor.ORANGE, BannerPatterns.PIGLIN, DyeColor.ORANGE});
            case VOID -> new Arms(DyeColor.PURPLE, new Object[]{BannerPatterns.GRADIENT, DyeColor.BLACK, BannerPatterns.GRADIENT_UP, DyeColor.BLACK, BannerPatterns.CIRCLE_MIDDLE, DyeColor.MAGENTA, BannerPatterns.RHOMBUS_MIDDLE, DyeColor.WHITE});
            case SEA -> new Arms(DyeColor.BLACK, new Object[]{BannerPatterns.TRIANGLES_BOTTOM, DyeColor.CYAN, BannerPatterns.STRIPE_BOTTOM, DyeColor.CYAN, BannerPatterns.SKULL, DyeColor.WHITE});
        };
    }

    @SuppressWarnings("unchecked")
    static BannerPatternLayers patterns(ServerLevel level, Culture c) {
        HolderLookup.RegistryLookup<BannerPattern> all = level.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN);
        BannerPatternLayers.Builder b = new BannerPatternLayers.Builder();
        Object[] l = arms(c).layers;
        for (int i = 0; i < l.length; i += 2) {
            DyeColor color = (DyeColor) l[i + 1];
            all.get((ResourceKey<BannerPattern>) l[i]).ifPresent(h -> b.add(h, color));
        }
        return b.build();
    }

    static ItemStack banner(ServerLevel level, Culture c) {
        ItemStack s = new ItemStack(BannerBlock.byColor(arms(c).base));
        s.set(DataComponents.BANNER_PATTERNS, patterns(level, c));
        return s;
    }

    static boolean plant(ServerLevel level, BlockPos p, Culture c, int rotation) {
        if (!Camps.put(level, p, BannerBlock.byColor(arms(c).base).defaultBlockState().setValue(BannerBlock.ROTATION, rotation))) return false;
        if (level.getBlockEntity(p) instanceof BannerBlockEntity e) {
            e.fromItem(banner(level, c), arms(c).base);
            e.setChanged();
            level.sendBlockUpdated(p, e.getBlockState(), e.getBlockState(), 3);
        }
        return true;
    }

    /** What stands in the middle of their camp, so nobody needs the name to know whose it is. */
    static void totem(ServerLevel level, Culture c, BlockPos p) {
        Block[] pole = switch (c) {
            case FOREST -> new Block[]{Blocks.MOSS_BLOCK, Blocks.STRIPPED_SPRUCE_LOG, Blocks.SPRUCE_LOG, Blocks.CARVED_PUMPKIN, Blocks.AZALEA_LEAVES};
            case DESERT -> new Block[]{Blocks.CHISELED_SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.CHISELED_RED_SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.GOLD_BLOCK};
            case SNOW -> new Block[]{Blocks.PACKED_ICE, Blocks.PACKED_ICE, Blocks.BLUE_ICE, Blocks.PACKED_ICE, Blocks.SOUL_LANTERN};
            case PLAINS -> new Block[]{Blocks.STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS, Blocks.OAK_FENCE, Blocks.OAK_FENCE};
            case SEA -> new Block[]{Blocks.DARK_PRISMARINE, Blocks.STRIPPED_OAK_LOG, Blocks.PRISMARINE_BRICKS, Blocks.BARREL, Blocks.SEA_LANTERN};
            case ASH -> new Block[]{Blocks.BASALT, Blocks.CHISELED_POLISHED_BLACKSTONE, Blocks.BASALT, Blocks.GILDED_BLACKSTONE, Blocks.SHROOMLIGHT};
            case VOID -> new Block[]{Blocks.OBSIDIAN, Blocks.PURPUR_PILLAR, Blocks.CRYING_OBSIDIAN, Blocks.PURPUR_PILLAR, Blocks.DRAGON_HEAD};
            case WILD -> new Block[]{Blocks.BONE_BLOCK, Blocks.BONE_BLOCK, Blocks.MUD_BRICKS, Blocks.BONE_BLOCK, Blocks.SKELETON_SKULL};
        };
        int y = 0;
        for (Block b : pole) {
            if (!Camps.put(level, p.above(y), b.defaultBlockState())) return;
            if (b == Blocks.AZALEA_LEAVES) level.setBlock(p.above(y), b.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true), 3);
            y++;
        }
        if (c == Culture.FOREST) for (int[] o : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) Camps.put(level, p.offset(o[0], 4, o[1]), Blocks.AZALEA_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true));
        if (c == Culture.WILD) for (int[] o : new int[][]{{1, 0}, {-1, 0}}) Camps.put(level, p.offset(o[0], 2, o[1]), Blocks.BONE_BLOCK.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.X));
        if (c == Culture.PLAINS) plant(level, p.above(y), c, 0);
        else plant(level, p.offset(2, 0, 0), c, 0);
    }
}
