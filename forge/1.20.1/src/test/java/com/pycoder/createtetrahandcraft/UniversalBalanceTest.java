package com.pycoder.createtetrahandcraft;

import com.google.gson.JsonParser;
import com.pycoder.createtetrahandcraft.data.ToolBalance;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UniversalBalanceTest {
    @Test void tintOverlay() {
        var base=ToolBalance.bundled();
        assertNull(base.material("oak","handle").tint());
        var changed=base.overlay(JsonParser.parseString("""
            {"materials":{"iron":{"tint":"#DEC0AB"}},"heads":{"mortar":{"iron":{"tint":"tetra"}}}}
            """).getAsJsonObject());
        assertNull(changed.material("iron","mortar").tint());
        assertEquals(0xDEC0AB,changed.material("iron","pointer").tint().intValue());
        assertThrows(IllegalArgumentException.class,()->base.overlay(JsonParser.parseString("""
            {"materials":{"iron":{"tint":"bad"}}}
            """).getAsJsonObject()));
    }
    @Test void defaultsAndOverrides() {
        var base=ToolBalance.bundled();
        assertEquals(5,base.material("oak","handle").base());
        assertEquals(0.3,base.material("iron","mortar").bonus());
        assertEquals(1250,base.material("gold","infusion_gun").capacity());
        assertEquals(6.5,base.value("reference_speed"));
        var changed=base.overlay(JsonParser.parseString("""
            {"materials":{"iron":{"bonus":0.4}},"heads":{"mortar":{"iron":{"bonus":0.6}}}}
            """).getAsJsonObject());
        assertEquals(0.6,changed.material("iron","mortar").bonus());
        assertEquals(0.4,changed.material("iron","pointer").bonus());
        assertEquals(1000,changed.material("iron","infusion_gun").capacity());
        assertEquals(0.3,base.material("iron","pointer").bonus());
        assertEquals(0.4,ToolBalance.parse(changed.json()).material("iron","pointer").bonus());
    }

    @Test void invalid() {
        for(String bad : new String[]{"-1","0","1.5","1e500","true","\"500\""}) {
            var patch=JsonParser.parseString("{\"materials\":{\"iron\":{\"capacity\":"+bad+"}}}").getAsJsonObject();
            assertThrows(IllegalArgumentException.class,()->ToolBalance.bundled().overlay(patch));
        }
    }
}
