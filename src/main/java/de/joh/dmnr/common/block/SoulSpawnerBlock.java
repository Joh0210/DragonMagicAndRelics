package de.joh.dmnr.common.block;

import de.joh.dmnr.common.block.entity.SoulSpawnerBlockEntity;
import de.joh.dmnr.common.init.BlockEntitieInit;
import de.joh.dmnr.common.init.DataComponentInit;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A spawner that was transformed by the {@link de.joh.dmnr.common.ritual.CagedSoulRitual Ritual of the Caged Soul}.
 * Instead of spawning its monster, it generates the loot of the monster. It only drops when it is mined
 * with Silk Touch, and its item keeps the monster. Its content always drops.
 * @see SoulSpawnerBlockEntity
 * @author Joh0210
 */
public class SoulSpawnerBlock extends Block implements EntityBlock {
    /** A redstone signal pauses the Soul Spawner. */
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    /** Is the Soul Spawner working? Set by its block entity, for the light and the particles. */
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public SoulSpawnerBlock(Properties pProperties) {
        super(pProperties);
        registerDefaultState(stateDefinition.any().setValue(POWERED, false).setValue(ACTIVE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(POWERED, ACTIVE);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(@NotNull BlockPlaceContext pContext) {
        return getState(pContext.getLevel(), pContext.getClickedPos());
    }

    public @NotNull BlockState getState(@NotNull Level level, @NotNull BlockPos pos) {
        return defaultBlockState().setValue(POWERED, level.hasNeighborSignal(pos));
    }

    @Override
    protected void neighborChanged(@NotNull BlockState pState, @NotNull Level pLevel, @NotNull BlockPos pPos, @NotNull Block pNeighborBlock, @NotNull BlockPos pNeighborPos, boolean pMovedByPiston) {
        boolean powered = pLevel.hasNeighborSignal(pPos);
        if (!pLevel.isClientSide() && powered != pState.getValue(POWERED)) {
            pLevel.setBlock(pPos, pState.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(@NotNull BlockState pState, @NotNull Level pLevel, @NotNull BlockPos pPos, @NotNull Player pPlayer, @NotNull BlockHitResult pHit) {
        if (pPlayer instanceof ServerPlayer serverPlayer && pLevel.getBlockEntity(pPos) instanceof SoulSpawnerBlockEntity spawner) {
            serverPlayer.openMenu(spawner);
        }
        return InteractionResult.sidedSuccess(pLevel.isClientSide());
    }

    @Override
    protected void onRemove(@NotNull BlockState pState, @NotNull Level pLevel, @NotNull BlockPos pPos, @NotNull BlockState pNewState, boolean pMovedByPiston) {
        if (!pState.is(pNewState.getBlock()) && pLevel.getBlockEntity(pPos) instanceof SoulSpawnerBlockEntity spawner) {
            spawner.dropContents();
        }
        super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack pStack, @NotNull Item.TooltipContext pContext, @NotNull List<Component> pTooltip, @NotNull TooltipFlag pFlag) {
        super.appendHoverText(pStack, pContext, pTooltip, pFlag);
        pTooltip.add(Component.translatable("item.dmnr.soul_spawner.description").withStyle(ChatFormatting.GRAY));
        CustomData mobData = pStack.get(DataComponentInit.SOUL_SPAWNER_MOB.get());
        if (mobData != null) {
            EntityType.by(mobData.copyTag()).ifPresent(mob -> pTooltip.add(
                    Component.translatable("item.dmnr.soul_spawner.mob", mob.getDescription()).withStyle(ChatFormatting.LIGHT_PURPLE)));
        }
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pPos, @NotNull BlockState pState) {
        return BlockEntitieInit.SOUL_SPAWNER_ENTITY.get().create(pPos, pState);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(@NotNull Level pLevel, @NotNull BlockState pState, @NotNull BlockEntityType<T> pType) {
        if (pType != BlockEntitieInit.SOUL_SPAWNER_ENTITY.get()) {
            return null;
        }
        return (level, pos, state, blockEntity) -> {
            SoulSpawnerBlockEntity spawner = (SoulSpawnerBlockEntity) blockEntity;
            if (level instanceof ServerLevel serverLevel) {
                spawner.serverTick(serverLevel);
            } else {
                spawner.clientTick(level);
            }
        };
    }
}
