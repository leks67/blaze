package dev.blaze.core;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import javax.sound.sampled.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

/** Plays local WAV files. All public methods are called from the game thread. */
public final class Music {
    public static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("blaze-music");
    public static List<Path> tracks = List.of();
    public static int index, volume = 70;
    public static boolean playing, repeat, shuffle, failed;
    private static Clip clip;
    private static int request;

    public static void scan() {
        Path current = index < tracks.size() ? tracks.get(index) : null;
        try {
            Files.createDirectories(DIR);
            try (var files = Files.list(DIR)) {
                tracks = files.filter(f -> f.toString().toLowerCase().endsWith(".wav")).sorted().toList();
            }
        } catch (IOException e) { tracks = List.of(); }
        index = Math.max(0, tracks.indexOf(current));
    }

    public static void play(int i) {
        if (tracks.isEmpty()) return;
        stop();
        index = Math.floorMod(i, tracks.size());
        playing = true;
        failed = false;
        int mine = request;
        Path file = tracks.get(index);
        CompletableFuture.supplyAsync(() -> {
            try (var in = AudioSystem.getAudioInputStream(file.toFile())) {
                Clip c = AudioSystem.getClip();
                c.open(in);
                return c;
            } catch (Exception e) { return null; }
        }).thenAccept(c -> MinecraftClient.getInstance().execute(() -> {
            if (mine != request) { if (c != null) c.close(); return; }
            clip = c;
            if (c == null) { playing = false; failed = true; return; }
            setVolume(volume);
            if (playing) c.start();
        }));
    }

    private static void stop() {
        request++;
        if (clip != null) clip.close();
        clip = null;
    }

    public static void toggle() {
        if (clip == null) { play(index); return; }
        playing = !playing;
        if (playing) clip.start(); else clip.stop();
    }

    public static void next() { play(shuffle && tracks.size() > 1 ? index + 1 + ThreadLocalRandom.current().nextInt(tracks.size() - 1) : index + 1); }

    public static void setVolume(int v) {
        volume = Math.clamp(v, 0, 100);
        if (clip != null && clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            var gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float db = (float) (20 * Math.log10(Math.max(volume, 1) / 100.0));
            gain.setValue(Math.clamp(db, gain.getMinimum(), gain.getMaximum()));
        }
    }

    public static float progress() { return clip == null || clip.getFrameLength() <= 0 ? 0 : (float) clip.getFramePosition() / clip.getFrameLength(); }
    public static void seek(float part) { if (clip != null) clip.setFramePosition((int) (Math.clamp(part, 0f, 1f) * (clip.getFrameLength() - 1))); }

    public static void tick() {
        if (playing && clip != null && clip.getFramePosition() >= clip.getFrameLength()) {
            if (repeat) play(index); else next();
        }
    }
}
