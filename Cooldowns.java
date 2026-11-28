package pl.visualsy.plus.hud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import pl.visualsy.plus.core.Modules;
import pl.visualsy.plus.core.Setting;
import pl.visualsy.plus.core.UI;

import java.util.ArrayList;
import java.util.List;

public class Cooldowns extends HudModule {
    private final Setting pearl = bool("pearl", "Ender pearl", true);
    private final Setting gapple = bool("gapple", "Golden apples", true);
    private final Setting chorus = bool("chorus", "Chorus fruit", true);
    private final Setting shield = bool("shield", "Shield", true);
    private final Setting wind = bool("wind", "Wind charge", true);
    private final Setting mace = bool("mace", "Mace", false);

    private ItemStack[] stacks;
    private Setting[] flags;

    public Cooldowns() {
        super("cooldowns", "Cooldowns", "Item cooldowns (pearl, gapple, shield...).", 6, 150);
        enabled = true;
        w = 96;
        h = 20;
    }

    private void init() {
        if (stacks != null) return;
        stacks = new ItemStack[]{
                new ItemStack(Items.ENDER_PEARL), new ItemStack(Items.GOLDEN_APPLE),
                new ItemStack(Items.ENCHANTED_GOLDEN_APPLE), new ItemStack(Items.CHORUS_FRUIT),
                new ItemStack(Items.SHIELD), new ItemStack(Items.WIND_CHARGE), new ItemStack(Items.MACE)
        };
        flags = new Setting[]{pearl, gapple, gapple, chorus, shield, wind, mace};
    }

    @Override
    public void draw(DrawContext c, float td) {
        init();
        var cm = mc().player.getItemCooldownManager();
        List<ItemStack> act = new ArrayList<>();
        List<Float> pr = new ArrayList<>();
        for (int i = 0; i < stacks.length; i++) {
            if (!flags[i].b) continue;
            float p = cm.getCooldownProgress(stacks[i], td);
            if (p > 0f) {
                act.add(stacks[i]);
                pr.add(p);
            }
        }
        if (act.isEmpty()) return;
        w = 96;
        h = 8 + act.size() * 20;
        Modules.style.panel(c, x, y, w, h);
        for (int i = 0; i < act.size(); i++) {
            int ly = y + 4 + i * 20;
            c.drawItem(act.get(i), x + 4, ly);
            float p = MathHelper.clamp(pr.get(i), 0f, 1f);
            int bx = x + 24, bw = w - 30;
            UI.rrect(c, bx, ly + 6, bw, 4, 2, 0x66000000);
            UI.rrect(c, bx, ly + 6, Math.round(bw * p), 4, 2, UI.accent(255));
        }
    }
}
