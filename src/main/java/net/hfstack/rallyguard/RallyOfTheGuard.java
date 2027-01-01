package net.hfstack.rallyguard;

import com.mojang.logging.LogUtils;
import net.hfstack.rallyguard.combat.RangedFire;
import net.hfstack.rallyguard.compat.McaMobCompat;
import net.hfstack.rallyguard.compat.ScorchedGunsCompat;
import net.hfstack.rallyguard.config.RallyConfig;
import net.hfstack.rallyguard.effect.ModEffects;
import net.hfstack.rallyguard.event.CommanderDeathHandler;
import net.hfstack.rallyguard.event.GuardFallDamageHandler;
import net.hfstack.rallyguard.event.GuardRosterCleanupHandler;
import net.hfstack.rallyguard.event.GuardMountDisciplineHandler;
import net.hfstack.rallyguard.event.GuardStanceHandler;
import net.hfstack.rallyguard.event.HiredGuardsNeutralityHandler;
import net.hfstack.rallyguard.event.InteractGuardHandler;
import net.hfstack.rallyguard.event.RallyFriendlyFireHandler;
import net.hfstack.rallyguard.item.ModItems;
import net.hfstack.rallyguard.network.NetworkBootstrap;
import net.hfstack.rallyguard.screen.ModMenus;
import net.hfstack.rallyguard.util.GuardVillagersConfigPatcher;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * Constructor shape (ModContainer, IEventBus) and the {@code @Mod(MOD_ID)} annotation
 * package are the modern NeoForge 1.21.1 entry point idiom, verified against Guard
 * Villagers' own real NeoForge 1.21.1 source (tallestegg.guardvillagers.GuardVillagers)
 * during Phase 0 - not guessed or carried over from the Forge 1.20.1
 * (FMLJavaModLoadingContext.get()) style.
 * <p>
 * Phase 2C added: the hire-menu registry ({@link ModMenus#register}) and the guard
 * interaction handler ({@link InteractGuardHandler}), registered on
 * {@code net.neoforged.neoforge.common.NeoForge.EVENT_BUS} - the NeoForge equivalent of
 * Forge's {@code MinecraftForge.EVENT_BUS} (same pattern Guard Villagers' own
 * {@code GuardVillagers.java} uses for its own game-event handlers).
 * <p>
 * Phase 2D adds: {@link NetworkBootstrap#register}, subscribed on the mod event bus
 * exactly like Guard Villagers' own {@code modEventBus.addListener(this::register)} -
 * registers the three Commander's Ledger network payloads
 * (open-guard-command/guard-action/guard-list). No UI consumes them yet (that is Phase
 * 2E's Commander's Ledger GUI); this stage only wires the network layer itself, per
 * PORTING_PLAN.md section 10.
 * <p>
 * Phase 2E-2F-2G-2I add: the Commander's Ledger item/GUI, patrol (already driven by
 * Phase 2D's typed API against Guard Villagers' own WalkBackToCheckPointGoal), the
 * Scroll of Rallying, and {@link GuardVillagersConfigPatcher#onCommonSetup} (forces
 * Guard Villagers' {@code followHero} config off - a real prerequisite for both the
 * Scroll of Rallying's follow behavior and guard combat backup, per PORTING_PLAN.md
 * section 17.2 point 4).
 * <p>
 * Phase 2H adds: {@link RallyFriendlyFireHandler} (owner can't accidentally hurt their
 * own following/rallied guard) and {@link HiredGuardsNeutralityHandler} (a player's own
 * hired guards don't turn on them after they hit a guard that isn't theirs) - both
 * registered on {@code NeoForge.EVENT_BUS} the same way as {@link InteractGuardHandler}.
 * This is the last stage of the original porting plan; everything past this point is
 * user-directed expansion (see PORTING_PLAN.md and the published roadmap).
 */
@Mod(RallyOfTheGuard.MOD_ID)
public final class RallyOfTheGuard {
    public static final String MOD_ID = "rallyguard";
    private static final Logger LOGGER = LogUtils.getLogger();

    public RallyOfTheGuard(ModContainer container, IEventBus modEventBus) {
        net.hfstack.rallyguard.block.ModBlocks.register(modEventBus); // F670: mine, sandbag, recipe condition
        ModItems.REGISTER.register(modEventBus);
        net.hfstack.rallyguard.campaign.ConsecratedPower.init(); // its component goes with the others
        net.hfstack.rallyguard.item.Consecration.COMPONENTS.register(modEventBus); // F676: rallyguard:consecrated
        ModEffects.REGISTER.register(modEventBus);
        ModMenus.register(modEventBus);
        modEventBus.addListener(ModItems::registerCreativeTabContents);
        modEventBus.addListener(NetworkBootstrap::register);
        modEventBus.addListener(GuardVillagersConfigPatcher::onCommonSetup);

        NeoForge.EVENT_BUS.register(new InteractGuardHandler());
        NeoForge.EVENT_BUS.register(net.hfstack.rallyguard.item.Consecration.class); // F676: tooltip + player-side decay
        NeoForge.EVENT_BUS.register(new RallyFriendlyFireHandler());
        NeoForge.EVENT_BUS.register(net.hfstack.rallyguard.order.Escort.class); // 2026-11-06: screening shields face the shooter
        NeoForge.EVENT_BUS.register(net.hfstack.rallyguard.combat.Testudo.class); // 2026-11-06: the testudo's roof and flanks
        NeoForge.EVENT_BUS.register(net.hfstack.rallyguard.combat.Scutum.class); // 2026-11-06: a blocked breath leaves no burn
        NeoForge.EVENT_BUS.register(new HiredGuardsNeutralityHandler());
        NeoForge.EVENT_BUS.register(new GuardFallDamageHandler());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.event.ArrowCleanup()); // F504: [scale] arrowTtlTicks (100 by default since F564)
        NeoForge.EVENT_BUS.register(new GuardRosterCleanupHandler());
        NeoForge.EVENT_BUS.register(new GuardStanceHandler());
        NeoForge.EVENT_BUS.register(new GuardMountDisciplineHandler());
        NeoForge.EVENT_BUS.register(new CommanderDeathHandler());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.command.CaptainSuccession());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.veterancy.VeterancyEvents());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.tactics.Tactics());
        NeoForge.EVENT_BUS.addListener(net.hfstack.rallyguard.block.MineBlock::onDetonate); // F682: [items] mineSparesOwner
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.force.ForceCommands());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.event.PlannerTableHandler());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.force.PlannerFog.Events()); // F618: fog memory per player, off on logout
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.veterancy.ContactAlarm.Events()); // F649: contact alarm in the chat
        NeoForge.EVENT_BUS.register(new RangedFire());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.combat.MasteryEffects()); // E3A A8
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.combat.WeaponOnHit()); // F567: [combat] weaponOnHit
        // E1-E/F: admin tools - /rally debug ..., /rally sim ..., Rally's own perf counters.
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.debug.RallyCommands());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.debug.Perf());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.debug.SimRunner());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.debug.SimAutorun()); // CI headless sim
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.demo.DemoGuide()); // F669: /rally demo's guide
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.demo.DemoRehearsal()); // F669: its CI rehearsal (preset demo)

        // 2026-12-30: the friends' server version (package friends).
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.WarCommands());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.VillageTribute());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.Boarding());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.Bomber());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.Duels());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.Uniforms());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.HqAlarm());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.GiftGuard());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.Medic());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.GuardCrimes());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.Mage());
        if (net.neoforged.fml.ModList.get().isLoaded("ars_nouveau")) NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.Glyphs());
        if (Boolean.getBoolean("rally.mageTest")) NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.MageSelfTest());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.Arena());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.power.Relics()); // 2026-12-31
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.power.Necromancer());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.power.Parachutes());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.power.Powers());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.power.Ambush());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.power.Techniques()); // 2027-01-01
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.power.Arts());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Spoils());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Diplomacy());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Loyalty());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Wings());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Seats());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Pilots());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Quartermaster());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Fleet());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Agents());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Beyond());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Growth());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.PackMule());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Watch());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Bulwark());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.BlastTest());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Barracks());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.RareDeeds());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.power.ArtsSweep());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.power.Schools());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Prisoners());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Bounties());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Bolts());
        if (net.hfstack.rallyguard.campaign.CreateRadars.installed()) NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.CreateRadars());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.Boarders());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Pirates());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.Gladiators());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Gunner());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.Public.Events());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.faction.WarBeasts());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Kin());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.faction.OutfitItem.Events());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.power.CasterGoal.Hook());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.power.Training());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.TandemSaddle());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Kit());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Travel());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Markets());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Caravans());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Chronicle());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Bands());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Wilds());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Chiefs());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Grand());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Crafts());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Catapults());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Bazaar());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Guide());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.PackRules());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Missions());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Engineers());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Blueprints());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Duties());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.Carts());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.ConsecratedPower());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.CampaignSelfTest());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.CreateSelfTest());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.NightSelfTest());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.BalanceTest());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.DaySelfTest());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.AirSelfTest());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.FactionSelfTest());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.campaign.PowersSelfTest());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.RareEffects());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.FriendsSelfTest());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.PackSelfTest());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.ArmiesPerfTest());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.PlayersPerfTest());
        NeoForge.EVENT_BUS.register(new net.hfstack.rallyguard.friends.PackTrace());

        // E1: Rally's own settings (config/rallyguard-common.toml).
        container.registerConfig(ModConfig.Type.COMMON, RallyConfig.SPEC);

        // Phase 3H: optional integrations - each is null (and nothing registers) when the
        // other mod isn't installed.
        ScorchedGunsCompat scorchedGuns = ScorchedGunsCompat.createIfLoaded();
        if (scorchedGuns != null) NeoForge.EVENT_BUS.register(scorchedGuns);
        McaMobCompat.registerIfLoaded();

        LOGGER.info("[{}] Loaded (NeoForge 1.21.1, MC 1.21.1): items, mob effects, guard "
                + "hiring/ownership, Commander's Ledger (networking + GUI + patrol), "
                + "Scroll of Rallying, the Guard Villagers followHero patch, and "
                + "friendly-fire/neutrality (Phase 2H) registered. Original porting plan "
                + "complete.", MOD_ID);
    }
}
