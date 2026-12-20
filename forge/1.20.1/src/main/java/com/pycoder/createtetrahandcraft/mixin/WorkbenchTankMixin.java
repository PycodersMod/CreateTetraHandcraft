package com.pycoder.createtetrahandcraft.mixin;

import com.pycoder.createtetrahandcraft.item.UniversalToolItem;
import com.pycoder.createtetrahandcraft.fluid.UniversalTank;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.tetra.blocks.workbench.WorkbenchTile;

@Mixin(value=WorkbenchTile.class,remap=false)
public abstract class WorkbenchTankMixin {
    @Inject(method="lambda$craft$27",at=@At("HEAD"))
    private void cth$clamp(ItemStack[] inputs, Player p, ItemStack result, ItemStackHandler inventory, CallbackInfo ci) {
        if (!p.level().isClientSide && result.getItem() instanceof UniversalToolItem) UniversalTank.clamp(result);
    }
}
