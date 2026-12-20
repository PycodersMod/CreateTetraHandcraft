package com.pycoder.createtetrahandcraft.mixin;

import com.alben.createhandmade.item.PressHammerItem;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value=PressHammerItem.class,remap=false)
public interface PressInvoker {
    @Invoker(value="matchStaticFilters",remap=false)
    static boolean cth$matches(Recipe<?> recipe) { throw new AssertionError(); }
}