package com.donutfx.hud;

import com.donutfx.core.PaymentParser;
import com.donutfx.core.Stage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Full-screen scenes, one per stage. Drawing only: nothing here touches the game or the computer. */
public final class Takeover {
    public record Show(String payer, long amount, boolean test, float seconds, ItemStack head) {}

    private static final String[] HEADLINES = {"YOU GOT PAID", "ERROR: TOO MUCH MONEY", "YOU CRACKED THE SCREEN",
        "SYSTEM OVERRIDE", "DOWNLOADING MONEY", "WE SAW THAT", "WHO SENT YOU THAT?", "SIGNAL LOST",
        "REALITY HAS SHATTERED", "IT IS PULLING YOU IN", "THE GAME IS TALKING", "REALITY.EXE STOPPED",
        "INVENTORY OVERFLOW", "DIMENSION BREACH", "EVERYONE IS STARING", "ASCENSION", "REALITY RESET IN", "YOU BROKE THE GAME"};

    private static GuiGraphicsExtractor g;
    private static Font font;
    private static int w, h;
    private static float t;

    private static float rnd(int i, int salt) {
        double x = Math.sin(i * 12.9898 + salt * 78.233) * 43758.547;
        return (float) (x - Math.floor(x));
    }
    private static int argb(int alpha, int rgb) { return (Math.max(8, Math.min(255, alpha)) << 24) | rgb; }

    private static void text(String s, float x, float y, float scale, int color) {
        scale = Math.min(scale, (w - 10f) / Math.max(1, font.width(s)));
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.text(font, s, -font.width(s) / 2, -4, color);
        g.pose().popMatrix();
    }
    private static void item(ItemStack stack, float x, float y, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.item(stack, -8, -8);
        g.pose().popMatrix();
    }
    private static void bar(float x, float y, float length, float thick, float degrees, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().rotate((float) Math.toRadians(degrees));
        g.fill(0, (int) (-thick / 2), (int) length, (int) Math.ceil(thick / 2), color);
        g.pose().popMatrix();
    }
    private static void window(int x, int y, String title, String body) {
        g.fill(x, y, x + 150, y + 46, 0xFF202028);
        g.fill(x, y, x + 150, y + 12, 0xFFB0203A);
        g.text(font, title, x + 4, y + 2, 0xFFFFFFFF);
        g.text(font, body, x + 6, y + 22, 0xFFDDDDDD);
    }

    public static void draw(GuiGraphicsExtractor ctx, Show c, float age) {
        int s = Stage.of(c.amount());
        float length = Math.min(c.seconds(), 7f + s * 0.4f);
        if (s < 0 || age >= length) return;
        Minecraft mc = Minecraft.getInstance();
        g = ctx; font = mc.font; t = age;
        w = ctx.guiWidth(); h = ctx.guiHeight();
        float fade = Math.max(0, Math.min(1, Math.min(age * 3, length - age)));
        int cx = w / 2, cy = h / 2;
        String who = c.payer(), sum = PaymentParser.format(c.amount());

        int[] back = {0x102A10, 0x200810, 0x05070A, 0x001800, 0x081020, 0x100000, 0x140022, 0x101010, 0x0A0A18,
                      0x000000, 0x080808, 0x0A2A8A, 0x1A1000, 0x0A0030, 0x002020, 0x3A2400, 0x200000, 0x000000};
        g.fill(0, 0, w, h, argb((int) (fade * (s == 0 ? 90 : 215)), back[s]));

        switch (s) {
            case 0 -> { for (int i = 0; i < 90; i++) item(new ItemStack(Items.GOLD_NUGGET), rnd(i,1) * w, (rnd(i,2) * h + t * (60 + 90 * rnd(i,3))) % h, 1 + rnd(i,4)); }
            case 1 -> { for (int i = 0; i < Math.min(24, (int) (t * 6)); i++) window((int) (rnd(i,1) * (w - 150)), (int) (rnd(i,2) * (h - 46)), "Warning", who + " sent " + sum); }
            case 2 -> { float grow = Math.min(1, t);
                for (int i = 0; i < 22; i++) { float x = cx, y = cy, a = i * 360f / 22;
                    for (int k = 0; k < 6; k++) { float len = Math.max(w, h) / 9f * grow, a2 = a + (rnd(i, k) - 0.5f) * 60;
                        bar(x, y, len, 2, a2, 0xFFE8F4FF);
                        x += Math.cos(Math.toRadians(a2)) * len; y += Math.sin(Math.toRadians(a2)) * len; } } }
            case 3 -> { String[] lines = {"> intercepting payment...", "> source: " + who, "> amount: " + sum, "> firewall: GONE", "> wallet: OVERLOADED", "> access granted"};
                for (int i = 0; i < 90; i++) g.text(font, rnd(i,5) > 0.5f ? "10110$01" : "$01$0110", (int) (rnd(i,1) * w), (int) ((rnd(i,2) * h + t * 80) % h), 0xFF0F6B20);
                for (int i = 0; i < Math.min(lines.length, (int) (t * 1.6f)); i++) g.text(font, lines[i], 16, 16 + i * 14, 0xFF3DFF6A); }
            case 4 -> { float p = Math.min(1, t / (length - 2));
                g.fill(cx - 122, cy + 30, cx + 122, cy + 46, 0xFFFFFFFF);
                g.fill(cx - 120, cy + 32, cx - 120 + (int) (240 * p), cy + 44, 0xFF3DDC68);
                text((int) (p * 100) + "%  of " + sum, cx, cy + 62, 1.5f, 0xFFFFFFFF);
                for (int i = 0; i < 40; i++) item(new ItemStack(Items.EMERALD), rnd(i,1) * w, h - ((rnd(i,2) * h + t * 120) % h), 1.5f); }
            case 5 -> { for (int i = 0; i < 12; i++) { float x = rnd(i,1) * w, y = rnd(i,2) * h, size = 14 + rnd(i,3) * 20;
                    if (t < i * 0.25f) continue;
                    for (int side = -1; side <= 1; side += 2) { float ex = x + side * size;
                        g.fill((int) (ex - size * .6f), (int) (y - size * .3f), (int) (ex + size * .6f), (int) (y + size * .3f), 0xFFFFFFFF);
                        float dx = (cx - ex) / w, dy = (cy - y) / h;
                        int px = (int) (ex + dx * size * .7f), py = (int) (y + dy * size * .3f);
                        g.fill(px - 3, py - 3, px + 3, py + 3, 0xFFCC0020); } } }
            case 6 -> { item(c.head(), cx, cy, Math.min(h / 20f, 2 + t * 4));
                text("I KNOW YOU SAW THAT", cx + (float) Math.sin(t * 2) * 30, h - 22, 2, 0xFFFF4466); }
            case 7 -> { for (int i = 0; i < 120; i++) { int y = (int) (rnd(i + (int) (t * 8), 1) * h), x = (int) (rnd(i + (int) (t * 8), 2) * w);
                    g.fill(x, y, x + 20 + (int) (rnd(i,3) * 90), y + 1 + i % 4, i % 3 == 0 ? 0x90FF0040 : i % 3 == 1 ? 0x9000FFFF : 0x70FFFFFF); } }
            case 8 -> { for (int x = 0; x < 10; x++) for (int y = 0; y < 6; y++) { int i = x * 6 + y;
                    float drop = Math.max(0, t - 1 - rnd(i,1) * 2), back2 = Math.max(0, Math.min(1, (length - 1 - t) / 2));
                    g.pose().pushMatrix();
                    g.pose().translate((x + .5f) * w / 10f, (y + .5f) * h / 6f + drop * drop * 40 * back2);
                    g.pose().rotate((float) Math.toRadians(drop * (rnd(i,2) - .5f) * 90 * back2));
                    g.fill(-w / 20 + 1, -h / 12 + 1, w / 20 - 1, h / 12 - 1, 0xC07FA8D8);
                    g.pose().popMatrix(); } }
            case 9 -> { for (int i = 0; i < 420; i++) { float life = (rnd(i,1) + t * 0.25f) % 1, r = (1 - life) * w * 0.7f + 20, a = rnd(i,2) * 6.283f + life * 8 + t;
                    int x = (int) (cx + Math.cos(a) * r), y = (int) (cy + Math.sin(a) * r * 0.6f);
                    g.fill(x, y, x + 3, y + 3, i % 3 == 0 ? 0xFFE040FB : 0xFF7B2CFF); } }
            case 10 -> { String[] chat = {"<Minecraft> uh", "<Minecraft> " + who + " just sent you " + sum, "<Minecraft> are you seeing this?", "<Minecraft> I was not built for this", "<Minecraft> please spend it slowly"};
                for (int i = 0; i < Math.min(chat.length, (int) (t * 0.9f) + 1); i++) text(chat[i], cx, h * 0.3f + i * 26, 1.8f, 0xFFFFFF55); }
            case 11 -> { text(":(", w * 0.15f, h * 0.25f, 8, 0xFFFFFFFF);
                text("Your reality ran into a problem.", cx, cy + 20, 2, 0xFFFFFFFF);
                text("Stop code: TOO_MUCH_MONEY  " + Math.min(100, (int) (t * 14)) + "% complete", cx, cy + 46, 1, 0xFFFFFFFF); }
            case 12 -> { ItemStack[] things = {new ItemStack(Items.GOLD_BLOCK), new ItemStack(Items.DIAMOND), new ItemStack(Items.EMERALD_BLOCK), new ItemStack(Items.NETHERITE_INGOT)};
                for (int i = 0; i < Math.min(260, (int) (t * 55)); i++) item(things[i % 4], rnd(i,1) * w, h - rnd(i,2) * Math.min(h, t * h / 6), 2); }
            case 13 -> { for (int i = 0; i < 14; i++) { float k = (i + t * 2) % 14, size = (float) Math.pow(1.45, k) * 6;
                    for (int side = 0; side < 4; side++) { double a = Math.toRadians(k * 14 + t * 20 + side * 90);
                        bar(cx + (float) Math.cos(a) * size, cy + (float) Math.sin(a) * size, size * 1.414f, 3, (float) Math.toDegrees(a) + 135, i % 2 == 0 ? 0xFF00E5FF : 0xFFFF3DCB); } } }
            case 14 -> { for (int x = 0; x < w; x += 44) for (int y = 0; y < h; y += 44)
                    if (rnd(x, y) < t / 3) item(c.head(), x + 22, y + 22 + (float) Math.sin(t * 3 + x + y) * 3, 2.2f); }
            case 15 -> { for (int i = 0; i < 36; i++) bar(cx, cy, w, 6 + (i % 3) * 5, i * 10 + t * 15, 0x80FFD447);
                item(c.head(), cx, h - (h / 2f) * Math.min(1, t / 3), 6);
                item(new ItemStack(Items.GOLDEN_HELMET), cx, h - (h / 2f) * Math.min(1, t / 3) - 56, 4); }
            case 16 -> { int left = Math.max(0, 5 - (int) t);
                text(left > 0 ? String.valueOf(left) : "RESET FAILED", cx, cy + 34, left > 0 ? 9 : 4, 0xFFFF3030);
                for (int i = 0; i < w; i += 24) { g.fill(i, 0, i + 12, 12, 0xFFFFCC00); g.fill(i, h - 12, i + 12, h, 0xFFFFCC00); } }
            default -> { for (int i = 0; i < 36; i++) bar(cx, cy, w, 4, i * 10 - t * 25, 0x605020FF);
                for (int i = 0; i < 220; i++) { float a = rnd(i,1) * 6.283f, r = (t * (60 + rnd(i,2) * 180)) % w;
                    item(new ItemStack(i % 2 == 0 ? Items.NETHER_STAR : Items.GOLD_INGOT), cx + (float) Math.cos(a) * r, cy + (float) Math.sin(a) * r, 1.5f); }
                for (int i = 0; i < 8; i++) window((int) (rnd(i,3) * (w - 150)), (int) (rnd(i,4) * (h - 46)), "FATAL", "10B+ DETECTED");
                item(c.head(), cx, cy + 40, 5 + (float) Math.sin(t * 3)); }
        }
        float pop = 1 + Math.max(0, 0.6f - t) * 2;
        text(HEADLINES[s], cx, h * 0.14f, (2.2f + s * 0.08f) * pop, 0xFFFFFFFF);
        text((c.test() ? "[TEST] " : "") + who + " paid you " + sum, cx, h * 0.82f, 2, 0xFFFFD447);
    }
}
