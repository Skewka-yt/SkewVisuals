package com.skew.visuals.mixin;

import com.skew.visuals.SkewVisualsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.Color;
import java.util.List;

@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Inject(method = "render", at = @At("TAIL"))
    private void onRenderHud(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.getDebugHud().shouldShowDebugHud()) return;
        int sw = client.getWindow().getScaledWidth();
        int sh = client.getWindow().getScaledHeight();
        long now = System.currentTimeMillis();

        if (SkewVisualsClient.CONFIG.customCrosshair) {
            int cx = sw / 2, cy = sh / 2;
            int col = SkewVisualsClient.CONFIG.crosshairRgb
                    ? Color.HSBtoRGB((now % 3000L) / 3000.0f, 0.85f, 1.0f)
                    : SkewVisualsClient.CONFIG.crosshairColor;
            int style = SkewVisualsClient.CONFIG.crosshairStyle % 8;
            if (style == 0) context.fill(cx - 1, cy - 1, cx + 1, cy + 1, col);
            else if (style == 1) {
                context.fill(cx - 4, cy, cx - 1, cy + 1, col);
                context.fill(cx + 2, cy, cx + 5, cy + 1, col);
                context.fill(cx, cy - 4, cx + 1, cy - 1, col);
                context.fill(cx, cy + 2, cx + 1, cy + 5, col);
            } else {
                List<Integer> grid = SkewVisualsClient.CONFIG.customGrid;
                if (style == 7 && grid != null && grid.size() == 121) {
                    for (int r = 0; 11 > r; r++) {
                        for (int c = 0; 11 > c; c++) {
                            int px = grid.get(r * 11 + c);
                            if (px != 0) {
                                context.fill(cx + c - 5, cy + r - 5, cx + c - 4, cy + r - 4,
                                        SkewVisualsClient.CONFIG.crosshairRgb ? col : px);
                            }
                        }
                    }
                } else {
                    context.fill(cx - 3, cy - 3, cx + 4, cy + 4, col);
                }
            }
        }

        if (SkewVisualsClient.CONFIG.watermark) {
            int wx = SkewVisualsClient.CONFIG.watermarkX, wy = SkewVisualsClient.CONFIG.watermarkY;
            String text = "§b§lSKEW VISUALS §7| §f" + client.getCurrentFps() + " FPS";
            int w = client.textRenderer.getWidth(text) + 12;
            context.fill(wx, wy, wx + w, wy + 16, 0xCC0E0E16);
            context.fill(wx, wy, wx + 2, wy + 16, 0xFF8A2BE2);
            context.drawTextWithShadow(client.textRenderer, text, wx + 6, wy + 4, 0xFFFFFF);
        }

        if (SkewVisualsClient.CONFIG.coordsHud) {
            BlockPos pos = client.player.getBlockPos();
            String coords = String.format("§bXYZ: §f%d %d %d", pos.getX(), pos.getY(), pos.getZ());
            context.drawTextWithShadow(client.textRenderer, coords, 6, 25, 0xFFFFFF);
        }

        if (SkewVisualsClient.CONFIG.keystrokes) {
            int kx = SkewVisualsClient.CONFIG.keystrokesX, ky = SkewVisualsClient.CONFIG.keystrokesY;
            drawKey(context, client, kx + 22, ky, 20, 20, "W", client.options.forwardKey.isPressed());
            drawKey(context, client, kx, ky + 22, 20, 20, "A", client.options.leftKey.isPressed());
            drawKey(context, client, kx + 22, ky + 22, 20, 20, "S", client.options.backKey.isPressed());
            drawKey(context, client, kx + 44, ky + 22, 20, 20, "D", client.options.rightKey.isPressed());
            drawKey(context, client, kx, ky + 44, 31, 18, "LMB " + SkewVisualsClient.getLmbCps(), client.options.attackKey.isPressed());
            drawKey(context, client, kx + 33, ky + 44, 31, 18, "RMB " + SkewVisualsClient.getRmbCps(), client.options.useKey.isPressed());
        }

        if (SkewVisualsClient.CONFIG.armorHud) {
            int ax = SkewVisualsClient.CONFIG.armorX, ay = SkewVisualsClient.CONFIG.armorY, idx = 0;
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (EquipmentSlot slot : slots) {
                ItemStack stack = client.player.getEquippedStack(slot);
                if (!stack.isEmpty()) {
                    context.drawItem(stack, ax + idx * 18, ay);
                    context.drawStackOverlay(client.textRenderer, stack, ax + idx * 18, ay);
                    idx++;
                }
            }
        }

        if (SkewVisualsClient.CONFIG.potionHud) {
            int px = SkewVisualsClient.CONFIG.potionX, py = SkewVisualsClient.CONFIG.potionY, row = 0;
            for (StatusEffectInstance eff : client.player.getStatusEffects()) {
                String name = eff.getEffectType().value().getName().getString();
                int sec = Math.max(0, eff.getDuration() / 20);
                context.drawTextWithShadow(client.textRenderer, String.format("§d%s §7%d:%02d", name, sec / 60, sec % 60), px, py + row * 11, 0xFFFFFF);
                row++;
            }
        }

        if (SkewVisualsClient.CONFIG.comboDisplay && SkewVisualsClient.COMBO_COUNT > 0) {
            String dmgTxt = SkewVisualsClient.LAST_DEALT_DAMAGE > 0.05f
                    ? String.format(" §7| §c-%.1f❤", SkewVisualsClient.LAST_DEALT_DAMAGE)
                    : "";
            context.drawTextWithShadow(client.textRenderer, String.format("§dCombo: §f%dx%s", SkewVisualsClient.COMBO_COUNT, dmgTxt), sw / 2 + 12, sh / 2 - 14, 0xFFFFFF);
        }

        if (SkewVisualsClient.CONFIG.targetHud && SkewVisualsClient.LAST_TARGET != null && SkewVisualsClient.LAST_TARGET.isAlive() && 4000L > now - SkewVisualsClient.LAST_TARGET_TIME) {
            int tx = sw / 2 + 15, ty = sh / 2 + 24;
            float hp = Math.max(0.0f, SkewVisualsClient.LAST_TARGET.getHealth());
            float maxHp = Math.max(1.0f, SkewVisualsClient.LAST_TARGET.getMaxHealth());
            float pct = Math.min(1.0f, hp / maxHp);
            String hpLabel = String.format("§f%s §c%.1f❤", SkewVisualsClient.LAST_TARGET.getName().getString(), hp);
            context.fill(tx, ty, tx + 125, ty + 28, 0xCC11111B);
            context.fill(tx, ty, tx + 125, ty + 1, 0xFF8A2BE2);
            context.drawTextWithShadow(client.textRenderer, hpLabel, tx + 5, ty + 4, 0xFFFFFF);
            context.fill(tx + 5, ty + 16, tx + 120, ty + 23, 0xFF2B2B3D);
            context.fill(tx + 5, ty + 16, tx + 5 + (int) (115 * pct), ty + 23, 0xFF00F5D4);
        }
    }

    private static void drawKey(DrawContext context, MinecraftClient client, int x, int y, int w, int h, String label, boolean pressed) {
        context.fill(x, y, x + w, y + h, pressed ? 0xCC8A2BE2 : 0xAA0E0E16);
        int tw = client.textRenderer.getWidth(label);
        context.drawTextWithShadow(client.textRenderer, label, x + (w - tw) / 2, y + (h - 8) / 2, 0xFFFFFF);
    }
}
