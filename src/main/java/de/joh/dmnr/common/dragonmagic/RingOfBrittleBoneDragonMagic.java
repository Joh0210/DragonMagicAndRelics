package de.joh.dmnr.common.dragonmagic;

import com.mna.api.capabilities.IPlayerMagic;
import com.mna.api.capabilities.resource.CastingResourceIDs;
import com.mna.api.capabilities.resource.ICastingResource;
import com.mna.capabilities.playerdata.magic.PlayerMagicProvider;
import com.mna.items.ItemInit;
import de.joh.dmnr.common.util.CommonConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/**
 * Dragon Magic of the Ring of Brittle Bone of Mana and Artifice, which multiplies the souls its Undead wearer gains by
 * 2.25 for 3.5 charge.
 * <br> Dragon Magic: the wearer gains the percentage set in {@link CommonConfig#BRITTLE_BONE_RING_DM_SOUL_BONUS} of
 * these souls once more (100% by default, i.e. twice as many). Mana and Artifice grants the souls without an event of
 * its own, inside LivingDeathEvent (kills) and LivingDamageEvent.Pre (life drain of the Witherbone Armor). So the souls
 * of the attacker are measured before and after Mana and Artifice handles these events.
 * @author Joh0210
 */
public class RingOfBrittleBoneDragonMagic extends ExternalDragonMagic {
    private static final float CHARGE_PER_USE = 3.5f;
    private static final Map<LivingDamageEvent.Pre, Float> SOULS_BEFORE_DAMAGE = new IdentityHashMap<>();
    /**
     * Souls of the attacker after the damage, by the damaged entity.
     */
    private static final Map<LivingEntity, Measurement> SOULS_BEFORE_DEATH = new WeakHashMap<>();

    /**
     * @param gameTime an entity dies in the same tick as it takes the lethal damage, older measurements are outdated
     */
    private record Measurement(long gameTime, float souls) {
    }

    public RingOfBrittleBoneDragonMagic() {
        super(ResourceLocation.fromNamespaceAndPath("mna", "bone_ring"));
    }

    /**
     * Must run before Mana and Artifice, which consumes the charge of the ring in the same event.
     */
    public static void eventHandleSoulsBefore(LivingDamageEvent.Pre event) {
        measure(event.getSource()).ifPresent(souls -> SOULS_BEFORE_DAMAGE.put(event, souls));
    }

    /**
     * Must run after Mana and Artifice, so no measurement is left behind. Also measures the souls for the death of the
     * entity: Mana and Artifice grants them with the highest priority in LivingDeathEvent, so it is too late there.
     */
    public static void eventHandleSoulsAfter(LivingDamageEvent.Pre event) {
        grantBonus(SOULS_BEFORE_DAMAGE.remove(event), event.getSource());

        LivingEntity target = event.getEntity();
        SOULS_BEFORE_DEATH.remove(target);
        measure(event.getSource()).ifPresent(souls -> SOULS_BEFORE_DEATH.put(target, new Measurement(target.level().getGameTime(), souls)));
    }

    /**
     * Must run after Mana and Artifice, also for canceled events, so no measurement is left behind.
     */
    public static void eventHandleSoulsAfter(LivingDeathEvent event) {
        Measurement before = SOULS_BEFORE_DEATH.remove(event.getEntity());
        if (before != null && before.gameTime() == event.getEntity().level().getGameTime()) {
            grantBonus(before.souls(), event.getSource());
        }
    }

    private static Optional<Float> measure(DamageSource source) {
        if (source.getEntity() instanceof Player player
                && !player.level().isClientSide()
                && ItemInit.BONE_RING.get().isEquippedAndHasMana(player, CHARGE_PER_USE, false)
                && ExternalDragonMagicInit.RING_OF_BRITTLE_BONE.hasDragonMagic(player)) {
            return getSouls(player).map(ICastingResource::getAmount);
        }
        return Optional.empty();
    }

    private static void grantBonus(@Nullable Float before, DamageSource source) {
        if (before != null && source.getEntity() instanceof Player player) {
            getSouls(player).ifPresent(souls -> {
                float gained = souls.getAmount() - before;
                if (gained > 0) {
                    souls.restore(gained * CommonConfig.BRITTLE_BONE_RING_DM_SOUL_BONUS.get() / 100f);
                    souls.setNeedsSync();
                }
            });
        }
    }

    private static Optional<ICastingResource> getSouls(Player player) {
        return player.getExistingData(PlayerMagicProvider.MAGIC)
                .map(IPlayerMagic::getCastingResource)
                .filter(resource -> CastingResourceIDs.SOULS.equals(resource.getRegistryName()));
    }
}
