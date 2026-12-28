package com.donutfx.fx;

import com.donutfx.Config;
import org.joml.Vector3f;

import static com.donutfx.fx.Draw.p;
import static net.minecraft.util.math.MathHelper.cos;
import static net.minecraft.util.math.MathHelper.sin;

/** One distinct sequence per variant, relative to the celebration's ground point. */
final class Variants {
    private static final float TAU = (float) (Math.PI * 2);
    private static final float HEAD = 3f;

    private static int n(int base, float mult) { return Math.round(base * mult); }
    private static float rnd(int i, int salt) {
        float x = sin(i * 12.9898f + salt * 78.233f) * 43758.547f;
        return x - (float) Math.floor(x);
    }

    static void draw(Draw d, Celebration c, float t, float f) {
        Config cfg = Config.current;
        int a = cfg.color(c.variant, 0), b = cfg.color(c.variant, 1);
        float dens = cfg.particleDensity, swarm = cfg.swarmIntensity;
        int level = c.tier + 1;

        for (int i = 0; i < level; i++) {
            float k = c.age() - i * 0.25f;
            if (k > 0 && k < 1.6f) d.paint(i % 2 == 0 ? a : b, (1 - k / 1.6f) * f).ring(0.1f, k * 8, 0.35f, 0, 0, 48);
        }
        for (int i = 0; i < n(30 * level, swarm); i++) {
            float ang = rnd(i, 1) * TAU + t * (0.4f + rnd(i, 2)) * (i % 2 == 0 ? 1 : -1);
            float r = 3 + rnd(i, 3) * (2 + level * 0.5f);
            float y = 0.3f + rnd(i, 4) * 6 + sin(t * 2 + i) * 0.3f;
            d.paint(i % 3 == 0 ? b : a, 0.8f * f).dot(p(cos(ang) * r, y, sin(ang) * r), 0.04f + rnd(i, 5) * 0.05f);
        }
        for (int i = 0; i < 3; i++)
            d.paint(i == 1 ? b : a, 0.85f * f).ring(HEAD, 1f + i * 0.3f, 0.07f, 0.5f * i + sin(t + i) * 0.4f, t * (1 + i * 0.4f), 40);

        switch (c.variant) {
            case GOLDEN_GOD -> {
                int blocks = n(16, dens);
                for (int i = 0; i < blocks; i++) {
                    float g = i * TAU / blocks + t * 0.5f;
                    d.paint(a, 0.9f * f).cube(p(cos(g) * 4, 1.5f + sin(t * 2 + i) * 0.8f + i % 3, sin(g) * 4), 0.3f, t * 2 + i);
                }
                d.paint(b, 0.8f * f).ring(HEAD, 3.2f, 0.3f, 1.57f, t * 0.3f, 64);
                for (int i = 0; i < 24; i++) {
                    float g = i * TAU / 24 + t * 0.2f;
                    d.paint(b, 0.6f * f).line(p(cos(g) * 1.8f, HEAD + sin(g) * 1.8f, 0), p(cos(g) * 4.5f, HEAD + sin(g) * 4.5f, 0), 0.1f);
                }
            }
            case VOID_COLLAPSE -> {
                for (int i = 0; i < n(400, dens); i++) {
                    float life = (t * 0.25f + rnd(i, 7)) % 1f;
                    float r = 7 * (1 - life) + 0.4f, g = rnd(i, 8) * TAU + life * 9 + t;
                    d.paint(i % 4 == 0 ? b : a, life * f).dot(p(cos(g) * r, HEAD + (rnd(i, 9) - 0.5f) * r * 0.3f, sin(g) * r), 0.07f);
                }
                for (int i = 0; i < 5; i++) {
                    float r = 6 - ((t * 1.4f + i * 1.2f) % 6f);
                    d.paint(a, (1 - r / 6) * f).ring(HEAD, r, 0.2f, 0.35f, t * 3 + i, 48);
                }
            }
            case GALAXY -> {
                for (int arm = 0; arm < 4; arm++)
                    for (int i = 0; i < n(90, dens); i++) {
                        float r = 0.8f + rnd(i, arm) * 6, g = arm * TAU / 4 + r * 0.8f - t * 0.6f;
                        d.paint(rnd(i, 10) > 0.7f ? b : a, 0.9f * f).dot(p(cos(g) * r, 1.6f + r * 0.18f + rnd(i, 11) * 0.4f, sin(g) * r), 0.06f);
                    }
                for (int i = 0; i < 5; i++) {
                    float g = t * (0.9f - i * 0.12f) + i * 2, r = 2.5f + i;
                    d.paint(i % 2 == 0 ? a : b, f).dot(p(cos(g) * r, HEAD + sin(g * 0.7f) * 1.5f, sin(g) * r), 0.3f);
                    d.paint(b, 0.3f * f).ring(HEAD, r, 0.03f, 0, 0, 64);
                }
            }
            case DIVINE -> {
                d.paint(a, 0.7f * f).beam(0, 0, 40, 1.1f);
                for (int i = 0; i < 8; i++) {
                    float g = i * TAU / 8 + t * 0.15f;
                    d.paint(b, (0.5f + 0.3f * sin(t * 3 + i)) * f).beam(cos(g) * 6, sin(g) * 6, 20, 0.3f);
                }
                for (int i = 0; i < 4; i++) d.paint(b, 0.7f * f).ring(6 + i * 1.5f, 2 + i, 0.15f, 0.1f * sin(t + i), t * 0.4f, 64);
                for (int i = 0; i < n(120, dens); i++) {
                    float y = 10 - (t * (0.6f + rnd(i, 1)) + rnd(i, 2) * 10) % 10;
                    d.paint(a, 0.8f * f).dot(p((rnd(i, 3) - 0.5f) * 10, y, (rnd(i, 4) - 0.5f) * 10), 0.06f);
                }
            }
            case MONEY_STORM -> {
                for (int i = 0; i < n(150 + 40 * level, dens); i++) {
                    float fall = (t * (1.2f + rnd(i, 1)) + rnd(i, 2) * 9) % 9;
                    float g = rnd(i, 3) * TAU + t * 0.5f, r = 1.5f + rnd(i, 4) * 5;
                    Vector3f pos = p(cos(g) * r, 9 - fall, sin(g) * r);
                    Vector3f side = new Vector3f(d.right).mul(0.14f * Math.abs(cos(t * 6 + i)) + 0.02f), up = new Vector3f(d.up).mul(0.14f);
                    d.paint(b, f).quad(new Vector3f(pos).sub(side), new Vector3f(pos).add(up), new Vector3f(pos).add(side), new Vector3f(pos).sub(up));
                }
                for (int i = 0; i < 80; i++) {
                    float g = i * 0.3f + t * 3, y = i * 0.08f;
                    d.paint(a, 0.7f * f).dot(p(cos(g) * (1 + y * 0.4f), y, sin(g) * (1 + y * 0.4f)), 0.09f);
                }
            }
            case DIMENSIONAL -> {
                for (int i = 0; i < 7; i++) {
                    float z = -3 + i;
                    d.paint(i % 2 == 0 ? a : b, (0.8f - Math.abs(z) * 0.15f) * f)
                     .ring(HEAD, 2.5f + sin(t * 3 + i) * 0.4f, 0.18f, 1.5708f, t * 0.5f, 6 + i % 3 * 2);
                }
                for (int i = 0; i < 6; i++) d.paint(b, 0.6f * f).cube(p(0, HEAD, 0), 1.6f + i * 0.55f, t * (i % 2 == 0 ? 0.7f : -0.7f) + i);
                for (int i = 0; i < 4; i++) {
                    float k = (t * 0.7f + i * 0.25f) % 1f;
                    d.paint(a, (1 - k) * f).ring(0.2f, k * 9, 0.25f, 0, t, 4);
                }
            }
            case OVERLOAD -> {
                for (int i = 0; i < n(500, dens * swarm); i++) {
                    float k = (t * 0.5f + rnd(i, 1)) % 1f, g = rnd(i, 2) * TAU, e = (rnd(i, 3) - 0.5f) * 3, r = k * 11;
                    Vector3f q = p(cos(g) * cos(e) * r, HEAD + sin(e) * r, sin(g) * cos(e) * r);
                    d.paint(i % 3 == 0 ? b : a, (1 - k) * f).line(new Vector3f(q).mul(0.95f, 0.97f, 0.95f), q, 0.08f);
                }
                for (int i = 0; i < 12; i++) {
                    float g = i * TAU / 12 + t;
                    d.paint(i % 2 == 0 ? a : b, 0.7f * f).beam(cos(g) * 7, sin(g) * 7, 12 + 6 * sin(t * 4 + i), 0.25f);
                }
                for (int i = 0; i < 6; i++) d.paint(b, 0.6f * f).ring(HEAD, 3 + i * 0.8f, 0.1f, t * (0.5f + i * 0.2f), i, 64);
            }
            case ROYAL -> {
                float y0 = HEAD + 1.1f + sin(t * 2) * 0.1f;
                d.paint(b, f).ring(y0, 0.9f, 0.12f, 0, t, 32);
                for (int i = 0; i < 8; i++) {
                    float g = i * TAU / 8 + t, g2 = g + TAU / 16, g0 = g - TAU / 16;
                    Vector3f tip = p(cos(g), y0 + 0.9f, sin(g));
                    d.paint(b, f).line(p(cos(g0), y0, sin(g0)), tip, 0.1f);
                    d.line(p(cos(g2), y0, sin(g2)), tip, 0.1f);
                    d.paint(a, f).dot(tip, 0.14f);
                }
                float z = -2.5f;
                d.paint(b, 0.75f * f);
                float[][] s = {{-2,0,-2,6},{2,0,2,6},{-2,6,0,7.5f},{0,7.5f,2,6},{-2,2,2,2},{-3,0,-3,3},{3,0,3,3},{-3,3,-2,3},{2,3,3,3}};
                for (float[] l : s) d.line(p(l[0], l[1], z), p(l[2], l[3], z), 0.16f);
                for (int i = 0; i < n(150, dens); i++) {
                    float y = (t * 0.5f + rnd(i, 1) * 7) % 7;
                    d.paint(a, 0.8f * f).dot(p((rnd(i, 2) - 0.5f) * 9, y, (rnd(i, 3) - 0.5f) * 9), 0.07f);
                }
            }
            case PHOENIX -> {
                float flap = sin(t * 2.5f) * 0.6f;
                for (int side = -1; side <= 1; side += 2)
                    for (int i = 0; i < 18; i++) {
                        float x = side * (0.8f + i * 0.28f), y = HEAD + sin(i / 18f * 2.5f) * 1.6f + flap * i / 9f;
                        d.paint(i % 2 == 0 ? a : b, 0.85f * f).line(p(x, y, -0.5f), p(x + side * 0.6f, y - 1.2f - i * 0.08f, -0.5f), 0.18f);
                    }
                for (int i = 0; i < n(200, dens); i++) {
                    float k = (t * 0.6f + rnd(i, 1)) % 1f, g = rnd(i, 2) * TAU + k * 4;
                    d.paint(k < 0.5f ? b : a, (1 - k) * f).dot(p(cos(g) * (1 - k) * 2.5f, k * 7, sin(g) * (1 - k) * 2.5f), 0.1f);
                }
            }
            case STORM_CROWN -> {
                for (int i = 0; i < 24; i++) {
                    float g = i * TAU / 24 + t * 0.7f;
                    d.paint(a, 0.6f * f).dot(p(cos(g) * 4, 7 + sin(t + i) * 0.3f, sin(g) * 4), 0.6f);
                }
                int frame = (int) (t * 8);
                for (int bolt = 0; bolt < 5; bolt++) {
                    float g = rnd(bolt, frame) * TAU;
                    Vector3f prev = p(cos(g) * 4, 7, sin(g) * 4);
                    for (int i = 1; i <= 8; i++) {
                        Vector3f next = p(cos(g) * 4 + rnd(i, frame + bolt) - 0.5f, 7 - i * 0.875f, sin(g) * 4 + rnd(i, frame - bolt) - 0.5f);
                        d.paint(b, f).line(prev, next, 0.09f);
                        prev = next;
                    }
                }
            }
        }
    }
}
