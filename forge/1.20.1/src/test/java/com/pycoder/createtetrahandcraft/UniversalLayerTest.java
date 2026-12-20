package com.pycoder.createtetrahandcraft;

import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;

class UniversalLayerTest {
    @Test void splitLayersPreservePixels() throws Exception {
        checkLayers("universal_tool", "parts/base_grip","parts/base_rotor","parts/base_hub");
        checkLayers("parts/handle,parts/trim", "parts/grip","parts/grip_trim","parts/wheel","parts/wheel_trim","parts/hub");
    }

    private void checkLayers(String source,String... parts) throws Exception {
        assertArrayEquals(compose(source.split(",")),compose(parts));
    }

    private int[] compose(String[] parts) throws Exception {
        int[] result=new int[4096];
        for(String part:parts) {
            var image=ImageIO.read(getClass().getResource("/assets/create_tetra_handcraft/textures/item/"+part+".png"));
            int count=0;
            for(int i=0;i<4096;i++) {
                int pixel=image.getRGB(i%64,i/64);
                if((pixel>>>24)==0)continue;
                assertEquals(0,result[i],part);
                result[i]=pixel;
                count++;
            }
            assertTrue(count>0);
        }
        return result;
    }
    @Test void slotsDoNotOverlap() throws Exception {
        String root="/assets/create_tetra_handcraft/";
        String[] types="press_hammer mortar crusher_mortar stirring_staff pointer hand_saw bellows infusion_gun butt".split(" ");
        int[] owner=new int[4096];
        boolean[] defaults=new boolean[4096];
        for(int i=0;i<10;i++) for(int j=0;j<(i>=8?1:i==0?8:9);j++) {
            String part="item/parts/"+(i==8?"handle":i==9?"trim":i+"_"+types[j]);
            var model=JsonParser.parseReader(new InputStreamReader(getClass().getResourceAsStream(root+"models/"+part+".json"))).getAsJsonObject();
            assertEquals("create_tetra_handcraft:"+part,model.getAsJsonObject("textures").get("layer"+i).getAsString());
            var image=ImageIO.read(getClass().getResource(root+"textures/"+part+".png"));
            assertEquals(64,image.getWidth());
            assertEquals(64,image.getHeight());
            int visible=0;
            for(int k=0;k<4096;k++) if(image.getRGB(k%64,k/64)>>>24!=0){
                assertTrue(owner[k]==0||owner[k]==i+1,part);
                owner[k]=i+1;
                if(i>=8||i==j)defaults[k]=true;
                visible++;
            }
            assertTrue(visible>0,part);
        }
        var full=ImageIO.read(getClass().getResource(root+"textures/item/universal_tool.png"));
        for(int k=0;k<4096;k++)assertEquals(full.getRGB(k%64,k/64)>>>24!=0,defaults[k]);
    }
}
