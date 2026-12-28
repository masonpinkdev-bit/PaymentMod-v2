package com.donutfx;

import com.donutfx.core.*;
import com.donutfx.fx.Effects;
import com.donutfx.ui.MenuScreen;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class DonutFxClient implements ClientModInitializer {
    private static final Logger LOG = LoggerFactory.getLogger("donutfx");
    private static final Dedup DEDUP = new Dedup();

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.donutfx.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.donutfx"));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.wasPressed()) mc.setScreen(new MenuScreen());
        });
        // Server/system messages only: signed player chat arrives on the CHAT event and is ignored.
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> onLine(message.getString()));
        WorldRenderEvents.AFTER_ENTITIES.register(Effects::renderWorld);
        HudRenderCallback.EVENT.register((ctx, tick) -> Effects.renderHud(ctx));
        ClientPlayConnectionEvents.DISCONNECT.register((h, mc) -> Effects.stopAll());

        ClientCommandRegistrationCallback.EVENT.register((d, access) -> d.register(literal("donutfx")
                .executes(c -> { MinecraftClient mc = c.getSource().getClient(); mc.send(() -> mc.setScreen(new MenuScreen())); return 1; })
                .then(literal("stop").executes(c -> { Effects.stopAll(); return 1; }))
                .then(literal("reload").executes(c -> {
                    Config.load();
                    c.getSource().sendFeedback(Text.literal(Config.lastError == null ? "Config reloaded" : Config.lastError));
                    return 1;
                }))
                .then(literal("test").then(argument("amount", StringArgumentType.word()).executes(c -> {
                    long v = PaymentParser.parseAmount(StringArgumentType.getString(c, "amount"));
                    if (v <= 0) c.getSource().sendError(Text.literal("Use e.g. 5m, 100m, 2500000"));
                    else if (!Effects.test(v, null)) c.getSource().sendError(Text.literal("Below the lowest tier or minimum"));
                    return 1;
                })))));
    }

    private static boolean onDonut() {
        var server = MinecraftClient.getInstance().getCurrentServerEntry();
        if (server == null) return false;
        String host = server.address.toLowerCase(java.util.Locale.ROOT).replaceFirst(":\\d+$", "").replaceFirst("\\.$", "");
        return host.equals("donutsmp.net") || host.endsWith(".donutsmp.net");
    }

    private static void onLine(String line) {
        Config cfg = Config.current;
        if (cfg.debug && line.contains("$")) LOG.info("chat line: [{}]", line);
        if (!cfg.enabled || (cfg.onlyOnDonut && !onDonut())) return;
        PaymentParser.parse(line).ifPresent(p -> {
            if (p.amount() < cfg.minimumPayment) return;
            long window = (long) (cfg.duplicateWindowSeconds * 1000);
            if (!DEDUP.accept(line, System.currentTimeMillis(), window)) return;
            Effects.payment(p.payer(), p.amount());
        });
    }
}
