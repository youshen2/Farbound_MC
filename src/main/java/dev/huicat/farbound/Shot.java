package dev.huicat.farbound;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public record Shot(String key, Vec3 origin, Vec3 offset, Vec3 focus) {
    // 在触发帧选机位，演出中保持同一景别和方位，避免候选分数变化造成跳切。
    static Shot frame(LocalPlayer p, ClientLevel level, Discovery place, boolean move) {
        Vec3 eye = p.getEyePosition();
        Vec3 focus = place.landmark();
        Vec3 look = p.getLookAngle().multiply(1,0,1).normalize();
        Vec3 forward = focus == null ? look : focus.subtract(eye).multiply(1,0,1).normalize();
        if (forward.lengthSqr() < .5) forward = new Vec3(0,0,1);
        if (focus == null) focus = eye.add(forward.scale(27)).add(0,2,0);
        Vec3 best = null;
        double score = Double.NEGATIVE_INFINITY;
        if (move) {
            for (int degrees : new int[]{-18,18,0,-38,38,-65,65,-92,92}) {
                Vec3 dir = forward.yRot((float)Math.toRadians(degrees));
                for (double height : new double[]{10,15,6}) {
                    Vec3 ray = dir.scale(-19).add(0,height,0);
                    Vec3 offset = clear(level,p,eye,ray);
                    if (offset.length() < 6) continue;
                    Vec3 camera = eye.add(offset);
                    Vec3 lateral = new Vec3(-dir.z,0,dir.x);
                    double value = offset.length() - Math.abs(degrees)*.075 + dir.dot(look)*6
                            - Math.abs(height-10)*.9;
                    for (int side : new int[]{-1,0,1}) {
                        Vec3 sight = focus.add(lateral.scale(13*side)).subtract(camera);
                        value += clear(level,p,camera,sight).length()/sight.length()*(side==0?19:10);
                    }
                    if (value > score) { score = value; best = offset; }
                }
            }
        }
        return new Shot(place.key(),p.position(),best,focus);
    }

    public static Vec3 clear(ClientLevel level, LocalPlayer p, Vec3 from, Vec3 delta) {
        var hit = level.clip(new ClipContext(from,from.add(delta),ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,p));
        if (hit.getType() == HitResult.Type.MISS) return delta;
        return delta.normalize().scale(Math.max(0,hit.getLocation().distanceTo(from)-.45));
    }
}
