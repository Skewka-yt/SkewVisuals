package com.skew.visuals.mixin;

import com.skew.visuals.SkewVisualsClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "bobViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void onHurtCam(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (SkewVisualsClient.CONFIG.noHurtCam) {
            ci.cancel();
        }
    }

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void onGetFov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
        if (SkewVisualsClient.ZOOM_KEY != null && SkewVisualsClient.ZOOM_KEY.isPressed()) {
            cir.setReturnValue(cir.getReturnValue() * 0.25);
        }
    }

    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void onProjection(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Matrix4f> cir) {
        int mode = SkewVisualsClient.CONFIG.aspectRatioMode;
        if (mode == 0) return;
        float ratio = (mode == 1) ? 1.333f : (mode == 2 ? 1.6f : 1.25f);
        Matrix4f mat = cir.getReturnValue();
        mat.multiply(Matrix4f.scale(1.777f / ratio, 1.0f, 1.0f));
        cir.setReturnValue(mat);
    }
}
