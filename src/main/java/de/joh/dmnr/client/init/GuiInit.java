package de.joh.dmnr.client.init;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.client.gui.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * Inits of for all guis of this mod
 * @author Joh0210
 */
@EventBusSubscriber(modid = DragonMagicAndRelics.MOD_ID, value = Dist.CLIENT)
public class GuiInit {
    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ContainerInit.BRACELET_OF_FRIENDSHIP.get(), GuiBraceletOfFriendship::new);
        event.register(ContainerInit.POTION_OF_INFINITY.get(), GuiPotionOfInfinity::new);
        event.register(ContainerInit.RING_OF_POWER.get(), GuiRingOfPower<ContainerRingOfPower>::new);
        event.register(ContainerInit.RING_OF_RULING.get(), GuiRingOfRuling<ContainerRingOfRuling>::new);
        event.register(ContainerInit.RING_OF_SPELL_STORING.get(), GuiRingOfSpellStoringItem<ContainerRingOfNormalSpellStoring>::new);
        event.register(ContainerInit.RING_OF_SPELL_STORING_COOLDOWN.get(), GuiRingOfSpellStoringItem<ContainerRingOfCooldownSpellStoring>::new);
        event.register(ContainerInit.DRAGON_MAGE_ARMOR_DYE.get(), GuiDragonMageArmorDye::new);
        event.register(ContainerInit.TRANSPOSER.get(), GuiTransposer::new);
        event.register(ContainerInit.SOUL_SPAWNER.get(), GuiSoulSpawner::new);
        //HUDOverlayRenderer.instance = new HUDOverlayRenderer();
    }
}
