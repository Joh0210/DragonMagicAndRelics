package de.joh.dmnr.client.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import de.joh.dmnr.common.block.entity.SoulSpawnerBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.SpawnerRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

/**
 * Shows the monster in the cage of the Soul Spawner, like the renderer of the vanilla spawner.
 * @author Joh0210
 */
public class SoulSpawnerRenderer implements BlockEntityRenderer<SoulSpawnerBlockEntity> {
    private final EntityRenderDispatcher entityRenderer;

    public SoulSpawnerRenderer(BlockEntityRendererProvider.Context context) {
        entityRenderer = context.getEntityRenderer();
    }

    @Override
    public void render(@NotNull SoulSpawnerBlockEntity pBlockEntity, float pPartialTick, @NotNull PoseStack pPoseStack, @NotNull MultiBufferSource pBufferSource, int pPackedLight, int pPackedOverlay) {
        Entity entity = pBlockEntity.getDisplayEntity();
        if (entity != null) {
            SpawnerRenderer.renderEntityInSpawner(pPartialTick, pPoseStack, pBufferSource, pPackedLight, entity, entityRenderer,
                    pBlockEntity.getPreviousSpin(), pBlockEntity.getSpin());
        }
    }

    @Override
    public @NotNull AABB getRenderBoundingBox(@NotNull SoulSpawnerBlockEntity pBlockEntity) {
        return new AABB(pBlockEntity.getBlockPos()).inflate(1.0);
    }
}
