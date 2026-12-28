package com.donutfx.ui;

import com.donutfx.Config;
import com.donutfx.core.*;
import com.donutfx.fx.Effects;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

import java.util.function.*;

public final class MenuScreen extends Screen {
    private static int tab = 0;
    private static String custom = "10m";
    private static Variant selected = Variant.GOLDEN_GOD;
    private static final String[] TABS = {"Test", "Effects", "Settings", "Tiers"};

    public MenuScreen() { super(Text.literal("Donut Payment Effects")); }

    private final class Btn extends PressableWidget {
        private final Supplier<String> label; private final Runnable action; private float glow;
        Btn(int x, int y, int w, Supplier<String> label, Runnable action) {
            super(x, y, w, 18, Text.literal(label.get()));
            this.label = label; this.action = action;
        }
        @Override public void onPress() { action.run(); }
        @Override protected void renderWidget(DrawContext ctx, int mx, int my, float delta) {
            glow += ((isSelected() ? 1 : 0) - glow) * Math.min(1, delta * 0.4f);
            int x = getX(), y = getY();
            ctx.fill(x, y, x + width, y + height, 0xFF1C1826);
            ctx.fill(x, y, x + width, y + height, ((int) (glow * 110) << 24) | 0x8B3DFF);
            ctx.fill(x, y + height - 1, x + width, y + height, 0xFFE8B730);
            ctx.drawCenteredTextWithShadow(textRenderer, label.get(), x + width / 2, y + 5, 0xFFFFFFFF);
        }
        @Override protected void appendClickableNarrations(NarrationMessageBuilder b) { appendDefaultNarrations(b); }
    }

    private void button(int col, int row, Supplier<String> label, Runnable action) {
        addDrawableChild(new Btn(width / 2 - 154 + col * 158, 52 + row * 19, 150, label, action));
    }
    private void toggle(int col, int row, String name, BooleanSupplier get, Consumer<Boolean> set) {
        button(col, row, () -> name + ": " + (get.getAsBoolean() ? "§aON" : "§cOFF"), () -> { set.accept(!get.getAsBoolean()); Config.save(); });
    }
    private void cycle(int col, int row, String name, Supplier<Float> get, Consumer<Float> set, float... values) {
        button(col, row, () -> name + ": " + get.get(), () -> {
            float next = values[0];
            for (float v : values) if (v > get.get() + 0.001f) { next = v; break; }
            set.accept(next); Config.save();
        });
    }
    private void run(long amount, Variant v) { if (Effects.test(amount, v)) close(); }

    @Override protected void init() {
        Config c = Config.current;
        for (int i = 0; i < TABS.length; i++) {
            int n = i;
            addDrawableChild(new Btn(width / 2 - 154 + i * 78, 28, 74, () -> (tab == n ? "§6" : "") + TABS[n], () -> { tab = n; clearAndInit(); }));
        }
        if (tab == 0) {
            long[] amounts = {1, 5, 10, 25, 50, 100, 500};
            for (int i = 0; i < amounts.length; i++) {
                long m = amounts[i] * 1_000_000L;
                button(i % 2, i / 2, () -> "Test $" + m / 1_000_000 + "M", () -> run(m, null));
            }
            button(1, 3, () -> "Test random effect", () -> {
                var all = Variant.values();
                run(100_000_000L, all[(int) (Math.random() * all.length)]);
            });
            TextFieldWidget field = new TextFieldWidget(textRenderer, width / 2 - 154, 128, 150, 18, Text.literal("Amount"));
            field.setText(custom);
            field.setChangedListener(s -> custom = s);
            addDrawableChild(field);
            button(1, 4, () -> "Preview custom amount", () -> run(PaymentParser.parseAmount(custom), null));
            button(0, 5, () -> "Stop all effects", Effects::stopAll);
            button(1, 5, () -> "Reload config", () -> { Config.load(); clearAndInit(); });
        } else if (tab == 1) {
            Variant[] all = Variant.values();
            for (int i = 0; i < all.length; i++) {
                Variant v = all[i];
                button(i % 2, i / 2, () -> (selected == v ? "▶ " : "") + v.title, () -> selected = v);
            }
            button(0, 5, () -> "Test " + selected.title, () -> run(Math.max(100_000_000L, Config.current.minimumPayment), selected));
            toggle(1, 5, "Enabled", () -> Config.current.enabledVariants.get(selected), b -> Config.current.enabledVariants.put(selected, b));
            cycle(0, 6, "Effect volume", () -> Config.current.variantVolume.get(selected),
                    f -> Config.current.variantVolume.put(selected, f), 0f, 0.25f, 0.5f, 0.75f, 1f);
        } else if (tab == 2) {
            toggle(0, 0, "Mod", () -> c.enabled, b -> c.enabled = b);
            toggle(1, 0, "Random effects", () -> c.randomEffect, b -> c.randomEffect = b);
            toggle(0, 1, "Player head", () -> c.playerHead, b -> c.playerHead = b);
            toggle(1, 1, "Holograms", () -> c.holograms, b -> c.holograms = b);
            toggle(0, 2, "Sounds", () -> c.sounds, b -> c.sounds = b);
            toggle(1, 2, "Screen overlay", () -> c.screenOverlay, b -> c.screenOverlay = b);
            toggle(0, 3, "Only on DonutSMP", () -> c.onlyOnDonut, b -> c.onlyOnDonut = b);
            toggle(1, 3, "Debug log", () -> c.debug, b -> c.debug = b);
            cycle(0, 4, "Particles", () -> c.particleDensity, f -> c.particleDensity = f, 0.25f, 0.5f, 1f, 1.5f, 2f);
            cycle(1, 4, "Swarm", () -> c.swarmIntensity, f -> c.swarmIntensity = f, 0f, 0.5f, 1f, 1.5f, 2f);
            cycle(0, 5, "Speed", () -> c.animationSpeed, f -> c.animationSpeed = f, 0.5f, 1f, 1.5f, 2f);
            cycle(1, 5, "Duration", () -> c.durationMultiplier, f -> c.durationMultiplier = f, 0.5f, 1f, 1.5f, 2f);
            cycle(0, 6, "Hologram size", () -> c.hologramScale, f -> c.hologramScale = f, 0.5f, 0.75f, 1f, 1.5f, 2f);
            cycle(1, 6, "Volume", () -> c.volume, f -> c.volume = f, 0f, 0.25f, 0.5f, 0.8f, 1f);
            cycle(0, 7, "Cooldown (s)", () -> c.cooldownSeconds, f -> c.cooldownSeconds = f, 0f, 3f, 10f, 30f);
            cycle(1, 7, "Max at once", () -> (float) c.maxSimultaneous, f -> c.maxSimultaneous = f.intValue(), 1f, 2f, 3f, 5f);
            button(0, 8, () -> "Min: " + PaymentParser.format(c.minimumPayment), () -> {
                long[] o = {1_000_000, 5_000_000, 10_000_000, 50_000_000};
                long next = o[0];
                for (long v : o) if (v > c.minimumPayment) { next = v; break; }
                c.minimumPayment = next; Config.save();
            });
            button(1, 8, () -> "Open config file", () -> Util.getOperatingSystem().open(Config.path().toFile()));
        } else {
            for (int i = 0; i < Math.min(9, c.tiers.size()); i++) {
                Tiers.Tier t = c.tiers.get(i);
                button(0, i, () -> "Test " + PaymentParser.format(t.min) + "+", () -> run(t.min, null));
                button(1, i, () -> t.effect.title, () -> {
                    t.effect = Variant.values()[(t.effect.ordinal() + 1) % Variant.values().length];
                    Config.save();
                });
            }
        }
    }

    @Override public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        int x = width / 2 - 166;
        ctx.fill(x, 6, x + 332, 240, 0xE6100D18);
        ctx.fill(x, 6, x + 332, 8, 0xFFE8B730);
        ctx.fill(x, 8, x + 332, 9, 0xFF8B3DFF);
        ctx.drawCenteredTextWithShadow(textRenderer, "✦ DONUT PAYMENT EFFECTS ✦", width / 2, 15, 0xFFE8B730);
        String info = Config.lastError;
        if (info == null && tab == 0) {
            long v = PaymentParser.parseAmount(custom);
            Tiers.Tier t = v > 0 ? Effects.preview(v) : null;
            info = t == null ? "Custom amount: no effect" : "Custom amount → " + (Config.current.randomEffect ? "random effect" : t.effect.title);
        }
        if (info != null) ctx.drawCenteredTextWithShadow(textRenderer, info, width / 2, 228, 0xFFBBA8FF);
    }

    @Override public boolean shouldPause() { return false; }
}
