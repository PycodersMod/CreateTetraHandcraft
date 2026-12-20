package com.pycoder.createtetrahandcraft;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UniversalStatsTest {
    @Test void aggregate() {
        var empty = new UniversalStats(0,0,0,false);
        assertEquals(0, empty.efficiency());
        assertEquals(0, empty.parallel());
        var triple = new UniversalStats(3,0.9,0,true);
        assertEquals(1.9, triple.efficiency(), 1e-6);
        assertEquals(5, triple.parallel());
        assertEquals(12, new UniversalStats(8,2.4,0,true).parallel());
    }
    @Test void fluid() {
        var pair = new UniversalStats(2,0.6,2000,true);
        assertEquals(3000,pair.capacity());
        assertEquals(1,pair.parallel());
        assertEquals(1.6,pair.efficiency(),1e-6);
    }
}