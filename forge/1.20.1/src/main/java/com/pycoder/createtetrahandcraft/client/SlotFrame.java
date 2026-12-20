package com.pycoder.createtetrahandcraft.client;

import net.minecraft.client.gui.GuiGraphics;
import se.mickelus.tetra.blocks.workbench.gui.GuiModuleBackdrop;

public final class SlotFrame extends GuiModuleBackdrop {
    private final int radius;
    public SlotFrame(int radius) {
        super(0,0,0xffffff);
        this.radius=radius;
        setWidth(2*radius+1);
        setHeight(2*radius+1);
    }
    public boolean contains(int x,int y) {
        return Math.abs(x-radius)+Math.abs(y-radius)<=radius;
    }
    @Override public void draw(GuiGraphics g,int x,int y,int a,int b,int mouseX,int mouseY,float partial) {
        for(int i=0;i<=2*radius;i++) {
            int inset=Math.abs(i-radius);
            int l=x+inset, r=x+2*radius+1-inset;
            g.fill(l,y+i,r,y+i+1,0xff000000);
            if(r-l>=3 && i>0 && i<radius*2) {
                g.fill(l+1,y+i,l+2,y+i+1,0xff000000|color);
                g.fill(r-2,y+i,r-1,y+i+1,0xff000000|color);
            }
        }
    }
}
