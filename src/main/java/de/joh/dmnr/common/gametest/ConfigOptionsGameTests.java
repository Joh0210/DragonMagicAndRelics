package de.joh.dmnr.common.gametest;

import com.mna.api.events.SpellCastEvent;
import com.mna.api.spells.attributes.Attribute;
import com.mna.api.spells.base.IModifiedSpellPart;
import com.mna.api.spells.parts.SpellEffect;
import com.mna.api.spells.targeting.SpellSource;
import com.mna.capabilities.playerdata.rote.PlayerRoteSpellsProvider;
import com.mna.spells.crafting.SpellRecipe;
import com.mojang.authlib.GameProfile;
import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.dragonmagic.ExternalDragonMagicInit;
import de.joh.dmnr.common.effects.beneficial.SorcerersPrideMobEffect;
import de.joh.dmnr.common.init.DataComponentInit;
import de.joh.dmnr.common.init.EffectInit;
import de.joh.dmnr.common.init.ItemInit;
import de.joh.dmnr.common.init.SpellInit;
import de.joh.dmnr.common.item.BattleMageRingItem;
import de.joh.dmnr.common.item.DragonMageArmorItem;
import de.joh.dmnr.common.item.ForceRevengeCharmItem;
import de.joh.dmnr.common.item.KeyOfHomestead;
import de.joh.dmnr.common.spell.component.AccelerateTimeComponent;
import de.joh.dmnr.common.util.CommonConfig;
import de.joh.tnl.api.item.DragonMagicSources;
import de.joh.tnl.api.item.IDragonMagicItem;
import de.joh.tnl.capabilities.CurioBoostProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;
import java.util.UUID;

/**
 * GameTests of the balancing options of items, effects and spells in the {@link CommonConfig}: the default values and
 * changed ones. Run with {@code ./gradlew runGameTestServer}; the class is only loaded when GameTests are enabled, which
 * only happens in development runs.
 * <p>
 * Every test sets the options it depends on, so the config file of the run does not matter.
 * @author Joh0210
 */
@GameTestHolder(DragonMagicAndRelics.MOD_ID)
@PrefixGameTestTemplate(false)
public class ConfigOptionsGameTests {
    private static final String TEMPLATE = "empty";
    private static final BlockPos CENTER = new BlockPos(3, 1, 3);

    @GameTest(template = TEMPLATE)
    public static void battleMageRingBonus(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BattleMageRingItem ring = (BattleMageRingItem) ItemInit.BATTLE_MAGE_RING.get();
        ItemStack stack = new ItemStack(ring);

        // 15 points above the attack damage of an empty hand
        player.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(16);
        withDefault(CommonConfig.BATTLE_MAGE_RING_BONUS, () ->
                assertClose(helper, 20.0F, ring.adjustAttacking(null, player, stack, 10.0F), "default damage"));
        withConfig(CommonConfig.BATTLE_MAGE_RING_BONUS, 100.0, () ->
                assertClose(helper, 160.0F, ring.adjustAttacking(null, player, stack, 10.0F), "damage with 100%"));
        withConfig(CommonConfig.BATTLE_MAGE_RING_BONUS, 0.0, () ->
                assertClose(helper, 10.0F, ring.adjustAttacking(null, player, stack, 10.0F), "damage with 0%"));
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void sorcerersPrideBoosts(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.addEffect(new MobEffectInstance(EffectInit.SORCERERS_PRIDE, 200, 2)); // level III

        withDefault(CommonConfig.SORCERERS_PRIDE_MAGNITUDE, () -> withDefault(CommonConfig.SORCERERS_PRIDE_DAMAGE, () ->
                withDefault(CommonConfig.SORCERERS_PRIDE_DURATION, () -> assertSpellBoost(helper, player, 2, 9, 1.9F))));
        withConfig(CommonConfig.SORCERERS_PRIDE_MAGNITUDE, 2.0, () -> withConfig(CommonConfig.SORCERERS_PRIDE_DAMAGE, 0.5, () ->
                withConfig(CommonConfig.SORCERERS_PRIDE_DURATION, 0, () -> assertSpellBoost(helper, player, 6, 1.5F, 1))));
        helper.succeed();
    }

    /**
     * Casts a spell with Force Damage (Magnitude, Damage) and Accelerate Time (Magnitude, Duration).
     */
    private static void assertSpellBoost(GameTestHelper helper, Player player, float magnitude, float damage, float durationFactor) {
        SpellRecipe unchanged = testSpell();
        SpellRecipe boosted = testSpell();
        SorcerersPrideMobEffect.spellBoost(new SpellCastEvent(boosted, new SpellSource(player, InteractionHand.MAIN_HAND), ItemStack.EMPTY, null));

        for (int i = 0; i < unchanged.getComponents().size(); i++) {
            IModifiedSpellPart<SpellEffect> before = unchanged.getComponents().get(i);
            IModifiedSpellPart<SpellEffect> after = boosted.getComponents().get(i);
            for (Attribute attribute : before.getContainedAttributes()) {
                float value = before.getValue(attribute);
                float expected = switch (attribute) {
                    case MAGNITUDE -> value + magnitude;
                    case DAMAGE -> value + damage;
                    case DURATION -> value * durationFactor;
                    default -> value;
                };
                assertClose(helper, expected, after.getValue(attribute), attribute + " of component " + i);
            }
        }
    }

    private static SpellRecipe testSpell() {
        SpellRecipe spell = new SpellRecipe(SpellInit.TRUE_TOUCH, SpellInit.FORCE_DAMAGE);
        spell.addComponent(SpellInit.ACCELERATE_TIME);
        if (spell.getComponents().size() != 2) {
            throw new GameTestAssertException("The test spell has " + spell.getComponents().size() + " components");
        }
        return spell;
    }

    @GameTest(template = TEMPLATE)
    public static void revengeCharmReflectDamage(GameTestHelper helper) {
        withDefault(CommonConfig.REVENGE_CHARM_REFLECT_DAMAGE, () -> withDefault(CommonConfig.REVENGE_CHARM_REFLECT_MAJOR_DAMAGE, () ->
                withDefault(CommonConfig.REVENGE_CHARM_REFLECT_DM_BONUS, () -> {
                    assertReflects(helper, ItemInit.REVENGE_CHARM_REFLECT, false, 4);
                    assertReflects(helper, ItemInit.REVENGE_CHARM_REFLECT, true, 8);
                    assertReflects(helper, ItemInit.REVENGE_CHARM_REFLECT_MAJOR, false, 12);
                    assertReflects(helper, ItemInit.REVENGE_CHARM_REFLECT_MAJOR, true, 24);
                })));
        withConfig(CommonConfig.REVENGE_CHARM_REFLECT_DAMAGE, 0, () -> withConfig(CommonConfig.REVENGE_CHARM_REFLECT_MAJOR_DAMAGE, 50, () ->
                withConfig(CommonConfig.REVENGE_CHARM_REFLECT_DM_BONUS, 50, () -> {
                    assertReflects(helper, ItemInit.REVENGE_CHARM_REFLECT, true, 0);
                    assertReflects(helper, ItemInit.REVENGE_CHARM_REFLECT_MAJOR, false, 10);
                    assertReflects(helper, ItemInit.REVENGE_CHARM_REFLECT_MAJOR, true, 15);
                })));
        helper.succeed();
    }

    /**
     * While Dragon Magic is switched off, the Dragon Mage Armor does not activate it, and Dragon Magic that is still active
     * from an earlier session (it is saved with the player) has no effect.
     */
    @GameTest(template = TEMPLATE)
    public static void dragonMagicEnabled(GameTestHelper helper) {
        for (boolean enabled : List.of(true, false)) {
            withConfig(CommonConfig.DRAGON_MAGIC_ENABLED, enabled, () -> {
                String state = enabled ? " while it is switched on" : " while it is switched off";
                FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "dmnr-config-test"));

                ((DragonMageArmorItem) ItemInit.DRAGON_MAGE_CHESTPLATE.get()).applySetBonus(player);
                helper.assertTrue(player.getData(CurioBoostProvider.CURIO_BOOST).isEnabled() == enabled, "The armor handles Dragon Magic wrong" + state);

                player.getData(CurioBoostProvider.CURIO_BOOST).setEnabled(true);
                helper.assertTrue(((IDragonMagicItem) ItemInit.BELT_OF_LIFE.get()).hasDragonMagic(player) == enabled, "The Belt of Life has the wrong Dragon Magic" + state);
                helper.assertTrue(ExternalDragonMagicInit.WARDING_AMULET.hasDragonMagic(player) == enabled, "The Warding Amulet has the wrong Dragon Magic" + state);
                helper.assertTrue(DragonMagicSources.getEnabled().contains(DragonMagicAndRelics.MOD_ID) == enabled, "Clients are told the wrong state of Dragon Magic" + state);
            });
        }
        helper.succeed();
    }

    /**
     * The Journal of Mysteries teaches Sorcerers Pride with Dragon Magic, or to everyone while Dragon Magic is switched off.
     */
    @GameTest(template = TEMPLATE)
    public static void journalTeachesSorcerersPride(GameTestHelper helper) {
        withConfig(CommonConfig.DRAGON_MAGIC_ENABLED, true, () -> {
            assertJournalTeaches(helper, false, false);
            assertJournalTeaches(helper, true, true);
        });
        withConfig(CommonConfig.DRAGON_MAGIC_ENABLED, false, () -> assertJournalTeaches(helper, false, true));
        helper.succeed();
    }

    private static void assertJournalTeaches(GameTestHelper helper, boolean dragonMagic, boolean expected) {
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "dmnr-config-test"));
        player.getData(CurioBoostProvider.CURIO_BOOST).setEnabled(dragonMagic);
        boolean before = player.getData(PlayerRoteSpellsProvider.ROTE).isRote(SpellInit.SORCERERS_PRIDE);
        ItemInit.JOURNAL_OF_MYSTERIES.get().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        boolean after = player.getData(PlayerRoteSpellsProvider.ROTE).isRote(SpellInit.SORCERERS_PRIDE);
        helper.assertTrue(!before && after == expected, "The journal " + (after ? "teaches" : "does not teach") + " Sorcerers Pride while Dragon Magic is "
                + (CommonConfig.DRAGON_MAGIC_ENABLED.get() ? "switched on" : "switched off") + (dragonMagic ? " and active" : " and not active"));
    }

    /**
     * Checks the damage an attacker takes from the charm after dealing 20 damage.
     */
    private static void assertReflects(GameTestHelper helper, DeferredHolder<Item, Item> charm, boolean dragonMagic, float expected) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.getData(CurioBoostProvider.CURIO_BOOST).setEnabled(dragonMagic);
        IronGolem attacker = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, CENTER);
        float health = attacker.getHealth();

        withConfig(CommonConfig.DRAGON_MAGIC_ENABLED, true, () -> ((ForceRevengeCharmItem) charm.get()).revenge(player, attacker, 20.0F));
        assertClose(helper, expected, health - attacker.getHealth(), "damage of " + charm.getId() + (dragonMagic ? " with" : " without") + " Dragon Magic");
        attacker.discard();
    }

    @GameTest(template = TEMPLATE)
    public static void weatherFairyStaffLightning(GameTestHelper helper) {
        withConfig(CommonConfig.WEATHER_FAIRY_STAFF_LIGHTNING, true, () -> assertLightningBolts(helper, 1));
        withConfig(CommonConfig.WEATHER_FAIRY_STAFF_LIGHTNING, false, () -> assertLightningBolts(helper, 0));
        helper.succeed();
    }

    private static void assertLightningBolts(GameTestHelper helper, int expected) {
        LivingEntity target = helper.spawnWithNoFreeWill(EntityType.IRON_GOLEM, CENTER);
        ItemStack staff = new ItemStack(ItemInit.WEATHER_FAIRY_STAFF.get());
        staff.getItem().hurtEnemy(staff, target, helper.makeMockPlayer(GameType.SURVIVAL));

        List<LightningBolt> bolts = helper.getLevel().getEntitiesOfClass(LightningBolt.class, new AABB(helper.absolutePos(CENTER)).inflate(1));
        // Removed before they strike, so they don't set fires or hurt anything
        bolts.forEach(LightningBolt::discard);
        target.discard();
        helper.assertTrue(bolts.size() == expected, "Expected " + expected + " lightning bolts, but found " + bolts.size());
    }

    @GameTest(template = TEMPLATE)
    public static void keyOfHomesteadCooldown(GameTestHelper helper) {
        for (int seconds : List.of(5, 0)) {
            withConfig(CommonConfig.KEY_OF_HOMESTEAD_COOLDOWN, seconds, () -> {
                FakePlayer player = playerWithHome(helper, helper.getLevel().dimension());
                useKey(player, new ItemStack(ItemInit.KEY_OF_HOMESTEAD.get()));
                helper.assertTrue(player.getCooldowns().isOnCooldown(ItemInit.KEY_OF_HOMESTEAD.get()) == seconds > 0,
                        "Wrong cooldown with " + seconds + " seconds in the config");
            });
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void keyOfHomesteadCrossDimension(GameTestHelper helper) {
        ResourceKey<Level> dimension = helper.getLevel().dimension();
        Item item = ItemInit.KEY_OF_HOMESTEAD.get();
        withConfig(CommonConfig.KEY_OF_HOMESTEAD_CROSS_DIMENSION, false, () -> withDefault(CommonConfig.KEY_OF_HOMESTEAD_COOLDOWN, () -> {
            // The home is in another dimension: nothing happens
            FakePlayer player = playerWithHome(helper, Level.NETHER);
            ItemStack key = new ItemStack(item);
            useKey(player, key);
            helper.assertFalse(item.isFoil(key), "The key stored a return point without a teleport");
            helper.assertFalse(player.getCooldowns().isOnCooldown(item), "The key is on cooldown without a teleport");

            // The home is in this dimension: there and back again
            player = playerWithHome(helper, dimension);
            useKey(player, key);
            helper.assertTrue(item.isFoil(key), "The key stored no return point");
            ItemStack foreignKey = key.copy();
            useKey(player, key);
            helper.assertFalse(item.isFoil(key), "The key kept the return point after the way back");

            // The return point is in another dimension: it is kept
            KeyOfHomestead.ReturnPoint returnPoint = foreignKey.get(DataComponentInit.RETURN_POINT);
            helper.assertTrue(returnPoint != null && returnPoint.dimension() == dimension, "The return point has the wrong dimension");
            foreignKey.set(DataComponentInit.RETURN_POINT, new KeyOfHomestead.ReturnPoint(returnPoint.position(), Level.NETHER));
            player = playerWithHome(helper, dimension);
            useKey(player, foreignKey);
            helper.assertTrue(item.isFoil(foreignKey), "The key lost a return point it can't reach");
            helper.assertFalse(player.getCooldowns().isOnCooldown(item), "The key is on cooldown without a teleport back");
        }));
        helper.succeed();
    }

    private static void useKey(Player player, ItemStack key) {
        key.getItem().finishUsingItem(key, player.level(), player);
    }

    private static FakePlayer playerWithHome(GameTestHelper helper, ResourceKey<Level> dimension) {
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "dmnr-config-test"));
        BlockPos pos = helper.absolutePos(CENTER);
        player.setPos(pos.getX(), pos.getY(), pos.getZ());
        player.setRespawnPosition(dimension, pos, 0.0F, true, false);
        return player;
    }

    @GameTest(template = TEMPLATE)
    public static void accelerateTimeFactor(GameTestHelper helper) {
        withDefault(CommonConfig.ACCELERATE_TIME_FACTOR, () -> assertExtraTicks(helper, 1, 3, 7, 15));
        withConfig(CommonConfig.ACCELERATE_TIME_FACTOR, 1.5, () -> assertExtraTicks(helper, 1, 1, 2, 4));
        withConfig(CommonConfig.ACCELERATE_TIME_FACTOR, 1.0, () -> assertExtraTicks(helper, 1, 1, 1, 1));
        withConfig(CommonConfig.ACCELERATE_TIME_FACTOR, 10.0, () -> {
            assertExtraTicks(helper, 9, 99, 999, 9999);
            helper.assertTrue(AccelerateTimeComponent.getExtraTicks(1000) > 0, "The additional ticks overflow");
        });
        helper.succeed();
    }

    /**
     * @param expected additional ticks at Magnitude 1, 2, ...
     */
    private static void assertExtraTicks(GameTestHelper helper, int... expected) {
        for (int i = 0; i < expected.length; i++) {
            int extraTicks = AccelerateTimeComponent.getExtraTicks(i + 1);
            helper.assertTrue(extraTicks == expected[i], "Expected " + expected[i] + " additional ticks at Magnitude " + (i + 1) + ", but was " + extraTicks);
        }
    }

    private static <T> void withDefault(ModConfigSpec.ConfigValue<T> option, Runnable test) {
        withConfig(option, option.getDefault(), test);
    }

    /**
     * Runs the code with another value of the option. The cache is cleared, because options that need a restart keep their
     * cached value otherwise.
     */
    private static <T> void withConfig(ModConfigSpec.ConfigValue<T> option, T value, Runnable test) {
        T previous = option.get();
        option.set(value);
        option.clearCache();
        try {
            test.run();
        } finally {
            option.set(previous);
            option.clearCache();
        }
    }

    private static void assertClose(GameTestHelper helper, float expected, float actual, String name) {
        helper.assertTrue(Math.abs(expected - actual) < 0.02F, "Wrong " + name + ": expected " + expected + ", but was " + actual);
    }
}
