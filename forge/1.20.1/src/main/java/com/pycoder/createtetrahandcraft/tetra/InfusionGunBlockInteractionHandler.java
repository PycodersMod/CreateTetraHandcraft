package com.pycoder.createtetrahandcraft.tetra;

import com.pycoder.createtetrahandcraft.mixin.InfusionGunInvoker;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Lets Tetra infusion-gun heads receive the same container interactions as the original item. */
public final class InfusionGunBlockInteractionHandler {
    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack gun = event.getEntity().getItemInHand(event.getHand());
        if (TetraSpecializationResolver.resolveUniqueUseMode(gun)
                .filter(TetraUseModePolicy.INFUSION_GUN::equals).isEmpty()) {
            return;
        }
        if (InfusionGunInvoker.createTetraHandcraft$canInteractAt(event.getLevel(), event.getPos(),
                event.getFace(), event.getEntity(), gun)) {
            event.setUseBlock(Event.Result.DENY);
        }
    }
}
