package com.pycoder.createtetrahandcraft.mixin;

import com.pycoder.createtetrahandcraft.item.UniversalToolItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.tetra.blocks.workbench.gui.*;
import se.mickelus.tetra.gui.HoneProgressGui;

@Mixin(value=WorkbenchScreen.class,remap=false)
public abstract class WorkbenchLayoutMixin {
    @Shadow @Final private GuiSlotDetail slotDetail;
    @Shadow @Final private GuiActionList actionList;
    @Shadow @Final private GuiIntegrityBar integrityBar;
    @Shadow @Final private HoneProgressGui honeBar;
    @Inject(method="updateItemDisplay",at=@At("HEAD"))
    private void cth$clearRing(ItemStack target, ItemStack preview, CallbackInfo ci) {
        boolean universal=target.getItem() instanceof UniversalToolItem;
        ((com.pycoder.createtetrahandcraft.client.DetailLayer)slotDetail).cth$setForeground(universal);
        int offset=universal ? 11 : 0;
        integrityBar.setY(90+offset);
        honeBar.setY(90+offset);
        actionList.setY(120+offset);
    }
}
