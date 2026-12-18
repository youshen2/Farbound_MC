package dev.huicat.farbound.mixin;

import dev.huicat.farbound.Director;
import dev.huicat.farbound.Shot;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Camera.class, priority = 900)
abstract class CameraMixin {
    @Shadow private Vec3 position;
    @Shadow private float yRot;
    @Shadow private float xRot;
    @Shadow private boolean detached;
    @Shadow protected abstract void setPosition(Vec3 position);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "setup", at = @At("TAIL"))
    private void farbound$compose(CallbackInfo ci) {
        if (!Director.movingCamera()) return;
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gameRenderer.getMainCamera() != (Object)this) return;
        var eye = mc.player.getEyePosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        // 自由视角、过场或其它相机已经接管时立即让出。
        if (detached || eye.distanceToSqr(position) > 1 || mc.getCameraEntity() != mc.player) {
            Director.yieldCamera();
            return;
        }
        Shot shot = Director.active();
        float time = Director.time();
        double pull = Director.pull(time);
        Vec3 desired = shot.offset().scale(pull * (.94 + .001 * time));
        // 拉远时滤掉步行上台阶和短跳的高度变化，陡坡仍随玩家升降。
        double rise = position.y - shot.origin().y - mc.player.getEyeHeight();
        desired = desired.add(0,-Math.clamp(rise,-2.5,2.5)*pull,0);
        Vec3 distance = Shot.clear(mc.level,mc.player,position,desired);
        Vec3 camera = position.add(distance);
        Vec3 aim = shot.focus().subtract(camera);
        float yaw = (float)Math.toDegrees(Math.atan2(-aim.x,aim.z));
        float pitch = (float)Math.toDegrees(Math.atan2(-aim.y,aim.horizontalDistance()));
        // 保持玩家在画面的下三分之一。
        pitch = Math.max(pitch, (float)Math.toDegrees(Math.atan2(distance.y,distance.horizontalDistance()))-18);
        setPosition(camera);
        setRotation(yRot + Mth.wrapDegrees(yaw-yRot)*(float)pull, xRot+(pitch-xRot)*(float)pull);
        detached = distance.lengthSqr() > 1.2;
    }
}
