package de.joh.dmnr.networking.packet;

import de.joh.dmnr.common.util.RLoc;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public record SpawnRngParticleS2CPacket(BlockPos pos) implements CustomPacketPayload {
    public static final Type<SpawnRngParticleS2CPacket> TYPE = new Type<>(RLoc.create("spawn_rng_particle"));
    public static final StreamCodec<ByteBuf, SpawnRngParticleS2CPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SpawnRngParticleS2CPacket::pos,
            SpawnRngParticleS2CPacket::new);

    @Override
    public @NotNull Type<SpawnRngParticleS2CPacket> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        Level world = context.player().level();
        Random random = new Random();
        for(int j = 0; j<8; j++){
            world.addParticle(ParticleTypes.PORTAL, pos.getX()+random.nextFloat(), pos.getY()+random.nextFloat(), pos.getZ()+random.nextFloat(), 0, 0, 0);
        }
    }
}
