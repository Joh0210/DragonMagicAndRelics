package de.joh.dmnr.common.util;

import de.joh.dmnr.common.init.ItemInit;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.Lazy;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.CurioEquipEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The effects of the curios of this mod do not stack: an entity can only wear one curio of each family at a time.
 * <br> A family is either one of the groups in {@link #FAMILIES} (usually the tiers of one item) or, for every other
 * curio registered with {@code ItemInit.registerCurio}, the item alone. Only the curios in {@link #STACKABLE} can be
 * worn several times.
 * <br> The check runs when an item is put into a Curios slot. Cosmetic slots are ignored, as their items have no
 * effect. Curios that got into their slots in another way (e.g. by commands) stay where they are.
 * @author Joh0210
 */
public final class CurioFamilies {
    /**
     * Groups of curios that cannot be worn together.
     */
    private static final List<List<RegistryObject<Item>>> FAMILIES = List.of(
            List.of(ItemInit.REACH_RING_MINOR, ItemInit.REACH_RING, ItemInit.REACH_RING_GREATER),
            List.of(ItemInit.OCELOT_RING_MINOR, ItemInit.OCELOT_RING, ItemInit.OCELOT_RING_GREATER),
            List.of(ItemInit.BELT_OF_LIFE_MINOR, ItemInit.BELT_OF_LIFE, ItemInit.BELT_OF_LIFE_GREATER),
            List.of(ItemInit.DEFENSE_BRACELET_MINOR, ItemInit.DEFENSE_BRACELET, ItemInit.DEFENSE_BRACELET_GREATER),
            List.of(ItemInit.BRACELET_OF_WATER, ItemInit.BRACELET_OF_WATER_GREATER),
            // With Dragon Magic on both belts, they would raise the dealt and lower the taken damage at the same time
            List.of(ItemInit.GLASS_CANNON_BELT, ItemInit.STURDY_BELT),
            // Only the first ring casts its spell, so a second one would be useless
            List.of(ItemInit.RING_OF_SPELL_STORING, ItemInit.RING_OF_SPELL_STORING_COOLDOWN),
            List.of(ItemInit.REVENGE_CHARM_FIRE, ItemInit.REVENGE_CHARM_FIRE_MAJOR),
            List.of(ItemInit.REVENGE_CHARM_REFLECT, ItemInit.REVENGE_CHARM_REFLECT_MAJOR),
            List.of(ItemInit.REVENGE_CHARM_DMG, ItemInit.REVENGE_CHARM_DMG_MAJOR)
    );

    /**
     * Curios that can be worn several times: every Ring of Power and Ring of Ruling casts its own spell and pays for
     * it, and the Friends Shape combines the friends of all Bracelets of Friendship.
     */
    private static final Set<RegistryObject<Item>> STACKABLE = Set.of(
            ItemInit.RING_OF_POWER,
            ItemInit.RING_OF_RULING,
            ItemInit.BRACELET_OF_FRIENDSHIP
    );

    /**
     * The family of every curio that cannot be worn twice, built on first use (after the items are registered).
     */
    private static final Lazy<Map<Item, List<Item>>> FAMILY_OF = Lazy.concurrentOf(CurioFamilies::buildFamilies);

    private CurioFamilies() {
    }

    private static Map<Item, List<Item>> buildFamilies() {
        Map<Item, List<Item>> familyOf = new HashMap<>();
        for (List<RegistryObject<Item>> family : FAMILIES) {
            List<Item> items = family.stream().map(RegistryObject::get).toList();
            for (Item item : items) {
                if (familyOf.put(item, items) != null) {
                    throw new IllegalStateException("Curio " + item + " is listed in more than one family");
                }
            }
        }

        for (RegistryObject<Item> curio : ItemInit.getCurioSlots().keySet()) {
            if (!STACKABLE.contains(curio)) {
                familyOf.putIfAbsent(curio.get(), List.of(curio.get()));
            }
        }
        return familyOf;
    }

    /**
     * @return all items of the family of the stack, including its own item, or an empty list if it can be worn
     * several times
     */
    @NotNull
    public static List<Item> getFamily(ItemStack stack) {
        return FAMILY_OF.get().getOrDefault(stack.getItem(), List.of());
    }

    /**
     * Denies putting a curio into a slot while another slot holds a curio of its family. The slot the curio is put
     * into is skipped, so it can still replace a curio of its family there.
     */
    public static void eventHandleEquip(CurioEquipEvent event) {
        SlotContext target = event.getSlotContext();
        List<Item> family = getFamily(event.getStack());
        if (family.isEmpty() || target.cosmetic()) {
            return;
        }

        boolean familyWorn = CuriosApi.getCuriosInventory(target.entity())
                .map(curios -> curios.findCurios(stack -> family.contains(stack.getItem())).stream()
                        .anyMatch(result -> !result.slotContext().identifier().equals(target.identifier())
                                || result.slotContext().index() != target.index()))
                .orElse(false);

        if (familyWorn) {
            event.setResult(Event.Result.DENY);
        }
    }

    /**
     * Adds the line that tells the player which curios cannot be worn together with the stack.
     */
    public static void appendTooltip(ItemStack stack, List<Component> tooltip) {
        List<Item> family = getFamily(stack);
        if (family.size() == 1) {
            tooltip.add(Component.translatable("tooltip.dmnr.unique_curio").withStyle(ChatFormatting.DARK_GRAY));
        } else if (family.size() > 1) {
            List<Component> others = family.stream()
                    .filter(item -> item != stack.getItem())
                    .map(Item::getDescription)
                    .toList();
            tooltip.add(Component.translatable("tooltip.dmnr.unique_curio.family", ComponentUtils.formatList(others, Component.literal(", ")))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
