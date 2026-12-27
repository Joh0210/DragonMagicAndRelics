package de.joh.dmnr.common.gametest;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.init.ItemInit;
import de.joh.dmnr.common.util.RLoc;
import de.joh.tnl.api.item.CurioFamilies;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.DeferredHolder;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;


/**
 * GameTests of {@link CurioFamilies}. Run with {@code ./gradlew runGameTestServer}; the class is only loaded when
 * GameTests are enabled, which only happens in development runs.
 * <p>
 * The tests ask the ring slots of a mock player whether they accept an item, like the Curios screen does.
 * @author Joh0210
 */
@GameTestHolder(DragonMagicAndRelics.MOD_ID)
@PrefixGameTestTemplate(false)
public class CurioFamiliesGameTests {
    private static final String TEMPLATE = "empty";
    private static final String RING = "ring";
    private static final int RING_SLOTS = 3;

    @GameTest(template = TEMPLATE)
    public static void deniesSecondCurioOfFamily(GameTestHelper helper) {
        IDynamicStackHandler rings = ringSlots(helper);
        rings.setStackInSlot(0, new ItemStack(ItemInit.REACH_RING_MINOR.get()));

        assertAccepts(helper, rings, 1, ItemInit.REACH_RING_MINOR, false);
        assertAccepts(helper, rings, 1, ItemInit.REACH_RING_GREATER, false);
        assertAccepts(helper, rings, 1, ItemInit.OCELOT_RING, true);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void deniesDuplicateOfSingleCurio(GameTestHelper helper) {
        IDynamicStackHandler rings = ringSlots(helper);
        rings.setStackInSlot(0, new ItemStack(ItemInit.BATTLE_MAGE_RING.get()));

        assertAccepts(helper, rings, 1, ItemInit.BATTLE_MAGE_RING, false);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void replacesCurioOfFamilyInSameSlot(GameTestHelper helper) {
        IDynamicStackHandler rings = ringSlots(helper);
        rings.setStackInSlot(0, new ItemStack(ItemInit.REACH_RING_MINOR.get()));

        assertAccepts(helper, rings, 0, ItemInit.REACH_RING_GREATER, true);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void acceptsStackableCurioSeveralTimes(GameTestHelper helper) {
        IDynamicStackHandler rings = ringSlots(helper);
        rings.setStackInSlot(0, new ItemStack(ItemInit.RING_OF_POWER.get()));
        rings.setStackInSlot(1, new ItemStack(ItemInit.RING_OF_POWER.get()));

        assertAccepts(helper, rings, 2, ItemInit.RING_OF_POWER, true);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void ignoresCosmeticSlots(GameTestHelper helper) {
        IDynamicStackHandler rings = ringSlots(helper);
        rings.setStackInSlot(0, new ItemStack(ItemInit.REACH_RING_MINOR.get()));

        IDynamicStackHandler cosmetics = ringHandler(helper).getCosmeticStacks();
        helper.assertTrue(cosmetics.isItemValid(1, new ItemStack(ItemInit.REACH_RING_MINOR.get())),
                "The cosmetic ring slot does not accept a Minor Reach Ring next to a worn one");
        helper.succeed();
    }

    /**
     * @return the ring slots of a new mock player, at least {@link #RING_SLOTS} of them
     */
    private static IDynamicStackHandler ringSlots(GameTestHelper helper) {
        return ringHandler(helper).getStacks();
    }

    private static ICurioStacksHandler ringHandler(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ICurioStacksHandler handler = CuriosApi.getCuriosInventory(player)
                .flatMap(curios -> curios.getStacksHandler(RING))
                .orElseThrow(() -> new GameTestAssertException("The mock player has no ring slots"));

        if (handler.getSlots() < RING_SLOTS) {
            handler.addTransientModifier(new AttributeModifier(RLoc.create("gametest_ring_slots"),
                    RING_SLOTS - handler.getSlots(), AttributeModifier.Operation.ADD_VALUE));
            handler.update();
        }
        helper.assertTrue(handler.getSlots() >= RING_SLOTS, "The mock player has only " + handler.getSlots() + " ring slots");
        return handler;
    }

    private static void assertAccepts(GameTestHelper helper, IDynamicStackHandler slots, int slot, DeferredHolder<Item, Item> item, boolean expected) {
        boolean accepts = slots.isItemValid(slot, new ItemStack(item.get()));
        helper.assertTrue(accepts == expected, "Ring slot " + slot + (accepts ? " accepts " : " does not accept ") + item.getId());
    }
}
