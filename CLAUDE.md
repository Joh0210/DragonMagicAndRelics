# CLAUDE.md

Guidance for Claude Code when working in this repository.

## Git rules (mandatory)

- **Claude must not commit or push changes.** No `git commit`, no `git push`, no `git merge`/`rebase` onto remote branches, no creating tags or pull requests – not even when asked as part of another task.
- Claude only edits files in the working tree. Committing and pushing is done by the maintainer (Joh0210) personally.
- Read-only git commands (`git status`, `git diff`, `git log`, `git show`, `git blame`) are allowed.

## Language rule (mandatory)

- **All text created within this repository must be written exclusively in English.** This includes code, identifiers, comments, Javadoc, log messages, config comments, documentation, Markdown files, JSON content and Codex/guide entries.
- **Only exception: translations.** Localized files for other languages (e.g. `assets/dmnr/lang/zh_cn.json`, `ko_kr.json`, `ru_ru.json`, `assets/dmnr/guide/base/zh_cn.json`, `ko_kr.json`) are of course written in their respective language.
- This rule applies regardless of the language used in the conversation with Claude.

## Project context

**Dragon Magic and Relics** (mod ID `dmnr`, package `de.joh.dmnr`) is a Minecraft mod and an endgame add-on for **Mana and Artifice (M&A)**. It extends the M&A late game with powerful gear, spell components and shapes, rituals, effects and blocks. Its main target audience is modpacks.


- Core concept **"Dragon Magic"**: items can have an additional Dragon Magic ability that only becomes active under certain conditions (`hasDragonMagic(...)`). Its foundation lives in the **Tomes And Libs** library (see below).
- In-game documentation is provided via the M&A Codex/guidebook (`assets/dmnr/guide/base/*.json`; entries about optional-mod content live in their own folder, e.g. `guide/ae2`, which is only registered if that mod is installed); complete content only exists in `en_us`.

### Tech stack
| Component | Version |
|---|---|
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1.268 (mod ID `neoforge`, Java packages `net.neoforged`) |
| Build | Gradle 8.14.6 (wrapper), ModDevGradle `net.neoforged.moddev` |
| Java | 21 (toolchain, provisioned automatically); Gradle itself runs on Java 17–24 |
| Mappings | Official Mojang mappings + Parchment `2024.11.17` (1.21.1) |
| Required dependencies | Mana and Artifice 5 (`mna`, alpha), Curios, Caelus, GeckoLib 4.9.6, Tomes And Libs (`tnl`) |
| Optional | MagiChem (recipes only, generated: distillation and sublimation; not available for 1.21.1 yet), Applied Energistics 2 and Create (code integrations in `de.joh.dmnr.compat`), JEI and TerraBlender (required by M&A) (development runs only) |

### Build configuration

- `gradle.properties` is the **single source of truth** for all versions and mod metadata. `*_version` is the artifact used in development, `*_version_range` the range written into `neoforge.mods.toml` (`mna_version`, `tnl_version` and `magichem_version` are CurseMaven file IDs).
- `src/main/templates/META-INF/neoforge.mods.toml` and `src/main/templates/pack.mcmeta` are templates. The `generateModMetadata` task in `build.gradle` expands their `${...}` placeholders; every placeholder must be listed in its `replaceProperties` map. Never put `META-INF/neoforge.mods.toml` or `pack.mcmeta` into `src/main/resources`.
- Mods for 1.21.1 use the Mojang mappings at runtime, so nothing is remapped and mod dependencies are declared with the normal configurations `implementation`, `compileOnly`, `runtimeOnly` and the custom `localRuntime` (development runs only). `magichemData` only resolves the MagiChem jar (the last version, for 1.20.1) as a file for `runData` (see "MagiChem recipes"). JEI comes from the BlameJared repository and needs its config library `mezz_config` as a separate dependency. They are **not transitive**; every required mod has to be listed explicitly. Every repository has a `content { includeGroup ... }` filter.
- A new required mod needs: version + range in `gradle.properties`, a dependency in `build.gradle`, an entry in the `replaceProperties` map and a `[[dependencies.${mod_id}]]` block in the `neoforge.mods.toml` template.
- Mixins live in `de.joh.dmnr.mixin` and must be listed in `src/main/resources/dmnr.mixins.json`, which the `neoforge.mods.toml` template registers with a `[[mixins]]` block. MixinExtras is provided by NeoForge. The only one is `LivingEntityHellfireMixin`: Hellfire has to ignore Fire Resistance, and NeoForge fires no event before Minecraft checks that effect.
- **Dedicated server:** M&A 5.0.0 (file 10581357) crashes on dedicated servers, so `runServer` and `runGameTestServer` fail during mod loading: `com.mna.events.FMLClientEventHandlers` has `@EventBusSubscriber` without `Dist.CLIENT`, but only `@OnlyIn(Dist.CLIENT)` listeners (the same goes for `LivingRenderEvents` and `PlayerRenderEvents`). This has to be fixed in M&A.

### Tomes And Libs (CurseForge project 1902005)

- The author's own library (mod ID `tnl`, package `de.joh.tnl`), downloaded from CurseForge via CurseMaven (`curse.maven:tnl-1902005:${tnl_version}`).
- Contains the extracted Dragon Magic API: `de.joh.tnl.api.item.IDragonMagicItem`, `BaseDragonMagicItem`, `ChargeableDragonMagicItem`, `ScrollableItem`, `de.joh.tnl.api.event.DragonMagicChangeEvent`, as well as the Curio Boost data attachment (`de.joh.tnl.capabilities.CurioBoostProvider`). `DragonMagicRegistry` gives items of other mods Dragon Magic through an adapter (`IDragonMagicItem` without an item class): TnL then calls `onDMEquip`/`onDMDiscard`, adds the tooltip line and wraps the item model for the enchantment glint (not for items with a `builtin/entity` model; an adapter opts out by overriding `hasDragonMagicGlint`). `DragonMagicRegistry.get(item)` returns the Dragon Magic of any item. `de.joh.tnl.api.item.IDamageAdjustmentItem` is the interface for curios that scale the damage their wearer deals or takes (Ring of the Battlemage, Defense Bracelets); TnL applies the adjustments itself (`de.joh.tnl.event.DamageEventHandler`, `LivingIncomingDamageEvent` at `LOW`), so DM&R has no dispatcher of its own. The same goes for the curio families (`CurioFamilies`, see Conventions). The Belts of the Minotaur and the Centaur, which use it too, belong to Factions And Curiosities (Blood Mages).
- `DragonMagicSources` lists the mods that let a player activate Dragon Magic. DM&R registers itself there in the mod constructor with the option `CommonConfig.DRAGON_MAGIC_ENABLED` as supplier. Without an enabled source (DM&R is not installed or the option is false), TnL treats every item as if it had no Dragon Magic and `tooltipAddition` adds no line. The server decides and tells the clients (`SyncDragonMagicSourcesS2CPacket`, sent in `OnDatapackSyncEvent`), so client code must never read the option itself, but `ClientCurioBoost.isSourceEnabled(MOD_ID)`. The option is marked with `gameRestart()`, so it never changes while the game is running.
- Also contains the data generation code shared with Factions & Curiosities: `de.joh.tnl.api.item.CurioSlot` and `CurioRegistry` (used by `ItemInit.registerCurio`), and in `de.joh.tnl.api.datagen` all recipe builders (`ModRecipeBuilder`, `ItemAndPatternRecipeBuilder`, `ItemOutputRecipeBuilder`, `ManaweavingRecipeBuilder`, `EldrinAltarRecipeBuilder`, `SpellPartRecipeBuilder`, `MagiChem*RecipeBuilder`), `ManaweavePatterns`, the provider bases `MnaRecipeProvider` (recipe ID scheme, `save` overloads, `ALL_AFFINITIES`, `magichemItem`), `MnaItemTagsProvider` (Curios slot tags, `mna:relics`), `DefaultItemModelProvider` (default item models, `handheldItem`) and `DataGenValidation.validateRegisters`. Changes to these classes are made in TnL; the providers in `de.joh.dmnr.datagen` extend them.
- To update TnL, set `tnl_version` to the file ID of the new version (and its version number in the comment above it), and raise `tnl_version_range` if DM&R needs something that was added in it.
- **Unreleased changes of TnL** are tested with the Gradle property `tnl_path`, the path of a local checkout: `./gradlew runClient -Ptnl_path=../TomesAndLibs`. `settings.gradle` then includes it as a composite build, which compiles TnL from its sources and replaces the CurseForge file; `tnl_version` is ignored. Never set the property in `gradle.properties`: a release has to be built against the published file.
- Note: older references (e.g. `.junie/skills/convert-to-dm/SKILL.md`) still mention `de.joh.dmnr.api.item.*`. These classes no longer exist in DM&R – the correct package is `de.joh.tnl.api.item.*`.

### Branches

- `master`: main branch, should always contain a working version.
- `1.21.X-prep`: preparation/rework for the update (including the new Dragon Magic system and removal of the old upgrade seals), based on 1.20.1.
- `1.18`, `1.19`: states for older Minecraft versions.

## Build & run

On Windows use `gradlew.bat`, or `./gradlew` in Git Bash. The initial Gradle setup can take 10+ minutes.

```bash
./gradlew build             # Compiles and produces the release jar in build/libs
./gradlew runClient         # Starts a dev client (game directory run/client)
./gradlew runServer         # Dedicated dev server (--nogui), currently fails because of M&A (see "Build configuration")
./gradlew runData           # Datagen into src/generated/resources
./gradlew runGameTestServer # Runs registered GameTests, currently fails because of M&A (see "Build configuration")
```

The GameTests also run in the dev client with `/test runall`. Worlds and configs in `run/` that were created with 1.20.1 must not be opened with 1.21.1.

## Project structure

```
build.gradle, settings.gradle     Build logic (ModDevGradle)
gradle.properties                  All versions and mod metadata
icon-files/                        Source icons (not part of the mod)
run/                               Gradle run directories (local)
CREDITS.md, CONTRIBUTING.md        Credits for assets/translations, contribution guide
src/main/java/de/joh/dmnr/
├── DragonMagicAndRelics.java      Entry point (@Mod), registers DeferredRegisters, config, networking, guidebook
├── api/                           API usable by other mods (e.g. ConjureFluidComponent, ModTags, MarkSave, filters)
├── capabilities/                  Player data attachment PlayerDragonMagic (marks per dimension) + client mirror
├── client/
│   ├── block/entity, item/        Renderers: Rift Emitter (block entity + item renderer), Soul Spawner, Dragon Mage Armor (GeckoLib),
│   │                              WingRenderLayer (wings of every IWingItem: angel rings, Dragon Mage chestplate)
│   ├── event/                     Client events (game and mod bus), player rendering
│   ├── gui/                       Containers/screens/MenuProviders (Ring of Spell Storing, Ring of Power, Bracelet of Friendship, …)
│   └── init/                      ContainerInit (MenuTypes), GuiInit (screen registration)
├── common/
│   ├── init/                      Registrations: ItemInit, BlockInit, BlockEntitieInit, EffectInit, CreativeModeTabInit,
│   │                              KeybindInit, SpellInit (M&A shapes/components), RitualInit (M&A rituals),
│   │                              DataComponentInit (data components of item stacks)
│   ├── item/                      All items, mainly curios (ICurioItem); spellstoring/ and material/ (ArmorMaterials)
│   ├── dragonmagic/               Dragon Magic of items of other mods (M&A): adapters, ExternalDragonMagicInit
│   ├── block/                     Blocks + block entities (Rift Emitter, Transposer, Soul Spawner)
│   ├── effects/                   MobEffects, grouped into beneficial/harmful/neutral
│   ├── spell/component, shape/    Custom M&A spell components and shapes
│   ├── ritual/                    Custom M&A ritual effects
│   ├── event/                     Game bus handlers: CommonEventHandler, DamageEventHandler, MagicEventHandler
│   ├── gametest/                  GameTests of the core content (those of the integrations live in compat/<mod>/gametest)
│   └── util/                      CommonConfig (dmnr-common.toml), RLoc (ResourceLocation helper), TranspositionHelper
├── datagen/                       Data generators (GatherDataEvent): blockstates, block models, item models, tags, block loot tables
├── mixin/                         Mixins (listed in dmnr.mixins.json), only where no event or API exists
└── networking/                    ModMessages (payload registration) and packet/ (S2C/C2S packets as CustomPacketPayload records)
src/main/templates/                META-INF/neoforge.mods.toml, pack.mcmeta (expanded from gradle.properties)
src/main/resources/
├── dmnr.mixins.json               Mixin config
├── assets/dmnr/                   lang/ (en_us, zh_cn, ko_kr, ru_ru), guide/ (Codex entries), textures/,
│                                  models/block/<block_id>/ (hand-made parts: element models, OBJ wrappers + .obj,
│                                  Flywheel partial models, additional models of block entity renderers),
│                                  models/item/obj/ (OBJ models), geo/ + animations/ (GeckoLib)
└── data/dmnr/                     recipe/ (rituals, progression),
                                   advancement/, damage_type/, structure/ (GameTests)
src/generated/resources/           Datagen output (./gradlew runData), committed, never edited by hand:
├── assets/dmnr/blockstates/       Blockstates (one variant per block; multipart for the Rift Emitter)
├── assets/dmnr/models/block/      Top-level block models <block_id>.json (the subfolders are hand-made, see above)
├── assets/dmnr/models/item/       Item models
├── data/dmnr/recipe/              Manaweaving, Eldrin Altar, spell part and MagiChem recipes: manaweaving/,
│                                  eldrin_altar/, components/, shapes/, ae2/, create/ and magichem/ (distillation/,
│                                  sublimation/) (integrations, neoforge:conditions)
└── data/                          loot_table/ (blocks) and all tags: dmnr/, curios/ (curio slots),
                                   mna/ (e.g. relics), minecraft/ (mineable, damage_type), create/ (non_movable)
```

## Conventions

- **Registration**: new content is registered in the matching `*Init` class via `DeferredRegister`/`DeferredHolder` (`ItemInit.ITEMS.register("snake_case_id", ...)`). Curios are registered with `ItemInit.registerCurio("snake_case_id", CurioSlot.<SLOT>, ...)`, which also assigns them to their Curios slot (see "Data generation"). Spells and rituals are registered in `SpellInit`/`RitualInit` via `RegisterEvent` on the mod bus; always create `ResourceLocation`s via `RLoc.create(...)`.
- **Item and player data**: item stacks have no NBT anymore. Data on a stack is a data component registered in `DataComponentInit` (immutable value with a `Codec` and a `StreamCodec`), player data is a NeoForge data attachment (`PlayerDragonMagicProvider`). M&A provides its player data as attachments as well: `player.getExistingData(PlayerMagicProvider.MAGIC)` returns an `Optional`.
- **Armor types**: `ArmorItem.Type.values()` and `EquipmentSlot.values()` also contain the body armor of animals (`BODY`). Loop over `DragonMageArmorItem.PIECES` for the four pieces a player wears.
- **Curio families**: the effects of curios do not stack, so an entity can only wear one curio of each family at a time (`de.joh.tnl.api.item.CurioFamilies` in TnL, which checks `CurioCanEquipEvent` and adds the tooltip line). The families are defined in the `CurioRegistry` of the mod: it is created with `uniqueByDefault`, so every curio registered with `registerCurio` forms a family on its own; items that must not be combined either (usually the tiers of one item) are grouped with `CURIOS.family(...)` in the static block of `ItemInit`, and curios meant to be worn several times are listed with `CURIOS.stackable(...)`. The GameTests in `common/gametest/CurioFamiliesGameTests` cover it. Effect code can therefore assume one curio per family and does not need to handle duplicates.
- **Event handlers**: classes annotated with `@EventBusSubscriber(modid = DragonMagicAndRelics.MOD_ID)` and static `@SubscribeEvent` methods; the bus is derived from the event. The game crashes if such a class has no `@SubscribeEvent` method. `LivingAttackEvent` and `LivingHurtEvent` were merged into `LivingIncomingDamageEvent`, which is also fired for damage that Minecraft ignores because the entity was just hurt (`DamageHelper.isOnHurtCooldown`); see `DamageEventHandler`. Keep client code strictly in `client/` or guard it with `@OnlyIn(Dist.CLIENT)`/`Dist.CLIENT`.
- **Dragon Magic items**: extend `BaseDragonMagicItem` / `ChargeableDragonMagicItem` or implement `IDragonMagicItem` (package `de.joh.tnl.api.item`). `dragonMagicID()` returns the translation key `item.dmnr.<item_id>.dragonmagic`; the effect is implemented via `hasDragonMagic(entity)` or `onDMEquip`/`onDMDiscard`. Details: `.junie/skills/convert-to-dm/SKILL.md` (package names there are outdated, see above).
- **Dragon Magic of items of other mods** (e.g. M&A): one adapter per item in `common/dragonmagic`, extending `ExternalDragonMagic` (item ID; translation key `item.<namespace>.<item_id>.dragonmagic`, kept in DM&R's `en_us.json`), registered as a field of `ExternalDragonMagicInit`. `ExternalDragonMagicInit.register(eventBus)` is called in the mod constructor, because TnL wraps the item models while they are baked. Spell adjusters (`ManaAndArtificeMod.getSpellHelper().registerSpellAdjuster`) are registered there as enqueued work of `FMLLoadCompleteEvent`, because M&A only sets its spell helper in that event. The effect is a static `eventHandle…` method of the adapter, called from the matching handler in `common/event`. It can only add to what the item does or hook into events the other mod fires; changing its own effect would need a Mixin. The only exception is `PrismaticAmuletDragonMagic`, which calls a private M&A method by reflection; such code must fail softly (log once, disable only that effect). When M&A consumes charge in the same event, the handler runs with `EventPriority.HIGH` so the charge is checked first; to adjust what M&A did (e.g. the cooldown it sets), it runs with `EventPriority.LOW`, with `receiveCanceled = true` if M&A cancels the event. The effects are listed in the "Dragon Magic" Codex entry.
- **Translations**: every new key belongs at least in `assets/dmnr/lang/en_us.json`; tooltips use `item.dmnr.<id>.description`. Every effect gets `effect.dmnr.<id>.description`, the key read by effect description mods (JEED, EMIffect, Effect Descriptions). New content should get a Codex entry in `assets/dmnr/guide/base/en_us.json` (or the folder of the optional mod).
- **Data generation**: blockstates, block models (`models/block/<block_id>.json`), item models, tags (incl. curio slots), block loot tables and the manaweaving, Eldrin Altar, spell component, shape and MagiChem recipes are generated by the providers in `de.joh.dmnr.datagen` into `src/generated/resources`. Change the provider and run `./gradlew runData` instead of editing these files, and commit the regenerated output. New items get a flat item model with the texture `item/<item_id>` (block items: their block model) automatically; special models are added in the provider. Most tag entries are listed explicitly in the tag providers, except two tags derived from the items: the Curios slot tags (`curios:<slot>`) come from the slot passed to `ItemInit.registerCurio`, and `mna:relics` contains every item that implements `IRelic`. `runData` fails for an `ICurioItem` registered without a slot; curios that do not implement `ICurioItem` (effects handled by events) are not checked, so they must not be forgotten. A new block needs a blockstate and a model in `ModBlockStateProvider` (the blockstate is created automatically, the model must be defined there explicitly) and a loot table in `ModBlockLootProvider`, otherwise `runData` fails. Exception: the Rift Emitter is a table of the M&A wizard lab (extends `com.mna.api.blocks.WizardLabBlock`, connects to the neighbouring wizard lab blocks); its multipart blockstate combines its own model (bowl, cloth, bottle) with one of the four desk models of M&A (`models/block/rift_emitter/table_*.json`), and the vortex and the content of the bottle are drawn by `RiftEmitterRenderer`. Only the files `models/block/<block_id>.json` are generated; the subfolders of `models/block` (element models, OBJ wrappers, Flywheel partial models that are loaded by path) are maintained by hand in `src/main/resources`. A file must never exist in both `src/main/resources` and `src/generated/resources`. Providers that handle every item or block of the mod take them from `DataGenerators.itemRegisters()`/`blockRegisters()`; a new `DeferredRegister` (e.g. of a new integration) must be added there, otherwise `runData` fails.
- **Recipe builders**: all generated recipes come from `ModRecipeProvider`, written with builders based on `ModRecipeBuilder`. It collects every problem of a recipe in `validate` and fails `runData` with the full list in `save(writer, id, existingFileHelper)`, writes the `type` itself (serializers of MagiChem are not registered during `runData`), generates no advancements, and adds `neoforge:conditions` to the recipe when it has conditions (`whenModLoaded(modId)`). Shared checks live there too (`checkRange`, `checkSize`, `checkItemOutput`). The M&A builders extend `ItemAndPatternRecipeBuilder`, which takes the item and pattern limits of the crafting station as constructor arguments; `item(ItemLike, count)` adds an item several times. The builders with an item output (manaweaving, Eldrin Altar) share `ItemOutputRecipeBuilder`, which writes `output` and `quantity`.
- **Manaweaving recipes** (`mna:manaweaving-recipe`) are written with `ManaweavingRecipeBuilder`. IDs: `dmnr:manaweaving/<name>`; recipes of an integration are `dmnr:<mod_id>/<name>`, with the condition `neoforge:mod_loaded` (`saveIntegration`). Never change a recipe ID: the Codex references the recipes by ID. M&A resolves an entry of `items` as an item if one with that ID exists, otherwise as an item tag, so tags are written without `#`; `items` is matched shapeless, `patterns` in order. Pattern IDs are always the full form `mna:manaweave_patterns/<name>` (constants in `ManaweavePatterns`). `quantity` is always written (M&A default: 1). The builder fails `runData` if the tier is outside 1–5, `items`/`patterns` are empty or too long (9/6), the output or an item is not registered, a tag uses an item ID, or a tag/pattern does not exist according to the `ExistingFileHelper`. Not checked: the faction ID, whether a tag contains items, and the tier of the ingredients.
- **Eldrin Altar recipes** (`mna:eldrin-altar`) come from `ModRecipeProvider` as well and are written with `EldrinAltarRecipeBuilder` (same base and the same rules for `items`, tier, faction and `quantity`). IDs: `dmnr:eldrin_altar/<name>`. The altar has no patterns, so `patterns` is not written (the base class omits it when the pattern limit is 0). Instead `power_requirements` lists the Eldrin power per affinity (`power(amount, Affinity...)`). Eldrin recipes sit next to the manaweaving recipes of the same item group in the provider, so upgrade stages stay together. Additionally to the shared checks, the builder fails `runData` if `power_requirements` is empty, an affinity is not one of `Affinity.CoreSix()` (there are no Eldrin conduits for the others) or is listed twice, or an amount is not positive. `colors` is read by M&A but never used, so the builder does not support it.
- **Spell component and shape recipes** (`mna:component`, `mna:shape`) come from `ModRecipeProvider` as well and are written with one builder for both, `SpellPartRecipeBuilder` (`component(SpellEffect, tier)` / `shape(Shape, tier)`; same base and the same rules for `items`, `patterns`, tier and faction, limits 9/9). `output` is the registry ID of the spell part, `quantity` is not written. The recipe ID is always the registry ID of the spell part (`dmnr:components/<name>`, `dmnr:shapes/<name>`), also for integrations (e.g. `dmnr:components/spectral_motor`, made conditional with `whenModLoaded`): M&A takes the tier of a spell part from the recipe with the same ID and the Codex (`"type": "spell_part"`) finds it by that ID, so the builder derives the ID itself and fails for any other ID or an unregistered spell part.
- **MagiChem recipes** (distillation and sublimation) come from `ModRecipeProvider` as well, written with `MagiChemDistillationRecipeBuilder` and `MagiChemSublimationRecipeBuilder` (shared base `MagiChemRecipeBuilder`). The ID is derived from the item: `dmnr:magichem/<distillation|sublimation>/<item_id>` (`save` overloads in the provider), so every item has at most one of each; the base adds `whenModLoaded("magichem")` itself, so the recipe is always conditional. There is no MagiChem for 1.21.1 yet: the recipes are generated in the format of the last version (1.20.1) and are not tested, check them once a new version is available. Materia are added with `essentia(name, count)` / `admixture(name, count)` (`magichem:essentia_<name>`, `magichem:admixture_<name>`), in order; a materia listed twice, a non-positive count or more than 5 materia per list fail `runData`. MagiChem is not loaded during `runData`, so the base reads two things from the MagiChem jar: the materia from MagiChem's own definitions (`data/magichem/generator/essentia.json`, `admixtures.json`) and its item IDs from its item models (`assets/magichem/models/item/*.json`). `build.gradle` resolves the jar through the configuration `magichemData` (same `magichem_version`, never on a classpath) and passes its path to the data run as the system property `tnl.magichem_jar`. Items of MagiChem are referenced by ID (`magichemItem(...)` in the provider). Advancement fields (`required_advancement`, `forbidden_advancement`, `granted_advancement`) are not supported.
  - **Distillation** (`magichem:distillation_fabrication`, `distillation(item)`): the materia go into `components`, at most 5. Defaults: `wisdom` 6 (distill only, no fabrication; 0–5 would allow it), `categories` `CRAFTABLE` (bitmask enum `Category`, `categories(...)` replaces it), `batch_size` 1, `output_rate` 1.0. Also fails for wisdom outside 0–6, batch size outside 1–127, output rate outside 0 (exclusive)–1 or empty categories.
  - **Sublimation** (`magichem:sublimation`, `sublimation(item, tier)`, Alchemical Nexus): `stage(experience)` starts a stage; the following `items(...)` / `item(id)` (single items, repeated for several) and `essentia`/`admixture` calls belong to it. MagiChem reads a `tag` in `components` but ignores it, so tags are not supported. `object.count` (`quantity(...)`, default 1) is always written. Defaults: `wisdom` 0 (wisdom the Nexus needs to offer the recipe). Also fails for tier outside 1–5, wisdom outside 0–5, quantity outside 1–max stack size, no or more than 4 stages, negative experience, no or more than 5 components per stage, or a component that is neither registered nor a MagiChem item. The limits are those of MagiChem's own recipes.
- **Recipes/data**: all other JSON files (all other recipe types: `rituals`, `progression`; advancements, damage types, Codex, lang) are maintained by hand. M&A-specific recipe types live in the respective subfolders of `data/dmnr/recipe`.
- **Configuration**: balancing values should be `ModConfigSpec` entries in `CommonConfig` instead of hardcoded values whenever they should be adjustable for modpacks.
- **Code style**: English identifiers and comments, Javadoc on classes with `@author Joh0210`, `@NotNull`/`@Nullable` from `org.jetbrains.annotations`. Follow the style of the surrounding class.
- **Mixins** only when there is no other way via events/APIs – they can easily cause incompatibilities (see "Build configuration" for the setup).
