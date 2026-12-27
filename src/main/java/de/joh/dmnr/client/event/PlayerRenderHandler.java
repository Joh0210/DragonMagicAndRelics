package de.joh.dmnr.client.event;

import com.mojang.blaze3d.systems.RenderSystem;
import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.capabilities.client.ClientPlayerDragonMagic;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/**
 * This class overhauls the player renderer
 */
@EventBusSubscriber(modid = DragonMagicAndRelics.MOD_ID, value = Dist.CLIENT)
public class PlayerRenderHandler {
    private static final float FOG_AMOUNT = 0.0F;

    @SubscribeEvent
    public static void onRenderOverlay(RenderBlockScreenEffectEvent event) {
        if (event.getBlockState().getBlock() == Blocks.FIRE) {
            if (ClientPlayerDragonMagic.hasMajorFireResistance()) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onFogRenderEvent(ViewportEvent.RenderFog event) {
        if (event.getCamera().getFluidInCamera() == FogType.LAVA && ClientPlayerDragonMagic.hasMajorFireResistance()) {
            event.setNearPlaneDistance(-8.0F);
            event.setFarPlaneDistance(192.0F);
            event.setCanceled(true);
        }

        if (event.getCamera().getFluidInCamera() == FogType.WATER && ClientPlayerDragonMagic.hasWaterBracelet()) {
            event.setNearPlaneDistance(-8.0F);
            event.setFarPlaneDistance(192.0F);
            event.setCanceled(true);
        }

        if (FOG_AMOUNT > 0.0F) {
            float f1 = Mth.lerp(Math.min(1.0F, FOG_AMOUNT), event.getFarPlaneDistance(), 5.0F);
            float f2 = 0.0F;
            float f3 = f1 * 0.8F;
            RenderSystem.setShaderFogStart(f2);
            RenderSystem.setShaderFogEnd(f3);
        }
    }
}
