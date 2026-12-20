package com.pycoder.createtetrahandcraft.processing;

import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import java.util.List;

public record RecipeCandidate(String head, Recipe<?> recipe, int normalTicks, BlockPos pos,
                              ItemStack input, FanProcessingType fan) {
    public RecipeCandidate(String head,Recipe<?> recipe,int ticks) {
        this(head,recipe,ticks,null,ItemStack.EMPTY,null);
    }

    public String key() { return head+"|"+(recipe==null?"fan":recipe.getId()); }

    public boolean sameTarget(RecipeCandidate other) {
        return key().equals(other.key()) && java.util.Objects.equals(pos,other.pos)
                && ItemStack.isSameItemSameTags(input,other.input) && fan==other.fan;
    }

    public ItemStack preview(Level level) {
        return recipe==null ? input.copyWithCount(1) : recipe.getResultItem(level.registryAccess()).copy();
    }

    public List<ItemStack> roll(Level level, ItemStack source) {
        return recipe instanceof ProcessingRecipe<?>
                ? com.simibubi.create.foundation.recipe.RecipeApplier.applyRecipeOn(level,source.copyWithCount(1),recipe,true) : List.of(preview(level));
    }
}