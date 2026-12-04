package com.skew.visuals;

import com.mojang.blaze3d.platform.InputConstants;
import com.skew.visuals.config.VisualConfig;
import com.skew.visuals.gui.ClickGuiScreen;
import com.skew.visuals.manager.FriendManager;
import com.skew.visuals.render.WorldVisualRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.lwjgl.glfw.GLFW;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class SkewVisualsClient implements ClientModInitializer {
    public static VisualConfig CONFIG;
    public static KeyMapping MENU_KEY;
    public static KeyMapping ZOOM_KEY;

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

        MENU_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skewvisuals.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC
        ));
        ZOOM_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skewvisuals.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (MENU_KEY.consumeClick()) {
                client.setScreen(new ClickGuiScreen());
            }
            if (client.player == null || client.level == null) return;

            long now = System.currentTimeMillis();
            boolean lmb = client.options.keyAttack.isDown();
            boolean rmb = client.options.keyUse.isDown();
            if (lmb && !prevLmb) LMB_CLICKS.addLast(now);
            if (rmb && !prevRmb) RMB_CLICKS.addLast(now);
            prevLmb = lmb;
            prevRmb = rmb;
            while (!LMB_CLICKS.isEmpty() && now - LMB_CLICKS.peekFirst() > 1000L) LMB_CLICKS.removeFirst();
            while (!RMB_CLICKS.isEmpty() && now - RMB_CLICKS.peekFirst() > 1000L) RMB_CLICKS.removeFirst();

            if (CONFIG.autoSprint && client.options.keyUp.isDown() && !client.player.isShiftKeyDown() && !client.player.horizontalCollision) {
                client.player.setSprinting(true);
            }

            if (client.player.hurtTime > 0) COMBO_COUNT = 0;

            FriendManager.tick(client);
            WorldVisualRenderer.tickPlayer(client);
        });

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (level.isClientSide() && entity instanceof LivingEntity target) {
                LAST_TARGET = target;
                LAST_TARGET_TIME = System.currentTimeMillis();
                COMBO_COUNT++;
                LAST_REACH = player.position().distanceTo(target.position());

                if (CONFIG.hitParticles) {
                    var type = switch (CONFIG.hitParticleType % 4) {
                        case 1 -> ParticleTypes.FLAME;
                        case 2 -> ParticleTypes.END_ROD;
                        case 3 -> ParticleTypes.TOTEM_OF_UNDYING;
                        default -> ParticleTypes.HEART;
                    };
                    for (int i = 0; 10 > i; i++) {
                        Minecraft.getInstance().particleEngine.createParticle(type,
                                target.getX() + (level.getRandom().nextDouble() - 0.5) * 0.8,
                                target.getY() + target.getBbHeight() * 0.6,
                                target.getZ() + (level.getRandom().nextDouble() - 0.5) * 0.8,
                                0, 0.08, 0);
                    }
                }
            }
            return InteractionResult.PASS;
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("skewvisuals", "hud"), (g, tickCounter) -> renderHud(g));
    }
    private static void renderHud(GuiGraphicsExtractor g) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.getDebugOverlay().showDebugScreen()) return;
        int sw = client.getWindow().getGuiScaledWidth();
        int sh = client.getWindow().getGuiScaledHeight();
        long now = System.currentTimeMillis();

        if (CONFIG.customCrosshair) {
            int cx = sw / 2, cy = sh / 2;
            int col = CONFIG.crosshairRgb ? Color.HSBtoRGB((now % 3000L) / 3000.0f, 0.85f, 1.0f) : CONFIG.crosshairColor;
            int style = CONFIG.crosshairStyle % 8;
            if (style == 0) g.fill(cx - 1, cy - 1, cx + 1, cy + 1, col);
            else if (style == 1) {
                g.fill(cx - 4, cy, cx - 1, cy + 1, col); g.fill(cx + 2, cy, cx + 5, cy + 1, col);
                g.fill(cx, cy - 4, cx + 1, cy - 1, col); g.fill(cx, cy + 2, cx + 1, cy + 5, col);
            } else {
                List<Integer> grid = CONFIG.customGrid;
                if (style == 7 && grid != null && grid.size() == 121) {
                    for (int r = 0; 11 > r; r++) for (int c = 0; 11 > c; c++) {
                        int px = grid.get(r * 11 + c);
                        if (px != 0) g.fill(cx + c - 5, cy + r - 5, cx + c - 4, cy + r - 4, CONFIG.crosshairRgb ? col : px);
                    }
                } else {
                    g.fill(cx - 3, cy - 3, cx + 4, cy + 4, col);
                }
            }
        }

        if (CONFIG.watermark) {
            int wx = CONFIG.watermarkX, wy = CONFIG.watermarkY;
            String text = "§b§lSKEW VISUALS §7| §f" + client.getFps() + " FPS";
            int w = client.font.width(text) + 12;
            g.fill(wx, wy, wx + w, wy + 16, 0xCC0E0E16);
            g.fill(wx, wy, wx + 2, wy + 16, 0xFF8A2BE2);
            g.drawString(client.font, text, wx + 6, wy + 4, 0xFFFFFF);
        }

        if (CONFIG.coordsHud) {
            BlockPos pos = client.player.blockPosition();
            String coords = String.format("§bXYZ: §f%d %d %d", pos.getX(), pos.getY(), pos.getZ());
            g.drawString(client.font, coords, 6, 25, 0xFFFFFF);
        }

        if (CONFIG.keystrokes) {
            int kx = CONFIG.keystrokesX, ky = CONFIG.keystrokesY;
            drawKey(g, client, kx + 22, ky, 20, 20, "W", client.options.keyUp.isDown());
            drawKey(g, client, kx, ky + 22, 20, 20, "A", client.options.keyLeft.isDown());
            drawKey(g, client, kx + 22, ky + 22, 20, 20, "S", client.options.keyDown.isDown());
            drawKey(g, client, kx + 44, ky + 22, 20, 20, "D", client.options.keyRight.isDown());
            drawKey(g, client, kx, ky + 44, 31, 18, "LMB " + getLmbCps(), client.options.keyAttack.isDown());
            drawKey(g, client, kx + 33, ky + 44, 31, 18, "RMB " + getRmbCps(), client.options.keyUse.isDown());
        }

        if (CONFIG.potionHud) {
            int px = CONFIG.potionX, py = CONFIG.potionY, row = 0;
            for (MobEffectInstance eff : client.player.getActiveEffects()) {
                String name = eff.getEffect().value().getDisplayName().getString();
                int sec = Math.max(0, eff.getDuration() / 20);
                g.drawString(client.font, String.format("§d%s §7%d:%02d", name, sec / 60, sec % 60), px, py + row * 11, 0xFFFFFF);
                row++;
            }
        }

        if (CONFIG.comboDisplay && COMBO_COUNT > 0) {
            g.drawString(client.font, String.format("§dCombo: §f%dx §7| §b%.2fm", COMBO_COUNT, LAST_REACH), sw / 2 + 12, sh / 2 - 14, 0xFFFFFF);
        }

        if (CONFIG.targetHud && LAST_TARGET != null && LAST_TARGET.isAlive() && 4000L > now - LAST_TARGET_TIME) {
            int tx = sw / 2 + 15, ty = sh / 2 + 24;
            float pct = Math.min(1.0f, LAST_TARGET.getHealth() / Math.max(1.0f, LAST_TARGET.getMaxHealth()));
            g.fill(tx, ty, tx + 115, ty + 28, 0xCC11111B);
            g.fill(tx, ty, tx + 115, ty + 1, 0xFF8A2BE2);
            g.drawString(client.font, LAST_TARGET.getName().getString(), tx + 5, ty + 4, 0xFFFFFF);
            g.fill(tx + 5, ty + 16, tx + 110, ty + 23, 0xFF2B2B3D);
            g.fill(tx + 5, ty + 16, tx + 5 + (int) (105 * pct), ty + 23, 0xFF00F5D4);
        }
    }

    private static void drawKey(GuiGraphicsExtractor g, Minecraft client, int x, int y, int w, int h, String label, boolean pressed) {
        g.fill(x, y, x + w, y + h, pressed ? 0xCC8A2BE2 : 0xAA0E0E16);
        int tw = client.font.width(label);
        g.drawString(client.font, label, x + (w - tw) / 2, y + (h - 8) / 2, 0xFFFFFF);
    }

    public static int getLmbCps() { return LMB_CLICKS.size(); }
    public static int getRmbCps() { return RMB_CLICKS.size(); }
}
