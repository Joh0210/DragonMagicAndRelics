package de.joh.dmnr.common.init;

import de.joh.dmnr.DragonMagicAndRelics;
import de.joh.dmnr.common.effects.beneficial.ElytraMobEffect;
import de.joh.dmnr.common.effects.beneficial.SorcerersPrideMobEffect;
import de.joh.dmnr.common.effects.beneficial.PeaceMobEffect;
import de.joh.dmnr.common.effects.harmful.BrokenPeaceMobEffect;
import de.joh.dmnr.common.effects.harmful.HellfireMobEffect;
import de.joh.dmnr.common.effects.harmful.SpellStoringCooldownMobEffect;
import de.joh.dmnr.common.effects.neutral.FlyDisabledMobEffect;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Inits of all mod effects.
 * Registration through DragonMagicAndRelics
 * @see DragonMagicAndRelics
 * @author Joh0210
 */
public class EffectInit {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, DragonMagicAndRelics.MOD_ID);

    //beneficial
    public static final DeferredHolder<MobEffect, MobEffect> ELYTRA = EFFECTS.register("elytra", ElytraMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> SORCERERS_PRIDE = EFFECTS.register("sorcerers_pride", SorcerersPrideMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> PEACE_EFFECT = EFFECTS.register("peace", PeaceMobEffect::new);

    //neutral
    public static final DeferredHolder<MobEffect, MobEffect> FLY_DISABLED = EFFECTS.register("fly_disabled", FlyDisabledMobEffect::new);

    //harmful
    public static final DeferredHolder<MobEffect, MobEffect> BROKEN_PEACE_EFFECT = EFFECTS.register("broken_peace", BrokenPeaceMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> HELLFIRE_EFFECT = EFFECTS.register("hellfire", HellfireMobEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> SPELL_STORING_COOLDOWN = EFFECTS.register("spell_storing_cooldown", SpellStoringCooldownMobEffect::new);

    public static void register(IEventBus eventBus){
        EFFECTS.register(eventBus);
    }

}
