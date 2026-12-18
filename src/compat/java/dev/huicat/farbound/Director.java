package dev.huicat.farbound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import java.util.*;

public final class Director {
    private static ClientLevel world;
    private static final Set<String> biomes = new HashSet<>();
    private static final List<Vec3> villages = new ArrayList<>();
    private static String current = "";
    private static Vec3 last;
    private static int ticks, since, lastDiscovery;
    private static boolean lastWasVillage;
    private static Shot shot;
    private static int start;
    private static final int LENGTH = 123;

    public static void tick(Minecraft mc) {
        if (mc.level != world) {
            world = mc.level;
            shot = null;
            last = null;
            current = "";
            ticks = since = lastDiscovery = 0;
            biomes.clear();
            villages.clear();
        }
        if (!Options.current.enabled()) return;
        var player = mc.player;
        if (player == null || world == null || mc.getCameraEntity() != player || mc.screen != null
                || !player.isAlive() || player.isSleeping() || player.isSpectator() || player.isUnderWater()
                || player.hurtTime > 0 || mc.options.keyShift.isDown() || mc.options.keyAttack.isDown()
                || mc.options.keyUse.isDown() || mc.options.hideGui || !mc.options.getCameraType().isFirstPerson()) {
            shot = null;
            return;
        }
        if (mc.isPaused()) return;
        ticks++;
        if (shot != null) {
            if (ticks-start >= LENGTH || player.position().distanceToSqr(shot.origin()) > 48*48) shot = null;
            return;
        }
        if (ticks % 10 != 0) return;
        Vec3 here = player.position();
        var pos = player.blockPosition();
        String biome = Discovery.biome(world,pos);
        if (last == null) {
            last = here;
            current = biome;
            // 不在加载存档时弹出出生地标题。
            biomes.add(biome);
            return;
        }
        if (!current.equals(biome)) {
            current = biome;
            since = ticks;
        }
        if (here.distanceToSqr(last) < .36) return;
        last = here;
        Discovery place = null;
        int elapsed = ticks - lastDiscovery;
        boolean ready = lastDiscovery == 0 || elapsed >= Options.current.cooldownSeconds() * 20;
        if (Options.current.villages() && (ready || !lastWasVillage && elapsed >= LENGTH + 80)) {
            var village = Discovery.village(world,pos);
            if (village != null && villages.stream().noneMatch(v -> v.distanceToSqr(village.landmark()) < 96*96))
                place = village;
        }
        if (place == null && Options.current.terrain() && ready && ticks-since >= 20
                && !biome.isEmpty() && !biomes.contains(biome)) place = new Discovery(biome,null);
        if (place == null) return;
        shot = Shot.frame(player, world, place, Options.current.camera());
        TitleTexture.prepare(shot.key());
        start = ticks;
        lastWasVillage = place.landmark() != null;
        if (lastWasVillage) villages.add(place.landmark());
        biomes.add(biome);
        lastDiscovery = ticks;
    }

    public static float time() {
        return ticks - start + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
    }
    public static Shot active() { return shot; }
    public static boolean movingCamera() { return shot != null && shot.offset() != null; }
    public static boolean hideHotbar() { return shot != null && Options.current.hideHotbar(); }
    public static void yieldCamera() { shot = null; }

    public static double smooth(double t) {
        t = Math.clamp(t,0,1);
        return t*t*t*(t*(t*6-15)+10);
    }
    public static double pull(float t) { return smooth(t/36.) * smooth((LENGTH-t)/31.); }
    public static double opacity(float t) { return smooth((t-22)/12.) * smooth((99-t)/18.); }
}
