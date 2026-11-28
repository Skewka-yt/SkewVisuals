package com.skew.visuals.mixin;

import com.skew.visuals.SkewVisualsClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    private float zoomMultiplier = 1.0f;

    @Inject(method = "bobViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void onHurtCam(MatrixStack matrices, float f, CallbackInfo ci) {
        if (SkewVisualsClient.CONFIG.noHurtCam) {
            ci.cancel();
        }
    }

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void onGetFov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
        boolean zooming = SkewVisualsClient.ZOOM_KEY != null && SkewVisualsClient.ZOOM_KEY.isPressed();
        float target = zooming ? 0.25f : 1.0f;
        zoomMultiplier += (target - zoomMultiplier) * 0.15f;
        if (zoomMultiplier < 0.99f) {
            cir.setReturnValue(cir.getReturnValue() * zoomMultiplier);
        }
    }
}