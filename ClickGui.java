package pl.visualsy.plus.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import pl.visualsy.plus.core.ConfigManager;
import pl.visualsy.plus.core.Module;
import pl.visualsy.plus.core.Modules;
import pl.visualsy.plus.core.Setting;
import pl.visualsy.plus.core.UI;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.DoubleConsumer;

public class ClickGui extends Screen {
    private static final int W = 500, H = 320, SIDE = 112;
    private static final String[] TABS = {"Combat", "HUD", "Animations", "Sound", "World", "Client", "Configs", "Click GUI"};

    private static class Row {
        int x, y, w, h;
        boolean content;
        String tip;
        Runnable left, right;
        DoubleConsumer drag, wheel;

        boolean hit(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private final List<Row> rows = new ArrayList<>();
    private final Set<Module> open = new HashSet<>();
    private int tab = 0;
    private double scroll = 0;
    private int contentH, cTop, cBottom;
    private Row dragging;
    private String status = "";
    private long statusAt;

    public ClickGui() {
        super(Text.literal("Visualsy+"));
    }

    @Override
    public boolean shouldPause() { return false; }

    private Row add(int x, int y, int w, int h, boolean content) {
        Row r = new Row();
        r.x = x; r.y = y; r.w = w; r.h = h; r.content = content;
        rows.add(r);
        return r;
    }

    private static boolean over(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void status(String s) {
        status = s;
        statusAt = System.currentTimeMillis();
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        rows.clear();
        int x0 = (width - W) / 2, y0 = (height - H) / 2;

        UI.rrect(c, x0, y0, W, H, 6, 0xE8101018);
        UI.rrect(c, x0, y0, SIDE, H, 6, 0xF00B0B12);
        UI.rect(c, x0 + SIDE, y0 + 8, 1, H - 16, 0x30FFFFFF);
        UI.text(c, "Visualsy+", x0 + 14, y0 + 14, UI.accent(255), true);
        UI.text(c, "ClickGUI", x0 + 14, y0 + 26, 0xFF777788, false);

        for (int i = 0; i < TABS.length; i++) {
            int ty = y0 + 46 + i * 25;
            boolean sel = i == tab, hov = over(mx, my, x0 + 8, ty, SIDE - 16, 22);
            UI.rrect(c, x0 + 8, ty, SIDE - 16, 22, 4, sel ? UI.accent(70) : hov ? 0x22FFFFFF : 0x00000000);
            if (sel) UI.rect(c, x0 + 8, ty + 4, 2, 14, UI.accent(255));
            UI.text(c, TABS[i], x0 + 20, ty + 7, sel ? 0xFFFFFFFF : 0xFFAAAAAA, false);
            final int idx = i;
            add(x0 + 8, ty, SIDE - 16, 22, false).left = () -> { tab = idx; scroll = 0; };
        }

        int cx = x0 + SIDE + 12, cw = W - SIDE - 24;
        cTop = y0 + 12;
        cBottom = y0 + H - 30;
        c.enableScissor(cx - 2, cTop, cx + cw + 2, cBottom);
        int y = cTop - (int) scroll;
        switch (tab) {
            case 0 -> y = modules(c, Module.Category.COMBAT, cx, y, cw, mx, my);
            case 1 -> y = modules(c, Module.Category.HUD, cx, y, cw, mx, my);
            case 2 -> y = modules(c, Module.Category.ANIMATIONS, cx, y, cw, mx, my);
            case 3 -> y = modules(c, Module.Category.SOUND, cx, y, cw, mx, my);
            case 4 -> y = modules(c, Module.Category.WORLD, cx, y, cw, mx, my);
            case 5 -> y = modules(c, Module.Category.CLIENT, cx, y, cw, mx, my);
            case 6 -> y = configs(c, cx, y, cw, mx, my);
            default -> y = settingsTab(c, cx, y, cw, mx, my);
        }
        c.disableScissor();
        contentH = y + (int) scroll - cTop;
        scroll = MathHelper.clamp(scroll, 0, Math.max(0, contentH - (cBottom - cTop)));

        // footer: tooltip of hovered row, or last status message
        String tip = null;
        for (Row r : rows) {
            if (r.tip != null && r.hit(mx, my) && (!r.content || (my >= cTop && my <= cBottom))) tip = r.tip;
        }
        if (tip == null && System.currentTimeMillis() - statusAt < 4000) tip = status;
        if (tip != null) UI.text(c, tip, cx, y0 + H - 22, 0xFFB5B5C5, false);
    }

    private int modules(DrawContext c, Module.Category cat, int x, int y, int w, int mx, int my) {
        if (cat == Module.Category.HUD) {
            y = button(c, "Edit HUD positions", x, y, w, mx, my, () -> client.setScreen(new HudEditor()));
        }
        for (Module m : Modules.ALL) {
            if (m.cat != cat) continue;
            boolean hov = over(mx, my, x, y, w, 22) && my >= cTop && my <= cBottom;
            UI.rrect(c, x, y, w, 22, 4, hov ? 0x34FFFFFF : 0x20FFFFFF);
            UI.text(c, m.name, x + 8, y + 7, m.enabled ? 0xFFFFFFFF : 0xFFAFAFBB, false);
            if (!m.settings.isEmpty()) UI.text(c, open.contains(m) ? "v" : ">", x + w - 46, y + 7, 0x99FFFFFF, false);
            int sx = x + w - 32, sy = y + 6;
            UI.rrect(c, sx, sy, 24, 10, 5, m.enabled ? UI.accent(255) : 0xFF3A3A46);
            UI.rrect(c, m.enabled ? sx + 14 : sx + 2, sy + 2, 8, 6, 3, 0xFFFFFFFF);
            Row r = add(x, y, w, 22, true);
            r.tip = m.desc + "  (LMB toggle, RMB settings)";
            r.left = m::toggle;
            r.right = () -> { if (!open.remove(m)) open.add(m); };
            y += 24;
            if (open.contains(m)) {
                for (Setting s : m.settings) y = setting(c, s, x + 10, y, w - 10, mx, my);
                final Module mm = m;
                boolean rh = over(mx, my, x + 10, y, w - 10, 18) && my >= cTop && my <= cBottom;
                UI.rrect(c, x + 10, y, w - 10, 18, 3, rh ? 0x44FF5555 : 0x22FF5555);
                UI.text(c, "Reset " + m.name + " to defaults  (RMB on a setting resets just that one)", x + 16, y + 5, 0xFFFFB0B0, false);
                add(x + 10, y, w - 10, 18, true).left = mm::resetAll;
                y += 22;
            }
        }
        return y;
    }

    private int setting(DrawContext c, Setting s, int x, int y, int w, int mx, int my) {
        boolean hov = over(mx, my, x, y, w, 18) && my >= cTop && my <= cBottom;
        UI.rrect(c, x, y, w, 18, 3, hov ? 0x2CFFFFFF : 0x16FFFFFF);
        Row r = add(x, y, w, 18, true);
        switch (s.type) {
            case BOOL -> {
                UI.text(c, s.label, x + 6, y + 5, 0xFFD8D8E4, false);
                int bx = x + w - 18;
                UI.rect(c, bx, y + 4, 10, 10, 0xFF3A3A46);
                if (s.b) UI.rect(c, bx + 2, y + 6, 6, 6, UI.accent(255));
                r.left = () -> s.b = !s.b;
                r.right = s::reset;
            }
            case NUM -> {
                int fillCol = s.id.endsWith("_h")
                        ? (0x99000000 | MathHelper.hsvToRgb((float) (s.n / 360.0), 1f, 1f)) : UI.accent(90);
                UI.rrect(c, x, y, Math.max(0, (int) (w * s.fraction())), 18, 3, fillCol);
                UI.text(c, s.label, x + 6, y + 5, 0xFFD8D8E4, false);
                String v = s.display();
                UI.text(c, v, x + w - 6 - UI.w(v), y + 5, 0xFFFFFFFF, false);
                r.drag = mxv -> s.setFraction((mxv - x) / (double) w);
                r.right = s::reset;
                r.wheel = d -> s.setFraction(s.fraction() + d * Math.max(s.step, (s.max - s.min) / 100.0) / (s.max - s.min));
            }
            case MODE -> {
                UI.text(c, s.label, x + 6, y + 5, 0xFFD8D8E4, false);
                String v = "< " + s.modeName() + " >";
                UI.text(c, v, x + w - 6 - UI.w(v), y + 5, UI.accent(255), false);
                r.left = () -> s.mode = (s.mode + 1) % s.modes.length;
                r.right = () -> s.mode = (s.mode + s.modes.length - 1) % s.modes.length;
            }
        }
        return y + 20;
    }

    private int button(DrawContext c, String label, int x, int y, int w, int mx, int my, Runnable act) {
        boolean hov = over(mx, my, x, y, w, 22) && my >= cTop && my <= cBottom;
        UI.rrect(c, x, y, w, 22, 4, hov ? UI.accent(130) : UI.accent(70));
        UI.text(c, label, x + 8, y + 7, 0xFFFFFFFF, false);
        add(x, y, w, 22, true).left = act;
        return y + 26;
    }

    private int configs(DrawContext c, int x, int y, int w, int mx, int my) {
        y = button(c, "Save current settings as new config", x, y, w, mx, my, () -> {
            int i = 1;
            while (ConfigManager.list().contains("config" + i)) i++;
            ConfigManager.saveNamed("config" + i);
            status("Saved as config" + i);
        });
        y = button(c, "Export share code to clipboard  (/aura config share)", x, y, w, mx, my, () -> {
            String code = ConfigManager.export();
            client.keyboard.setClipboard(code);
            status("Share code copied (" + code.length() + " chars)");
        });
        y = button(c, "Import share code from clipboard  (/aura config load)", x, y, w, mx, my, () ->
                status(ConfigManager.importCode(client.keyboard.getClipboard()) ? "Config imported" : "Clipboard does not hold a valid code"));
        y = button(c, "Reset everything to defaults", x, y, w, mx, my, () -> {
            ConfigManager.resetAll();
            status("All settings reset");
        });
        y += 4;
        UI.text(c, "Saved configs   (LMB load, RMB delete)", x, y, 0xFF8E8EA0, false);
        y += 14;
        List<String> names = ConfigManager.list();
        if (names.isEmpty()) UI.text(c, "none yet", x + 6, y, 0xFF666676, false);
        for (String n : names) {
            boolean hov = over(mx, my, x, y, w, 20) && my >= cTop && my <= cBottom;
            UI.rrect(c, x, y, w, 20, 4, hov ? 0x34FFFFFF : 0x20FFFFFF);
            UI.text(c, n, x + 8, y + 6, 0xFFFFFFFF, false);
            Row r = add(x, y, w, 20, true);
            r.tip = "LMB load '" + n + "', RMB delete";
            r.left = () -> status(ConfigManager.loadNamed(n) ? "Loaded " + n : "Could not load " + n);
            r.right = () -> status(ConfigManager.deleteNamed(n) ? "Deleted " + n : "Could not delete " + n);
            y += 22;
        }
        return y;
    }

    private int settingsTab(DrawContext c, int x, int y, int w, int mx, int my) {
        for (Setting s : Modules.gui.settings) y = setting(c, s, x, y, w, mx, my);
        y += 4;
        y = button(c, "Edit HUD positions", x, y, w, mx, my, () -> client.setScreen(new HudEditor()));
        y += 4;
        UI.text(c, "Custom font: put a font provider (e.g. your .ttf) in a", x, y, 0xFF777788, false);
        UI.text(c, "resource pack at assets/visualsy_plus/font/custom.json", x, y + 11, 0xFF777788, false);
        return y + 26;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        for (int i = rows.size() - 1; i >= 0; i--) {
            Row r = rows.get(i);
            if (!r.hit(mx, my)) continue;
            if (r.content && (my < cTop || my > cBottom)) continue;
            if (btn == 0) {
                if (r.drag != null) {
                    dragging = r;
                    r.drag.accept(mx);
                }
                if (r.left != null) r.left.run();
            } else if (btn == 1 && r.right != null) {
                r.right.run();
            }
            return true;
        }
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        if (dragging != null && btn == 0) {
            dragging.drag.accept(mx);
            return true;
        }
        return super.mouseDragged(mx, my, btn, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        dragging = null;
        return super.mouseReleased(mx, my, btn);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        for (Row r : rows) {
            if (r.wheel != null && r.hit(mx, my) && my >= cTop && my <= cBottom) {
                r.wheel.accept(v);
                return true;
            }
        }
        scroll -= v * 18;
        return true;
    }

    @Override
    public void close() {
        ConfigManager.saveCurrent();
        super.close();
    }
}
