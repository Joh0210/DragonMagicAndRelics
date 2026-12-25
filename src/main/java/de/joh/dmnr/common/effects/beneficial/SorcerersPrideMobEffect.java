package de.joh.dmnr.common.effects.beneficial;

import com.mna.api.events.SpellCastEvent;
import com.mna.api.spells.attributes.Attribute;
import com.mna.api.spells.base.IModifiedSpellPart;
import de.joh.dmnr.common.init.EffectInit;
import de.joh.dmnr.common.util.CommonConfig;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * This Effect Boosts the Spells of the user.
 * Boosts per Level (default values, see {@link CommonConfig}):
 * <br> - MAGNITUDE +0.5
 * <br> - DAMAGE    +3
 * <br> - DURATION: +30%
 * @author Joh0210
 */
public class SorcerersPrideMobEffect extends MobEffect {
    public SorcerersPrideMobEffect() {
        super(MobEffectCategory.BENEFICIAL, -2448096);
    }

    public static void spellBoost(SpellCastEvent event) {
        LivingEntity caster = event.getSource().getCaster();
        if (caster != null) {
            int level = caster.hasEffect(EffectInit.SORCERERS_PRIDE.get()) ? caster.getEffect(EffectInit.SORCERERS_PRIDE.get()).getAmplifier() + 1 : 0;
            if (level > 0 && event.getSpell().getShape() != null) {
                boost(event.getSpell().getShape(), level);
                event.getSpell().getComponents().forEach(component -> boost(component, level));
            }
        }
    }

    private static void boost(IModifiedSpellPart<?> part, int level) {
        for (Attribute attribute : part.getContainedAttributes()) {
            if (attribute == Attribute.MAGNITUDE) {
                part.setValue(attribute, part.getValue(attribute) + getMagnitudeBoost(level));
            } else if (attribute == Attribute.DAMAGE) {
                part.setValue(attribute, part.getValue(attribute) + getDamageBoost(level));
            } else if (attribute == Attribute.DURATION) {
                part.setValue(attribute, part.getValue(attribute) * (1 + getDurationBoost(level) / 100.0f));
            }
        }
    }

    /**
     * @param level Level of the effect (amplifier + 1)
     * @return Magnitude added to every spell part, rounded
     */
    public static int getMagnitudeBoost(int level) {
        return (int) Math.round(level * CommonConfig.SORCERERS_PRIDE_MAGNITUDE.get());
    }

    /**
     * @param level Level of the effect (amplifier + 1)
     * @return Damage added to every spell part
     */
    public static float getDamageBoost(int level) {
        return (float) (level * CommonConfig.SORCERERS_PRIDE_DAMAGE.get());
    }

    /**
     * @param level Level of the effect (amplifier + 1)
     * @return Percentage by which the duration of every spell part is increased
     */
    public static int getDurationBoost(int level) {
        return level * CommonConfig.SORCERERS_PRIDE_DURATION.get();
    }
}
