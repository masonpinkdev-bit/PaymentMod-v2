package com.donutfx.core;

import java.util.HashMap;
import java.util.Map;

/** Drops the same chat line seen again within the window. */
public final class Dedup {
    private final Map<String, Long> seen = new HashMap<>();

    public boolean accept(String key, long now, long windowMs) {
        seen.values().removeIf(t -> now - t >= windowMs);
        return seen.putIfAbsent(key, now) == null;
    }
}
