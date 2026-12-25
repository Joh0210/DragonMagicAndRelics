package de.joh.dmnr.common.item;

import com.mna.api.entities.DamageHelper;
import de.joh.dmnr.common.util.CommonConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import static de.joh.dmnr.common.spell.component.ForceDamageComponent.getRevengeDamage;

/**
 * RevengeCharmItem that reflects a portion of the damage, which is set in the {@link CommonConfig}
 * @author Joh0210
 */
public class ForceRevengeCharmItem extends RevengeCharmItem {
    public ForceRevengeCharmItem(int level) {
        super(level, 10);
    }

    @Override
    public void revenge(Player revengeSource, LivingEntity revengeTarget, float damage) {
        int percentage = this.level >= 2 ? CommonConfig.REVENGE_CHARM_REFLECT_MAJOR_DAMAGE.get() : CommonConfig.REVENGE_CHARM_REFLECT_DAMAGE.get();
        float revengeDamage = damage * percentage / 100.0f;
        if(this.hasDragonMagic(revengeSource)){
            revengeDamage *= 1.0f + CommonConfig.REVENGE_CHARM_REFLECT_DM_BONUS.get() / 100.0f;
        }
        if(revengeDamage >= 1.0f){
            revengeTarget.hurt(DamageHelper.createSourcedType(getRevengeDamage(), revengeSource.level().registryAccess(), revengeSource), revengeDamage);
        }
    }

    @Override
    public String dragonMagicID() {
        return "item.dmnr.revenge_charm_reflect.dragonmagic";
    }
}
