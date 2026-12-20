package com.pycoder.createtetrahandcraft.mixin;

import com.pycoder.createtetrahandcraft.item.UniversalToolItem;
import com.pycoder.createtetrahandcraft.client.UniversalBars;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.mutil.gui.*;
import com.pycoder.createtetrahandcraft.tetra.UniversalSlots;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;

@Mixin(value=WorkbenchStatsGui.class,remap=false)
public abstract class UniversalBarsMixin {
    @Shadow @Final private GuiElement barGroup;
    @Shadow public abstract void realignBars();

    @Inject(method="update",at=@At("HEAD"),cancellable=true)
    private void cth$stats(ItemStack s, ItemStack preview, String slot, String imp, Player p, CallbackInfo ci) {
        if (!(s.getItem() instanceof UniversalToolItem)) return;
        ((GuiElement)(Object)this).setVisible(true);
        UniversalBars.populate(barGroup,p,s,preview == null ? ItemStack.EMPTY : preview,slot,imp);
        realignBars();
        ci.cancel();
    }

    @Inject(method="realignBars",at=@At("RETURN"))
    private void cth$center(CallbackInfo ci) {
        var bars=barGroup.getChildren(se.mickelus.tetra.gui.stats.bar.GuiStatBase.class);
        if (bars.isEmpty() || !(bars.get(0) instanceof UniversalBars)) return;
        int[] rows=UniversalSlots.rows(bars.size());
        int i=0;
        for(int row=0;row<rows.length;row++) {
            for(int col=0;col<rows[row];col++) {
                var bar=bars.get(i++);
                bar.setAttachmentAnchor(GuiAttachment.topCenter);
                bar.setAttachmentPoint(GuiAttachment.topLeft);
                bar.setAlignment(GuiAlignment.left);
                bar.setX((2*col-rows[row]+1)*32-27);
                bar.setY(22-(rows.length-row-1)*11);
            }
        }
    }
}
