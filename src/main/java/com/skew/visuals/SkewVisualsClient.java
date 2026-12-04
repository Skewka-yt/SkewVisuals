package com.skew.visuals;

import com.skew.visuals.config.VisualConfig;
import com.skew.visuals.gui.ClickGuiScreen;
import com.skew.visuals.manager.FriendManager;
import com.skew.visuals.render.WorldVisualRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

public class SkewVisualsClient implements ClientModInitializer {
    public static VisualConfig CONFIG;
    public static KeyBinding MENU_KEY;
    public static KeyBinding ZOOM_KEY;

    public static LivingEntity LAST_TARGET = null;
    public static long LAST_TARGET_TIME = 0L;
    public static int COMBO_COUNT = 0;
    public static double LAST_REACH = 0.0;

    private static final Deque<Long> LMB_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RMB_CLICKS = new ArrayDeque<>();
    private static boolean prevLmb = false;
    private static boolean prevRmb = false;

    @Override
    public void onInitializeClient() {
        CONFIG = VisualConfig.load();

        MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.skewvisuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.skewvisuals"
        ));
        ZOOM_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.skewvisuals.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.skewvisuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (MENU_KEY.wasPressed()) {
                client.setScreen(new ClickGuiScreen());
            }
            if (client.player == null || client.world == null) return;

            long now = System.currentTimeMillis();
            boolean lmb = client.options.attackKey.isPressed();
            boolean rmb = client.options.useKey.isPressed();
            if (lmb && !prevLmb) LMB_CLICKS.addLast(now);
            if (rmb && !prevRmb) RMB_CLICKS.addLast(now);
            prevLmb = lmb;
            prevRmb = rmb;
            while (!LMB_CLICKS.isEmpty() && now - LMB_CLICKS.peekFirst() > 1000L) LMB_CLICKS.removeFirst();
            while (!RMB_CLICKS.isEmpty() && now - RMB_CLICKS.peekFirst() > 1000L) RMB_CLICKS.removeFirst();

            if (CONFIG.autoSprint && client.options.forwardKey.isPressed() && !client.player.isSneaking() && !client.player.horizontalCollision) {
                client.player.setSprinting(true);
            }

            if (client.player.hurtTime > 0) COMBO_COUNT = 0;

            FriendManager.tick(client);
            WorldVisualRenderer.tickPlayer(client);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && entity instanceof LivingEntity target) {
                LAST_TARGET = target;
                LAST_TARGET_TIME = System.currentTimeMillis();
                COMBO_COUNT++;
                LAST_REACH = player.getPos().distanceTo(target.getPos());

                if (CONFIG.hitParticles) {
                    var type = switch (CONFIG.hitParticleType % 4) {
                        case 1 -> ParticleTypes.FLAME;
                        case 2 -> ParticleTypes.END_ROD;
                        case 3 -> ParticleTypes.TOTEM_OF_UNDYING;
                        default -> ParticleTypes.HEART;
                    };
                    for (int i = 0; 10 > i; i++) {
                        MinecraftClient.getInstance().particleManager.addParticle(type,
                                target.getX() + (world.random.nextDouble() - 0.5) * 0.8,
                                target.getY() + target.getHeight() * 0.6,
                                target.getZ() + (world.random.nextDouble() - 0.5) * 0.8,
                                0, 0.08, 0);
                    }
                }
                if (CONFIG.killEffect && (target.getHealth() <= 1.0f || target.isDead())) {
                    LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(world, SpawnReason.EVENT);
                    if (bolt != null) {
                        bolt.refreshPositionAfterTeleport(target.getX(), target.getY(), target.getZ());
                        ((ClientWorld) world).addEntity(bolt);
                    }
                }
            }
            return ActionResult.PASS;
        });
    }

    public static int getLmbCps() { return LMB_CLICKS.size(); }
    public static int getRmbCps() { return RMB_CLICKS.size(); }
}
