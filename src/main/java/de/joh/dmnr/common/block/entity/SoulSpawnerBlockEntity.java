package de.joh.dmnr.common.block.entity;

import com.mna.api.items.IPhylacteryItem;
import com.mna.items.ItemInit;
import com.mojang.authlib.GameProfile;
import de.joh.dmnr.api.util.ModTags;
import de.joh.dmnr.client.gui.ContainerSoulSpawner;
import de.joh.dmnr.common.block.SoulSpawnerBlock;
import de.joh.dmnr.common.init.BlockEntitieInit;
import de.joh.dmnr.common.init.DataComponentInit;
import de.joh.dmnr.common.util.CommonConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

public class SoulSpawnerBlockEntity extends BlockEntity implements MenuProvider {
    public static final TagKey<Item> WEAPONS = ItemTags.create(ModTags.Items.SOUL_SPAWNER_WEAPONS);
    public static final TagKey<EntityType<?>> BLACKLIST = TagKey.create(Registries.ENTITY_TYPE, ModTags.EntityTypes.SOUL_SPAWNER_BLACKLIST);

    public static final int SLOT_WEAPON = 0;
    public static final int SLOT_PHYLACTERY = 1;
    public static final int EQUIPMENT_SLOTS = 2;
    public static final int STORAGE_SLOTS = 18;

    public static final int DATA_STATUS = 0;
    public static final int DATA_INTERVAL = 1;
    public static final int DATA_PROGRESS = 2;
    public static final int DATA_MOB = 3;
    public static final int DATA_WEAR = 4;
    public static final int DATA_TIME_REDUCTION = 5;
    public static final int DATA_LOOTING_BONUS = 6;
    public static final int DATA_COUNT = 7;

    public static final int MAX_PROGRESS = 1000;

    private static final String TAG_MOB = "mob";
    private static final String TAG_ACTIVE_MOB = "active_mob";
    private static final String TAG_EQUIPMENT = "equipment";
    private static final String TAG_STORAGE = "storage";
    private static final String TAG_PENDING = "pending";
    private static final String TAG_PROGRESS = "progress";

    private static final GameProfile KILLER = new GameProfile(UUID.fromString("6f0c5a0e-6b52-4a55-9d0f-3f1f5a8c7e21"), "[Soul Spawner]");

    private final ItemStackHandler equipment = createEquipment(this::onContentChanged);
    private final ItemStackHandler storage = createStorage(this::onContentChanged);
    private final IItemHandler sideAccess = new AutomationHandler(EQUIPMENT_SLOTS);
    private final IItemHandler bottomAccess = new AutomationHandler(0);

    private final List<ItemStack> pending = new ArrayList<>();

    private @Nullable CompoundTag spawnerMob;
    private @Nullable CompoundTag activeMob;
    private @Nullable Mob mob;

    private boolean outdated = true;
    private int interval;
    private int wear;
    private int timeReduction;
    private int lootingBonus;
    private int progress;

    private double spin;
    private double previousSpin;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_STATUS -> getStatus().ordinal();
                case DATA_INTERVAL -> Math.min(interval / 2, Short.MAX_VALUE);
                case DATA_PROGRESS -> interval <= 0 ? 0 : (int) Math.min((long) progress * MAX_PROGRESS / interval, MAX_PROGRESS);
                case DATA_MOB -> mob == null ? -1 : BuiltInRegistries.ENTITY_TYPE.getId(mob.getType());
                case DATA_WEAR -> Math.min(wear, Short.MAX_VALUE);
                case DATA_TIME_REDUCTION -> timeReduction;
                case DATA_LOOTING_BONUS -> lootingBonus;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public SoulSpawnerBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(BlockEntitieInit.SOUL_SPAWNER_ENTITY.get(), pPos, pBlockState);
    }

    public static @NotNull ItemStackHandler createEquipment(@NotNull Runnable onChanged) {
        return new ItemStackHandler(EQUIPMENT_SLOTS) {
            @Override
            public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                return switch (slot) {
                    case SLOT_WEAPON -> stack.is(WEAPONS);
                    case SLOT_PHYLACTERY -> getPhylacteryMob(stack) != null;
                    default -> false;
                };
            }

            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            protected void onContentsChanged(int slot) {
                onChanged.run();
            }
        };
    }

    public static @NotNull ItemStackHandler createStorage(@NotNull Runnable onChanged) {
        return new ItemStackHandler(STORAGE_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                onChanged.run();
            }
        };
    }

    private void onContentChanged() {
        outdated = true;
        setChanged();
    }

    private static @Nullable EntityType<?> getPhylacteryMob(@NotNull ItemStack stack) {
        if (!(stack.getItem() instanceof IPhylacteryItem phylactery) || !phylactery.isFull(stack)) {
            return null;
        }
        EntityType<?> type = phylactery.getContainedEntity(stack);
        return type == null || type.is(BLACKLIST) ? null : type;
    }

    public static int calculateInterval(double health, double damage, int reduction) {
        double seconds = CommonConfig.SOUL_SPAWNER_BASE_INTERVAL.get() * health / 20.0 / Math.sqrt(Math.max(damage, 1.0)) * (1.0 - reduction / 100.0);
        return Mth.ceil(Math.max(seconds, CommonConfig.SOUL_SPAWNER_MIN_INTERVAL.get()) * 20.0);
    }

    public void setSpawnerMob(@Nullable CompoundTag entityData) {
        spawnerMob = entityData == null ? null : entityData.copy();
        onContentChanged();
    }

    public @NotNull ItemStackHandler getEquipment() {
        return equipment;
    }

    public @NotNull ItemStackHandler getStorage() {
        return storage;
    }

    public @NotNull IItemHandler getAutomationHandler(@Nullable Direction side) {
        if (side == Direction.UP) {
            return equipment;
        }
        return side == Direction.DOWN ? bottomAccess : sideAccess;
    }

    public int getInterval() {
        update();
        return interval;
    }

    public @Nullable Mob getMob() {
        update();
        return mob;
    }

    public @NotNull SoulSpawnerStatus getStatus() {
        update();
        if (mob == null) {
            return SoulSpawnerStatus.NO_MOB;
        }
        if (!pending.isEmpty()) {
            return SoulSpawnerStatus.STORAGE_FULL;
        }
        if (equipment.getStackInSlot(SLOT_WEAPON).isEmpty()) {
            return SoulSpawnerStatus.NO_WEAPON;
        }
        return getBlockState().getValue(SoulSpawnerBlock.POWERED) ? SoulSpawnerStatus.POWERED : SoulSpawnerStatus.WORKING;
    }

    public void serverTick(@NotNull ServerLevel level) {
        boolean working = getStatus() == SoulSpawnerStatus.WORKING;
        if (working != getBlockState().getValue(SoulSpawnerBlock.ACTIVE)) {
            level.setBlock(worldPosition, getBlockState().setValue(SoulSpawnerBlock.ACTIVE, working), Block.UPDATE_CLIENTS);
        }
        if (working && ++progress >= interval) {
            progress = 0;
            kill(level);
        }
    }

    public void clientTick(@NotNull Level level) {
        previousSpin = spin;
        if (!getBlockState().getValue(SoulSpawnerBlock.ACTIVE)) {
            return;
        }
        spin = (spin + 4.0) % 360.0;
        previousSpin = spin - 4.0;

        RandomSource random = level.getRandom();
        double x = worldPosition.getX() + 0.2 + 0.6 * random.nextDouble();
        double y = worldPosition.getY() + 0.2 + 0.6 * random.nextDouble();
        double z = worldPosition.getZ() + 0.2 + 0.6 * random.nextDouble();
        level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.0, 0.0);
        level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 0.0, 0.0, 0.0);
    }

    public double getSpin() {
        return spin;
    }

    public double getPreviousSpin() {
        return previousSpin;
    }

    public @Nullable Entity getDisplayEntity() {
        if (mob == null && activeMob != null && level != null) {
            mob = createMob(level, activeMob);
            if (mob == null) {
                activeMob = null;
            }
        }
        return mob;
    }

    private void update() {
        if (!outdated || !(level instanceof ServerLevel serverLevel)) {
            return;
        }

        storePending();

        CompoundTag current = getCurrentMobData();
        if (!Objects.equals(current, activeMob)) {
            activeMob = current;
            mob = null;
            progress = 0;
            serverLevel.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
        if (mob == null && activeMob != null) {
            mob = createMob(serverLevel, activeMob);
        }

        ItemStack weapon = equipment.getStackInSlot(SLOT_WEAPON);
        timeReduction = weapon.is(ItemInit.RUNIC_MALUS.get()) ? CommonConfig.SOUL_SPAWNER_MALUS_TIME_REDUCTION.get() : 0;
        lootingBonus = weapon.is(ItemInit.ASTRO_BLADE.get()) ? CommonConfig.SOUL_SPAWNER_ASTRO_BLADE_LOOTING.get() : 0;
        if (mob == null || weapon.isEmpty()) {
            interval = 0;
            wear = 0;
        } else {
            double damage = getDamage(serverLevel, weapon, mob);
            interval = calculateInterval(mob.getMaxHealth(), damage, timeReduction);
            wear = weapon.isDamageableItem() ? Mth.ceil(mob.getMaxHealth() / damage) : 0;
        }
        outdated = false;
    }

    private @Nullable CompoundTag getCurrentMobData() {
        EntityType<?> type = getPhylacteryMob(equipment.getStackInSlot(SLOT_PHYLACTERY));
        if (type == null) {
            return spawnerMob;
        }
        CompoundTag entityData = new CompoundTag();
        entityData.putString(Entity.ID_TAG, EntityType.getKey(type).toString());
        return entityData;
    }

    public static @Nullable Mob createMob(@NotNull Level level, @NotNull CompoundTag entityData) {
        if (EntityType.by(entityData).filter(type -> !type.is(BLACKLIST)).isEmpty()
                || !(EntityType.loadEntityRecursive(entityData.copy(), level, Function.identity()) instanceof Mob mob)) {
            return null;
        }
        // The smallest Magma Cubes, the default, are the only ones without loot
        if (mob instanceof MagmaCube magmaCube && !entityData.contains("Size")) {
            magmaCube.setSize(2, true);
        }
        return mob;
    }

    private double getDamage(@NotNull ServerLevel level, @NotNull ItemStack weapon, @NotNull Mob target) {
        AttributeInstance attribute = new AttributeInstance(Attributes.ATTACK_DAMAGE, ignored -> {});
        attribute.setBaseValue(Player.createAttributes().build().getBaseValue(Attributes.ATTACK_DAMAGE));
        weapon.forEachModifier(EquipmentSlot.MAINHAND, (type, modifier) -> {
            if (type.is(Attributes.ATTACK_DAMAGE)) {
                attribute.addOrUpdateTransientModifier(modifier);
            }
        });
        float damage = (float) attribute.getValue();
        return Math.max(1.0, withKiller(level, weapon, (killer, source) -> EnchantmentHelper.modifyDamage(level, weapon, target, source, damage)));
    }

    public void kill(@NotNull ServerLevel level) {
        update();
        ItemStack weapon = equipment.getStackInSlot(SLOT_WEAPON);
        if (mob == null || weapon.isEmpty()) {
            return;
        }

        pending.addAll(generateLoot(level, weapon, mob));
        if (wear > 0) {
            weapon.hurtAndBreak(wear, level, (LivingEntity) null, item ->
                    level.playSound(null, worldPosition, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.8F, 1.0F));
        }
        onContentChanged();
        update();
    }

    private List<ItemStack> generateLoot(@NotNull ServerLevel level, @NotNull ItemStack weapon, @NotNull Mob victim) {
        Vec3 position = Vec3.atBottomCenterOf(worldPosition);
        victim.setPos(position);
        LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(victim.getLootTable());
        ItemStack lootingWeapon = weapon.copy();
        if (lootingBonus > 0) {
            Holder<Enchantment> looting = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.LOOTING);
            lootingWeapon.enchant(looting, EnchantmentHelper.getTagEnchantmentLevel(looting, weapon) + lootingBonus);
        }
        return withKiller(level, lootingWeapon, (killer, source) -> lootTable.getRandomItems(new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, victim)
                .withParameter(LootContextParams.ORIGIN, position)
                .withParameter(LootContextParams.DAMAGE_SOURCE, source)
                .withParameter(LootContextParams.ATTACKING_ENTITY, killer)
                .withParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, killer)
                .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, killer)
                .create(LootContextParamSets.ENTITY)));
    }

    private <T> T withKiller(@NotNull ServerLevel level, @NotNull ItemStack weapon, @NotNull KillerAction<T> action) {
        FakePlayer killer = FakePlayerFactory.get(level, KILLER);
        killer.setPos(Vec3.atBottomCenterOf(worldPosition));
        Inventory inventory = killer.getInventory();
        inventory.setItem(inventory.selected, weapon.copy());
        try {
            return action.apply(killer, level.damageSources().playerAttack(killer));
        } finally {
            inventory.setItem(inventory.selected, ItemStack.EMPTY);
        }
    }

    private void storePending() {
        if (pending.isEmpty()) {
            return;
        }
        List<ItemStack> remaining = new ArrayList<>();
        for (ItemStack stack : pending) {
            ItemStack rest = ItemHandlerHelper.insertItemStacked(storage, stack, false);
            if (!rest.isEmpty()) {
                remaining.add(rest);
            }
        }
        pending.clear();
        pending.addAll(remaining);
    }

    public void dropContents() {
        if (level == null) {
            return;
        }
        List<ItemStack> contents = new ArrayList<>(pending);
        for (ItemStackHandler inventory : List.of(equipment, storage)) {
            for (int i = 0; i < inventory.getSlots(); i++) {
                contents.add(inventory.getStackInSlot(i));
            }
        }
        contents.forEach(stack -> Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack));
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag pTag, @NotNull HolderLookup.Provider pRegistries) {
        super.saveAdditional(pTag, pRegistries);
        if (spawnerMob != null) {
            pTag.put(TAG_MOB, spawnerMob.copy());
        }
        pTag.put(TAG_EQUIPMENT, equipment.serializeNBT(pRegistries));
        pTag.put(TAG_STORAGE, storage.serializeNBT(pRegistries));
        ListTag pendingTag = new ListTag();
        pending.forEach(stack -> pendingTag.add(stack.save(pRegistries)));
        pTag.put(TAG_PENDING, pendingTag);
        pTag.putInt(TAG_PROGRESS, progress);
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag pTag, @NotNull HolderLookup.Provider pRegistries) {
        super.loadAdditional(pTag, pRegistries);
        spawnerMob = pTag.contains(TAG_MOB, Tag.TAG_COMPOUND) ? pTag.getCompound(TAG_MOB).copy() : null;
        equipment.deserializeNBT(pRegistries, pTag.getCompound(TAG_EQUIPMENT));
        storage.deserializeNBT(pRegistries, pTag.getCompound(TAG_STORAGE));
        pending.clear();
        for (Tag stack : pTag.getList(TAG_PENDING, Tag.TAG_COMPOUND)) {
            ItemStack.parse(pRegistries, stack).ifPresent(pending::add);
        }
        progress = pTag.getInt(TAG_PROGRESS);
        // Not a new monster, which would reset the progress
        activeMob = getCurrentMobData();
        mob = null;
        outdated = true;
    }

    @Override
    protected void collectImplicitComponents(@NotNull DataComponentMap.Builder pComponents) {
        super.collectImplicitComponents(pComponents);
        if (spawnerMob != null) {
            pComponents.set(DataComponentInit.SOUL_SPAWNER_MOB.get(), CustomData.of(spawnerMob));
        }
    }

    @Override
    protected void applyImplicitComponents(@NotNull DataComponentInput pComponentInput) {
        super.applyImplicitComponents(pComponentInput);
        CustomData mobData = pComponentInput.get(DataComponentInit.SOUL_SPAWNER_MOB.get());
        if (mobData != null) {
            setSpawnerMob(mobData.copyTag());
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(@NotNull CompoundTag pTag) {
        super.removeComponentsFromTag(pTag);
        pTag.remove(TAG_MOB);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag(@NotNull HolderLookup.Provider pRegistries) {
        CompoundTag tag = new CompoundTag();
        CompoundTag current = getCurrentMobData();
        if (current != null) {
            tag.put(TAG_ACTIVE_MOB, current.copy());
        }
        return tag;
    }

    @Override
    public @NotNull ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void handleUpdateTag(@NotNull CompoundTag pTag, @NotNull HolderLookup.Provider pRegistries) {
        activeMob = pTag.contains(TAG_ACTIVE_MOB, Tag.TAG_COMPOUND) ? pTag.getCompound(TAG_ACTIVE_MOB) : null;
        mob = null;
    }

    @Override
    public void onDataPacket(@NotNull Connection pConnection, @NotNull ClientboundBlockEntityDataPacket pPacket, @NotNull HolderLookup.Provider pRegistries) {
        handleUpdateTag(pPacket.getTag(), pRegistries);
    }

    @Override
    public @NotNull Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public @NotNull AbstractContainerMenu createMenu(int pContainerId, @NotNull Inventory pPlayerInventory, @NotNull Player pPlayer) {
        return new ContainerSoulSpawner(pContainerId, pPlayerInventory, equipment, storage, data, ContainerLevelAccess.create(pPlayer.level(), worldPosition));
    }

    @FunctionalInterface
    private interface KillerAction<T> {
        T apply(FakePlayer killer, DamageSource source);
    }

    private class AutomationHandler implements IItemHandler {
        private final int equipmentSlots;

        private AutomationHandler(int equipmentSlots) {
            this.equipmentSlots = equipmentSlots;
        }

        @Override
        public int getSlots() {
            return equipmentSlots + storage.getSlots();
        }

        @Override
        public @NotNull ItemStack getStackInSlot(int slot) {
            return slot < equipmentSlots ? equipment.getStackInSlot(slot) : storage.getStackInSlot(slot - equipmentSlots);
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            return slot < equipmentSlots ? equipment.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot < equipmentSlots ? ItemStack.EMPTY : storage.extractItem(slot - equipmentSlots, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot < equipmentSlots ? equipment.getSlotLimit(slot) : storage.getSlotLimit(slot - equipmentSlots);
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return slot < equipmentSlots && equipment.isItemValid(slot, stack);
        }
    }
}
