package pl.visualsy.plus.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import pl.visualsy.plus.core.ConfigManager;
import pl.visualsy.plus.core.Module;
import pl.visualsy.plus.core.Modules;
import pl.visualsy.plus.core.UI;
import pl.visualsy.plus.hud.HudModule;

/** Drag HUD elements around. The real HUD stays visible underneath. */
public class HudEditor extends Screen {
    private HudModule drag, sel;
    private boolean snapX, snapY;
    private int ox, oy;

    public HudEditor() {
        super(Text.literal("HUD editor"));
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) {
        c.fill(0, 0, width, height, 0x55000000);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        for (Module m : Modules.ALL) {
            if (!(m instanceof HudModule h) || !h.enabled) continue;
            boolean hov = mx >= h.x && mx < h.x + h.w && my >= h.y && my < h.y + h.h;
            int col = (h == drag || h == sel || hov) ? UI.accent(255) : 0xAAFFFFFF;
            c.fill(h.x, h.y, h.x + h.w, h.y + h.h, 0x22FFFFFF);
            c.drawBorder(h.x, h.y, h.w, h.h, col);
            UI.text(c, h.name, h.x + 2, h.y - 10, col, true);
        }
        if (drag != null && snapX) c.fill(width / 2, 0, width / 2 + 1, height, UI.accent(160));
        if (drag != null && snapY) c.fill(0, height / 2, width, height / 2 + 1, UI.accent(160));
        if (sel != null) {
            String pos = sel.name + "  x=" + sel.x + " y=" + sel.y;
            UI.text(c, pos, (width - UI.w(pos)) / 2, 22, UI.accent(255), true);
        }
        String hint = "Drag = move (snaps to edges/centre)  |  Arrows = nudge (Shift = 5px)  |  R = reset selected  |  ESC = save";
        UI.text(c, hint, (width - UI.w(hint)) / 2, 8, 0xFFFFFFFF, true);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (btn == 0) {
            for (int i = Modules.ALL.size() - 1; i >= 0; i--) {
                if (!(Modules.ALL.get(i) instanceof HudModule h) || !h.enabled) continue;
                if (mx >= h.x && mx < h.x + h.w && my >= h.y && my < h.y + h.h) {
                    drag = h;
                    sel = h;
                    ox = (int) mx - h.x;
                    oy = (int) my - h.y;
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, btn);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        if (drag != null) {
            int nx = Math.max(0, Math.min((int) mx - ox, width - drag.w));
            int ny = Math.max(0, Math.min((int) my - oy, height - drag.h));
            int cx = (width - drag.w) / 2, cy = (height - drag.h) / 2;
            snapX = Math.abs(nx - cx) <= 4;
            snapY = Math.abs(ny - cy) <= 4;
            if (snapX) nx = cx;
            if (snapY) ny = cy;
            if (nx <= 4) nx = 0;
            if (ny <= 4) ny = 0;
            if (nx >= width - drag.w - 4) nx = width - drag.w;
            if (ny >= height - drag.h - 4) ny = height - drag.h;
            drag.x = nx;
            drag.y = ny;
            return true;
        }
        return super.mouseDragged(mx, my, btn, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        drag = null;
        snapX = snapY = false;
        return super.mouseReleased(mx, my, btn);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (sel != null) {
            int st = (mods & GLFW.GLFW_MOD_SHIFT) != 0 ? 5 : 1;
            switch (key) {
                case GLFW.GLFW_KEY_LEFT -> sel.x = Math.max(0, sel.x - st);
                case GLFW.GLFW_KEY_RIGHT -> sel.x = Math.min(width - sel.w, sel.x + st);
                case GLFW.GLFW_KEY_UP -> sel.y = Math.max(0, sel.y - st);
                case GLFW.GLFW_KEY_DOWN -> sel.y = Math.min(height - sel.h, sel.y + st);
                case GLFW.GLFW_KEY_R -> sel.resetPos();
                default -> { return super.keyPressed(key, scan, mods); }
            }
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void close() {
        ConfigManager.saveCurrent();
        super.close();
    }
}
