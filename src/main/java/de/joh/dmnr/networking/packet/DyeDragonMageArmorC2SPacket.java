package de.joh.dmnr.networking.packet;

import de.joh.dmnr.client.gui.ContainerDragonMageArmorDye;
import de.joh.dmnr.client.gui.GuiDragonMageArmorDye;
import de.joh.dmnr.common.item.DragonMageArmorItem;
import de.joh.dmnr.common.util.RLoc;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.Set;

/**
 * This class is the package that is sent to the server when colors are applied in the dyeing GUI of the
 * Dragon Mage Armor. It also carries the wings, which only the chestplate takes over.
 * Only accepted while the player has the dyeing GUI open.
 * @see GuiDragonMageArmorDye
 * @see DragonMageArmorItem#getDyeTargets
 * @param primaryColor RGB color of the ornaments
 * @param secondaryColor RGB color of the plates
 * @param wingDesign wings of the chestplate
 * @param wingPrimaryColor primary RGB color of the wings (membrane, leaves or tips)
 * @param wingSecondaryColor secondary RGB color of the wings (bones, branches or the part near the back)
 * @param wingCape whether a wearer with a visible cape shows it on the wings instead of the design
 * @param pieces the armor types to dye, other pieces keep their colors (and the chestplate its wings)
 * @author Joh0210
 */
public record DyeDragonMageArmorC2SPacket(int primaryColor, int secondaryColor, DragonMageArmorItem.WingDesign wingDesign,
                                          int wingPrimaryColor, int wingSecondaryColor, boolean wingCape,
                                          Set<ArmorItem.Type> pieces) implements CustomPacketPayload {
    public static final Type<DyeDragonMageArmorC2SPacket> TYPE = new Type<>(RLoc.create("dye_dragon_mage_armor"));
    public static final StreamCodec<FriendlyByteBuf, DyeDragonMageArmorC2SPacket> STREAM_CODEC =
            CustomPacketPayload.codec(DyeDragonMageArmorC2SPacket::write, DyeDragonMageArmorC2SPacket::new);

    public DyeDragonMageArmorC2SPacket {
        pieces = Set.copyOf(pieces);
    }

    private DyeDragonMageArmorC2SPacket(FriendlyByteBuf buf){
        this(buf.readInt(), buf.readInt(), buf.readEnum(DragonMageArmorItem.WingDesign.class), buf.readInt(), buf.readInt(),
                buf.readBoolean(), buf.readEnumSet(ArmorItem.Type.class));
    }

    private void write(FriendlyByteBuf buf){
        buf.writeInt(primaryColor);
        buf.writeInt(secondaryColor);
        buf.writeEnum(wingDesign);
        buf.writeInt(wingPrimaryColor);
        buf.writeInt(wingSecondaryColor);
        buf.writeBoolean(wingCape);
        EnumSet<ArmorItem.Type> pieceSet = EnumSet.noneOf(ArmorItem.Type.class);
        pieceSet.addAll(pieces);
        buf.writeEnumSet(pieceSet, ArmorItem.Type.class);
    }

    @Override
    public @NotNull Type<DyeDragonMageArmorC2SPacket> type() {
        return TYPE;
    }

    /**
     * Processing of the event on the SERVER SIDE!
     */
    public void handle(IPayloadContext context){
        Player player = context.player();

        if(player.containerMenu instanceof ContainerDragonMageArmorDye menu){
            DragonMageArmorItem.getDyeTargets(player, menu.getHand()).forEach((type, stack) -> {
                if(pieces.contains(type)){
                    DragonMageArmorItem.setColors(stack, primaryColor, secondaryColor);
                    DragonMageArmorItem.setWings(stack, wingDesign, wingPrimaryColor, wingSecondaryColor, wingCape);
                }
            });
        }
    }
}
