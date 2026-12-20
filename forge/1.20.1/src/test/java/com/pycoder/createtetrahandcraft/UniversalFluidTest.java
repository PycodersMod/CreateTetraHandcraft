package com.pycoder.createtetrahandcraft;

import com.pycoder.createtetrahandcraft.fluid.TransferMath;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UniversalFluidTest {
    @Test void shrinking() {
        assertEquals(1500,TransferMath.retained(1800,1500));
        assertEquals(500,TransferMath.retained(1800,500));
        assertEquals(0,TransferMath.retained(1800,0));
        assertEquals(1800,TransferMath.retained(1800,3000));
    }
    @Test void rate() {
        assertEquals(50,TransferMath.rate(50,1));
        assertEquals(100,TransferMath.rate(50,2));
        assertEquals(0,TransferMath.rate(50,0));
        assertEquals(1,TransferMath.rate(1,.2));
    }
}