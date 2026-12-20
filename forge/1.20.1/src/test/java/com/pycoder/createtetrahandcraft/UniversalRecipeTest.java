package com.pycoder.createtetrahandcraft;

import com.google.gson.*;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UniversalRecipeTest {
    JsonObject recipe(String id) throws Exception {
        return JsonParser.parseString(Files.readString(Path.of("src/main/resources/data/create_tetra_handcraft/recipes/"+id+".json"))).getAsJsonObject();
    }

    @Test void clockwise() throws Exception {
        var tool=recipe("universal_tool");
        var scroll=recipe("universal_scroll");
        assertEquals("create_tetra_handcraft:fixed_ring",tool.get("type").getAsString());
        assertEquals(tool.get("type"),scroll.get("type"));
        assertEquals(tool.get("pattern"),scroll.get("pattern"));
        assertFalse(tool.getAsJsonObject("result").has("nbt"));
        var replacement=JsonParser.parseString(Files.readString(Path.of("src/main/resources/data/tetra/replacements/cth_universal.json"))).getAsJsonArray().get(0).getAsJsonObject();
        assertEquals(tool.getAsJsonObject("result").get("item"),replacement.getAsJsonObject("predicate").getAsJsonArray("items").get(0));
        var modules=replacement.getAsJsonObject("modules");
        assertEquals(9,modules.size());
        String[] order="press_hammer mortar crusher_mortar stirring_staff pointer hand_saw bellows infusion_gun".split(" ");
        for(int i=0;i<8;i++) {
            String suffix="_0"+(i+1);
            String module="universal/"+order[i]+suffix;
            assertEquals(module,modules.getAsJsonArray("universal/head"+suffix).get(0).getAsString());
            assertEquals("cth_"+order[i]+"/iron",modules.getAsJsonArray("universal/head"+suffix).get(1).getAsString());
            String key="ABCDEFGH".substring(i,i+1);
            assertEquals(tool.getAsJsonObject("key").get(key),scroll.getAsJsonObject("key").get(key));
            assertEquals("create_hand_made:"+order[i],tool.getAsJsonObject("key").getAsJsonObject(key).get("item").getAsString());
        }
        var entry=scroll.getAsJsonObject("result").getAsJsonObject("nbt").getAsJsonObject("BlockEntityTag").getAsJsonArray("data").get(0).getAsJsonObject();
        assertFalse(entry.get("intricate").getAsBoolean());
        assertEquals("tetra:create_tetra_handcraft/universal",entry.getAsJsonArray("schematics").get(0).getAsString());
    }
}