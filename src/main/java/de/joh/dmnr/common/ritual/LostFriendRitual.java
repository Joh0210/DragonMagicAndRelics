package de.joh.dmnr.common.ritual;

import com.mna.api.ManaAndArtificeMod;
import com.mna.api.rituals.IRitualContext;
import com.mna.api.rituals.RitualEffect;
import com.mna.api.sound.SFX;
import de.joh.dmnr.api.util.ModTags;
import de.joh.dmnr.common.util.LostFriendsData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * Ritual of the Lost Friend: revives the tamed animal of the caster that died most recently, or all of them if the
 * optional reagent ({@link #REVIVES_ALL}) is offered. The animals keep everything except their items.
 * @see LostFriendsData
 * @author Joh0210
 */
public class LostFriendRitual extends RitualEffect {
    public static final TagKey<Item> REVIVES_ALL = ItemTags.create(ModTags.Items.LOST_FRIEND_REVIVES_ALL);

    public static final TagKey<EntityType<?>> BLACKLIST = TagKey.create(Registries.ENTITY_TYPE, ModTags.EntityTypes.LOST_FRIEND_BLACKLIST);

    public LostFriendRitual(ResourceLocation ritualName) {
        super(ritualName);
    }

    public static void eventHandleDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level() instanceof ServerLevel level && isFriend(entity)) {
            LostFriendsData.get(level.getServer()).remember(((OwnableEntity) entity).getOwnerUUID(), entity);
        }
    }

    public static boolean isFriend(LivingEntity entity) {
        return entity instanceof Animal animal
                && entity instanceof OwnableEntity ownable
                && ownable.getOwnerUUID() != null
                && animal.getSpawnType() != MobSpawnType.MOB_SUMMONED
                && !ManaAndArtificeMod.getSummonHelper().checkIsSummon(entity)
                && !entity.getType().is(BLACKLIST);
    }

    @Override
    public Component canRitualStart(IRitualContext context) {
        return context.getLevel() instanceof ServerLevel level && !LostFriendsData.get(level.getServer()).hasFriends(context.getCaster().getUUID())
                ? noFriendMessage() : null;
    }

    @Override
    public boolean applyStartCheckInCreative() {
        return true;
    }

    @Override
    protected boolean applyRitualEffect(IRitualContext context) {
        Player caster = context.getCaster();
        if (caster == null || !(context.getLevel() instanceof ServerLevel level)) {
            return false;
        }

        boolean reviveAll = !context.getCollectedReagents(stack -> stack.is(REVIVES_ALL)).isEmpty();
        int radius = context.getRecipe().getLowerBound();
        int revived = LostFriendsData.get(level.getServer()).revive(caster.getUUID(), level, reviveAll ? Integer.MAX_VALUE : 1,
                friend -> spawn(level, friend, context.getCenter(), reviveAll ? radius : 0));

        if (revived == 0) {
            caster.sendSystemMessage(noFriendMessage());
            return false;
        }
        level.playSound(null, context.getCenter(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.5F, 1.2F);
        return true;
    }

    private static boolean spawn(ServerLevel level, Entity friend, BlockPos center, int radius) {
        Vec3 position = Vec3.atBottomCenterOf(center);
        RandomSource random = level.random;
        for (int attempt = 0; radius > 0 && attempt < 10; attempt++) {
            Vec3 candidate = position.add(random.nextInt(-radius, radius + 1), 0, random.nextInt(-radius, radius + 1));
            if (level.noCollision(friend.getType().getSpawnAABB(candidate.x, candidate.y, candidate.z))
                    && !level.noCollision(friend.getType().getSpawnAABB(candidate.x, candidate.y - 1, candidate.z))) {
                position = candidate;
                break;
            }
        }

        friend.moveTo(position.x, position.y, position.z, friend.getYRot(), 0.0F);
        if (!level.addFreshEntity(friend)) {
            return false;
        }
        level.sendParticles(ParticleTypes.HEART, position.x, position.y + friend.getBbHeight(), position.z, 7, 0.5, 0.3, 0.5, 0.0);
        return true;
    }

    private static Component noFriendMessage() {
        return Component.translatable("dmnr.ritual.output.lost_friend.no_friend.error");
    }

    @Override
    protected int getApplicationTicks(IRitualContext context) {
        return 0;
    }

    @Override
    public SoundEvent getLoopSound(IRitualContext context) {
        return SFX.Loops.ARCANE.get();
    }

    @Override
    public boolean spawnRitualParticles(IRitualContext context) {
        Level level = context.getLevel();
        if (level.random.nextInt(5) == 0) {
            int radius = context.getRecipe().getLowerBound();
            Vec3 center = Vec3.atBottomCenterOf(context.getCenter());
            level.addParticle(ParticleTypes.HEART, center.x + (level.random.nextDouble() * 2 - 1) * radius, center.y + 0.5 + level.random.nextDouble(),
                    center.z + (level.random.nextDouble() * 2 - 1) * radius, 0, 0, 0);
        }
        return false;
    }
}
