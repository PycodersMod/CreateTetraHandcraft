package com.pycoder.createtetrahandcraft.mixin;

import com.alben.createhandmade.registry.ModItems;
import com.alben.createhandmade.item.HandSawItem;
import com.pycoder.createtetrahandcraft.tetra.TetraSpecializationResolver;
import com.pycoder.createtetrahandcraft.tetra.TetraUseModePolicy;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.ToolAction;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Delegates the core Hand Made hand-saw lifecycle to a Tetra hand-saw specialization.
 * The native item implementation keeps the offhand item as the cutting input.
 */
@Mixin(Item.class)
abstract class HandSawLifecycleMixin {
    @Inject(method = {"use", "m_7203_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$handSawUse(
            Level level, Player player, InteractionHand hand,
            CallbackInfoReturnable<InteractionResultHolder<ItemStack>> callback) {
        ItemStack stack = player.getItemInHand(hand);
        if (isSpecializedHandSaw(stack)) {
            callback.setReturnValue(ModItems.HAND_SAW.get().use(level, player, hand));
        }
    }

    @Inject(method = {"useOn", "m_6225_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$handSawUseOn(
            UseOnContext context, CallbackInfoReturnable<InteractionResult> callback) {
        if (isSpecializedHandSaw(context.getItemInHand())) {
            callback.setReturnValue(ModItems.HAND_SAW.get().useOn(context));
        }
    }

    @Inject(method = {"getUseAnimation", "m_6164_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$handSawAnimation(
            ItemStack stack, CallbackInfoReturnable<UseAnim> callback) {
        if (isSpecializedHandSaw(stack)) {
            callback.setReturnValue(ModItems.HAND_SAW.get().getUseAnimation(stack));
        }
    }

    @Inject(method = {"getUseDuration", "m_8105_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$handSawDuration(
            ItemStack stack, CallbackInfoReturnable<Integer> callback) {
        if (isSpecializedHandSaw(stack)) {
            callback.setReturnValue(ModItems.HAND_SAW.get().getUseDuration(stack));
        }
    }

    @Inject(method = {"onUseTick", "m_5929_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$handSawUseTick(
            Level level, LivingEntity entity, ItemStack stack, int ticksRemaining,
            CallbackInfo callback) {
        if (isSpecializedHandSaw(stack)) {
            ModItems.HAND_SAW.get().onUseTick(level, entity, stack, ticksRemaining);
            callback.cancel();
        }
    }

    @Inject(method = {"finishUsingItem", "m_5922_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$handSawFinish(
            ItemStack stack, Level level, LivingEntity entity,
            CallbackInfoReturnable<ItemStack> callback) {
        if (isSpecializedHandSaw(stack)) {
            callback.setReturnValue(ModItems.HAND_SAW.get().finishUsingItem(stack, level, entity));
        }
    }

    @Inject(method = {"releaseUsing", "m_5551_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$handSawRelease(
            ItemStack stack, Level level, LivingEntity entity, int timeLeft,
            CallbackInfo callback) {
        if (isSpecializedHandSaw(stack)) {
            ModItems.HAND_SAW.get().releaseUsing(stack, level, entity, timeLeft);
            callback.cancel();
        }
    }

    @Inject(method = {"getDestroySpeed", "m_8102_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$handSawDestroySpeed(
            ItemStack stack, BlockState state, CallbackInfoReturnable<Float> callback) {
        if (isSpecializedHandSaw(stack)) {
            callback.setReturnValue(ModItems.HAND_SAW.get().getDestroySpeed(stack, state));
        }
    }

    @Inject(method = {"isCorrectToolForDrops", "m_8096_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$handSawCorrectToolForDrops(
            ItemStack stack, BlockState state, CallbackInfoReturnable<Boolean> callback) {
        if (isSpecializedHandSaw(stack)) {
            callback.setReturnValue(ModItems.HAND_SAW.get().isCorrectToolForDrops(stack, state));
        }
    }

    @Inject(method = {"canPerformAction", "m_6827_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$handSawCanPerformAction(
            ItemStack stack, ToolAction action, CallbackInfoReturnable<Boolean> callback) {
        if (isSpecializedHandSaw(stack)) {
            callback.setReturnValue(ModItems.HAND_SAW.get().canPerformAction(stack, action));
        }
    }

    private static boolean isSpecializedHandSaw(ItemStack stack) {
        return TetraSpecializationResolver.resolveUniqueUseMode(stack)
                .filter(TetraUseModePolicy.HAND_SAW::equals).isPresent();
    }
}
