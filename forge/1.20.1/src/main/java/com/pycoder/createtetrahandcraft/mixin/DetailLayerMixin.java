package com.pycoder.createtetrahandcraft.mixin;

import com.pycoder.createtetrahandcraft.client.DetailLayer;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.tetra.blocks.workbench.gui.GuiSlotDetail;

@Mixin(value=GuiSlotDetail.class, remap=false)
public abstract class DetailLayerMixin extends GuiElement implements DetailLayer {
    @Unique private boolean cth$foreground;

    private DetailLayerMixin() { super(0,0,0,0); }

    @Override public void cth$setForeground(boolean enabled) { cth$foreground=enabled; }

    @Override public void draw(GuiGraphics graphics, int x, int y, int width, int height,
                               int mouseX, int mouseY, float opacity) {
        if (!cth$foreground) {
            super.draw(graphics,x,y,width,height,mouseX,mouseY,opacity);
            return;
        }
        // Tetra already visits this subtree last. Submit queued bar text before the panel.
        graphics.flush();
        var pose=graphics.pose();
        pose.pushPose();
        try {
            pose.translate(0,0,5);
            super.draw(graphics,x,y,width,height,mouseX,mouseY,opacity);
            graphics.flush();
        } finally {
            pose.popPose();
        }
    }
}
