package de.joh.dmnr.datagen;

import de.joh.dmnr.common.init.BlockInit;
import de.joh.dmnr.common.init.DataComponentInit;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.TagEntry;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

/**
 * The generated loot tables have no conditions, so the blocks of the integrations drop themselves through
 * their {@link ModItemTagsProvider#selfDropTag self drop tag} instead of their item, which may not exist.
 * @author Joh0210
 */
public class ModBlockLootProvider extends BlockLootSubProvider {
    public ModBlockLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(BlockInit.RIFT_EMITTER.get());
        dropSelf(BlockInit.TRANSPOSER.get());
        add(BlockInit.SOUL_SPAWNER.get(), createSilkTouchOnlyTable(BlockInit.SOUL_SPAWNER.get())
                .apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                        .include(DataComponentInit.SOUL_SPAWNER_MOB.get())));

        for (DeferredHolder<Block, ? extends Block> block : DataGenerators.placeableIntegrationBlocks()) {
            add(block.get(), LootTable.lootTable().withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1.0F))
                    .add(TagEntry.tagContents(ModItemTagsProvider.selfDropTag(block)))
                    .when(ExplosionCondition.survivesExplosion())));
        }
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {
        return DataGenerators.blockEntries().map(DeferredHolder::get).toList();
    }
}
