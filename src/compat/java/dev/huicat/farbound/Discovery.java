package dev.huicat.farbound;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.level.block.entity.BedBlockEntity;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.phys.Vec3;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

record Discovery(String key, Vec3 landmark) {
    private static final Properties PLACES = new Properties();
    static {
        try (var reader = new BufferedReader(new InputStreamReader(
                Discovery.class.getResourceAsStream("/assets/farbound/places.txt"), StandardCharsets.UTF_8))) {
            PLACES.load(reader);
        } catch (IOException ex) { throw new UncheckedIOException(ex); }
    }

    static String biome(ClientLevel level, BlockPos pos) {
        return level.getBiome(pos).unwrapKey().map(k -> k.location())
                .filter(id -> !id.toString().equals("minecraft:the_void"))
                .map(id -> id.getNamespace().equals("minecraft") && PLACES.containsKey(id.getPath())
                        ? id.getPath() : id.toString()).orElse("");
    }

    static String title(String key) {
        if (PLACES.containsKey(key)) return PLACES.getProperty(key);
        String translation = "biome." + key.replace(':','.').replace('/','.');
        if (I18n.exists(translation)) {
            String name = I18n.get(translation).replaceAll("§.", "").strip();
            if (!name.isEmpty() && !name.equals(translation)) return name;
        }
        return readable(key);
    }

    static String readable(String key) {
        String path = key.substring(key.indexOf(':') + 1);
        StringJoiner words = new StringJoiner(" ");
        for (String part : path.split("[_./-]+")) {
            if (!part.isEmpty()) words.add(Character.toUpperCase(part.charAt(0)) + part.substring(1));
        }
        return words.length() == 0 ? path : words.toString();
    }

    // 客户端没有服务器的结构索引。只读已经收到的区块，用聚会点和住宅交叉识别。
    static Discovery village(ClientLevel level, BlockPos pos) {
        List<BlockPos> beds = new ArrayList<>();
        List<BlockPos> bells = new ArrayList<>();
        for (int x = (pos.getX()>>4)-4; x <= (pos.getX()>>4)+4; x++) {
            for (int z = (pos.getZ()>>4)-4; z <= (pos.getZ()>>4)+4; z++) {
                var chunk = level.getChunkSource().getChunkNow(x,z);
                if (chunk == null) continue;
                for (var block : chunk.getBlockEntities().values()) {
                    BlockPos p = block.getBlockPos();
                    if (block instanceof BedBlockEntity) beds.add(p);
                    if (block instanceof BellBlockEntity && Math.abs(pos.getY()-p.getY()) < 24
                            && p.distSqr(pos) < 52*52) bells.add(p);
                }
            }
        }
        BlockPos bell = bells.stream().filter(b -> beds.stream().filter(p -> p.distSqr(b) < 48*48)
                .limit(4).count() >= 4).min(Comparator.comparingDouble(pos::distSqr)).orElse(null);
        if (bell == null) return null;
        String type = switch (biome(level,bell)) {
            case "desert", "badlands" -> "desert";
            case "savanna", "savanna_plateau" -> "savanna";
            case "snowy_plains", "snowy_taiga", "snowy_slopes", "ice_spikes" -> "snowy";
            case "taiga", "old_growth_pine_taiga", "old_growth_spruce_taiga" -> "taiga";
            default -> "plains";
        };
        return new Discovery("village_"+type, Vec3.atCenterOf(bell).add(0,3,0));
    }
}
