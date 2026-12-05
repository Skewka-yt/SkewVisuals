package com.skew.visuals;

import com.skew.visuals.config.VisualConfig;
import com.skew.visuals.gui.ClickGuiScreen;
import com.skew.visuals.manager.FriendManager;
import com.skew.visuals.render.WorldVisualRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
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
    public static float LAST_TARGET_HP = -1.0f;
    public static float LAST_DEALT_DAMAGE = 0.0f;

    private static final Deque<Long> LMB_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RMB_CLICKS = new ArrayDeque<>();
    private static boolean prevLmb = false;
    private static boolean prevRmb = false;

    @Override
    public void onInitializeClient() {
        CONFIG = VisualConfig.load();
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("skewvisuals", "main"));

        MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.skewvisuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category
        ));
        ZOOM_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.skewvisuals.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category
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

            if (LAST_TARGET != null) {
                float curHp = LAST_TARGET.getHealth();
                if (LAST_TARGET_HP > curHp && LAST_TARGET_HP > 0) {
                    LAST_DEALT_DAMAGE = LAST_TARGET_HP - curHp;
                }
                LAST_TARGET_HP = curHp;
                if (CONFIG.killEffect && (!LAST_TARGET.isAlive() || 0.0f >= curHp)) {
                    LightningEntity bolt = new LightningEntity(EntityType.LIGHTNING_BOLT, client.world);
                    bolt.refreshPositionAfterTeleport(LAST_TARGET.getX(), LAST_TARGET.getY(), LAST_TARGET.getZ());
                    client.world.addEntity(bolt);
                    LAST_TARGET = null;
                }
            }

            FriendManager.tick(client);
            WorldVisualRenderer.tickPlayer(client);
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient() && entity instanceof LivingEntity target) {
                if (LAST_TARGET != target) {
                    LAST_TARGET_HP = target.getHealth();
                    LAST_DEALT_DAMAGE = 0.0f;
                }
                LAST_TARGET = target;
                LAST_TARGET_TIME = System.currentTimeMillis();
                COMBO_COUNT++;

                if (CONFIG.hitParticles) {
                    var type = switch (CONFIG.hitParticleType % 4) {
                        case 1 -> ParticleTypes.FLAME;
                        case 2 -> ParticleTypes.END_ROD;
                        case 3 -> ParticleTypes.TOTEM_OF_UNDYING;
                        default -> ParticleTypes.HEART;
                    };
                    for (int i = 0; 10 > i; i++) {
                        world.addParticleClient(type,
                                target.getX() + (world.random.nextDouble() - 0.5) * 0.8,
                                target.getY() + target.getHeight() * 0.6,
                                target.getZ() + (world.random.nextDouble() - 0.5) * 0.8,
                                0, 0.08, 0);
                    }
                }
            }
            return ActionResult.PASS;
        });
    }

    public static int getLmbCps() { return LMB_CLICKS.size(); }
    public static int getRmbCps() { return RMB_CLICKS.size(); }
}
