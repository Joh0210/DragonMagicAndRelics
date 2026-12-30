package de.joh.dmnr.common.init;

import com.mna.Registries;
import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.ritual.*;
import de.joh.dmnr.common.util.RLoc;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Register all rituals. Call via the event bus.
 * @author Joh0210
 */
@EventBusSubscriber(modid= DragonMagicAndRelics.MOD_ID)
public class RitualInit {
    @SubscribeEvent
    public static void registerRitualEffects(RegisterEvent event) {
        event.register(Registries.RitualEffect.key(), (helper) -> {
            helper.register(RLoc.create("ritual-dragon_mage_ritual"), new DragonRitual(RLoc.create("rituals/dragon_mage_ritual")));
            helper.register(RLoc.create("ritual-betrayal-ritual"), new BetrayalRitual(RLoc.create("rituals/betrayal_ritual")));
            helper.register(RLoc.create("ritual-artefact-trade"), new RelictTradeRitual(RLoc.create("rituals/artefact_trade")));
            helper.register(RLoc.create("ritual-lost-friend"), new LostFriendRitual(RLoc.create("rituals/lost_friend")));
            helper.register(RLoc.create("ritual-caged-soul"), new CagedSoulRitual(RLoc.create("rituals/caged_soul")));
        });
    }
}
