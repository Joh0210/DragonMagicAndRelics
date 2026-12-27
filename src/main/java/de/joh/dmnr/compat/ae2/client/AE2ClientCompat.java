package de.joh.dmnr.compat.ae2.client;

import appeng.client.gui.style.StyleManager;
import de.joh.dmnr.compat.ae2.AE2Init;
import de.joh.dmnr.compat.ae2.menu.AltarInterfaceMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.jetbrains.annotations.NotNull;

/**
 * Client-only part of the integration with Applied Energistics 2.
 * Only loaded on the physical client and only if AE2 is installed.
 * @author Joh0210
 */
public class AE2ClientCompat {
    public static void init(@NotNull IEventBus modBus) {
        modBus.addListener(AE2ClientCompat::onRegisterMenuScreens);
    }

    private static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(AE2Init.ALTAR_INTERFACE_MENU.get(), AE2ClientCompat::createAltarInterfaceScreen);
    }

    private static AltarInterfaceScreen createAltarInterfaceScreen(AltarInterfaceMenu menu, Inventory inventory, Component title) {
        return new AltarInterfaceScreen(menu, inventory, title, StyleManager.loadStyleDoc(AltarInterfaceScreen.STYLE));
    }
}
