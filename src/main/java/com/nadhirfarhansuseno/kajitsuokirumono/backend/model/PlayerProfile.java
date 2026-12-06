package com.nadhirfarhansuseno.kajitsuokirumono.backend.model;

import com.nadhirfarhansuseno.kajitsuokirumono.shared.enums.PotionType;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.PlayerStats;

import java.util.EnumMap;
import java.util.Map;

public class PlayerProfile {

    private int totalCoins;
    private int durability = PlayerStats.INITIAL_LEVEL;
    private int speed = PlayerStats.INITIAL_LEVEL;
    private int highScore;
    private int gamesPlayed;
    private int sfxVolume = 70;
    private int musicVolume = 35;

    private final Map<PotionType, Integer> potions = new EnumMap<>(PotionType.class);

    public PlayerProfile() {
        for (PotionType type : PotionType.values()) {
            potions.put(type, 0);
        }
    }

    public int getTotalCoins() {
        return totalCoins;
    }

    public void setTotalCoins(int totalCoins) {
        this.totalCoins = Math.max(0, totalCoins);
    }

    public int getDurability() {
        return durability;
    }

    public void setDurability(int durability) {
        this.durability = clampLevel(durability);
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        this.speed = clampLevel(speed);
    }

    public int getHighScore() {
        return highScore;
    }

    public void setHighScore(int highScore) {
        this.highScore = Math.max(0, highScore);
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public void setGamesPlayed(int gamesPlayed) {
        this.gamesPlayed = Math.max(0, gamesPlayed);
    }

    public int getSfxVolume() {
        return sfxVolume;
    }

    public void setSfxVolume(int sfxVolume) {
        this.sfxVolume = clampPercent(sfxVolume);
    }

    public int getMusicVolume() {
        return musicVolume;
    }

    public void setMusicVolume(int musicVolume) {
        this.musicVolume = clampPercent(musicVolume);
    }

    public int getPotionCount(PotionType type) {
        return potions.getOrDefault(type, 0);
    }

    public void setPotionCount(PotionType type, int amount) {
        if (type != null) {
            potions.put(type, Math.max(0, amount));
        }
    }

    private static int clampPercent(int value) {
        return Math.max(0, Math.min(100, value));
    }

    private static int clampLevel(int level) {
        return Math.max(PlayerStats.MIN_LEVEL, Math.min(PlayerStats.MAX_LEVEL, level));
    }
}
