package com.pycoder.createtetrahandcraft.mixin;

import com.alben.createhandmade.item.InfusionGunItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Accesses the pinned Hand Made infusion-gun interaction predicate. */
@Mixin(value = InfusionGunItem.class, remap = false)
public interface InfusionGunInvoker {
    @Invoker(value = "canInteractAt", remap = false)
    static boolean createTetraHandcraft$canInteractAt(
            Level level, BlockPos pos, Direction face, Player player, ItemStack gun) {
        throw new AssertionError();
    }
}
