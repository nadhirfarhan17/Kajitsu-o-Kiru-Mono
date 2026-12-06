package com.nadhirfarhansuseno.kajitsuokirumono.backend;

import com.nadhirfarhansuseno.kajitsuokirumono.backend.repository.CsvGameHistoryRepository;
import com.nadhirfarhansuseno.kajitsuokirumono.backend.repository.GameHistoryRepository;
import com.nadhirfarhansuseno.kajitsuokirumono.backend.repository.ProfileRepository;
import com.nadhirfarhansuseno.kajitsuokirumono.backend.repository.PropertiesProfileRepository;
import com.nadhirfarhansuseno.kajitsuokirumono.backend.service.ProfileService;
import com.nadhirfarhansuseno.kajitsuokirumono.backend.service.ScoreService;
import com.nadhirfarhansuseno.kajitsuokirumono.backend.service.SettingsService;
import com.nadhirfarhansuseno.kajitsuokirumono.backend.service.ShopService;
import com.nadhirfarhansuseno.kajitsuokirumono.core.managers.CoinManager;
import com.nadhirfarhansuseno.kajitsuokirumono.core.managers.InventoryManager;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameResult;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.PlayerStats;

import java.nio.file.Path;

public class GameBackend {

    public static final String DATA_DIR_PROPERTY = "kajitsu.dataDir";

    private final CoinManager coinManager = new CoinManager();
    private final PlayerStats playerStats = new PlayerStats();
    private final InventoryManager inventoryManager = new InventoryManager();

    private final ProfileService profileService;
    private final ShopService shopService;
    private final ScoreService scoreService;
    private final SettingsService settingsService;

    public GameBackend(
            ProfileRepository profileRepository,
            GameHistoryRepository historyRepository
    ) {
        this.profileService = new ProfileService(
                profileRepository, coinManager, playerStats, inventoryManager
        );

        this.shopService = new ShopService(
                coinManager, playerStats, inventoryManager, profileService
        );

        this.scoreService = new ScoreService(profileService, historyRepository);
        this.settingsService = new SettingsService(profileService);
    }

    public static GameBackend createDefault() {
        Path dataDir = Path.of(System.getProperty(DATA_DIR_PROPERTY, "data"));

        return new GameBackend(
                new PropertiesProfileRepository(dataDir.resolve("save.properties")),
                new CsvGameHistoryRepository(dataDir.resolve("history.csv"))
        );
    }

    public boolean finishGame(GameResult result) {
        return scoreService.submit(result);
    }

    public boolean save() {
        return profileService.save();
    }

    public ShopService shop() {
        return shopService;
    }

    public ScoreService scores() {
        return scoreService;
    }

    public SettingsService settings() {
        return settingsService;
    }

    public CoinManager getCoinManager() {
        return coinManager;
    }

    public PlayerStats getPlayerStats() {
        return playerStats;
    }

    public InventoryManager getInventoryManager() {
        return inventoryManager;
    }
}
