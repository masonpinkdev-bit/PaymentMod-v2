package com.donutfx;

import com.donutfx.core.*;
import com.donutfx.hud.Takeover;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public final class DonutFxClient implements ClientModInitializer {
    private static final Dedup DEDUP = new Dedup();
    private static Takeover.Show show;
    private static SimpleSoundInstance playing;
    private static long started, lastPaid;

    @Override
    public void onInitializeClient() {
        Config.load();
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> onLine(message.getString()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> stop());
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("donutfx", "takeover"), (graphics, delta) -> {
            if (show == null || !Config.current.screenOverlay) return;
            var player = Minecraft.getInstance().player;
            float age = (System.nanoTime() - started) / 1e9f;
            // get out of the way if you are being attacked
            if (player == null || player.hurtTime > 0 || age >= show.seconds()) { show = null; return; }
            Takeover.draw(graphics, show, age);
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(literal("donutfx")
                .then(literal("stop").executes(c -> { stop(); return 1; }))
                .then(literal("reload").executes(c -> { Config.load(); return 1; }))
                .then(literal("test").then(argument("amount", StringArgumentType.word()).executes(c -> {
                    long v = PaymentParser.parseAmount(StringArgumentType.getString(c, "amount"));
                    var player = Minecraft.getInstance().player;
                    if (player != null && Stage.of(v) >= 0) play(player.getGameProfile().name(), v, true);
                    return 1;
                })))));
    }

    private static void stop() {
        show = null;
        if (playing != null) Minecraft.getInstance().getSoundManager().stop(playing);
        playing = null;
    }

    private static void play(String payer, long amount, boolean test) {
        Config cfg = Config.current;
        int stage = Stage.of(amount);
        stop();
        ItemStack head = new ItemStack(Items.PLAYER_HEAD);
        head.set(DataComponents.PROFILE, ResolvableProfile.createUnresolved(payer));
        show = new Takeover.Show(payer, amount, test, Math.min(20f, 7f + stage * 0.4f) * cfg.durationMultiplier, head);
        started = System.nanoTime();
        Variant v = Variant.values()[stage % Variant.values().length];
        float volume = cfg.volume * cfg.variantVolume.get(v);
        if (cfg.sounds && volume > 0) {
            var event = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("donutfx", v.soundId()));
            playing = SimpleSoundInstance.forUI(event, 1f, volume);
            Minecraft.getInstance().getSoundManager().play(playing);
        }
    }

    private static boolean onDonut() {
        var server = Minecraft.getInstance().getCurrentServer();
        if (server == null) return false;
        String host = server.ip.toLowerCase(java.util.Locale.ROOT).replaceFirst(":\\d+$", "").replaceFirst("\\.$", "");
        return host.equals("donutsmp.net") || host.endsWith(".donutsmp.net");
    }

    private static void onLine(String line) {
        Config cfg = Config.current;
        if (!cfg.enabled || (cfg.onlyOnDonut && !onDonut())) return;
        PaymentParser.parse(line).ifPresent(p -> {
            long now = System.currentTimeMillis();
            if (p.amount() < cfg.minimumPayment || Stage.of(p.amount()) < 0) return;
            if (now - lastPaid < cfg.cooldownSeconds * 1000) return;
            if (!DEDUP.accept(line, now, (long) (cfg.duplicateWindowSeconds * 1000))) return;
            lastPaid = now;
            play(p.payer(), p.amount(), false);
        });
    }
}
