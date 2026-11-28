package pl.visualsy.plus.hud;

import net.minecraft.client.gui.DrawContext;
import pl.visualsy.plus.core.Module;
import pl.visualsy.plus.core.Setting;
import pl.visualsy.plus.core.UI;

/** Global look shared by every HUD panel. When disabled, the default glass style is used. */
public class HudStyle extends Module {
    private final Setting style = mode("style", "Style", 0, "Glass", "Solid", "Outline", "Minimal");
    private final Setting alpha = num("alpha", "Background opacity", 150, 0, 255, 5);
    private final Setting round = num("round", "Corner radius", 4, 0, 8, 1);
    private final Setting bar = bool("bar", "Accent line", true);
    private final Setting shadow = bool("shadow", "Text shadow", true);

    public HudStyle() {
        super("hudstyle", "Hud Style", "Look of all HUD panels (enable to customise).", Category.HUD);
        enabled = true;
    }

    public void panel(DrawContext c, int x, int y, int w, int h) {
        int s = enabled ? style.mode : 0;
        int r = enabled ? (int) round.n : 4;
        int a = enabled ? (int) alpha.n : 150;
        boolean line = !enabled || bar.b;
        switch (s) {
            case 0 -> {
                UI.rrect(c, x, y, w, h, r, (a << 24) | 0x0E0E16);
                if (line) UI.rect(c, x + r, y, Math.max(0, w - 2 * r), 1, UI.accent(255));
            }
            case 1 -> {
                UI.rrect(c, x, y, w, h, r, 0xFF15151D);
                if (line) UI.rect(c, x, y + 2, 2, Math.max(0, h - 4), UI.accent(255));
            }
            case 2 -> {
                UI.rrect(c, x, y, w, h, r, (a / 3) << 24);
                c.drawBorder(x, y, w, h, UI.accent(255));
            }
            default -> { }
        }
    }

    public void text(DrawContext c, String s, int x, int y, int color) {
        UI.text(c, s, x, y, color, !enabled || shadow.b || style.mode == 3);
    }
}
