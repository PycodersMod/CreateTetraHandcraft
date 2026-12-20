package com.pycoder.createtetrahandcraft;

/** Aggregate of a single head type. Only infusion heads contribute tank volume. */
public record UniversalStats(int count, double bonus, int volume, boolean precision) {
    public UniversalStats {
        if (count < 0 || count > 8 || volume < 0 || !Double.isFinite(bonus) || bonus < 0)
            throw new IllegalArgumentException("Invalid universal tool stats");
    }

    public double efficiency() {
        return count == 0 ? 0 : 1 + bonus;
    }

    public int parallel() {
        if (count == 0) return 0;
        return volume > 0 ? 1 : boosted(count);
    }

    public int capacity() {
        return count == 0 ? 0 : boosted(volume);
    }

    private int boosted(int value) {
        return precision ? Math.toIntExact((3L * value + 1) / 2) : value;
    }
}