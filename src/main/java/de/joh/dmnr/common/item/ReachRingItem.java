package de.joh.dmnr.common.item;

import de.joh.tnl.api.item.BaseDragonMagicItem;
import de.joh.dmnr.common.util.RLoc;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
 * Increases the Users Reach-Distance (for placing and attacking).
 * Higher Levels will add mor reach.
 * @author Joh0210
 */
public class ReachRingItem extends BaseDragonMagicItem implements ICurioItem {
    private final AttributeModifier reachMod;
    private final AttributeModifier reachModDM;

    public ReachRingItem(int level) {
        super(new Item.Properties().stacksTo(1));
        reachMod = new AttributeModifier(RLoc.create("reach_ring_" + level), level, AttributeModifier.Operation.ADD_VALUE);
        reachModDM = new AttributeModifier(RLoc.create("reach_ring_dm"), 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        ICurioItem.super.onEquip(slotContext, prevStack, stack);
        AttributeInstance blockReachAttribute = slotContext.entity().getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        if(blockReachAttribute != null && !blockReachAttribute.hasModifier(reachMod.id())) {
            blockReachAttribute.addTransientModifier(reachMod);
        }

        AttributeInstance entityReachAttribute = slotContext.entity().getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
        if(entityReachAttribute != null && !entityReachAttribute.hasModifier(reachMod.id())) {
            entityReachAttribute.addTransientModifier(reachMod);
        }
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        ICurioItem.super.onUnequip(slotContext, newStack, stack);
        AttributeInstance blockReachAttribute = slotContext.entity().getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        if(blockReachAttribute != null) {
            blockReachAttribute.removeModifier(reachMod.id());
        }

        AttributeInstance entityReachAttribute = slotContext.entity().getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
        if(entityReachAttribute != null) {
            entityReachAttribute.removeModifier(reachMod.id());
        }
    }

    @Override
    public void onDMEquip(ItemStack itemStack, Player entity) {
        AttributeInstance blockReachAttribute = entity.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        if(blockReachAttribute != null && !blockReachAttribute.hasModifier(reachModDM.id())) {
            blockReachAttribute.addTransientModifier(reachModDM);
        }

        AttributeInstance entityReachAttribute = entity.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
        if(entityReachAttribute != null && !entityReachAttribute.hasModifier(reachModDM.id())) {
            entityReachAttribute.addTransientModifier(reachModDM);
        }
    }

    @Override
    public void onDMDiscard(ItemStack itemStack, Player entity) {
        AttributeInstance blockReachAttribute = entity.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
        if(blockReachAttribute != null) {
            blockReachAttribute.removeModifier(reachModDM.id());
        }

        AttributeInstance entityReachAttribute = entity.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
        if(entityReachAttribute != null) {
            entityReachAttribute.removeModifier(reachModDM.id());
        }
    }

    @Override
    public String dragonMagicID() {
        return "item.dmnr.reach_ring.dragonmagic";
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        tooltip.add(Component.translatable("item.dmnr.reach_ring.description").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  "));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
