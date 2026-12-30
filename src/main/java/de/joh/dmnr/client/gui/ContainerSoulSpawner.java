package de.joh.dmnr.client.gui;

import de.joh.dmnr.client.init.ContainerInit;
import de.joh.dmnr.common.block.entity.SoulSpawnerBlockEntity;
import de.joh.dmnr.common.block.entity.SoulSpawnerStatus;
import de.joh.dmnr.common.init.BlockInit;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Menu of the Soul Spawner: slots for the sword and the Crystal Phylactery, the storage and the inventory of the player.
 * <br>Everything the GUI shows is synchronized as {@link ContainerData}, since it depends on the config of the server.
 * @see GuiSoulSpawner
 * @see SoulSpawnerBlockEntity
 * @author Joh0210
 */
public class ContainerSoulSpawner extends AbstractContainerMenu {
    // Positions of the slots, shared with the GUI
    public static final int EQUIPMENT_X = 17;
    public static final int WEAPON_SLOT_Y = 21;
    public static final int PHYLACTERY_SLOT_Y = 42;
    public static final int STORAGE_X = 8;
    public static final int STORAGE_Y = 72;
    public static final int STORAGE_COLUMNS = 9;
    public static final int INVENTORY_Y = 136;

    private static final int STORAGE_START = SoulSpawnerBlockEntity.EQUIPMENT_SLOTS;
    private static final int INVENTORY_START = STORAGE_START + SoulSpawnerBlockEntity.STORAGE_SLOTS;
    private static final int INVENTORY_END = INVENTORY_START + 36;

    private final ContainerData data;
    private final ContainerLevelAccess access;

    public ContainerSoulSpawner(int id, Inventory playerInventory, FriendlyByteBuf buffer) {
        this(id, playerInventory, SoulSpawnerBlockEntity.createEquipment(() -> {}), SoulSpawnerBlockEntity.createStorage(() -> {}),
                new SimpleContainerData(SoulSpawnerBlockEntity.DATA_COUNT), ContainerLevelAccess.NULL);
    }

    public ContainerSoulSpawner(int id, Inventory playerInventory, IItemHandler equipment, IItemHandler storage, ContainerData data, ContainerLevelAccess access) {
        super(ContainerInit.SOUL_SPAWNER.get(), id);
        this.data = data;
        this.access = access;

        addSlot(new SlotItemHandler(equipment, SoulSpawnerBlockEntity.SLOT_WEAPON, EQUIPMENT_X, WEAPON_SLOT_Y));
        addSlot(new SlotItemHandler(equipment, SoulSpawnerBlockEntity.SLOT_PHYLACTERY, EQUIPMENT_X, PHYLACTERY_SLOT_Y));

        for (int i = 0; i < SoulSpawnerBlockEntity.STORAGE_SLOTS; i++) {
            addSlot(new SlotItemHandler(storage, i, STORAGE_X + i % STORAGE_COLUMNS * 18, STORAGE_Y + i / STORAGE_COLUMNS * 18) {
                @Override
                public boolean mayPlace(@NotNull ItemStack stack) {
                    return false;
                }
            });
        }

        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 9; ++column) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, INVENTORY_Y + 8 + row * 18));
            }
        }
        for (int column = 0; column < 9; ++column) {
            addSlot(new Slot(playerInventory, column, 8 + column * 18, INVENTORY_Y + 66));
        }

        addDataSlots(data);
    }

    public @NotNull SoulSpawnerStatus getStatus() {
        return SoulSpawnerStatus.byOrdinal(data.get(SoulSpawnerBlockEntity.DATA_STATUS));
    }

    public float getInterval() {
        return data.get(SoulSpawnerBlockEntity.DATA_INTERVAL) / 10.0F;
    }

    public float getProgress() {
        return (float) data.get(SoulSpawnerBlockEntity.DATA_PROGRESS) / SoulSpawnerBlockEntity.MAX_PROGRESS;
    }

    public @Nullable EntityType<?> getMob() {
        int id = data.get(SoulSpawnerBlockEntity.DATA_MOB);
        return id < 0 || getStatus() == SoulSpawnerStatus.NO_MOB ? null : BuiltInRegistries.ENTITY_TYPE.byId(id);
    }

    public int getWear() {
        return data.get(SoulSpawnerBlockEntity.DATA_WEAR);
    }

    public int getTimeReduction() {
        return data.get(SoulSpawnerBlockEntity.DATA_TIME_REDUCTION);
    }

    public int getLootingBonus() {
        return data.get(SoulSpawnerBlockEntity.DATA_LOOTING_BONUS);
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player pPlayer, int pIndex) {
        Slot slot = slots.get(pIndex);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem().copy();
        ItemStack original = stack.copy();
        boolean moved = pIndex < INVENTORY_START
                ? moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, true)
                : moveItemStackTo(stack, 0, STORAGE_START, false);
        if (!moved) {
            return ItemStack.EMPTY;
        }

        slot.setByPlayer(stack);
        slot.onTake(pPlayer, stack);
        return original;
    }

    @Override
    public boolean stillValid(@NotNull Player pPlayer) {
        return stillValid(access, pPlayer, BlockInit.SOUL_SPAWNER.get());
    }
}
