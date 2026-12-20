package com.pycoder.createtetrahandcraft;

import net.minecraft.world.InteractionResult;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Disables direct use of Hand Made's standalone tools while leaving Tetra modular stacks alone. */
public final class HandMadeStandaloneToolGate {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        cancelStandaloneToolUse(event);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (HandMadeStandaloneToolPolicy.isDisabledStandaloneTool(event.getItemStack())) {
            event.setUseItem(net.minecraftforge.eventbus.api.Event.Result.DENY);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onAnvilUpdate(AnvilUpdateEvent event) {
        if (HandMadeStandaloneToolPolicy.isDisabledStandaloneTool(event.getLeft())
                && event.getRight().is(net.minecraft.world.item.Items.ENCHANTED_BOOK)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onItemAttributes(ItemAttributeModifierEvent event) {
        if (HandMadeStandaloneToolPolicy.isDisabledStandaloneTool(event.getItemStack())) {
            event.clearModifiers();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onItemTooltip(ItemTooltipEvent event) {
        if (!HandMadeStandaloneToolPolicy.isDisabledStandaloneTool(event.getItemStack())) {
            return;
        }
        event.getToolTip().clear();
        event.getToolTip().add(event.getItemStack().getHoverName());
        event.getToolTip().add(Component.translatable(tooltipKey(event.getItemStack())).withStyle(ChatFormatting.GRAY));
        event.getToolTip().add(Component.translatable(upgradeTooltipKey(event.getItemStack())).withStyle(ChatFormatting.GRAY));
    }

    private static void cancelStandaloneToolUse(PlayerInteractEvent event) {
        if (!HandMadeStandaloneToolPolicy.isDisabledStandaloneTool(event.getItemStack())) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.PASS);
    }

    private static String tooltipKey(net.minecraft.world.item.ItemStack stack) {
        return "tooltip.create_tetra_handcraft.standalone." +
                net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
    }

    private static String upgradeTooltipKey(net.minecraft.world.item.ItemStack stack) {
        return "tooltip.create_tetra_handcraft.standalone_upgrade." +
                net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
    }
}
