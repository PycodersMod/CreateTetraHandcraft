package com.pycoder.createtetrahandcraft.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface ProcessingTool {
    boolean isBroken(ItemStack stack);
    void applyDamage(int amount, ItemStack stack, LivingEntity actor);
    void completedRecipe(Player player, ItemStack stack);
    void consumedFluid(Player player, ItemStack stack, int amount);
}
