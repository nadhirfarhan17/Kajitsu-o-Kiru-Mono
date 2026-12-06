package com.nadhirfarhansuseno.kajitsuokirumono.backend.repository;

import com.nadhirfarhansuseno.kajitsuokirumono.backend.model.PlayerProfile;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.enums.PotionType;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

public class PropertiesProfileRepository implements ProfileRepository {

    private final Path file;

    public PropertiesProfileRepository(Path file) {
        this.file = file;
    }

    @Override
    public synchronized PlayerProfile load() {
        PlayerProfile profile = new PlayerProfile();

        if (!Files.isRegularFile(file)) {
            return profile;
        }

        Properties properties = new Properties();

        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Save file tidak terbaca, memakai data baru: " + e.getMessage());
            return profile;
        }

        profile.setTotalCoins(readInt(properties, "totalCoins", 0));
        profile.setDurability(readInt(properties, "durability", profile.getDurability()));
        profile.setSpeed(readInt(properties, "speed", profile.getSpeed()));
        profile.setHighScore(readInt(properties, "highScore", 0));
        profile.setGamesPlayed(readInt(properties, "gamesPlayed", 0));
        profile.setSfxVolume(readInt(properties, "sfxVolume", profile.getSfxVolume()));
        profile.setMusicVolume(readInt(properties, "musicVolume", profile.getMusicVolume()));

        for (PotionType type : PotionType.values()) {
            profile.setPotionCount(type, readInt(properties, "potion." + type.name(), 0));
        }

        return profile;
    }

    @Override
    public synchronized boolean save(PlayerProfile profile) {
        Properties properties = new Properties();

        properties.setProperty("totalCoins", String.valueOf(profile.getTotalCoins()));
        properties.setProperty("durability", String.valueOf(profile.getDurability()));
        properties.setProperty("speed", String.valueOf(profile.getSpeed()));
        properties.setProperty("highScore", String.valueOf(profile.getHighScore()));
        properties.setProperty("gamesPlayed", String.valueOf(profile.getGamesPlayed()));
        properties.setProperty("sfxVolume", String.valueOf(profile.getSfxVolume()));
        properties.setProperty("musicVolume", String.valueOf(profile.getMusicVolume()));

        for (PotionType type : PotionType.values()) {
            properties.setProperty(
                    "potion." + type.name(),
                    String.valueOf(profile.getPotionCount(type))
            );
        }

        try {
            Path parent = file.toAbsolutePath().getParent();
            Files.createDirectories(parent);

            Path temp = parent.resolve(file.getFileName() + ".tmp");

            try (OutputStream output = Files.newOutputStream(temp)) {
                properties.store(output, "Kajitsu o Kiru Mono Save Data");
            }

            moveReplacing(temp, file);
            return true;

        } catch (IOException e) {
            System.err.println("Gagal menyimpan data game: " + e.getMessage());
            return false;
        }
    }

    private static void moveReplacing(Path from, Path to) throws IOException {
        try {
            Files.move(from, to,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(from, to, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static int readInt(Properties properties, String key, int fallback) {
        String value = properties.getProperty(key);

        if (value == null) {
            return fallback;
        }

        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
