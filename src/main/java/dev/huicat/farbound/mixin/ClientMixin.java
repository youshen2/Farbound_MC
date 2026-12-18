package dev.huicat.farbound.mixin;

import dev.huicat.farbound.Director;
import dev.huicat.farbound.SettingsScreen;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class ClientMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void farbound$tick(CallbackInfo ci) {
        var mc = Minecraft.getInstance();
        if (SettingsScreen.OPEN.consumeClick() && mc.player != null && mc.screen == null) {
            mc.setScreen(new SettingsScreen(null));
        }
        Director.tick(mc);
    }
}
