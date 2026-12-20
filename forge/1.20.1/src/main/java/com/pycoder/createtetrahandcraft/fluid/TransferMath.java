package com.pycoder.createtetrahandcraft.fluid;

public final class TransferMath {
    private TransferMath() {}
    public static int retained(int stored,int capacity) { return Math.max(0,Math.min(stored,capacity)); }
    public static int rate(double normal,double speed) {
        return speed>0 && normal>0 ? Math.max(1,(int)Math.round(Math.min(Integer.MAX_VALUE,normal*speed))) : 0;
    }
}