package de.joh.dmnr.common.init;

import com.mojang.serialization.Codec;
import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.item.DragonMageArmorItem;
import de.joh.dmnr.common.item.KeyOfHomestead;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Unit;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * A listing of all data components, which store the individual data of an item stack.
 * @author Joh0210
 */
public class DataComponentInit {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, DragonMagicAndRelics.MOD_ID);

    /**
     * RGB color of the plates of the Dragon Mage Armor. The color of the ornaments is stored in the vanilla component
     * {@code minecraft:dyed_color}.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SECONDARY_COLOR =
            DATA_COMPONENTS.registerComponentType("secondary_color", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT));

    /**
     * Wings of the chestplate of the Dragon Mage Armor.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DragonMageArmorItem.Wings>> WINGS =
            DATA_COMPONENTS.registerComponentType("wings", builder -> builder
                    .persistent(DragonMageArmorItem.Wings.CODEC)
                    .networkSynchronized(DragonMageArmorItem.Wings.STREAM_CODEC));

    /**
     * Position the Key of Homestead returns to.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<KeyOfHomestead.ReturnPoint>> RETURN_POINT =
            DATA_COMPONENTS.registerComponentType("return_point", builder -> builder
                    .persistent(KeyOfHomestead.ReturnPoint.CODEC)
                    .networkSynchronized(KeyOfHomestead.ReturnPoint.STREAM_CODEC));

    /**
     * Marks a Key of Homestead whose return point is removed by the next reset.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> RESET_REQUESTED =
            DATA_COMPONENTS.registerComponentType("reset_requested", builder -> builder
                    .persistent(Unit.CODEC)
                    .networkSynchronized(StreamCodec.unit(Unit.INSTANCE)));

    /**
     * Entity data of the monster in a Soul Spawner that was mined with Silk Touch.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CustomData>> SOUL_SPAWNER_MOB =
            DATA_COMPONENTS.registerComponentType("soul_spawner_mob", builder -> builder
                    .persistent(CustomData.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(CustomData.CODEC)));

    public static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }
}
