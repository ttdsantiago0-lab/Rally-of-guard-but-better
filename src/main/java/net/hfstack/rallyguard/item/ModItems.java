package net.hfstack.rallyguard.item;

import net.hfstack.rallyguard.RallyOfTheGuard;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Ported from the Forge 1.20.1 {@code ModItems} (which used
 * {@code net.minecraftforge.registries.DeferredRegister}/{@code RegistryObject} and
 * {@code net.minecraftforge.event.BuildCreativeModeTabContentsEvent}).
 * NeoForge equivalents verified against Guard Villagers' own real 1.21.1 source
 * (GuardItems.java / GuardVillagers.java):
 * <ul>
 *   <li>{@code net.neoforged.neoforge.registries.DeferredRegister}/{@code DeferredHolder},
 *       keyed by {@code Registries.ITEM} (same pattern GuardItems.java uses).</li>
 *   <li>{@code net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent} - package
 *       moved from {@code net.minecraftforge.event} to {@code net.neoforged.neoforge.event}.</li>
 * </ul>
 * Registry names ("scroll_of_rallying", "commanders_ledger") and the {@code stacksTo(1)}
 * item property are preserved exactly from the Forge port.
 */
public final class ModItems {
    public static final DeferredRegister<Item> REGISTER =
            DeferredRegister.create(Registries.ITEM, RallyOfTheGuard.MOD_ID);

    public static final DeferredHolder<Item, ScrollOfRallyingItem> SCROLL_OF_RALLYING =
            REGISTER.register("scroll_of_rallying",
                    () -> new ScrollOfRallyingItem(new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<Item, CommandersLedgerItem> COMMANDERS_LEDGER =
            REGISTER.register("commanders_ledger",
                    () -> new CommandersLedgerItem(new Item.Properties().stacksTo(1)));

    // 2026-11-06: the Roman shield in five tiers (docs/ESCOLTA_Y_TESTUDO.md §5). Uses: a vanilla shield has 336.
    public static final DeferredHolder<Item, ScutumItem> SCUTUM_WOOD = REGISTER.register("scutum_wood",
            () -> new ScutumItem(new Item.Properties().durability(240), s -> s.is(net.minecraft.tags.ItemTags.PLANKS)));
    /** The iron scutum (the first one, 2026-11-06 - its id stays "scutum"). */
    public static final DeferredHolder<Item, ScutumItem> SCUTUM = REGISTER.register("scutum",
            () -> new ScutumItem(new Item.Properties().durability(672), s -> s.is(net.neoforged.neoforge.common.Tags.Items.INGOTS_IRON)));
    public static final DeferredHolder<Item, ScutumItem> SCUTUM_DIAMOND = REGISTER.register("scutum_diamond",
            () -> new ScutumItem(new Item.Properties().durability(1300), s -> s.is(net.neoforged.neoforge.common.Tags.Items.GEMS_DIAMOND)));
    public static final DeferredHolder<Item, ScutumItem> SCUTUM_NETHERITE = REGISTER.register("scutum_netherite",
            () -> new ScutumItem(new Item.Properties().durability(2000).fireResistant(),
                    s -> s.is(net.neoforged.neoforge.common.Tags.Items.INGOTS_NETHERITE)));
    /** Dragonsteel (Ice and Fire's dragon forge): mended with any dragonsteel ingot; only craftable with Ice and Fire. */
    public static final DeferredHolder<Item, ScutumItem> SCUTUM_DRAGONSTEEL = REGISTER.register("scutum_dragonsteel",
            () -> new ScutumItem(new Item.Properties().durability(3000).fireResistant(), s -> {
                net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem());
                return "iceandfire".equals(id.getNamespace()) && id.getPath().startsWith("dragonsteel_") && id.getPath().endsWith("_ingot");
            }));

    // F670 (D-0027): the four items of the 3-Jan demo; each has an [items] switch (recipe + effect), never the registry.
    public static final DeferredHolder<Item, net.minecraft.world.item.BlockItem> MINE = REGISTER.register("mine",
            () -> new net.minecraft.world.item.BlockItem(net.hfstack.rallyguard.block.ModBlocks.MINE.get(), new Item.Properties()));
    public static final DeferredHolder<Item, net.minecraft.world.item.BlockItem> SANDBAG = REGISTER.register("sandbag",
            () -> new net.minecraft.world.item.BlockItem(net.hfstack.rallyguard.block.ModBlocks.SANDBAG.get(), new Item.Properties()));
    public static final DeferredHolder<Item, SpearItem> SPEAR = REGISTER.register("spear",
            () -> new SpearItem(new Item.Properties()));
    public static final DeferredHolder<Item, RetreatHornItem> RETREAT_HORN = REGISTER.register("retreat_horn",
            () -> new RetreatHornItem(new Item.Properties().stacksTo(1)));
    // F676 (TRIBUTO.md §1): Tribute (no recipe: creative only for now) and the consecration altar; [items] tribute /
    // consecrationAltar switch their use, never the registry.
    public static final DeferredHolder<Item, TributeItem> TRIBUTE = REGISTER.register("tribute",
            () -> new TributeItem(new Item.Properties().stacksTo(7)));
    public static final DeferredHolder<Item, net.minecraft.world.item.BlockItem> CONSECRATION_ALTAR = REGISTER.register("consecration_altar",
            () -> new net.minecraft.world.item.BlockItem(net.hfstack.rallyguard.block.ModBlocks.CONSECRATION_ALTAR.get(), new Item.Properties()));

    public static final DeferredHolder<Item, net.minecraft.world.item.BlockItem> MARKET = REGISTER.register("market",
            () -> new net.minecraft.world.item.BlockItem(net.hfstack.rallyguard.block.ModBlocks.MARKET.get(), new Item.Properties()));

    // 2026-12-31 (package power): one relic per culture, the necromancer's staff and the parachute.
    public static final DeferredHolder<Item, net.hfstack.rallyguard.power.RelicItem> ROOT_HORN = relic("root_horn", net.hfstack.rallyguard.power.RelicItem.Kind.ROOTS);
    public static final DeferredHolder<Item, net.hfstack.rallyguard.power.RelicItem> SIMOOM_JAR = relic("simoom_jar", net.hfstack.rallyguard.power.RelicItem.Kind.STORM);
    public static final DeferredHolder<Item, net.hfstack.rallyguard.power.RelicItem> FROST_HEART = relic("frost_heart", net.hfstack.rallyguard.power.RelicItem.Kind.FROST);
    public static final DeferredHolder<Item, net.hfstack.rallyguard.power.RelicItem> WAR_STANDARD = relic("war_standard", net.hfstack.rallyguard.power.RelicItem.Kind.STANDARD);
    public static final DeferredHolder<Item, net.hfstack.rallyguard.power.RelicItem> EMBER_CROWN = relic("ember_brazier", net.hfstack.rallyguard.power.RelicItem.Kind.EMBER);
    public static final DeferredHolder<Item, net.hfstack.rallyguard.power.RelicItem> RIFT_EYE = relic("rift_eye", net.hfstack.rallyguard.power.RelicItem.Kind.RIFT);
    public static final DeferredHolder<Item, net.hfstack.rallyguard.power.RelicItem> TIDE_SHELL = relic("tide_shell", net.hfstack.rallyguard.power.RelicItem.Kind.TIDE);
    public static final DeferredHolder<Item, net.hfstack.rallyguard.power.RelicItem> PACK_TOTEM = relic("pack_totem", net.hfstack.rallyguard.power.RelicItem.Kind.PACK);
    public static final DeferredHolder<Item, net.hfstack.rallyguard.power.BoneStaffItem> BONE_STAFF = REGISTER.register("bone_staff", net.hfstack.rallyguard.power.BoneStaffItem::new);
    /** Makes a mage of whoever holds it ({@code power/Schools}). */
    public static final DeferredHolder<Item, Item> SCEPTRE = REGISTER.register("mage_sceptre", () -> new Item(new Item.Properties().stacksTo(1)) {
        @Override
        public void appendHoverText(net.minecraft.world.item.ItemStack stack, TooltipContext context, java.util.List<net.minecraft.network.chat.Component> lines, net.minecraft.world.item.TooltipFlag flag) {
            for (int i = 1; i <= 3; i++) lines.add(net.minecraft.network.chat.Component.translatable("tooltip.rallyguard.mage_sceptre." + i).withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    });
    /** Makes a gunner of whoever holds it ({@code campaign/Gunner}). */
    public static final DeferredHolder<Item, Item> RAMROD = REGISTER.register("ramrod", () -> new Item(new Item.Properties().stacksTo(1)) {
        @Override
        public void appendHoverText(net.minecraft.world.item.ItemStack stack, TooltipContext context, java.util.List<net.minecraft.network.chat.Component> lines, net.minecraft.world.item.TooltipFlag flag) {
            for (int i = 1; i <= 2; i++) lines.add(net.minecraft.network.chat.Component.translatable("tooltip.rallyguard.ramrod." + i).withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    });
    // the arena's: a quick short sword, a trident that keeps them away, and the net
    public static final DeferredHolder<Item, Item> GLADIUS = REGISTER.register("gladius", () -> new net.minecraft.world.item.SwordItem(net.minecraft.world.item.Tiers.IRON, new Item.Properties().rarity(net.minecraft.world.item.Rarity.UNCOMMON).durability(500)
            .attributes(net.minecraft.world.item.SwordItem.createAttributes(net.minecraft.world.item.Tiers.IRON, 3, -1.7F))));
    public static final DeferredHolder<Item, Item> FUSCINA = REGISTER.register("fuscina", () -> new net.minecraft.world.item.SwordItem(net.minecraft.world.item.Tiers.IRON, new Item.Properties().rarity(net.minecraft.world.item.Rarity.UNCOMMON).durability(500)
            .attributes(net.minecraft.world.item.SwordItem.createAttributes(net.minecraft.world.item.Tiers.IRON, 5, -2.8F).withModifierAdded(net.minecraft.world.entity.ai.attributes.Attributes.ENTITY_INTERACTION_RANGE,
                    new net.minecraft.world.entity.ai.attributes.AttributeModifier(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("rallyguard", "fuscina_reach"), 1.5D, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE), net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                    .withModifierAdded(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_KNOCKBACK, new net.minecraft.world.entity.ai.attributes.AttributeModifier(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("rallyguard", "fuscina_push"), 0.8D, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE), net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND))));
    public static final DeferredHolder<Item, Item> NET = REGISTER.register("arena_net", () -> new net.hfstack.rallyguard.friends.Gladiators.NetItem(new Item.Properties().durability(64)));
    private static final java.util.Map<net.hfstack.rallyguard.friends.Gladiators.Mail, DeferredHolder<Item, Item>> BARDINGS = new java.util.EnumMap<>(net.hfstack.rallyguard.friends.Gladiators.Mail.class);

    static {
        for (var m : net.hfstack.rallyguard.friends.Gladiators.Mail.values()) BARDINGS.put(m, REGISTER.register("beast_mail_" + m.name().toLowerCase(java.util.Locale.ROOT), () -> new net.hfstack.rallyguard.friends.Gladiators.BardingItem(m, new Item.Properties().stacksTo(8))));
    }

    public static Item barding(net.hfstack.rallyguard.friends.Gladiators.Mail m) {
        return BARDINGS.get(m).get();
    }

    private static final java.util.Map<String, DeferredHolder<Item, Item>> PLANS = new java.util.LinkedHashMap<>();

    static {
        for (String w : WorkPlanItem.WORKS) PLANS.put(w, REGISTER.register("work_plan_" + w, () -> new WorkPlanItem(w, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON))));
    }

    public static Item plan(String work) {
        return PLANS.get(work).get();
    }

    /** The planning table, folded: opens the battle planner wherever one stands. */
    public static final DeferredHolder<Item, Item> BATTLE_MAP = REGISTER.register("battle_map", () -> new Item(new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON)) {
        @Override
        public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
            if (player instanceof net.minecraft.server.level.ServerPlayer p) net.hfstack.rallyguard.force.PlannerService.open(p);
            return net.minecraft.world.InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
        }

        @Override
        public void appendHoverText(net.minecraft.world.item.ItemStack stack, TooltipContext context, java.util.List<net.minecraft.network.chat.Component> lines, net.minecraft.world.item.TooltipFlag flag) {
            lines.add(net.minecraft.network.chat.Component.translatable("tooltip.rallyguard.battle_map").withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    });

    public static final DeferredHolder<Item, Item> WAR_MAP = REGISTER.register("war_map",
            () -> new net.minecraft.world.item.BlockItem(net.hfstack.rallyguard.block.ModBlocks.WAR_MAP.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> TANDEM_SADDLE = REGISTER.register("tandem_saddle", () -> new Item(new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON)) {
        @Override
        public void appendHoverText(net.minecraft.world.item.ItemStack stack, TooltipContext context, java.util.List<net.minecraft.network.chat.Component> lines, net.minecraft.world.item.TooltipFlag flag) {
            for (int i = 1; i <= 2; i++) lines.add(net.minecraft.network.chat.Component.translatable("tooltip.rallyguard.tandem_saddle." + i).withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    });
    /** A faction's clothes for your own guards: its troops', and its chief's. */
    private static final java.util.Map<String, DeferredHolder<Item, Item>> OUTFITS = new java.util.LinkedHashMap<>();

    static {
        for (var c : net.hfstack.rallyguard.faction.Culture.values()) for (boolean chief : new boolean[]{false, true}) {
            String id = (chief ? "regalia_" : "outfit_") + c.name().toLowerCase(java.util.Locale.ROOT);
            OUTFITS.put(id, REGISTER.register(id, () -> new net.hfstack.rallyguard.faction.OutfitItem(c, chief ? net.hfstack.rallyguard.faction.Look.CHIEF : net.hfstack.rallyguard.faction.Look.VETERAN,
                    new Item.Properties().stacksTo(16).rarity(chief ? net.minecraft.world.item.Rarity.RARE : net.minecraft.world.item.Rarity.COMMON))));
        }
    }

    /** Calls a culture's beast of war to one's side ({@code faction/WarBeasts}). */
    private static final java.util.Map<String, DeferredHolder<Item, Item>> SEALS = new java.util.LinkedHashMap<>();

    static {
        for (var c : net.hfstack.rallyguard.faction.Culture.values()) for (boolean great : new boolean[]{false, true}) {
            String id = (great ? "great_seal_" : "war_seal_") + c.name().toLowerCase(java.util.Locale.ROOT);
            SEALS.put(id, REGISTER.register(id, () -> new net.hfstack.rallyguard.faction.WarBeasts.SealItem(c, great, new Item.Properties().stacksTo(4).fireResistant().rarity(great ? net.minecraft.world.item.Rarity.EPIC : net.minecraft.world.item.Rarity.RARE))));
        }
    }

    public static Item seal(net.hfstack.rallyguard.faction.Culture c, boolean great) {
        return SEALS.get((great ? "great_seal_" : "war_seal_") + c.name().toLowerCase(java.util.Locale.ROOT)).get();
    }

    public static Item outfit(net.hfstack.rallyguard.faction.Culture c, boolean chief) {
        return OUTFITS.get((chief ? "regalia_" : "outfit_") + c.name().toLowerCase(java.util.Locale.ROOT)).get();
    }
    public static final DeferredHolder<Item, Item> HARPOON = REGISTER.register("harpoon", () -> new net.hfstack.rallyguard.campaign.Fleet.Harpoon(new Item.Properties().durability(96)));
    public static final DeferredHolder<Item, Item> PARACHUTE = REGISTER.register("parachute", () -> new Item(new Item.Properties().durability(48)) {
        @Override
        public void appendHoverText(net.minecraft.world.item.ItemStack stack, TooltipContext context, java.util.List<net.minecraft.network.chat.Component> lines, net.minecraft.world.item.TooltipFlag flag) {
            lines.add(net.minecraft.network.chat.Component.translatable("tooltip.rallyguard.parachute").withStyle(net.minecraft.ChatFormatting.GRAY));
        }
    });
    /** Only ever seen above somebody's head. */
    public static final DeferredHolder<Item, Item> CANOPY = REGISTER.register("canopy", () -> new Item(new Item.Properties()));

    private static DeferredHolder<Item, net.hfstack.rallyguard.power.RelicItem> relic(String id, net.hfstack.rallyguard.power.RelicItem.Kind kind) {
        return REGISTER.register(id, () -> new net.hfstack.rallyguard.power.RelicItem(kind));
    }

    public static net.hfstack.rallyguard.power.RelicItem relic(net.hfstack.rallyguard.power.RelicItem.Kind kind) {
        return (switch (kind) {
            case ROOTS -> ROOT_HORN;
            case STORM -> SIMOOM_JAR;
            case FROST -> FROST_HEART;
            case STANDARD -> WAR_STANDARD;
            case PACK -> PACK_TOTEM;
            case TIDE -> TIDE_SHELL;
            case EMBER -> EMBER_CROWN;
            case RIFT -> RIFT_EYE;
        }).get();
    }

    private ModItems() {
    }

    /**
     * Adds both items to the vanilla "Tools and Utilities" creative tab -
     * same tab the Forge 1.20.1 port used.
     */
    public static void registerCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(SCROLL_OF_RALLYING.get());
            event.accept(COMMANDERS_LEDGER.get());
        }
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) event.accept(SANDBAG.get()); // F670
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) event.accept(TRIBUTE.get()); // F676
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(CONSECRATION_ALTAR.get());
            event.accept(MARKET.get());
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(SCUTUM_WOOD.get());
            event.accept(SCUTUM.get());
            event.accept(SCUTUM_DIAMOND.get());
            event.accept(SCUTUM_NETHERITE.get());
            event.accept(SCUTUM_DRAGONSTEEL.get());
            event.accept(SPEAR.get()); // F670
            for (var kind : net.hfstack.rallyguard.power.RelicItem.Kind.values()) event.accept(relic(kind));
            event.accept(BONE_STAFF.get());
            event.accept(SCEPTRE.get());
            event.accept(BATTLE_MAP.get());
            event.accept(WAR_MAP.get());
            event.accept(TANDEM_SADDLE.get());
            PLANS.values().forEach(o -> event.accept(o.get()));
            event.accept(RAMROD.get());
            event.accept(GLADIUS.get());
            event.accept(FUSCINA.get());
            event.accept(NET.get());
            BARDINGS.values().forEach(o -> event.accept(o.get()));
            OUTFITS.values().forEach(o -> event.accept(o.get()));
            SEALS.values().forEach(o -> event.accept(o.get()));
            event.accept(PARACHUTE.get());
            event.accept(HARPOON.get());
            event.accept(MINE.get());
            event.accept(RETREAT_HORN.get());
            event.accept(SANDBAG.get());
            event.accept(TRIBUTE.get()); // F676
            event.accept(CONSECRATION_ALTAR.get());
        }
    }
}
