package com.nadhirfarhansuseno.kajitsuokirumono.shared.models;

public class RewardEvent {

    public enum Kind { FRUIT, LIFE_GAINED, LIFE_FULL }

    private final double x;
    private final double y;
    private final int score;
    private final int coins;
    private final int combo;
    private final Kind kind;

    public RewardEvent(double x, double y, int score, int coins, int combo) {
        this(x, y, score, coins, combo, Kind.FRUIT);
    }

    private RewardEvent(double x, double y, int score, int coins, int combo, Kind kind) {
        this.x = x;
        this.y = y;
        this.score = score;
        this.coins = coins;
        this.combo = combo;
        this.kind = kind;
    }

    /** Event saat hati ditebas. gained=false berarti nyawa sudah penuh. */
    public static RewardEvent life(double x, double y, boolean gained) {
        return new RewardEvent(x, y, 0, 0, 0,
                gained ? Kind.LIFE_GAINED : Kind.LIFE_FULL);
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public int getScore() { return score; }
    public int getCoins() { return coins; }
    public int getCombo() { return combo; }
    public Kind getKind() { return kind; }
}
