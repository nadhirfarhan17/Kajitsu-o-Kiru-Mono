package com.nadhirfarhansuseno.kajitsuokirumono.frontend.components;

import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameConfig;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;

public final class AnimatedBackground {

    private static final int WIDTH = GameConfig.VIRTUAL_WIDTH;
    private static final int HEIGHT = GameConfig.VIRTUAL_HEIGHT;

    private static final Color[] SKY_TOP = {
            new Color(87, 205, 245), new Color(255, 177, 92), new Color(132, 104, 228),
            new Color(30, 40, 108), new Color(62, 18, 118)
    };
    private static final Color[] SKY_BOTTOM = {
            new Color(255, 177, 207), new Color(255, 105, 160), new Color(255, 150, 196),
            new Color(146, 82, 196), new Color(255, 62, 158)
    };

    private static final Color[] RAINBOW = {
            new Color(255, 94, 108), new Color(255, 159, 67), new Color(255, 214, 80),
            new Color(100, 212, 126), new Color(86, 180, 255), new Color(170, 124, 240)
    };

    private static final Color[] CONFETTI = {
            new Color(255, 120, 160), new Color(255, 205, 80), new Color(110, 220, 170),
            new Color(120, 190, 255), new Color(190, 150, 245), new Color(255, 160, 90)
    };

    private static final int CONFETTI_COUNT = 26;

    private final double[] cloudX = {-170, 370, 990};
    private final double[] cloudY = {92, 175, 485};
    private final double[] cloudScale = {1.05, .72, .88};
    private final double[] cloudSpeed = {9.0, 5.5, 7.0};
    private final double[] fruitX = {245, 1030, 850, 390};
    private final double[] fruitY = {385, 310, 590, 110};
    private final double[] fruitPhase = {0.2, 1.7, 3.1, 4.5};
    private final double[] sparklePhase = {0.0, 1.3, 2.7, 4.1, 5.4};

    private final double[] confettiX = new double[CONFETTI_COUNT];
    private final double[] confettiY = new double[CONFETTI_COUNT];
    private final double[] confettiSpeed = new double[CONFETTI_COUNT];
    private final double[] confettiPhase = new double[CONFETTI_COUNT];

    private double time;
    private double themeTarget;
    private double themePos;

    public AnimatedBackground() {
        for (int i = 0; i < CONFETTI_COUNT; i++) {
            confettiX[i] = (i * 197 + 61) % WIDTH;
            confettiY[i] = (i * 131 + 23) % HEIGHT;
            confettiSpeed[i] = 14 + (i * 7) % 22;
            confettiPhase[i] = i * 1.37;
        }
    }

    public void setTheme(int level) {
        themeTarget = Math.max(0, Math.min(SKY_TOP.length - 1, level));
    }

    public void update(double deltaTime) {
        if (!Double.isFinite(deltaTime) || deltaTime <= 0) return;
        double dt = Math.min(deltaTime, 0.05);
        time += dt;

        for (int i = 0; i < cloudX.length; i++) {
            cloudX[i] += cloudSpeed[i] * dt;
            if (cloudX[i] > WIDTH + 150) cloudX[i] = -180;
        }

        for (int i = 0; i < CONFETTI_COUNT; i++) {
            confettiY[i] += confettiSpeed[i] * dt;
            if (confettiY[i] > HEIGHT + 10) {
                confettiY[i] = -10;
            }
        }

        double diff = themeTarget - themePos;
        themePos += Math.signum(diff) * Math.min(Math.abs(diff), dt * 0.6);
    }

    public void render(Graphics2D source) {
        Graphics2D g = (Graphics2D) source.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setPaint(new GradientPaint(0, 0, blend(SKY_TOP), 0, HEIGHT, blend(SKY_BOTTOM)));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        double night = Math.max(0, Math.min(1, (themePos - 1.5) / 2.0));
        drawStars(g, night);
        drawRainbow(g, Math.max(0, 1 - themePos * 1.2));

        g.setColor(new Color(255, 255, 255, 34));
        g.fillOval(420, 35, 450, 210);
        g.fillOval(760, 400, 420, 250);

        for (int i = 0; i < cloudX.length; i++) {
            drawCloud(g, (int) cloudX[i], (int) cloudY[i], cloudScale[i], 1.0 - night * 0.55);
        }

        drawConfetti(g);

        Color[] fruitColors = {
                new Color(255, 126, 150), new Color(255, 196, 91),
                new Color(158, 216, 135), new Color(183, 158, 231)
        };
        for (int i = 0; i < fruitX.length; i++) {
            double bob = Math.sin(time * (0.72 + i * .08) + fruitPhase[i]) * 7.0;
            float alpha = (i == 0 || i == 1) ? .72f : .48f;
            Graphics2D f = (Graphics2D) g.create();
            f.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            drawFruit(f, (int) fruitX[i], (int) (fruitY[i] + bob), 0.42 + (i % 2) * .08, fruitColors[i]);
            f.dispose();
        }

        for (int i = 0; i < sparklePhase.length; i++) {
            double wave = (Math.sin(time * 1.45 + sparklePhase[i]) + 1) * .5;
            int alpha = (int) (35 + wave * 115);
            int x = new int[]{325, 930, 1120, 170, GameConfig.VIRTUAL_HEIGHT}[i];
            int y = new int[]{275, 255, 430, 570, 625}[i];
            drawSparkle(g, x, y, 4 + (int) (wave * 4), alpha);
        }

        drawGround(g);
        g.dispose();
    }

    public void renderOverlay(Graphics2D source) {
        Graphics2D g = (Graphics2D) source.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.30f));
        drawCloud(g, (int) ((time * 8) % 1500) - 130, 110, .78, 1.0);
        drawCloud(g, 1010 - (int) ((time * 5) % 220), 535, .66, 1.0);
        drawFruit(g, 260, (int) (470 + Math.sin(time) * 8), .34, new Color(255, 126, 150));
        drawFruit(g, 1000, (int) (250 + Math.sin(time * .8 + 2) * 8), .34, new Color(255, 196, 91));
        for (int i = 0; i < 3; i++) {
            int alpha = (int) (50 + (Math.sin(time * 1.6 + i * 1.8) + 1) * 65);
            drawSparkle(g, 430 + i * 205, 165 + (i % 2) * 390, 5, alpha);
        }
        g.dispose();
    }

    private Color blend(Color[] palette) {
        int lower = (int) Math.floor(themePos);
        int upper = Math.min(palette.length - 1, lower + 1);
        double t = themePos - lower;

        return new Color(
                (int) (palette[lower].getRed() + (palette[upper].getRed() - palette[lower].getRed()) * t),
                (int) (palette[lower].getGreen() + (palette[upper].getGreen() - palette[lower].getGreen()) * t),
                (int) (palette[lower].getBlue() + (palette[upper].getBlue() - palette[lower].getBlue()) * t)
        );
    }

    private void drawRainbow(Graphics2D source, double strength) {
        if (strength <= 0.02) return;

        Graphics2D g = (Graphics2D) source.create();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) (0.34 * strength)));
        g.setStroke(new BasicStroke(15f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));

        double cx = 930;
        double cy = 470;
        for (int i = 0; i < RAINBOW.length; i++) {
            double radius = 390 - i * 15;
            g.setColor(RAINBOW[i]);
            g.draw(new Arc2D.Double(cx - radius, cy - radius, radius * 2, radius * 2, 18, 144, Arc2D.OPEN));
        }
        g.dispose();
    }

    private void drawStars(Graphics2D g, double night) {
        if (night <= 0.02) return;

        for (int i = 0; i < 30; i++) {
            double twinkle = 0.5 + 0.5 * Math.sin(time * (1.2 + (i % 5) * 0.4) + i);
            int alpha = (int) (night * (60 + twinkle * 170));
            int x = (i * 211 + 37) % WIDTH;
            int y = (i * 97 + 19) % (HEIGHT - 150);
            drawSparkle(g, x, y, 2 + (i % 3), alpha);
        }
    }

    private void drawConfetti(Graphics2D source) {
        Graphics2D g = (Graphics2D) source.create();

        for (int i = 0; i < CONFETTI_COUNT; i++) {
            double sway = Math.sin(time * 0.9 + confettiPhase[i]) * 26;
            double spin = time * 2.2 + confettiPhase[i];

            Color c = CONFETTI[i % CONFETTI.length];
            g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 150));

            Graphics2D piece = (Graphics2D) g.create();
            piece.translate(confettiX[i] + sway, confettiY[i]);
            piece.rotate(spin);
            piece.scale(1.0, Math.abs(Math.cos(spin * 0.7)) * 0.8 + 0.25);
            piece.fill(new Rectangle2D.Double(-4, -2.5, 8, 5));
            piece.dispose();
        }

        g.dispose();
    }

    private void drawGround(Graphics2D g) {
        g.setColor(new Color(91, 218, 151, 175));
        g.fillRoundRect(0, HEIGHT - 24, WIDTH, 30, 28, 28);
        g.setColor(new Color(255, 255, 255, 90));
        g.fillRoundRect(0, HEIGHT - 24, WIDTH, 5, 8, 8);
    }

    private void drawCloud(Graphics2D g, int x, int y, double scale, double opacity) {
        Graphics2D c = (Graphics2D) g.create();
        c.translate(x, y);
        c.scale(scale, scale);
        c.setColor(new Color(255, 255, 255, (int) (125 * opacity)));
        c.fillOval(0, 18, 92, 39);
        c.fillOval(25, 0, 62, 53);
        c.fillOval(65, 15, 76, 43);
        c.setColor(new Color(255, 255, 255, (int) (75 * opacity)));
        c.fillOval(28, 8, 34, 13);
        c.dispose();
    }

    private void drawFruit(Graphics2D g, int x, int y, double scale, Color color) {
        Graphics2D f = (Graphics2D) g.create();
        f.translate(x, y);
        f.scale(scale, scale);
        f.setColor(new Color(83, 69, 105, 28));
        f.fillOval(7, 12, 66, 66);
        f.setColor(color);
        f.fillOval(5, 5, 66, 66);
        f.setColor(new Color(255, 255, 255, 105));
        f.fillOval(16, 14, 17, 12);
        f.setColor(new Color(83, 69, 105, 180));
        f.fillOval(25, 34, 5, 8);
        f.fillOval(48, 34, 5, 8);
        f.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        f.drawArc(31, 39, 17, 12, 200, 140);
        f.setColor(new Color(89, 177, 106));
        f.fill(new Ellipse2D.Double(40, -2, 24, 11));
        f.dispose();
    }

    private void drawSparkle(Graphics2D g, int x, int y, int r, int alpha) {
        g.setColor(new Color(255, 255, 255, Math.max(0, Math.min(255, alpha))));
        Polygon star = new Polygon(
                new int[]{x, x + r / 3, x + r, x + r / 3, x, x - r / 3, x - r, x - r / 3},
                new int[]{y - r, y - r / 3, y, y + r / 3, y + r, y + r / 3, y, y - r / 3}, 8);
        g.fillPolygon(star);
    }
}
