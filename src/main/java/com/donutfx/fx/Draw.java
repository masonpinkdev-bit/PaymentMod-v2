package com.donutfx.fx;

import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Glowing primitives with a per-frame quad budget. Nothing is spawned into the world. */
final class Draw {
    private final VertexConsumer vc; private final Matrix4f m;
    private int budget;
    private int color = 0xFFFFFF; private float alpha = 1;
    final Vector3f right, up;

    Draw(VertexConsumer vc, Matrix4f m, Vector3f right, Vector3f up, int budget) {
        this.vc = vc; this.m = m; this.right = right; this.up = up; this.budget = budget;
    }
    Draw paint(int c, float a) { color = c; alpha = Math.max(0, Math.min(1, a)); return this; }

    private void v(Vector3f p) {
        vc.vertex(m, p.x, p.y, p.z).color((color >> 16) & 255, (color >> 8) & 255, color & 255, (int) (alpha * 255));
    }
    void quad(Vector3f a, Vector3f b, Vector3f c, Vector3f d) {
        if (budget <= 0 || alpha <= 0.01f) return;
        budget--;
        v(a); v(b); v(c); v(d);
        v(d); v(c); v(b); v(a);
    }
    static Vector3f p(double x, double y, double z) { return new Vector3f((float) x, (float) y, (float) z); }

    void dot(Vector3f c, float s) {
        Vector3f r = new Vector3f(right).mul(s), u = new Vector3f(up).mul(s);
        quad(new Vector3f(c).sub(r), new Vector3f(c).add(u), new Vector3f(c).add(r), new Vector3f(c).sub(u));
    }
    void line(Vector3f a, Vector3f b, float w) {
        Vector3f side = new Vector3f(b).sub(a).cross(new Vector3f(right).cross(up));
        if (side.lengthSquared() < 1e-6f) side.set(right);
        side.normalize(w / 2);
        quad(new Vector3f(a).add(side), new Vector3f(b).add(side), new Vector3f(b).sub(side), new Vector3f(a).sub(side));
    }
    void ring(float y, float radius, float width, float tilt, float spin, int segments) {
        Vector3f[] in = new Vector3f[segments + 1], out = new Vector3f[segments + 1];
        for (int i = 0; i <= segments; i++) {
            double a = Math.PI * 2 * i / segments;
            in[i] = p(Math.cos(a) * radius, 0, Math.sin(a) * radius).rotateX(tilt).rotateY(spin).add(0, y, 0);
            out[i] = p(Math.cos(a) * (radius + width), 0, Math.sin(a) * (radius + width)).rotateX(tilt).rotateY(spin).add(0, y, 0);
        }
        for (int i = 0; i < segments; i++) quad(in[i], out[i], out[i + 1], in[i + 1]);
    }
    void cube(Vector3f c, float s, float spin) {
        Vector3f[] k = new Vector3f[8];
        for (int i = 0; i < 8; i++)
            k[i] = p((i & 1) == 0 ? -s : s, (i & 2) == 0 ? -s : s, (i & 4) == 0 ? -s : s).rotateY(spin).rotateX(spin * 0.6f).add(c);
        int[][] edges = {{0,1},{2,3},{4,5},{6,7},{0,2},{1,3},{4,6},{5,7},{0,4},{1,5},{2,6},{3,7}};
        for (int[] e : edges) line(k[e[0]], k[e[1]], s * 0.25f);
    }
    void beam(float x, float z, float height, float w) {
        line(p(x, 0, z), p(x, height, z), w);
        float a = alpha; alpha = a * 0.35f;
        line(p(x, 0, z), p(x, height, z), w * 3);
        alpha = a;
    }
}
