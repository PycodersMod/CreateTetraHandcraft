package com.pycoder.createtetrahandcraft.fluid;

import com.pycoder.createtetrahandcraft.mixin.InfusionGunInvoker;
import com.simibubi.create.content.fluids.transfer.GenericItemFilling;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;

/** Null recipe means a generic Forge container, not an unmatched input. */
public record Infusion(Recipe<?> recipe,int amount) {
    public static Infusion find(Level level, ItemStack input, FluidStack fluid) {
        if(fluid.isEmpty()) return null;
        var recipe=InfusionGunInvoker.cth$find(level,input,fluid);
        int amount;
        if(recipe!=null) {
            var ingredient=InfusionGunInvoker.cth$fluid(recipe);
            if(ingredient==null || !ingredient.test(fluid)) return null;
            amount=ingredient.getRequiredAmount();
        } else {
            if(!GenericItemFilling.canItemBeFilled(level,input)) return null;
            amount=GenericItemFilling.getRequiredAmountForItem(level,input,fluid);
        }
        return amount>0 && amount<=fluid.getAmount()?new Infusion(recipe,amount):null;
    }
}