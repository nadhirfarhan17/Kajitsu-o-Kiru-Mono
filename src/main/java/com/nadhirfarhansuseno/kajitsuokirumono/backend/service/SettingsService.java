package com.nadhirfarhansuseno.kajitsuokirumono.backend.service;

public class SettingsService {

    private final ProfileService profileService;

    public SettingsService(ProfileService profileService) {
        this.profileService = profileService;
    }

    public int getSfxVolume() {
        return profileService.getSfxVolume();
    }

    public int getMusicVolume() {
        return profileService.getMusicVolume();
    }

    public void setVolumes(int sfxPercent, int musicPercent) {
        profileService.setVolumes(sfxPercent, musicPercent);
        profileService.save();
    }
}
