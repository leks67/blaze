package dev.blaze.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public final class Config {
    public static class Point { public String dim; public int x, y, z; }
    public static class Data {
        public List<Point> points = new ArrayList<>();
        public int wallpaper = 0;
        public boolean bobChanged = false;
        public int lang = 0;
        public boolean animations = true;
        public Set<String> enabled = new HashSet<>(List.of("panel"));
        public Map<String, Float> values = new HashMap<>();
        public Map<String, Integer> colors = new HashMap<>();
    }
    public static Data data = new Data();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("blaze.json");

    public static float get(String mod, String key) {
        Float v = data.values.get(mod + "." + key);
        if (v != null) return v;
        for (Mod m : Mod.ALL) if (m.id().equals(mod))
            for (var s : m.settings()) if (s.key().equals(key)) return s.def();
        return 0;
    }
    public static int color(String mod) { return data.colors.getOrDefault(mod, 0xFFFFFFFF); }
    public static boolean on(String mod) { return data.enabled.contains(mod); }
    public static void toggle(String mod) { if (!data.enabled.remove(mod)) data.enabled.add(mod); save(); }
    public static void reset(String mod) {
        data.values.keySet().removeIf(k -> k.startsWith(mod + "."));
        data.colors.remove(mod);
        save();
    }
    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Data d = GSON.fromJson(Files.readString(FILE), Data.class);
                if (d != null) data = d;
            }
        } catch (IOException | RuntimeException e) { System.err.println("[BLAZE] " + e); }
    }
    public static void save() {
        try { Files.writeString(FILE, GSON.toJson(data)); }
        catch (IOException e) { System.err.println("[BLAZE] " + e); }
    }
}
