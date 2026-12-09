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

/** Lightweight geometry renderer for Memesis Visual. */
public final class MemesisWorldRenderer {
    private static final Deque<Vec3d> TRAIL = new ArrayDeque<>();
    private static Vec3d lastTrailPoint;
    private static final int HALO_SEGMENTS = 32;
    private static final int TRAIL_SEGMENTS = 12;

    private MemesisWorldRenderer() {}

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null || !MemesisClient.trailEnabled) {
                TRAIL.clear();
                lastTrailPoint = null;
                return;
            }
            Vec3d current = client.player.getPos();
            if (lastTrailPoint == null || current.squaredDistanceTo(lastTrailPoint) > 0.025) {
                TRAIL.addFirst(current);
                lastTrailPoint = current;
                while (TRAIL.size() > 8) TRAIL.removeLast();
            }
        });
        WorldRenderEvents.AFTER_ENTITIES.register(MemesisWorldRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = client.player;
        MatrixStack matrices = context.matrixStack();
        if (player == null || matrices == null || context.consumers() == null) return;
        if (!MemesisClient.haloEnabled && (!MemesisClient.trailEnabled || TRAIL.isEmpty())) return;

        VertexConsumer lines = context.consumers().getBuffer(RenderLayer.getLines());
        Vec3d camera = context.camera().getPos();
        float tickDelta = context.tickCounter().getTickDelta(false);
        matrices.push();

        if (MemesisClient.haloEnabled) {
            Vec3d pos = player.getLerpedPos(tickDelta);
            matrices.push();
            matrices.translate(pos.x-camera.x, pos.y-camera.y+player.getHeight()+0.20
                    + Math.sin((player.age+tickDelta)*0.08)*0.018, pos.z-camera.z);
            float rotation=(player.age+tickDelta)*0.012f;
            drawTorus(lines,matrices,0.43f,0.026f,HALO_SEGMENTS,rotation,withBrightness(0xFF72FF9C));
            matrices.pop();
        }

        if (MemesisClient.trailEnabled) {
            int index=0;
            for (Vec3d point:TRAIL) {
                float fade=1.0f-index/9.0f;
                int alpha=Math.max(20,(int)(fade*150));
                int color=withBrightness((alpha<<24)|0x0055FF88);
                matrices.push();
                matrices.translate(point.x-camera.x,point.y-camera.y+0.035,point.z-camera.z);
                drawTorus(lines,matrices,0.20f+fade*0.06f,0.010f,TRAIL_SEGMENTS,
                        index*0.07f,color);
                matrices.pop();
                index++;
            }
        }
        matrices.pop();
    }

    private static int withBrightness(int color) {
        float b=Math.max(0.15f,Math.min(1.0f,MemesisClient.colorBrightness));
        int a=(color>>>24)&255;
        int r=Math.min(255,Math.round(((color>>>16)&255)*b));
        int g=Math.min(255,Math.round(((color>>>8)&255)*b));
        int bl=Math.min(255,Math.round((color&255)*b));
        return (a<<24)|(r<<16)|(g<<8)|bl;
    }

    // Emit only the outer and inner circles: no temporary arrays or per-vertex objects.
    private static void drawTorus(VertexConsumer out,MatrixStack matrices,float major,float tube,
                                  int segments,float rotation,int color) {
        Matrix4f matrix=matrices.peek().getPositionMatrix();
        int a=(color>>>24)&255,r=(color>>>16)&255,g=(color>>>8)&255,b=color&255;
        for(int i=0;i<segments;i++){
            float a0=(float)(Math.PI*2.0*i/segments)+rotation;
            float a1=(float)(Math.PI*2.0*(i+1)/segments)+rotation;
            float x0=(float)Math.cos(a0),z0=(float)Math.sin(a0);
            float x1=(float)Math.cos(a1),z1=(float)Math.sin(a1);
            vertex(out,matrix,(major+tube)*x0,0,(major+tube)*z0,r,g,b,a);
            vertex(out,matrix,(major+tube)*x1,0,(major+tube)*z1,r,g,b,a);
            vertex(out,matrix,(major-tube)*x0,0,(major-tube)*z0,r,g,b,a);
            vertex(out,matrix,(major-tube)*x1,0,(major-tube)*z1,r,g,b,a);
        }
    }

    private static void vertex(VertexConsumer out,Matrix4f matrix,float x,float y,float z,
                               int r,int g,int b,int a) {
        out.vertex(matrix,x,y,z).color(r,g,b,a).normal(0,1,0);
    }
}
