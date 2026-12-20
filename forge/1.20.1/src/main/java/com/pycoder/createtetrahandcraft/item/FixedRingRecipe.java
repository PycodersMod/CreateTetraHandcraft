package com.pycoder.createtetrahandcraft.item;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.pycoder.createtetrahandcraft.CreateTetraHandcraftMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

/** Preserve vanilla shaped recipe loading, but do not allow a mirrored ring. */
public final class FixedRingRecipe extends ShapedRecipe {
    private FixedRingRecipe(ShapedRecipe base) {
        super(base.getId(), base.getGroup(), base.category(), base.getWidth(), base.getHeight(),
                base.getIngredients(), base.getResultItem(net.minecraft.core.RegistryAccess.EMPTY));
        if (getWidth()!=3 || getHeight()!=3) throw new JsonSyntaxException("Expected a 3x3 tool ring");
    }

    @Override public boolean matches(CraftingContainer grid, Level level) {
        if (grid.getWidth()!=3 || grid.getHeight()!=3) return false;
        for(int i=0;i<9;i++) if(!getIngredients().get(i).test(grid.getItem(i))) return false;
        return true;
    }

    @Override public RecipeSerializer<?> getSerializer() {
        return CreateTetraHandcraftMod.RING.get();
    }

    public static final class Serializer implements RecipeSerializer<FixedRingRecipe> {
        @Override public FixedRingRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new FixedRingRecipe(RecipeSerializer.SHAPED_RECIPE.fromJson(id,json));
        }

        @Override public FixedRingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new FixedRingRecipe(RecipeSerializer.SHAPED_RECIPE.fromNetwork(id,buf));
        }

        @Override public void toNetwork(FriendlyByteBuf buf, FixedRingRecipe recipe) {
            RecipeSerializer.SHAPED_RECIPE.toNetwork(buf,recipe);
        }
    }
}