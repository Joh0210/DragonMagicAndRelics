package de.joh.dmnr;

import com.mna.api.guidebook.RegisterGuidebooksEvent;
import com.mojang.logging.LogUtils;
import de.joh.dmnr.capabilities.dragonmagic.PlayerDragonMagicProvider;
import de.joh.dmnr.client.init.ContainerInit;
import de.joh.dmnr.common.dragonmagic.ExternalDragonMagicInit;
import de.joh.dmnr.common.init.*;
import de.joh.dmnr.common.init.DataComponentInit;
import de.joh.dmnr.common.item.material.ArmorMaterials;
import de.joh.dmnr.common.util.CommonConfig;
import de.joh.dmnr.common.util.RLoc;
import de.joh.dmnr.compat.ModCompat;
import de.joh.tnl.api.item.DragonMagicSources;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

/**
 * Main class of this mod, and initialization of some elements.
 * @author Joh0210
 */
@Mod(DragonMagicAndRelics.MOD_ID)
public class DragonMagicAndRelics {
    public static final String MOD_ID = "dmnr";
    public static DragonMagicAndRelics instance;
    public static final Logger LOGGER = LogUtils.getLogger();

    public DragonMagicAndRelics(IEventBus eventBus, ModContainer modContainer) {
        instance = this;

        CreativeModeTabInit.register(eventBus);
        ItemInit.register(eventBus);
        BlockInit.register(eventBus);
        EffectInit.register(eventBus);
        BlockEntitieInit.register(eventBus);
        ArmorMaterials.register(eventBus);
        DataComponentInit.register(eventBus);
        PlayerDragonMagicProvider.register(eventBus);
        ExternalDragonMagicInit.register(eventBus);
        DragonMagicSources.register(MOD_ID, CommonConfig.DRAGON_MAGIC_ENABLED::get);

        // Only on Client?
        ContainerInit.register(eventBus);

        eventBus.addListener(this::setup);

        ModCompat.init(eventBus, NeoForge.EVENT_BUS);

        modContainer.registerConfig(ModConfig.Type.COMMON, CommonConfig.SPEC, MOD_ID+"-common.toml");

        NeoForge.EVENT_BUS.register(this);
    }

    private void setup(final FMLCommonSetupEvent event){
        LOGGER.info(MOD_ID + ": init");
    }

    /**
     * Registration of the ingame guide. Called by the game itself.
     */
    @SubscribeEvent
    public void onRegisterGuidebooks(final RegisterGuidebooksEvent event) {
        event.getRegistry().addGuidebookPath(RLoc.create("guide/base"));
        // event.getRegistry().registerGuidebookCategory("dmnr_armorupgrades", RLoc.create("upgrade_seal_angel_flight"));
    }
}
