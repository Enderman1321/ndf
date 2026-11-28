package pl.visualsy.plus.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import pl.visualsy.plus.core.Modules;
import pl.visualsy.plus.core.Setting;
import pl.visualsy.plus.core.UI;

public class Watermark extends HudModule {
    private final Setting name = bool("name", "Show name", true);
    private final Setting fps = bool("fps", "Show FPS", true);
    private final Setting ping = bool("ping", "Show ping", true);

    public Watermark() {
        super("watermark", "Watermark", "Client name with FPS and ping.", 6, 6);
        enabled = true;
        h = 18;
    }

    @Override
    public void draw(DrawContext c, float td) {
        MinecraftClient mc = mc();
        StringBuilder sb = new StringBuilder();
        if (name.b) sb.append(" | ").append(mc.player.getName().getString());
        if (fps.b) sb.append(" | ").append(mc.getCurrentFps()).append(" FPS");
        if (ping.b && mc.getNetworkHandler() != null) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (e != null) sb.append(" | ").append(e.getLatency()).append(" ms");
        }
        String brand = "Visualsy+";
        String rest = sb.toString();
        w = UI.w(brand) + UI.w(rest) + 14;
        h = 18;
        Modules.style.panel(c, x, y, w, h);
        Modules.style.text(c, brand, x + 7, y + 5, UI.accent(255));
        Modules.style.text(c, rest, x + 7 + UI.w(brand), y + 5, 0xFFE0E0E0);
    }
}
