package de.joh.dmnr.common.effects.harmful;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.common.EffectCure;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class SpellStoringCooldownMobEffect extends MobEffect {
    public SpellStoringCooldownMobEffect() {
        super(MobEffectCategory.HARMFUL, -2448096);
    }

    @Override
    public void fillEffectCures(@NotNull Set<EffectCure> cures, @NotNull MobEffectInstance effectInstance) {
        // Cannot be cured
    }
}