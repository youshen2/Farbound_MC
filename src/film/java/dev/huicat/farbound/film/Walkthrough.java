package dev.huicat.farbound.film;
import dev.huicat.farbound.Film;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class Walkthrough {
    @Inject(method="tick",at=@At("RETURN"))
    private void farbound$walk(CallbackInfo ci) throws Exception {
        Film.tick(Minecraft.getInstance());
    }
    @Inject(method="runTick",at=@At(value="INVOKE",target="Lcom/mojang/blaze3d/pipeline/RenderTarget;unbindWrite()V"))
    private void farbound$frame(CallbackInfo ci) throws Exception {
        Film.frame(Minecraft.getInstance());
    }
}
