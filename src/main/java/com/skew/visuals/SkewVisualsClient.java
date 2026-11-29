package com.skew.visuals;

import com.skew.visuals.config.VisualConfig;
import com.skew.visuals.gui.ClickGuiScreen;
import com.skew.visuals.manager.FriendManager;
import com.skew.visuals.render.WorldVisualRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

public class SkewVisualsClient implements ClientModInitializer {
    public static VisualConfig CONFIG;
    public static KeyBinding MENU_KEY;
    public static KeyBinding ZOOM_KEY;
    public static LivingEntity LAST_TARGET = null;
    public static long LAST_TARGET_TIME = 0L;
    private static final Random RANDOM = new Random();

    @Override
    public void onInitializeClient() {
        CONFIG = VisualConfig.load();

        MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.skewvisuals.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "Skew Visuals"
        ));

        ZOOM_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.skewvisuals.zoom",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "Skew Visuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (MENU_KEY.wasPressed()) {
                client.openScreen(new ClickGuiScreen());
            }
            if (client.player != null) {
                if (CONFIG.fullbright) {
                    client.options.gamma = 16.0;
                }
                FriendManager.tickNotifications();
                WorldVisualRenderer.tickPlayerHistory(client.player);
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && entity instanceof LivingEntity) {
                LAST_TARGET = (LivingEntity) entity;
                LAST_TARGET_TIME = System.currentTimeMillis();
                if (CONFIG.hitParticles) {
                    spawnHitParticles(entity);
                }
            }
            return ActionResult.PASS;
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            WorldVisualRenderer.renderWorldEffects(context);
        });
    }

    private void spawnHitParticles(Entity target) {
        ParticleEffect effect = ParticleTypes.HEART;
        if (CONFIG.particleType == 1) effect = ParticleTypes.FLAME;
        else if (CONFIG.particleType == 2) effect = ParticleTypes.END_ROD;
        else if (CONFIG.particleType == 3) effect = ParticleTypes.TOTEM_OF_UNDYING;

        for (int i = 0; i < 12; i++) {
            double ox = (RANDOM.nextDouble() - 0.5) * 1.2;
            double oy = RANDOM.nextDouble() * target.getHeight();
            double oz = (RANDOM.nextDouble() - 0.5) * 1.2;
            target.world.addParticle(effect,
                    target.getX() + ox, target.getY() + oy, target.getZ() + oz,
                    ox * 0.25, 0.15, oz * 0.25);
        }
    }
}
