package de.joh.dmnr.common.item;

import com.mna.api.items.IFactionSpecific;
import com.mna.api.items.ITieredItem;
import de.joh.dmnr.common.item.material.ArmorMaterials;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;
import java.util.function.Consumer;

/**
 * Grants the User Night Vision and prevents Blindness and Confusion
 * <br>When unequiped will Confuse the user for a few seconds
 * @author Joh0210
 */

public class NightGogglesItem extends ArmorItem implements ITieredItem<NightGogglesItem>, IFactionSpecific, ICurioItem {
    private int tier = -1;
    public NightGogglesItem() {
        super(ArmorMaterials.NIGHT_GOGGLES_MATERIAL, Type.HELMET, new Item.Properties().durability(Type.HELMET.getDurability(ArmorMaterials.NIGHT_GOGGLES_DURABILITY)));
    }

    public void tick(LivingEntity livingEntity) {
        MobEffectInstance vision = livingEntity.getEffect(MobEffects.NIGHT_VISION);
        if(vision == null) {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false));
        }
        livingEntity.removeEffect(MobEffects.BLINDNESS);
        livingEntity.removeEffect(MobEffects.CONFUSION);
    }

    public void unequip(LivingEntity livingEntity) {
        livingEntity.removeEffect(MobEffects.NIGHT_VISION);

        MobEffectInstance vision = livingEntity.getEffect(MobEffects.CONFUSION);
        if(vision == null) {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0, false, false));
        }
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        ICurioItem.super.onUnequip(slotContext, newStack, stack);
        this.unequip(slotContext.entity());
    }

    public void onDiscard(LivingEntity entity) {
        this.unequip(entity);
    }

    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if(entity instanceof Player player && player.getItemBySlot(this.getEquipmentSlot()) == stack) {
            this.tick(player);
        }
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        ICurioItem.super.curioTick(slotContext, stack);
        this.tick(slotContext.entity());
    }

    @Override
    public void setCachedTier(int tier) {
        this.tier = tier;
    }

    @Override
    public int getCachedTier() {
        return tier;
    }

    /**
     * Crown does not break
     */
    @Override
    public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, @Nullable T entity, Consumer<Item> onBroken) {
        return super.damageItem(stack, 0, entity, onBroken);
    }

    @Override
    public boolean makesPiglinsNeutral(SlotContext slotContext, ItemStack stack) {
        return true;
    }

    @Override
    public boolean makesPiglinsNeutral(ItemStack stack, LivingEntity wearer) {
        return true;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.dmnr.night_goggles.description").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}


