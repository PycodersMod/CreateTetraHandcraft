package com.pycoder.createtetrahandcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pycoder.createtetrahandcraft.item.BasicToolItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.*;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public final class ToolRenderer extends BlockEntityWithoutLevelRenderer {
    public static final IClientItemExtensions EXTENSIONS=new IClientItemExtensions() {
        @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() { return Holder.RENDERER; }
    };
    private static class Holder { static final ToolRenderer RENDERER=new ToolRenderer(); }
    private ToolRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),Minecraft.getInstance().getEntityModels());
    }

    @Override public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        var mc=Minecraft.getInstance();
        var renderer=mc.getItemRenderer();
        if (!(renderer.getItemModelShaper().getItemModel(stack) instanceof ToolLayers model)) return;
        boolean basic=stack.getItem() instanceof BasicToolItem;
        var surface=RenderType.entityCutoutNoCull(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS);
        // Generated sprites share full front/back quads, even for transparent texels.
        // Only one glint pass per depth plane: EQUAL_DEPTH_TEST masks it to the visible pixels.
        var foil=stack.hasFoil() ? buffers.getBuffer(RenderType.glintDirect()) : null;
        var out=buffers.getBuffer(surface);
        // The PNG pivot is (34.5,26.5) from the upper left. Y increases upward in model space.
        pose.pushPose();
        pose.translate(.5,.5,.5);
        pose.scale(.88f,.88f,1);
        pose.translate(-34.5/64,-37.5/64,-.5);
        if(context==ItemDisplayContext.GUI) {
            pose.translate(34.5/64,37.5/64,.5);
            pose.mulPose(Axis.XP.rotationDegrees(12));
            pose.mulPose(Axis.YP.rotationDegrees(-9));
            pose.translate(-34.5/64,-37.5/64,-.5);
        }
        class Layers {
            void draw(String key, com.mojang.blaze3d.vertex.VertexConsumer sink) {
                var part=model.part(key);
                if(part!=null) for(var pass:part.getRenderPasses(stack,false))
                    renderer.renderModelLists(pass,stack,light,overlay,pose,sink);
            }
            void color(String key) { draw(key,out); }
            void glint(String plane) {
                if(foil!=null) draw(plane,foil);
            }
        }
        var draw=new Layers();
        pose.pushPose();
        pose.translate(0,0,-.068);
        draw.color(basic?"base_grip":"grip");
        if(!basic) draw.color("grip_trim");
        draw.glint("base_grip");
        pose.popPose();
        pose.pushPose();
        double phase=mc.level==null ? (net.minecraft.Util.getMillis()%30000L)/30000d
                : ((mc.level.getGameTime()%600L)+mc.getFrameTime())/600d;
        pose.translate(34.5/64,37.5/64,0);
        pose.mulPose(Axis.ZP.rotationDegrees((float)(-360*phase)));
        pose.translate(-34.5/64,-37.5/64,0);
        if(basic) draw.color("base_rotor");
        else {
            draw.color("wheel");
            draw.color("wheel_trim");
            for(int i=0;i<8;i++) draw.color(ToolLayers.head(stack,i));
        }
        draw.glint("base_rotor");
        pose.popPose();
        pose.translate(0,0,.068);
        draw.color(basic?"base_hub":"hub");
        draw.glint("base_hub");
        pose.popPose();
    }
}
