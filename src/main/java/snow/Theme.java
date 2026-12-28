package snow;

import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;

public class Theme {
    public static final String[] NAMES = {"Зима", "Сакура", "Сияние", "Закат"};
    private static final int[] BG = {0x0B1B33, 0x2E1530, 0x062B2B, 0x2B1208};
    private static final int[] ACCENT = {0x9FE8FF, 0xFF8FBC, 0x5CF2B0, 0xFFB347};
    public static int current = 0;

    public static int bg(int alpha) { return (alpha << 24) | BG[current]; }
    public static int accent() { return 0xFF000000 | ACCENT[current]; }

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("snowvisual.txt"); }

    public static void save() {
        String s = current + " " + SnowVisual.image + " " + SnowVisual.sound + " " + SnowVisual.effects
                + " " + SnowVisual.hud + " " + SnowVisual.targetHud;
        try { Files.writeString(file(), s); } catch (Exception ignored) {}
    }

    public static void load() {
        try {
            String[] s = Files.readString(file()).trim().split(" ");
            current = Math.floorMod(Integer.parseInt(s[0]), NAMES.length);
            SnowVisual.image = Boolean.parseBoolean(s[1]);
            SnowVisual.sound = Boolean.parseBoolean(s[2]);
            SnowVisual.effects = Boolean.parseBoolean(s[3]);
            SnowVisual.hud = Boolean.parseBoolean(s[4]);
            SnowVisual.targetHud = Boolean.parseBoolean(s[5]);
        } catch (Exception ignored) {}
    }
}
