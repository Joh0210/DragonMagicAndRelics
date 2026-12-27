package de.joh.dmnr.networking.packet;

import de.joh.dmnr.capabilities.client.ClientPlayerDragonMagic;
import de.joh.dmnr.common.util.RLoc;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ToggleBurningFrenzyS2CPacket(boolean hasBurningFrenzy) implements CustomPacketPayload {
    public static final Type<ToggleBurningFrenzyS2CPacket> TYPE = new Type<>(RLoc.create("toggle_burning_frenzy"));
    public static final StreamCodec<ByteBuf, ToggleBurningFrenzyS2CPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ToggleBurningFrenzyS2CPacket::hasBurningFrenzy,
            ToggleBurningFrenzyS2CPacket::new);

    @Override
    public @NotNull Type<ToggleBurningFrenzyS2CPacket> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        ClientPlayerDragonMagic.setBurningFrenzy(hasBurningFrenzy);
    }
}
