package de.joh.dmnr.common.ritual;

import com.mna.api.rituals.IRitualContext;
import com.mna.api.rituals.RitualEffect;
import com.mna.api.sound.SFX;
import de.joh.dmnr.common.block.SoulSpawnerBlock;
import de.joh.dmnr.common.block.entity.SoulSpawnerBlockEntity;
import de.joh.dmnr.common.init.BlockInit;
import de.joh.dmnr.common.util.TranspositionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Ritual of the Caged Soul: transforms the nearest spawner in a cube around the ritual into a Soul Spawner with the same
 * monster.
 * @see SoulSpawnerBlockEntity
 * @author Joh0210
 */
public class CagedSoulRitual extends RitualEffect {
    /** Maximum distance of the spawner on every axis. */
    public static final int RADIUS = 15;

    public CagedSoulRitual(ResourceLocation ritualName) {
        super(ritualName);
    }

    @Override
    public @Nullable Component canRitualStart(IRitualContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) {
            return null;
        }
        return getError(level, context.getCaster(), findSpawner(level, context.getCenter()));
    }

    @Override
    public boolean applyStartCheckInCreative() {
        return true;
    }

    @Override
    protected boolean applyRitualEffect(IRitualContext context) {
        Player caster = context.getCaster();
        if (caster == null || !(context.getLevel() instanceof ServerLevel level)) {
            return false;
        }

        SpawnerBlockEntity spawner = findSpawner(level, context.getCenter());
        Component error = getError(level, caster, spawner);
        if (error != null) {
            caster.sendSystemMessage(error);
            return false;
        }
        transform(level, spawner);
        return true;
    }

    private static @Nullable Component getError(ServerLevel level, @Nullable Player caster, @Nullable SpawnerBlockEntity spawner) {
        if (spawner == null) {
            return Component.translatable("dmnr.ritual.output.caged_soul.no_spawner.error");
        }
        // The spawner can be in the claim of another player
        return caster != null && !TranspositionHelper.mayChange(level, new BoundingBox(spawner.getBlockPos()), List.of(caster))
                ? Component.translatable("dmnr.ritual.output.caged_soul.protected.error") : null;
    }

    private static @Nullable SpawnerBlockEntity findSpawner(ServerLevel level, BlockPos center) {
        BoundingBox area = new BoundingBox(center).inflatedBy(RADIUS);
        SpawnerBlockEntity nearest = null;
        for (int x = SectionPos.blockToSectionCoord(area.minX()); x <= SectionPos.blockToSectionCoord(area.maxX()); x++) {
            for (int z = SectionPos.blockToSectionCoord(area.minZ()); z <= SectionPos.blockToSectionCoord(area.maxZ()); z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (blockEntity instanceof SpawnerBlockEntity spawner
                            && area.isInside(spawner.getBlockPos())
                            && (nearest == null || spawner.getBlockPos().distSqr(center) < nearest.getBlockPos().distSqr(center))
                            && SoulSpawnerBlockEntity.createMob(level, getMob(level, spawner)) != null) {
                        nearest = spawner;
                    }
                }
            }
        }
        return nearest;
    }

    private static CompoundTag getMob(ServerLevel level, SpawnerBlockEntity blockEntity) {
        BaseSpawner spawner = blockEntity.getSpawner();
        // Chooses the monster if the spawner has not been active yet
        spawner.getOrCreateDisplayEntity(level, blockEntity.getBlockPos());
        return spawner.save(new CompoundTag()).getCompound(BaseSpawner.SPAWN_DATA_TAG).getCompound("entity");
    }

    private static void transform(ServerLevel level, SpawnerBlockEntity spawner) {
        BlockPos pos = spawner.getBlockPos();
        CompoundTag mob = getMob(level, spawner);
        level.setBlockAndUpdate(pos, ((SoulSpawnerBlock) BlockInit.SOUL_SPAWNER.get()).getState(level, pos));
        if (level.getBlockEntity(pos) instanceof SoulSpawnerBlockEntity soulSpawner) {
            soulSpawner.setSpawnerMob(mob);
        }

        Vec3 center = Vec3.atCenterOf(pos);
        level.sendParticles(ParticleTypes.SOUL, center.x, center.y, center.z, 40, 0.5, 0.5, 0.5, 0.05);
        level.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.BLOCKS, 1.0F, 0.7F);
    }

    @Override
    protected int getApplicationTicks(IRitualContext context) {
        return 0;
    }

    @Override
    public SoundEvent getLoopSound(IRitualContext context) {
        return SFX.Loops.ARCANE.get();
    }

    @Override
    public boolean spawnRitualParticles(IRitualContext context) {
        Level level = context.getLevel();
        if (level.random.nextInt(3) == 0) {
            int radius = context.getRecipe().getLowerBound();
            Vec3 center = Vec3.atBottomCenterOf(context.getCenter());
            level.addParticle(ParticleTypes.SOUL, center.x + (level.random.nextDouble() * 2 - 1) * radius, center.y + 0.2,
                    center.z + (level.random.nextDouble() * 2 - 1) * radius, 0, 0.05, 0);
        }
        return false;
    }
}
