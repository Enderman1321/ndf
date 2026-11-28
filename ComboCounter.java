package pl.visualsy.plus.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import pl.visualsy.plus.combat.CombatTracker;
import pl.visualsy.plus.core.Modules;
import pl.visualsy.plus.core.Setting;
import pl.visualsy.plus.core.UI;

public class ComboCounter extends HudModule {
    private final Setting timeout = num("timeout", "Reset after (s)", 3, 1, 10, 0.5);
    private final Setting zero = bool("zero", "Show at zero", false);
    private final Setting pop = bool("pop", "Pop animation", true);
    private final Setting scale = num("scale", "Scale", 1.2, 0.8, 2.5, 0.1);
    private final Setting word = bool("word", "Show 'COMBO' label", true);

    public ComboCounter() {
        super("combo", "Combo Counter", "Counts your consecutive hits.", 6, 180);
        enabled = true;
        w = 60;
        h = 28;
    }

    public double timeout() { return timeout.n; }

    @Override
    public void draw(DrawContext c, float td) {
        int combo = CombatTracker.combo;
        if (combo <= 0 && !zero.b) return;
        float s = (float) scale.n;
        String num = "x" + combo;
        String lab = "COMBO";
        int bw = Math.max(UI.w(num) + 14, word.b ? UI.w(lab) + 14 : 0);
        int bh = word.b ? 30 : 20;
        w = Math.round(bw * s);
        h = Math.round(bh * s);

        float boost = 1f;
        if (pop.b) {
            long age = System.currentTimeMillis() - CombatTracker.comboChanged;
            if (age < 180) boost += 0.3f * (1f - age / 180f);
        }
        MatrixStack ms = c.getMatrices();
        ms.push();
        ms.translate(x, y, 0);
        ms.scale(s, s, 1f);
        Modules.style.panel(c, 0, 0, bw, bh);
        ms.push();
        float cx = bw / 2f, cy = word.b ? 14f : 10f;
        ms.translate(cx, cy, 0);
        ms.scale(boost, boost, 1f);
        Modules.style.text(c, num, -UI.w(num) / 2, -4, UI.accent(255));
        ms.pop();
        if (word.b) Modules.style.text(c, lab, (bw - UI.w(lab)) / 2, 19, 0xFFBDBDC8);
        ms.pop();
    }
}
