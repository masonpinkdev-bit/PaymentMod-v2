package com.donutfx.core;

import java.util.List;

public final class Tiers {
    public static final class Tier {
        public long min; public Variant effect; public float seconds;
        public Tier() {}
        public Tier(long min, Variant effect, float seconds) { this.min = min; this.effect = effect; this.seconds = seconds; }
    }

    /** Index of the highest tier whose minimum is met; file order does not matter. */
    public static int indexFor(List<Tier> tiers, long amount) {
        int best = -1;
        for (int i = 0; i < tiers.size(); i++)
            if (amount >= tiers.get(i).min && (best < 0 || tiers.get(i).min > tiers.get(best).min)) best = i;
        return best;
    }

    public static List<Tier> defaults() {
        long m = 1_000_000L;
        return new java.util.ArrayList<>(List.of(
            new Tier(m, Variant.MONEY_STORM, 8), new Tier(5 * m, Variant.DIVINE, 10),
            new Tier(10 * m, Variant.GALAXY, 12), new Tier(25 * m, Variant.DIMENSIONAL, 13),
            new Tier(50 * m, Variant.ROYAL, 14), new Tier(100 * m, Variant.VOID_COLLAPSE, 16),
            new Tier(500 * m, Variant.OVERLOAD, 20)));
    }
}
