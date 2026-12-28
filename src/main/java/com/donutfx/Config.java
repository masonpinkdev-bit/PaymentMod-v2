package com.donutfx;

import com.donutfx.core.Tiers;
import com.donutfx.core.Variant;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class Config {
    public boolean enabled = true, randomEffect = false, playerHead = true, holograms = true,
            sounds = true, screenOverlay = true, onlyOnDonut = true, debug = false;
    public long minimumPayment = 1_000_000L;
    public float particleDensity = 1f, swarmIntensity = 1f, animationSpeed = 1f, durationMultiplier = 1f,
            hologramScale = 1f, volume = 0.8f, cooldownSeconds = 0f, duplicateWindowSeconds = 1.5f;
    public int maxSimultaneous = 3, maxQuadsPerFrame = 20000;
    public List<Tiers.Tier> tiers = Tiers.defaults();
    public Map<Variant, Boolean> enabledVariants = new EnumMap<>(Variant.class);
    public Map<Variant, Float> variantVolume = new EnumMap<>(Variant.class);
    public Map<Variant, String[]> colors = new EnumMap<>(Variant.class);

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static Config current = new Config();
    public static String lastError = null;

    public static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("donutfx.json"); }

    public static void load() {
        lastError = null;
        try {
            if (Files.exists(path())) {
                Config c = GSON.fromJson(Files.readString(path()), Config.class);
                if (c != null) { c.fix(); current = c; }
            } else {
                current.fix();
                save();
            }
        } catch (IOException | RuntimeException e) {
            lastError = "Config error, kept previous settings: " + e.getMessage();
            current.fix();
        }
    }

    public static void save() {
        try { Files.writeString(path(), GSON.toJson(current)); }
        catch (IOException e) { lastError = "Could not save config: " + e.getMessage(); }
    }

    private void fix() {
        if (tiers == null || tiers.isEmpty()) tiers = Tiers.defaults();
        tiers.removeIf(Objects::isNull);
        for (Tiers.Tier t : tiers) {
            if (t.effect == null) t.effect = Variant.MONEY_STORM;
            t.seconds = clamp(t.seconds, 3, 60);
        }
        if (enabledVariants == null) enabledVariants = new EnumMap<>(Variant.class);
        if (variantVolume == null) variantVolume = new EnumMap<>(Variant.class);
        if (colors == null) colors = new EnumMap<>(Variant.class);
        for (Variant v : Variant.values()) {
            enabledVariants.putIfAbsent(v, true);
            variantVolume.putIfAbsent(v, 1f);
            colors.putIfAbsent(v, new String[]{String.format("#%06X", v.primary), String.format("#%06X", v.secondary)});
        }
        particleDensity = clamp(particleDensity, 0, 3);
        swarmIntensity = clamp(swarmIntensity, 0, 3);
        animationSpeed = clamp(animationSpeed, 0.25f, 3);
        durationMultiplier = clamp(durationMultiplier, 0.25f, 3);
        hologramScale = clamp(hologramScale, 0.25f, 3);
        volume = clamp(volume, 0, 1);
        maxSimultaneous = Math.max(1, Math.min(10, maxSimultaneous));
    }

    public int color(Variant v, int i) {
        try { return Integer.parseInt(colors.get(v)[i].replace("#", ""), 16) & 0xFFFFFF; }
        catch (RuntimeException e) { return i == 0 ? v.primary : v.secondary; }
    }

    static float clamp(float v, float lo, float hi) { return Float.isFinite(v) ? Math.max(lo, Math.min(hi, v)) : lo; }
}
