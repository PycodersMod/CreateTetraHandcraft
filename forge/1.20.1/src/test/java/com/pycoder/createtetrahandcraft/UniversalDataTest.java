package com.pycoder.createtetrahandcraft;

import com.google.gson.*;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UniversalDataTest {
    JsonObject data(String path) throws Exception {
        return JsonParser.parseString(Files.readString(Path.of("src/main/resources/data/tetra/"+path+".json"))).getAsJsonObject();
    }
    @Test void moduleContracts() throws Exception {
        for(String name:"press_hammer mortar crusher_mortar stirring_staff pointer hand_saw bellows infusion_gun butt".split(" ")) {
            var module=data("modules/universal/"+name);
            var recipe=data("schematics/universal/"+name);
            assertEquals(module.get("slots"),recipe.get("slots"));
            assertEquals(module.get("slotSuffixes"),recipe.get("keySuffixes"));
            var slots=module.getAsJsonArray("slots");
            if(name.equals("butt")) {
                assertEquals(7,slots.size());
                assertFalse(slots.toString().contains("head_01"));
                assertFalse(recipe.has("requirement"));
            } else {
                assertEquals(8,slots.size());
                for(var variant:module.getAsJsonArray("variants")) {
                    var aspects=variant.getAsJsonObject().getAsJsonObject("aspects");
                    assertEquals(2,aspects.get("block_breaker").getAsInt());
                    assertEquals(2,aspects.get("breakable").getAsInt());
                }
                assertEquals("tetra:locked",recipe.getAsJsonObject("requirement").get("type").getAsString());
                assertEquals(4,recipe.getAsJsonArray("outcomes").get(0).getAsJsonObject().get("countFactor").getAsInt());
            }
        }
        assertEquals("universal/socket",data("schematics/universal/socket").getAsJsonArray("slots").get(0).getAsString());
    }
    @Test void honing() throws Exception {
        for(String path: java.util.List.of("efficiency","durability")) {
            var levels=JsonParser.parseString(Files.readString(Path.of(
                    "src/main/resources/data/tetra/improvements/universal/shared/"+path+".json"))).getAsJsonArray();
            assertEquals(3,levels.size());
            for(int level=1;level<=3;level++) {
                var step=levels.get(level-1).getAsJsonObject();
                assertEquals(level,step.get("level").getAsInt());
                assertEquals(level==1?0:-1,step.get("integrity").getAsInt());
                var op=data("schematics/universal/hone_"+path+"_"+level);
                assertTrue(op.get("hone").getAsBoolean());
                assertEquals(9,op.getAsJsonArray("slots").size());
                assertEquals(level,op.getAsJsonArray("outcomes").get(0).getAsJsonObject()
                    .getAsJsonObject("improvements").get("cth_hone/"+path).getAsInt());
            }
        }
    }
}
