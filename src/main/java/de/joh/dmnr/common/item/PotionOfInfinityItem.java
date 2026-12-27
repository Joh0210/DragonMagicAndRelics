package de.joh.dmnr.common.item;

import com.mna.api.items.ITieredItem;
import com.mna.inventory.ItemInventoryBase;
import com.mna.items.base.ItemBagBase;
import com.mna.items.filters.ItemFilterGroup;
import de.joh.tnl.api.item.IDragonMagicItem;
import de.joh.dmnr.api.util.PotionFilter;
import de.joh.dmnr.client.gui.NamedPotionOfInfinity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Provides a way to infinitely drink a potion
 * @author Joh0210
 */
public class PotionOfInfinityItem extends ItemBagBase implements ITieredItem<PotionOfInfinityItem>, IDragonMagicItem {
    private int _tier = -1;

    public PotionOfInfinityItem() {
        super(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.dmnr.potion_of_infinity.description").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  "));
        this.tooltipAddition(tooltip);
        super.appendHoverText(stack, context, tooltip, flag);
    }

    @Override
    public String dragonMagicID() {
        return "item.dmnr.potion_of_infinity.dragonmagic";
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
        return 32;
    }

    @Override
    public @NotNull ItemStack finishUsingItem(@NotNull ItemStack itemstack, @NotNull Level world, @NotNull LivingEntity entity) {
        super.finishUsingItem(itemstack, world, entity);
        if (!world.isClientSide) {
            ItemInventoryBase inv = new ItemInventoryBase(itemstack);
            ItemStack potion = inv.getStackInSlot(0);
            if (potion.getItem() instanceof PotionItem) {
                for(MobEffectInstance mobEffectInstance : potion.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects()) {
                    if (mobEffectInstance.getEffect().value().isInstantenous()) {
                        mobEffectInstance.getEffect().value().applyInstantenousEffect(entity, entity, entity, mobEffectInstance.getAmplifier(), 1.0F);
                    } else {
                        entity.addEffect(new MobEffectInstance(mobEffectInstance));
                    }
                }
            }
        }
        if (entity instanceof Player) ((Player) entity).getCooldowns().addCooldown(this, hasDragonMagic(entity) ? 300 : 1200);

        itemstack.grow(1);
        return itemstack;
    }

    @Override
    public @NotNull SoundEvent getEatingSound() {
        return super.getDrinkingSound();
    }



    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level world, Player player, @NotNull InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (this.openGuiIfModifierPressed(itemstack, player, world)) {
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemstack);
        }

        player.startUsingItem(hand);
        return InteractionResultHolder.consume(itemstack);
    }

    public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
        return UseAnim.DRINK;
    }

    @Override
    public ItemFilterGroup filterGroup() {
        return PotionFilter.ANY_POTION;
    }

    @Override
    public MenuProvider getProvider(ItemStack itemStack) {
        return new NamedPotionOfInfinity(itemStack);
    }


    @Override
    public void setCachedTier(int tier) {
        this._tier = tier;
    }

    @Override
    public int getCachedTier() {
        return this._tier;
    }


    @Override
    public boolean isFoil(@NotNull ItemStack pStack) {
        return this.isEnabled() && this.hasDragonMagic();
    }
}

