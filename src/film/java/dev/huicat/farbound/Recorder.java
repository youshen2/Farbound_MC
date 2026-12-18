package dev.huicat.farbound;

import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;
import java.io.*;
import java.nio.*;
import java.nio.channels.*;
import java.nio.file.*;

/** 只读取开发客户端的主渲染目标，不采集桌面或麦克风。 */
final class Recorder {
    private final Process ffmpeg;
    private final WritableByteChannel pipe;
    private final ByteBuffer rgba;
    private final long start;
    private int frames;

    Recorder(Minecraft mc, String take) throws IOException {
        var target = mc.getMainRenderTarget();
        int w = target.width, h = target.height;
        rgba = ByteBuffer.allocateDirect(w*h*4);
        ffmpeg = new ProcessBuilder("ffmpeg","-hide_banner","-loglevel","warning","-y",
                "-f","rawvideo","-pixel_format","rgba","-video_size",w+"x"+h,"-framerate","30","-i","-",
                "-vf","vflip,scale=min(1920\\,iw):-2:flags=lanczos,format=yuv420p",
                "-c:v","libx264","-preset","veryfast","-crf","15","-movflags","+faststart",
                Film.OUT.resolve(take+".mp4").toString()).redirectError(ProcessBuilder.Redirect.INHERIT).start();
        pipe = Channels.newChannel(ffmpeg.getOutputStream());
        Path wave = Film.OUT.resolve("world.wav");
        System.out.println("RECORD "+take+" "+w+"x"+h+" audioByte="+(Files.exists(wave)?Files.size(wave):0));
        start = System.nanoTime();
    }
    void frame(Minecraft mc) throws IOException {
        int latest = (int)((System.nanoTime()-start)*30/1_000_000_000L);
        if (latest < frames) return;
        var target = mc.getMainRenderTarget();
        rgba.clear();
        GL11.glReadPixels(0,0,target.width,target.height,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,rgba);
        while (frames<=latest) {
            rgba.rewind();
            while(rgba.hasRemaining()) pipe.write(rgba);
            frames++;
        }
    }
    void close() throws Exception {
        pipe.close();
        System.out.println("FINISH frames="+frames+" exit="+ffmpeg.waitFor());
    }
}
