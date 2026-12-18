package dev.huicat.farbound;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import java.nio.file.*;

public final class Film {
    static boolean opened;
    static int ticks;
    static Recorder recording;
    static final String mode = System.getProperty("fab.film");
    record Route(double x, double y, double z, float yaw, int daylight) {}
    static final Route route = switch (mode) {
        case "village" -> new Route(73.5,87,44.5,-2,10600);
        case "cherry" -> new Route(159.5,110,151.5,-180,700);
        case "plains" -> new Route(-42.5,70,87.5,-144,1600);
        default -> throw new IllegalArgumentException(mode);
    };
    static final String WORLD = "FarboundWalk";
    static final Path OUT = Path.of("capture");
    static final long SEED = -842736080271701890L;
    public static void tick(Minecraft mc) throws Exception {
        if (!opened && mc.screen instanceof TitleScreen && mc.getOverlay()==null) {
            opened = true;
            Files.createDirectories(OUT);
            var flow = mc.createWorldOpenFlows();
            if (Files.isRegularFile(Path.of("saves",WORLD,"level.dat")))
                flow.openWorld(WORLD,mc::stop);
            else flow.createFreshLevel(WORLD,new LevelSettings(WORLD,GameType.SURVIVAL,false,
                    Difficulty.PEACEFUL,true,new GameRules(),WorldDataConfiguration.DEFAULT),
                    new WorldOptions(SEED,true,false), WorldPresets::createNormalWorldDimensions,mc.screen);
        }
        if (mc.level==null || mc.player==null) return;
        if (mc.screen instanceof PauseScreen) mc.setScreen(null);
        if (mc.screen!=null) return;
        mc.getToasts().clear();
        ++ticks;
        boolean village = mode.equals("village");
        boolean cherry = mode.equals("cherry");
        if(ticks==1) {
            mc.options.keyShift.setDown(true);
            var server=mc.getSingleplayerServer();
            server.execute(()->{
                var player=server.getPlayerList().getPlayers().getFirst();
                var level=server.overworld();
                level.setDayTime(route.daylight);
                level.setWeatherParameters(24000,0,false,false);
                player.teleportTo(level, route.x,route.y,route.z,route.yaw,4);
                var inventory=player.getInventory();
                inventory.setItem(0,new ItemStack(village ? Items.IRON_SWORD : cherry ? Items.COMPASS : Items.STONE_AXE));
                inventory.setItem(1,new ItemStack(Items.IRON_PICKAXE));
                inventory.setItem(2,new ItemStack(Items.BREAD,6));
                inventory.setItem(3,new ItemStack(Items.TORCH,21));
                inventory.setItem(4,new ItemStack(Items.OAK_PLANKS,18));
                inventory.setItem(8,new ItemStack(Items.WATER_BUCKET));
            });
        }
        // 先让游戏渲染周围的区块，录制期间只使用正常行走和转头。
        if (ticks < 205) mc.player.setYRot(route.yaw + Math.max(0, 160-ticks)*2.5f);
        if (ticks==200) mc.options.keyShift.setDown(false);
        int t=ticks-265;
        if (t==0) recording=new Recorder(mc,mode);
        if (t>=0) {
            double yaw = route.yaw + (cherry
                    ? -5*Director.smooth((t-130)/70.)-15*Director.smooth((t-195)/54.)
                    : 10*Director.smooth(t/45.)+(village ? 15 : 8)*Director.smooth((t-200)/53.));
            mc.player.setYRot((float)(yaw+1.6*Math.sin(t*.056)));
            mc.player.setXRot((float)(4+1.6*Math.sin(t*.074)-4*Director.smooth((t-25)/30.)));
            mc.options.keyUp.setDown(t>5 && t<252 && (t<120 || t>(village?151:214)));
            if(t%20==0)System.out.println("WALK "+t+" "+mc.player.position()+" "+Discovery.biome(mc.level,mc.player.blockPosition())+" "+Director.active());
        }
        if (t==270) {
            recording.close();
            recording=null;
            mc.stop();
        }
    }

    public static void frame(Minecraft mc) throws Exception {
        if (recording!=null) recording.frame(mc);
    }
}
