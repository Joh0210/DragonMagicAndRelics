package de.joh.dmnr.common.item.material;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.util.RLoc;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Materials of the armor of this mod. The durability is not part of the material, the items set it themselves with the
 * {@code ..._DURABILITY} multiplier of their material ({@link ArmorItem.Type#getDurability(int)}).
 * @author Joh0210
 */
public class ArmorMaterials {
    public static final int NIGHT_GOGGLES_DURABILITY = 9;
    public static final int DISAPPEARING_TIARA_DURABILITY = 9;
    public static final int HYDRA_CROWN_DURABILITY = 9;
    public static final int RUNE_DURABILITY = 13;
    public static final int DRAGON_MAGE_ARMOR_DURABILITY = 37;

    private static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, DragonMagicAndRelics.MOD_ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> NIGHT_GOGGLES_MATERIAL =
            register("night", defense(1, 2, 3, 1), 17, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F, () -> Ingredient.of(Items.LEATHER));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DISAPPEARING_TIARA_MATERIAL =
            register("tiara", defense(2, 2, 3, 1), 19, SoundEvents.ARMOR_EQUIP_GOLD, 1.0F, 0.0F, () -> Ingredient.of(Items.IRON_INGOT));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> HYDRA_CROWN_MATERIAL =
            register("hydra", defense(1, 4, 5, 2), 20, SoundEvents.ARMOR_EQUIP_GOLD, 1.0F, 0.0F, () -> Ingredient.of(Items.GOLD_INGOT));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> RUNE_MATERIAL =
            register("runemage", defense(1, 3, 4, 1), 25, SoundEvents.ARMOR_EQUIP_GOLD, 0.0F, 0.0F, () -> Ingredient.of(Items.GOLD_INGOT));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DRAGON_MAGE_ARMOR_MATERIAL =
            register("dragon_mage", defense(5, 7, 9, 5), 20, SoundEvents.ARMOR_EQUIP_NETHERITE, 4.0F, 0.1F, () -> Ingredient.of(Items.NETHERITE_INGOT));

    private static Map<ArmorItem.Type, Integer> defense(int boots, int leggings, int chestplate, int helmet) {
        return Map.of(
                ArmorItem.Type.BOOTS, boots,
                ArmorItem.Type.LEGGINGS, leggings,
                ArmorItem.Type.CHESTPLATE, chestplate,
                ArmorItem.Type.HELMET, helmet);
    }

    private static DeferredHolder<ArmorMaterial, ArmorMaterial> register(String name, Map<ArmorItem.Type, Integer> defense, int enchantmentValue,
                                                                         Holder<SoundEvent> equipSound, float toughness, float knockbackResistance,
                                                                         Supplier<Ingredient> repairIngredient) {
        return ARMOR_MATERIALS.register(name, () -> new ArmorMaterial(defense, enchantmentValue, equipSound, repairIngredient,
                List.of(new ArmorMaterial.Layer(RLoc.create(name))), toughness, knockbackResistance));
    }

    public static void register(IEventBus eventBus) {
        ARMOR_MATERIALS.register(eventBus);
    }
}
