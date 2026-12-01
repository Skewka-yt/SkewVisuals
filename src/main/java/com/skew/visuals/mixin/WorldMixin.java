package com.skew.visuals.mixin;

import com.skew.visuals.SkewVisualsClient;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public class WorldMixin {

    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void onGetTimeOfDay(CallbackInfoReturnable<Long> cir) {
        int mode = SkewVisualsClient.CONFIG.customTimeMode;
        if (mode == 1) cir.setReturnValue(18000L);
        else if (mode == 2) cir.setReturnValue(12600L);
        else if (mode == 3) cir.setReturnValue(6000L);
    }

    @Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
    private void onGetRain(float delta, CallbackInfoReturnable<Float> cir) {
        if (SkewVisualsClient.CONFIG.noWeather) cir.setReturnValue(0.0f);
    }

    @Inject(method = "getThunderGradient", at = @At("HEAD"), cancellable = true)
    private void onGetThunder(float delta, CallbackInfoReturnable<Float> cir) {
        if (SkewVisualsClient.CONFIG.noWeather) cir.setReturnValue(0.0f);
    }
}
