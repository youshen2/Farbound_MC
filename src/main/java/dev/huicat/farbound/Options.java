package dev.huicat.farbound;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

record Options(boolean enabled, boolean camera, boolean villages, boolean terrain, boolean hideHotbar, int cooldownSeconds) {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("farbound.properties");
    static final Options DEFAULTS = new Options(true, true, true, true, true, 45);
    static Options current = read();

    private static Options read() {
        var p = new Properties();
        try {
            if (Files.notExists(FILE)) {
                DEFAULTS.write();
                return DEFAULTS;
            }
            try (var in = Files.newBufferedReader(FILE)) { p.load(in); }
        } catch (IOException | IllegalArgumentException ex) {
            System.getLogger("Farbound").log(System.Logger.Level.WARNING, "Cannot read " + FILE, ex);
            return DEFAULTS;
        }
        int seconds;
        try { seconds = Integer.parseInt(p.getProperty("cooldownSeconds")); }
        catch (NumberFormatException ignored) { seconds = DEFAULTS.cooldownSeconds; }
        return new Options(on(p,"enabled"), on(p,"camera"), on(p,"villages"), on(p,"terrain"),
                on(p,"hideHotbar"), Math.clamp(seconds, 0, 3600));
    }

    private static boolean on(Properties p, String key) {
        return Boolean.parseBoolean(p.getProperty(key,"true"));
    }

    private void write() throws IOException {
        Files.writeString(FILE, """
                enabled=%s
                camera=%s
                villages=%s
                terrain=%s
                hideHotbar=%s
                cooldownSeconds=%d
                """.formatted(enabled, camera, villages, terrain, hideHotbar, cooldownSeconds));
    }

    void apply() throws IOException {
        write();
        current = this;
        Director.yieldCamera();
    }
}
