package de.joh.dmnr.datagen;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.init.BlockInit;
import de.joh.dmnr.common.init.ItemInit;
import de.joh.dmnr.compat.ModCompat;
import de.joh.dmnr.compat.ae2.AE2Init;
import de.joh.dmnr.compat.create.CreateInit;
import de.joh.tnl.api.datagen.DataGenValidation;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

/**
 * @author Joh0210
 */
@EventBusSubscriber(modid = DragonMagicAndRelics.MOD_ID)
public class DataGenerators {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        exitWithCurrentThread();

        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        // The providers run in this order, and the ExistingFileHelper only knows the files of the earlier ones.
        // The checks run first, before any file is generated.
        generator.addProvider(true, new ValidationProvider());
        generator.addProvider(event.includeClient(), new ModBlockStateProvider(output, existingFileHelper));
        generator.addProvider(event.includeClient(), new ModItemModelProvider(output, existingFileHelper));

        ModBlockTagsProvider blockTags = generator.addProvider(event.includeServer(), new ModBlockTagsProvider(output, lookupProvider, existingFileHelper));
        generator.addProvider(event.includeServer(), new ModItemTagsProvider(output, lookupProvider, blockTags.contentsGetter(), existingFileHelper));
        generator.addProvider(event.includeServer(), new ModDamageTypeTagsProvider(output, lookupProvider, existingFileHelper));
        generator.addProvider(event.includeServer(), new ModEntityTypeTagsProvider(output, lookupProvider, existingFileHelper));
        generator.addProvider(event.includeServer(), new LootTableProvider(output, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(ModBlockLootProvider::new, LootContextParamSets.BLOCK)), lookupProvider));
        generator.addProvider(event.includeServer(), new ModRecipeProvider(output, lookupProvider, existingFileHelper));
    }

    /**
     * Ends the JVM as soon as the data generation, which runs on the current (main) thread, is done. M&A never shuts
     * down the thread pool it loads its auras with, and that idle thread would keep the finished run alive forever.
     * A failed data generation still ends with a non-zero exit code. Can be removed once M&A shuts down its pool.
     */
    private static void exitWithCurrentThread() {
        Thread mainThread = Thread.currentThread();
        AtomicBoolean failed = new AtomicBoolean();
        mainThread.setUncaughtExceptionHandler((thread, exception) -> {
            failed.set(true);
            // The default handling, prints the stack trace
            thread.getThreadGroup().uncaughtException(thread, exception);
        });

        Thread exitThread = new Thread(() -> {
            try {
                mainThread.join();
            } catch (InterruptedException e) {
                return;
            }
            System.exit(failed.get() ? 1 : 0);
        }, DragonMagicAndRelics.MOD_ID + "-datagen-exit");
        exitThread.setDaemon(true);
        exitThread.start();
    }

    static List<DeferredRegister<Item>> itemRegisters() {
        return List.of(ItemInit.ITEMS, AE2Init.ITEMS, CreateInit.ITEMS);
    }

    static List<DeferredRegister<Block>> blockRegisters() {
        return List.of(BlockInit.BLOCKS, AE2Init.BLOCKS, CreateInit.BLOCKS);
    }

    static Stream<DeferredHolder<Item, Item>> itemEntries() {
        return itemRegisters().stream().flatMap(DataGenerators::entries);
    }

    static Stream<DeferredHolder<Block, Block>> blockEntries() {
        return blockRegisters().stream().flatMap(DataGenerators::entries);
    }

    // The holder is only read, so the exact type of the entry does not matter
    @SuppressWarnings("unchecked")
    private static <T> Stream<DeferredHolder<T, T>> entries(DeferredRegister<T> register) {
        return register.getEntries().stream().map(entry -> (DeferredHolder<T, T>) entry);
    }

    /**
     * They only exist with their optional mod, so the generated data must reference them optionally.
     */
    static List<DeferredHolder<Block, ? extends Block>> placeableIntegrationBlocks() {
        return List.of(AE2Init.ALTAR_INTERFACE, CreateInit.ARCANE_ENGINE, CreateInit.BRIMSTONE_ENGINE);
    }

    /**
     * NeoForge fires the GatherDataEvent for every loaded mod, also when another mod's data is generated (e.g. an addon
     * with DM&R in its development runs), and the event does not tell whose data is generated. Only the providers of
     * the generated mods run, so the checks are a provider instead of being part of the event handler.
     */
    private static class ValidationProvider implements DataProvider {
        @Override
        public @NotNull CompletableFuture<?> run(@NotNull CachedOutput cache) {
            for (ModCompat compat : ModCompat.values()) {
                if (!compat.isLoaded()) {
                    throw new IllegalStateException(DragonMagicAndRelics.MOD_ID + ": data generation needs all optional mods with code integration, missing: " + compat.name());
                }
            }
            DataGenValidation.validateRegisters(DragonMagicAndRelics.MOD_ID, "DataGenerators.itemRegisters()",
                    BuiltInRegistries.ITEM.keySet(), itemEntries());
            DataGenValidation.validateRegisters(DragonMagicAndRelics.MOD_ID, "DataGenerators.blockRegisters()",
                    BuiltInRegistries.BLOCK.keySet(), blockEntries());
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public @NotNull String getName() {
            return "Validation: " + DragonMagicAndRelics.MOD_ID;
        }
    }
}
