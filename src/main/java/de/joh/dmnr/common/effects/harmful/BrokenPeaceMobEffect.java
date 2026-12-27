package de.joh.dmnr.common.effects.harmful;

import de.joh.dmnr.common.effects.beneficial.PeaceMobEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.common.EffectCure;
import org.jetbrains.annotations.NotNull;
import java.util.Set;

/**
 * If a player had the Peace effect and attacks a monster from another faction, the peace will be broken and they will attack normally again.
 * @see PeaceMobEffect
 * @author Joh0210
 */
public class BrokenPeaceMobEffect extends MobEffect {
    public BrokenPeaceMobEffect() {
        super(MobEffectCategory.HARMFUL, 9633792);
    }

    @Override
    public void fillEffectCures(@NotNull Set<EffectCure> cures, @NotNull MobEffectInstance effectInstance) {
        // Cannot be cured
    }
}
