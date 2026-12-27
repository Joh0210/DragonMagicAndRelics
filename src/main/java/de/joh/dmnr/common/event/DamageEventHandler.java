package de.joh.dmnr.common.event;

import com.mna.api.entities.DamageHelper;
import de.joh.dmnr.common.dragonmagic.BattlemageAmuletDragonMagic;
import de.joh.dmnr.common.dragonmagic.EldritchOrbDragonMagic;
import de.joh.dmnr.common.dragonmagic.FortifyingAmuletDragonMagic;
import de.joh.dmnr.common.dragonmagic.RingOfBrittleBoneDragonMagic;
import de.joh.dmnr.common.dragonmagic.WardingAmuletDragonMagic;
import de.joh.dmnr.common.dragonmagic.WitherguardAmuletDragonMagic;
import de.joh.dmnr.common.effects.harmful.HellfireMobEffect;
import de.joh.dmnr.common.item.*;
import de.joh.dmnr.DragonMagicAndRelics;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/**
 * These event handlers take care of processing damage events.
 * Functions marked with @SubscribeEvent are called by the NeoForge event bus.
 * @author Joh0210
 */
@EventBusSubscriber(modid = DragonMagicAndRelics.MOD_ID)
public class DamageEventHandler {
    /**
     * Runs before the handlers of other mods, so they can still protect the entity.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntityInvulnerabilityCheck(EntityInvulnerabilityCheckEvent event) {
        HellfireMobEffect.handleFireImmunity(event);
    }

    /**
     * Runs before the other handlers (including those of Mana and Artifice) change the damage. Damage that Minecraft
     * ignores, because the entity was just hurt, is skipped.
     * <br> - Eldritch Orb (Dragon Magic)
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingHurtUnchanged(LivingIncomingDamageEvent event) {
        if (!DamageHelper.isOnHurtCooldown(event)) {
            EldritchOrbDragonMagic.eventHandleBoltDamage(event);
        }
    }

    /**
     * First processes everything that can prevent the damage, then everything that reacts to it or adjusts it. The latter
     * is skipped for damage that Minecraft ignores, because the entity was just hurt.
     */
    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        handleProtection(event);

        if (!event.isCanceled() && !DamageHelper.isOnHurtCooldown(event)) {
            handleDamage(event);
        }
    }

    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        FactionAmuletItem.eventHandlePeaceOffering(event);
    }

    /**
     * Processing of the projectile reflection, fire resistance, explosion resistance and kinetic resistance upgrades resistance through jumpboost.
     * @see AngelRingItem
     */
    private static void handleProtection(LivingIncomingDamageEvent event) {
        HellfireMobEffect.handleHellfire(event);
        if (VoidfeatherCharmItem.eventHandleVoidProtection(event)) {
            return;
        }

        if (FireResistanceBraceletItem.eventHandleFireAndExplosionProtection(event)) {
            return;
        }

        if (AngelRingItem.eventHandleKineticProtection(event)) {
            return;
        }

        if (OcelotCurioItem.eventHandleKineticProtection(event)) {
            return;
        }

        if (ProjectileReflectionRingItem.tryReflect(event)){
            return;
        }

        BraceletOfFriendshipItem.eventHandleProtectFriends(event);
    }

    /**
     * Casts a spell on the player or the source when the wearer of a Ring of Power or Ring of Ruling takes damage.
     * <br> - Amulet of the Battlemage (Dragon Magic)
     * <br> - Witherguard Amulet (Dragon Magic)
     */
    private static void handleDamage(LivingIncomingDamageEvent event) {
        RingOfPowerItem.eventHandleAttack(event);
        RingOfRulingItem.eventHandleDefense(event);
        RevengeCharmItem.handleRevengeCharm(event);
        FactionAmuletItem.eventHandleDeclarationOfWar(event);
        BattlemageAmuletDragonMagic.eventHandleMeleeDamage(event);
        WitherguardAmuletDragonMagic.eventHandleWitherAttacker(event);
    }

    /**
     * Runs before Mana and Artifice, which consumes the charge of its items in the same event.
     * <br> - Warding Amulet (Dragon Magic)
     * <br> - Ring of Brittle Bone (Dragon Magic)
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingDamage(LivingDamageEvent.Pre event) {
        WardingAmuletDragonMagic.eventHandleMagicProtection(event);
        RingOfBrittleBoneDragonMagic.eventHandleSoulsBefore(event);
    }

    /**
     * Runs after Mana and Artifice, to adjust what its items did.
     * <br> - Ring of Brittle Bone (Dragon Magic)
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingDamageAfterMna(LivingDamageEvent.Pre event) {
        RingOfBrittleBoneDragonMagic.eventHandleSoulsAfter(event);
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event){
        DragonTotemItem.eventHandleDragonDeath(event);
        DragonTotemItem.eventHandleCursedKill(event);
        DragonTotemItem.eventHandlePlayerDeath(event);
    }

    /**
     * Runs after Mana and Artifice, also when it has already saved the player, to adjust what its items did.
     * <br> - Fortifying Amulet (Dragon Magic)
     * <br> - Ring of Brittle Bone (Dragon Magic)
     */
    @SubscribeEvent(priority = EventPriority.LOW, receiveCanceled = true)
    public static void onLivingDeathAfterMna(LivingDeathEvent event){
        FortifyingAmuletDragonMagic.eventHandleCooldownReduction(event);
        RingOfBrittleBoneDragonMagic.eventHandleSoulsAfter(event);
    }
}
