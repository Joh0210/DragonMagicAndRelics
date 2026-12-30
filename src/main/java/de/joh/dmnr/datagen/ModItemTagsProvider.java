package de.joh.dmnr.datagen;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.block.entity.SoulSpawnerBlockEntity;
import de.joh.dmnr.common.init.ItemInit;
import de.joh.dmnr.common.ritual.LostFriendRitual;
import de.joh.tnl.api.datagen.MnaItemTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @author Joh0210
 */
public class ModItemTagsProvider extends MnaItemTagsProvider {
    // Armor that accepts the seals of M&A, one tag per slot
    private static final TagKey<Item> SEALABLE_HEAD = sealableTag("head");
    private static final TagKey<Item> SEALABLE_CHEST = sealableTag("chest");
    private static final TagKey<Item> SEALABLE_LEGS = sealableTag("legs");
    private static final TagKey<Item> SEALABLE_FEET = sealableTag("feet");

    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                               CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, DragonMagicAndRelics.MOD_ID, existingFileHelper);
    }

    public static TagKey<Item> selfDropTag(DeferredHolder<Block, ? extends Block> block) {
        return ItemTags.create(block.getId());
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        List<Item> modItems = DataGenerators.itemEntries().map(DeferredHolder::get).toList();
        addCurioSlotTags(ItemInit.getCurioSlots(), modItems);
        addRelicTag(modItems);
        addSealableTags();
        tag(LostFriendRitual.REVIVES_ALL).add(Items.NETHERITE_INGOT);
        // the melee weapons of M&A that are no swords for Minecraft
        tag(SoulSpawnerBlockEntity.WEAPONS).addTag(ItemTags.SWORDS)
                .add(com.mna.items.ItemInit.ASTRO_BLADE.get(), com.mna.items.ItemInit.RUNIC_MALUS.get(), com.mna.items.ItemInit.BONE_SCYTHE.get());

        for (DeferredHolder<Block, ? extends Block> block : DataGenerators.placeableIntegrationBlocks()) {
            tag(selfDropTag(block)).addOptional(block.getId());
        }
    }

    private void addSealableTags() {
        tag(SEALABLE_HEAD).add(ItemInit.DRAGON_MAGE_HELMET.get(), ItemInit.RUNE_HELMET.get());
        tag(SEALABLE_CHEST).add(ItemInit.DRAGON_MAGE_CHESTPLATE.get(), ItemInit.RUNE_CHESTPLATE.get());
        tag(SEALABLE_LEGS).add(ItemInit.DRAGON_MAGE_LEGGING.get(), ItemInit.RUNE_LEGGING.get());
        tag(SEALABLE_FEET).add(ItemInit.DRAGON_MAGE_BOOTS.get(), ItemInit.RUNE_BOOTS.get());
    }

    private static TagKey<Item> sealableTag(String slot) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("mna", "sealable/" + slot));
    }
}
