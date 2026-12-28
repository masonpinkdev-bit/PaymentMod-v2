package com.donutfx.fx;

import com.donutfx.core.Variant;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;

final class Celebration {
    final String payer; final long amount; final Variant variant; final int tier; final boolean test;
    final Vec3d origin; final ItemStack head; final float seconds; final long start = System.nanoTime();

    Celebration(String payer, long amount, Variant variant, int tier, boolean test, Vec3d origin, ItemStack head, float seconds) {
        this.payer = payer; this.amount = amount; this.variant = variant; this.tier = tier; this.test = test;
        this.origin = origin; this.head = head; this.seconds = seconds;
    }
    float age() { return (System.nanoTime() - start) / 1e9f; }
    /** 0..1, eases in over 1.2s and out over the last 1.5s. */
    float fade() {
        float a = age(), f = Math.max(0f, Math.min(1f, Math.min(a / 1.2f, (seconds - a) / 1.5f)));
        return f * f * (3 - 2 * f);
    }
}
