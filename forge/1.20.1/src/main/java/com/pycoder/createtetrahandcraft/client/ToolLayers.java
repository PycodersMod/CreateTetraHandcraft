package com.pycoder.createtetrahandcraft.client;

import com.pycoder.createtetrahandcraft.CreateTetraHandcraftMod;
import com.pycoder.createtetrahandcraft.item.ToolProfile;
import com.pycoder.createtetrahandcraft.data.BalanceSync;
import com.pycoder.createtetrahandcraft.tetra.UniversalSlots;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.resources.model.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import se.mickelus.tetra.data.DataManager;
import java.util.*;

@Mod.EventBusSubscriber(modid=CreateTetraHandcraftMod.MOD_ID, bus=Mod.EventBusSubscriber.Bus.MOD, value=Dist.CLIENT)
public final class ToolLayers extends BakedModelWrapper<BakedModel> {
    private final Map<String,BakedModel> parts = new HashMap<>();
    private static final String MOD = CreateTetraHandcraftMod.MOD_ID;

    private static Map<String,ResourceLocation> layers() {
        var result = new HashMap<String,ResourceLocation>();
        for(String key : List.of("base_grip","base_rotor","base_hub","grip","grip_trim","wheel","wheel_trim","hub"))
            result.put(key,new ResourceLocation(MOD,"item/parts/"+key));
        for (int i=0;i<8;i++) {
            for (var type : ToolProfile.ORDER) add(result,i,type);
            if (i>0) add(result,i,"butt");
        }
        return result;
    }
    private static void add(Map<String,ResourceLocation> map,int i,String type) {
        String key=i+"_"+type;
        map.put(key,new ResourceLocation(MOD,"item/parts/"+key));
    }

    @SubscribeEvent public static void register(ModelEvent.RegisterAdditional event) {
        layers().values().forEach(event::register);
    }
    @SubscribeEvent public static void bake(ModelEvent.ModifyBakingResult event) {
        var models=event.getModels();
        for(String name:List.of("universal_tool","modular_universal_tool")) {
            var id=new ModelResourceLocation(new ResourceLocation(MOD,name),"inventory");
            var parent=models.get(id);
            if(parent!=null) models.put(id,new ToolLayers(parent,models));
        }
    }
    @Override public boolean isCustomRenderer() { return true; }

    private ToolLayers(BakedModel parent,Map<ResourceLocation,BakedModel> models) {
        super(parent);
        layers().forEach((key,id)->parts.put(key,models.get(id)));
    }

    @Override public BakedModel applyTransform(ItemDisplayContext context,PoseStack pose,boolean left) {
        originalModel.applyTransform(context,pose,left);
        return this;
    }

    private static String variant(ItemStack stack,int index) {
        var tag=stack.getTag();
        if (tag==null) return "";
        return tag.getString(tag.getString(UniversalSlots.ALL.get(index).key())+"_material");
    }

    BakedModel part(String name) { return parts.get(name); }
    static String head(ItemStack stack,int slot) {
        String key=variant(stack,slot);
        int end=key.indexOf('/');
        return end>4 ? slot+"_"+key.substring(4,end) : "";
    }

    @SubscribeEvent public static void colors(RegisterColorHandlersEvent.Item event) {
        event.register((stack,index)->{
            if(index<0 || index>8) return -1;
            String key=variant(stack,index);
            int split=key.indexOf('/');
            if (split<=4 || !key.startsWith("cth_")) return -1;
            String material=key.substring(split+1);
            var override=BalanceSync.get(true).material(material,key.substring(4,split)).tint();
            if (override!=null) return override | 0xff000000;
            if (DataManager.instance==null) return -1;
            for(var entry: DataManager.instance.materialData.getData().values())
                if(material.equals(entry.key) && entry.tints!=null) return entry.tints.texture | 0xff000000;
            return -1;
        },CreateTetraHandcraftMod.MODULAR.get());
    }
}
