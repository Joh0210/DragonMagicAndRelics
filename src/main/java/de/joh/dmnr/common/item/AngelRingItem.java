package de.joh.dmnr.common.item;

import com.mna.api.faction.IFaction;
import com.mna.api.items.IFactionSpecific;
import com.mna.api.items.TieredItem;
import com.mna.factions.Factions;
import de.joh.dmnr.common.init.EffectInit;
import de.joh.dmnr.common.init.ItemInit;
import de.joh.dmnr.common.util.RLoc;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.jetbrains.annotations.NotNull;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import javax.annotation.Nullable;
import java.util.List;

/**
 * This item allows a player to fly in creative mode or use the Elytra Fly.
 * <br> The wearer gets visible wings.
 * @author Joh0210
 */
public class AngelRingItem extends TieredItem implements ICurioItem, IFactionSpecific, IWingItem {
    private static final List<WingLayer> WINGS = List.of(new WingLayer(RLoc.create("textures/models/angel_ring_wing.png")));

    public AngelRingItem(Properties itemProperties) {
        super(itemProperties);
    }

    @Override
    public @NotNull List<WingLayer> getWingLayers(ItemStack stack) {
        return WINGS;
    }

    @Override
    public IFaction getFaction() {
        return  Factions.FEY;
    }

    @Override
    public boolean makesPiglinsNeutral(SlotContext slotContext, ItemStack stack){
        return true;
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        ICurioItem.super.onUnequip(slotContext, newStack, stack);
        if (slotContext.entity() instanceof Player player && player.hasEffect(EffectInit.ELYTRA)){
            player.removeEffect(EffectInit.ELYTRA);
        }
    }

    public static boolean eventHandleKineticProtection(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        if(event.getEntity() instanceof Player player){
            if((source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypes.FLY_INTO_WALL)) && CuriosApi.getCuriosInventory(player).flatMap(curios -> curios.findFirstCurio(ItemInit.ANGEL_RING.get())).isPresent()){
                event.setCanceled(true);
                return true;
            }
        }
        return false;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, List<Component> tooltip, @NotNull TooltipFlag flagIn) {
        tooltip.add(Component.translatable("tooltip.dmnr.angel_ring").withStyle(ChatFormatting.ITALIC).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("  "));
        super.appendHoverText(stack, context, tooltip, flagIn);
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        ICurioItem.super.curioTick(slotContext, stack);
        if (slotContext.entity() instanceof Player player){
            int level = 1;
            if(!player.hasEffect(EffectInit.ELYTRA) || player.getEffect(EffectInit.ELYTRA).getAmplifier() < (level)){
                player.addEffect(new MobEffectInstance(EffectInit.ELYTRA, -1, level, false, false, true));
            }
            else{
                player.getEffect(EffectInit.ELYTRA).update(new MobEffectInstance(EffectInit.ELYTRA, -1, level, false, false, true));
            }
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean isFoil(@Nullable ItemStack itemStack){
        return true;
    }
}