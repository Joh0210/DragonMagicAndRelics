package de.joh.dmnr.common.block.entity;

import de.joh.dmnr.common.init.BlockEntitieInit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * BlockEntity of the Rift Emitter. It holds no data, it only exists for the RiftEmitterRenderer.
 * @see de.joh.dmnr.common.block.RiftEmitterBlock
 * @author Joh0210
 */
public class RiftEmitterBlockEntity extends BlockEntity {
    public RiftEmitterBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(BlockEntitieInit.RIFT_EMITTER_ENTITY.get(), pPos, pBlockState);
    }
}
