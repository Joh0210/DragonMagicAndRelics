package de.joh.dmnr.compat.create;

import com.mna.api.guidebook.RegisterGuidebooksEvent;
import de.joh.dmnr.common.init.CreativeModeTabInit;
import de.joh.dmnr.common.util.RLoc;
import de.joh.dmnr.compat.CompatModule;
import de.joh.dmnr.compat.create.client.CreateClientCompat;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.NotNull;

/**
 * Integration with Create. Only loaded if Create is installed, so classes of Create
 * ({@code com.simibubi.create.*}) and of its libraries Catnip and Flywheel may be referenced here and in the classes
 * of this package.
 * <p>
 * Adds the spell component {@link de.joh.dmnr.compat.create.spell.SpectralMotorComponent}, which conjures a temporary
 * {@link de.joh.dmnr.compat.create.block.SpectralMotorBlock}, and the permanent {@link de.joh.dmnr.compat.create.block.EngineBlock}s
 * (Arcane Engine and Brimstone Engine).
 * @author Joh0210
 */
public class CreateCompat implements CompatModule {
    @Override
    public void init(@NotNull IEventBus modBus, @NotNull IEventBus forgeBus) {
        CreateInit.register(modBus);
        modBus.addListener(CreateCompat::onBuildCreativeModeTabContents);
        forgeBus.addListener(CreateCompat::onRegisterGuidebooks);

        if (FMLEnvironment.dist.isClient()) {
            CreateClientCompat.init(modBus);
        }
    }

    /**
     * The entries about the content of this integration, which only exist with Create, are kept apart from the base
     * guide ({@code assets/dmnr/guide/create}).
     */
    private static void onRegisterGuidebooks(RegisterGuidebooksEvent event) {
        event.getRegistry().addGuidebookPath(RLoc.create("guide/create"));
    }

    private static void onBuildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(CreativeModeTabInit.DMNR_TAB.getKey())) {
            event.accept(CreateInit.ARCANE_ENGINE_ITEM.get());
            event.accept(CreateInit.BRIMSTONE_ENGINE_ITEM.get());
        }
    }
}
