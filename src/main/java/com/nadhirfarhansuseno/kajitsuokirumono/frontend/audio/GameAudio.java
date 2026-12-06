package com.nadhirfarhansuseno.kajitsuokirumono.frontend.audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.util.EnumMap;
import java.util.Map;

public final class GameAudio {

    public enum Sfx {
        SLICE, ARMOR_HIT, COIN, BOMB, LIFE_LOST, HEART, POTION, GAME_OVER, CLICK
    }

    private static final AudioFormat FORMAT =
            new AudioFormat(SoundSynth.SAMPLE_RATE, 16, 1, true, false);

    private static final Map<Sfx, Clip> CLIPS = new EnumMap<>(Sfx.class);

    private static Clip music;
    private static boolean initialized;
    private static boolean available;

    private static int sfxVolume = 70;
    private static int musicVolume = 35;

    private GameAudio() {
    }

    public static synchronized void init() {
        if (initialized) {
            return;
        }

        initialized = true;

        try {
            CLIPS.put(Sfx.SLICE, open(SoundSynth.slice()));
            CLIPS.put(Sfx.ARMOR_HIT, open(SoundSynth.armorHit()));
            CLIPS.put(Sfx.COIN, open(SoundSynth.coin()));
            CLIPS.put(Sfx.BOMB, open(SoundSynth.bomb()));
            CLIPS.put(Sfx.LIFE_LOST, open(SoundSynth.lifeLost()));
            CLIPS.put(Sfx.HEART, open(SoundSynth.heart()));
            CLIPS.put(Sfx.POTION, open(SoundSynth.potion()));
            CLIPS.put(Sfx.GAME_OVER, open(SoundSynth.gameOver()));
            CLIPS.put(Sfx.CLICK, open(SoundSynth.click()));

            music = open(SoundSynth.music());
            available = true;

        } catch (Throwable t) {

            available = false;
            CLIPS.clear();
            music = null;
        }
    }

    private static Clip open(byte[] data) throws Exception {
        Clip clip = AudioSystem.getClip();
        clip.open(FORMAT, data, 0, data.length);
        return clip;
    }

    public static synchronized void play(Sfx sfx) {
        if (!available || sfxVolume <= 0) {
            return;
        }

        Clip clip = CLIPS.get(sfx);

        if (clip == null) {
            return;
        }

        try {
            clip.stop();
            clip.setFramePosition(0);
            applyGain(clip, sfxVolume);
            clip.start();
        } catch (RuntimeException e) {

        }
    }

    public static synchronized void startMusic() {
        if (!available || music == null || musicVolume <= 0 || music.isRunning()) {
            return;
        }

        try {
            applyGain(music, musicVolume);
            music.loop(Clip.LOOP_CONTINUOUSLY);
        } catch (RuntimeException e) {

        }
    }

    public static synchronized void stopMusic() {
        if (music != null && music.isRunning()) {
            music.stop();
        }
    }

    public static synchronized void setSfxVolume(int percent) {
        sfxVolume = clamp(percent);
    }

    public static synchronized void setMusicVolume(int percent) {
        musicVolume = clamp(percent);

        if (!available || music == null) {
            return;
        }

        if (musicVolume <= 0) {
            stopMusic();
        } else {
            applyGain(music, musicVolume);
            startMusic();
        }
    }

    public static synchronized int getSfxVolume() {
        return sfxVolume;
    }

    public static synchronized int getMusicVolume() {
        return musicVolume;
    }

    public static synchronized void shutdown() {
        stopMusic();

        for (Clip clip : CLIPS.values()) {
            clip.close();
        }

        if (music != null) {
            music.close();
        }

        CLIPS.clear();
        music = null;
        available = false;
    }

    private static void applyGain(Clip clip, int percent) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }

        FloatControl control = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        double linear = Math.max(0.0001, percent / 100.0);
        float decibels = (float) (20.0 * Math.log10(linear));

        control.setValue(Math.max(control.getMinimum(), Math.min(control.getMaximum(), decibels)));
    }

    private static int clamp(int percent) {
        return Math.max(0, Math.min(100, percent));
    }
}
