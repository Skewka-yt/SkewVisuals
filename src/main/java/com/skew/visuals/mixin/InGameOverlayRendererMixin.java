package com.skew.visuals.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.skew.visuals.SkewVisualsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayRendererMixin {

    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void onRenderFire(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        if (SkewVisualsClient.CONFIG.lowFire) {
            matrices.translate(0.0, -0.28, 0.0);
        }
        if (SkewVisualsClient.CONFIG.customFireColor) {
            RenderSystem.color4f(0.65f, 0.25f, 1.0f, 0.9f);
        }
    }
}
