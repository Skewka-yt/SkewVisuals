package com.skew.visuals.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.skew.visuals.SkewVisualsClient;
import com.skew.visuals.manager.FriendManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.Vec3d;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class WorldVisualRenderer {
    private static final List<TrailPoint> TRAIL = new ArrayList<>();
    private static final List<JumpCircle> CIRCLES = new ArrayList<>();
    private static boolean wasOnGround = true;

    private static class TrailPoint {
        final Vec3d pos;
        final long time;
        TrailPoint(Vec3d pos) { this.pos = pos; this.time = System.currentTimeMillis(); }
    }

    private static class JumpCircle {
        final Vec3d pos;
        final long time;
        JumpCircle(Vec3d pos) { this.pos = pos; this.time = System.currentTimeMillis(); }
    }

    public static void tickPlayerHistory(PlayerEntity player) {
        long now = System.currentTimeMillis();
        if (SkewVisualsClient.CONFIG.playerTrail) {
            TRAIL.add(new TrailPoint(player.getPos().add(0, 0.1, 0)));
            if (TRAIL.size() > 45) TRAIL.remove(0);
        }
        TRAIL.removeIf(p -> now - p.time > 1200L);

        if (SkewVisualsClient.CONFIG.jumpCircles) {
            if (!wasOnGround && player.isOnGround()) {
                CIRCLES.add(new JumpCircle(player.getPos().add(0, 0.03, 0)));
            }
        }
        wasOnGround = player.isOnGround();
        CIRCLES.removeIf(c -> now - c.time > 1000L);
    }
    public static void renderWorldEffects(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        MatrixStack matrices = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();
        float tickDelta = ctx.tickDelta();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        RenderSystem.disableCull();

        int rgb = Color.HSBtoRGB((System.currentTimeMillis() % 4000L) / 4000f, 0.8f, 1.0f);
        float r = ((rgb >> 16) & 0xFF) / 255f;
        float g = ((rgb >> 8) & 0xFF) / 255f;
        float b = (rgb & 0xFF) / 255f;

        if (SkewVisualsClient.CONFIG.chinaHat) {
            for (PlayerEntity p : mc.world.getPlayers()) {
                boolean isSelf = (p == mc.player && !mc.options.getPerspective().isFirstPerson());
                boolean isVipOrFriend = (p != mc.player && FriendManager.isFriendOrVip(p.getEntityName()));
                if (isSelf || isVipOrFriend) {
                    renderChinaHat(matrices, p, cam, tickDelta, r, g, b);
                }
            }
        }

        if (SkewVisualsClient.CONFIG.jumpCircles) {
            for (JumpCircle circle : CIRCLES) {
                renderJumpCircle(matrices, circle, cam, r, g, b);
            }
        }

        if (SkewVisualsClient.CONFIG.playerTrail && TRAIL.size() > 1) {
            renderTrail(matrices, cam, r, g, b);
        }

        RenderSystem.enableCull();
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    private static void renderChinaHat(MatrixStack matrices, PlayerEntity p, Vec3d cam, float dt, float r, float g, float b) {
        double x = p.prevX + (p.getX() - p.prevX) * dt - cam.x;
        double y = p.prevY + (p.getY() - p.prevY) * dt - cam.y + p.getHeight() + 0.05;
        double z = p.prevZ + (p.getZ() - p.prevZ) * dt - cam.z;

        matrices.push();
        matrices.translate(x, y, z);
        Matrix4f mat = matrices.peek().getModel();
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();

        buf.begin(6, VertexFormats.POSITION_COLOR); // GL_TRIANGLE_FAN
        buf.vertex(mat, 0f, 0.32f, 0f).color(r, g, b, 0.75f).next();
        for (int i = 0; i <= 24; i++) {
            double ang = i * Math.PI * 2.0 / 24.0;
            buf.vertex(mat, (float) (Math.cos(ang) * 0.58), 0f, (float) (Math.sin(ang) * 0.58))
                    .color(r, g, b, 0.25f).next();
        }
        tess.draw();
        matrices.pop();
    }

    private static void renderJumpCircle(MatrixStack matrices, JumpCircle c, Vec3d cam, float r, float g, float b) {
        float age = (System.currentTimeMillis() - c.time) / 1000f;
        float radius = 0.2f + age * 1.4f;
        float alpha = Math.max(0f, 1.0f - age);

        matrices.push();
        matrices.translate(c.pos.x - cam.x, c.pos.y - cam.y, c.pos.z - cam.z);
        Matrix4f mat = matrices.peek().getModel();
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();

        buf.begin(2, VertexFormats.POSITION_COLOR); // GL_LINE_LOOP
        for (int i = 0; i < 32; i++) {
            double ang = i * Math.PI * 2.0 / 32.0;
            buf.vertex(mat, (float) (Math.cos(ang) * radius), 0f, (float) (Math.sin(ang) * radius))
                    .color(r, g, b, alpha).next();
        }
        tess.draw();
        matrices.pop();
    }

    private static void renderTrail(MatrixStack matrices, Vec3d cam, float r, float g, float b) {
        Matrix4f mat = matrices.peek().getModel();
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.getBuffer();
        buf.begin(3, VertexFormats.POSITION_COLOR); // GL_LINE_STRIP
        for (int i = 0; i < TRAIL.size(); i++) {
            TrailPoint pt = TRAIL.get(i);
            float alpha = (float) i / TRAIL.size();
            buf.vertex(mat, (float) (pt.pos.x - cam.x), (float) (pt.pos.y - cam.y), (float) (pt.pos.z - cam.z))
                    .color(r, g, b, alpha).next();
        }
        tess.draw();
    }
}