package com.pycoder.createtetrahandcraft;

import com.pycoder.createtetrahandcraft.processing.BatchPlanner;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class UniversalWorldTest {
    @Test void revalidateEveryOperation() {
        int[] count={0};
        int done=BatchPlanner.repeat(8,()->count[0]++<2);
        assertEquals(2,done);
        assertEquals(3,count[0]);
        assertEquals(0,BatchPlanner.repeat(0,()->fail("zero budget")));
    }
}