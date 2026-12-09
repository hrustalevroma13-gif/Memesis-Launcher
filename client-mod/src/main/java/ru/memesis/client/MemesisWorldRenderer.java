package ru.memesis.client;

import java.util.ArrayDeque;
import java.util.Deque;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * Geometry-based Memesis effects. These are line meshes, not particle emitters.
 */
public final class MemesisWorldRenderer {
    private static final Deque<Vec3d> TRAIL = new ArrayDeque<>();
    private static Vec3d lastTrailPoint = null;

    private MemesisWorldRenderer() {}

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null || !MemesisClient.trailEnabled) {
                TRAIL.clear();
                lastTrailPoint = null;
                return;
            }
            Vec3d current = client.player.getPos();
            if (lastTrailPoint == null || current.squaredDistanceTo(lastTrailPoint) > 0.012) {
                TRAIL.addFirst(current);
                lastTrailPoint = current;
                while (TRAIL.size() > 18) TRAIL.removeLast();
            }
        });

        WorldRenderEvents.AFTER_ENTITIES.register(MemesisWorldRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;
        MatrixStack matrices = context.matrixStack();
        if (player == null || matrices == null || context.consumers() == null) return;

        VertexConsumer lines = context.consumers().getBuffer(RenderLayer.getLines());
        Vec3d camera = context.camera().getPos();
        float tickDelta = context.tickCounter().getTickDelta(false);
        matrices.push();

        if (MemesisClient.haloEnabled) {
            Vec3d pos = player.getLerpedPos(tickDelta);
            matrices.push();
            matrices.translate(pos.x - camera.x, pos.y - camera.y + player.getHeight() + 0.20
                    + Math.sin((player.age + tickDelta) * 0.08) * 0.025, pos.z - camera.z);
            float rotation = (player.age + tickDelta) * 0.018f;
            drawTorus(lines, matrices, 0.43f, 0.035f, 64, 8, rotation, 0, withBrightness(0xFF72FF9C));
            drawTorus(lines, matrices, 0.43f, 0.012f, 64, 6, -rotation * 1.35f, 0.035f, withBrightness(0xFFB4FFC9));
            drawRingSpokes(lines, matrices, 0.43f, 0.055f, 16, rotation, withBrightness(0xFF4CDB7C));
            matrices.pop();
        }

        if (MemesisClient.trailEnabled && !TRAIL.isEmpty()) {
            int index = 0;
            for (Vec3d point : TRAIL) {
                float fade = 1.0f - index / 19.0f;
                int alpha = Math.max(25, Math.min(210, (int)(fade * 185)));
                int color = withBrightness((alpha << 24) | 0x55FF88);
                matrices.push();
                matrices.translate(point.x - camera.x, point.y - camera.y + 0.035 + index * 0.0015,
                        point.z - camera.z);
                float radius = 0.22f + fade * 0.09f;
                drawTorus(lines, matrices, radius, 0.018f * fade + 0.004f, 28, 5,
                        index * 0.11f, 0, color);
                matrices.pop();
                index++;
            }
        }
        matrices.pop();
    }

    private static int withBrightness(int color) {
        float brightness = Math.max(0.15f, Math.min(1.0f, MemesisClient.colorBrightness));
        int alpha = (color >>> 24) & 255;
        int red = Math.min(255, Math.round(((color >>> 16) & 255) * brightness));
        int green = Math.min(255, Math.round(((color >>> 8) & 255) * brightness));
        int blue = Math.min(255, Math.round((color & 255) * brightness));
        return (alpha << 24) | (red << 16) | (green << 8) | blue;
    }

    private static void drawTorus(VertexConsumer out, MatrixStack matrices, float majorRadius,
                                  float tubeRadius, int majorSegments, int tubeSegments,
                                  float rotation, float height, int color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        for (int i = 0; i < majorSegments; i++) {
            float a0 = (float)(Math.PI * 2.0 * i / majorSegments) + rotation;
            float a1 = (float)(Math.PI * 2.0 * (i + 1) / majorSegments) + rotation;
            for (int j = 0; j < tubeSegments; j++) {
                float b0 = (float)(Math.PI * 2.0 * j / tubeSegments);
                float b1 = (float)(Math.PI * 2.0 * (j + 1) / tubeSegments);
                float[] p00 = torusPoint(majorRadius, tubeRadius, a0, b0, height);
                float[] p10 = torusPoint(majorRadius, tubeRadius, a1, b0, height);
                float[] p01 = torusPoint(majorRadius, tubeRadius, a0, b1, height);
                line(out, matrix, p00, p10, color);
                line(out, matrix, p00, p01, color);
            }
        }
    }

    private static float[] torusPoint(float major, float tube, float a, float b, float height) {
        float ring = major + tube * (float)Math.cos(b);
        return new float[] { ring * (float)Math.cos(a), height + tube * (float)Math.sin(b),
                ring * (float)Math.sin(a) };
    }

    private static void drawRingSpokes(VertexConsumer out, MatrixStack matrices, float radius,
                                       float height, int count, float rotation, int color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        for (int i = 0; i < count; i++) {
            float a = (float)(Math.PI * 2.0 * i / count) + rotation;
            float x = (float)Math.cos(a) * radius;
            float z = (float)Math.sin(a) * radius;
            line(out, matrix, new float[] {x * 0.94f, 0, z * 0.94f},
                    new float[] {x, height, z}, color);
        }
    }

    private static void line(VertexConsumer out, Matrix4f matrix, float[] a, float[] b, int color) {
        int alpha = (color >>> 24) & 255;
        int red = (color >>> 16) & 255;
        int green = (color >>> 8) & 255;
        int blue = color & 255;
        out.vertex(matrix, a[0], a[1], a[2]).color(red, green, blue, alpha).normal(0, 1, 0);
        out.vertex(matrix, b[0], b[1], b[2]).color(red, green, blue, alpha).normal(0, 1, 0);
    }
}
