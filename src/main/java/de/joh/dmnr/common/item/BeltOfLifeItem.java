package de.joh.dmnr.common.item;

import de.joh.dmnr.common.util.RLoc;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import de.joh.tnl.api.item.BaseDragonMagicItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

/**
 * Increases Max-HP of the user.
 * Increase is exponential to the level.
 * @author Joh0210
 */
public class BeltOfLifeItem extends BaseDragonMagicItem implements ICurioItem {
    private final AttributeModifier healthMod;
    private final AttributeModifier healthModDM;

    public BeltOfLifeItem(int level) {
        super(new Item.Properties().stacksTo(1));
        healthMod = new AttributeModifier(RLoc.create("health_belt_" + level), 5F * Math.pow(2, level-1), AttributeModifier.Operation.ADD_VALUE);
        healthModDM = new AttributeModifier(RLoc.create("health_belt_dm"), 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        ICurioItem.super.onEquip(slotContext, prevStack, stack);
        AttributeInstance healthAttribute = slotContext.entity().getAttribute(Attributes.MAX_HEALTH);
        if(healthAttribute != null && !healthAttribute.hasModifier(healthMod.id())) {
            healthAttribute.addTransientModifier(healthMod);
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.dmnr.belt_of_life.description").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  "));
        super.appendHoverText(stack, context, tooltip, flag);
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        ICurioItem.super.onUnequip(slotContext, newStack, stack);
        AttributeInstance healthAttribute = slotContext.entity().getAttribute(Attributes.MAX_HEALTH);
        if(healthAttribute != null) {
            healthAttribute.removeModifier(healthMod.id());
        }
    }

    @Override
    public void onDMEquip(ItemStack itemStack, Player entity) {
        AttributeInstance healthAttribute = entity.getAttribute(Attributes.MAX_HEALTH);
        if(healthAttribute != null && !healthAttribute.hasModifier(healthModDM.id())) {
            healthAttribute.addTransientModifier(healthModDM);
        }
    }

    @Override
    public void onDMDiscard(ItemStack itemStack, Player entity) {
        AttributeInstance healthAttribute = entity.getAttribute(Attributes.MAX_HEALTH);
        if(healthAttribute != null) {
            healthAttribute.removeModifier(healthModDM.id());
        }
    }

    @Override
    public String dragonMagicID() {
        return "item.dmnr.belt_of_life.dragonmagic";
    }

    @Override
    public boolean makesPiglinsNeutral(SlotContext slotContext, ItemStack stack) {
        return true;
    }
}
