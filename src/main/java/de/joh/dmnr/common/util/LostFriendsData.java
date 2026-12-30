package de.joh.dmnr.common.util;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.ritual.LostFriendRitual;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * The deceased tamed animals of every player, for the Ritual of the Lost Friend. Saved with the world (in the overworld,
 * for all dimensions) and not with the player, because an animal can also die while its owner is offline.
 * @see LostFriendRitual
 * @author Joh0210
 */
public class LostFriendsData extends SavedData {
    /**
     * Friends remembered per player, so the save file can't grow without limit. The oldest one is forgotten first.
     */
    public static final int MAX_FRIENDS = 100;

    private static final String NAME = DragonMagicAndRelics.MOD_ID + "_lost_friends";

    private static final Factory<LostFriendsData> FACTORY = new Factory<>(LostFriendsData::new, LostFriendsData::load);

    private static final List<String> FORGOTTEN_KEYS = List.of("Health", "AbsorptionAmount", "DeathTime", "HurtTime",
            "HurtByTimestamp", "active_effects", "Motion", "FallDistance", "Fire", "HasVisualFire", "Air", "TicksFrozen",
            "PortalCooldown", "SleepingX", "SleepingY", "SleepingZ", "AngerTime", "AngryAt", "leash", "Passengers", "ChestedHorse");

    private final Map<UUID, List<CompoundTag>> friends = new HashMap<>();

    public static LostFriendsData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, NAME);
    }


    public void remember(UUID owner, LivingEntity friend) {
        CompoundTag data = new CompoundTag();
        if (!friend.saveAsPassenger(data)) {
            return;
        }
        FORGOTTEN_KEYS.forEach(data::remove);
        removeItems(data);

        List<CompoundTag> ownedFriends = friends.computeIfAbsent(owner, uuid -> new ArrayList<>());
        ownedFriends.removeIf(other -> other.getUUID(Entity.UUID_TAG).equals(friend.getUUID()));
        ownedFriends.add(data);
        while (ownedFriends.size() > MAX_FRIENDS) {
            ownedFriends.removeFirst();
        }
        setDirty();
    }

    public boolean hasFriends(UUID owner) {
        return friends.getOrDefault(owner, List.of()).stream().anyMatch(data -> EntityType.by(data).isPresent());
    }

    public int revive(UUID owner, ServerLevel level, int limit, Predicate<Entity> spawner) {
        List<CompoundTag> ownedFriends = friends.getOrDefault(owner, List.of());
        int revived = 0;
        for (int i = ownedFriends.size() - 1; i >= 0 && revived < limit; i--) {
            Entity friend = createFriend(ownedFriends.get(i), level);
            if (friend != null && spawner.test(friend)) {
                ownedFriends.remove(i);
                revived++;
            }
        }

        if (revived > 0) {
            if (ownedFriends.isEmpty()) {
                friends.remove(owner);
            }
            setDirty();
        }
        return revived;
    }

    @Nullable
    private static Entity createFriend(CompoundTag data, ServerLevel level) {
        Entity friend = EntityType.loadEntityRecursive(data.copy(), level, entity -> entity);
        if (friend == null) {
            return null;
        }

        if (friend instanceof LivingEntity living) {
            living.setHealth(living.getMaxHealth());
        }
        for (ServerLevel other : level.getServer().getAllLevels()) {
            if (other.getEntity(friend.getUUID()) != null) {
                friend.setUUID(UUID.randomUUID());
                break;
            }
        }
        return friend;
    }

    private static void removeItems(@Nullable Tag tag) {
        if (tag instanceof CompoundTag compound) {
            for (String key : List.copyOf(compound.getAllKeys())) {
                if (isItemStack(compound.get(key))) {
                    compound.remove(key);
                } else {
                    removeItems(compound.get(key));
                }
            }
        } else if (tag instanceof ListTag list) {
            list.removeIf(LostFriendsData::isItemStack);
            list.forEach(LostFriendsData::removeItems);
        }
    }

    private static boolean isItemStack(@Nullable Tag tag) {
        if (!(tag instanceof CompoundTag compound) || !compound.contains("id", Tag.TAG_STRING) || !compound.contains("count", Tag.TAG_ANY_NUMERIC)) {
            return false;
        }
        ResourceLocation id = ResourceLocation.tryParse(compound.getString("id"));
        return id != null && BuiltInRegistries.ITEM.containsKey(id);
    }

    public static LostFriendsData load(CompoundTag nbt, HolderLookup.Provider registries) {
        LostFriendsData data = new LostFriendsData();
        for (Tag tag : nbt.getList("players", Tag.TAG_COMPOUND)) {
            CompoundTag player = (CompoundTag) tag;
            List<CompoundTag> ownedFriends = new ArrayList<>();
            player.getList("friends", Tag.TAG_COMPOUND).forEach(friend -> ownedFriends.add((CompoundTag) friend));
            data.friends.put(player.getUUID("owner"), ownedFriends);
        }
        return data;
    }

    @Override
    public @NotNull CompoundTag save(@NotNull CompoundTag nbt, @NotNull HolderLookup.Provider registries) {
        ListTag players = new ListTag();
        friends.forEach((owner, ownedFriends) -> {
            CompoundTag player = new CompoundTag();
            player.putUUID("owner", owner);
            ListTag list = new ListTag();
            list.addAll(ownedFriends);
            player.put("friends", list);
            players.add(player);
        });
        nbt.put("players", players);
        return nbt;
    }
}
