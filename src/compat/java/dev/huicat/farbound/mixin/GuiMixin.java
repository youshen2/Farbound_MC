package dev.huicat.farbound.mixin;

import dev.huicat.farbound.Director;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType; // new
import dev.huicat.farbound.TitleTexture;
import com.mojang.blaze3d.systems.RenderSystem; // old
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class GuiMixin {
    @Inject(method = {"renderCrosshair","renderHotbarAndDecorations"}, at = @At("HEAD"), cancellable = true)
    private void farbound$hideControls(CallbackInfo ci) {
        if (Director.hideHotbar()) ci.cancel();
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void farbound$title(GuiGraphics g, DeltaTracker delta, CallbackInfo ci) {
        var shot = Director.active();
        if (shot == null) return;
        var id = TitleTexture.current();
        if (id == null) return;
        float t = Director.time();
        int width = g.guiWidth(), height = g.guiHeight();
        float alpha = (float)Director.opacity(t);
        if (alpha < .004) return;
        double scale = .745 + .062 * (1-Director.smooth((t-22)/15.));
        int w = (int)Math.round(Math.min(width,height*2.25) * scale);
        int h = w / 4;
        int x = (width-w)/2, y = (int)Math.round(height*.481 - h*.5);
        RenderSystem.enableBlend(); // old
        g.setColor(1,1,1,alpha); // old
        g.blit(id,x,y,w,h,0f,0f,2048,512,2048,512); // old
        g.setColor(1,1,1,1); // old
        RenderSystem.disableBlend(); // old
        g.blit(RenderType::guiTextured,id,x,y,0f,0f,w,h,2048,512,2048,512,(Math.round(255*alpha)<<24)|0xffffff); // new
    }
}
