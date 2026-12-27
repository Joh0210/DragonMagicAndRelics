package de.joh.dmnr.common.util;

import de.joh.dmnr.DragonMagicAndRelics;
import net.minecraft.resources.ResourceLocation;

/**
 * Creation of the ResourceLocations for this mod.
 * @author Joh0210
 */
public class RLoc
{
    public static ResourceLocation create(final String path) {
        return ResourceLocation.fromNamespaceAndPath(DragonMagicAndRelics.MOD_ID, path);
    }
}

