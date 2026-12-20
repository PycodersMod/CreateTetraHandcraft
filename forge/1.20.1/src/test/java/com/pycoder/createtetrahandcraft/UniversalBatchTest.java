package com.pycoder.createtetrahandcraft;

import org.junit.jupiter.api.Test;
import com.pycoder.createtetrahandcraft.processing.BatchPlanner;
import static org.junit.jupiter.api.Assertions.*;

class UniversalBatchTest {
    @Test void boundedByInputsAndDurability() {
        assertEquals(2,BatchPlanner.count(12,2,100));
        assertEquals(3,BatchPlanner.count(12,64,3));
        assertEquals(0,BatchPlanner.count(0,64,3));
        assertEquals(12,BatchPlanner.count(12,64,100));
    }
    @Test void independentOfBatchSize() {
        assertEquals(40,BatchPlanner.ticks(40,1));
        assertEquals(21,BatchPlanner.ticks(41,2));
        assertEquals(1,BatchPlanner.ticks(10,100));
    }
    @Test void cycleAll() {
        assertEquals(36,BatchPlanner.next(35,63));
        assertEquals(0,BatchPlanner.next(62,63));
        assertEquals(0,BatchPlanner.next(0,0));
    }
}