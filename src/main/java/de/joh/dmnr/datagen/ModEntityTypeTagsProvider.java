package de.joh.dmnr.datagen;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.block.entity.SoulSpawnerBlockEntity;
import de.joh.dmnr.common.ritual.LostFriendRitual;
import de.joh.dmnr.common.util.TranspositionHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * Does not call super.addTags, which would generate the vanilla entity type tags.
 * @author Joh0210
 */
public class ModEntityTypeTagsProvider extends EntityTypeTagsProvider {
    public ModEntityTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, DragonMagicAndRelics.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        // entities the Transposer never moves
        tag(TranspositionHelper.ENTITY_BLACKLIST).addTag(Tags.EntityTypes.BOSSES);

        // monsters a Soul Spawner never holds
        tag(SoulSpawnerBlockEntity.BLACKLIST).addTag(Tags.EntityTypes.BOSSES);

        // ownable animals that are summoned by other mods; summons of M&A are recognized in the code
        addOptional(LostFriendRitual.BLACKLIST, "ars_nouveau", "summon_wolf", "summon_horse");
        addOptional(LostFriendRitual.BLACKLIST, "ars_elemental", "summon_direwolf", "summon_skelehorse", "summon_camel", "summon_strider", "summon_bee");
        addOptional(LostFriendRitual.BLACKLIST, "irons_spellbooks", "spectral_steed", "summoned_polar_bear");
        // the spirits are tamable animals in the code, bound to their summoner
        addOptional(LostFriendRitual.BLACKLIST, "occultism", "foliot", "djinni", "afrit", "marid");
    }

    private void addOptional(TagKey<EntityType<?>> tag, String modId, String... entities) {
        for (String entity : entities) {
            tag(tag).addOptional(ResourceLocation.fromNamespaceAndPath(modId, entity));
        }
    }
}
