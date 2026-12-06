package com.nadhirfarhansuseno.kajitsuokirumono.frontend.audio;

import java.util.Random;

final class SoundSynth {

    static final float SAMPLE_RATE = 22050f;

    @FunctionalInterface
    private interface Wave {
        double at(double t);
    }

    private SoundSynth() {
    }

    static byte[] slice() {
        Random noise = new Random(7);
        double[] lowpass = {0};

        return render(0.16, t -> {
            double cutoff = 0.55 - 0.45 * (t / 0.16);
            lowpass[0] += cutoff * ((noise.nextDouble() * 2 - 1) - lowpass[0]);
            double env = Math.pow(1 - t / 0.16, 2);
            return lowpass[0] * env * 1.4;
        });
    }

    static byte[] armorHit() {
        return render(0.2, t -> {
            double env = Math.exp(-t * 24);
            return env * (Math.sin(2 * Math.PI * 1400 * t)
                    + 0.6 * Math.sin(2 * Math.PI * 2100 * t)
                    + 0.4 * Math.sin(2 * Math.PI * 3300 * t)) * 0.4;
        });
    }

    static byte[] coin() {
        return render(0.26, t -> {
            double freq = t < 0.07 ? 988 : 1319;
            double local = t < 0.07 ? t : t - 0.07;
            double env = Math.exp(-local * 14);
            return Math.sin(2 * Math.PI * freq * t) * env * 0.5;
        });
    }

    static byte[] bomb() {
        Random noise = new Random(11);
        double[] lowpass = {0};

        return render(0.65, t -> {
            lowpass[0] += 0.12 * ((noise.nextDouble() * 2 - 1) - lowpass[0]);
            double env = Math.exp(-t * 5);
            double boom = Math.sin(2 * Math.PI * (90 - 55 * t) * t);
            return (lowpass[0] * 2.2 + boom * 0.9) * env * 0.7;
        });
    }

    static byte[] lifeLost() {
        return render(0.4, t -> {
            double freq = 440 - 260 * t;
            double env = Math.exp(-t * 6);
            return Math.signum(Math.sin(2 * Math.PI * freq * t)) * env * 0.22
                    + Math.sin(2 * Math.PI * freq * t) * env * 0.25;
        });
    }

    static byte[] heart() {
        return arpeggio(new double[]{523.25, 659.25, 783.99, 1046.5}, 0.09, 0.35);
    }

    static byte[] potion() {
        return render(0.34, t -> {
            double freq = 500 + 800 * (t / 0.34);
            double vibrato = Math.sin(2 * Math.PI * 18 * t) * 18;
            double env = Math.sin(Math.PI * Math.min(1, t / 0.34));
            return Math.sin(2 * Math.PI * (freq + vibrato) * t) * env * 0.35;
        });
    }

    static byte[] gameOver() {
        double[] notes = {392.0, 329.63, 261.63, 196.0};
        return render(1.0, t -> {
            int index = Math.min(notes.length - 1, (int) (t / 0.22));
            double local = t - index * 0.22;
            double env = Math.exp(-local * 4) * Math.min(1, t / 0.01);
            double tri = 2 / Math.PI * Math.asin(Math.sin(2 * Math.PI * notes[index] * t));
            return tri * env * 0.5;
        });
    }

    static byte[] click() {
        return render(0.07, t -> Math.sin(2 * Math.PI * 920 * t) * Math.exp(-t * 55) * 0.5);
    }

    private static byte[] arpeggio(double[] notes, double noteLength, double total) {
        return render(total, t -> {
            int index = Math.min(notes.length - 1, (int) (t / noteLength));
            double local = t - index * noteLength;
            double env = Math.exp(-local * 9);
            return Math.sin(2 * Math.PI * notes[index] * t) * env * 0.45;
        });
    }

    static byte[] music() {
        double[] melody = {
                523.25, 587.33, 659.25, 783.99, 659.25, 587.33, 523.25, 392.00,
                440.00, 523.25, 587.33, 659.25, 587.33, 523.25, 440.00, 392.00,
                523.25, 659.25, 783.99, 880.00, 783.99, 659.25, 587.33, 523.25,
                587.33, 659.25, 587.33, 523.25, 440.00, 392.00, 440.00, 523.25
        };
        double[] bass = {130.81, 110.00, 130.81, 98.00};

        double step = 0.30;
        double total = melody.length * step;

        return render(total, t -> {
            int index = Math.min(melody.length - 1, (int) (t / step));
            double local = t - index * step;

            double lead = Math.sin(2 * Math.PI * melody[index] * t)
                    + 0.3 * Math.sin(4 * Math.PI * melody[index] * t);
            double leadEnv = Math.min(1, local / 0.02) * Math.exp(-local * 3.2);

            int bassIndex = Math.min(bass.length - 1, (int) (t / (total / bass.length)));
            double bassWave = Math.sin(2 * Math.PI * bass[bassIndex] * t);

            double fadeEdge = Math.min(1, Math.min(t, total - t) / 0.03);

            return (lead * leadEnv * 0.2 + bassWave * 0.12) * fadeEdge;
        });
    }

    private static byte[] render(double seconds, Wave wave) {
        int samples = (int) (seconds * SAMPLE_RATE);
        byte[] data = new byte[samples * 2];

        for (int i = 0; i < samples; i++) {
            double value = wave.at(i / (double) SAMPLE_RATE);
            int sample = (int) Math.max(-32767, Math.min(32767, value * 32767));

            data[i * 2] = (byte) (sample & 0xFF);
            data[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
        }

        return data;
    }
}
