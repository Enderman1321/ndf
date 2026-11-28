package pl.visualsy.plus.core;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.util.math.Vec3d;
import java.util.function.BiConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

/** Tiny helpers for drawing world-space lines with RenderLayer.getLines(). */
public final class Lines {
    private Lines() {}

    /** Sets up camera-relative line drawing and runs body(vertexConsumer, matrixEntry). */
    public static void with(WorldRenderContext ctx, BiConsumer<VertexConsumer, MatrixStack.Entry> body) {
        MatrixStack ms = ctx.matrixStack();
        VertexConsumerProvider vcp = ctx.consumers();
        if (ms == null || vcp == null) return;
        Vec3d cp = ctx.camera().getPos();
        ms.push();
        ms.translate(-cp.x, -cp.y, -cp.z);
        body.accept(vcp.getBuffer(RenderLayer.getLines()), ms.peek());
        ms.pop();
    }

    public static void line(VertexConsumer vc, MatrixStack.Entry e,
                            double x1, double y1, double z1, double x2, double y2, double z2, int argb) {
        float dx = (float) (x2 - x1), dy = (float) (y2 - y1), dz = (float) (z2 - z1);
        float l = MathHelper.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 1.0E-6f) return;
        dx /= l;
        dy /= l;
        dz /= l;
        vc.vertex(e, (float) x1, (float) y1, (float) z1).color(argb).normal(e, dx, dy, dz);
        vc.vertex(e, (float) x2, (float) y2, (float) z2).color(argb).normal(e, dx, dy, dz);
    }

    public static void box(VertexConsumer vc, MatrixStack.Entry e, Box b, int argb) {
        double x1 = b.minX, y1 = b.minY, z1 = b.minZ, x2 = b.maxX, y2 = b.maxY, z2 = b.maxZ;
        line(vc, e, x1, y1, z1, x2, y1, z1, argb);
        line(vc, e, x2, y1, z1, x2, y1, z2, argb);
        line(vc, e, x2, y1, z2, x1, y1, z2, argb);
        line(vc, e, x1, y1, z2, x1, y1, z1, argb);
        line(vc, e, x1, y2, z1, x2, y2, z1, argb);
        line(vc, e, x2, y2, z1, x2, y2, z2, argb);
        line(vc, e, x2, y2, z2, x1, y2, z2, argb);
        line(vc, e, x1, y2, z2, x1, y2, z1, argb);
        line(vc, e, x1, y1, z1, x1, y2, z1, argb);
        line(vc, e, x2, y1, z1, x2, y2, z1, argb);
        line(vc, e, x2, y1, z2, x2, y2, z2, argb);
        line(vc, e, x1, y1, z2, x1, y2, z2, argb);
    }

    /** Ring in the XZ plane. gapStart/gapLen (radians) leave a hole; gapLen = 0 gives a closed ring. */
    public static void ring(VertexConsumer vc, MatrixStack.Entry e, double cx, double cy, double cz,
                            double r, int segments, int argb, double gapStart, double gapLen) {
        for (int i = 0; i < segments; i++) {
            double a1 = Math.PI * 2 * i / segments;
            double a2 = Math.PI * 2 * (i + 1) / segments;
            if (gapLen > 0) {
                double d = ((a1 - gapStart) % (Math.PI * 2) + Math.PI * 2) % (Math.PI * 2);
                if (d < gapLen) continue;
            }
            line(vc, e, cx + Math.cos(a1) * r, cy, cz + Math.sin(a1) * r,
                    cx + Math.cos(a2) * r, cy, cz + Math.sin(a2) * r, argb);
        }
    }
}
