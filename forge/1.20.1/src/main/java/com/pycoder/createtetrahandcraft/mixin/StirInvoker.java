package com.pycoder.createtetrahandcraft.mixin;

import com.alben.createhandmade.item.StirringStaffItem;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value=StirringStaffItem.class,remap=false)
public interface StirInvoker {
    @Invoker(value="matchStaticFilters",remap=false)
    static boolean cth$matches(Recipe<?> recipe) { throw new AssertionError(); }
}