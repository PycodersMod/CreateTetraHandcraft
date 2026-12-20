package com.pycoder.createtetrahandcraft.processing;

public final class BatchPlanner {
    private BatchPlanner() {}

    public static int count(int parallel, int inputs, int remaining) {
        return Math.max(0, Math.min(parallel, Math.min(inputs, remaining)));
    }

    public static int ticks(int normal, double speed) {
        if (!Double.isFinite(speed) || speed<=0) throw new IllegalArgumentException("Invalid speed");
        return Math.max(1,(int)Math.ceil(normal/speed));
    }

    public static int next(int current,int size) {
        return size<=1 || current>=size-1 ? 0 : current+1;
    }
    public static int repeat(int limit, java.util.function.BooleanSupplier commitOne) {
        int done=0;
        while(done<limit && commitOne.getAsBoolean()) done++;
        return done;
    }
}