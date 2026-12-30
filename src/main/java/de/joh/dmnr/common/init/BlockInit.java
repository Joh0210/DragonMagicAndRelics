package de.joh.dmnr.common.init;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.block.RiftEmitterBlock;
import de.joh.dmnr.common.block.SoulSpawnerBlock;
import de.joh.dmnr.common.block.TransposerBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.Supplier;

/**
 * Inits of all mod Blocks.
 * Registration through DragonMagicAndRelics
 * @see DragonMagicAndRelics
 * @author Joh0210
 */
public class BlockInit {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, DragonMagicAndRelics.MOD_ID);

    public static final DeferredHolder<Block, Block> RIFT_EMITTER = registerBlockWithoutBlockItem("rift_emitter",
            () -> new RiftEmitterBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(12.5F, 600.0F).requiresCorrectToolForDrops().noOcclusion()));
    public static final DeferredHolder<Block, Block> TRANSPOSER = registerBlockWithoutBlockItem("transposer",
            () -> new TransposerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(12.5F, 600.0F).requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(TransposerBlock.LINKED) ? 7 : 0)));
    public static final DeferredHolder<Block, Block> SOUL_SPAWNER = registerBlockWithoutBlockItem("soul_spawner",
            () -> new SoulSpawnerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SPAWNER)
                    .lightLevel(state -> state.getValue(SoulSpawnerBlock.ACTIVE) ? 5 : 0)));


    /**
     * Registration of blocks without automatic generation of drop items
     * <br>e.g. with GeckoLib Blocks
     */
    private static <T extends Block> DeferredHolder<Block, T> registerBlockWithoutBlockItem(String name, Supplier<T> block) {
        return BLOCKS.register(name, block);
    }

    /**
     * In addition to the block, the items are also automatically registered.
     */
    private static <T extends Block> DeferredHolder<Block, T> registerBlock(String name, Supplier<T> block, CreativeModeTab tab) {
        DeferredHolder<Block, T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn, tab);
        return toReturn;
    }

    private static <T extends Block> DeferredHolder<Item, BlockItem> registerBlockItem(String name, DeferredHolder<Block, T> block, CreativeModeTab tab) {
        return ItemInit.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
