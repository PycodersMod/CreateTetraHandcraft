package com.pycoder.createtetrahandcraft;

import com.pycoder.createtetrahandcraft.tetra.UniversalSlots;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UniversalSlotsTest {
    @Test void geometry() {
        var slots = UniversalSlots.ALL;
        assertEquals(10,slots.size());
        assertEquals(10,slots.stream().map(UniversalSlots::key).distinct().count());
        assertEquals("universal/head_01",slots.get(0).key());
        assertFalse(slots.get(0).acceptsButt());
        assertEquals(7,slots.stream().filter(UniversalSlots::acceptsButt).count());
        for(var a:slots) for(var b:slots) if(a!=b)
            assertTrue(Math.abs(a.x()-b.x())+Math.abs(a.y()-b.y()) > a.radius()+b.radius());
        for(var a:slots) {
            assertTrue(Math.abs(a.x())+Math.abs(a.y())>18+a.radius());
            for(int sign:new int[]{1,-1})
                assertTrue(slots.stream().anyMatch(b->b.x()==sign*a.y() && b.y()==sign*a.x() && b.radius()==a.radius()));
        }
        assertArrayEquals(new int[]{3,4,3},UniversalSlots.rows(10));
        for(int n=3;n<=10;n++){
            var rows=UniversalSlots.rows(n);
            assertEquals(n,java.util.Arrays.stream(rows).sum());
            assertTrue(java.util.Arrays.stream(rows).max().getAsInt()<=4);
        }
        assertEquals(18,UniversalSlots.offsets(true).length);
        assertEquals(2,UniversalSlots.offsets(false).length);
    }
}