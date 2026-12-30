package de.joh.dmnr.common.util;

import de.joh.dmnr.api.spell.ChronomancyProgress;
import de.joh.dmnr.api.spell.component.ConjureFluidComponent;
import de.joh.dmnr.common.spell.component.AccelerateTimeComponent;
import de.joh.dmnr.common.spell.component.MarkComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.ModConfigSpec;
import de.joh.dmnr.common.item.spellstoring.RingOfCooldownSpellStoringItem;

import java.util.ArrayList;
import java.util.List;
/**
 * This file creates the entire Common Configs of this mod.
 * @author Joh0210
 */
public class CommonConfig {
    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    /**
     * If false, no item has Dragon Magic and the Dragon Mage Armor only grants its curio slots. Tomes And Libs asks for
     * it through {@link de.joh.tnl.api.item.DragonMagicSources}. A change needs a restart, so it stays the same while
     * the game is running.
     * @see de.joh.dmnr.common.item.DragonMageArmorItem
     */
    public static final ModConfigSpec.ConfigValue<Boolean> DRAGON_MAGIC_ENABLED;

    /**
     * @see ConjureFluidComponent
     */
    public static final ModConfigSpec.ConfigValue<Boolean> CAN_CONJURE_FLUID_IGNORE_VAPORIZE;

    /**
     * Can the Mark Component use PlayerCharms?
     * @see MarkComponent
     */
    public static final ModConfigSpec.ConfigValue<Boolean> MARK_SUPPORT_PLAYERCHARM;

    /**
     * Can the Alternative Recall Component use PlayerCharms?
     * @see MarkComponent
     */
    public static final ModConfigSpec.ConfigValue<Boolean> RECALL_SUPPORT_PLAYERCHARM;


    /**
     * Is the range of the Alternative Recall Component unlimited when at maximum level?
     * @see de.joh.dmnr.common.spell.component.AlternativeRecallComponent
     */
    public static final ModConfigSpec.ConfigValue<Boolean> RECALL_UNLIMITED_RANGE;

    /**
     * Belt of the Minotaur Multiplication Factor
     * @see RingOfCooldownSpellStoringItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> SPELL_STORING_COOLDOWN_FACTOR;

    /**
     * fly upgrade:
     * This times level = speed when flying. (0.5 is default creative)
     */
    public static final ModConfigSpec.ConfigValue<Integer> FLY_SPEED_PER_LEVEL;

    /**
     * projectile reflection upgrade:
     * How many ticks it takes to regenerate a Charge
     */
    public static final ModConfigSpec.ConfigValue<Integer> PROJECTILE_REFLECTION_TICKS_PER_CHARGE;

    /**
     * How many harmful effects are needed to transform the Dragon Totem into the Ring of Power or the Ring of Ruling
     * @see de.joh.dmnr.common.item.DragonTotemItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> DRAGON_TOTEM_RING_HARMFUL_EFFECTS;

    /**
     * Percentage by which the Bracelet of Defense reduces all incoming damage while it has Dragon Magic.
     * @see de.joh.dmnr.common.item.DefenseBraceletItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> DEFENSE_BRACELET_DM_DAMAGE_REDUCTION;

    /**
     * Percentage by which the Warding Amulet of Mana and Artifice reduces magic damage while it has Dragon Magic, in
     * addition to its own reduction.
     * @see de.joh.dmnr.common.dragonmagic.WardingAmuletDragonMagic
     */
    public static final ModConfigSpec.ConfigValue<Integer> WARDING_AMULET_DM_DAMAGE_REDUCTION;

    /**
     * Seconds the Fortifying Amulet of Mana and Artifice is on cooldown after it saved its wearer, while it has Dragon
     * Magic.
     * @see de.joh.dmnr.common.dragonmagic.FortifyingAmuletDragonMagic
     */
    public static final ModConfigSpec.ConfigValue<Integer> FORTIFYING_AMULET_DM_COOLDOWN;

    /**
     * Level of the Mana Boost the Arcane Crown of Mana and Artifice keeps on its wearer while it has Dragon Magic.
     * @see de.joh.dmnr.common.dragonmagic.ArcaneCrownDragonMagic
     */
    public static final ModConfigSpec.ConfigValue<Integer> ARCANE_CROWN_DM_MANA_BOOST_LEVEL;

    /**
     * Percentage of the souls gained while the Ring of Brittle Bone of Mana and Artifice is active that its wearer gains
     * once more while it has Dragon Magic.
     * @see de.joh.dmnr.common.dragonmagic.RingOfBrittleBoneDragonMagic
     */
    public static final ModConfigSpec.ConfigValue<Integer> BRITTLE_BONE_RING_DM_SOUL_BONUS;

    /**
     * Percentage of the spell and melee damage bonus of the Amulet of the Battlemage of Mana and Artifice that it grants
     * once more while it has Dragon Magic.
     * @see de.joh.dmnr.common.dragonmagic.BattlemageAmuletDragonMagic
     */
    public static final ModConfigSpec.ConfigValue<Integer> BATTLEMAGE_AMULET_DM_BONUS;

    /**
     * Factor by which the bolts of the Eldritch Orb of Mana and Artifice deal more damage while it has Dragon Magic.
     * @see de.joh.dmnr.common.dragonmagic.EldritchOrbDragonMagic
     */
    public static final ModConfigSpec.ConfigValue<Integer> ELDRITCH_ORB_DM_DAMAGE_MULTIPLIER;

    /**
     * Number of additional projectiles on each side of the fan of the Prismatic Amulet of Mana and Artifice while it has
     * Dragon Magic.
     * @see de.joh.dmnr.common.dragonmagic.PrismaticAmuletDragonMagic
     */
    public static final ModConfigSpec.ConfigValue<Integer> PRISMATIC_AMULET_DM_EXTRA_PAIRS;

    /**
     * Percentage of the remaining duration of Poison that the Antidote Bracelet of Mana and Artifice turns into
     * Regeneration while it has Dragon Magic.
     * @see de.joh.dmnr.common.dragonmagic.AntidoteBraceletDragonMagic
     */
    public static final ModConfigSpec.ConfigValue<Integer> ANTIDOTE_BRACELET_DM_REGENERATION_DURATION;

    /**
     * Level of the Wither the Witherguard Amulet of Mana and Artifice inflicts on creatures that hurt its wearer while it
     * has Dragon Magic.
     * @see de.joh.dmnr.common.dragonmagic.WitherguardAmuletDragonMagic
     */
    public static final ModConfigSpec.ConfigValue<Integer> WITHERGUARD_AMULET_DM_WITHER_LEVEL;

    /**
     * Seconds of Wither the Witherguard Amulet of Mana and Artifice inflicts on creatures that hurt its wearer while it
     * has Dragon Magic.
     * @see de.joh.dmnr.common.dragonmagic.WitherguardAmuletDragonMagic
     */
    public static final ModConfigSpec.ConfigValue<Integer> WITHERGUARD_AMULET_DM_WITHER_DURATION;

    /**
     * Percentage by which every attack damage point above 1 increases the magic damage of the wearer of the Battle Mage
     * Ring.
     * @see de.joh.dmnr.common.item.BattleMageRingItem
     */
    public static final ModConfigSpec.ConfigValue<Double> BATTLE_MAGE_RING_BONUS;

    /**
     * Magnitude every level of Sorcerers Pride adds to spells. The sum of all levels is rounded.
     * @see de.joh.dmnr.common.effects.beneficial.SorcerersPrideMobEffect
     */
    public static final ModConfigSpec.ConfigValue<Double> SORCERERS_PRIDE_MAGNITUDE;

    /**
     * Damage every level of Sorcerers Pride adds to spells.
     * @see de.joh.dmnr.common.effects.beneficial.SorcerersPrideMobEffect
     */
    public static final ModConfigSpec.ConfigValue<Double> SORCERERS_PRIDE_DAMAGE;

    /**
     * Percentage by which every level of Sorcerers Pride increases the duration of spells.
     * @see de.joh.dmnr.common.effects.beneficial.SorcerersPrideMobEffect
     */
    public static final ModConfigSpec.ConfigValue<Integer> SORCERERS_PRIDE_DURATION;

    /**
     * Percentage of the damage taken that the Revenge Charm: Reflect deals to the attacker.
     * @see de.joh.dmnr.common.item.ForceRevengeCharmItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> REVENGE_CHARM_REFLECT_DAMAGE;

    /**
     * Percentage of the damage taken that the Revenge Charm: Reflect (Major) deals to the attacker.
     * @see de.joh.dmnr.common.item.ForceRevengeCharmItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> REVENGE_CHARM_REFLECT_MAJOR_DAMAGE;

    /**
     * Percentage by which the damage of both Revenge Charms: Reflect increases while they have Dragon Magic.
     * @see de.joh.dmnr.common.item.ForceRevengeCharmItem
     */
    public static final ModConfigSpec.ConfigValue<Integer> REVENGE_CHARM_REFLECT_DM_BONUS;

    /**
     * Does a hit with the Staff of the Weather Fairy summon a lightning bolt?
     * @see de.joh.dmnr.common.item.WeatherFairyStaffItem
     */
    public static final ModConfigSpec.ConfigValue<Boolean> WEATHER_FAIRY_STAFF_LIGHTNING;

    /**
     * Seconds the Key of Homestead is on cooldown after a teleport.
     * @see de.joh.dmnr.common.item.KeyOfHomestead
     */
    public static final ModConfigSpec.ConfigValue<Integer> KEY_OF_HOMESTEAD_COOLDOWN;

    /**
     * Can the Key of Homestead teleport into another dimension?
     * @see de.joh.dmnr.common.item.KeyOfHomestead
     */
    public static final ModConfigSpec.ConfigValue<Boolean> KEY_OF_HOMESTEAD_CROSS_DIMENSION;

    /**
     * Rotation speed of the Arcane Engine in RPM (Create integration).
     * @see de.joh.dmnr.compat.create.block.EngineBlock
     */
    public static final ModConfigSpec.ConfigValue<Integer> ARCANE_ENGINE_SPEED;

    /**
     * Stress capacity of the Arcane Engine in SU (Create integration). Independent of the speed.
     * @see de.joh.dmnr.compat.create.block.EngineBlock
     */
    public static final ModConfigSpec.ConfigValue<Integer> ARCANE_ENGINE_STRESS;

    /**
     * Rotation speed of the Brimstone Engine in RPM (Create integration).
     * @see de.joh.dmnr.compat.create.block.EngineBlock
     */
    public static final ModConfigSpec.ConfigValue<Integer> BRIMSTONE_ENGINE_SPEED;

    /**
     * Stress capacity of the Brimstone Engine in SU (Create integration). Independent of the speed.
     * @see de.joh.dmnr.compat.create.block.EngineBlock
     */
    public static final ModConfigSpec.ConfigValue<Integer> BRIMSTONE_ENGINE_STRESS;

    /**
     * If false, Accelerate Time can't be inscribed and inscribed spells fail.
     * @see AccelerateTimeComponent
     */
    public static final ModConfigSpec.ConfigValue<Boolean> ACCELERATE_TIME_ENABLED;

    /**
     * Factor by which every Magnitude level of Accelerate Time multiplies the speed of the block's time.
     * @see AccelerateTimeComponent
     */
    public static final ModConfigSpec.ConfigValue<Double> ACCELERATE_TIME_FACTOR;

    /**
     * Can Accelerate Time accelerate random ticks (crops, saplings, ...) when Precision is used?
     * @see AccelerateTimeComponent
     */
    public static final ModConfigSpec.ConfigValue<Boolean> ACCELERATE_TIME_RANDOM_TICKS;

    /**
     * Seconds of Chrono Exhaustion the caster suffers after casting Accelerate Time.
     * @see AccelerateTimeComponent
     */
    public static final ModConfigSpec.ConfigValue<Integer> ACCELERATE_TIME_EXHAUSTION;

    /**
     * Minimum M&A tier from which bending time grants rote progress for Accelerate Time.
     * @see ChronomancyProgress
     */
    public static final ModConfigSpec.ConfigValue<Integer> CHRONOMANCY_REQUIRED_TIER;

    /**
     * Rote progress for Accelerate Time granted by a source with the weight 1.0.
     * @see ChronomancyProgress
     */
    public static final ModConfigSpec.ConfigValue<Integer> CHRONOMANCY_PROGRESS;

    /**
     * Seconds that have to pass before bending time grants rote progress for Accelerate Time again.
     * @see ChronomancyProgress
     */
    public static final ModConfigSpec.ConfigValue<Integer> CHRONOMANCY_COOLDOWN;

    /**
     * Additional or changed sources of rote progress for Accelerate Time ("id=weight").
     * @see ChronomancyProgress
     */
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CHRONOMANCY_SOURCES;

    /**
     * Radius of the area a Transposer without a Mystic Focus swaps, -1 if it needs a focus.
     * @see de.joh.dmnr.common.block.entity.TransposerBlockEntity
     */
    public static final ModConfigSpec.ConfigValue<Integer> TRANSPOSER_RADIUS_NO_FOCUS;

    /**
     * Radius of the area a Transposer with a Minor Mystic Focus swaps.
     * @see de.joh.dmnr.common.block.entity.TransposerBlockEntity
     */
    public static final ModConfigSpec.ConfigValue<Integer> TRANSPOSER_RADIUS_MINOR;

    /**
     * Radius of the area a Transposer with a Lesser Mystic Focus swaps.
     * @see de.joh.dmnr.common.block.entity.TransposerBlockEntity
     */
    public static final ModConfigSpec.ConfigValue<Integer> TRANSPOSER_RADIUS_LESSER;

    /**
     * Radius of the area a Transposer with a Greater Mystic Focus swaps.
     * @see de.joh.dmnr.common.block.entity.TransposerBlockEntity
     */
    public static final ModConfigSpec.ConfigValue<Integer> TRANSPOSER_RADIUS_GREATER;

    /**
     * Ticks that have to pass after a transposition before the two Transposers involved can swap again.
     * @see de.joh.dmnr.common.block.entity.TransposerBlockEntity
     */
    public static final ModConfigSpec.ConfigValue<Integer> TRANSPOSER_PAUSE;

    /**
     * Does the Transposer also swap the entities in its area?
     * @see TranspositionHelper
     */
    public static final ModConfigSpec.ConfigValue<Boolean> TRANSPOSER_MOVE_ENTITIES;

    /**
     * Does a Transposer only swap with Transposers placed by the same player?
     * @see de.joh.dmnr.common.block.entity.TransposerBlockEntity
     */
    public static final ModConfigSpec.ConfigValue<Boolean> TRANSPOSER_REQUIRE_SAME_OWNER;

    /**
     * Seconds a Soul Spawner needs per kill of a monster with 20 health, with a weapon that deals 1 damage.
     * @see de.joh.dmnr.common.block.entity.SoulSpawnerBlockEntity#calculateInterval
     */
    public static final ModConfigSpec.ConfigValue<Double> SOUL_SPAWNER_BASE_INTERVAL;

    /**
     * Seconds a Soul Spawner needs at least per kill.
     * @see de.joh.dmnr.common.block.entity.SoulSpawnerBlockEntity#calculateInterval
     */
    public static final ModConfigSpec.ConfigValue<Double> SOUL_SPAWNER_MIN_INTERVAL;

    /**
     * Percentage by which a Runic Malus shortens the interval of a Soul Spawner.
     * @see de.joh.dmnr.common.block.entity.SoulSpawnerBlockEntity
     */
    public static final ModConfigSpec.ConfigValue<Integer> SOUL_SPAWNER_MALUS_TIME_REDUCTION;

    /**
     * Levels of Looting an Astro Blade adds in a Soul Spawner.
     * @see de.joh.dmnr.common.block.entity.SoulSpawnerBlockEntity
     */
    public static final ModConfigSpec.ConfigValue<Integer> SOUL_SPAWNER_ASTRO_BLADE_LOOTING;

    static {
        BUILDER.push("General Configs");

        DRAGON_MAGIC_ENABLED = BUILDER.comment("If false: Dragon Magic is switched off. No item has Dragon Magic anymore (including those of other mods, e.g. Mana and Artifice), the tooltips no longer mention it, and wearing the full Dragon Mage Armor no longer activates it. The additional curio slots of the armor stay, and the Journal of Mysteries teaches Sorcerers Pride without Dragon Magic, because the spell can't be learned otherwise. The Codex still describes Dragon Magic. In multiplayer, the config of the server counts. A change needs a restart of the game or the server.")
                .gameRestart()
                .define("Is Dragon Magic enabled?", true);
        CAN_CONJURE_FLUID_IGNORE_VAPORIZE = BUILDER.comment("If true: Allow Conjure Water (etc.) to place water in the Nether (etc.) when magnitude has been increased.")
                .define("Can conjure fluid ignore vaporize?", true);
        MARK_SUPPORT_PLAYERCHARM = BUILDER.define("If true: The Mark Component supports PlayerCharms", true);
        RECALL_SUPPORT_PLAYERCHARM = BUILDER.define("If true: The Alternative Recall Component supports PlayerCharms", true);
        RECALL_UNLIMITED_RANGE = BUILDER.define("If true: The range of the Alternative Recall Component is unlimited when the range attribute is at maximum level? ", true);
        SPELL_STORING_COOLDOWN_FACTOR = BUILDER.define("This number indicates the factor by which the cooldown is increased when casting the spell via the Bracelet of Spell Storing - Cooldown:", 10);
        FLY_SPEED_PER_LEVEL = BUILDER.comment("The airspeed is calculated with this value v. (Airspeed = v * upgrade level / 100). The default Creaktiv flight speed is 0.5").defineInRange("Flight Speed per Level:", 2, 0, 10);
        PROJECTILE_REFLECTION_TICKS_PER_CHARGE = BUILDER.defineInRange("How many ticks it takes to regenerate a Charge:", 400, 20, 4000);
        DRAGON_TOTEM_RING_HARMFUL_EFFECTS = BUILDER.comment("The Dragon Totem turns into the Ring of Power when its holder kills a creature with at least this many harmful effects, and into the Ring of Ruling when its holder has at least this many harmful effects at once.")
                .defineInRange("Harmful effects needed for the Dragon Totem rings:", 5, 1, 32);
        DEFENSE_BRACELET_DM_DAMAGE_REDUCTION = BUILDER.comment("Percentage by which the Bracelet of Defense reduces all incoming damage while it has Dragon Magic. Several bracelets do not stack. The tooltip and the Codex show the default value.")
                .defineInRange("Bracelet of Defense Dragon Magic damage reduction (%):", 25, 0, 100);
        WARDING_AMULET_DM_DAMAGE_REDUCTION = BUILDER.comment("Percentage by which the Warding Amulet of Mana and Artifice reduces magic damage while it has Dragon Magic, in addition to its own 20%. Both reductions multiply: 25% result in 40% in total. The tooltip and the Codex show the default value.")
                .defineInRange("Warding Amulet Dragon Magic damage reduction (%):", 25, 0, 100);
        FORTIFYING_AMULET_DM_COOLDOWN = BUILDER.comment("Seconds the Fortifying Amulet of Mana and Artifice is on cooldown after it saved its wearer from death, while it has Dragon Magic (600 without). Every rescue still needs the full charge of the amulet. The tooltip and the Codex show the default value.")
                .defineInRange("Fortifying Amulet Dragon Magic cooldown (seconds):", 60, 0, 600);
        ARCANE_CROWN_DM_MANA_BOOST_LEVEL = BUILDER.comment("Level of the Mana Boost the Arcane Crown of Mana and Artifice keeps on its wearer while it has Dragon Magic (II without). Every level grants 50 maximum mana, so the default IV grants 200 instead of 100. The tooltip and the Codex show the default value.")
                .defineInRange("Arcane Crown Dragon Magic Mana Boost level:", 4, 2, 10);
        BRITTLE_BONE_RING_DM_SOUL_BONUS = BUILDER.comment("Percentage of the souls gained while the Ring of Brittle Bone of Mana and Artifice is active that its wearer gains once more while it has Dragon Magic. Applies to the souls from own kills and from the life drain of the Witherbone Armor. 100% doubles them. The tooltip and the Codex show the default value.")
                .defineInRange("Ring of Brittle Bone Dragon Magic soul bonus (%):", 100, 0, 1000);
        BATTLEMAGE_AMULET_DM_BONUS = BUILDER.comment("Percentage of the bonuses of the Amulet of the Battlemage of Mana and Artifice (30% spell damage with a sword in the other hand, up to 5 melee damage with a spell in the other hand) that it grants once more while it has Dragon Magic. 100% doubles them. The tooltip and the Codex show the default value.")
                .defineInRange("Amulet of the Battlemage Dragon Magic bonus (%):", 100, 0, 1000);
        ELDRITCH_ORB_DM_DAMAGE_MULTIPLIER = BUILDER.comment("Factor by which the bolts of the Eldritch Orb of Mana and Artifice deal more damage while it has Dragon Magic (1 damage without). The tooltip and the Codex show the default value.")
                .defineInRange("Eldritch Orb Dragon Magic damage multiplier:", 3, 1, 20);
        PRISMATIC_AMULET_DM_EXTRA_PAIRS = BUILDER.comment("Number of additional projectiles on each side of the fan of the Prismatic Amulet of Mana and Artifice while it has Dragon Magic. 1 results in five projectiles instead of three, 2 in seven. Every projectile carries the whole spell. The tooltip and the Codex show the default value.")
                .defineInRange("Prismatic Amulet Dragon Magic additional projectiles per side:", 1, 0, 3);
        ANTIDOTE_BRACELET_DM_REGENERATION_DURATION = BUILDER.comment("Percentage of the remaining duration of Poison that the Antidote Bracelet of Mana and Artifice turns into Regeneration of the same level while it has Dragon Magic, instead of only removing the Poison. The conversion uses no charge, but the bracelet must have charge left. 0 only removes the Poison. The tooltip and the Codex show the default value.")
                .defineInRange("Antidote Bracelet Dragon Magic Regeneration duration (%):", 50, 0, 100);
        WITHERGUARD_AMULET_DM_WITHER_LEVEL = BUILDER.comment("Level of the Wither the Witherguard Amulet of Mana and Artifice inflicts on every creature that hurts its wearer while it has Dragon Magic and charge left. The tooltip and the Codex show the default value.")
                .defineInRange("Witherguard Amulet Dragon Magic Wither level:", 2, 1, 5);
        WITHERGUARD_AMULET_DM_WITHER_DURATION = BUILDER.comment("Seconds of Wither the Witherguard Amulet of Mana and Artifice inflicts on every creature that hurts its wearer while it has Dragon Magic and charge left. 0 disables this effect. The tooltip and the Codex show the default value.")
                .defineInRange("Witherguard Amulet Dragon Magic Wither duration (seconds):", 5, 0, 60);
        BATTLE_MAGE_RING_BONUS = BUILDER.comment("Percentage by which every attack damage point above 1 (the attack damage of an empty hand) increases the magic damage of the wearer of the Battle Mage Ring. With the default, 8 attack damage (netherite sword) result in about 47% more magic damage. There is no upper limit. 0 disables the effect.")
                .defineInRange("Battle Mage Ring magic damage bonus per attack damage (%):", 6.67, 0.0, 1000.0);
        SORCERERS_PRIDE_MAGNITUDE = BUILDER.comment("Magnitude every level of Sorcerers Pride adds to spells. The sum of all levels is rounded: 0.5 results in +1 at level I and II and in +2 at level III and IV. The boosts of Sorcerers Pride can exceed the maximum values of the spell part configs of Mana and Artifice. The tooltip of the Amulet of the Dragon shows the configured values, the description of the effect and the Codex show the default values.")
                .defineInRange("Sorcerers Pride Magnitude per level:", 0.5, 0.0, 100.0);
        SORCERERS_PRIDE_DAMAGE = BUILDER.comment("Damage every level of Sorcerers Pride adds to spells.")
                .defineInRange("Sorcerers Pride Damage per level:", 3.0, 0.0, 1000.0);
        SORCERERS_PRIDE_DURATION = BUILDER.comment("Percentage by which every level of Sorcerers Pride increases the duration of spells.")
                .defineInRange("Sorcerers Pride Duration per level (%):", 30, 0, 1000);
        REVENGE_CHARM_REFLECT_DAMAGE = BUILDER.comment("Percentage of the damage taken (before armor) that the Revenge Charm: Reflect deals to the attacker. The Codex shows the default values of both charms.")
                .defineInRange("Revenge Charm Reflect damage (%):", 20, 0, 1000);
        REVENGE_CHARM_REFLECT_MAJOR_DAMAGE = BUILDER.comment("Percentage of the damage taken (before armor) that the Revenge Charm: Reflect (Major) deals to the attacker.")
                .defineInRange("Revenge Charm Reflect (Major) damage (%):", 60, 0, 1000);
        REVENGE_CHARM_REFLECT_DM_BONUS = BUILDER.comment("Percentage by which the damage of the Revenge Charm: Reflect and its Major version increases while they have Dragon Magic. 100% doubles it, so by default the Major version deals 120% of the damage taken.")
                .defineInRange("Revenge Charm Reflect Dragon Magic bonus (%):", 100, 0, 1000);
        WEATHER_FAIRY_STAFF_LIGHTNING = BUILDER.comment("If true: Every hit with the Staff of the Weather Fairy summons a lightning bolt, which hurts everything around the target and can set fires.")
                .define("Does the Staff of the Weather Fairy summon lightning bolts?", true);
        KEY_OF_HOMESTEAD_COOLDOWN = BUILDER.comment("Seconds the Key of Homestead is on cooldown after a teleport. 0 disables the cooldown.")
                .defineInRange("Key of Homestead cooldown (seconds):", 5, 0, 86_400);
        KEY_OF_HOMESTEAD_CROSS_DIMENSION = BUILDER.comment("If false: The Key of Homestead only teleports within the current dimension, neither home nor back to the return point if they are in another one. The return point is kept in this case.")
                .define("Can the Key of Homestead teleport into other dimensions?", true);
        BUILDER.pop();

        BUILDER.push("Create Integration Configs");
        ARCANE_ENGINE_SPEED = BUILDER.comment("Only used if Create is installed. Rotation speed of the Arcane Engine in RPM. Engines that are already placed adopt a changed value when their chunk is loaded.")
                .defineInRange("Arcane Engine Speed (RPM):", 16, 1, 256);
        ARCANE_ENGINE_STRESS = BUILDER.comment("Only used if Create is installed. Stress capacity of the Arcane Engine in SU, the same at every speed. The default is the capacity of a Large Water Wheel (4 RPM * 128 SU).")
                .defineInRange("Arcane Engine Stress Capacity (SU):", 512, 0, 1_000_000);
        BRIMSTONE_ENGINE_SPEED = BUILDER.comment("Only used if Create is installed. Rotation speed of the Brimstone Engine in RPM.")
                .defineInRange("Brimstone Engine Speed (RPM):", 128, 1, 256);
        BRIMSTONE_ENGINE_STRESS = BUILDER.comment("Only used if Create is installed. Stress capacity of the Brimstone Engine in SU, the same at every speed.")
                .defineInRange("Brimstone Engine Stress Capacity (SU):", 8192, 0, 1_000_000);
        BUILDER.pop();

        BUILDER.push("Accelerate Time Configs");
        ACCELERATE_TIME_ENABLED = BUILDER.comment("If false: Accelerate Time can no longer be inscribed, and spells that already contain it fail. The attribute ranges and costs can be changed in the spell part configs of Mana and Artifice, e.g. the maximum Magnitude.")
                .define("Is Accelerate Time enabled?", true);
        ACCELERATE_TIME_FACTOR = BUILDER.comment("Factor by which every Magnitude level of Accelerate Time multiplies the speed of the block's time. 2.0 doubles it with every level (1 = 2x, 2 = 4x, 3 = 8x, 4 = 16x), 1.5 results in 2x, 2x, 3x and 5x: the speed is rounded to whole ticks and is never below 2x. Effects like Sorcerers Pride can raise the Magnitude above the maximum of the spell part config. Every additional tick costs server performance, so be careful with high values. Blocks that are already accelerated keep their speed. The spell description and the Codex show the default value.")
                .defineInRange("Accelerate Time speed factor per Magnitude:", 2.0, 1.0, 10.0);
        ACCELERATE_TIME_RANDOM_TICKS = BUILDER.comment("If true: With Precision, Accelerate Time also accelerates random ticks (crops, saplings, ...) by the same factor.")
                .define("Can Accelerate Time accelerate random ticks?", true);
        ACCELERATE_TIME_EXHAUSTION = BUILDER.comment("Seconds of Chrono Exhaustion the caster suffers after casting Accelerate Time. While exhausted, neither Accelerate Time nor Chrono Anchor can be cast. 0 disables it.")
                .defineInRange("Accelerate Time Chrono Exhaustion (seconds):", 60, 0, 3600);
        CHRONOMANCY_REQUIRED_TIER = BUILDER.comment("Accelerate Time is a silver spell that becomes rote by bending time (Sunrise, Nightfall, Chrono Anchor, Ritual of Aurora, ...). This is the minimum tier from which bending time grants rote progress.")
                .defineInRange("Accelerate Time progress required tier:", 5, 1, 5);
        CHRONOMANCY_PROGRESS = BUILDER.comment("Rote progress granted by a source with the weight 1.0. Accelerate Time needs 200 rote progress.")
                .defineInRange("Accelerate Time progress per source:", 20, 0, 10_000);
        CHRONOMANCY_COOLDOWN = BUILDER.comment("Seconds that have to pass before bending time grants rote progress again. Measured in game ticks, so changing the time of day does not shorten it. 0 disables it.")
                .defineInRange("Accelerate Time progress cooldown (seconds):", 1200, 0, 86_400);
        CHRONOMANCY_SOURCES = BUILDER.comment("Additional or changed sources of rote progress, as \"id=weight\". The id is a spell part (counted when it is applied to a target, even if its effect fails), a ritual (counted when it is completed) or a source registered by a mod. A weight of 0 disables a source. Built-in: dmnr:components/sunrise=1.0, dmnr:components/moonrise=1.0, mna:components/chrono_anchor=1.0, fnc:components/postponement=1.0, dmnr:weather_fairy_staff=1.0, mna:rituals/aurora=0.5, mna:rituals/eventide=0.5")
                .defineListAllowEmpty(List.of("Accelerate Time progress sources:"), ArrayList::new, CommonConfig::isValidSource);
        BUILDER.pop();

        BUILDER.push("Transposer Configs");
        TRANSPOSER_RADIUS_NO_FOCUS = BUILDER.comment("Radius of the area a Transposer without a Mystic Focus swaps. The area is a cube right above the Transposer, 2 * radius + 1 blocks wide, long and high (0 = 1x1x1, 1 = 3x3x3). -1: The Transposer needs a Mystic Focus.")
                .defineInRange("Transposer radius without a Mystic Focus:", 0, -1, 8);
        TRANSPOSER_RADIUS_MINOR = BUILDER.comment("Radius of the area a Transposer with a Minor Mystic Focus swaps.")
                .defineInRange("Transposer radius with a Minor Mystic Focus:", 1, 0, 8);
        TRANSPOSER_RADIUS_LESSER = BUILDER.comment("Radius of the area a Transposer with a Lesser Mystic Focus swaps.")
                .defineInRange("Transposer radius with a Lesser Mystic Focus:", 2, 0, 8);
        TRANSPOSER_RADIUS_GREATER = BUILDER.comment("Radius of the area a Transposer with a Greater Mystic Focus swaps.")
                .defineInRange("Transposer radius with a Greater Mystic Focus:", 3, 0, 8);
        TRANSPOSER_PAUSE = BUILDER.comment("Ticks that have to pass after a transposition before the two Transposers involved can swap again (20 ticks = 1 second). Redstone signals during the pause are ignored, so a fast redstone clock can't swap large areas all the time. 0 disables the pause.")
                .defineInRange("Transposer pause after a transposition (ticks):", 20, 0, 72_000);
        TRANSPOSER_MOVE_ENTITIES = BUILDER.comment("If true: The Transposer also swaps the players, creatures and other entities in its area. Entities of the entity type tag dmnr:transposer_blacklist (by default the bosses) stay, like the blocks of the block tag dmnr:transposer_blacklist.")
                .define("Does the Transposer swap entities?", true);
        TRANSPOSER_REQUIRE_SAME_OWNER = BUILDER.comment("If true: A Transposer only swaps with Transposers that were placed by the same player. Transposers that were not placed by a player (e.g. by a command) can't swap then. Independent of this option, nothing is swapped if the owner of either Transposer may not break blocks in either area (claims of protection mods, wards of Mana and Artifice, ...).")
                .define("Does the Transposer need the same owner?", false);
        BUILDER.pop();

        BUILDER.push("Soul Spawner Configs");
        SOUL_SPAWNER_BASE_INTERVAL = BUILDER.comment("Seconds a Soul Spawner needs per kill of a monster with 20 health, with a sword that deals 1 damage. The time is proportional to the health of the monster and is divided by the square root of the damage: with the default, a zombie takes about 7 seconds with a netherite sword (8 damage).")
                .defineInRange("Soul Spawner base interval (seconds):", 20.0, 0.05, 3600.0);
        SOUL_SPAWNER_MIN_INTERVAL = BUILDER.comment("Seconds a Soul Spawner needs at least per kill, no matter how much damage the sword deals.")
                .defineInRange("Soul Spawner minimum interval (seconds):", 1.0, 0.05, 3600.0);
        SOUL_SPAWNER_MALUS_TIME_REDUCTION = BUILDER.comment("Percentage by which the Runic Malus of Mana and Artifice shortens the time a Soul Spawner needs per kill. The minimum interval still applies. The Codex shows the default value.")
                .defineInRange("Soul Spawner Runic Malus time reduction (%):", 25, 0, 90);
        SOUL_SPAWNER_ASTRO_BLADE_LOOTING = BUILDER.comment("Levels of Looting Astro's Anachronous Anelace of Mana and Artifice adds in a Soul Spawner, on top of its own Looting. The Codex shows the default value.")
                .defineInRange("Soul Spawner Astro Blade additional Looting levels:", 1, 0, 10);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    public static float getFlySpeedPerLevel(Player player) {
        AttributeInstance speedAttribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
        float speed = (speedAttribute != null) ? (float) speedAttribute.getValue() * 10.0f : 1.0f;

        float configMultiplier = FLY_SPEED_PER_LEVEL.get() * 1.5f / 100f;

        return (speed * configMultiplier);
    }

    /**
     * Checks an entry of {@link #CHRONOMANCY_SOURCES}: "namespace:path=weight" with a non-negative weight.
     */
    private static boolean isValidSource(Object entry) {
        if (!(entry instanceof String source)) {
            return false;
        }

        String[] parts = source.split("=");
        if (parts.length != 2 || ResourceLocation.tryParse(parts[0].trim()) == null) {
            return false;
        }

        try {
            return Float.parseFloat(parts[1].trim()) >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
