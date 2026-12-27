package de.joh.dmnr.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.joh.dmnr.common.effects.harmful.HellfireMobEffect;
import de.joh.dmnr.common.init.EffectInit;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Makes {@link LivingEntity#hurt} ignore Fire Resistance while the entity has Hellfire. There is no event before this
 * check that could do it. The fire damage is converted by {@link HellfireMobEffect#handleHellfire} afterwards.
 * @author Joh0210
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityHellfireMixin {
    @ModifyExpressionValue(
            method = "hurt",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;hasEffect(Lnet/minecraft/core/Holder;)Z")
    )
    private boolean dmnr$ignoreFireResistance(boolean hasFireResistance) {
        return hasFireResistance && !((LivingEntity) (Object) this).hasEffect(EffectInit.HELLFIRE_EFFECT);
    }
}
