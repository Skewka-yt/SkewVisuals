package com.skew.visuals;

import com.skew.visuals.config.VisualConfig;
import com.skew.visuals.gui.ClickGuiScreen;
import com.skew.visuals.manager.FriendTracker;
import com.skew.visuals.render.WorldVisualRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class SkewVisualsClient implements ClientModInitializer {
    public static VisualConfig CONFIG;
    public static KeyBinding MENU_KEY;
    public static KeyBinding ZOOM_KEY;

    public static LivingEntity LAST_TARGET = null;
    public static long LAST_TARGET_TIME = 0L;
    public static int COMBO_COUNT = 0;
    public static double LAST_REACH = 0.0;

    private static final List<Long> LMB_CLICKS = new ArrayList<>();
    private static final List<Long> RMB_CLICKS = new ArrayList<>();
    private static boolean prevLmb = false;
    private static boolean prevRmb = false;

    @Override
    public void onInitializeClient() {
        CONFIG = VisualConfig.load();

        MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.skewvisuals.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.skewvisuals"
        ));

        ZOOM_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.skewvisuals.zoom",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "category.skewvisuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (MENU_KEY.wasPressed()) {
                if (client.currentScreen == null) {
                    client.openScreen(new ClickGuiScreen());
                }
            }

            if (client.player != null && client.world != null) {
                FriendTracker.tick(client);
                WorldVisualRenderer.tickPlayer(client.player);

                if (CONFIG.autoSprint && client.options.keyForward.isPressed()
                        && !client.player.isSneaking() && !client.player.horizontalCollision) {
                    client.player.setSprinting(true);
                }

                long now = System.currentTimeMillis();
                boolean lmb = client.options.keyAttack.isPressed();
                boolean rmb = client.options.keyUse.isPressed();
                if (lmb && !prevLmb) LMB_CLICKS.add(now);
                if (rmb && !prevRmb) RMB_CLICKS.add(now);
                prevLmb = lmb;
                prevRmb = rmb;
                LMB_CLICKS.removeIf(t -> now - t > 1000L);
                RMB_CLICKS.removeIf(t -> now - t > 1000L);

                if (client.player.hurtTime > 0 || now - LAST_TARGET_TIME > 5000L) {
                    COMBO_COUNT = 0;
                }

               if (CONFIG.killEffect && LAST_TARGET != null && !LAST_TARGET.isAlive()
                        && 1500L > now - LAST_TARGET_TIME) {
                    spawnKillEffect(client.world, LAST_TARGET);
                    LAST_TARGET = null;
                }
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && entity instanceof LivingEntity) {
                LivingEntity target = (LivingEntity) entity;
                if (LAST_TARGET == target && 3500L > System.currentTimeMillis() - LAST_TARGET_TIME) {
                    COMBO_COUNT++;
                } else {
                    COMBO_COUNT = 1;
                }
                LAST_TARGET = target;
                LAST_TARGET_TIME = System.currentTimeMillis();
                LAST_REACH = Math.max(0.0, player.distanceTo(target) - 0.3);

                if (CONFIG.hitParticles) {
                    spawnHitParticles(world, entity);
                }
            }
            return ActionResult.PASS;
        });
                LivingEntity target = (LivingEntity) entity;
                if (LAST_TARGET == target && System.currentTimeMillis() - LAST_TARGET_TIME < 3500L) {
                    COMBO_COUNT++;
                } else {
                    COMBO_COUNT = 1;
                }
                LAST_TARGET = target;
                LAST_TARGET_TIME = System.currentTimeMillis();
                LAST_REACH = Math.max(0.0, player.distanceTo(target) - 0.3);

                if (CONFIG.hitParticles) {
                    spawnHitParticles(world, entity);
                }
            }
            return ActionResult.PASS;
        });

        WorldRenderEvents.AFTER_ENTITIES.register(WorldVisualRenderer::render);
    }

    public static int getLmbCps() {
        return LMB_CLICKS.size();
    }

    public static int getRmbCps() {
        return RMB_CLICKS.size();
    }

    private void spawnHitParticles(net.minecraft.world.World world, Entity target) {
        for (int i = 0; i < 10; i++) {
            double ox = (world.random.nextDouble() - 0.5) * target.getWidth() * 1.4;
            double oy = world.random.nextDouble() * target.getHeight();
            double oz = (world.random.nextDouble() - 0.5) * target.getWidth() * 1.4;
            switch (CONFIG.hitParticleType) {
                case 1:
                    world.addParticle(ParticleTypes.FLAME, target.getX() + ox, target.getY() + oy, target.getZ() + oz, 0, 0.04, 0);
                    break;
                case 2:
                    world.addParticle(ParticleTypes.END_ROD, target.getX() + ox, target.getY() + oy, target.getZ() + oz, 0, 0.05, 0);
                    break;
                case 3:
                    world.addParticle(ParticleTypes.TOTEM_OF_UNDYING, target.getX() + ox, target.getY() + oy, target.getZ() + oz, 0, 0.08, 0);
                    break;
                default:
                    world.addParticle(ParticleTypes.HEART, target.getX() + ox, target.getY() + oy, target.getZ() + oz, 0, 0.05, 0);
                    break;
            }
        }
    }

    private void spawnKillEffect(net.minecraft.world.World world, LivingEntity target) {
        for (int i = 0; i < 25; i++) {
            double ox = (world.random.nextDouble() - 0.5) * 1.5;
            double oy = world.random.nextDouble() * 2.0;
            double oz = (world.random.nextDouble() - 0.5) * 1.5;
            world.addParticle(ParticleTypes.PORTAL, target.getX() + ox, target.getY() + oy, target.getZ() + oz, ox * 0.2, 0.2, oz * 0.2);
        }
        if (world instanceof net.minecraft.client.world.ClientWorld) {
            LightningEntity bolt = new LightningEntity(EntityType.LIGHTNING_BOLT, world);
            bolt.updatePosition(target.getX(), target.getY(), target.getZ());
            bolt.setCosmetic(true);
            ((net.minecraft.client.world.ClientWorld) world).addEntity(bolt.getEntityId(), bolt);
        }
    }
}
