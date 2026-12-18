package dev.huicat.farbound.mixin;

import dev.huicat.farbound.Director;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class HandMixin {
    @Inject(method = {"renderItemInHand", "bobView"}, at = @At("HEAD"), cancellable = true)
    private void farbound$steady(CallbackInfo ci) {
        if (Director.movingCamera()) ci.cancel();
    }
}
