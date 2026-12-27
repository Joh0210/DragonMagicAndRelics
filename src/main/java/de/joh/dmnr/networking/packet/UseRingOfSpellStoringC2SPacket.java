package de.joh.dmnr.networking.packet;

import de.joh.dmnr.common.item.spellstoring.RingOfSpellStoringItem;
import de.joh.dmnr.common.util.RLoc;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record UseRingOfSpellStoringC2SPacket() implements CustomPacketPayload {
    public static final Type<UseRingOfSpellStoringC2SPacket> TYPE = new Type<>(RLoc.create("use_ring_of_spell_storing"));
    public static final StreamCodec<ByteBuf, UseRingOfSpellStoringC2SPacket> STREAM_CODEC = StreamCodec.unit(new UseRingOfSpellStoringC2SPacket());

    @Override
    public @NotNull Type<UseRingOfSpellStoringC2SPacket> type() {
        return TYPE;
    }

    /**
     * Processing of the event on the SERVER SIDE!
     */
    public void handle(IPayloadContext context){
        if(context.player() instanceof ServerPlayer player){
            RingOfSpellStoringItem.castSpell(player);
        }
    }
}
