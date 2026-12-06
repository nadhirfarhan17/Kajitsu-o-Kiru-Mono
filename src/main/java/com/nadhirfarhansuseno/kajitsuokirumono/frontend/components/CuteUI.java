package com.nadhirfarhansuseno.kajitsuokirumono.frontend.components;

import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameConfig;

import java.awt.*;
import java.awt.geom.Path2D;

public final class CuteUI {
    private CuteUI() {}

    public static final Color INK = new Color(83, 69, 105);
    public static final Color CREAM = new Color(255, 250, 231);
    public static final Color PINK = new Color(255, 126, 164);
    public static final Color YELLOW = new Color(255, 211, 92);
    public static final Color MINT = new Color(116, 220, 185);
    public static final Color SKY = new Color(117, 197, 255);
    public static final Color PURPLE = new Color(174, 145, 238);

    public static void drawFruit(Graphics2D g, int x, int y, double scale, Color color) {
        Graphics2D f = (Graphics2D) g.create();
        f.translate(x, y);
        f.scale(scale, scale);
        f.setColor(new Color(95, 75, 110, 35));
        f.fillOval(7, 12, 66, 66);
        f.setColor(color);
        f.fillOval(5, 5, 66, 66);
        f.setColor(new Color(255, 255, 255, 115));
        f.fillOval(16, 14, 17, 12);
        f.setColor(new Color(92, 68, 87));
        f.fillOval(25, 34, 6, 9);
        f.fillOval(47, 34, 6, 9);
        f.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        f.drawArc(31, 39, 18, 13, 200, 140);
        f.setColor(new Color(89, 177, 106));
        f.fillOval(39, -2, 25, 12);
        f.dispose();
    }

    public static void drawPanel(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(105, 91, 133, 55));
        g.fillRoundRect(x + 7, y + 10, w, h, 38, 38);
        g.setColor(CREAM);
        g.fillRoundRect(x, y, w, h, 38, 38);
        g.setColor(new Color(255, 255, 255, 220));
        g.setStroke(new BasicStroke(4f));
        g.drawRoundRect(x + 2, y + 2, w - 4, h - 4, 36, 36);
    }

    public static void drawTitle(Graphics2D g, String title, int y, Color color, int size) {
        Font font = new Font("SansSerif", Font.BOLD, size);
        g.setFont(font);
        FontMetrics fm = g.getFontMetrics();
        int x = (GameConfig.VIRTUAL_WIDTH - fm.stringWidth(title)) / 2;

        g.setColor(new Color(101, 77, 116, 65));
        g.drawString(title, x + 4, y + 6);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawString(title, x, y);
        g.setColor(color);
        g.drawString(title, x, y);
    }

    public static void drawCentered(Graphics2D g, String text, Font font, Color color, int centerX, int baseline) {
        g.setFont(font);
        g.setColor(color);
        g.drawString(text, centerX - g.getFontMetrics().stringWidth(text) / 2, baseline);
    }

    public static void drawCard(Graphics2D g, int x, int y, int w, int h, Color accent) {
        g.setColor(new Color(119, 96, 136, 35));
        g.fillRoundRect(x + 3, y + 5, w, h, 24, 24);
        g.setColor(Color.WHITE);
        g.fillRoundRect(x, y, w, h, 24, 24);
        g.setColor(accent);
        g.setStroke(new BasicStroke(3f));
        g.drawRoundRect(x + 1, y + 1, w - 2, h - 2, 23, 23);
    }

    public static Path2D heartShape(double cx, double cy, double size) {
        double s = size;
        Path2D h = new Path2D.Double();
        h.moveTo(cx, cy - 0.18 * s);
        h.curveTo(cx, cy - 0.52 * s, cx - 0.50 * s, cy - 0.52 * s, cx - 0.50 * s, cy - 0.14 * s);
        h.curveTo(cx - 0.50 * s, cy + 0.14 * s, cx - 0.18 * s, cy + 0.30 * s, cx, cy + 0.48 * s);
        h.curveTo(cx + 0.18 * s, cy + 0.30 * s, cx + 0.50 * s, cy + 0.14 * s, cx + 0.50 * s, cy - 0.14 * s);
        h.curveTo(cx + 0.50 * s, cy - 0.52 * s, cx, cy - 0.52 * s, cx, cy - 0.18 * s);
        h.closePath();
        return h;
    }

    public static void drawHeart(Graphics2D g, double cx, double cy, double size, Color color, boolean face) {
        Graphics2D h = (Graphics2D) g.create();
        h.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Path2D shape = heartShape(cx, cy, size);

        Graphics2D sh = (Graphics2D) h.create();
        sh.translate(0, size * 0.06);
        sh.setColor(new Color(83, 69, 105, 55));
        sh.fill(shape);
        sh.dispose();

        h.setPaint(new GradientPaint((float) cx, (float) (cy - size * 0.4), color.brighter(),
                (float) cx, (float) (cy + size * 0.5), color.darker()));
        h.fill(shape);
        h.setColor(Color.WHITE);
        h.setStroke(new BasicStroke((float) Math.max(1.6, size * 0.07), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        h.draw(shape);

        h.setColor(new Color(255, 255, 255, 190));
        h.fillOval((int) (cx - size * 0.34), (int) (cy - size * 0.30), (int) Math.max(3, size * 0.16), (int) Math.max(3, size * 0.11));

        if (face) {
            h.setColor(new Color(92, 56, 82));
            int ew = (int) Math.max(3, size * 0.07), eh = (int) Math.max(4, size * 0.11);
            h.fillOval((int) (cx - size * 0.17), (int) (cy - size * 0.02), ew, eh);
            h.fillOval((int) (cx + size * 0.10), (int) (cy - size * 0.02), ew, eh);
            h.setStroke(new BasicStroke((float) Math.max(1.4, size * 0.05), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            h.drawArc((int) (cx - size * 0.08), (int) (cy + size * 0.02), (int) (size * 0.16), (int) (size * 0.12), 200, 140);
            h.setColor(new Color(255, 255, 255, 110));
            h.fillOval((int) (cx - size * 0.30), (int) (cy + size * 0.07), (int) (size * 0.12), (int) (size * 0.07));
            h.fillOval((int) (cx + size * 0.18), (int) (cy + size * 0.07), (int) (size * 0.12), (int) (size * 0.07));
        }
        h.dispose();
    }

    public static void drawEmptyHeart(Graphics2D g, double cx, double cy, double size) {
        Graphics2D h = (Graphics2D) g.create();
        h.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Path2D shape = heartShape(cx, cy, size);
        h.setColor(new Color(83, 69, 105, 38));
        h.fill(shape);
        h.setColor(new Color(83, 69, 105, 90));
        h.setStroke(new BasicStroke((float) Math.max(1.6, size * 0.07), BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND, 1f, new float[]{4f, 4f}, 0f));
        h.draw(shape);
        h.dispose();
    }

    public static void drawStar(Graphics2D g, double cx, double cy, double outer, Color fill, Color outline) {
        Path2D star = new Path2D.Double();
        double inner = outer * 0.48;
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? outer : inner;
            double a = -Math.PI / 2 + i * Math.PI / 5;
            double px = cx + Math.cos(a) * r, py = cy + Math.sin(a) * r;
            if (i == 0) star.moveTo(px, py); else star.lineTo(px, py);
        }
        star.closePath();
        Graphics2D s = (Graphics2D) g.create();
        s.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        s.setColor(fill);
        s.fill(star);
        s.setColor(outline);
        s.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        s.draw(star);
        s.dispose();
    }

    public static void drawSparkle(Graphics2D g, double cx, double cy, double r, Color color) {
        Path2D sp = new Path2D.Double();
        sp.moveTo(cx, cy - r);
        sp.quadTo(cx, cy, cx + r, cy);
        sp.quadTo(cx, cy, cx, cy + r);
        sp.quadTo(cx, cy, cx - r, cy);
        sp.quadTo(cx, cy, cx, cy - r);
        Graphics2D s = (Graphics2D) g.create();
        s.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        s.setColor(color);
        s.fill(sp);
        s.dispose();
    }

    public static void drawCoin(Graphics2D g, double cx, double cy, double size) {
        Graphics2D c = (Graphics2D) g.create();
        c.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int d = (int) size, x = (int) (cx - size / 2), y = (int) (cy - size / 2);
        c.setColor(new Color(83, 69, 105, 50));
        c.fillOval(x + 1, y + 2, d, d);
        c.setPaint(new GradientPaint(x, y, new Color(255, 226, 120), x, y + d, new Color(255, 177, 40)));
        c.fillOval(x, y, d, d);
        c.setColor(Color.WHITE);
        c.setStroke(new BasicStroke(Math.max(1.5f, d / 12f)));
        c.drawOval(x, y, d, d);
        c.setColor(new Color(255, 244, 190));
        int in = (int) (d * 0.62);
        c.drawOval((int) (cx - in / 2.0), (int) (cy - in / 2.0), in, in);
        c.setColor(new Color(214, 140, 28));
        c.setFont(new Font("Trebuchet MS", Font.BOLD, Math.max(9, (int) (d * 0.55))));
        FontMetrics fm = c.getFontMetrics();
        c.drawString("$", (int) (cx - fm.stringWidth("$") / 2.0), (int) (cy + fm.getAscent() / 2.0 - 2));
        c.dispose();
    }
}
