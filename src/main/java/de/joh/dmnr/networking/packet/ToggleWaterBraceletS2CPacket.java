package de.joh.dmnr.networking.packet;

import de.joh.dmnr.capabilities.client.ClientPlayerDragonMagic;
import de.joh.dmnr.common.util.RLoc;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ToggleWaterBraceletS2CPacket(boolean hasWaterBracelet) implements CustomPacketPayload {
    public static final Type<ToggleWaterBraceletS2CPacket> TYPE = new Type<>(RLoc.create("toggle_water_bracelet"));
    public static final StreamCodec<ByteBuf, ToggleWaterBraceletS2CPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ToggleWaterBraceletS2CPacket::hasWaterBracelet,
            ToggleWaterBraceletS2CPacket::new);

    @Override
    public @NotNull Type<ToggleWaterBraceletS2CPacket> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        ClientPlayerDragonMagic.setWaterBracelet(hasWaterBracelet);
    }
}
