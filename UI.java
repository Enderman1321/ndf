package pl.visualsy.plus.core;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class UI {
    private UI() {}

    // null = vanilla default font. "custom" can be overridden by a resource pack (see README).
    private static final Identifier[] FONTS = {
            null,
            Identifier.ofVanilla("uniform"),
            Identifier.ofVanilla("alt"),
            Identifier.ofVanilla("illageralt"),
            Identifier.of("visualsy_plus", "custom")
    };

    public static Text t(String s) {
        int f = Modules.gui == null ? 0 : Modules.gui.font.mode;
        Identifier id = FONTS[Math.max(0, Math.min(f, FONTS.length - 1))];
        MutableText m = Text.literal(s);
        return id == null ? m : m.setStyle(Style.EMPTY.withFont(id));
    }

    public static int w(String s) {
        return MinecraftClient.getInstance().textRenderer.getWidth(t(s));
    }

    public static void text(DrawContext c, String s, int x, int y, int color, boolean shadow) {
        c.drawText(MinecraftClient.getInstance().textRenderer, t(s), x, y, color, shadow);
    }

    public static int accent(int alpha) {
        if (Modules.gui == null) return ((alpha & 255) << 24) | 0x8C6BFF;
        return Modules.gui.accent.argb(alpha);
    }

    public static void rect(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x, y, x + w, y + h, color);
    }

    public static void rrect(DrawContext c, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        if (r <= 0 || w < 2 * r || h < 2 * r) {
            c.fill(x, y, x + w, y + h, color);
            return;
        }
        c.fill(x + r, y, x + w - r, y + h, color);
        c.fill(x, y + r, x + r, y + h - r, color);
        c.fill(x + w - r, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
            c.fill(x + inset, y + i, x + r, y + i + 1, color);
            c.fill(x + w - r, y + i, x + w - inset, y + i + 1, color);
            c.fill(x + inset, y + h - 1 - i, x + r, y + h - i, color);
            c.fill(x + w - r, y + h - 1 - i, x + w - inset, y + h - i, color);
        }
    }
}
