# Rally of the Guard — NeoForge 1.21.1 port

Private Minecraft mod. Not for public release. Single-player / small modpack
("veamos" Modrinth profile) use only. This file is what a fresh Claude Code
session reads automatically on startup — it exists so a new session (run by
the user directly in their own terminal, with their own Gradle/JDK 17+
toolchain) has the essential context immediately, without reading the whole
of `PORTING_PLAN.md` cold. `PORTING_PLAN.md` is the full, numbered running
design log — read it for the "why" behind any decision; this file is only
the "don't break these things" summary.

## Standing rules (do not violate)

- **Never use `github.com/ShackleSailorTrek/guard-villagers`** — it's a
  known trojanized fork. The real upstream is the official Guard Villagers
  mod; if in doubt, ask the user before adding any dependency on a
  "guard-villagers"-named repo.
- **Git commit messages** must end with:
  ```
  Co-Authored-By: Claude Sonnet 5 <noreply@anthropic.com>
  Claude-Session: https://claude.ai/code/session_016MsxyJgX8Ni6kFosnnWk4F
  ```
  (A genuinely new Claude Code session should use its own session's
  attribution footer per its own system prompt, not necessarily copy this
  literal line — but keep *some* clear co-authorship trailer, and never
  silently drop attribution.)
- **Never force-push, never skip git hooks (`--no-verify`), never use `-i`
  git flags** (interactive rebase/add — no interactive input is available).
- **Never claim a build succeeded, a bug is fixed, or a web/API claim is
  true without real, direct confirmation** — either the command's own
  output in front of you, or the user's own in-game/gameplay confirmation.
  Optimistic guessing has caused real confusion in this project before.
- **Before any first-time use of a NeoForge/Minecraft API**, verify against
  real source or two independent sources (javadoc, decompiled NeoForge
  source, or the NeoForge/Minecraft wiki) rather than assuming Forge 1.20.1
  knowledge carries over unchanged — many APIs were renamed or restructured
  in the Forge→NeoForge and 1.20.1→1.21.1 transition.
- **Prefer composition over mixins.** Use public NeoForge APIs/events first. Since
  2026-09-28 the user allows small, targeted mixins when no public API can do the job
  ("no tan rígido, confío en ti"): keep each one narrow, owned-guard-only where it
  touches Guard Villagers, and documented with why no API sufficed. Current list:
  `mixin/GuardHeroOfTheVillageMixin` (Hero of the Village no longer shields anyone
  from owned guards); `mixin/sim/MobAiLodMixin` (F127, SIMULATION ONLY: skips
  `Mob#serverAiStep` for sim mobs under tag `lod:ai:N:D`; off everywhere else);
  `mixin/sim/GuardMeleeSyncMixin` (F193/F232, IN PLAY by default since F232, key `[combat] meleeSync`: owned guard holds a melee blow while the target is in i-frames; `require = 0`; sim tags `melee:sync` / `off:meleeSync` force it; F679 adds a RETURN inject there: an owned guard with a spear strikes from +1 block, key `[items] spearReach`); `mixin/GuardFollowShieldMixin` (F689: an owned guard in an ordered retreat does not start GV's `FollowShieldGuards`; key `[fieldManual] followShieldDuringRetreat`, default true = off; sim tag `retreat:noFollow`; `require = 0`).
- Only delete files after explicit permission in-session; this repo has no
  standing blanket delete permission.

## Working economically (user budget is limited)

- Do NOT read `PORTING_PLAN.md` whole (2200+ lines): read its last section (`tail -n 120`) and `grep` for the rest.
- Current delivery plan and the prompt to execute: `docs/PLAN_ENTREGAS.md`, `docs/PROMPT_E1.md`, `docs/DECISIONES_TACTICAS.md`.
- Add at most ~40 lines per phase to `PORTING_PLAN.md`; update only "Current status" here. No unrequested new docs.
- `octetus/` holds third-party jars (MCA addons) on the user's machine only; it is git-ignored and absent in the cloud.

## Which model does what (David, 2026-11-11)

David picks the model when he opens a session; a session cannot switch itself. At start, compare your model with the
task. If they do not match, say so in one line before spending budget and do only the part that fits.

- **Fable (scarce: thinking only, never waiting):** (1) causal diagnosis from telemetry when something "should" win and
  does not (cavalry, planner); (2) experiment design: hypothesis, arms, metric, n, stop rule, written as a "ficha" in the
  queue; (3) tactical-engine architecture: threat aggregation, tick budget, degradation, anything about cost at 400+
  guards; (4) audit before a result becomes a default (n, seeds, arena overfitting) and review of mixins; (5) the
  retreat / morale decision model.
- **Sonnet or Opus (default, everything else):** implement a ficha exactly as written, sim tags and scenarios, CI,
  dispatching and waiting on batches, `tools/resumen.py`, MANUAL / AVANCE updates, regression, jars.
- Fable never waits on CI: it writes fichas and ends. An executor session runs them. The next Fable session reads only
  `summary.md` and the ficha's verdict line.
- **Statistical rule (David approved, 2026-11-11: "usemos todas las corridas necesarias"):** anything that becomes a
  default needs n >= 30 per arm with paired seeds (same seed set in every arm); n = 5-8 only to explore. Prefer a
  continuous main metric (boss health left, guard-seconds alive, time to win) over win yes/no.
- Queue: project doc `claude/RALLY_COLA_POR_MODELO.md` (each ficha is tagged with its model). The hand-off is that
  file; since 2026-11-11 David allows sub-agents inside a session if they help ("si quieres usa multiagente").

## What this project is

A port of a private Forge 1.20.1 mod to NeoForge 1.21.1. The mod adds a
"Rally of the Guard" command layer on top of the Guard Villagers mod:
players can select their owned guards and issue orders (Recall, Hold,
Muster, Attack, Reform, Retreat) through a custom screen
(`GuardCommandScreen`), including grouping guards into named squads and
mustering them into geometric formations (Line, Column, V, Circle) anchored
on a chosen point/facing.

Key packages under `src/main/java/net/hfstack/rallyguard/`:
- `formation/` — `Formation`, `FormationShape` (LINE/COLUMN/V/CIRCLE — pure
  geometry, computes per-member local offsets from anchor+yaw+spacing),
  `contract/FormationRegistry` (per-level state: last-mustered formation per
  owner, used by Reform).
- `order/` — `OrderExecutor` interface + concrete orders (`RecallOrder`,
  `HoldOrder`, `MusterOrder`, `AttackOrder`, `ReformOrder`, `RetreatOrder`),
  `OrderRegistry`.
- `network/` — C2S payloads (`IssueMusterOrderC2SPayload`,
  `IssueRetreatOrderC2SPayload`, etc.), `NetworkBootstrap`,
  `GuardCommandNetworking` (server-side resolution: `resolveOwnedGuards`,
  `musterOrder`, `retreatOrder`).
- `screen/GuardCommandScreen.java` — the in-game UI: guard roster ("the
  Ledger"), squad bar (with a "▾" quick-select button that cycles through
  known squad names AND replaces the current selection with every online
  member of that squad), Stance bar, Order bar (Recall/Hold Ground/Reform/
  Break Ranks), Target bar (target selector + Attack/Hold Fire/Release Fire),
  Muster bar (LINE/COLUMN/V/CIRCLE + Retreat).
- `order/` since 3E also holds `CommandTargeting` (shared targeting rules),
  `GuardPosts`, `TargetSpec`, `CommanderMarks` (the Ledger's sneak-click
  pointer); `contract/DirectiveRegistry` stores hold-fire + designated target.
- `event/GuardRosterCleanupHandler.java` — cleans up
  `FormationRegistry`/roster state when a guard entity is removed.

## Current status (as of 2026-11-08)

- 2026-12-26 (PORTING_PLAN.md §54): F689 mixin `GuardFollowShieldMixin` behind `retreat:noFollow` (lancers vs GV's phalanx goal in a retreat).

- 2026-12-26 (PORTING_PLAN.md §53): F682 a mine never hurts its owner's side (`[items] mineSparesOwner`); F683 the demo
  has 6 steps (the horn/refuge step is gone; rare trait = 5 + 5b, elves = 6).

- 2026-12-26 (PORTING_PLAN.md §52): F681 demo sub-step 6b (Tribute on the altar beside the plain archer; `demo/` only).

- 2026-12-26 (PORTING_PLAN.md §51): F679 spear reach for owned guards (mixin), F680 guards lay mines on HOLD
  (`combat/GuardMines`); keys `[items] spearReach` / `guardsPlaceMines`.

- 2026-12-26 (PORTING_PLAN.md §49): `/rally demo` step A (`demo/`, CI preset `demo`) and four items (mine, sandbag,
  spear, retreat horn; `block/`, `[items]` keys). First session that compiled and ran the server locally (JDK 21 here).
- 2026-11-08 (PORTING_PLAN.md §45): rules `kiteFromMelee` and `endermanFightBack` kept (round 27), bestiary map,
  regression suite (`tools/regresion.py`, CI preset `regresion`; run `python3 tools/regresion.py check` after it),
  arena structures (`village`, `corridors`, `fort`, `hall`; round 29).
- 2026-11-08 (David's answers): bow cadence 1 s is now the default (`bowCadenceTicks` = 20, new key) "but cadence must
  not be the whole answer: against a giant like Tremorzilla the answer can't be 1000 soldiers" -> round 30 (same 16
  guards vs the giants 64 couldn't beat, only the equipment tier changes: sim tag `tier:diamond|netherite|netherite+`).
  Enemy guards DO drop consecrated weapons, not always, and consecration decays no matter what (`TRIBUTO.md` §9).
- 2026-11-09: bosses = equipment, composition and MORALE (rounds 30-34: fear routed 79-90 % of guards; off -> Ignis 44 -> 100 %,
  Tremorzilla 0 -> 33 %). David: "functionality first": `[morale] fearlessRank` = 3 (veterans never fear or break); boss
  tests run with `off:morale`. Per-battle measures in `debug/sim/SimCombatStats` (dps, guardSeconds, hurt:*, aoeHits,
  wastedHits, nnDist, aggro*); training dummy = round 33. Round 35 = guards needed per threat (iron vs netherite+).
- 2026-11-10/11: guns (round 36): Scorched Guns re-arms EVERY new guard with a gun (sim blocks it via
  `scguns:GunnerChecked` unless `sg:guardGuns`; in-game kit protection = David's decision). Sim tag `redHand:<item>`.
  Pax pillagers are the hard case; stand-off volley at 60 fixes it. Tactical engine design: `docs/RALLY_TACTICAL_SYSTEM.md`
  (4 levels mapped to existing classes, phases 0-9). New `combat/FireWindows` (i-frame-aware fire; sim-only via
  `fire:spread` / `fire:sync`, OFF elsewhere until measured) and measures `iframeHits`/`iframeDmg`. Rounds 37-40 =
  guns confirmation/sweeps, coordinated fire, retreat lab (instruction RETIRARSE vs dragons), brain ceiling.

- 2026-11-08: repository made PUBLIC (license: All Rights Reserved, `LICENSE`; history scanned, no secrets). Actions now
  run free on GitHub-hosted runners; `max-parallel: 16`. Never commit secrets, mod jars or other mods' assets.

- 2026-11-07: start-to-finish plan with gates, alarms and plan B per stage: `docs/PLAN_MAESTRO.md` (map:
  `docs/campana-1000-horas.html` v2, artifact "Campaña de 1000 horas"). Tribute design v0: `docs/TRIBUTO.md`.
  Bottleneck = Claude sessions + David's 1 h/day, not machine time: fill night sweeps, read only `summary.md`.

- 2026-11-06 (PORTING_PLAN.md §44): escort v1 (`order/Escort`: ring, leash, shield screen, ward safe from our arrows),
  morale exchange rule kept (round 16), testudo (`FormationShape.TESTUDO`, `combat/Testudo`), scutum item
  (`item/ScutumItem`, `combat/Scutum`), shield up at blazes/ghasts/dragons from rank 1 (`#rallyguard:shield_threats`);
  recipes moved to the 1.21 folder `data/rallyguard/recipe/`. Design + results: `docs/ESCOLTA_Y_TESTUDO.md`. Local sims:
  refresh `runs/server/config/rallyguard-sim-scenarios.json` from `src/main/resources/rallyguard_sim/scenarios.json` first.

- 2026-11-04 (torneo de doctrinas, `docs/TORNEO_DOCTRINAS.md` §10): volley fixed (steep arc only without line of sight,
  lead re-solved with the real flight time), sim telemetry `extra.act:*`, sim kit `heavy`, tag `gv:creepers`, ronda 2
  presets (`t2-duel-*`, `t2-volea-*`, `t2-creeper`). CI: a dispatched sim is never cancelled by a later push.
  Sim guards are created WITHOUT finalizeSpawn (GV re-armed them from its loot table on their first tick: round 1
  compositions were random mixes); every run records `extra.kit:*`. Results: `docs/MANUAL_DE_CAMPO.md` (v0).

- 2026-11-03 (David): **next phase is E3-COORD** (`docs/PROMPT_E3COORD.md`), BEFORE E3C logistics. Purpose doc:
  `docs/PROPOSITO_BATTLE_PLANNER.md`. CI: `.github/workflows/build.yml` builds on every push and uploads the jar
  (artifact `rallyguard-jar`); "it compiles" = that run is green. Push only when David authorizes it.

### E3B (2026-10-09)

- E3B (PORTING_PLAN.md §43; specs `docs/PROMPT_E3B.md` + `docs/ANEXO_E3B_CORRECCIONES.md`), branch
  `claude/modest-johnson-qiv68p`: one commit per block, NOT compiled (no NeoForge maven in the cloud session;
  only a partial javac check without MC libs). Blocks: 0 + R1-R9 (E3A review fixes), G (FormationLayout,
  GroupProfile, InstructionInterpreter/Runner, group card, protocol 9), M (`morale/`), P (PlanV2 links,
  `force/Scenarios`, battle-table planner), V (mount bond, ThreatMemory, hire value, mastery v2), C1 RECON
  (ENGINEER declared only), S (preset `v4`, rank-attribute and per-system perf checks).
- Every new system has a switch: `groups.*`, `morale.enabled/strength`, `planner.*`, `veterancy.pathEffects/
  threatMemory`, `classes.enabled`. Morale, mastery and bonds change decisions only, never health/damage/speed.
- Next: David builds, then `/rally sim batch v4`, `ceiling`, `pace` in a flat world.

### Earlier (E3A, 2026-10-08)

- E3A (PORTING_PLAN.md §42, spec `docs/PROMPT_E3A.md`; `docs/DECISIONES_DAVID_2026-10-08.md` and
  `docs/ARQUITECTURA_VETERANIA.md` override older docs): eleven commits, NOT compiled.
  - F: faction hostility mixin (`mixin/compat/GuardFactionMixin`), approach/volley reach, HQ parking, sim fixes, mount button;
  - V: veterancy v2 (ranks 0-5 renamed, paths past 5, threat XP + anti-abuse, story, `DecisionTrace`, rank-5 `AdvancedCore`);
  - A1-A4: `force/` (ForceRegistry, Leadership, UnitOrders precedence, ForceBrain + rules, Operations, Battle Planner, protocol 8);
  - A5 `order/FormationFollow`; A6 `order/HqRelax` (HQ zone, relaxed state); A7 Ledger by selection composition;
  - A8 `combat/MasteryEffects` + `config/rallyguard-weapon-mastery.json`; A9 sim v3 (terrains, forces, scale, lab).
- Next: David builds, then `/rally sim batch quick`, `v3` and `lab` in a flat world.

### Earlier (E2A, 2026-10-07)

- E2A (PORTING_PLAN.md §41, spec `docs/PROMPT_E2A.md`): six commits, NOT compiled.
  - 0: E1 fixes (water safety, dry-ammo fallback, `combat/ArrowFactory`, range/accuracy by rank, `order/HqLogistics`,
    optional MCA Crime mixin `rallyguard.compat.mixins.json` + descriptor-checking plugin, Guards tab, perf);
  - 1: `command/` (CommandStructure capacity + computed captain + subunits, SquadDirectives, SlotQueue, CaptainSuccession);
  - 2: `veterancy/` + `contract/VeterancyRegistry` (ranks 0-5, traits, totem delay, reckless);
  - 3: simulation v2 (`debug/sim/`, `/rally sim batch ...`, matrix `config/rallyguard-sim-scenarios.json`);
  - 4: `tactics/` (pure `DecisionLadder`, `TerrainSense`, squad picture, `Unstuck`, `Doctrine`);
  - 5: `order/OrderSemantics`, doctrines, group attack, Ledger bars grouped (protocol 7).
  Every rank read goes through `veterancy/Veterancy.rank`; every formation move through `command/SlotQueue`.
- Next: David builds, tests and runs `/rally sim batch quick` in a flat world; then E2b (logistics, dummy).

### Earlier (E1, 2026-10-05)

- E1 "foundation + ranged fire" (PORTING_PLAN.md §40; spec `docs/PROMPT_E1.md`, plan
  `docs/PLAN_ENTREGAS.md`): three commits - friendly-fire layers + MCA Mob Compat bridge
  + ranged fire (`combat/`: WeaponProfile, Ammo, Ballistics, FireMode, RangedFireGoal,
  volleys); war pack + backpacks (`PackRegistry`, `GuardPack`, `PackMenu`), HQ registry
  (`HqRegistry`, Ledger HQ tab), mount gallop + tag `rallyguard:guard_mounts`; scale tools
  (`/rally debug ...`, `Perf`, Ledger batches) + simulation harness (`/rally sim`,
  `docs/SIMULACIONES.md`). Config: `config/rallyguard-common.toml` (`RallyConfig`).
  NOT compiled. Next: E2 (leaders + veterancy + terrain), after E1 builds and is tested.
- Ammo rule: every shot is paid through `combat/Ammo` (1 item per 4 shots, one constant).

### Earlier (Phase 3H.1, 2026-10-04)

- Phase 3H.1 (PORTING_PLAN.md §39, ARQUITECTURA D14-D20):
  - hold fire absolute;
  - Attack/Defend exclusive;
  - squad HQ banners + `RetreatPlanner`;
  - `FormationJoin`;
  - commander-death handler;
  - `Engagement` melee cap;
  - sliced stance loop;
  - Ledger row cap (protocol 5);
  - finite SG ammo (`compat/GunAmmo`).
  - NOT compiled.
- Next phase (user decision): veterancy before classes - design proposal in
  `docs/VETERANIA.md`. The visual map of systems/ideas is the "Rally Map" artifact (source `docs/rally-map.html`, republish it when statuses change).

### Earlier (Phase 3H, 2026-09-30)

- Phase 3H (PORTING_PLAN.md §38, `docs/ARQUITECTURA.md` D7-D13):
  - command hotkeys G/H/J (`order/CommanderHotkeys`);
  - one server-side selection (`order/CommanderSelection`);
  - DEFEND (ward);
  - squad units "Squad/Unit";
  - Forget/Rename/hover details;
  - loss notices;
  - Scorched Guns gun AI (`compat/ScorchedGunsCompat`).
  - NOT compiled.
- Every idea from the user's 2026-09-30 review lives in `docs/BACKLOG.md`. Add new
  ideas there; never drop one.

### Earlier (Phase 3G)

- Phase 3G (PORTING_PLAN.md §37, `docs/ARQUITECTURA.md`): one movement-mode authority
  (`GuardModes`), Summon/Recall = come and HOLD, Follow order, scalable formations +
  Advance, squad management tab, SafeTick isolation, one guard per mount. NOT compiled.
  User's standing development philosophy (2026-09-29): keep advancing the roadmap and
  fix inconsistencies in the systems each increment touches; no giant refactors; check
  every feature against the compatibility matrix in `docs/ARQUITECTURA.md`.

### Earlier (Phase 3F)

- Phase 3F (PORTING_PLAN.md §36): mount driver for horses/ground mounts
  (`order/MountDriver`, loop in `GuardMountDisciplineHandler`), Kamikaze friend safety
  + softened (not cancelled) own-side explosion damage, automatic deploy to the mods
  folder. NOT compiled yet. Hippogryph and CBC gunner are ON HOLD until horses are
  tested in-game (user decision).

- Phase 3E.1 (PORTING_PLAN.md §35): Hero of the Village mixin, Kamikaze order, Ledger
  clarity pass (row-click selection, chips, tooltips, distance), research report
  `docs/INVESTIGACION_CBC_MONTURAS.md`. User reported `BUILD SUCCESSFUL` (2026-09-28).
- User design decisions (2026-09-28): the Rally scroll must keep ignoring posted guards
  (villages thousands of blocks apart - orders must never hit every guard at once);
  the mounts datapack stays outside git; CBC gunner and mount driver are researched,
  not yet approved for implementation.
- Phase 3E "Commander's Intent" (PORTING_PLAN.md §34) plus the audit in
  `docs/AUDITORIA.md` (Spanish): user reported `BUILD SUCCESSFUL` on 2026-09-28
  (not yet confirmed the checkout was on the Claude branch). Not gameplay-tested.
- Nothing from §29 onward has been gameplay-confirmed by the user yet.
- Yaw/facing convention (`forward = (-sin(yaw), cos(yaw))` as (x,z),
  yaw 0°=South/+Z, increasing counterclockwise viewed from above) has been
  independently re-verified against two sources (minecraft.wiki) and is
  correct - don't "fix" it without a concretely reproduced facing bug.

## Combat rules that are easy to break (read before touching targeting)

- NeoForge posts `LivingChangeTargetEvent` for EVERY `Mob#setTarget`, including
  `null`. `GuardStanceHandler#onChangeTarget` is the single combat gate for owned
  guards: it must **always allow null** (cancelling it leaves guards stuck on stale or
  dead targets - the Phase 3C bug fixed in 3E) and must let
  `CommandTargeting.issue(...)` (explicit commander orders) through.
- Guard Villagers' own `Guard#setTarget` silently refuses blacklisted mobs, team
  allies, the owner and the owner's pets (and Hero of the Village - except for owned
  guards, via `GuardHeroOfTheVillageMixin`). Filter candidates with
  `CommandTargeting.wouldAccept` before picking "the nearest" anything.
- A guard's movement MODE (FREE / FOLLOW / POST) IS Guard Villagers' native
  `Following`/`Patrolling` flags. Change it ONLY through `order/GuardModes`
  (`free/follow/post/postHere`) - never call `setFollowing/setPatrolling` directly.
  Stance, directives, formation slot and squad are orthogonal and must never change
  the mode. A "post" is GV's patrol position (`GuardPosts`); don't add parallel
  movement AI.
- Any new periodic loop over guards must run each guard's step through
  `event/SafeTick.run(...)` so another mod's entity can't crash the level tick.
- Posting a guard for an order goes through `GuardModes` (`post`, `postHere`,
  `postAndMove`), which also ends a DEFEND ward; only the ward loop uses
  `postKeepingWard`.
- Roles come from equipment, never new buttons. Other-mod integrations live in
  `compat/`, load by reflection only when that mod is present, and fail soft.
  `Mob.goalSelector` is public on NeoForge (its access transformer), so a compat can add
  real goals.
- HOLD FIRE is absolute: only H / Release Fire lift it; Attack under hold fire only
  designates. Attack and Defend are mutually exclusive directives.
- Melee engagement is capped per target (`order/Engagement`); any new code that sets a
  melee guard's target outside `CommandTargeting.issue` goes through the gate, which
  applies the cap - explicit `issue` calls must check `Engagement.tryEngage` first.
- Payload lists must stay within their codec caps (Ledger rows: `GuardListS2CPayload.MAX_ROWS`).
- Hotkeys never act on "every guard": the scope is the selection, or else the guards
  following within 64 blocks (villages thousands of blocks apart must stay untouched).
- Guard Villagers' real 1.21.1 source is readable at
  `raw.githubusercontent.com/seymourimadeit/guardvillagers/1.21.1/src/main/java/tallestegg/guardvillagers/common/entities/Guard.java`
  (all goals are inner classes of that file) - check it before assuming GV behavior.

## Deploying a new build (automatic since 2026-09-28)

1. User runs `.\gradlew.bat build` on their own machine.
2. `gradle/deploy.gradle` (applied from `build.gradle`) then runs `deployToMods`
   automatically: removes any other `rallyguard-*.jar` from `rally_mods_dir`
   (`gradle.properties`, the Modrinth "veamos" profile's `mods/`), copies the fresh
   jar there, and verifies it with SHA-256 - failing loudly if the copy can't happen
   (usually: Minecraft still running and locking the old jar). `.\gradlew.bat
   deployToMods` re-runs just that step. Ask the user for the printed
   `[rallyguard] SHA-256 verified` line when confirming a deploy.
3. `git add` + `git commit` with the attribution footer above — a build
   that isn't committed is easy to lose track of, as happened once already
   in this project's history.

## Full history / design rationale

See `PORTING_PLAN.md` in the repo root — a chronological, numbered log
(`## N. Title (date)`) of every phase, including the reasoning behind
design choices (e.g. why Reform/Attack are registered zero-parameter orders
while Muster/Retreat are constructor-parameterized; why there's no separate
AdvanceOrder; deliberately-deferred features like Battle Planner, Kamikaze,
Extended Mounts). Read the relevant section before changing anything in an
area you haven't touched before.
