package com.skew.visuals.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.skew.visuals.SkewVisualsClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void onRenderHand(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (!SkewVisualsClient.CONFIG.viewModel) return;
        boolean right = (hand == Hand.MAIN_HAND && player.getMainArm() == Arm.RIGHT)
                || (hand == Hand.OFF_HAND && player.getMainArm() == Arm.LEFT);
        if (right) {
            matrices.translate(SkewVisualsClient.CONFIG.rightX, SkewVisualsClient.CONFIG.rightY, SkewVisualsClient.CONFIG.rightZ);
            float s = SkewVisualsClient.CONFIG.rightScale;
            matrices.scale(s, s, s);
        } else {
            matrices.translate(SkewVisualsClient.CONFIG.leftX, SkewVisualsClient.CONFIG.leftY, SkewVisualsClient.CONFIG.leftZ);
            float s = SkewVisualsClient.CONFIG.leftScale;
            matrices.scale(s, s, s);
        }
    }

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