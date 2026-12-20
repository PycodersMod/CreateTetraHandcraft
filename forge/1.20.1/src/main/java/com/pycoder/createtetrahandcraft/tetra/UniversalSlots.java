package com.pycoder.createtetrahandcraft.tetra;

import java.util.List;
import java.util.stream.IntStream;

/** Clockwise order also determines the default head and repair sequence. */
public record UniversalSlots(String key, int x, int y, boolean acceptsButt) {
    public static final List<UniversalSlots> ALL = List.of(
        new UniversalSlots("universal/head_01", 5,-25,false),
        new UniversalSlots("universal/head_02", 25,-5,true),
        new UniversalSlots("universal/head_03", 20,10,true),
        new UniversalSlots("universal/head_04", 10,20,true),
        new UniversalSlots("universal/head_05", -5,25,true),
        new UniversalSlots("universal/head_06", -25,5,true),
        new UniversalSlots("universal/head_07", -20,-10,true),
        new UniversalSlots("universal/head_08", -10,-20,true),
        new UniversalSlots("universal/handle", -16,16,false),
        new UniversalSlots("universal/socket", 16,-16,false));

    // Centers relative to the workpiece, independent of Tetra's left/right text anchors.
    public int radius() { return key.startsWith("universal/head_") ? 7 : 9; }

    public static int[] rows(int count) {
        if (count < 1 || count > 10) throw new IllegalArgumentException("Invalid stat count");
        if (count <= 4) return new int[]{count};
        if (count <= 8) return new int[]{count/2, (count+1)/2};
        return new int[]{3,count-6,3};
    }

    private static List<UniversalSlots> group(boolean major) {
        return major ? ALL.subList(0,9) : ALL.subList(9,10);
    }

    public static String[] keys(boolean major) {
        return group(major).stream().map(UniversalSlots::key).toArray(String[]::new);
    }

    public static int[] offsets(boolean major) {
        return group(major).stream().flatMapToInt(slot -> IntStream.of(slot.x,slot.y)).toArray();
    }
}
