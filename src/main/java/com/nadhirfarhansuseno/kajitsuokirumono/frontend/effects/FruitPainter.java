package com.nadhirfarhansuseno.kajitsuokirumono.frontend.effects;

import com.nadhirfarhansuseno.kajitsuokirumono.core.entities.Bomb;
import com.nadhirfarhansuseno.kajitsuokirumono.core.entities.Fruit;
import com.nadhirfarhansuseno.kajitsuokirumono.core.entities.HeartItem;
import com.nadhirfarhansuseno.kajitsuokirumono.core.entities.NormalFruit;
import com.nadhirfarhansuseno.kajitsuokirumono.core.entities.PotionItem;
import com.nadhirfarhansuseno.kajitsuokirumono.core.entities.ToughFruit;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.CuteUI;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.hud.GameHUD;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;

public final class FruitPainter {

    private static final Color OUTLINE = new Color(70, 45, 70, 170);
    private static final Color LEAF = new Color(84, 196, 106);
    private static final Color LEAF_DARK = new Color(52, 150, 82);
    private static final Color INK = new Color(58, 44, 72);

    private FruitPainter() {
    }

    public static void drawEntity(Graphics2D source, Fruit fruit, double time) {
        Graphics2D g = (Graphics2D) source.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double x = fruit.getX();
        double y = fruit.getY();
        int r = fruit.getRadius();
        double wobble = Math.sin(time * 3.2 + seedOf(fruit)) * 0.22;

        try {
            if (fruit instanceof NormalFruit normal) {
                double damage = 1.0 - normal.getDurability() / (double) normal.getMaxDurability();
                drawFruit(g, normal.getName(), normal.getColor(), x, y, r, wobble, damage);

            } else if (fruit instanceof ToughFruit tough) {
                double damage = 1.0 - tough.getDurability() / (double) tough.getMaxDurability();
                drawArmoredFruit(g, x, y, r, wobble, damage, tough.getDurability(), tough.getMaxDurability(), time, seedOf(fruit));

            } else if (fruit instanceof PotionItem potion) {
                drawPotion(g, potion, time);

            } else if (fruit instanceof HeartItem) {
                drawHeartPickup(g, x, y, r, time);

            } else if (fruit instanceof Bomb bomb) {
                drawBomb(g, x, y, r, bomb.isInstantGameOver(), time);
            }
        } finally {
            g.dispose();
        }
    }

    private static double seedOf(Object o) {
        return (System.identityHashCode(o) & 0xFF) / 255.0 * Math.PI * 2;
    }

    public static void drawFruit(
            Graphics2D source, String name, Color base,
            double x, double y, double r, double rotation, double damage
    ) {
        Graphics2D g = (Graphics2D) source.create();
        g.translate(x, y);
        g.rotate(rotation);

        String kind = name == null ? "" : name;
        double faceY = 0.08;
        double faceScale = 1.0;

        switch (kind) {
            case "Banana" -> {
                drawBanana(g, r, base);
                faceY = 0.62;
                faceScale = 0.62;
            }
            case "Grape" -> {
                drawGrapes(g, r, base);
                faceY = 0.02;
                faceScale = 0.8;
            }
            case "Strawberry" -> drawStrawberry(g, r, base);
            case "Pineapple" -> drawPineapple(g, r, base);
            case "Watermelon" -> drawWatermelon(g, r, base);
            case "Orange" -> drawOrange(g, r, base);
            case "Peach" -> drawPeach(g, r, base);
            default -> drawApple(g, r, base);
        }

        drawFace(g, r, faceY * r, faceScale);

        if (damage > 0) {
            drawCracks(g, r, damage, new Color(255, 255, 255, 215));
        }

        g.dispose();
    }

    private static void fillBody(Graphics2D g, Shape shape, double r, Color base) {
        Point2D center = new Point2D.Double(-r * 0.32, -r * 0.38);
        g.setPaint(new RadialGradientPaint(
                center, (float) (r * 1.5),
                new float[]{0f, 0.45f, 1f},
                new Color[]{lighten(base, 0.55f), base, darken(base, 0.62f)}
        ));
        g.fill(shape);

        g.setColor(OUTLINE);
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(shape);
    }

    private static void shine(Graphics2D g, double r) {
        g.setColor(new Color(255, 255, 255, 120));
        g.fill(new Ellipse2D.Double(-r * 0.62, -r * 0.7, r * 0.5, r * 0.34));
        g.setColor(new Color(255, 255, 255, 70));
        g.fill(new Ellipse2D.Double(-r * 0.2, -r * 0.82, r * 0.16, r * 0.1));
    }

    private static void leaf(Graphics2D g, double cx, double cy, double w, double h, double angle) {
        Graphics2D l = (Graphics2D) g.create();
        l.translate(cx, cy);
        l.rotate(angle);
        Ellipse2D shape = new Ellipse2D.Double(0, -h / 2, w, h);
        l.setColor(LEAF);
        l.fill(shape);
        l.setColor(LEAF_DARK);
        l.setStroke(new BasicStroke(1.6f));
        l.draw(shape);
        l.drawLine(0, 0, (int) (w * 0.85), 0);
        l.dispose();
    }

    private static void stem(Graphics2D g, double x1, double y1, double x2, double y2) {
        g.setColor(new Color(110, 70, 45));
        g.setStroke(new BasicStroke(4.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine((int) x1, (int) y1, (int) x2, (int) y2);
    }

    private static void drawApple(Graphics2D g, double r, Color base) {
        Path2D body = new Path2D.Double();
        body.moveTo(0, -r * 0.78);
        body.curveTo(r * 0.45, -r * 1.12, r * 1.12, -r * 0.55, r * 0.98, r * 0.12);
        body.curveTo(r * 0.88, r * 0.78, r * 0.38, r * 1.02, 0, r * 0.88);
        body.curveTo(-r * 0.38, r * 1.02, -r * 0.88, r * 0.78, -r * 0.98, r * 0.12);
        body.curveTo(-r * 1.12, -r * 0.55, -r * 0.45, -r * 1.12, 0, -r * 0.78);
        body.closePath();

        fillBody(g, body, r, base);
        shine(g, r);
        stem(g, 0, -r * 0.72, r * 0.14, -r * 1.12);
        leaf(g, r * 0.14, -r * 0.98, r * 0.55, r * 0.3, -0.45);
    }

    private static void drawOrange(Graphics2D g, double r, Color base) {
        Ellipse2D body = new Ellipse2D.Double(-r, -r, r * 2, r * 2);
        fillBody(g, body, r, base);

        g.setColor(new Color(215, 105, 10, 95));
        for (int i = 0; i < 13; i++) {
            double angle = i * 2.4;
            double radius = r * (0.35 + 0.5 * ((i * 0.37) % 1.0));
            g.fill(new Ellipse2D.Double(Math.cos(angle) * radius - 1.6, Math.sin(angle) * radius - 1.6, 3.2, 3.2));
        }

        shine(g, r);
        g.setColor(LEAF_DARK);
        g.fill(new Ellipse2D.Double(-r * 0.14, -r * 0.98, r * 0.28, r * 0.16));
        leaf(g, r * 0.05, -r * 0.92, r * 0.62, r * 0.3, -0.5);
    }

    private static void drawWatermelon(Graphics2D g, double r, Color base) {
        Ellipse2D body = new Ellipse2D.Double(-r, -r, r * 2, r * 2);
        fillBody(g, body, r, base);

        Graphics2D clip = (Graphics2D) g.create();
        clip.clip(body);
        clip.setColor(new Color(24, 110, 52, 175));
        clip.setStroke(new BasicStroke((float) (r * 0.15), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int k = -3; k <= 3; k++) {
            Path2D stripe = new Path2D.Double();
            stripe.moveTo(k * r * 0.2, -r);
            stripe.quadTo(k * r * 0.52, 0, k * r * 0.2, r);
            clip.draw(stripe);
        }
        clip.dispose();

        shine(g, r);
        stem(g, 0, -r * 0.92, 0, -r * 1.18);
    }

    private static void drawBanana(Graphics2D g, double r, Color base) {
        Arc2D arc = new Arc2D.Double(-r * 1.0, -r * 1.25, r * 2.0, r * 2.0, 198, 144, Arc2D.OPEN);
        float width = (float) (r * 0.82);

        g.setColor(new Color(110, 80, 30, 220));
        g.setStroke(new BasicStroke(width + 5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(arc);

        g.setPaint(base);
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(arc);

        g.setColor(new Color(255, 250, 190, 170));
        g.setStroke(new BasicStroke(width * 0.28f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(-r * 1.0, -r * 1.35, r * 2.0, r * 2.0, 205, 120, Arc2D.OPEN));

        g.setColor(new Color(105, 70, 35));
        g.fill(new Ellipse2D.Double(-r * 0.88, -r * 0.44, 9, 9));
        g.fill(new Ellipse2D.Double(r * 0.88 - 9, -r * 0.44, 9, 9));
    }

    private static void drawGrapes(Graphics2D g, double r, Color base) {
        double[][] berries = {
                {-0.52, -0.38}, {0.0, -0.5}, {0.52, -0.38},
                {-0.3, 0.1}, {0.3, 0.1}, {0.0, 0.58}, {-0.58, 0.1}, {0.58, 0.1}
        };

        for (double[] b : berries) {
            double br = r * 0.4;
            Ellipse2D berry = new Ellipse2D.Double(b[0] * r - br, b[1] * r - br, br * 2, br * 2);
            fillBody(g, berry, br, lighten(base, 0.28f));
            g.setColor(new Color(255, 255, 255, 140));
            g.fill(new Ellipse2D.Double(b[0] * r - br * 0.6, b[1] * r - br * 0.65, br * 0.45, br * 0.3));
        }

        stem(g, 0, -r * 0.82, r * 0.1, -r * 1.12);
        leaf(g, r * 0.1, -r * 1.0, r * 0.55, r * 0.3, -0.35);
    }

    private static void drawStrawberry(Graphics2D g, double r, Color base) {
        Path2D body = new Path2D.Double();
        body.moveTo(0, r);
        body.curveTo(-r * 0.35, r * 0.95, -r * 1.05, r * 0.35, -r * 0.98, -r * 0.2);
        body.curveTo(-r * 0.92, -r * 0.75, -r * 0.35, -r * 0.9, 0, -r * 0.65);
        body.curveTo(r * 0.35, -r * 0.9, r * 0.92, -r * 0.75, r * 0.98, -r * 0.2);
        body.curveTo(r * 1.05, r * 0.35, r * 0.35, r * 0.95, 0, r);
        body.closePath();

        fillBody(g, body, r, base);

        g.setColor(new Color(255, 232, 130, 230));
        double[][] seeds = {{-0.5, -0.3}, {0.5, -0.3}, {0, -0.2}, {-0.3, 0.2}, {0.3, 0.2},
                {0, 0.5}, {-0.65, 0.05}, {0.65, 0.05}};
        for (double[] s : seeds) {
            g.fill(new Ellipse2D.Double(s[0] * r - 1.8, s[1] * r - 2.6, 3.6, 5.2));
        }

        shine(g, r);

        for (int i = -2; i <= 2; i++) {
            leaf(g, i * r * 0.14, -r * 0.7, r * 0.5, r * 0.22, -Math.PI / 2 + i * 0.45);
        }
    }

    private static void drawPineapple(Graphics2D g, double r, Color base) {
        for (int i = -3; i <= 3; i++) {
            Path2D spike = new Path2D.Double();
            double bx = i * r * 0.18;
            spike.moveTo(bx - r * 0.13, -r * 0.7);
            spike.lineTo(bx + i * r * 0.14, -r * (1.4 - Math.abs(i) * 0.09));
            spike.lineTo(bx + r * 0.13, -r * 0.7);
            spike.closePath();
            g.setColor(Math.abs(i) % 2 == 0 ? LEAF : LEAF_DARK);
            g.fill(spike);
        }

        Ellipse2D body = new Ellipse2D.Double(-r * 0.86, -r * 0.88, r * 1.72, r * 1.9);
        fillBody(g, body, r, base);

        Graphics2D clip = (Graphics2D) g.create();
        clip.clip(body);
        clip.setColor(new Color(190, 120, 20, 150));
        clip.setStroke(new BasicStroke(1.6f));
        for (int k = -5; k <= 5; k++) {
            clip.drawLine((int) (k * r * 0.34 - r), (int) -r, (int) (k * r * 0.34 + r), (int) r);
            clip.drawLine((int) (k * r * 0.34 + r), (int) -r, (int) (k * r * 0.34 - r), (int) r);
        }
        clip.dispose();

        shine(g, r);
    }

    private static void drawPeach(Graphics2D g, double r, Color base) {
        Ellipse2D body = new Ellipse2D.Double(-r, -r * 0.96, r * 2, r * 2);
        fillBody(g, body, r, base);

        g.setColor(new Color(255, 110, 130, 85));
        g.fill(new Ellipse2D.Double(r * 0.1, -r * 0.4, r * 0.8, r * 1.1));

        g.setColor(new Color(205, 100, 95, 160));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D crease = new Path2D.Double();
        crease.moveTo(0, -r * 0.82);
        crease.quadTo(r * 0.32, 0, r * 0.05, r * 0.7);
        g.draw(crease);

        shine(g, r);
        stem(g, 0, -r * 0.88, 0, -r * 1.08);
        leaf(g, 0.5, -r * 0.98, r * 0.62, r * 0.3, -0.25);
    }

    private static void drawFace(Graphics2D source, double r, double centerY, double scale) {
        Graphics2D g = (Graphics2D) source.create();
        g.translate(0, centerY);
        g.scale(scale, scale);

        double eyeOffset = r * 0.34;
        g.setColor(INK);
        g.fill(new Ellipse2D.Double(-eyeOffset - 3, -r * 0.18, 6.4, 9.5));
        g.fill(new Ellipse2D.Double(eyeOffset - 3.4, -r * 0.18, 6.4, 9.5));
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(-eyeOffset - 1.6, -r * 0.18 + 1.4, 2.6, 2.6));
        g.fill(new Ellipse2D.Double(eyeOffset - 2.0, -r * 0.18 + 1.4, 2.6, 2.6));

        g.setColor(INK);
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(-8, r * 0.05, 16, 12, 205, 130, Arc2D.OPEN));

        g.setColor(new Color(255, 105, 125, 130));
        g.fill(new Ellipse2D.Double(-r * 0.62 - 4, r * 0.1, 9, 5.5));
        g.fill(new Ellipse2D.Double(r * 0.62 - 5, r * 0.1, 9, 5.5));
        g.dispose();
    }

    private static void drawCracks(Graphics2D source, double r, double damage, Color color) {
        Graphics2D g = (Graphics2D) source.create();
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int count = Math.max(1, (int) Math.ceil(damage * 3));
        double[] angles = {-0.9, 2.3, 4.5};

        for (int i = 0; i < count && i < angles.length; i++) {
            double a = angles[i];
            Path2D crack = new Path2D.Double();
            crack.moveTo(Math.cos(a) * r * 0.15, Math.sin(a) * r * 0.15);

            for (int s = 1; s <= 4; s++) {
                double radius = r * (0.15 + s * 0.2);
                double jitter = (s % 2 == 0 ? 0.28 : -0.28);
                crack.lineTo(Math.cos(a + jitter) * radius, Math.sin(a + jitter) * radius);
            }

            g.setColor(new Color(40, 25, 40, 120));
            g.translate(1.2, 1.2);
            g.draw(crack);
            g.translate(-1.2, -1.2);

            g.setColor(color);
            g.draw(crack);
        }

        g.dispose();
    }

    private static void drawArmoredFruit(
            Graphics2D source, double x, double y, double r, double wobble,
            double damage, int durability, int maxDurability, double time, double seed
    ) {
        Graphics2D g = (Graphics2D) source.create();
        g.translate(x, y);

        double pulse = 0.5 + 0.5 * Math.sin(time * 5 + seed);
        g.setColor(new Color(255, 190, 60, (int) (40 + pulse * 40)));
        g.fill(new Ellipse2D.Double(-r * 1.28, -r * 1.28, r * 2.56, r * 2.56));

        g.rotate(wobble * 0.6);

        int spikes = 14;
        g.setColor(new Color(92, 70, 38));
        for (int i = 0; i < spikes; i++) {
            double a = i * Math.PI * 2 / spikes;
            double half = Math.PI / spikes * 0.85;
            Path2D spike = new Path2D.Double();
            spike.moveTo(Math.cos(a - half) * r * 0.86, Math.sin(a - half) * r * 0.86);
            spike.lineTo(Math.cos(a) * r * 1.2, Math.sin(a) * r * 1.2);
            spike.lineTo(Math.cos(a + half) * r * 0.86, Math.sin(a + half) * r * 0.86);
            spike.closePath();
            g.fill(spike);
        }

        Ellipse2D shell = new Ellipse2D.Double(-r * 0.92, -r * 0.92, r * 1.84, r * 1.84);
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(-r * 0.3, -r * 0.35), (float) (r * 1.4),
                new float[]{0f, 0.5f, 1f},
                new Color[]{new Color(168, 140, 92), new Color(118, 92, 58), new Color(66, 50, 34)}
        ));
        g.fill(shell);
        g.setColor(new Color(40, 28, 20));
        g.setStroke(new BasicStroke(3f));
        g.draw(shell);

        Graphics2D clip = (Graphics2D) g.create();
        clip.clip(shell);
        clip.setPaint(new java.awt.GradientPaint(0, (float) (-r * 0.22), new Color(235, 240, 248),
                0, (float) (r * 0.22), new Color(120, 132, 150)));
        clip.fill(new java.awt.geom.Rectangle2D.Double(-r, -r * 0.2, r * 2, r * 0.4));
        clip.setColor(new Color(50, 58, 72));
        clip.setStroke(new BasicStroke(1.8f));
        clip.drawLine((int) -r, (int) (-r * 0.2), (int) r, (int) (-r * 0.2));
        clip.drawLine((int) -r, (int) (r * 0.2), (int) r, (int) (r * 0.2));
        for (int i = -2; i <= 2; i++) {
            clip.setColor(new Color(255, 215, 90));
            clip.fill(new Ellipse2D.Double(i * r * 0.36 - 2.8, -2.8, 5.6, 5.6));
        }
        clip.dispose();

        g.setColor(new Color(255, 255, 255, 70));
        g.fill(new Ellipse2D.Double(-r * 0.62, -r * 0.75, r * 0.5, r * 0.28));

        double eyeX = r * 0.34;
        double eyeY = -r * 0.5;
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(-eyeX - 6, eyeY - 5, 12, 12));
        g.fill(new Ellipse2D.Double(eyeX - 6, eyeY - 5, 12, 12));
        g.setColor(new Color(220, 40, 30));
        g.fill(new Ellipse2D.Double(-eyeX - 2.6, eyeY - 1.6, 6, 7));
        g.fill(new Ellipse2D.Double(eyeX - 3.4, eyeY - 1.6, 6, 7));
        g.setColor(new Color(40, 28, 20));
        g.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine((int) (-eyeX - 8), (int) (eyeY - 9), (int) (-eyeX + 7), (int) (eyeY - 4));
        g.drawLine((int) (eyeX + 8), (int) (eyeY - 9), (int) (eyeX - 7), (int) (eyeY - 4));

        Path2D mouth = new Path2D.Double();
        double my = r * 0.52;
        mouth.moveTo(-r * 0.42, my);
        for (int i = 0; i < 6; i++) {
            mouth.lineTo(-r * 0.42 + (i + 0.5) * r * 0.14, my + (i % 2 == 0 ? r * 0.16 : -r * 0.02));
        }
        mouth.lineTo(r * 0.42, my);
        g.setColor(new Color(40, 28, 20));
        g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(mouth);

        if (damage > 0) {
            drawCracks(g, r * 0.9, damage, new Color(255, 214, 110, 235));
        }

        g.dispose();

        drawDurabilityPips(source, x, y - r * 1.38, durability, maxDurability);
    }

    private static void drawDurabilityPips(Graphics2D source, double cx, double cy, int durability, int max) {
        Graphics2D g = (Graphics2D) source.create();
        double size = 11;
        double gap = 4;
        double total = max * size + (max - 1) * gap;
        double startX = cx - total / 2;

        for (int i = 0; i < max; i++) {
            double px = startX + i * (size + gap);
            Path2D shield = new Path2D.Double();
            shield.moveTo(px, cy - size / 2);
            shield.lineTo(px + size, cy - size / 2);
            shield.lineTo(px + size, cy + size * 0.1);
            shield.quadTo(px + size / 2, cy + size * 0.85, px, cy + size * 0.1);
            shield.closePath();

            boolean filled = i < durability;
            g.setColor(filled ? new Color(255, 205, 70) : new Color(60, 50, 60, 170));
            g.fill(shield);
            g.setColor(filled ? new Color(150, 95, 20) : new Color(25, 20, 30, 200));
            g.setStroke(new BasicStroke(1.6f));
            g.draw(shield);
        }

        g.dispose();
    }

    private static void drawBomb(Graphics2D source, double x, double y, double r, boolean instant, double time) {
        Graphics2D g = (Graphics2D) source.create();
        g.translate(x, y);

        double pulse = 0.5 + 0.5 * Math.sin(time * (instant ? 9 : 5));
        Color glow = instant ? new Color(255, 40, 40) : new Color(255, 150, 40);
        g.setColor(new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), (int) (40 + pulse * (instant ? 85 : 45))));
        g.fill(new Ellipse2D.Double(-r * 1.4, -r * 1.4, r * 2.8, r * 2.8));

        Ellipse2D body = new Ellipse2D.Double(-r, -r, r * 2, r * 2);
        Color light = instant ? new Color(255, 120, 105) : new Color(105, 105, 125);
        Color mid = instant ? new Color(220, 38, 38) : new Color(45, 45, 58);
        Color dark = instant ? new Color(120, 8, 14) : new Color(10, 10, 16);
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(-r * 0.32, -r * 0.38), (float) (r * 1.5),
                new float[]{0f, 0.5f, 1f}, new Color[]{light, mid, dark}));
        g.fill(body);
        g.setColor(instant ? new Color(255, 230, 230) : new Color(210, 210, 225));
        g.setStroke(new BasicStroke(2.4f));
        g.draw(body);

        g.setColor(new Color(255, 255, 255, 110));
        g.fill(new Ellipse2D.Double(-r * 0.62, -r * 0.7, r * 0.5, r * 0.3));

        if (instant) {
            drawSkull(g, r);
        } else {
            drawAngryFace(g, r);
        }

        g.setColor(new Color(130, 135, 150));
        g.fill(new java.awt.geom.RoundRectangle2D.Double(-r * 0.22, -r * 1.12, r * 0.44, r * 0.26, 6, 6));
        g.setColor(new Color(190, 150, 95));
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D fuse = new Path2D.Double();
        fuse.moveTo(0, -r * 1.1);
        fuse.quadTo(r * 0.28, -r * 1.45, r * 0.55, -r * 1.3);
        g.draw(fuse);

        double flicker = 0.7 + 0.3 * Math.sin(time * 28);
        double sx = r * 0.55;
        double sy = -r * 1.3;
        g.setColor(new Color(255, 215, 70, 230));
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3 + time * 6;
            g.drawLine((int) sx, (int) sy, (int) (sx + Math.cos(a) * 9 * flicker), (int) (sy + Math.sin(a) * 9 * flicker));
        }
        g.setColor(new Color(255, 120, 30));
        g.fill(new Ellipse2D.Double(sx - 4.5 * flicker, sy - 4.5 * flicker, 9 * flicker, 9 * flicker));
        g.setColor(new Color(255, 245, 170));
        g.fill(new Ellipse2D.Double(sx - 2.2, sy - 2.2, 4.4, 4.4));

        g.dispose();
    }

    private static void drawAngryFace(Graphics2D g, double r) {
        double ex = r * 0.34;
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(-ex - 5.5, -r * 0.2, 11, 11));
        g.fill(new Ellipse2D.Double(ex - 5.5, -r * 0.2, 11, 11));
        g.setColor(new Color(20, 20, 30));
        g.fill(new Ellipse2D.Double(-ex - 2.5, -r * 0.2 + 3, 5, 6));
        g.fill(new Ellipse2D.Double(ex - 2.5, -r * 0.2 + 3, 5, 6));
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine((int) (-ex - 8), (int) (-r * 0.3), (int) (-ex + 6), (int) (-r * 0.2));
        g.drawLine((int) (ex + 8), (int) (-r * 0.3), (int) (ex - 6), (int) (-r * 0.2));
        g.setColor(Color.WHITE);
        g.draw(new Arc2D.Double(-r * 0.3, r * 0.3, r * 0.6, r * 0.34, 20, 140, Arc2D.OPEN));
    }

    private static void drawSkull(Graphics2D g, double r) {
        g.setColor(new Color(255, 250, 240));
        g.fill(new Ellipse2D.Double(-r * 0.5, -r * 0.5, r * 1.0, r * 0.88));
        g.fill(new java.awt.geom.RoundRectangle2D.Double(-r * 0.28, r * 0.2, r * 0.56, r * 0.4, 5, 5));
        g.setColor(new Color(60, 8, 12));
        g.fill(new Ellipse2D.Double(-r * 0.36, -r * 0.2, r * 0.28, r * 0.3));
        g.fill(new Ellipse2D.Double(r * 0.08, -r * 0.2, r * 0.28, r * 0.3));
        Path2D nose = new Path2D.Double();
        nose.moveTo(0, r * 0.08);
        nose.lineTo(-r * 0.07, r * 0.24);
        nose.lineTo(r * 0.07, r * 0.24);
        nose.closePath();
        g.fill(nose);
        g.setStroke(new BasicStroke(1.6f));
        for (int i = -1; i <= 1; i++) {
            g.drawLine((int) (i * r * 0.14), (int) (r * 0.36), (int) (i * r * 0.14), (int) (r * 0.58));
        }
    }

    private static void drawHeartPickup(Graphics2D g, double x, double y, int r, double time) {
        double pulse = 1.0 + 0.08 * Math.sin(time * 9.0);
        double wobble = Math.sin(time * 3.0) * 0.12;

        g.translate(x, y);
        g.rotate(wobble);

        g.setColor(new Color(255, 150, 185, 75));
        g.fill(new Ellipse2D.Double(-r - 8, -r - 8, r * 2 + 16, r * 2 + 16));
        g.setColor(new Color(255, 230, 120, 120));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Double(-r - 4 * pulse, -r - 4 * pulse, (r + 4 * pulse) * 2, (r + 4 * pulse) * 2));

        CuteUI.drawHeart(g, 0, 0, r * 2.1 * pulse, new Color(255, 96, 140), true);
    }

    private static void drawPotion(Graphics2D g, PotionItem potion, double time) {
        double bob = Math.sin(time * 4 + seedOf(potion)) * 0.1;
        Color c = potion.getColor();
        double pulse = 0.5 + 0.5 * Math.sin(time * 6);
        int r = potion.getRadius();

        g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) (45 + pulse * 55)));
        g.fill(new Ellipse2D.Double(potion.getX() - r * 1.35, potion.getY() - r * 1.35, r * 2.7, r * 2.7));

        g.translate(potion.getX(), potion.getY());
        g.rotate(bob);
        GameHUD.drawPotionIcon(g, 0, 0, Math.max(34, r * 2), potion.getPotionType());
    }

    private static Color lighten(Color c, float amount) {
        return new Color(
                Math.min(255, (int) (c.getRed() + (255 - c.getRed()) * amount)),
                Math.min(255, (int) (c.getGreen() + (255 - c.getGreen()) * amount)),
                Math.min(255, (int) (c.getBlue() + (255 - c.getBlue()) * amount))
        );
    }

    private static Color darken(Color c, float factor) {
        return new Color(
                (int) (c.getRed() * factor),
                (int) (c.getGreen() * factor),
                (int) (c.getBlue() * factor)
        );
    }
}
