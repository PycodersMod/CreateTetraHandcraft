package com.pycoder.createtetrahandcraft.mixin;

import com.alben.createhandmade.registry.ModItems;
import com.pycoder.createtetrahandcraft.tetra.TetraSpecializationResolver;
import com.pycoder.createtetrahandcraft.tetra.TetraUseModePolicy;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Runs the original Hand Made infusion-gun lifecycle for a Tetra infusion-gun head. */
@Mixin(Item.class)
abstract class InfusionGunLifecycleMixin {
    @Inject(method = {"use", "m_7203_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$infusionGunUse(Level level, Player player, InteractionHand hand,
            CallbackInfoReturnable<InteractionResultHolder<ItemStack>> callback) {
        if (isInfusionGun(player.getItemInHand(hand))) {
            callback.setReturnValue(ModItems.INFUSION_GUN.get().use(level, player, hand));
        }
    }

    @Inject(method = {"getUseAnimation", "m_6164_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$infusionGunAnimation(ItemStack stack,
            CallbackInfoReturnable<UseAnim> callback) {
        if (isInfusionGun(stack)) callback.setReturnValue(ModItems.INFUSION_GUN.get().getUseAnimation(stack));
    }

    @Inject(method = {"getUseDuration", "m_8105_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$infusionGunDuration(ItemStack stack,
            CallbackInfoReturnable<Integer> callback) {
        if (isInfusionGun(stack)) callback.setReturnValue(ModItems.INFUSION_GUN.get().getUseDuration(stack));
    }

    @Inject(method = {"onUseTick", "m_5929_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$infusionGunUseTick(Level level, LivingEntity entity, ItemStack stack,
            int ticksRemaining, CallbackInfo callback) {
        if (isInfusionGun(stack)) {
            ModItems.INFUSION_GUN.get().onUseTick(level, entity, stack, ticksRemaining);
            callback.cancel();
        }
    }

    @Inject(method = {"releaseUsing", "m_5551_"}, at = @At("HEAD"), cancellable = true, remap = false)
    private void createTetraHandcraft$infusionGunRelease(ItemStack stack, Level level, LivingEntity entity,
            int timeLeft, CallbackInfo callback) {
        if (isInfusionGun(stack)) {
            ModItems.INFUSION_GUN.get().releaseUsing(stack, level, entity, timeLeft);
            callback.cancel();
        }
    }

    private static boolean isInfusionGun(ItemStack stack) {
        return TetraSpecializationResolver.resolveUniqueUseMode(stack)
                .filter(TetraUseModePolicy.INFUSION_GUN::equals).isPresent();
    }
}
