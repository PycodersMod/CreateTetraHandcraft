package com.pycoder.createtetrahandcraft.mixin;

import com.pycoder.createtetrahandcraft.HandMadeStandaloneToolPolicy;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Makes the original Hand Made tools non-damageable crafting ingredients. */
@Mixin(ItemStack.class)
abstract class HandMadeStandaloneToolDurabilityMixin {
    @Inject(method = {"getMaxDamage", "m_41776_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$removeStandaloneDurability(CallbackInfoReturnable<Integer> callback) {
        if (HandMadeStandaloneToolPolicy.isDisabledStandaloneTool((ItemStack) (Object) this)) {
            callback.setReturnValue(0);
        }
    }

    @Inject(method = {"isDamageableItem", "m_41763_", "isEnchantable", "m_41792_"},
            at = @At("HEAD"), cancellable = true, remap = false, require = 2)
    private void cth$plainIngredient(CallbackInfoReturnable<Boolean> callback) {
        if (HandMadeStandaloneToolPolicy.isDisabledStandaloneTool((ItemStack) (Object) this)) {
            callback.setReturnValue(false);
        }
    }
}