package com.nadhirfarhansuseno.kajitsuokirumono.backend.repository;

import com.nadhirfarhansuseno.kajitsuokirumono.backend.model.PlayerProfile;

public interface ProfileRepository {

    PlayerProfile load();

    boolean save(PlayerProfile profile);
}
