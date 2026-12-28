package com.donutfx.fx;

import com.donutfx.Config;
import com.donutfx.core.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.*;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.item.*;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

import java.util.*;

public final class Effects {
    private static final List<Celebration> ACTIVE = new ArrayList<>();
    private static final List<PositionedSoundInstance> PLAYING = new ArrayList<>();
    private static final Random RANDOM = new Random();
    private static long lastReal;

    public static void stopAll() {
        ACTIVE.clear();
        PLAYING.forEach(MinecraftClient.getInstance().getSoundManager()::stop);
        PLAYING.clear();
    }

    public static Tiers.Tier preview(long amount) {
        Config c = Config.current;
        if (amount < c.minimumPayment) return null;
        int i = Tiers.indexFor(c.tiers, amount);
        return i < 0 ? null : c.tiers.get(i);
    }

    public static void payment(String payer, long amount) {
        long now = System.currentTimeMillis();
        if (now - lastReal < Config.current.cooldownSeconds * 1000) return;
        if (start(payer, amount, null, false)) lastReal = now;
    }

    /** Test path: purely local, never sends a command or packet. forced may be null. */
    public static boolean test(long amount, Variant forced) {
        var player = MinecraftClient.getInstance().player;
        return player != null && start(player.getGameProfile().getName(), amount, forced, true);
    }

    private static boolean start(String payer, long amount, Variant forced, boolean test) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Config cfg = Config.current;
        Tiers.Tier tier = preview(amount);
        if (mc.player == null || tier == null) return false;
        Variant v = forced;
        if (v == null) {
            List<Variant> on = Arrays.stream(Variant.values()).filter(x -> cfg.enabledVariants.get(x)).toList();
            if (on.isEmpty()) return false;
            v = cfg.randomEffect || !cfg.enabledVariants.get(tier.effect) ? on.get(RANDOM.nextInt(on.size())) : tier.effect;
        }
        int rank = (int) cfg.tiers.stream().filter(x -> x.min < tier.min).count();
        Vec3d origin = mc.player.getPos().add(Vec3d.fromPolar(0, mc.player.getYaw()).multiply(9));
        while (ACTIVE.size() >= cfg.maxSimultaneous) ACTIVE.remove(0);
        ACTIVE.add(new Celebration(payer, amount, v, Math.min(rank, 6), test, origin, head(payer), tier.seconds * cfg.durationMultiplier));

        float vol = cfg.volume * cfg.variantVolume.get(v);
        if (cfg.sounds && vol > 0) {
            var sound = PositionedSoundInstance.master(SoundEvent.of(Identifier.of("donutfx", v.soundId())), 1f, vol);
            PLAYING.removeIf(s -> !mc.getSoundManager().isPlaying(s));
            PLAYING.add(sound);
            mc.getSoundManager().play(sound);
        }
        return true;
    }

    private static ItemStack head(String name) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ItemStack stack = new ItemStack(Items.PLAYER_HEAD);
        PlayerListEntry entry = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(name);
        if (entry != null) {
            stack.set(DataComponentTypes.PROFILE, new ProfileComponent(entry.getProfile()));
        } else {
            ProfileComponent byName = new ProfileComponent(Optional.of(name), Optional.empty(), new com.mojang.authlib.properties.PropertyMap());
            stack.set(DataComponentTypes.PROFILE, byName);
            byName.getFuture().thenAccept(full -> mc.execute(() -> stack.set(DataComponentTypes.PROFILE, full)));
        }
        return stack;
    }

    public static void renderWorld(WorldRenderContext ctx) {
        ACTIVE.removeIf(c -> c.age() >= c.seconds);
        MatrixStack ms = ctx.matrixStack();
        VertexConsumerProvider consumers = ctx.consumers();
        if (ACTIVE.isEmpty() || ms == null || consumers == null) return;
        Config cfg = Config.current;
        Camera cam = ctx.camera();
        Vector3f right = new Vector3f(1, 0, 0).rotate(cam.getRotation());
        Vector3f up = new Vector3f(0, 1, 0).rotate(cam.getRotation());

        for (Celebration c : ACTIVE) {
            float f = c.fade(), t = c.age() * cfg.animationSpeed;
            Vec3d rel = c.origin.subtract(cam.getPos());
            ms.push();
            ms.translate(rel.x, rel.y, rel.z);

            Draw d = new Draw(consumers.getBuffer(RenderLayer.getLightning()), ms.peek().getPositionMatrix(),
                    right, up, cfg.maxQuadsPerFrame / ACTIVE.size());
            Variants.draw(d, c, t, f);

            if (cfg.playerHead) {
                float size = (1.5f + c.tier * 0.2f) * f * (1 + 0.05f * (float) Math.sin(t * 4));
                renderHead(ms, consumers, c.head, 0, 3f, 0, size, t * 60);
                int orbit = Math.round(c.tier * 2 * cfg.swarmIntensity);
                for (int i = 0; i < orbit; i++) {
                    float g = (float) (i * Math.PI * 2 / orbit) + t;
                    renderHead(ms, consumers, c.head, (float) Math.cos(g) * 3, 2.4f + (float) Math.sin(t * 2 + i),
                            (float) Math.sin(g) * 3, 0.55f * f, -t * 120);
                }
            }
            if (cfg.holograms && f > 0.05f) {
                float s = cfg.hologramScale;
                int a = cfg.color(c.variant, 0), b = cfg.color(c.variant, 1);
                String amount = PaymentParser.format(c.amount);
                float bob = (float) Math.sin(t * 2) * 0.12f;
                label(ms, consumers, cam, amount, 5.1f + bob, 0.09f * s * (1.12f + 0.04f * (float) Math.sin(t * 5)), a, 0.25f * f);
                label(ms, consumers, cam, amount, 5.1f + bob, 0.09f * s, b, f);
                int typed = Math.min(c.payer.length(), (int) (c.age() * 12));
                label(ms, consumers, cam, c.payer.substring(0, typed), 4.4f + bob, 0.05f * s, 0xFFFFFF, f);
                label(ms, consumers, cam, (c.test ? "TEST  " : "") + "✦ " + c.variant.title.toUpperCase(Locale.ROOT) + " ✦",
                        6.1f + bob, 0.035f * s, a, f);
                for (int i = 0; i < 6; i++) {
                    double g = i * Math.PI / 3 + t * 0.8;
                    ms.push();
                    ms.translate(Math.cos(g) * 2.6, 0, Math.sin(g) * 2.6);
                    label(ms, consumers, cam, i % 2 == 0 ? "$" : "✦", 4.2f, 0.07f * s, b, 0.8f * f);
                    ms.pop();
                }
            }
            ms.pop();
        }
    }

    private static void renderHead(MatrixStack ms, VertexConsumerProvider vcp, ItemStack head, float x, float y, float z, float size, float yaw) {
        if (size <= 0.01f) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        ms.push();
        ms.translate(x, y, z);
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
        ms.scale(size, size, size);
        mc.getItemRenderer().renderItem(head, ModelTransformationMode.FIXED, LightmapTextureManager.MAX_LIGHT_COORDINATE,
                OverlayTexture.DEFAULT_UV, ms, vcp, mc.world, 0);
        ms.pop();
    }

    private static void label(MatrixStack ms, VertexConsumerProvider vcp, Camera cam, String s, float y, float scale, int rgb, float alpha) {
        int a = (int) (alpha * 255);
        if (a < 8 || s.isEmpty()) return;
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        ms.push();
        ms.translate(0, y, 0);
        ms.multiply(cam.getRotation());
        ms.scale(scale, -scale, scale);
        Text text = Text.literal(s);
        tr.draw(text, -tr.getWidth(text) / 2f, 0, (a << 24) | rgb, false, ms.peek().getPositionMatrix(), vcp,
                TextRenderer.TextLayerType.NORMAL, 0, LightmapTextureManager.MAX_LIGHT_COORDINATE);
        ms.pop();
    }

    public static void renderHud(DrawContext ctx) {
        if (ACTIVE.isEmpty() || !Config.current.screenOverlay) return;
        Celebration c = ACTIVE.get(ACTIVE.size() - 1);
        float age = c.age();
        if (age >= c.seconds) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        int color = Config.current.color(c.variant, 0);
        if (age < 0.5f) ctx.fill(0, 0, w, h, ((int) ((0.5f - age) * 200) << 24) | color);
        if (c.tier >= 2 && age < 3.5f) {
            int bar = (int) (h * 0.08f * Math.min(1, Math.min(age * 3, (3.5f - age) * 2)));
            ctx.fill(0, 0, w, bar, 0xFF000000);
            ctx.fill(0, h - bar, w, h, 0xFF000000);
        }
        if (age < 4) {
            var tr = MinecraftClient.getInstance().textRenderer;
            String msg = (c.test ? "[TEST] " : "") + c.payer + " paid you " + PaymentParser.format(c.amount);
            ctx.drawCenteredTextWithShadow(tr, msg, w / 2, h / 6, 0xFF000000 | Config.current.color(c.variant, 1));
        }
    }
}
