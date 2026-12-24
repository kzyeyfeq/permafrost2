package com.permafrost.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Гранёные кристаллы из треугольников: даёт объём без обычных кубических моделей. */
public final class CrystalShapes {

    /** Двойная пирамида: квадратный пояс радиуса r на высоте ring, вершины на top и bottom. */
    public static void bipyramid(PoseStack poseStack, VertexConsumer consumer, float r, float ring,
                                 float top, float bottom, int red, int green, int blue, int alpha, int light) {
        float[][] corners = {{r, ring, 0.0F}, {0.0F, ring, r}, {-r, ring, 0.0F}, {0.0F, ring, -r}};
        float[] up = {0.0F, top, 0.0F};
        float[] down = {0.0F, bottom, 0.0F};
        for (int i = 0; i < 4; i++) {
            float[] a = corners[i];
            float[] b = corners[(i + 1) % 4];
            // соседние грани чуть разной яркости, чтобы были видны рёбра
            float shade = (i % 2 == 0) ? 1.0F : 0.82F;
            triangle(poseStack, consumer, up, b, a, (int) (red * shade), (int) (green * shade), (int) (blue * shade), alpha, light);
            float low = shade * 0.85F;
            triangle(poseStack, consumer, down, a, b, (int) (red * low), (int) (green * low), (int) (blue * low), alpha, light);
        }
    }

    private static void triangle(PoseStack poseStack, VertexConsumer consumer, float[] a, float[] b, float[] c,
                                 int red, int green, int blue, int alpha, int light) {
        float ux = b[0] - a[0], uy = b[1] - a[1], uz = b[2] - a[2];
        float vx = c[0] - a[0], vy = c[1] - a[1], vz = c[2] - a[2];
        float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx;
        float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (length > 0.0F) {
            nx /= length;
            ny /= length;
            nz /= length;
        }
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();
        vertex(consumer, pose, normal, a, 0.5F, 0.0F, nx, ny, nz, red, green, blue, alpha, light);
        vertex(consumer, pose, normal, b, 0.0F, 1.0F, nx, ny, nz, red, green, blue, alpha, light);
        vertex(consumer, pose, normal, c, 1.0F, 1.0F, nx, ny, nz, red, green, blue, alpha, light);
        vertex(consumer, pose, normal, c, 1.0F, 1.0F, nx, ny, nz, red, green, blue, alpha, light);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f pose, Matrix3f normal, float[] p, float u, float v,
                               float nx, float ny, float nz, int red, int green, int blue, int alpha, int light) {
        consumer.vertex(pose, p[0], p[1], p[2])
                .color(red, green, blue, alpha)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light)
                .normal(normal, nx, ny, nz)
                .endVertex();
    }

    private CrystalShapes() {}
}
