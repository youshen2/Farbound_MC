package dev.huicat.farbound;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.concurrent.CompletableFuture;

public final class TitleTexture {
    private static final ResourceLocation ACTIVE = ResourceLocation.fromNamespaceAndPath("farbound", "active_title");
    private static CompletableFuture<BufferedImage> pending;
    private static ResourceLocation current;

    static void prepare(String key) {
        var custom = ResourceLocation.fromNamespaceAndPath("farbound", "textures/title/" + key.replace(':','/') + ".png");
        current = null;
        pending = null;
        if (Minecraft.getInstance().getResourceManager().getResource(custom).isPresent()) {
            current = custom;
            return;
        }
        String title = Discovery.title(key);
        pending = CompletableFuture.supplyAsync(() -> TitlePainter.render(title, Discovery.readable(key)));
    }

    // 纹理管理器替换同名纹理时会回收上一次的图像。
    public static ResourceLocation current() {
        if (pending == null || !pending.isDone()) return current;
        var task = pending;
        pending = null;
        var raster = task.join();
        int[] pixels = ((DataBufferInt)raster.getRaster().getDataBuffer()).getData();
        int width = raster.getWidth(), height = raster.getHeight();
        var image = new NativeImage(width,height,false);
        for (int y=0; y<height; ++y) {
            for (int x=0; x<width; ++x) {
                int argb = pixels[y*width+x];
                image.setPixel(x,y,argb);
            }
        }
        var texture = new DynamicTexture(() -> "Farbound title", image);
        Minecraft.getInstance().getTextureManager().register(ACTIVE,texture);
        return current = ACTIVE;
    }
}
