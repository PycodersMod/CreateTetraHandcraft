package com.pycoder.createtetrahandcraft.tetra;

import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Keeps depot and belt item interactions available to the Hand Made bellows lifecycle. */
public final class BellowsBlockInteractionHandler {
    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack bellows = event.getEntity().getItemInHand(event.getHand());
        if (TetraSpecializationResolver.resolveUniqueUseMode(bellows)
                .filter(TetraUseModePolicy.BELLOWS::equals).isEmpty()) {
            return;
        }

        var level = event.getLevel();
        var pos = event.getPos();
        boolean intercept = false;
        if (level.getBlockEntity(pos) instanceof DepotBlockEntity depot) {
            intercept = !depot.getHeldItem().isEmpty();
        } else if (BlockEntityBehaviour.get(level, pos, TransportedItemStackHandlerBehaviour.TYPE) != null) {
            intercept = true;
        }
        if (intercept) event.setUseBlock(Event.Result.DENY);
    }
}
