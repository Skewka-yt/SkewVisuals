package com.skew.visuals.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.skew.visuals.SkewVisualsClient;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BackgroundRenderer.class)
public class BackgroundRendererMixin {

    @Inject(method = "render", at = @At("RETURN"))
    private static void onRenderFog(Camera camera, float tickDelta, ClientWorld world, int i, float f, CallbackInfo ci) {
        if (SkewVisualsClient.CONFIG.customFog) {
            RenderSystem.clearColor(
                    SkewVisualsClient.CONFIG.fogRed,
                    SkewVisualsClient.CONFIG.fogGreen,
                    SkewVisualsClient.CONFIG.fogBlue,
                    1.0f
            );
        }
    }
}
