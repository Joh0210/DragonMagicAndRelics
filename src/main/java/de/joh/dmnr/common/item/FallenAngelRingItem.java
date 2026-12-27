package de.joh.dmnr.common.item;

import com.mna.api.faction.IFaction;
import com.mna.api.items.IFactionSpecific;
import com.mna.api.items.TieredItem;
import com.mna.factions.Factions;
import de.joh.dmnr.common.util.RLoc;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The wearer gets visible wings.
 * @author Joh0210
 */
public class FallenAngelRingItem extends TieredItem implements ICurioItem, IFactionSpecific, IWingItem {
    private static final List<WingLayer> WINGS = List.of(new WingLayer(RLoc.create("textures/models/fallen_angel_ring_wing.png")));

    public FallenAngelRingItem(Properties itemProperties) {
        super(itemProperties);
    }

    @Override
    public @NotNull List<WingLayer> getWingLayers(ItemStack stack) {
        return WINGS;
    }

    @Override
    public IFaction getFaction() {
        return Factions.UNDEAD;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, List<Component> tooltip, @NotNull TooltipFlag flagIn) {
        tooltip.add(Component.translatable("tooltip.dmnr.fallen_angel_ring").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  "));
        super.appendHoverText(stack, context, tooltip, flagIn);
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        slotContext.entity().getPersistentData().putBoolean("bone_armor_set_bonus", true);
        ICurioItem.super.onEquip(slotContext, newStack, stack);
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        slotContext.entity().getPersistentData().putBoolean("bone_armor_set_bonus", false);
        ICurioItem.super.onUnequip(slotContext, newStack, stack);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean isFoil(@Nullable ItemStack itemStack){
        return true;
    }
}
