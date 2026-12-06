package com.nadhirfarhansuseno.kajitsuokirumono.backend.service;

import com.nadhirfarhansuseno.kajitsuokirumono.backend.model.PlayerProfile;
import com.nadhirfarhansuseno.kajitsuokirumono.backend.repository.ProfileRepository;
import com.nadhirfarhansuseno.kajitsuokirumono.core.managers.CoinManager;
import com.nadhirfarhansuseno.kajitsuokirumono.core.managers.InventoryManager;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.enums.PotionType;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.PlayerStats;

public class ProfileService {

    private final ProfileRepository repository;

    private final CoinManager coinManager;
    private final PlayerStats playerStats;
    private final InventoryManager inventoryManager;

    private final PlayerProfile profile;

    public ProfileService(
            ProfileRepository repository,
            CoinManager coinManager,
            PlayerStats playerStats,
            InventoryManager inventoryManager
    ) {
        this.repository = repository;
        this.coinManager = coinManager;
        this.playerStats = playerStats;
        this.inventoryManager = inventoryManager;

        this.profile = repository.load();
        applyProfileToRuntime();
    }

    private void applyProfileToRuntime() {
        coinManager.restoreTotalCoins(profile.getTotalCoins());
        playerStats.restore(profile.getDurability(), profile.getSpeed());

        for (PotionType type : PotionType.values()) {
            inventoryManager.setPotionCount(type, profile.getPotionCount(type));
        }
    }

    public synchronized boolean save() {
        profile.setTotalCoins(coinManager.getTotalCoins());
        profile.setDurability(playerStats.getDurability());
        profile.setSpeed(playerStats.getSpeed());

        for (PotionType type : PotionType.values()) {
            profile.setPotionCount(type, inventoryManager.getPotionCount(type));
        }

        return repository.save(profile);
    }

    public synchronized int getHighScore() {
        return profile.getHighScore();
    }

    public synchronized int getGamesPlayed() {
        return profile.getGamesPlayed();
    }

    synchronized int getSfxVolume() {
        return profile.getSfxVolume();
    }

    synchronized int getMusicVolume() {
        return profile.getMusicVolume();
    }

    synchronized void setVolumes(int sfx, int music) {
        profile.setSfxVolume(sfx);
        profile.setMusicVolume(music);
    }

    synchronized boolean registerGame(int score) {
        profile.setGamesPlayed(profile.getGamesPlayed() + 1);

        if (score > profile.getHighScore()) {
            profile.setHighScore(score);
            return true;
        }

        return false;
    }
}
