package de.joh.dmnr.api.util;

import de.joh.dmnr.common.util.RLoc;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.TagKey;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Initialization of the tags. Used for the UpgradeSeals.
 * @author Joh0210
 */
public class ModTags {
    public static List<Item> getItemTagContents(ResourceLocation tagID) {
        try {
            return getTagContents(BuiltInRegistries.ITEM, tagID);
        } catch (Exception var2) {
            return new ArrayList<>();
        }
    }

    public static List<Block> getBlockTagContents(ResourceLocation tagID) {
        try {
            return getTagContents(BuiltInRegistries.BLOCK, tagID);
        } catch (Exception var2) {
            return new ArrayList<>();
        }
    }

    private static <T> List<T> getTagContents(Registry<T> registry, ResourceLocation tagID) {
        return registry.getTag(TagKey.create(registry.key(), tagID))
                .map(tag -> tag.stream().map(Holder::value).collect(Collectors.toList()))
                .orElseGet(ArrayList::new);
    }

    @Nullable
    public static Block getRandomBlock(ResourceLocation tag) {
    //public static Block getRandomBlocks(ResourceLocation tag, ResourceLocation additionalTag) {
        try {
            Random random = new Random();
            List<Block> list = getBlockTagContents(tag);
//            if(additionalTag != null){
//                list.addAll(getBlockTagContents(additionalTag));
//            }
            return list.get(random.nextInt(list.size()));
        } catch (Exception var3) {
            return null;
        }
    }

    @Nullable
    public static Item getRandomItem(ResourceLocation tag) {
        try {
            Random random = new Random();
            List<Item> list = getItemTagContents(tag);
            return list.get(random.nextInt(list.size()));
        } catch (Exception var3) {
            return null;
        }
    }

    public static boolean isBlockIn(Block block, ResourceLocation tag) {
        try {
            return getBlockTagContents(tag).contains(block);
        } catch (Exception var3) {
            return false;
        }
    }

    public static boolean isItemIn(Item item, ResourceLocation tag) {
        try {
            return getItemTagContents(tag).contains(item);
        } catch (Exception var3) {
            return false;
        }
    }

    public static class Blocks {
        public static ResourceLocation TALL_FLOWERS = ResourceLocation.withDefaultNamespace("tall_flowers");
        public static ResourceLocation MUTANDIS_PLANTS = RLoc.create("mutandis_plants");
        public static ResourceLocation MNA_FLOWERS = RLoc.create("mna_flowers");
        public static ResourceLocation ACCELERATE_TIME_BLACKLIST = RLoc.create("accelerate_time_blacklist");
        public static ResourceLocation TRANSPOSER_BLACKLIST = RLoc.create("transposer_blacklist");

        public Blocks() {
        }
    }

    public static class EntityTypes {
        public static ResourceLocation TRANSPOSER_BLACKLIST = RLoc.create("transposer_blacklist");
        public static ResourceLocation LOST_FRIEND_BLACKLIST = RLoc.create("lost_friend_blacklist");
        public static ResourceLocation SOUL_SPAWNER_BLACKLIST = RLoc.create("soul_spawner_blacklist");

        public EntityTypes() {
        }
    }

    public static class Items {
        public static ResourceLocation LOST_FRIEND_REVIVES_ALL = RLoc.create("lost_friend_revives_all");
        public static ResourceLocation SOUL_SPAWNER_WEAPONS = RLoc.create("soul_spawner_weapons");

//        public static ResourceLocation UPGRADE_SEAL_TIER = RLoc.create("upgrade_seal_tier");
//        public static ResourceLocation DRAGON_MAGIC_CONTAINER = RLoc.create("dragon_magic_container");
//        public static ResourceLocation MNA_ARTIFACT = RLoc.create("mna_artifact");

        public Items() {
        }
    }
}
