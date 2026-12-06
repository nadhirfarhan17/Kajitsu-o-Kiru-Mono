package com.nadhirfarhansuseno.kajitsuokirumono.frontend.effects;

import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.CuteUI;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.RewardEvent;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Teks reward yang muncul setelah memotong buah.
 * Gaya: lencana kecil berbentuk pil dengan ikon (bintang, koin, hati),
 * animasi "pop" saat muncul, lalu melayang naik dan memudar.
 */
public class FloatingRewardRenderer {

    private static final double DURATION = 1.25;
    private static final double FLOAT_SPEED = 58.0;
    private static final double POP_TIME = 0.24;

    private static final String FONT_NAME = "Trebuchet MS";

    private final List<FloatingReward> rewards;

    public FloatingRewardRenderer() {
        this.rewards = new ArrayList<>();
    }

    public void addReward(RewardEvent event) {
        if (event == null) {
            return;
        }

        boolean lifeEvent = event.getKind() != RewardEvent.Kind.FRUIT;

        if (!lifeEvent && event.getScore() <= 0 && event.getCoins() <= 0) {
            return;
        }

        rewards.add(new FloatingReward(event));
    }

    public void update(double deltaTime) {
        if (!Double.isFinite(deltaTime) || deltaTime <= 0) {
            return;
        }

        Iterator<FloatingReward> iterator = rewards.iterator();

        while (iterator.hasNext()) {
            FloatingReward reward = iterator.next();

            reward.update(deltaTime);

            if (reward.isExpired()) {
                iterator.remove();
            }
        }
    }

    public void render(Graphics2D g2d) {
        if (g2d == null) {
            return;
        }

        Graphics2D graphics = (Graphics2D) g2d.create();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        try {
            for (FloatingReward reward : rewards) {
                Graphics2D r = (Graphics2D) graphics.create();

                // Tetap jelas di awal, baru memudar di 35% terakhir.
                double life = reward.getElapsedTime() / DURATION;
                float alpha = (float) Math.max(0, Math.min(1, (1.0 - life) / 0.35));

                r.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                drawReward(r, reward);
                r.dispose();
            }
        } finally {
            graphics.dispose();
        }
    }

    // ------------------------------------------------------------------

    private void drawReward(Graphics2D g, FloatingReward reward) {
        double t = reward.getElapsedTime();

        // Jaga supaya tidak terpotong di tepi layar.
        double x = Math.max(90, Math.min(1190, reward.getX()));
        double y = Math.max(120, reward.getY());

        double pop = easeOutBack(Math.min(1.0, t / POP_TIME));

        Graphics2D s = (Graphics2D) g.create();
        s.translate(x, y);
        s.scale(pop, pop);

        switch (reward.getKind()) {
            case LIFE_GAINED -> drawLifeBadge(s, "+1 LIFE!", true);
            case LIFE_FULL -> drawLifeBadge(s, "LIFE FULL!", false);
            default -> drawFruitReward(s, reward, t);
        }

        s.dispose();
    }

    private void drawFruitReward(Graphics2D g, FloatingReward reward, double t) {
        int offsetY = 0;

        if (reward.getCombo() >= 2) {
            drawComboBadge(g, reward.getCombo(), t);
            offsetY = 14;
        }

        if (reward.getScore() > 0) {
            drawPill(g, "+" + reward.getScore(), 0, offsetY + 4,
                    new Color(255, 249, 226), new Color(255, 190, 75),
                    new Color(201, 120, 24), Icon.STAR);
            offsetY += 34;
        }

        if (reward.getCoins() > 0) {
            drawPill(g, "+" + reward.getCoins(), 0, offsetY + 4,
                    new Color(255, 250, 232), new Color(255, 170, 50),
                    new Color(176, 108, 20), Icon.COIN);
        }
    }

    private void drawComboBadge(Graphics2D source, int combo, double t) {
        Graphics2D g = (Graphics2D) source.create();

        // Goyang kecil biar terasa hidup, makin semangat kalau combo besar.
        double wobble = Math.sin(t * 15.0) * 0.045 * Math.min(1.0, 0.5 + combo / 8.0);
        g.translate(0, -34);
        g.rotate(wobble);

        float size = Math.min(26f, 20f + combo * 0.6f);
        Font font = new Font(FONT_NAME, Font.BOLD, Math.round(size));
        g.setFont(font);

        String text = "COMBO x" + combo + "!";
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(text) + 34;
        int h = fm.getHeight() + 6;
        int x = -w / 2;
        int y = -h / 2;

        // bayangan lembut
        g.setColor(new Color(83, 69, 105, 55));
        g.fillRoundRect(x + 2, y + 5, w, h, h, h);

        // badan lencana (gradasi pink -> oranye)
        g.setPaint(new GradientPaint(x, y, new Color(255, 120, 165), x + w, y + h, new Color(255, 177, 70)));
        g.fillRoundRect(x, y, w, h, h, h);

        // border putih ala stiker
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3f));
        g.drawRoundRect(x + 1, y + 1, w - 2, h - 2, h, h);

        // kilau di atas
        g.setColor(new Color(255, 255, 255, 80));
        g.fillRoundRect(x + 10, y + 4, w - 20, h / 3, h, h);

        // teks
        int tx = -fm.stringWidth(text) / 2;
        int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        g.setColor(new Color(150, 60, 100, 140));
        g.drawString(text, tx + 1, ty + 2);
        g.setColor(Color.WHITE);
        g.drawString(text, tx, ty);

        // sparkles berkedip di kiri-kanan
        double blink = 0.6 + 0.4 * Math.sin(t * 18.0);
        int a = (int) (255 * Math.max(0.35, blink));
        CuteUI.drawSparkle(g, x - 8, y + 2, 7 + 3 * blink, new Color(255, 205, 60, a));
        CuteUI.drawSparkle(g, x + w + 8, y + h - 2, 6 + 3 * (1 - blink), new Color(255, 205, 60, a));
        CuteUI.drawSparkle(g, x + w - 6, y - 7, 5, new Color(255, 150, 190, a));

        g.dispose();
    }

    private void drawLifeBadge(Graphics2D g, String text, boolean gained) {
        g.setFont(new Font(FONT_NAME, Font.BOLD, 20));
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(text) + 62;
        int h = 38;
        int x = -w / 2;
        int y = -h / 2 - 20;

        Color base = gained ? new Color(255, 106, 150) : new Color(168, 150, 205);
        Color pale = gained ? new Color(255, 232, 240) : new Color(240, 236, 250);

        g.setColor(new Color(83, 69, 105, 55));
        g.fillRoundRect(x + 2, y + 5, w, h, h, h);
        g.setColor(pale);
        g.fillRoundRect(x, y, w, h, h, h);
        g.setColor(base);
        g.setStroke(new BasicStroke(3f));
        g.drawRoundRect(x + 1, y + 1, w - 2, h - 2, h, h);

        CuteUI.drawHeart(g, x + 24, y + h / 2.0, 26, base, false);

        int tx = x + 44;
        int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        g.setColor(new Color(83, 69, 105, 60));
        g.drawString(text, tx + 1, ty + 2);
        g.setColor(base.darker());
        g.drawString(text, tx, ty);

        if (gained) {
            CuteUI.drawSparkle(g, x + w - 4, y - 2, 8, new Color(255, 200, 50));
            CuteUI.drawSparkle(g, x - 2, y + h - 2, 6, new Color(255, 150, 190));
        }
    }

    private enum Icon { STAR, COIN }

    /** Lencana berbentuk pil: ikon di kiri, angka di kanan. */
    private void drawPill(
            Graphics2D g, String text, int cx, int cy,
            Color fill, Color border, Color textColor, Icon icon
    ) {
        g.setFont(new Font(FONT_NAME, Font.BOLD, 19));
        FontMetrics fm = g.getFontMetrics();

        int h = 29;
        int w = fm.stringWidth(text) + 50;
        int x = cx - w / 2;
        int y = cy - h / 2;

        g.setColor(new Color(83, 69, 105, 50));
        g.fillRoundRect(x + 2, y + 4, w, h, h, h);
        g.setColor(fill);
        g.fillRoundRect(x, y, w, h, h, h);
        g.setColor(border);
        g.setStroke(new BasicStroke(2.6f));
        g.drawRoundRect(x + 1, y + 1, w - 2, h - 2, h, h);

        double iconX = x + 18;
        double iconY = y + h / 2.0;
        if (icon == Icon.STAR) {
            CuteUI.drawStar(g, iconX, iconY + 1, 10.5, new Color(255, 214, 80), new Color(235, 150, 30));
        } else {
            CuteUI.drawCoin(g, iconX, iconY, 20);
        }

        int tx = x + 34;
        int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        g.setColor(new Color(83, 69, 105, 45));
        g.drawString(text, tx + 1, ty + 1);
        g.setColor(textColor);
        g.drawString(text, tx, ty);
    }

    private static double easeOutBack(double t) {
        double c1 = 1.70158;
        double c3 = c1 + 1;
        double u = t - 1;
        return 1 + c3 * u * u * u + c1 * u * u;
    }

    private static class FloatingReward {

        private final double x;
        private double y;

        private final int score;
        private final int coins;
        private final int combo;
        private final RewardEvent.Kind kind;

        private double elapsedTime;

        FloatingReward(RewardEvent event) {
            this.x = event.getX();
            this.y = event.getY();
            this.score = event.getScore();
            this.coins = event.getCoins();
            this.combo = event.getCombo();
            this.kind = event.getKind();
            this.elapsedTime = 0;
        }

        void update(double deltaTime) {
            elapsedTime += deltaTime;
            // Melayang cepat di awal lalu melambat.
            double slow = 1.0 - Math.min(1.0, elapsedTime / DURATION) * 0.6;
            y -= FLOAT_SPEED * slow * deltaTime;
        }

        boolean isExpired() {
            return elapsedTime >= DURATION;
        }

        double getX() { return x; }
        double getY() { return y; }
        int getScore() { return score; }
        int getCoins() { return coins; }
        int getCombo() { return combo; }
        RewardEvent.Kind getKind() { return kind; }
        double getElapsedTime() { return elapsedTime; }
    }
}
