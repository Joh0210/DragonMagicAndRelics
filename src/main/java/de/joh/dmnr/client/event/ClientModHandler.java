package de.joh.dmnr.client.event;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.client.block.entity.RiftEmitterRenderer;
import de.joh.dmnr.client.block.entity.SoulSpawnerRenderer;
import de.joh.dmnr.client.item.BakedWingTextures;
import de.joh.dmnr.client.item.WingRenderLayer;
import de.joh.dmnr.common.init.BlockEntitieInit;
import de.joh.dmnr.common.init.ItemInit;
import de.joh.dmnr.common.item.DragonMageArmorItem;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.util.FastColor;

@EventBusSubscriber(modid = DragonMagicAndRelics.MOD_ID, value = Dist.CLIENT)
public class ClientModHandler {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event){
        BlockEntityRenderers.register(BlockEntitieInit.RIFT_EMITTER_ENTITY.get(), RiftEmitterRenderer::new);
        BlockEntityRenderers.register(BlockEntitieInit.SOUL_SPAWNER_ENTITY.get(), SoulSpawnerRenderer::new);
    }

    /**
     * Adds the wings to every player renderer (default and slim skin) and to the armor stand renderer, which can wear
     * the Dragon Mage chestplate.
     * <br> This event is fired again whenever the renderers are rebuilt (e.g. on a resource reload), so the layer is never lost.
     * @see WingRenderLayer
     */
    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer renderer) {
                renderer.addLayer(new WingRenderLayer<>(renderer, event.getEntityModels()));
            }
        }

        if (event.getRenderer(EntityType.ARMOR_STAND) instanceof ArmorStandRenderer renderer) {
            renderer.addLayer(new WingRenderLayer<>(renderer, event.getEntityModels()));
        }
    }

    /**
     * The baked textures of wings depend on the resource packs.
     * @see BakedWingTextures
     */
    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(BakedWingTextures.INSTANCE);
    }

    /**
     * Models that are not used by a block or item, but rendered directly.
     */
    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(RiftEmitterRenderer.BOTTLE_CONTENT);
    }

    /**
     * The item models of the Dragon Mage Armor have the ornaments in layer 0 and the plates in layer 1.
     */
    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {

        event.register((stack, tintIndex) -> switch (tintIndex) {
                    case 0 -> FastColor.ARGB32.opaque(DragonMageArmorItem.getPrimaryColor(stack));
                    case 1 -> FastColor.ARGB32.opaque(DragonMageArmorItem.getSecondaryColor(stack));
                    default -> 0xFFFFFFFF;
                },
                ItemInit.DRAGON_MAGE_HELMET.get(),
                ItemInit.DRAGON_MAGE_CHESTPLATE.get(),
                ItemInit.DRAGON_MAGE_LEGGING.get(),
                ItemInit.DRAGON_MAGE_BOOTS.get());
    }
}
