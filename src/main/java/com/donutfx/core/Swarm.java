package com.donutfx.core;

/** Swarm formations as pure math, so they work on any Minecraft version. */
public final class Swarm {
    private static final double TAU = Math.PI * 2;

    /** Writes x,y,z of particle i of n into out, relative to the ground point. t is seconds. */
    public static void position(int i, int n, int tier, double t, float[] out) {
        double u = (i + 0.5) / n, golden = i * 2.399963229728653;
        // sphere shell around the head
        double sy = 1 - 2 * u, sr = Math.sqrt(1 - sy * sy), rad = 3.5 + tier * 0.45;
        double[] sphere = {Math.cos(golden + t) * sr * rad, 4 + sy * rad, Math.sin(golden + t) * sr * rad};
        // tornado
        double h = (u + t * 0.12) % 1, tr = 0.6 + h * (3 + tier * 0.5), ta = golden + t * (4 - h * 2);
        double[] tornado = {Math.cos(ta) * tr, h * (8 + tier), Math.sin(ta) * tr};
        // double helix
        double k = (u + t * 0.08) % 1, ha = k * TAU * 4 + t * 2 + (i % 2) * Math.PI, hr = 3 + Math.sin(i * 7.1) * 0.35;
        double[] helix = {Math.cos(ha) * hr, k * (9 + tier), Math.sin(ha) * hr};
        double[][] shapes = {sphere, tornado, helix};

        // hold each shape for 3 s, then morph into the next
        double phase = t / 3.0;
        int from = (int) Math.floor(phase) % 3, to = (from + 1) % 3;
        double m = Math.max(0, (phase - Math.floor(phase) - 0.6) / 0.4);
        m = m * m * (3 - 2 * m);
        for (int a = 0; a < 3; a++) out[a] = (float) (shapes[from][a] * (1 - m) + shapes[to][a] * m);
    }

    public static int count(int tier, float intensity) {
        return Math.max(0, Math.round((250 + 250 * tier) * intensity));
    }
}
