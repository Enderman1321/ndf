package pl.visualsy.plus.combat;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import pl.visualsy.plus.core.ColorSet;
import pl.visualsy.plus.core.Lines;
import pl.visualsy.plus.core.Module;
import pl.visualsy.plus.core.Setting;

public class TargetEsp extends Module {
    private final Setting mode = mode("mode", "Mode", 0, "Ring", "Box", "Halo");
    private final Setting hold = num("hold", "Hold time (s)", 3, 0.5, 10, 0.5);
    private final Setting radius = num("radius", "Extra radius", 0.15, 0.0, 0.6, 0.05);
    private final Setting speed = num("speed", "Speed", 1.0, 0.3, 3.0, 0.1);
    private final Setting thick = num("thick", "Thickness", 2, 1, 4, 1);
    private final Setting hurt = bool("hurt", "Flash red when hurt", true);
    private final ColorSet color = color("color", "Colour", 280);

    public TargetEsp() {
        super("targetesp", "Target ESP", "Marks your current target with a ring, box or halo.", Category.COMBAT);
        enabled = true;
    }

    @Override
    public void onWorld(WorldRenderContext ctx, float td) {
        MinecraftClient mc = MinecraftClient.getInstance();
        LivingEntity t = CombatTracker.target;
        if (mc.player == null || t == null || !t.isAlive() || t.isRemoved()) return;
        long now = System.currentTimeMillis();
        if (now - CombatTracker.targetTime > hold.n * 1000) return;
        MatrixStack ms = ctx.matrixStack();
        VertexConsumerProvider vcp = ctx.consumers();
        if (ms == null || vcp == null) return;

        Vec3d cp = ctx.camera().getPos();
        Vec3d p = t.getLerpedPos(td);
        double h = t.getHeight();
        double r = t.getWidth() * 0.5 + radius.n;
        int col = (hurt.b && t.hurtTime > 0) ? 0xFFFF3030 : color.argb(255);

        ms.push();
        ms.translate(-cp.x, -cp.y, -cp.z);
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getLines());
        MatrixStack.Entry e = ms.peek();
        int layers = (int) thick.n;
        double phase = (now % (long) (2000 / speed.n)) / (2000.0 / speed.n);

        switch (mode.mode) {
            case 0 -> { // ring sliding up and down the body
                double y = p.y + h * (0.5 + 0.5 * Math.sin(phase * Math.PI * 2));
                for (int i = 0; i < layers; i++) Lines.ring(vc, e, p.x, y + i * 0.012, p.z, r, 40, col, 0, 0);
            }
            case 1 -> { // box
                double dx = p.x - t.getX(), dy = p.y - t.getY(), dz = p.z - t.getZ();
                for (int i = 0; i < layers; i++)
                    Lines.box(vc, e, t.getBoundingBox().offset(dx, dy, dz).expand(0.03 + radius.n * 0.3 + i * 0.01), col);
            }
            default -> { // halo above head with a rotating gap
                for (int i = 0; i < layers; i++)
                    Lines.ring(vc, e, p.x, p.y + h + 0.25 + i * 0.012, p.z, Math.max(0.3, r * 0.8), 36, col,
                            phase * Math.PI * 2, 1.2);
            }
        }
        ms.pop();
    }
}
