package com.pycoder.createtetrahandcraft.mixin;

import com.alben.createhandmade.item.BellowsItem;
import com.alben.createhandmade.item.CrusherMortarItem;
import com.alben.createhandmade.item.HandSawItem;
import com.alben.createhandmade.item.InfusionGunItem;
import com.alben.createhandmade.item.MortarItem;
import com.alben.createhandmade.item.PointerItem;
import com.alben.createhandmade.item.PressHammerItem;
import com.alben.createhandmade.item.StirringStaffItem;
import com.pycoder.createtetrahandcraft.HandMadeStandaloneToolPolicy;

import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Suppresses Hand Made's item-specific Forge handlers without canceling vanilla interactions. */
@Mixin(value = {
        PressHammerItem.class,
        MortarItem.class,
        CrusherMortarItem.class,
        PointerItem.class,
        StirringStaffItem.class,
        HandSawItem.class,
        BellowsItem.class,
        InfusionGunItem.class
}, remap = false)
abstract class HandMadeStandaloneToolActionMixin {
    @Inject(method = "getEnchantmentValue", at = @At("HEAD"), cancellable = true)
    private void cth$noEnchantability(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(0);
    }

    // Only some of the eight upstream classes override these Forge hooks.
    @Inject(method = {"canApplyAtEnchantingTable", "canPerformAction", "isCorrectToolForDrops"},
            at = @At("HEAD"), cancellable = true, require = 0)
    private void cth$noToolAbility(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = {"getDestroySpeed", "m_8102_"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void cth$plainItemSpeed(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(1.0F);
    }

    @Inject(method = {"getUseDuration", "m_8105_"}, at = @At("HEAD"), cancellable = true,
            require = 0, remap = false)
    private void createTetraHandcraft$removeStandaloneUseDuration(
            ItemStack stack, CallbackInfoReturnable<Integer> callback) {
        if (HandMadeStandaloneToolPolicy.isDisabledStandaloneTool(stack)) {
            callback.setReturnValue(0);
        }
    }

    @Inject(method = {"getUseAnimation", "m_6164_"}, at = @At("HEAD"), cancellable = true,
            require = 0, remap = false)
    private void createTetraHandcraft$removeStandaloneUseAnimation(
            ItemStack stack, CallbackInfoReturnable<UseAnim> callback) {
        if (HandMadeStandaloneToolPolicy.isDisabledStandaloneTool(stack)) {
            callback.setReturnValue(UseAnim.NONE);
        }
    }

    @Inject(method = "onRightClickBlock", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void createTetraHandcraft$disableRightClickAction(
            PlayerInteractEvent.RightClickBlock event, CallbackInfo callback) {
        if (isDisabledStandaloneTool(event.getEntity())) callback.cancel();
    }

    @Inject(method = "onLeftClickBlock", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void createTetraHandcraft$disableLeftClickAction(
            PlayerInteractEvent.LeftClickBlock event, CallbackInfo callback) {
        if (isDisabledStandaloneTool(event.getEntity())) callback.cancel();
    }

    @Inject(method = "onAttackEntity", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void createTetraHandcraft$disableAttackAction(AttackEntityEvent event, CallbackInfo callback) {
        if (isDisabledStandaloneTool(event.getEntity())) callback.cancel();
    }

    @Inject(method = {"onBlockBreak", "onBreakBlock"}, at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void createTetraHandcraft$disableBlockAction(BlockEvent.BreakEvent event, CallbackInfo callback) {
        if (isDisabledStandaloneTool(event.getPlayer())) callback.cancel();
    }

    @Inject(method = "onPlaceBlock", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void createTetraHandcraft$disablePlaceAction(BlockEvent.EntityPlaceEvent event, CallbackInfo callback) {
        if (event.getEntity() instanceof Player player && isDisabledStandaloneTool(player)) callback.cancel();
    }

    @Inject(method = "onLivingHurt", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void createTetraHandcraft$disableCombatEffect(LivingHurtEvent event, CallbackInfo callback) {
        if (event.getSource().getEntity() instanceof Player player && isDisabledStandaloneTool(player)) callback.cancel();
    }

    @Inject(method = "onKnockback", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void createTetraHandcraft$disableKnockback(LivingKnockBackEvent event, CallbackInfo callback) {
        if (event.getEntity() instanceof Player player && isDisabledStandaloneTool(player)) callback.cancel();
    }

    private static boolean isDisabledStandaloneTool(Player player) {
        return player != null && HandMadeStandaloneToolPolicy.isDisabledStandaloneTool(player.getMainHandItem());
    }
}
