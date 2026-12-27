package de.joh.dmnr.compat.ae2.blockentity;

import appeng.api.inventories.InternalInventory;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.util.IConfigManager;
import appeng.api.util.IConfigurableObject;
import appeng.blockentity.grid.AENetworkedBlockEntity;
import de.joh.dmnr.compat.ae2.AE2Init;
import de.joh.dmnr.compat.ae2.logic.AltarInterfaceLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Block entity of the {@link de.joh.dmnr.compat.ae2.block.AltarInterfaceBlock}: a node of the ME network, which
 * supplies the Altar of Arcana of its Rune of Marking with items from the network.
 * @see AltarInterfaceLogic
 * @author Joh0210
 */
public class AltarInterfaceBlockEntity extends AENetworkedBlockEntity implements IUpgradeableObject, IConfigurableObject {
    private final AltarInterfaceLogic logic = new AltarInterfaceLogic(getMainNode(), this);
    /**
     * The altar remembers the item handlers of the inventories it found, so there must be one instance for the whole
     * lifetime of the block entity.
     */
    private final IItemHandler altarItemHandler = new ExtractOnlyItemHandler(logic.getStorage().toItemHandler());

    public AltarInterfaceBlockEntity(BlockPos pos, BlockState state) {
        super(AE2Init.ALTAR_INTERFACE_ENTITY.get(), pos, state);
    }

    public @NotNull AltarInterfaceLogic getLogic() {
        return logic;
    }

    /**
     * @return the item handler capability of this block
     */
    public @NotNull IItemHandler getAltarItemHandler() {
        return altarItemHandler;
    }

    @Override
    public @NotNull IUpgradeInventory getUpgrades() {
        return logic.getUpgrades();
    }

    @Override
    public @NotNull IConfigManager getConfigManager() {
        return logic.getConfigManager();
    }

    @Override
    public void saveAdditional(CompoundTag data, HolderLookup.Provider registries) {
        super.saveAdditional(data, registries);
        logic.writeToNBT(data, registries);
    }

    @Override
    public void loadTag(CompoundTag data, HolderLookup.Provider registries) {
        super.loadTag(data, registries);
        logic.readFromNBT(data, registries);
    }

    @Override
    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        super.addAdditionalDrops(level, pos, drops);
        logic.addDrops(drops);
    }

    @Override
    public void clearContent() {
        super.clearContent();
        logic.clearContent();
    }

    @Override
    public @Nullable InternalInventory getSubInventory(ResourceLocation id) {
        if (id.equals(UPGRADES)) {
            return logic.getUpgrades();
        }
        if (id.equals(STORAGE)) {
            return logic.getStorage();
        }
        return super.getSubInventory(id);
    }

    /**
     * Others may take items out (the altar does), but only the interface fills the inventory.
     */
    private record ExtractOnlyItemHandler(IItemHandler delegate) implements IItemHandler {
        @Override
        public int getSlots() {
            return delegate.getSlots();
        }

        @Override
        public @NotNull ItemStack getStackInSlot(int slot) {
            return delegate.getStackInSlot(slot);
        }

        @Override
        public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
            return delegate.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return delegate.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return false;
        }
    }
}
