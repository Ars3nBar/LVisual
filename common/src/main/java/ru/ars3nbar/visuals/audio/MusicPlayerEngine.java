package ru.ars3nbar.visuals.audio;

import net.minecraft.client.Minecraft;
import javax.sound.sampled.*;
import java.io.*;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MusicPlayerEngine {
    public static final Path MUSIC_DIR = Minecraft.getInstance().gameDirectory.toPath().resolve("lvisual").resolve("music");
    public static final List<File> TRACKS = new ArrayList<>();
    public static int currentIndex = 0;
    public static boolean isPlaying = false;
    public static String currentTitle = "Нет треков (кинь .wav/.ogg в lvisual/music)";
    public static String currentSubtitle = "✦ LVISUAL // NEURAL AUDIO READY ✦";
    public static String lastTrackUrl = "";

    private static Clip activeClip;
    private static long trackStartTimeMs = 0;
    private static final TreeMap<Long, String> lyricsMap = new TreeMap<>();

    public static void init() {
        try {
            Files.createDirectories(MUSIC_DIR);
            refreshTracks();
        } catch (IOException ignored) {}
    }

    public static void refreshTracks() {
        TRACKS.clear();
        File[] files = MUSIC_DIR.toFile().listFiles((dir, name) -> {
            String low = name.toLowerCase();
            return low.endsWith(".wav") || low.endsWith(".au") || low.endsWith(".aiff");
        });
        if (files != null) {
            Arrays.sort(files);
            TRACKS.addAll(Arrays.asList(files));
        }
        if (!TRACKS.isEmpty() && currentIndex >= TRACKS.size()) {
            currentIndex = 0;
        }
    }

    public static void downloadFromUrl(String urlStr) {
        if (urlStr == null || urlStr.isBlank()) return;
        lastTrackUrl = urlStr.trim();
        new Thread(() -> {
            try {
                currentTitle = "Загрузка трека по ссылке...";
                URL url = URI.create(lastTrackUrl).toURL();
                String fileName = Paths.get(url.getPath()).getFileName().toString();
                if (fileName.isBlank()) fileName = "stream_" + System.currentTimeMillis() + ".wav";
                Path target = MUSIC_DIR.resolve(fileName);
                try (InputStream in = url.openStream()) {
                    Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                }
                refreshTracks();
                for (int i = 0; i < TRACKS.size(); i++) {
                    if (TRACKS.get(i).toPath().equals(target)) {
                        playTrack(i);
                        break;
                    }
                }
            } catch (Exception e) {
                currentTitle = "Ошибка загрузки URL: " + e.getMessage();
            }
        }, "LVisual-Downloader").start();
    }

    public static void playTrack(int index) {
        refreshTracks();
        if (TRACKS.isEmpty()) {
            currentTitle = "Папка lvisual/music пуста";
            return;
        }
        stop();
        currentIndex = Math.floorMod(index, TRACKS.size());
        File file = TRACKS.get(currentIndex);
        currentTitle = file.getName().replaceFirst("[.][^.]+$", "");
        loadLrcSubtitles(file);

        try {
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(file);
            activeClip = AudioSystem.getClip();
            activeClip.open(audioIn);
            activeClip.start();
            isPlaying = true;
            trackStartTimeMs = System.currentTimeMillis();
        } catch (Exception e) {
            currentTitle = "Формат не поддерживается (нужен WAV): " + file.getName();
            isPlaying = false;
        }
    }

    public static void togglePlayPause() {
        if (activeClip == null) {
            playTrack(currentIndex);
            return;
        }
        if (isPlaying) {
            activeClip.stop();
            isPlaying = false;
        } else {
            activeClip.start();
            isPlaying = true;
        }
    }

    public static void nextTrack() { playTrack(currentIndex + 1); }
    public static void prevTrack() { playTrack(currentIndex - 1); }

    public static void stop() {
        if (activeClip != null) {
            activeClip.stop();
            activeClip.close();
            activeClip = null;
        }
        isPlaying = false;
    }

    private static void loadLrcSubtitles(File audioFile) {
        lyricsMap.clear();
        String baseName = audioFile.getName().replaceFirst("[.][^.]+$", "");
        File lrcFile = new File(audioFile.getParentFile(), baseName + ".lrc");
        if (!lrcFile.exists()) {
            currentSubtitle = "♪ " + baseName + " ♪";
            return;
        }
        Pattern pat = Pattern.compile("\\[(\\d+):(\\d+(?:\\.\\d+)?)\\](.*)");
        try (BufferedReader br = new BufferedReader(new FileReader(lrcFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                Matcher m = pat.matcher(line);
                if (m.find()) {
                    long min = Long.parseLong(m.group(1));
                    double sec = Double.parseDouble(m.group(2));
                    long ms = (long) (min * 60000 + sec * 1000);
                    lyricsMap.put(ms, m.group(3).trim());
                }
            }
        } catch (IOException ignored) {}
    }

    public static String getLiveSubtitle() {
        if (!isPlaying) return currentSubtitle;
        if (lyricsMap.isEmpty()) return "♪ " + currentTitle + " ♪";
        long elapsed = System.currentTimeMillis() - trackStartTimeMs;
        Map.Entry<Long, String> entry = lyricsMap.floorEntry(elapsed);
        return entry != null && !entry.getValue().isEmpty() ? entry.getValue() : "♪ " + currentTitle + " ♪";
    }
}
