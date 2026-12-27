package de.joh.dmnr.common.event;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.dragonmagic.AntidoteBraceletDragonMagic;
import de.joh.dmnr.common.dragonmagic.ArcaneCrownDragonMagic;
import de.joh.dmnr.common.dragonmagic.EldritchOrbDragonMagic;
import de.joh.dmnr.common.dragonmagic.EnderguardAmuletDragonMagic;
import de.joh.dmnr.common.item.*;
import de.joh.dmnr.common.effects.beneficial.ElytraMobEffect;
import de.joh.dmnr.common.item.WaterBraceletItem;
import de.joh.dmnr.common.util.FactionArmorColors;
import de.joh.dmnr.common.util.TimeAccelerationData;
import de.joh.dmnr.networking.ModMessages;
import de.joh.dmnr.networking.packet.ToggleWaterBraceletS2CPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.EnderManAngerEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * These event handlers take care of processing events which are on the server and client. (No damage events)
 * Functions marked with @SubscribeEvent are called by the NeoForge event bus.
 */
@EventBusSubscriber(modid = DragonMagicAndRelics.MOD_ID)
public class CommonEventHandler {
    @SubscribeEvent
    public static void onLivingJump(LivingEvent.LivingJumpEvent event) {
        OcelotCurioItem.ocelotJump(event);
    }

    /**
     * Ticks the blocks accelerated by Accelerate Time.
     * @see TimeAccelerationData
     */
    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            TimeAccelerationData.tick(level);
        }
    }

    /**
     * Causes DMArmor effects to be removed when armor is removed.
     */
    @SubscribeEvent
    public static void onLivingEquipmentChange(LivingEquipmentChangeEvent event){
        LivingEntity entity = event.getEntity();
        if(entity != null && event.getSlot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR){
            Item fromItem = event.getFrom().getItem();
            Item toItem = event.getTo().getItem();

            if(fromItem instanceof NightGogglesItem){
                ((NightGogglesItem)fromItem).onDiscard(entity);
            }

            if(fromItem instanceof DisappearingTiaraItem){
                ((DisappearingTiaraItem)fromItem).onDiscard(entity);
            }

            if(fromItem instanceof DragonMageArmorItem){
                ((DragonMageArmorItem)fromItem).onDiscard(event.getFrom(), entity);
            }
            if(toItem instanceof DragonMageArmorItem){
                ((DragonMageArmorItem)toItem).onEquip(event.getTo(), entity);
            }
            if(fromItem instanceof RuneArmorItem){
                ((RuneArmorItem)fromItem).onDiscard(event.getFrom(), entity);
            }
            if(toItem instanceof RuneArmorItem){
                ((RuneArmorItem)toItem).onEquip(event.getTo(), entity);
            }
        }
    }


    /**
     * If the player has the Elytra effect, he can fly through this event like with an Elytra.
     * @see ElytraMobEffect
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGlideTickStart(PlayerTickEvent.Pre event){
        ElytraMobEffect.eventHandleElytraFly(event);
    }

    /**
     * @see #onGlideTickStart(PlayerTickEvent.Pre)
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onGlideTickEnd(PlayerTickEvent.Post event){
        ElytraMobEffect.eventHandleElytraFly(event);
    }

    /**
     * - Antidote Bracelet (Dragon Magic)
     */
    @SubscribeEvent
    public static void onPlayerTickStart(PlayerTickEvent.Pre event){
        AntidoteBraceletDragonMagic.eventHandlePoisonConversion(event);
    }

    /**
     * - Arcane Crown (Dragon Magic)
     */
    @SubscribeEvent
    public static void onPlayerTickEnd(PlayerTickEvent.Post event){
        ArcaneCrownDragonMagic.eventHandleManaBoost(event);
    }

    @SubscribeEvent
    public static void onPlayerJoinWorld(EntityJoinLevelEvent event) {
        if(!event.getLevel().isClientSide()) {
            if(event.getEntity() instanceof ServerPlayer player) {
                // ModMessages.sendToPlayer(new ToggleMajorFireResS2CPacket((ArmorUpgradeHelper.getUpgradeLevel(player, ArmorUpgradeInit.MAJOR_FIRE_RESISTANCE)) >= 1), player);

                ModMessages.sendToPlayer(new ToggleWaterBraceletS2CPacket(CuriosApi.getCuriosInventory(player).map(curios -> curios.isEquipped(stack -> stack.getItem() instanceof WaterBraceletItem)).orElse(false)), player);
            }
        }
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        KeyOfHomestead.onPlayerLeftClick(event);
    }

    /**
     * - Eldritch Orb (Dragon Magic)
     */
    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        EldritchOrbDragonMagic.eventHandleAttack(event);
    }

    /**
     * Runs before Mana and Artifice, which consumes the charge of its items in the same event.
     * <br> - Enderguard Amulet (Dragon Magic)
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onExplosionStartBeforeMna(ExplosionEvent.Start event) {
        EnderguardAmuletDragonMagic.eventHandleRefill(event);
    }

    /**
     * - Enderguard Amulet (Dragon Magic)
     */
    @SubscribeEvent
    public static void onEnderManAnger(EnderManAngerEvent event) {
        EnderguardAmuletDragonMagic.eventHandleEnderManAnger(event);
    }

    /**
     * Loads the faction colors of the Dragon Mage Armor from the data packs.
     * @see FactionArmorColors
     */
    @SubscribeEvent
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(FactionArmorColors.INSTANCE);
    }
}
