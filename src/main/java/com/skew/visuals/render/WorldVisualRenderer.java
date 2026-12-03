package com.skew.visuals.render;

import com.skew.visuals.SkewVisualsClient;
import com.skew.visuals.manager.CosmeticManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.particle.ParticleTypes;

public class WorldVisualRenderer {
    private static boolean wasOnGround = true;
    private static int tickCounter = 0;

    public static void tickPlayer(MinecraftClient client) {
        if (client.player == null || client.world == null) return;
        tickCounter++;

        if (SkewVisualsClient.CONFIG.jumpCircles) {
            if (!wasOnGround && client.player.isOnGround()) {
                for (int a = 0; 360 > a; a += 15) {
                    double rad = Math.toRadians(a);
                    client.world.addParticle(ParticleTypes.END_ROD, false, false,
                            client.player.getX() + Math.cos(rad) * 0.6,
                            client.player.getY() + 0.05,
                            client.player.getZ() + Math.sin(rad) * 0.6,
                            Math.cos(rad) * 0.06, 0.01, Math.sin(rad) * 0.06);
                }
            }
            wasOnGround = client.player.isOnGround();
        }

        if (SkewVisualsClient.CONFIG.playerTrail && client.player.getVelocity().horizontalLengthSquared() > 0.002) {
            client.world.addParticle(ParticleTypes.WITCH, false, false,
                    client.player.getX(), client.player.getY() + 0.1, client.player.getZ(), 0, 0.01, 0);
        }

        if (tickCounter % 2 == 0) {
            for (AbstractClientPlayerEntity p : client.world.getPlayers()) {
                boolean isSelf = (p == client.player);
                if (isSelf && client.options.getPerspective().isFirstPerson()) continue;
                String name = p.getName().getString();

                if (CosmeticManager.shouldRenderHat(name, isSelf)) {
                    double ang = (System.currentTimeMillis() % 2000L) / 2000.0 * Math.PI * 2.0;
                    client.world.addParticle(ParticleTypes.ELECTRIC_SPARK, false, false,
                            p.getX() + Math.cos(ang) * 0.35,
                            p.getY() + p.getHeight() + 0.25,
                            p.getZ() + Math.sin(ang) * 0.35,
                            0, 0, 0);
                }
                if (isSelf && SkewVisualsClient.CONFIG.cyberHalo) {
                    double ang = (System.currentTimeMillis() % 1500L) / 1500.0 * Math.PI * 2.0;
                    client.world.addParticle(ParticleTypes.END_ROD, false, false,
                            p.getX() + Math.cos(ang) * 0.38,
                            p.getY() + p.getHeight() + 0.32,
                            p.getZ() + Math.sin(ang) * 0.38,
                            0, 0, 0);
                }
                if (isSelf && SkewVisualsClient.CONFIG.feetAura) {
                    double ang = (System.currentTimeMillis() % 1800L) / 1800.0 * Math.PI * 2.0;
                    client.world.addParticle(ParticleTypes.DRAGON_BREATH, false, false,
                            p.getX() + Math.cos(ang) * 0.6,
                            p.getY() + 0.08,
                            p.getZ() + Math.sin(ang) * 0.6,
                            0, 0.01, 0);
                }
                if (isSelf && SkewVisualsClient.CONFIG.cyberWings) {
                    double yawRad = Math.toRadians(p.bodyYaw);
                    double sideX = Math.cos(yawRad) * 0.65;
                    double sideZ = Math.sin(yawRad) * 0.65;
                    double backX = Math.sin(yawRad) * 0.35;
                    double backZ = -Math.cos(yawRad) * 0.35;
                    client.world.addParticle(ParticleTypes.END_ROD, false, false, p.getX() + sideX + backX, p.getY() + 1.25, p.getZ() + sideZ + backZ, 0, 0, 0);
                    client.world.addParticle(ParticleTypes.END_ROD, false, false, p.getX() - sideX + backX, p.getY() + 1.25, p.getZ() - sideZ + backZ, 0, 0, 0);
                }
            }
        }
    }
}
