package de.joh.dmnr.common.event;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.dragonmagic.AntidoteBraceletDragonMagic;
import de.joh.dmnr.common.dragonmagic.ArcaneCrownDragonMagic;
import de.joh.dmnr.common.dragonmagic.EldritchOrbDragonMagic;
import de.joh.dmnr.common.dragonmagic.EnderguardAmuletDragonMagic;
import de.joh.dmnr.common.item.*;
import de.joh.dmnr.common.effects.beneficial.ElytraMobEffect;
import de.joh.dmnr.common.init.ItemInit;
import de.joh.dmnr.common.util.CurioFamilies;
import de.joh.dmnr.common.util.FactionArmorColors;
import de.joh.dmnr.common.util.TimeAccelerationData;
import de.joh.dmnr.networking.ModMessages;
import de.joh.dmnr.networking.packet.ToggleWaterBraceletS2CPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.EnderManAngerEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.event.CurioEquipEvent;

/**
 * These event handlers take care of processing events which are on the server and client. (No damage events)
 * Functions marked with @SubscribeEvent are called by the forge event bus handler.
 */
@Mod.EventBusSubscriber(modid = DragonMagicAndRelics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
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
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level) {
            TimeAccelerationData.tick(level);
        }
    }

    /**
     * Causes DMArmor effects to be removed when armor is removed.
     */
    @SubscribeEvent
    public static void onLivingEquipmentChange(LivingEquipmentChangeEvent event){
        LivingEntity entity = event.getEntity();
        if(entity != null && event.getSlot().getType() == EquipmentSlot.Type.ARMOR){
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
    public static void onGlideTick(TickEvent.PlayerTickEvent event){
        ElytraMobEffect.eventHandleElytraFly(event);
    }

    /**
     * - Arcane Crown (Dragon Magic)
     * <br> - Antidote Bracelet (Dragon Magic)
     */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event){
        ArcaneCrownDragonMagic.eventHandleManaBoost(event);
        AntidoteBraceletDragonMagic.eventHandlePoisonConversion(event);
    }

    @SubscribeEvent
    public static void onPlayerJoinWorld(EntityJoinLevelEvent event) {
        if(!event.getLevel().isClientSide()) {
            if(event.getEntity() instanceof ServerPlayer player) {
                // ModMessages.sendToPlayer(new ToggleMajorFireResS2CPacket((ArmorUpgradeHelper.getUpgradeLevel(player, ArmorUpgradeInit.MAJOR_FIRE_RESISTANCE)) >= 1), player);

                ModMessages.sendToPlayer(new ToggleWaterBraceletS2CPacket(!CuriosApi.getCuriosHelper().findCurios(player, ItemInit.BRACELET_OF_WATER.get()).isEmpty() || !CuriosApi.getCuriosHelper().findCurios(player, ItemInit.BRACELET_OF_WATER_GREATER.get()).isEmpty()), player);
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
     * Only one curio of each family can be worn at a time.
     * @see CurioFamilies
     */
    @SubscribeEvent
    public static void onCurioEquip(CurioEquipEvent event) {
        CurioFamilies.eventHandleEquip(event);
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
