package de.joh.dmnr.networking.packet;

import de.joh.dmnr.capabilities.client.ClientPlayerDragonMagic;
import de.joh.dmnr.common.util.RLoc;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ToggleMajorFireResS2CPacket(boolean hasMajorFireResistance) implements CustomPacketPayload {
    public static final Type<ToggleMajorFireResS2CPacket> TYPE = new Type<>(RLoc.create("toggle_major_fire_res"));
    public static final StreamCodec<ByteBuf, ToggleMajorFireResS2CPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ToggleMajorFireResS2CPacket::hasMajorFireResistance,
            ToggleMajorFireResS2CPacket::new);

    @Override
    public @NotNull Type<ToggleMajorFireResS2CPacket> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        ClientPlayerDragonMagic.setMajorFireResistance(hasMajorFireResistance);
    }
}
