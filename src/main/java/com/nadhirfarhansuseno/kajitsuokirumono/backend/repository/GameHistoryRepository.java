package com.nadhirfarhansuseno.kajitsuokirumono.backend.repository;

import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameResult;

import java.util.List;

public interface GameHistoryRepository {

    void append(GameResult result);

    List<GameResult> loadAll();
}
