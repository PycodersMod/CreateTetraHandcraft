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
@Mixin(PointerItem.class)
public interface PointerItemInvoker {
    @Invoker("findRecipe")
    static Recipe<?> createTetraHandcraft$findRecipe(Level level, ItemStack target, ItemStack tool) {
        throw new AssertionError();
    }

    @Invoker("isApplicationRecipe")
    static boolean createTetraHandcraft$isApplicationRecipe(Recipe<?> recipe) {
        throw new AssertionError();
    }

    @Invoker("executeDepotProcess")
    static void createTetraHandcraft$executeDepotProcess(Player player, Level level, BlockPos pos,
            ItemStack tool, ItemStack held, Recipe<?> recipe, DepotBlockEntity depot) {
        throw new AssertionError();
    }
}
