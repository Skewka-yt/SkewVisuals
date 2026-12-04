package com.skew.visuals.mixin;

import com.skew.visuals.SkewVisualsClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void onRenderHand(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        if (SkewVisualsClient.CONFIG.compactShieldTotem && (item.getItem() instanceof ShieldItem || item.isOf(Items.TOTEM_OF_UNDYING))) {
            matrices.translate(0.0f, -0.08f, 0.0f);
            matrices.scale(0.75f, 0.75f, 0.75f);
        }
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
}
