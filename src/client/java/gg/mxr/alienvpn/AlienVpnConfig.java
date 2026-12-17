package gg.mxr.alienvpn;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

public final class AlienVpnConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("alienvpn.properties");
    private static final Properties VALUES = new Properties();
    private static final int[] ACCENTS = {0xFF35C9FF, 0xFF9B7BFF, 0xFF62E6B5, 0xFFFFB86B};

    private AlienVpnConfig() {}

    public static synchronized void load() {
        if (!Files.exists(FILE)) return;
        try (InputStream input = Files.newInputStream(FILE)) {
            VALUES.load(input);
        } catch (IOException ignored) {
            // Keep safe defaults if the user's config cannot be read.
        }
    }

    public static synchronized void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                VALUES.store(output, "AlienVPN EasyGUI settings");
            }
        } catch (IOException ignored) {
            // The current session still uses the selected in-memory values.
        }
    }

    public static synchronized int accentIndex() {
        return Math.floorMod(parseInt("accent", 0), ACCENTS.length);
    }

    public static synchronized int accentColor() {
        return ACCENTS[accentIndex()];
    }

    public static synchronized void cycleAccent() {
        VALUES.setProperty("accent", Integer.toString((accentIndex() + 1) % ACCENTS.length));
        save();
    }

    public static synchronized boolean isLightMode() {
        return Boolean.parseBoolean(VALUES.getProperty("light_mode", "false"));
    }

    public static synchronized void toggleLightMode() {
        VALUES.setProperty("light_mode", Boolean.toString(!isLightMode()));
        save();
    }

    public static synchronized int cornerRadius() {
        return Math.max(4, Math.min(24, parseInt("corner_radius", 12)));
    }

    public static synchronized int buttonRadius() {
        return Math.max(8, Math.min(24, cornerRadius() + 4));
    }

    public static synchronized void cycleCornerRadius() {
        int next = cornerRadius() >= 20 ? 8 : cornerRadius() + 4;
        VALUES.setProperty("corner_radius", Integer.toString(next));
        save();
    }

    private static int parseInt(String key, int fallback) {
        try {
            return Integer.parseInt(VALUES.getProperty(key, Integer.toString(fallback)));
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
