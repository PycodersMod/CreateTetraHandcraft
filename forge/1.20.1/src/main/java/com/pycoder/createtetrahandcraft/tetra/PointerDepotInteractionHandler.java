package com.pycoder.createtetrahandcraft.tetra;

import com.pycoder.createtetrahandcraft.mixin.PointerItemInvoker;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Routes depot application recipes through Hand Made when a Tetra pointer head is active. */
public final class PointerDepotInteractionHandler {
    @SubscribeEvent
    public void onRightClickDepot(PlayerInteractEvent.RightClickBlock event) {
        var player = event.getEntity();
        ItemStack pointer = player.getItemInHand(event.getHand());
        if (TetraSpecializationResolver.resolveUniqueUseMode(pointer)
                .filter(TetraUseModePolicy.POINTER::equals).isEmpty() || player.isShiftKeyDown()) {
            return;
        }
        if (!(event.getLevel().getBlockEntity(event.getPos()) instanceof DepotBlockEntity depot)) return;
        ItemStack target = depot.getHeldItem();
        if (target.isEmpty()) return;

        InteractionHand materialHand = event.getHand() == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack material = player.getItemInHand(materialHand);
        Recipe<?> recipe = PointerItemInvoker.createTetraHandcraft$findRecipe(event.getLevel(), target, material);
        if (!PointerItemInvoker.createTetraHandcraft$isApplicationRecipe(recipe)) return;

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!event.getLevel().isClientSide) {
            PointerItemInvoker.createTetraHandcraft$executeDepotProcess(player, event.getLevel(), event.getPos(),
                    pointer, target, recipe, depot);
        }
    }
}
