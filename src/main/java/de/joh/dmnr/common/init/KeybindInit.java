package de.joh.dmnr.common.init;

import de.joh.dmnr.DragonMagicAndRelics;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.lwjgl.glfw.GLFW;

/**
 * Client-side initialization of the keybindings.
 * @author Joh0210
 */
@EventBusSubscriber(modid = DragonMagicAndRelics.MOD_ID, value = Dist.CLIENT)
public class KeybindInit {
    public KeybindInit() {
    }


    public static final KeyMapping USE_SPELL = new KeyMapping("dmnr.key.use_spell_storing_ring", GLFW.GLFW_KEY_R, "key.categories.mna");
    public static final KeyMapping TOGGLE_FLIGHT_KEY = new KeyMapping("dmnr.key.toggleflight", GLFW.GLFW_KEY_Y, "key.categories.mna");

    @SubscribeEvent
    public static void init(RegisterKeyMappingsEvent event) {
        event.register(USE_SPELL);
        event.register(TOGGLE_FLIGHT_KEY);
    }
}