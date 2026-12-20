package com.pycoder.createtetrahandcraft.client;

import com.pycoder.createtetrahandcraft.CreateTetraHandcraftMod;
import com.pycoder.createtetrahandcraft.item.*;
import com.pycoder.createtetrahandcraft.processing.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

@Mod.EventBusSubscriber(modid=CreateTetraHandcraftMod.MOD_ID,value=Dist.CLIENT)
public final class UniversalRecipeHud {
    private static final ResourceLocation SLOT=new ResourceLocation("create_hand_made","textures/gui/slot.png");
    private static final ResourceLocation ICONS=new ResourceLocation(CreateTetraHandcraftMod.MOD_ID,"textures/gui/cth_head_glyphs.png");
    private static final int STEP=22;
    private static long lastTick=Long.MIN_VALUE;
    private static List<RecipeCandidate> choices=List.of();
    private static ToolProfile profile;
    private static ActionSession.Choice choice;

    private static String label(String head) {
        return net.minecraft.client.resources.language.I18n.get("cth.hud."+head);
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        var mc=Minecraft.getInstance();
        if(mc.player==null || mc.level==null || mc.options.hideGui || mc.screen!=null) return;
        if(lastTick!=mc.level.getGameTime()) {
            lastTick=mc.level.getGameTime();
            choice=ActionSession.choose(mc.player);
        }
        if(choice==null) return;
        var tool=mc.player.getItemInHand(choice.hand());
        if(!(tool.getItem() instanceof ProcessingTool)) return;
        profile=choice.profile();
        choices=choice.options();
        if(profile.head("infusion_gun").count()>0) {
            var tank = new com.pycoder.createtetrahandcraft.fluid.UniversalTank(tool, profile);
            var fluid = tank.getFluid();
            String name = fluid.isEmpty() ? net.minecraft.client.resources.language.I18n.get("cth.tank.empty")
                    : fluid.getDisplayName().getString();
            var graphics = event.getGuiGraphics();
            String line = net.minecraft.client.resources.language.I18n.get("cth.tank", name, tank.getFluidAmount(), tank.getCapacity());
            graphics.drawCenteredString(mc.font,line,graphics.guiWidth()/2,graphics.guiHeight()-74,0xffffff);
        }
        if(choices.size()<2) return;
        var gui=event.getGuiGraphics();
        int selected=RecipeResolver.selected(tool,choices);
        int labelWidth=profile.heads().keySet().stream().mapToInt(h->mc.font.width(label(h))).max().orElse(0);
        int margin=labelWidth+52;
        int cols=Math.max(1,Math.min(9,(gui.guiWidth()-margin-8)/STEP));
        int visible=Math.max(1,Math.min(8,(gui.guiHeight()-100)/STEP));
        List<Integer> rows=new ArrayList<>();
        int focus=0;
        for(int i=0;i<choices.size();i++) {
            if(i==0 || !choices.get(i).head().equals(choices.get(i-1).head())
                    || i-rows.get(rows.size()-1)>=cols) rows.add(i);
            if(i==selected) focus=rows.size()-1;
        }
        int first=Math.max(0,Math.min(focus-visible/2,rows.size()-visible));
        int end=Math.min(rows.size(),first+visible);
        int y=gui.guiHeight()/2-STEP*(end-first)/2;
        for(int r=first;r<end;r++,y+=STEP) {
            int start=rows.get(r), stop=r+1<rows.size()?rows.get(r+1):choices.size();
            int x=Math.max(margin,(gui.guiWidth()-(stop-start)*STEP)/2);
            String head=choices.get(start).head();
            gui.drawString(mc.font,label(head),x-48-mc.font.width(label(head)),y+5,0xffffff);
            gui.blit(ICONS,x-45,y+1,16*ToolProfile.ORDER.indexOf(head),0,16,16,256,256);
            int parallel=profile.head(head).parallel();
            if(parallel>1) gui.drawString(mc.font,"×"+parallel,x-24,y+5,0xffe575);
            for(int i=start;i<stop;i++,x+=STEP) {
                if(i==selected) gui.fill(x-2,y-2,x+20,y+20,-9882);
                gui.blit(SLOT,x,y,0,0,18,18,18,18);
                var output=choices.get(i).preview(mc.level);
                gui.renderItem(output,x+1,y+1);
                gui.renderItemDecorations(mc.font,output,x+1,y+1);
            }
        }
        gui.drawCenteredString(mc.font,(selected+1)+" / "+choices.size(),gui.guiWidth()/2,y,0xffffff);
    }
}
