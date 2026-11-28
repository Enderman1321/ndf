package pl.visualsy.plus.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import pl.visualsy.plus.combat.CombatTracker;
import pl.visualsy.plus.core.Modules;
import pl.visualsy.plus.core.Setting;
import pl.visualsy.plus.core.UI;

import java.util.Locale;

public class TargetHud extends HudModule {
    private final Setting layout = mode("layout", "Layout", 0, "Classic", "Compact", "Modern");
    private final Setting head = bool("head", "Show head", true);
    private final Setting armor = bool("armor", "Show armor & hand item", true);
    private final Setting dist = bool("dist", "Show distance", true);
    private final Setting hpText = bool("hptext", "Show HP number", true);
    private final Setting absorb = bool("absorb", "Show absorption", true);
    private final Setting hpColor = mode("hpcolor", "Bar colour", 0, "Gradient", "Accent");
    private final Setting anim = bool("anim", "Animated bar", true);
    private final Setting onLook = bool("look", "Show when looking at someone", true);
    private final Setting playersOnly = bool("players", "Players only", false);
    private final Setting hold = num("hold", "Hold time (s)", 3, 0.5, 10, 0.5);
    private final Setting range = num("range", "Range (m)", 12, 3, 64, 1);
    private final Setting scale = num("scale", "Scale", 1.0, 0.6, 1.6, 0.1);

    private float shownHp = -1;

    public TargetHud() {
        super("targethud", "Target HUD", "Health, armor and distance of your current target.", 6, 120);
        enabled = true;
        w = 150;
        h = 50;
    }

    private LivingEntity pick(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        LivingEntity t = CombatTracker.target;
        if (t != null && (!t.isAlive() || t.isRemoved() || now - CombatTracker.targetTime > hold.n * 1000
                || mc.player.distanceTo(t) > range.n)) t = null;
        if (t == null && onLook.b && mc.targetedEntity instanceof LivingEntity le
                && mc.player.distanceTo(le) <= range.n) t = le;
        if (t != null && playersOnly.b && !(t instanceof PlayerEntity)) t = null;
        return t;
    }

    @Override
    public void draw(DrawContext c, float td) {
        MinecraftClient mc = mc();
        LivingEntity t = pick(mc);
        if (t == null) {
            shownHp = -1;
            return;
        }
        float s = (float) scale.n;
        int pad = 6;
        boolean hd = head.b && t instanceof AbstractClientPlayerEntity;
        int hs = hd ? 32 : 0;
        int tx = pad + (hd ? hs + 6 : 0);
        int lay = layout.mode;
        int cw = lay == 1 ? 84 : 112;
        int bw = tx + cw + pad;
        int barH = lay == 2 ? 8 : lay == 1 ? 4 : 6;
        int ny = 6, by = ny + 11, iy = by + barH + 3;
        boolean info = lay != 1 && (hpText.b || dist.b);
        int bh = Math.max(hs + pad * 2, (info ? iy + 9 : by + barH) + pad);
        int armorY = bh;
        if (armor.b) bh += 20;
        w = Math.round(bw * s);
        h = Math.round(bh * s);

        float max = Math.max(1f, t.getMaxHealth());
        float hp = MathHelper.clamp(t.getHealth(), 0f, max);
        if (shownHp < 0 || !anim.b) shownHp = hp;
        else shownHp += (hp - shownHp) * 0.15f;
        float frac = MathHelper.clamp(shownHp / max, 0f, 1f);

        MatrixStack ms = c.getMatrices();
        ms.push();
        ms.translate(x, y, 0);
        ms.scale(s, s, 1f);

        Modules.style.panel(c, 0, 0, bw, bh);
        if (hd) PlayerSkinDrawer.draw(c, ((AbstractClientPlayerEntity) t).getSkinTextures(), pad, pad, 32);

        String name = t.getName().getString();
        if (name.length() > 16) name = name.substring(0, 16);
        Modules.style.text(c, name, tx, ny, 0xFFFFFFFF);
        if (lay == 1 && hpText.b) {
            String r = String.format(Locale.ROOT, "%.1f", shownHp);
            Modules.style.text(c, r, tx + cw - UI.w(r), ny, 0xFFCCCCCC);
        }

        UI.rrect(c, tx, by, cw, barH, Math.min(2, barH / 2), 0x66000000);
        int fw = Math.round(cw * frac);
        int col = hpColor.mode == 0 ? (0xFF000000 | MathHelper.hsvToRgb(0.33f * frac, 0.8f, 1f)) : UI.accent(255);
        UI.rrect(c, tx, by, fw, barH, Math.min(2, barH / 2), col);
        float ab = t.getAbsorptionAmount();
        if (absorb.b && ab > 0) {
            int aw = Math.round(cw * Math.min(1f, ab / max));
            UI.rrect(c, tx + cw - aw, by, aw, barH, 1, 0xCCFFD42A);
        }

        if (info) {
            StringBuilder sb = new StringBuilder();
            if (hpText.b) sb.append(String.format(Locale.ROOT, "%.1f HP", shownHp));
            if (dist.b) {
                if (sb.length() > 0) sb.append(" | ");
                sb.append(String.format(Locale.ROOT, "%.1fm", mc.player.distanceTo(t)));
            }
            Modules.style.text(c, sb.toString(), tx, iy, 0xFFBDBDC8);
        }

        if (armor.b) {
            ItemStack[] items = {
                    t.getEquippedStack(EquipmentSlot.HEAD), t.getEquippedStack(EquipmentSlot.CHEST),
                    t.getEquippedStack(EquipmentSlot.LEGS), t.getEquippedStack(EquipmentSlot.FEET),
                    t.getMainHandStack()
            };
            for (int i = 0; i < items.length; i++) {
                int ix = pad + i * 18;
                if (items[i].isEmpty()) continue;
                c.drawItem(items[i], ix, armorY + 1);
                c.drawStackOverlay(mc.textRenderer, items[i], ix, armorY + 1);
            }
        }
        ms.pop();
    }
}
