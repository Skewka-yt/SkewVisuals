package com.skew.visuals.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.skew.visuals.SkewVisualsClient;
import com.skew.visuals.manager.CosmeticManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class WorldVisualRenderer {
    private static final List<JumpCircle> CIRCLES = new ArrayList<>();
    private static final List<TrailPoint> TRAIL = new ArrayList<>();
    private static boolean wasOnGround = true;

    private static class JumpCircle {
        double x, y, z;
        long time;
        JumpCircle(double x, double y, double z) { this.x = x; this.y = y; this.z = z; this.time = System.currentTimeMillis(); }
    }

    private static class TrailPoint {
        Vec3d pos;
        long time;
        TrailPoint(Vec3d pos) { this.pos = pos; this.time = System.currentTimeMillis(); }
    }

    public static void tickPlayer(PlayerEntity player) {
        if (SkewVisualsClient.CONFIG.jumpCircles) {
            if (!wasOnGround && player.isOnGround()) {
                CIRCLES.add(new JumpCircle(player.getX(), player.getY() + 0.02, player.getZ()));
            }
            wasOnGround = player.isOnGround();
        }
        if (SkewVisualsClient.CONFIG.playerTrail && player.getVelocity().horizontalLengthSquared() > 0.002) {
            TRAIL.add(new TrailPoint(player.getPos().add(0, 0.1, 0)));
        }
        long now = System.currentTimeMillis();
        CIRCLES.removeIf(c -> now - c.time > 1200L);
        TRAIL.removeIf(t -> now - t.time > 900L);
    }

    public static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;
        Vec3d cam = context.camera().getPos();
        float tickDelta = context.tickCounter().getTickDelta(true);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.setShader(net.minecraft.client.gl.ShaderProgramKeys.POSITION_COLOR);

        Tessellator tess = Tessellator.getInstance();

        for (AbstractClientPlayerEntity p : client.world.getPlayers()) {
            boolean isSelf = (p == client.player);
            if (isSelf && client.options.getPerspective().isFirstPerson()) continue;

            double px = MathHelper.lerp(tickDelta, p.lastRenderX, p.getX()) - cam.x;
            double py = MathHelper.lerp(tickDelta, p.lastRenderY, p.getY()) - cam.y;
            double pz = MathHelper.lerp(tickDelta, p.lastRenderZ, p.getZ()) - cam.z;
            String name = p.getName().getString();

            if (CosmeticManager.shouldRenderHat(name, isSelf)) {
                renderChinaHat(matrices, tess, px, py + p.getHeight() + 0.05, pz);
            }
            if (isSelf && SkewVisualsClient.CONFIG.cyberHalo) {
                renderRing(matrices, tess, px, py + p.getHeight() + 0.25, pz, 0.38, 0.05, 0xFF00F5D4);
            }
            if (isSelf && SkewVisualsClient.CONFIG.feetAura) {
                renderRing(matrices, tess, px, py + 0.05, pz, 0.65, 0.04, 0xFF8A2BE2);
            }
            if (isSelf && SkewVisualsClient.CONFIG.cyberWings) {
                renderCyberWings(matrices, tess, px, py + 1.15, pz, p.bodyYaw);
            }
        }
        if (SkewVisualsClient.CONFIG.jumpCircles) {
            for (JumpCircle c : CIRCLES) {
                float prog = (System.currentTimeMillis() - c.time) / 1200.0f;
                int alpha = (int) ((1.0f - prog) * 200);
                int col = (alpha << 24) | 0x00F5D4;
                renderRing(matrices, tess, c.x - cam.x, c.y - cam.y, c.z - cam.z, 0.3 + prog * 1.1, 0.06, col);
            }
        }

        if (SkewVisualsClient.CONFIG.playerTrail && TRAIL.size() > 1) {
            renderTrail(matrices, tess, cam);
        }

        if (SkewVisualsClient.CONFIG.blockOverlay && client.crosshairTarget instanceof BlockHitResult bhr
                && client.crosshairTarget.getType() == HitResult.Type.BLOCK) {
            BlockPos bp = bhr.getBlockPos();
            renderBlockBox(matrices, tess, bp.getX() - cam.x, bp.getY() - cam.y, bp.getZ() - cam.z);
        }

        if (SkewVisualsClient.CONFIG.trajectories) {
            Item item = client.player.getMainHandStack().getItem();
            if (item instanceof EnderPearlItem || item instanceof SnowballItem || item instanceof EggItem || item instanceof BowItem) {
                renderTrajectory(matrices, tess, client.player, cam, tickDelta);
            }
        }

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void renderChinaHat(MatrixStack matrices, Tessellator tess, double x, double y, double z) {
        matrices.push();
        matrices.translate(x, y, z);
        Matrix4f mat = matrices.peek().getPositionMatrix();
        int rgb = Color.HSBtoRGB((System.currentTimeMillis() % 4000L) / 4000.0f, 0.85f, 1.0f);
        float r = ((rgb >> 16) & 0xFF) / 255f, g = ((rgb >> 8) & 0xFF) / 255f, b = (rgb & 0xFF) / 255f;

        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        buf.vertex(mat, 0f, 0.32f, 0f).color(r, g, b, 0.78f);
        for (int i = 0; 32 >= i; i++) {
            double ang = i * Math.PI * 2.0 / 32.0;
            buf.vertex(mat, (float) (Math.cos(ang) * 0.55), 0f, (float) (Math.sin(ang) * 0.55)).color(0.54f, 0.17f, 0.89f, 0.55f);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        matrices.pop();
    }

    private static void renderRing(MatrixStack matrices, Tessellator tess, double x, double y, double z, double radius, double width, int argb) {
        matrices.push();
        matrices.translate(x, y, z);
        Matrix4f mat = matrices.peek().getPositionMatrix();
        float a = ((argb >> 24) & 0xFF) / 255f, r = ((argb >> 16) & 0xFF) / 255f;
        float g = ((argb >> 8) & 0xFF) / 255f, b = (argb & 0xFF) / 255f;

        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
        for (int i = 0; 36 >= i; i++) {
            double ang = i * Math.PI * 2.0 / 36.0;
            float cos = (float) Math.cos(ang), sin = (float) Math.sin(ang);
            buf.vertex(mat, (float) (cos * radius), 0f, (float) (sin * radius)).color(r, g, b, a);
            buf.vertex(mat, (float) (cos * (radius + width)), 0f, (float) (sin * (radius + width))).color(r, g, b, 0.05f);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        matrices.pop();
    }

    private static void renderCyberWings(MatrixStack matrices, Tessellator tess, double x, double y, double z, float yaw) {
        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        Matrix4f mat = matrices.peek().getPositionMatrix();
        float flap = (float) Math.sin(System.currentTimeMillis() / 220.0) * 0.18f;

        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
        buf.vertex(mat, -0.1f, 0.1f, -0.15f).color(0.54f, 0.17f, 0.89f, 0.8f);
        buf.vertex(mat, -0.95f, 0.45f + flap, -0.35f).color(0.0f, 0.96f, 0.83f, 0.7f);
        buf.vertex(mat, -0.45f, -0.35f, -0.25f).color(0.54f, 0.17f, 0.89f, 0.5f);
        buf.vertex(mat, 0.1f, 0.1f, -0.15f).color(0.54f, 0.17f, 0.89f, 0.8f);
        buf.vertex(mat, 0.95f, 0.45f + flap, -0.35f).color(0.0f, 0.96f, 0.83f, 0.7f);
        buf.vertex(mat, 0.45f, -0.35f, -0.25f).color(0.54f, 0.17f, 0.89f, 0.5f);
        BufferRenderer.drawWithGlobalProgram(buf.end());
        matrices.pop();
    }

    private static void renderTrail(MatrixStack matrices, Tessellator tess, Vec3d cam) {
        Matrix4f mat = matrices.peek().getPositionMatrix();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
        long now = System.currentTimeMillis();
        for (TrailPoint tp : TRAIL) {
            float alpha = Math.max(0f, 1.0f - (now - tp.time) / 900.0f);
            buf.vertex(mat, (float) (tp.pos.x - cam.x), (float) (tp.pos.y - cam.y), (float) (tp.pos.z - cam.z))
               .color(0.0f, 0.96f, 0.83f, alpha);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private static void renderBlockBox(MatrixStack matrices, Tessellator tess, double x, double y, double z) {
        matrices.push();
        matrices.translate(x, y, z);
        Matrix4f mat = matrices.peek().getPositionMatrix();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
        float[][] pts = {
                {0,0,0},{1,0,0},{1,0,1},{0,0,1},{0,0,0},
                {0,1,0},{1,1,0},{1,1,1},{0,1,1},{0,1,0}
        };
        for (float[] p : pts) {
            buf.vertex(mat, p[0], p[1], p[2]).color(0.0f, 0.96f, 0.83f, 0.9f);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        matrices.pop();
    }

    private static void renderTrajectory(MatrixStack matrices, Tessellator tess, PlayerEntity p, Vec3d cam, float tickDelta) {
        Matrix4f mat = matrices.peek().getPositionMatrix();
        double x = MathHelper.lerp(tickDelta, p.lastRenderX, p.getX());
        double y = MathHelper.lerp(tickDelta, p.lastRenderY, p.getY()) + p.getEyeHeight(p.getPose()) - 0.1;
        double z = MathHelper.lerp(tickDelta, p.lastRenderZ, p.getZ());

        float yaw = p.getYaw() * 0.017453292F;
        float pitch = p.getPitch() * 0.017453292F;
        double vx = -MathHelper.sin(yaw) * MathHelper.cos(pitch) * 1.5;
        double vy = -MathHelper.sin(pitch) * 1.5;
        double vz = MathHelper.cos(yaw) * MathHelper.cos(pitch) * 1.5;

        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINE_STRIP, VertexFormats.POSITION_COLOR);
        for (int i = 0; 40 > i; i++) {
            buf.vertex(mat, (float) (x - cam.x), (float) (y - cam.y), (float) (z - cam.z)).color(0.54f, 0.17f, 0.89f, 0.9f);
            x += vx; y += vy; z += vz;
            vx *= 0.99; vy = vy * 0.99 - 0.03; vz *= 0.99;
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }
}
