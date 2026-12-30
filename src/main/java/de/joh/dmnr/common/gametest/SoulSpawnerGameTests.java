package de.joh.dmnr.common.gametest;

import com.mna.blocks.tileentities.ChalkRuneTile;
import com.mna.enchantments.framework.EnchantmentInit;
import com.mna.entities.EntityInit;
import com.mna.entities.rituals.Ritual;
import com.mna.items.ItemInit;
import com.mna.items.sorcery.CrystalPhylactery;
import com.mna.recipes.rituals.RitualRecipe;
import com.mna.rituals.MatchedRitual;
import com.mojang.authlib.GameProfile;
import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.block.SoulSpawnerBlock;
import de.joh.dmnr.common.block.entity.SoulSpawnerBlockEntity;
import de.joh.dmnr.common.block.entity.SoulSpawnerStatus;
import de.joh.dmnr.common.init.BlockInit;
import de.joh.dmnr.common.util.RLoc;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * GameTests of the Soul Spawner and the Ritual of the Caged Soul. Run with {@code ./gradlew runGameTestServer}; the class
 * is only loaded when GameTests are enabled, which only happens in development runs.
 * @author Joh0210
 */
@GameTestHolder(DragonMagicAndRelics.MOD_ID)
@PrefixGameTestTemplate(false)
public class SoulSpawnerGameTests {
    private static final String TEMPLATE = "empty";
    private static final BlockPos CENTER = new BlockPos(3, 1, 3);
    private static final BlockPos SPAWNER = new BlockPos(3, 3, 3);

    // The cage as in the recipe, the letters are its reagents and X is a rune without one
    private static final String[] CAGE = {
            "IXSXI",
            "X   X",
            "S P S",
            "X   X",
            "IXSXI"
    };

    @GameTest(template = TEMPLATE)
    public static void intervalDependsOnSwordAndMonster(GameTestHelper helper) {
        helper.assertTrue(SoulSpawnerBlockEntity.calculateInterval(20, 1, 0) == 400, "Wrong base interval");
        helper.assertTrue(SoulSpawnerBlockEntity.calculateInterval(20, 4, 0) == 200, "Four times the damage does not halve the interval");
        helper.assertTrue(SoulSpawnerBlockEntity.calculateInterval(20, 16, 0) == 100, "16 times the damage does not quarter the interval");
        helper.assertTrue(SoulSpawnerBlockEntity.calculateInterval(40, 4, 0) == 400, "The health does not count");
        helper.assertTrue(SoulSpawnerBlockEntity.calculateInterval(20, 1, 25) == 300, "Wrong time reduction");
        helper.assertTrue(SoulSpawnerBlockEntity.calculateInterval(1, 10_000, 0) == 20, "The minimum interval is ignored");

        SoulSpawnerBlockEntity zombie = place(helper, EntityType.ZOMBIE);
        // 1 damage of the player and 7 of the sword
        assertInterval(helper, zombie, new ItemStack(Items.NETHERITE_SWORD), 8);
        assertInterval(helper, zombie, enchanted(helper, Items.NETHERITE_SWORD, Enchantments.SHARPNESS, 5), 11);
        assertInterval(helper, zombie, enchanted(helper, Items.NETHERITE_SWORD, Enchantments.SMITE, 2), 13);

        // Both relics deal the same damage, but only the Runic Malus is faster
        assertInterval(helper, zombie, new ItemStack(ItemInit.ASTRO_BLADE.get()), 11);
        helper.assertTrue(zombie.getEquipment().isItemValid(SoulSpawnerBlockEntity.SLOT_WEAPON, new ItemStack(ItemInit.RUNIC_MALUS.get())), "The Runic Malus is not accepted");
        setWeapon(zombie, new ItemStack(ItemInit.RUNIC_MALUS.get()));
        helper.assertTrue(zombie.getInterval() == SoulSpawnerBlockEntity.calculateInterval(20, 11, 25), "The Runic Malus is not faster");

        SoulSpawnerBlockEntity creeper = place(helper, EntityType.CREEPER);
        assertInterval(helper, creeper, enchanted(helper, Items.NETHERITE_SWORD, Enchantments.SMITE, 2), 8);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void generatesLootLikeAKillByAPlayer(GameTestHelper helper) {
        helper.assertTrue(collect(helper, EntityType.BLAZE, new ItemStack(Items.WOODEN_SWORD), 40, Items.BLAZE_ROD) > 0, "No drops that need a player");
        helper.assertTrue(collect(helper, EntityType.MAGMA_CUBE, new ItemStack(Items.WOODEN_SWORD), 60, Items.MAGMA_CREAM) > 0, "No loot of Magma Cubes");
        helper.assertTrue(collect(helper, EntityType.SLIME, new ItemStack(Items.WOODEN_SWORD), 40, Items.SLIME_BALL) > 0, "No loot of Slimes");
        helper.assertTrue(collect(helper, EntityType.ZOMBIE, new ItemStack(Items.NETHERITE_SWORD), 100, Items.ZOMBIE_HEAD) == 0, "A head without Beheading");
        helper.assertTrue(collect(helper, EntityType.ZOMBIE, enchanted(helper, Items.NETHERITE_SWORD, EnchantmentInit.BEHEADING, 5), 150, Items.ZOMBIE_HEAD) > 0, "Beheading does not work");
        helper.assertTrue(collect(helper, EntityType.COW, enchanted(helper, Items.NETHERITE_SWORD, Enchantments.FIRE_ASPECT, 2), 20, Items.COOKED_BEEF) > 0, "Fire Aspect does not work");

        int normal = collect(helper, EntityType.COW, new ItemStack(Items.NETHERITE_SWORD), 100, Items.BEEF);
        int looting = collect(helper, EntityType.COW, enchanted(helper, Items.NETHERITE_SWORD, Enchantments.LOOTING, 3), 100, Items.BEEF);
        helper.assertTrue(looting > normal, "Looting does not work: " + looting + " instead of more than " + normal);

        // Cows drop 1 to 3 beef, Looting I adds up to 1: only the bonus of the Astro Blade makes 4 possible
        ItemStack blade = new ItemStack(ItemInit.ASTRO_BLADE.get());
        int best = 0;
        for (int i = 0; i < 150; i++) {
            best = Math.max(best, collect(helper, EntityType.COW, blade, 1, Items.BEEF));
        }
        helper.assertTrue(best == 4, "The Astro Blade should add one level of Looting, but the most beef was " + best);
        helper.assertFalse(blade.isEnchanted(), "The Astro Blade itself was enchanted");

        helper.assertTrue(helper.getLevel().getEntitiesOfClass(Mob.class, new AABB(helper.absolutePos(CENTER)).inflate(3)).isEmpty(), "A monster was spawned");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 300)
    public static void worksUntilPoweredOrWithoutSword(GameTestHelper helper) {
        SoulSpawnerBlockEntity spawner = place(helper, EntityType.CHICKEN);
        assertStatus(helper, spawner, SoulSpawnerStatus.NO_WEAPON);
        ItemStack sword = enchanted(helper, Items.NETHERITE_SWORD, Enchantments.SHARPNESS, 5);
        setWeapon(spawner, sword);
        int interval = spawner.getInterval();

        helper.runAfterDelay(interval + 5, () -> {
            helper.assertTrue(sword.getDamageValue() == 1, "Expected one kill with one hit, but the damage is " + sword.getDamageValue());
            helper.assertBlockProperty(SPAWNER, SoulSpawnerBlock.ACTIVE, true);

            helper.setBlock(SPAWNER.above(), Blocks.REDSTONE_BLOCK);
            assertStatus(helper, spawner, SoulSpawnerStatus.POWERED);
        });
        helper.runAfterDelay(3L * interval + 5, () -> {
            helper.assertTrue(sword.getDamageValue() == 1, "It works despite the redstone signal");
            helper.assertBlockProperty(SPAWNER, SoulSpawnerBlock.ACTIVE, false);

            helper.setBlock(SPAWNER.above(), Blocks.AIR);
            assertStatus(helper, spawner, SoulSpawnerStatus.WORKING);
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void wearsDownSword(GameTestHelper helper) {
        SoulSpawnerBlockEntity spawner = place(helper, EntityType.ZOMBIE);
        ItemStack sword = new ItemStack(Items.NETHERITE_SWORD);
        setWeapon(spawner, sword);
        spawner.kill(helper.getLevel());
        helper.assertTrue(sword.getDamageValue() == 3, "20 health with 8 damage should cost 3 durability, not " + sword.getDamageValue());

        sword.setDamageValue(sword.getMaxDamage() - 1);
        spawner.kill(helper.getLevel());
        helper.assertTrue(spawner.getEquipment().getStackInSlot(SoulSpawnerBlockEntity.SLOT_WEAPON).isEmpty(), "The sword did not break");
        assertStatus(helper, spawner, SoulSpawnerStatus.NO_WEAPON);

        ItemStack blade = new ItemStack(ItemInit.ASTRO_BLADE.get());
        setWeapon(spawner, blade);
        spawner.kill(helper.getLevel());
        helper.assertTrue(!blade.isEmpty() && blade.getDamageValue() == 0, "The Astro Blade was damaged");
        assertStatus(helper, spawner, SoulSpawnerStatus.WORKING);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void keepsLootWhenStorageIsFull(GameTestHelper helper) {
        SoulSpawnerBlockEntity spawner = place(helper, EntityType.COW);
        setWeapon(spawner, new ItemStack(ItemInit.ASTRO_BLADE.get()));
        for (int slot = 0; slot < SoulSpawnerBlockEntity.STORAGE_SLOTS; slot++) {
            spawner.getStorage().setStackInSlot(slot, new ItemStack(Items.STICK, 64));
        }
        // Cows always drop beef
        spawner.kill(helper.getLevel());
        assertStatus(helper, spawner, SoulSpawnerStatus.STORAGE_FULL);

        spawner.loadWithComponents(spawner.saveWithoutMetadata(helper.getLevel().registryAccess()), helper.getLevel().registryAccess());
        assertStatus(helper, spawner, SoulSpawnerStatus.STORAGE_FULL);
        helper.assertTrue(spawner.getMob() != null && spawner.getMob().getType() == EntityType.COW, "The monster was not saved");

        spawner.getStorage().setStackInSlot(0, ItemStack.EMPTY);
        spawner.getStorage().setStackInSlot(1, ItemStack.EMPTY);
        assertStatus(helper, spawner, SoulSpawnerStatus.WORKING);
        helper.assertTrue(count(spawner, Items.BEEF) > 0, "The loot was lost");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void phylacteryReplacesMonster(GameTestHelper helper) {
        SoulSpawnerBlockEntity spawner = place(helper, null);
        assertStatus(helper, spawner, SoulSpawnerStatus.NO_MOB);
        spawner = place(helper, EntityType.ZOMBIE);

        ItemStack phylactery = fullPhylactery(helper);
        int slot = SoulSpawnerBlockEntity.SLOT_PHYLACTERY;
        helper.assertFalse(spawner.getEquipment().isItemValid(slot, new ItemStack(ItemInit.CRYSTAL_PHYLACTERY.get())), "An empty phylactery is accepted");
        CrystalPhylactery.setFillAmount(phylactery, CrystalPhylactery.getSoulCap() - 1);
        helper.assertFalse(spawner.getEquipment().isItemValid(slot, phylactery), "A phylactery that is not full is accepted");
        CrystalPhylactery.setFillAmount(phylactery, CrystalPhylactery.getSoulCap());
        helper.assertTrue(spawner.getEquipment().insertItem(slot, phylactery, false).isEmpty(), "A full phylactery is not accepted");
        assertMob(helper, spawner, EntityType.BLAZE);

        spawner.getEquipment().extractItem(slot, 1, false);
        assertMob(helper, spawner, EntityType.ZOMBIE);

        CompoundTag wither = new CompoundTag();
        wither.putString(Entity.ID_TAG, "minecraft:wither");
        helper.assertTrue(SoulSpawnerBlockEntity.createMob(helper.getLevel(), wither) == null, "Bosses are allowed");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void automation(GameTestHelper helper) {
        for (Direction side : Direction.values()) {
            SoulSpawnerBlockEntity spawner = place(helper, EntityType.COW);
            spawner.getStorage().setStackInSlot(0, new ItemStack(Items.BEEF, 5));
            IItemHandler handler = helper.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, helper.absolutePos(SPAWNER), side);
            helper.assertTrue(handler != null, "There is no item handler at " + side);

            boolean acceptsEquipment = side != Direction.DOWN;
            helper.assertFalse(ItemHandlerHelper.insertItem(handler, new ItemStack(Items.STICK), false).isEmpty(), "Anything can be inserted at " + side);
            helper.assertTrue(ItemHandlerHelper.insertItem(handler, new ItemStack(Items.IRON_SWORD), false).isEmpty() == acceptsEquipment, "Wrong access to the sword at " + side);
            helper.assertTrue(ItemHandlerHelper.insertItem(handler, fullPhylactery(helper), false).isEmpty() == acceptsEquipment, "Wrong access to the phylactery at " + side);

            List<Item> extracted = new ArrayList<>();
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.extractItem(slot, 64, false);
                if (!stack.isEmpty()) {
                    extracted.add(stack.getItem());
                }
            }
            List<Item> expected = side == Direction.UP ? List.of(Items.IRON_SWORD, ItemInit.CRYSTAL_PHYLACTERY.get()) : List.of(Items.BEEF);
            helper.assertTrue(extracted.equals(expected), "Extracted at " + side + ": " + extracted);
            helper.setBlock(SPAWNER, Blocks.AIR);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void hoppers(GameTestHelper helper) {
        SoulSpawnerBlockEntity spawner = place(helper, EntityType.COW);
        ItemStack worn = new ItemStack(Items.WOODEN_SWORD);
        worn.setDamageValue(worn.getMaxDamage() - 1);
        setWeapon(spawner, worn);
        helper.setBlock(SPAWNER.above(), Blocks.HOPPER);
        helper.setBlock(SPAWNER.below(), Blocks.HOPPER);
        ((HopperBlockEntity) helper.getBlockEntity(SPAWNER.above())).setItem(0, new ItemStack(Items.DIAMOND_SWORD));

        helper.runAfterDelay(20, () -> {
            helper.assertTrue(spawner.getEquipment().getStackInSlot(SoulSpawnerBlockEntity.SLOT_WEAPON).is(Items.WOODEN_SWORD), "The sword was replaced too early");
            spawner.kill(helper.getLevel());
        });
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(spawner.getEquipment().getStackInSlot(SoulSpawnerBlockEntity.SLOT_WEAPON).is(Items.DIAMOND_SWORD), "The broken sword was not replaced");
            helper.assertFalse(((HopperBlockEntity) helper.getBlockEntity(SPAWNER.below())).isEmpty(), "The loot was not collected");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void silkTouchKeepsMonster(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(SPAWNER);
        SoulSpawnerBlockEntity spawner = place(helper, EntityType.SKELETON);
        setWeapon(spawner, new ItemStack(Items.IRON_SWORD));

        ItemStack pickaxe = new ItemStack(Items.NETHERITE_PICKAXE);
        helper.assertTrue(Block.getDrops(spawner.getBlockState(), level, pos, spawner, null, pickaxe).isEmpty(), "It drops without Silk Touch");
        List<ItemStack> drops = Block.getDrops(spawner.getBlockState(), level, pos, spawner, null, enchanted(helper, Items.NETHERITE_PICKAXE, Enchantments.SILK_TOUCH, 1));
        helper.assertTrue(drops.size() == 1 && drops.getFirst().getItem() instanceof BlockItem, "Silk Touch drops " + drops);

        level.destroyBlock(pos, false);
        helper.assertItemEntityCountIs(Items.IRON_SWORD, SPAWNER, 3, 1);

        ItemStack item = drops.getFirst();
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        ((BlockItem) item.getItem()).place(new BlockPlaceContext(level, null, InteractionHand.MAIN_HAND, item, hit));
        SoulSpawnerBlockEntity placed = (SoulSpawnerBlockEntity) helper.getBlockEntity(SPAWNER);
        assertMob(helper, placed, EntityType.SKELETON);
        assertStatus(helper, placed, SoulSpawnerStatus.NO_WEAPON);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 400)
    public static void ritualTransformsSpawner(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        // M&A looks for the caster among the players of the level
        FakePlayer caster = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "dmnr-spawner-test"));
        caster.setPos(helper.absoluteVec(CENTER.above(3).getBottomCenter()));
        level.addNewPlayer(caster);

        BlockPos spawnerPos = CENTER.above(3);
        helper.setBlock(spawnerPos, Blocks.SPAWNER);
        ((SpawnerBlockEntity) helper.getBlockEntity(spawnerPos)).setEntityId(EntityType.SKELETON, level.getRandom());

        for (int x = 0; x < CAGE.length; x++) {
            for (int z = 0; z < CAGE.length; z++) {
                BlockPos pos = new BlockPos(x + 1, 1, z + 1);
                helper.setBlock(pos.below(), Blocks.STONE);
                char key = CAGE[x].charAt(z);
                if (key == ' ') {
                    continue;
                }
                helper.setBlock(pos, com.mna.blocks.BlockInit.CHALK_RUNE.get());
                Item reagent = switch (key) {
                    case 'I' -> Items.IRON_BARS;
                    case 'S' -> Items.SOUL_TORCH;
                    case 'P' -> ItemInit.CRYSTAL_PHYLACTERY.get();
                    default -> Items.AIR;
                };
                if (reagent != Items.AIR) {
                    ((ChalkRuneTile) helper.getBlockEntity(pos)).setItem(0, new ItemStack(reagent));
                }
            }
        }

        BlockPos center = helper.absolutePos(CENTER);
        MatchedRitual match = RitualRecipe.matchAnyInWorld(center, level);
        helper.assertTrue(match != null && match.getRitual().getId().equals(RLoc.create("rituals/caged_soul")), "The cage is not recognized as the ritual");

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
            helper.assertBlockPresent(BlockInit.SOUL_SPAWNER.get(), spawnerPos);
            assertMob(helper, (SoulSpawnerBlockEntity) helper.getBlockEntity(spawnerPos), EntityType.SKELETON);
            level.removePlayerImmediately(caster, Entity.RemovalReason.DISCARDED);
        });
    }

    private static SoulSpawnerBlockEntity place(GameTestHelper helper, @Nullable EntityType<?> mob) {
        helper.setBlock(SPAWNER, Blocks.AIR);
        helper.setBlock(SPAWNER, BlockInit.SOUL_SPAWNER.get());
        SoulSpawnerBlockEntity spawner = (SoulSpawnerBlockEntity) helper.getBlockEntity(SPAWNER);
        if (mob != null) {
            CompoundTag entityData = new CompoundTag();
            entityData.putString(Entity.ID_TAG, EntityType.getKey(mob).toString());
            spawner.setSpawnerMob(entityData);
        }
        return spawner;
    }

    private static void setWeapon(SoulSpawnerBlockEntity spawner, ItemStack weapon) {
        spawner.getEquipment().setStackInSlot(SoulSpawnerBlockEntity.SLOT_WEAPON, weapon);
    }

    private static ItemStack enchanted(GameTestHelper helper, Item item, ResourceKey<Enchantment> enchantment, int level) {
        ItemStack stack = new ItemStack(item);
        stack.enchant(helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(enchantment), level);
        return stack;
    }

    private static int collect(GameTestHelper helper, EntityType<?> mob, ItemStack weapon, int kills, Item item) {
        SoulSpawnerBlockEntity spawner = place(helper, mob);
        setWeapon(spawner, weapon);
        int count = 0;
        for (int i = 0; i < kills; i++) {
            weapon.setDamageValue(0);
            spawner.kill(helper.getLevel());
            count += count(spawner, item);
            for (int slot = 0; slot < SoulSpawnerBlockEntity.STORAGE_SLOTS; slot++) {
                spawner.getStorage().setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
        setWeapon(spawner, ItemStack.EMPTY);
        return count;
    }

    private static int count(SoulSpawnerBlockEntity spawner, Item item) {
        int count = 0;
        for (int slot = 0; slot < SoulSpawnerBlockEntity.STORAGE_SLOTS; slot++) {
            ItemStack stack = spawner.getStorage().getStackInSlot(slot);
            count += stack.is(item) ? stack.getCount() : 0;
        }
        return count;
    }

    private static ItemStack fullPhylactery(GameTestHelper helper) {
        ItemStack phylactery = new ItemStack(ItemInit.CRYSTAL_PHYLACTERY.get());
        CrystalPhylactery.setEntityType(phylactery, EntityType.BLAZE, helper.getLevel());
        CrystalPhylactery.setFillAmount(phylactery, CrystalPhylactery.getSoulCap());
        return phylactery;
    }

    private static void assertInterval(GameTestHelper helper, SoulSpawnerBlockEntity spawner, ItemStack weapon, double damage) {
        setWeapon(spawner, weapon);
        int expected = SoulSpawnerBlockEntity.calculateInterval(20, damage, 0);
        helper.assertTrue(spawner.getInterval() == expected, "Expected an interval of " + expected + " ticks, but it is " + spawner.getInterval());
    }

    private static void assertStatus(GameTestHelper helper, SoulSpawnerBlockEntity spawner, SoulSpawnerStatus expected) {
        helper.assertTrue(spawner.getStatus() == expected, "Expected status " + expected + ", but it is " + spawner.getStatus());
    }

    private static void assertMob(GameTestHelper helper, SoulSpawnerBlockEntity spawner, EntityType<?> expected) {
        Mob mob = spawner.getMob();
        helper.assertTrue(mob != null && mob.getType() == expected, "Expected " + expected + ", but it holds " + mob);
    }
}
