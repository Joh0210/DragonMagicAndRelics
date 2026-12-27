package de.joh.dmnr.networking.packet;

import com.mna.ManaAndArtifice;
import de.joh.dmnr.client.event.ClientEventHandler;
import de.joh.dmnr.common.init.EffectInit;
import de.joh.dmnr.common.init.KeybindInit;
import de.joh.dmnr.common.util.RLoc;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

/**
 * This class is the package that is sent to the server when the DISABLE_FLIGHT_KEY is pressed.
 * @see KeybindInit
 * @see ClientEventHandler
 * @see EffectInit
 * @author Joh0210
 */
public record ToggleFlightC2SPacket() implements CustomPacketPayload {
    public static final Type<ToggleFlightC2SPacket> TYPE = new Type<>(RLoc.create("toggle_flight"));
    public static final StreamCodec<ByteBuf, ToggleFlightC2SPacket> STREAM_CODEC = StreamCodec.unit(new ToggleFlightC2SPacket());

    @Override
    public @NotNull Type<ToggleFlightC2SPacket> type() {
        return TYPE;
    }

    /**
     * Processing of the event on the SERVER SIDE!
     */
    public void handle(IPayloadContext context){
        Player player = context.player();

        if(player.hasEffect(EffectInit.FLY_DISABLED)){
            player.removeEffect(EffectInit.FLY_DISABLED);
        }else{
            player.addEffect(new MobEffectInstance(EffectInit.FLY_DISABLED, -1, 0, false, false, true));

            ManaAndArtifice.instance.proxy.setFlySpeed(player, 0.05F);
            ManaAndArtifice.instance.proxy.setFlightEnabled(player, false);
        }
    }
}
