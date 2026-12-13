package com.pycoder.createtetrahandcraft.mixin;

import com.alben.createhandmade.registry.ModItems;
import com.pycoder.createtetrahandcraft.tetra.TetraSpecializationResolver;
import com.pycoder.createtetrahandcraft.tetra.TetraUseModePolicy;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Runs the original Hand Made pointer's block behavior for a Tetra pointer head. */
@Mixin(Item.class)
abstract class PointerLifecycleMixin {
    @Inject(method = {"useOn", "m_6225_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$pointerUseOn(UseOnContext context,
            CallbackInfoReturnable<InteractionResult> callback) {
        if (isPointer(context.getItemInHand())) {
            callback.setReturnValue(ModItems.POINTER.get().useOn(context));
        }
    }

    private static boolean isPointer(ItemStack stack) {
        return TetraSpecializationResolver.resolveUniqueUseMode(stack)
                .filter(TetraUseModePolicy.POINTER::equals).isPresent();
    }
}
