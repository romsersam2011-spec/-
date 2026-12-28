package dev.astrix;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public final class Config {
    public static final int[] COLORS = {0x8B5CF6, 0xEF4444, 0x3B82F6, 0x22C55E, 0xF59E0B, 0xEC4899};
    private static final Properties P = new Properties();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("astrix.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) { P.load(r); }
        catch (IOException e) { System.err.println("ASTRIX: config read failed: " + e); }
    }
    private static void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) { P.store(w, "ASTRIX VISUALS"); }
        catch (IOException e) { System.err.println("ASTRIX: config save failed: " + e); }
    }
    public static boolean on(String m) { return Boolean.parseBoolean(P.getProperty(m, "true")); }
    public static void toggle(String m) { P.setProperty(m, String.valueOf(!on(m))); save(); }
    private static int colorIndex() {
        try { return Math.floorMod(Integer.parseInt(P.getProperty("color", "0")), COLORS.length); }
        catch (NumberFormatException e) { return 0; }
    }
    public static int color() { return COLORS[colorIndex()]; }
    public static void nextColor() { P.setProperty("color", String.valueOf((colorIndex() + 1) % COLORS.length)); save(); }
}
