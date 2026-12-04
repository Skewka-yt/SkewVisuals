package com.skew.visuals.mixin;

import com.skew.visuals.SkewVisualsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.Color;
import java.util.List;

@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Shadow @Final private MinecraftClient client;
    private long lastCacheTime = 0L;
    private int cachedTotems = 0;
    private String cachedCoords = "";

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void onRenderCrosshair(MatrixStack matrices, CallbackInfo ci) {
        if (!SkewVisualsClient.CONFIG.customCrosshair) return;
        ci.cancel();

        int cx = client.getWindow().getScaledWidth() / 2;
        int cy = client.getWindow().getScaledHeight() / 2;
        int col = SkewVisualsClient.CONFIG.crosshairRgb
                ? Color.HSBtoRGB((System.currentTimeMillis() % 3000L) / 3000.0f, 0.85f, 1.0f)
                : SkewVisualsClient.CONFIG.crosshairColor;

        matrices.push();
        matrices.translate(cx, cy, 0);
        float s = SkewVisualsClient.CONFIG.crosshairScale;
        matrices.scale(s, s, 1.0f);

        int style = SkewVisualsClient.CONFIG.crosshairStyle % 8;
        if (style == 0) {
            DrawableHelper.fill(matrices, -1, -1, 1, 1, col);
        } else if (style == 1) {
            DrawableHelper.fill(matrices, -4, 0, -1, 1, col);
            DrawableHelper.fill(matrices, 2, 0, 5, 1, col);
            DrawableHelper.fill(matrices, 0, -4, 1, -1, col);
            DrawableHelper.fill(matrices, 0, 2, 1, 5, col);
        } else if (style == 2) {
            DrawableHelper.fill(matrices, 0, -4, 1, -3, col);
            DrawableHelper.fill(matrices, -2, -2, -1, -1, col);
            DrawableHelper.fill(matrices, 2, -2, 3, -1, col);
            DrawableHelper.fill(matrices, -4, 0, -3, 1, col);
            DrawableHelper.fill(matrices, 4, 0, 5, 1, col);
            DrawableHelper.fill(matrices, -2, 2, -1, 3, col);
            DrawableHelper.fill(matrices, 2, 2, 3, 3, col);
            DrawableHelper.fill(matrices, 0, 4, 1, 5, col);
        } else if (style == 3) {
            DrawableHelper.fill(matrices, -5, -4, -4, 5, col);
            DrawableHelper.fill(matrices, -5, -4, -2, -3, col);
            DrawableHelper.fill(matrices, -5, 4, -2, 5, col);
            DrawableHelper.fill(matrices, 4, -4, 5, 5, col);
            DrawableHelper.fill(matrices, 2, -4, 5, -3, col);
            DrawableHelper.fill(matrices, 2, 4, 5, 5, col);
            DrawableHelper.fill(matrices, 0, 0, 1, 1, col);
        } else if (style == 4) {
            for (int a = 0; 360 > a; a += 20) {
                double r = Math.toRadians(a);
                int px = (int) Math.round(Math.cos(r) * 4.0);
                int py = (int) Math.round(Math.sin(r) * 4.0);
                DrawableHelper.fill(matrices, px, py, px + 1, py + 1, col);
            }
        } else if (style == 5) {
            DrawableHelper.fill(matrices, 0, -2, 1, -1, col);
            DrawableHelper.fill(matrices, -1, -1, 0, 0, col);
            DrawableHelper.fill(matrices, 1, -1, 2, 0, col);
            DrawableHelper.fill(matrices, -2, 0, -1, 1, col);
            DrawableHelper.fill(matrices, 2, 0, 3, 1, col);
        } else if (style == 6) {
            int gold = 0xFFFFD60A;
            DrawableHelper.fill(matrices, -2, -3, -1, -1, gold);
            DrawableHelper.fill(matrices, 2, -3, 3, -1, gold);
            DrawableHelper.fill(matrices, -3, 1, -2, 2, gold);
            DrawableHelper.fill(matrices, -2, 2, 3, 3, gold);
            DrawableHelper.fill(matrices, 3, 1, 4, 2, gold);
        } else {
            List<Integer> grid = SkewVisualsClient.CONFIG.customGrid;
            if (grid != null && grid.size() == 121) {
                for (int r = 0; 11 > r; r++) {
                    for (int c = 0; 11 > c; c++) {
                        int px = grid.get(r * 11 + c);
                        if (px != 0) {
                            int drawCol = SkewVisualsClient.CONFIG.crosshairRgb ? col : px;
                            DrawableHelper.fill(matrices, c - 5, r - 5, c - 4, r - 4, drawCol);
                        }
                    }
                }
            }
        }
        matrices.pop();
    }
    @Inject(method = "render", at = @At("TAIL"))
    private void onRenderHud(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (client.player == null || client.options.debugEnabled) return;
        int sw = client.getWindow().getScaledWidth();
        int sh = client.getWindow().getScaledHeight();

        long now = System.currentTimeMillis();
        if (now - lastCacheTime > 250L) {
            lastCacheTime = now;
            if (SkewVisualsClient.CONFIG.totemCounter) {
                int count = 0;
                for (int i = 0; client.player.getInventory().size() > i; i++) {
                    ItemStack st = client.player.getInventory().getStack(i);
                    if (st.getItem() == Items.TOTEM_OF_UNDYING) count += st.getCount();
                }
                cachedTotems = count;
            }
            if (SkewVisualsClient.CONFIG.coordsHud) {
                BlockPos pos = client.player.getBlockPos();
                boolean nether = client.world != null && client.world.getRegistryKey().getValue().getPath().contains("nether");
                int ox = nether ? pos.getX() * 8 : pos.getX() / 8;
                int oz = nether ? pos.getZ() * 8 : pos.getZ() / 8;
                cachedCoords = String.format("§bXYZ: §f%d %d %d §7(%s: %d %d)", pos.getX(), pos.getY(), pos.getZ(), nether ? "OW" : "Nether", ox, oz);
            }
        }

        if (SkewVisualsClient.CONFIG.watermark) {
            int wx = SkewVisualsClient.CONFIG.watermarkX;
            int wy = SkewVisualsClient.CONFIG.watermarkY;
            String text = "§b§lSKEW VISUALS §7| §f" + client.getCurrentFps() + " FPS";
            int w = client.textRenderer.getWidth(text) + 12;
            DrawableHelper.fill(matrices, wx, wy, wx + w, wy + 16, 0xCC0E0E16);
            DrawableHelper.fill(matrices, wx, wy, wx + 2, wy + 16, 0xFF8A2BE2);
            client.textRenderer.drawWithShadow(matrices, text, wx + 6, wy + 4, 0xFFFFFF);
        }

        if (SkewVisualsClient.CONFIG.coordsHud && !cachedCoords.isEmpty()) {
            client.textRenderer.drawWithShadow(matrices, cachedCoords, 6, 25, 0xFFFFFF);
        }

        if (SkewVisualsClient.CONFIG.keystrokes) {
            int kx = SkewVisualsClient.CONFIG.keystrokesX;
            int ky = SkewVisualsClient.CONFIG.keystrokesY;
            drawKey(matrices, kx + 22, ky, 20, 20, "W", client.options.forwardKey.isPressed());
            drawKey(matrices, kx, ky + 22, 20, 20, "A", client.options.leftKey.isPressed());
            drawKey(matrices, kx + 22, ky + 22, 20, 20, "S", client.options.backKey.isPressed());
            drawKey(matrices, kx + 44, ky + 22, 20, 20, "D", client.options.rightKey.isPressed());
            drawKey(matrices, kx, ky + 44, 31, 18, "LMB " + SkewVisualsClient.getLmbCps(), client.options.attackKey.isPressed());
            drawKey(matrices, kx + 33, ky + 44, 31, 18, "RMB " + SkewVisualsClient.getRmbCps(), client.options.useKey.isPressed());
        }

        if (SkewVisualsClient.CONFIG.totemCounter && cachedTotems > 0) {
            int tx = sw / 2 + 12;
            int ty = sh / 2 + 6;
            client.getItemRenderer().renderInGuiWithOverrides(matrices, new ItemStack(Items.TOTEM_OF_UNDYING), tx, ty);
            client.textRenderer.drawWithShadow(matrices, "§e" + cachedTotems, tx + 14, ty + 6, 0xFFFFFF);
        }

        if (SkewVisualsClient.CONFIG.armorHud) {
            int ax = SkewVisualsClient.CONFIG.armorX;
            int ay = SkewVisualsClient.CONFIG.armorY;
            int idx = 0;
            for (int i = 39; i >= 36; i--) {
                ItemStack armor = client.player.getInventory().getStack(i);
                if (!armor.isEmpty()) {
                    client.getItemRenderer().renderInGuiWithOverrides(matrices, armor, ax + idx * 20, ay);
                    int pct = Math.max(0, (int) ((1.0f - (float) armor.getDamage() / Math.max(1, armor.getMaxDamage())) * 100));
                    client.textRenderer.drawWithShadow(matrices, "§7" + pct + "%", ax + idx * 20, ay + 16, 0xFFFFFF);
                    idx++;
                }
            }
        }

        if (SkewVisualsClient.CONFIG.potionHud) {
            int px = SkewVisualsClient.CONFIG.potionX;
            int py = SkewVisualsClient.CONFIG.potionY;
            int row = 0;
            for (StatusEffectInstance eff : client.player.getStatusEffects()) {
                String name = eff.getEffectType().getName().getString();
                int sec = Math.max(0, eff.getDuration() / 20);
                String dur = String.format("%d:%02d", sec / 60, sec % 60);
                client.textRenderer.drawWithShadow(matrices, "§d" + name + " §7" + dur, px, py + row * 11, 0xFFFFFF);
                row++;
            }
        }

        if (SkewVisualsClient.CONFIG.comboDisplay && SkewVisualsClient.COMBO_COUNT > 0) {
            String comboTxt = String.format("§dCombo: §f%dx §7| §b%.2fm", SkewVisualsClient.COMBO_COUNT, SkewVisualsClient.LAST_REACH);
            client.textRenderer.drawWithShadow(matrices, comboTxt, sw / 2 + 12, sh / 2 - 14, 0xFFFFFF);
        }

        if (SkewVisualsClient.CONFIG.targetHud && SkewVisualsClient.LAST_TARGET != null
                && SkewVisualsClient.LAST_TARGET.isAlive()
                && 4000L > now - SkewVisualsClient.LAST_TARGET_TIME) {
            int tx = sw / 2 + 15;
            int ty = sh / 2 + 24;
            float hp = SkewVisualsClient.LAST_TARGET.getHealth();
            float maxHp = Math.max(1.0f, SkewVisualsClient.LAST_TARGET.getMaxHealth());
            float pct = Math.min(1.0f, hp / maxHp);

            DrawableHelper.fill(matrices, tx, ty, tx + 115, ty + 28, 0xCC11111B);
            DrawableHelper.fill(matrices, tx, ty, tx + 115, ty + 1, 0xFF8A2BE2);
            client.textRenderer.drawWithShadow(matrices, SkewVisualsClient.LAST_TARGET.getName().getString(), tx + 5, ty + 4, 0xFFFFFF);
            DrawableHelper.fill(matrices, tx + 5, ty + 16, tx + 110, ty + 23, 0xFF2B2B3D);
            DrawableHelper.fill(matrices, tx + 5, ty + 16, tx + 5 + (int) (105 * pct), ty + 23, 0xFF00F5D4);
        }
    }

    private void drawKey(MatrixStack matrices, int x, int y, int w, int h, String label, boolean pressed) {
        DrawableHelper.fill(matrices, x, y, x + w, y + h, pressed ? 0xCC8A2BE2 : 0xAA0E0E16);
        int tw = client.textRenderer.getWidth(label);
        client.textRenderer.drawWithShadow(matrices, label, x + (w - tw) / 2, y + (h - 8) / 2, 0xFFFFFF);
    }
}
