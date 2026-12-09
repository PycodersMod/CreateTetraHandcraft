package com.pycoder.createtetrahandcraft.mixin;

import com.alben.createhandmade.item.PointerItem;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Accesses Hand Made's private pointer processing helpers in the pinned 1.20.1 artifact. */
@Mixin(value = PointerItem.class, remap = false)
public interface PointerItemInvoker {
    @Invoker(value = "findRecipe", remap = false)
    static Recipe<?> createTetraHandcraft$findRecipe(Level level, ItemStack target, ItemStack tool) {
        throw new AssertionError();
    }

    @Invoker(value = "isApplicationRecipe", remap = false)
    static boolean createTetraHandcraft$isApplicationRecipe(Recipe<?> recipe) {
        throw new AssertionError();
    }

    @Invoker(value = "executeDepotProcess", remap = false)
    static void createTetraHandcraft$executeDepotProcess(Player player, Level level, BlockPos pos,
            ItemStack tool, ItemStack held, Recipe<?> recipe, DepotBlockEntity depot) {
        throw new AssertionError();
    }
}
