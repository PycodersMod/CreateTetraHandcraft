package com.pycoder.createtetrahandcraft.jei;


import mezz.jei.api.JeiPlugin;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.constants.VanillaTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

/** Keeps the native Hand Made materials and custom Tetra schematic scrolls searchable in JEI. */
@JeiPlugin
public final class HandMadeToolJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation("create_tetra_handcraft", "jei_plugin");
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        runtime.getIngredientManager().addIngredientsAtRuntime(
                VanillaTypes.ITEM_STACK, com.pycoder.createtetrahandcraft.client.ToolCatalog.entries());
    }
}
