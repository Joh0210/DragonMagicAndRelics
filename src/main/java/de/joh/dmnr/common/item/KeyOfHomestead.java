package de.joh.dmnr.common.item;

import com.mna.api.items.IRelic;
import com.mna.tools.TeleportHelper;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.joh.dmnr.common.init.DataComponentInit;
import de.joh.dmnr.common.init.ItemInit;
import de.joh.dmnr.common.util.CommonConfig;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * A key that allows the user to teleport to its spawn point/bad and back
 * @author Joh0210
 */
public class KeyOfHomestead extends Item implements IRelic {

    public KeyOfHomestead() {
        super(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
    }

    public static void onPlayerLeftClick(PlayerInteractEvent event){
        ItemStack heldItem = event.getEntity().getMainHandItem();

        if (heldItem.getItem() == ItemInit.KEY_OF_HOMESTEAD.get()) {
            KeyOfHomestead.cancelReset(heldItem);
        }
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
        return 90;
    }

    @Override
    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack stack, Level world, @NotNull LivingEntity user) {
        if(world.getServer() != null && stack != ItemStack.EMPTY) {
            if(!user.isShiftKeyDown()) {
                if(user instanceof Player player) {
                    if(!this.isTargetDimensionAllowed(player, stack)){
                        player.displayClientMessage(Component.translatable("item.dmnr.key_of_homestead.other_dimension"), true);
                        return super.finishUsingItem(stack, world, user);
                    }

                    if(this.targetsBack(stack)){
                        this.tpBack(player, stack);
                        this.removeBackV3(stack);
                    }
                    else {
                        this.saveBackV3(player, stack);
                        this.tpHome(player);
                    }

                    int cooldown = CommonConfig.KEY_OF_HOMESTEAD_COOLDOWN.get();
                    if(cooldown > 0){
                        player.getCooldowns().addCooldown(this, cooldown * 20);
                    }
                }
            }
        }

        return super.finishUsingItem(stack, world, user);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level world, @NotNull Player user, @NotNull InteractionHand hand) {
        InteractionResultHolder<ItemStack> ar = super.use(world, user, hand);
        ItemStack stack = user.getItemInHand(hand);
        if(stack != ItemStack.EMPTY) {
            if(user.isShiftKeyDown()) {
                if(this.targetsBack(stack)){
                    this.manuelReset(user, stack);
                }
                user.getCooldowns().addCooldown(this, 30);
                return ar;
            }
            else {
                KeyOfHomestead.cancelReset(stack);
            }
        }

        user.startUsingItem(hand);
        return ar;
    }

    @Override
    public boolean isFoil(@NotNull ItemStack pStack) {
        return targetsBack(pStack);
    }

    @Override
    public void onUseTick(Level pLevel, LivingEntity pLivingEntity, ItemStack pStack, int pRemainingUseDuration) {
        if(pLevel.isClientSide()) {
            for(int j = 0; j < 3; j++) {
                double i = Math.toRadians((pRemainingUseDuration * 4 + j*120)%360);
                pLevel.addParticle(
                        ParticleTypes.PORTAL,
                        pLivingEntity.getX() + Math.cos(i) * 2 ,
                        pLivingEntity.getY() + 1.1,
                        pLivingEntity.getZ() + Math.sin(i) * 2,
                        0,
                        0.25d,
                        0);
            }
        }

        super.onUseTick(pLevel, pLivingEntity, pStack, pRemainingUseDuration);
    }

    private void manuelReset(@NotNull Player user, @NotNull ItemStack stack) {
        if(stack.has(DataComponentInit.RESET_REQUESTED)){
            this.removeBackV3(stack);
            stack.remove(DataComponentInit.RESET_REQUESTED);
        }
        else {
            user.displayClientMessage(Component.translatable("item.dmnr.key_of_homestead.remove"),true);
            stack.set(DataComponentInit.RESET_REQUESTED, Unit.INSTANCE);
        }
    }

    private static void cancelReset(@NotNull ItemStack stack) {
        stack.remove(DataComponentInit.RESET_REQUESTED);
    }

    private boolean targetsBack(@NotNull ItemStack stack){
        return stack.has(DataComponentInit.RETURN_POINT);
    }

    /**
     * @return Can the key teleport the player to its target (the return point or the home of the player), or is the
     * target in another dimension although the config forbids it?
     */
    private boolean isTargetDimensionAllowed(@NotNull Player user, @NotNull ItemStack stack){
        if(CommonConfig.KEY_OF_HOMESTEAD_CROSS_DIMENSION.get()){
            return true;
        }

        ResourceKey<Level> currentDimension = user.level().dimension();
        ReturnPoint returnPoint = stack.get(DataComponentInit.RETURN_POINT);
        if(returnPoint != null){
            return returnPoint.dimension() == currentDimension;
        }
        return !(user instanceof ServerPlayer serverPlayer) || serverPlayer.getRespawnDimension() == currentDimension;
    }

    private void saveBackV3(@NotNull Player user, @NotNull ItemStack stack){
        stack.set(DataComponentInit.RETURN_POINT, new ReturnPoint(user.position(), user.level().dimension()));
    }

    private void removeBackV3(@NotNull ItemStack stack){
        stack.remove(DataComponentInit.RETURN_POINT);
    }


    private void tpBack(@NotNull Player user, @NotNull ItemStack stack) {
        ReturnPoint returnPoint = stack.get(DataComponentInit.RETURN_POINT);
        if(!user.level().isClientSide() && returnPoint != null){
            ResourceKey<Level> targetWorld = returnPoint.dimension();

            MinecraftServer server = user.getServer();
            if (server != null && server.getLevel(targetWorld) != null) {

                user.level().playSeededSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1F, 0.9F + (float)Math.random() * 0.2F, 0);
                TeleportHelper.teleportEntity(user, targetWorld, returnPoint.position());
                return;
            }
        }

        user.displayClientMessage(Component.translatable("item.dmnr.key_of_homestead.no_return"),true);
    }

    private void tpHome(@NotNull Player user) {
        ServerPlayer spe = (ServerPlayer)user;
        MinecraftServer server = user.level().getServer();
        if (!user.level().isClientSide() && server != null){
            BlockPos bedPos = spe.getRespawnPosition();
            if (bedPos == null) {
                ServerLevel level = server.getLevel(user.level().dimension());
                if(level != null){
                    bedPos = level.getSharedSpawnPos();
                }
            }

            if(bedPos != null){
                user.resetFallDistance();
                user.level().playSeededSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1F, 0.9F + (float)Math.random() * 0.2F, 0);
                TeleportHelper.teleportEntity(user, spe.getRespawnDimension(), new Vec3(bedPos.getX() + 0.5, bedPos.getY() + 1, bedPos.getZ() + 0.5));
                user.level().broadcastEntityEvent(spe, (byte)46);
            }
        }



    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, List<Component> tooltip, @NotNull TooltipFlag flagIn) {
        tooltip.add(Component.translatable("item.dmnr.key_of_homestead.lore").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  "));
        super.appendHoverText(stack, context, tooltip, flagIn);
    }

    /**
     * Position in a dimension the key returns to, stored in {@link DataComponentInit#RETURN_POINT}.
     */
    public record ReturnPoint(Vec3 position, ResourceKey<Level> dimension) {
        public static final Codec<ReturnPoint> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Vec3.CODEC.fieldOf("position").forGetter(ReturnPoint::position),
                Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(ReturnPoint::dimension)
        ).apply(instance, ReturnPoint::new));

        public static final StreamCodec<ByteBuf, ReturnPoint> STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);
    }
}
