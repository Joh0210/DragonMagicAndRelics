package de.joh.dmnr.compat.ae2;

import appeng.api.AECapabilities;
import appeng.api.upgrades.Upgrades;
import appeng.blockentity.AEBaseBlockEntity;
import appeng.core.definitions.AEItems;
import appeng.menu.MenuOpener;
import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.compat.ae2.block.AltarInterfaceBlock;
import de.joh.dmnr.compat.ae2.blockentity.AltarInterfaceBlockEntity;
import de.joh.dmnr.compat.ae2.menu.AltarInterfaceMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Registrations of the Applied Energistics 2 integration. Only loaded if AE2 is installed.
 * @see AE2Compat
 * @author Joh0210
 */
public class AE2Init {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, DragonMagicAndRelics.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, DragonMagicAndRelics.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, DragonMagicAndRelics.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(BuiltInRegistries.MENU, DragonMagicAndRelics.MOD_ID);

    public static final DeferredHolder<Block, AltarInterfaceBlock> ALTAR_INTERFACE = BLOCKS.register("altar_me_interface", AltarInterfaceBlock::new);
    public static final DeferredHolder<Item, Item> ALTAR_INTERFACE_ITEM = ITEMS.register("altar_me_interface",
            () -> new BlockItem(ALTAR_INTERFACE.get(), new Item.Properties()));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AltarInterfaceBlockEntity>> ALTAR_INTERFACE_ENTITY = BLOCK_ENTITIES.register("altar_me_interface_entity",
            () -> BlockEntityType.Builder.of(AltarInterfaceBlockEntity::new, ALTAR_INTERFACE.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<AltarInterfaceMenu>> ALTAR_INTERFACE_MENU = MENUS.register("altar_me_interface",
            () -> IMenuTypeExtension.create(AltarInterfaceMenu::fromNetwork));

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        MENUS.register(modBus);
        modBus.addListener(AE2Init::onCommonSetup);
        modBus.addListener(AE2Init::onRegisterCapabilities);
    }

    /**
     * AE2 only registers the grid node capability, which connects neighbouring nodes, for its own block entities.
     */
    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, ALTAR_INTERFACE_ENTITY.get(), (be, ignored) -> be);
        // For every side and without a side too, because the altar asks for the inventories like that.
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ALTAR_INTERFACE_ENTITY.get(), (be, side) -> be.getAltarItemHandler());
    }

    /**
     * Connects the registered content to the framework of AE2, which has its own lookups for block entities,
     * upgrades and menus.
     */
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ALTAR_INTERFACE.get().setBlockEntity(AltarInterfaceBlockEntity.class, ALTAR_INTERFACE_ENTITY.get(), null, null);
            AEBaseBlockEntity.registerBlockEntityItem(ALTAR_INTERFACE_ENTITY.get(), ALTAR_INTERFACE_ITEM.get());

            // One of each card, see AltarInterfaceLogic.UPGRADE_SLOTS
            Upgrades.add(AEItems.CRAFTING_CARD, ALTAR_INTERFACE_ITEM.get(), 1);
            Upgrades.add(AEItems.REDSTONE_CARD, ALTAR_INTERFACE_ITEM.get(), 1);

            MenuOpener.addOpener(ALTAR_INTERFACE_MENU.get(), AltarInterfaceMenu::open);
        });
    }
}
