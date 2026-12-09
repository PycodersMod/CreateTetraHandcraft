package com.pycoder.createtetrahandcraft.jei;

import com.pycoder.createtetrahandcraft.HandMadeStandaloneToolPolicy;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.constants.VanillaTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import java.util.List;

/** Hides the original Hand Made tools from JEI's ingredient list without touching recipes. */
@JeiPlugin
public final class HandMadeToolJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation("create_tetra_handcraft", "jei_plugin");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        List<ItemStack> tools = BuiltInRegistries.ITEM.stream()
                .filter(item -> HandMadeStandaloneToolPolicy.isDisabledStandaloneTool(BuiltInRegistries.ITEM.getKey(item)))
                .map(ItemStack::new)
                .toList();
        runtime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, tools);
    }
}
