package com.pycoder.createtetrahandcraft.mixin;

import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.*;
import se.mickelus.tetra.blocks.workbench.gui.*;
import com.pycoder.createtetrahandcraft.tetra.UniversalSlots;
import com.pycoder.createtetrahandcraft.client.SlotFrame;
@Mixin(value=se.mickelus.tetra.blocks.workbench.gui.GuiModule.class, remap=false)
public abstract class ModuleLabelMixin extends GuiClickable {
    private ModuleLabelMixin() { super(0,0,0,0,()->{}); }

    @Override public void updateFocusState(int x,int y,int mouseX,int mouseY) {
        if(backdrop instanceof SlotFrame frame && !frame.contains(mouseX-x-getX(),mouseY-y-getY()))
            super.updateFocusState(x,y,-10000,-10000);
        else super.updateFocusState(x,y,mouseX,mouseY);
    }
    @Shadow protected String slotKey;

    @Shadow protected GuiModuleBackdrop backdrop;

    @Inject(method="<init>",at=@At("RETURN"))
    private void cth$position(CallbackInfo ci) {
        for(var slot:UniversalSlots.ALL) if(slot.key().equals(slotKey)) {
            var self=(GuiElement)(Object)this;
            int radius=slot.radius();
            self.setAttachmentPoint(GuiAttachment.topLeft);
            self.setX(slot.x()-4-radius);
            self.setY(slot.y()+17-radius);
            self.setWidth(radius*2+1);
            self.setHeight(radius*2+1);
            var frame=new SlotFrame(radius);
            backdrop.setVisible(false);
            backdrop=frame;
            var children=java.util.List.copyOf(self.getChildren());
            self.clearChildren();
            self.addChild(frame);
            children.forEach(self::addChild);
            for(var child:self.getChildren()) {
                if(child instanceof GuiModuleGlyph) {
                    child.setAttachment(GuiAttachment.middleCenter);
                    child.setX(0);
                    child.setY(0);
                } else if(child instanceof GuiString) {
                    child.setAttachment(slot.x()>0?GuiAttachment.topRight:GuiAttachment.topLeft);
                    child.setX(slot.x()>0?child.getWidth()+4:-child.getWidth()-4);
                }
            }
            break;
        }
    }

    @Unique private void cth$labels(boolean show) {
        if (slotKey != null && slotKey.startsWith("universal/"))
            for (var child : ((GuiElement)(Object)this).getChildren())
                if (child instanceof GuiString) child.setVisible(show);
    }

    @Inject(method={"<init>", "onBlur"}, at=@At("RETURN"))
    private void cth$hide(CallbackInfo ci) { cth$labels(false); }

    @Inject(method="onFocus", at=@At("RETURN"))
    private void cth$show(CallbackInfo ci) { cth$labels(true); }
}
