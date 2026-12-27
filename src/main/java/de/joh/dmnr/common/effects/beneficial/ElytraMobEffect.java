package de.joh.dmnr.common.effects.beneficial;

import com.mna.ManaAndArtifice;
import com.mna.api.particles.MAParticleType;
import com.mna.api.particles.ParticleInit;
import de.joh.dmnr.common.util.CommonConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import com.illusivesoulworks.caelus.api.CaelusApi;
import com.mna.effects.interfaces.IEntityAttributeEffect;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * This effect gives an elytra fly.
 * <br>Level 0: Default elytra fly.
 * <br>Level 1: With speed boost and creative fly, but mana consumption.
 * <br>Level 2: With speed boost, creative fly and no mana consumption.
 * <br>This effect takes into account the speed or slow effect.
 * todo: refactor
 * @author Joh0210
 */
public class ElytraMobEffect extends MobEffect implements IEntityAttributeEffect {
    public ElytraMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int pDuration, int pAmplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(@NotNull LivingEntity livingEntity, int amplifier) {
        if(livingEntity instanceof Player player) {
            if (!player.hasEffect(de.joh.dmnr.common.init.EffectInit.FLY_DISABLED) && amplifier>= 1) {
                ManaAndArtifice.instance.proxy.setFlightEnabled(player, true);
                if (!player.isCreative() && !player.isSpectator()) {
                    ManaAndArtifice.instance.proxy.setFlySpeed(player, Math.max((amplifier + 1-1) * CommonConfig.getFlySpeedPerLevel(player), 0.05f));
                } else {
                    ManaAndArtifice.instance.proxy.setFlySpeed(player, 0.05f);
                }


                if (player.isFallFlying()) {
                    Vec3 look = player.getLookAngle();
                    Vec3 pos;
                    float maxLength;
                    double lookScale;
                    Vec3 scaled_look;
                    if (!player.isShiftKeyDown()) {
                        pos = player.getDeltaMovement();

                        // effect Level * (Speed_Attribute * ConfigValue) * Config Value adjustment for Elytra-Flight
                        float speedboost = (amplifier + 1-1) * CommonConfig.getFlySpeedPerLevel(player) * 45;

                        maxLength = Math.max(1.75F * speedboost, 0.5F);
                        lookScale = Math.max(0.06D * speedboost, 0.02D);

                        scaled_look = look.scale(lookScale);
                        pos = pos.add(scaled_look);
                        if (pos.length() > (double) maxLength) {
                            pos = pos.scale((double) maxLength / pos.length());
                        }
                        player.setDeltaMovement(pos);
                    } else {
                        pos = player.getDeltaMovement();
                        maxLength = 0.1F;
                        lookScale = -0.01D;
                        scaled_look = look.scale(lookScale);
                        pos = pos.add(scaled_look);
                        if (pos.length() < (double) maxLength) {
                            pos = pos.scale((double) maxLength / pos.length());
                        }
                        player.setDeltaMovement(pos);
                    }

                    if (player.level().isClientSide) {
                        pos = player.position().add(look.scale(3.0D));
                        for (int i = 0; i < 5; ++i) {
                            player.level().addParticle((new MAParticleType(ParticleInit.AIR_VELOCITY.get())).setScale(0.2F).setColor(10, 10, 10), pos.x - 0.5D + Math.random(), pos.y - 0.5D + Math.random(), pos.z - 0.5D + Math.random(), -look.x, -look.y, -look.z);
                        }
                    }
                }
            }
        }
        return true;
    }

    @Override
    public void removeAttributeModifiers(@NotNull LivingEntity living, @NotNull AttributeMap attributemods, int p_111187_3_) {
        super.removeAttributeModifiers(attributemods);
        if (living instanceof ServerPlayer) {
            ManaAndArtifice.instance.proxy.setFlightEnabled((ServerPlayer)living, false);
        } else if (living instanceof Player && living.level().isClientSide) {
            ManaAndArtifice.instance.proxy.setFlySpeed((Player)living, 0.05F);
        }
    }

    /**
     * If the player has the Elytra effect, they can fly through this event like with an Elytra.
     */
    public static void eventHandleElytraFly(PlayerTickEvent event){
        if(event.getEntity().hasEffect(de.joh.dmnr.common.init.EffectInit.ELYTRA)
                && !event.getEntity().hasEffect(de.joh.dmnr.common.init.EffectInit.FLY_DISABLED)) {
            AttributeInstance attributeInstance = event.getEntity().getAttribute(CaelusApi.getInstance().getFallFlyingAttribute());
            if(attributeInstance != null && !attributeInstance.hasModifier(CaelusApi.getInstance().getElytraModifier().id()))
                attributeInstance.addTransientModifier(CaelusApi.getInstance().getElytraModifier());
        }
    }
}
