package com.nadhirfarhansuseno.kajitsuokirumono.backend.service;

import com.nadhirfarhansuseno.kajitsuokirumono.backend.repository.GameHistoryRepository;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameResult;

import java.util.ArrayList;
import java.util.List;

public class ScoreService {

    private final ProfileService profileService;
    private final GameHistoryRepository historyRepository;

    public ScoreService(
            ProfileService profileService,
            GameHistoryRepository historyRepository
    ) {
        this.profileService = profileService;
        this.historyRepository = historyRepository;
    }

    public synchronized boolean submit(GameResult result) {
        boolean newRecord = profileService.registerGame(result.getScore());

        historyRepository.append(result);
        profileService.save();

        return newRecord;
    }

    public synchronized int getHighScore() {
        return profileService.getHighScore();
    }

    public synchronized int getGamesPlayed() {
        return profileService.getGamesPlayed();
    }

    public synchronized List<GameResult> getRecentGames(int limit) {
        List<GameResult> all = historyRepository.loadAll();
        List<GameResult> recent = new ArrayList<>();

        for (int i = all.size() - 1; i >= 0 && recent.size() < limit; i--) {
            recent.add(all.get(i));
        }

        return recent;
    }
}
