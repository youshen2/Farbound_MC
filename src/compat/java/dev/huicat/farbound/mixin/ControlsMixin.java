package dev.huicat.farbound.mixin;

import dev.huicat.farbound.SettingsScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@Mixin(Options.class)
abstract class ControlsMixin {
    @Shadow @Final @Mutable public KeyMapping[] keyMappings;

    // 在原版读取按键配置前追加入口，保留已有按键及其他模组的注册项。
    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;load()V"))
    private void farbound$register(CallbackInfo ci) {
        keyMappings = Arrays.copyOf(keyMappings, keyMappings.length + 1);
        keyMappings[keyMappings.length - 1] = SettingsScreen.OPEN;
    }
}
