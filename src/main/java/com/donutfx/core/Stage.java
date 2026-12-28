package com.donutfx.core;

public final class Stage {
    private static final long M = 1_000_000L;
    public static final long[] MIN = {M, 5*M, 10*M, 50*M, 100*M, 250*M, 500*M, 750*M, 1000*M, 2000*M,
            3000*M, 4000*M, 5000*M, 6000*M, 7000*M, 8000*M, 9000*M, 10000*M};
    public static int of(long amount) {
        int s = -1;
        while (s + 1 < MIN.length && amount >= MIN[s + 1]) s++;
        return s;
    }
    public static String label(int s) { return MIN[s] >= 1000*M ? MIN[s] / (1000*M) + "B" : MIN[s] / M + "M"; }
}
