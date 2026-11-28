package pl.visualsy.plus.core;

import net.minecraft.util.math.MathHelper;

/** Hue / saturation / rainbow trio used wherever a module needs a colour. */
public class ColorSet {
    public final Setting rainbow, hue, sat;

    public ColorSet(Setting rainbow, Setting hue, Setting sat) {
        this.rainbow = rainbow;
        this.hue = hue;
        this.sat = sat;
    }

    public int rgb() {
        double h = rainbow.b ? (System.currentTimeMillis() % 5000L) / 5000.0 * 360.0 : hue.n;
        return MathHelper.hsvToRgb((float) (h / 360.0), (float) (sat.n / 100.0), 1.0f);
    }

    public int argb(int alpha) {
        return ((alpha & 255) << 24) | rgb();
    }
}
