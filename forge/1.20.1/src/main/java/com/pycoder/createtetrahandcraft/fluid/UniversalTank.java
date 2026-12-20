package com.pycoder.createtetrahandcraft.fluid;

import com.pycoder.createtetrahandcraft.item.*;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.templates.FluidTank;

/** A transaction-local view; previews never mutate the source stack. */
public final class UniversalTank extends FluidTank {
    private static final String KEY="cth_fluid";
    private final ItemStack tool;

    public UniversalTank(ItemStack tool,ToolProfile profile) {
        super(profile.head("infusion_gun").capacity());
        this.tool=tool;
        var tag=tool.getTag();
        if(tag!=null && tag.contains(KEY)) {
            var stored=FluidStack.loadFluidStackFromNBT(tag.getCompound(KEY));
            int retained=TransferMath.retained(stored.getAmount(),getCapacity());
            if(retained>0) {
                stored.setAmount(retained);
                setFluid(stored);
            }
        }
    }

    public void commit() {
        if(isEmpty()) tool.removeTagKey(KEY);
        else tool.getOrCreateTag().put(KEY,writeToNBT(new net.minecraft.nbt.CompoundTag()));
    }

    public static void clamp(ItemStack tool) {
        var tag=tool.getTag();
        if(tag==null || !tag.contains(KEY)) return;
        var tank=new UniversalTank(tool,ToolProfile.read(tool,false));
        if(tag.getCompound(KEY).getInt("Amount")!=tank.getFluidAmount()) tank.commit();
    }
}