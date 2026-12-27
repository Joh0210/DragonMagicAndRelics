package de.joh.dmnr.networking;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.networking.packet.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Communication between client and server with packages of this mod.
 * @author Joh0210
 */
@EventBusSubscriber(modid = DragonMagicAndRelics.MOD_ID)
public class ModMessages {
    private static final String PROTOCOL_VERSION = "1.0";

    /**
     * The handlers are called on the main thread.
     */
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event){
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);

        registrar.playToServer(UseRingOfSpellStoringC2SPacket.TYPE, UseRingOfSpellStoringC2SPacket.STREAM_CODEC, UseRingOfSpellStoringC2SPacket::handle);
        registrar.playToServer(ToggleFlightC2SPacket.TYPE, ToggleFlightC2SPacket.STREAM_CODEC, ToggleFlightC2SPacket::handle);
        registrar.playToServer(DyeDragonMageArmorC2SPacket.TYPE, DyeDragonMageArmorC2SPacket.STREAM_CODEC, DyeDragonMageArmorC2SPacket::handle);

        registrar.playToClient(SpawnRngParticleS2CPacket.TYPE, SpawnRngParticleS2CPacket.STREAM_CODEC, SpawnRngParticleS2CPacket::handle);
        registrar.playToClient(ToggleMajorFireResS2CPacket.TYPE, ToggleMajorFireResS2CPacket.STREAM_CODEC, ToggleMajorFireResS2CPacket::handle);
        registrar.playToClient(ToggleWaterBraceletS2CPacket.TYPE, ToggleWaterBraceletS2CPacket.STREAM_CODEC, ToggleWaterBraceletS2CPacket::handle);
        registrar.playToClient(ToggleBurningFrenzyS2CPacket.TYPE, ToggleBurningFrenzyS2CPacket.STREAM_CODEC, ToggleBurningFrenzyS2CPacket::handle);
        registrar.playToClient(SpawnDragonMageArmorParticleS2CPacket.TYPE, SpawnDragonMageArmorParticleS2CPacket.STREAM_CODEC, SpawnDragonMageArmorParticleS2CPacket::handle);
    }

    public static void sendToServer(CustomPacketPayload message){
        PacketDistributor.sendToServer(message);
    }

    public static void sendToPlayer(CustomPacketPayload message, ServerPlayer player){
        PacketDistributor.sendToPlayer(player, message);
    }
}
