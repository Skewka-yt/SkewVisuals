package com.skew.visuals.mixin;

import com.skew.visuals.SkewVisualsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.Color;

@Mixin(InGameHud.class)
public class InGameHudMixin extends DrawableHelper {

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void onRenderCrosshair(MatrixStack matrices, CallbackInfo ci) {
        if (!SkewVisualsClient.CONFIG.customCrosshair) return;
        ci.cancel();

        MinecraftClient mc = MinecraftClient.getInstance();
        int cx = mc.getWindow().getScaledWidth() / 2;
        int cy = mc.getWindow().getScaledHeight() / 2;
        int col = Color.HSBtoRGB((System.currentTimeMillis() % 4000L) / 4000f, 0.7f, 1.0f);
        int style = SkewVisualsClient.CONFIG.crosshairStyle;

        if (style == 0) {
            fill(matrices, cx - 5, cy - 1, cx - 2, cy + 1, col);
            fill(matrices, cx + 2, cy - 1, cx + 5, cy + 1, col);
            fill(matrices, cx - 1, cy - 5, cx + 1, cy - 2, col);
            fill(matrices, cx - 1, cy + 2, cx + 1, cy + 5, col);
        } else if (style == 1) {
            fill(matrices, cx - 2, cy - 2, cx + 2, cy + 2, col);
        } else if (style == 2) {
            fill(matrices, cx - 4, cy - 5, cx + 4, cy - 4, col);
            fill(matrices, cx - 4, cy + 4, cx + 4, cy + 5, col);
            fill(matrices, cx - 5, cy - 4, cx - 4, cy + 4, col);
            fill(matrices, cx + 4, cy - 4, cx + 5, cy + 4, col);
        } else {
            int yellow = 0xFFFFD700;
            fill(matrices, cx - 3, cy - 3, cx - 1, cy - 1, yellow);
            fill(matrices, cx + 1, cy - 3, cx + 3, cy - 1, yellow);
            fill(matrices, cx - 4, cy + 1, cx - 2, cy + 2, yellow);
            fill(matrices, cx - 2, cy + 2, cx + 2, cy + 3, yellow);
            fill(matrices, cx + 2, cy + 1, cx + 4, cy + 2, yellow);
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void onRenderHud(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.hudHidden) return;

        int accent = SkewVisualsClient.CONFIG.rgbBorder
                ? Color.HSBtoRGB((System.currentTimeMillis() % 4000L) / 4000f, 0.75f, 1.0f)
                : SkewVisualsClient.CONFIG.accentColor;

        if (SkewVisualsClient.CONFIG.watermark) {
            fill(matrices, 6, 6, 134, 22, 0xBB111118);
            fill(matrices, 6, 6, 8, 22, accent);
            String fps = mc.fpsDebugString.split(" ")[0];
            drawStringWithShadow(matrices, mc.textRenderer, "§lSKEW §dVISUALS §7| " + fps + " FPS", 12, 10, 0xFFFFFFFF);
        }

        if (SkewVisualsClient.CONFIG.keystrokes) {
            int kx = 8, ky = 30;
            drawKey(matrices, mc, "W", kx + 22, ky, mc.options.keyForward.isPressed(), accent);
            drawKey(matrices, mc, "A", kx, ky + 22, mc.options.keyLeft.isPressed(), accent);
            drawKey(matrices, mc, "S", kx + 22, ky + 22, mc.options.keyBack.isPressed(), accent);
            drawKey(matrices, mc, "D", kx + 44, ky + 22, mc.options.keyRight.isPressed(), accent);
            drawKey(matrices, mc, "LMB", kx, ky + 44, mc.options.keyAttack.isPressed(), accent);
            drawKey(matrices, mc, "RMB", kx + 33, ky + 44, mc.options.keyUse.isPressed(), accent);
        }

        LivingEntity target = SkewVisualsClient.LAST_TARGET;
        if (SkewVisualsClient.CONFIG.targetHud && target != null && target.isAlive()
                && System.currentTimeMillis() - SkewVisualsClient.LAST_TARGET_TIME < 4000L) {
            int tx = mc.getWindow().getScaledWidth() / 2 + 16;
            int ty = mc.getWindow().getScaledHeight() / 2 + 16;
            fill(matrices, tx, ty, tx + 115, ty + 34, 0xCC111118);
            fill(matrices, tx, ty, tx + 115, ty + 2, accent);
            drawStringWithShadow(matrices, mc.textRenderer, target.getName().getString(), tx + 6, ty + 6, 0xFFFFFFFF);
            float hpRatio = Math.min(1.0f, target.getHealth() / target.getMaxHealth());
            fill(matrices, tx + 6, ty + 20, tx + 109, ty + 28, 0x66000000);
            fill(matrices, tx + 6, ty + 20, tx + 6 + (int) (103 * hpRatio), ty + 28, accent);
        }
    }

    private void drawKey(MatrixStack m, MinecraftClient mc, String label, int x, int y, boolean pressed, int accent) {
        int w = label.length() > 1 ? 31 : 20;
        fill(m, x, y, x + w, y + 20, pressed ? accent : 0x99111118);
        drawCenteredText(m, mc.textRenderer, label, x + w / 2, y + 6, 0xFFFFFFFF);
    }
}
