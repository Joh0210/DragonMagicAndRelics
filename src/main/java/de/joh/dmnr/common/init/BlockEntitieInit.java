package de.joh.dmnr.common.init;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.block.entity.RiftEmitterBlockEntity;
import de.joh.dmnr.common.block.entity.SoulSpawnerBlockEntity;
import de.joh.dmnr.common.block.entity.TransposerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Inits of all mod Blocks-Entities.
 * Registration through DragonMagicAndRelics
 * @see DragonMagicAndRelics
 * @author Joh0210
 */
public class BlockEntitieInit {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, DragonMagicAndRelics.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RiftEmitterBlockEntity>> RIFT_EMITTER_ENTITY =
            BLOCK_ENTITIES.register("rift_emitter_entity", () ->
                    BlockEntityType.Builder.of(RiftEmitterBlockEntity::new,
                            BlockInit.RIFT_EMITTER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TransposerBlockEntity>> TRANSPOSER_ENTITY =
            BLOCK_ENTITIES.register("transposer_entity", () ->
                    BlockEntityType.Builder.of(TransposerBlockEntity::new,
                            BlockInit.TRANSPOSER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoulSpawnerBlockEntity>> SOUL_SPAWNER_ENTITY =
            BLOCK_ENTITIES.register("soul_spawner_entity", () ->
                    BlockEntityType.Builder.of(SoulSpawnerBlockEntity::new,
                            BlockInit.SOUL_SPAWNER.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
        eventBus.addListener(BlockEntitieInit::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SOUL_SPAWNER_ENTITY.get(), (spawner, side) -> spawner.getAutomationHandler(side));
    }
}
