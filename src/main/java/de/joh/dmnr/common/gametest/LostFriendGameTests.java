package de.joh.dmnr.common.gametest;

import com.mna.api.ManaAndArtificeMod;
import com.mna.blocks.BlockInit;
import com.mna.blocks.tileentities.ChalkRuneTile;
import com.mna.entities.EntityInit;
import com.mna.entities.rituals.Ritual;
import com.mna.items.ItemInit;
import com.mna.recipes.rituals.RitualRecipe;
import com.mna.rituals.MatchedRitual;
import com.mojang.authlib.GameProfile;
import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.ritual.LostFriendRitual;
import de.joh.dmnr.common.util.LostFriendsData;
import de.joh.dmnr.common.util.RLoc;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.WolfVariants;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * GameTests of the Ritual of the Lost Friend. Run with {@code ./gradlew runGameTestServer}; the class is only loaded when
 * GameTests are enabled, which only happens in development runs.
 * @author Joh0210
 */
@GameTestHolder(DragonMagicAndRelics.MOD_ID)
@PrefixGameTestTemplate(false)
public class LostFriendGameTests {
    private static final String TEMPLATE = "empty";
    private static final BlockPos CENTER = new BlockPos(3, 1, 3);
    private static final int TIMEOUT = 400;

    // The heart as in the recipe, the letters are its reagents and X is a rune without one
    private static final String[] HEART = {
            " A   A ",
            "B X X B",
            "X  N  X",
            "B  M  B",
            " X   X ",
            "  X X  ",
            "   T   "
    };

    /**
     * The properties of the animal survive, its items and the circumstances of its death do not.
     */
    @GameTest(template = TEMPLATE)
    public static void keepsEverythingExceptItems(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        LostFriendsData data = LostFriendsData.get(level.getServer());
        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);

        Wolf wolf = tamedWolf(helper, owner, "Rex");
        wolf.setVariant(level.registryAccess().registryOrThrow(Registries.WOLF_VARIANT).getHolderOrThrow(WolfVariants.ASHEN));
        CompoundTag wolfData = new CompoundTag();
        wolf.saveWithoutId(wolfData);
        wolfData.putByte("CollarColor", (byte) DyeColor.LIME.getId());
        wolf.load(wolfData);
        wolf.setBodyArmorItem(new ItemStack(Items.WOLF_ARMOR));
        wolf.addEffect(new MobEffectInstance(MobEffects.WITHER, 1000));
        wolf.igniteForSeconds(100);
        UUID wolfId = wolf.getUUID();
        die(helper, wolf);

        Wolf revivedWolf = (Wolf) reviveOne(helper, data, owner);
        helper.assertTrue(revivedWolf.isAlive() && revivedWolf.getHealth() == revivedWolf.getMaxHealth() && revivedWolf.getMaxHealth() == 40, "The wolf is not healthy");
        helper.assertTrue(revivedWolf.isTame() && owner.getUUID().equals(revivedWolf.getOwnerUUID()), "The wolf is not tamed");
        helper.assertTrue("Rex".equals(revivedWolf.getName().getString()), "The wolf lost its name");
        helper.assertTrue(revivedWolf.getVariant().is(WolfVariants.ASHEN), "The wolf lost its variant");
        helper.assertTrue(revivedWolf.getCollarColor() == DyeColor.LIME, "The wolf lost the color of its collar");
        helper.assertTrue(revivedWolf.getUUID().equals(wolfId), "The wolf lost its UUID");
        helper.assertTrue(revivedWolf.getBodyArmorItem().isEmpty(), "The armor was duplicated");
        helper.assertTrue(revivedWolf.getActiveEffects().isEmpty() && !revivedWolf.isOnFire(), "The wolf still suffers from its death");
        revivedWolf.discard();

        Donkey donkey = helper.spawnWithNoFreeWill(EntityType.DONKEY, CENTER);
        donkey.tameWithName(owner);
        donkey.setChest(true);
        CompoundTag donkeyData = new CompoundTag();
        donkey.saveWithoutId(donkeyData);
        donkeyData.put("SaddleItem", new ItemStack(Items.SADDLE).save(level.registryAccess()));
        CompoundTag diamonds = (CompoundTag) new ItemStack(Items.DIAMOND, 5).save(level.registryAccess());
        diamonds.putByte("Slot", (byte) 0);
        donkeyData.getList("Items", CompoundTag.TAG_COMPOUND).add(diamonds);
        donkey.load(donkeyData);
        helper.assertTrue(donkey.isSaddled() && donkey.hasChest() && donkey.getInventory().getItem(1).is(Items.DIAMOND), "The donkey was not equipped");
        die(helper, donkey);

        Donkey revivedDonkey = (Donkey) reviveOne(helper, data, owner);
        helper.assertTrue(revivedDonkey.isTamed() && owner.getUUID().equals(revivedDonkey.getOwnerUUID()), "The donkey is not tamed");
        helper.assertFalse(revivedDonkey.isSaddled() || revivedDonkey.hasChest() || !revivedDonkey.getInventory().isEmpty(), "The items of the donkey were duplicated");
        revivedDonkey.discard();

        helper.assertFalse(data.hasFriends(owner.getUUID()), "The revived animals are still remembered");
        helper.succeed();
    }

    /**
     * Wild animals and summoned creatures are not remembered, and nobody can revive the animals of someone else.
     */
    @GameTest(template = TEMPLATE)
    public static void ignoresSummonsAndWildAnimals(GameTestHelper helper) {
        LostFriendsData data = LostFriendsData.get(helper.getLevel().getServer());
        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);

        Wolf summonOfMna = tamedWolf(helper, owner, "Summon");
        ManaAndArtificeMod.getSummonHelper().makeSummon(summonOfMna, owner, 200);
        helper.assertFalse(LostFriendRitual.isFriend(summonOfMna), "A summon of M&A is a friend");
        die(helper, summonOfMna);

        Wolf summonOfOtherMod = tamedWolf(helper, owner, "Summon");
        summonOfOtherMod.finalizeSpawn(helper.getLevel(), helper.getLevel().getCurrentDifficultyAt(helper.absolutePos(CENTER)), MobSpawnType.MOB_SUMMONED, null);
        die(helper, summonOfOtherMod);

        die(helper, helper.spawnWithNoFreeWill(EntityType.WOLF, CENTER));
        helper.assertFalse(data.hasFriends(owner.getUUID()), "A summoned creature can be revived");

        Wolf friend = tamedWolf(helper, owner, "Friend");
        // removed without dying, e.g. picked up with an item
        friend.discard();
        helper.assertFalse(data.hasFriends(owner.getUUID()), "An animal that did not die can be revived");

        die(helper, tamedWolf(helper, owner, "Friend"));
        helper.assertTrue(data.hasFriends(owner.getUUID()), "The tamed wolf was forgotten");
        helper.assertFalse(data.hasFriends(UUID.randomUUID()), "Someone else can revive the wolf");
        helper.succeed();
    }

    /**
     * The data survives a restart, the last deceased animal returns first and only a limited number is remembered.
     */
    @GameTest(template = TEMPLATE)
    public static void savesAsStack(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        UUID owner = UUID.randomUUID();
        LostFriendsData data = new LostFriendsData();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (int i = 0; i < LostFriendsData.MAX_FRIENDS + 1; i++) {
            Wolf wolf = tamedWolf(helper, player, String.valueOf(i));
            data.remember(owner, wolf);
            wolf.discard();
        }

        LostFriendsData loaded = LostFriendsData.load(data.save(new CompoundTag(), level.registryAccess()), level.registryAccess());
        List<String> names = new ArrayList<>();
        loaded.revive(owner, level, Integer.MAX_VALUE, friend -> {
            String name = friend.getName().getString();
            names.add(name);
            return !name.equals("50"); // could not be spawned
        });
        helper.assertTrue(names.size() == LostFriendsData.MAX_FRIENDS, "Remembered " + names.size() + " animals");
        helper.assertTrue(names.getFirst().equals("100") && names.getLast().equals("1"), "Wrong order: " + names);

        names.clear();
        loaded.revive(owner, level, 1, friend -> names.add(friend.getName().getString()));
        helper.assertTrue(names.equals(List.of("50")), "The animal that could not be spawned was forgotten");
        helper.assertFalse(loaded.hasFriends(owner), "The revived animals are still remembered");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = TIMEOUT)
    public static void ritualRevivesLastFriend(GameTestHelper helper) {
        performRitual(helper, false, List.of("Second"));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = TIMEOUT)
    public static void ritualRevivesAllFriends(GameTestHelper helper) {
        performRitual(helper, true, List.of("First", "Second"));
    }

    /**
     * Draws the heart, places the reagents and lets the ritual of M&A run; only the manaweaving is skipped.
     */
    private static void performRitual(GameTestHelper helper, boolean optionalReagent, List<String> expected) {
        ServerLevel level = helper.getLevel();
        // M&A looks for the caster among the players of the level
        FakePlayer caster = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "dmnr-ritual-test"));
        caster.setPos(helper.absoluteVec(CENTER.above(2).getBottomCenter()));
        level.addNewPlayer(caster);
        die(helper, tamedWolf(helper, caster, "First"));
        die(helper, tamedWolf(helper, caster, "Second"));

        for (int x = 0; x < HEART.length; x++) {
            for (int z = 0; z < HEART.length; z++) {
                BlockPos pos = new BlockPos(x, 1, z);
                helper.setBlock(pos.below(), Blocks.STONE);
                char key = HEART[x].charAt(z);
                if (key == ' ') {
                    continue;
                }
                helper.setBlock(pos, BlockInit.CHALK_RUNE.get());
                Item reagent = switch (key) {
                    case 'A' -> Items.GOLDEN_APPLE;
                    case 'B' -> Items.BONE;
                    case 'M' -> ItemInit.CRYSTAL_OF_MEMORIES.get();
                    case 'N' -> optionalReagent ? Items.NETHERITE_INGOT : Items.AIR;
                    case 'T' -> Items.GHAST_TEAR;
                    default -> Items.AIR;
                };
                if (reagent != Items.AIR) {
                    ((ChalkRuneTile) helper.getBlockEntity(pos)).setItem(0, new ItemStack(reagent));
                }
            }
        }

        BlockPos center = helper.absolutePos(CENTER);
        MatchedRitual match = RitualRecipe.matchAnyInWorld(center, level);
        helper.assertTrue(match != null && match.getRitual().getId().equals(RLoc.create("rituals/lost_friend")), "The heart is not recognized as the ritual");

        Ritual ritual = new Ritual(EntityInit.RITUAL_ENTITY.get(), level);
        ritual.setPos(center.getX() + 0.5, center.getY(), center.getZ() + 0.5);
        ritual.setRitualBlockLocations(match.getPositions());
        ritual.setRitualName(match.getRitual().getId());
        ritual.setCasterUUID(caster.getUUID());
        ritual.setSpeed(0.1F);
        ritual.preConsumePatterns(new ArrayList<>(ritual.getRequiredPatterns()));
        level.addFreshEntity(ritual);
        helper.assertTrue(ritual.confirmRitualReagents(), "The reagents are not accepted");

        helper.succeedWhen(() -> {
            helper.assertTrue(ritual.isRemoved(), "The ritual is still running");
            List<String> names = level.getEntitiesOfClass(Wolf.class, new AABB(center).inflate(4), wolf -> wolf.isAlive() && wolf.isOwnedBy(caster))
                    .stream().map(wolf -> wolf.getName().getString()).sorted().toList();
            helper.assertTrue(names.equals(expected), "Expected " + expected + ", but revived " + names);
            helper.assertTrue(LostFriendsData.get(level.getServer()).hasFriends(caster.getUUID()) != optionalReagent, "Wrong animals are still remembered");
            level.removePlayerImmediately(caster, Entity.RemovalReason.DISCARDED);
        });
    }

    private static Wolf tamedWolf(GameTestHelper helper, Player owner, String name) {
        Wolf wolf = helper.spawnWithNoFreeWill(EntityType.WOLF, CENTER);
        wolf.tame(owner);
        wolf.setCustomName(Component.literal(name));
        return wolf;
    }

    private static void die(GameTestHelper helper, Mob entity) {
        entity.kill();
        // M&A removes its summons instead of letting them die
        helper.assertTrue(entity.isDeadOrDying() || entity.isRemoved(), entity.getName().getString() + " did not die");
        entity.discard();
    }

    private static Entity reviveOne(GameTestHelper helper, LostFriendsData data, Player owner) {
        List<Entity> revived = new ArrayList<>();
        int count = data.revive(owner.getUUID(), helper.getLevel(), 1, friend -> {
            friend.setPos(helper.absoluteVec(CENTER.getBottomCenter()));
            return helper.getLevel().addFreshEntity(friend) && revived.add(friend);
        });
        helper.assertTrue(count == 1 && revived.size() == 1, "Revived " + count + " animals");
        return revived.getFirst();
    }
}
