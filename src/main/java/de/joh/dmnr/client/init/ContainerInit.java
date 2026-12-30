package de.joh.dmnr.client.init;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.client.gui.*;
import de.joh.dmnr.common.init.BlockInit;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Inits of the container of container-items/blocks
 * @author Joh0210
 */
public class ContainerInit {
    public static final DeferredRegister<MenuType<?>> CONTAINERS;
    static final String BRACELET_OF_FRIENDSHIP_ID = "bracelet_of_friendship";
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerBraceletOfFriendship>> BRACELET_OF_FRIENDSHIP;
    static final String POTION_OF_INFINITY_ID = "potion_of_infinity";
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerPotionOfInfinity>> POTION_OF_INFINITY;

    static final String RING_OF_POWER_ID = "ring_of_power";
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerRingOfPower>> RING_OF_POWER;
    static final String RING_OF_RULING_ID = "ring_of_ruling";
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerRingOfRuling>> RING_OF_RULING;



    static final String RING_OF_SPELL_STORING_ID = "ring_of_spell_storing";
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerRingOfNormalSpellStoring>> RING_OF_SPELL_STORING;

    static final String RING_OF_SPELL_STORING_COOLDOWN_ID = "ring_of_spell_storing_cooldown";
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerRingOfCooldownSpellStoring>> RING_OF_SPELL_STORING_COOLDOWN;

    static final String DRAGON_MAGE_ARMOR_DYE_ID = "dragon_mage_armor_dye";
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerDragonMageArmorDye>> DRAGON_MAGE_ARMOR_DYE;

    public static final DeferredHolder<MenuType<?>, MenuType<ContainerTransposer>> TRANSPOSER;
    public static final DeferredHolder<MenuType<?>, MenuType<ContainerSoulSpawner>> SOUL_SPAWNER;

    public ContainerInit() {
    }

    static <T extends Block> String of(DeferredHolder<Block, T> block) {
        return block.getId().getPath();
    }

    static {
        CONTAINERS = DeferredRegister.create(BuiltInRegistries.MENU, DragonMagicAndRelics.MOD_ID);
        BRACELET_OF_FRIENDSHIP = CONTAINERS.register(BRACELET_OF_FRIENDSHIP_ID,
                () -> IMenuTypeExtension.create(ContainerBraceletOfFriendship::new));
        POTION_OF_INFINITY = CONTAINERS.register(POTION_OF_INFINITY_ID,
                () -> IMenuTypeExtension.create(ContainerPotionOfInfinity::new));

        RING_OF_POWER = CONTAINERS.register(RING_OF_POWER_ID,
                () -> IMenuTypeExtension.create(ContainerRingOfPower::new));
        RING_OF_RULING = CONTAINERS.register(RING_OF_RULING_ID,
                () -> IMenuTypeExtension.create(ContainerRingOfRuling::new));

        RING_OF_SPELL_STORING = CONTAINERS.register(RING_OF_SPELL_STORING_ID,
                () -> IMenuTypeExtension.create(ContainerRingOfNormalSpellStoring::new));

        RING_OF_SPELL_STORING_COOLDOWN = CONTAINERS.register(RING_OF_SPELL_STORING_COOLDOWN_ID,
                () -> IMenuTypeExtension.create(ContainerRingOfCooldownSpellStoring::new));

        DRAGON_MAGE_ARMOR_DYE = CONTAINERS.register(DRAGON_MAGE_ARMOR_DYE_ID,
                () -> IMenuTypeExtension.create(ContainerDragonMageArmorDye::new));

        TRANSPOSER = CONTAINERS.register(of(BlockInit.TRANSPOSER),
                () -> IMenuTypeExtension.create(ContainerTransposer::new));
        SOUL_SPAWNER = CONTAINERS.register(of(BlockInit.SOUL_SPAWNER),
                () -> IMenuTypeExtension.create(ContainerSoulSpawner::new));
    }

    public static void register(IEventBus eventBus){
        CONTAINERS.register(eventBus);
    }
}
