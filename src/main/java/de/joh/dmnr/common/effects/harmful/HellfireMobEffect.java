package de.joh.dmnr.common.effects.harmful;

import com.mna.api.entities.DamageHelper;
import de.joh.dmnr.common.init.EffectInit;
import de.joh.dmnr.common.util.RLoc;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Converts fire-dmg into magical dmg, ignoring resistances.
 * <br>Minecraft drops fire damage against fire immune entities and entities with Fire Resistance before
 * {@link LivingIncomingDamageEvent}, so both have to let it through first: see {@link #handleFireImmunity} and
 * {@link de.joh.dmnr.mixin.LivingEntityHellfireMixin}.
 * @see de.joh.dmnr.common.item.AmuletOfHellfire
 * @author Joh0210
 */
public class HellfireMobEffect extends MobEffect {
    public HellfireMobEffect() {
        super(MobEffectCategory.HARMFUL, 0x2FBC37);
    }

    public static ResourceKey<DamageType> getHellfireDamage(){
        return ResourceKey.create(Registries.DAMAGE_TYPE, RLoc.create("spell_hellfire"));
    }

    /**
     * Lets fire damage through to fire immune entities with Hellfire, {@link #handleHellfire} converts it afterwards.
     */
    public static void handleFireImmunity(EntityInvulnerabilityCheckEvent event){
        if(event.getSource().is(DamageTypeTags.IS_FIRE)
                && event.getEntity() instanceof LivingEntity targetEntity
                && targetEntity.fireImmune()
                && !targetEntity.isInvulnerable()
                && targetEntity.hasEffect(EffectInit.HELLFIRE_EFFECT)){
            event.setInvulnerable(false);
        }
    }

    /**
     * The fire damage of a player is already scaled with the difficulty here, so the damage type of Hellfire must not
     * scale it again.
     */
    public static void handleHellfire(LivingIncomingDamageEvent event){
        LivingEntity targetEntity = event.getEntity();
        if(event.getSource().is(DamageTypeTags.IS_FIRE) && targetEntity.hasEffect(EffectInit.HELLFIRE_EFFECT)){

            float amount = event.getAmount()* 2;

            event.setCanceled(true);
            targetEntity.hurt(DamageHelper.createSourcedType(getHellfireDamage(), targetEntity.level().registryAccess(), event.getSource().getEntity()), amount);
        }
    }
}
