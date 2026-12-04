package com.nadhirfarhansuseno.kajitsuokirumono.frontend.hud;

import com.nadhirfarhansuseno.kajitsuokirumono.core.engine.GameSession;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.CuteUI;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.enums.PotionType;

import java.awt.*;
import java.awt.geom.Path2D;

/** Pastel HUD kartu-kartu imut untuk playfield 1280x720. */
public class GameHUD {

    private static final String FONT = "Trebuchet MS";
    private static final Color INK = new Color(83, 69, 105);
    private static final Color CARD_FILL = new Color(255, 250, 231, 232);

    private final GameSession gameSession;

    public GameHUD(GameSession gameSession) {
        this.gameSession = gameSession;
    }

    public void render(Graphics2D source) {
        Graphics2D g = (Graphics2D) source.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawScoreCard(g, 18, 16, 188, 66);
        drawLivesCard(g, 216, 16, 214, 66);
        drawTimeCard(g, 440, 16, 152, 66);
        drawCoins(g);
        drawCombo(g);
        drawPotionInventory(g);
        drawActivePotions(g);
        g.dispose();
    }

    // ------------------------------------------------------------------
    // Kartu kiri atas: score, nyawa, waktu
    // ------------------------------------------------------------------

    private void drawScoreCard(Graphics2D g, int x, int y, int w, int h) {
        drawCard(g, x, y, w, h, new Color(255, 190, 75));
        drawBadge(g, x + 12, y + h / 2 - 22, 44, new Color(255, 214, 80));
        CuteUI.drawStar(g, x + 34, y + h / 2.0 + 1, 15, Color.WHITE, new Color(235, 150, 30));

        drawLabel(g, "SCORE", x + 66, y + 24, new Color(190, 140, 60));
        String value = String.valueOf(gameSession.getScoreManager().getScore());
        drawText(g, value, x + 66, y + 54, 28, new Color(201, 120, 24));
    }

    private void drawLivesCard(Graphics2D g, int x, int y, int w, int h) {
        int lives = gameSession.getLives();
        int max = GameSession.MAX_LIVES;
        boolean low = lives <= 1;

        drawCard(g, x, y, w, h, low ? new Color(255, 120, 120) : new Color(255, 126, 164));
        drawLabel(g, "LIVES", x + 16, y + 22, new Color(214, 100, 135));

        // Teks kecil "3/5" di kanan atas
        String count = lives + "/" + max;
        g.setFont(new Font(FONT, Font.BOLD, 14));
        g.setColor(new Color(214, 100, 135));
        g.drawString(count, x + w - 16 - g.getFontMetrics().stringWidth(count), y + 22);

        int slot = 36;
        int startX = x + 14 + slot / 2;
        int cy = y + 45;
        double beat = 1.0 + 0.06 * Math.sin(gameSession.getElapsedTime() * (low ? 12 : 6));

        for (int i = 0; i < max; i++) {
            int cx = startX + i * slot - (i * 4);
            if (i < lives) {
                double size = 29 * (low ? beat : 1.0);
                CuteUI.drawHeart(g, cx, cy, size, new Color(255, 96, 140), false);
            } else {
                CuteUI.drawEmptyHeart(g, cx, cy, 27);
            }
        }
    }

    private void drawTimeCard(Graphics2D g, int x, int y, int w, int h) {
        drawCard(g, x, y, w, h, new Color(111, 190, 240));
        drawBadge(g, x + 12, y + h / 2 - 20, 40, new Color(150, 214, 250));
        drawClockIcon(g, x + 32, y + h / 2.0 + 1, 15);

        int seconds = (int) gameSession.getElapsedTime();
        drawLabel(g, "TIME", x + 62, y + 24, new Color(86, 150, 190));
        drawText(g, String.format("%02d:%02d", seconds / 60, seconds % 60), x + 62, y + 53, 24, new Color(60, 125, 170));
    }

    private void drawClockIcon(Graphics2D g, double cx, double cy, double r) {
        g.setColor(Color.WHITE);
        g.fillOval((int) (cx - r), (int) (cy - r), (int) (r * 2), (int) (r * 2));
        g.setColor(new Color(60, 125, 170));
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawOval((int) (cx - r), (int) (cy - r), (int) (r * 2), (int) (r * 2));
        g.drawLine((int) cx, (int) cy, (int) cx, (int) (cy - r * 0.55));
        g.drawLine((int) cx, (int) cy, (int) (cx + r * 0.45), (int) (cy + r * 0.2));
    }

    // ------------------------------------------------------------------
    // Koin (kanan atas)
    // ------------------------------------------------------------------

    private void drawCoins(Graphics2D g) {
        int coins = gameSession.getCoinManager().getCurrentCoins();
        int x = 1062, y = 16, w = 193, h = 66;
        drawCard(g, x, y, w, h, new Color(255, 190, 75));
        CuteUI.drawCoin(g, x + 34, y + h / 2.0, 38);
        drawLabel(g, "COINS", x + 66, y + 24, new Color(190, 140, 60));
        drawText(g, String.valueOf(coins), x + 66, y + 54, 28, new Color(171, 119, 39));
    }

    // ------------------------------------------------------------------
    // Combo (tengah atas)
    // ------------------------------------------------------------------

    private void drawCombo(Graphics2D g) {
        int combo = gameSession.getComboCount();
        if (combo < 2) return;

        String label = "COMBO x" + combo;
        g.setFont(new Font(FONT, Font.BOLD, 24));
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(label) + 44;
        int h = 40;
        int x = Math.max(620, 640 - w / 2 + 60);
        int y = 18;

        g.setColor(new Color(83, 69, 105, 50));
        g.fillRoundRect(x + 2, y + 4, w, h, h, h);
        g.setPaint(new GradientPaint(x, y, new Color(255, 120, 165), x + w, y + h, new Color(255, 177, 70)));
        g.fillRoundRect(x, y, w, h, h, h);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3f));
        g.drawRoundRect(x + 1, y + 1, w - 2, h - 2, h, h);

        int ty = y + (h - fm.getHeight()) / 2 + fm.getAscent();
        g.setColor(new Color(150, 60, 100, 130));
        g.drawString(label, x + 22 + 1, ty + 2);
        g.setColor(Color.WHITE);
        g.drawString(label, x + 22, ty);

        // Bar sisa waktu combo
        double ratio = Math.max(0, Math.min(1, gameSession.getComboRemainingTime() / GameSession.COMBO_WINDOW));
        int bx = x + 14, by = y + h + 6, bw = w - 28, bh = 8;
        g.setColor(new Color(255, 255, 255, 190));
        g.fillRoundRect(bx, by, bw, bh, bh, bh);
        g.setColor(new Color(255, 160, 80));
        g.fillRoundRect(bx, by, (int) (bw * ratio), bh, bh, bh);

        CuteUI.drawSparkle(g, x - 6, y + 4, 8, new Color(255, 236, 130));
        CuteUI.drawSparkle(g, x + w + 6, y + h - 4, 7, new Color(255, 236, 130));
    }

    // ------------------------------------------------------------------
    // Kantong potion (kanan)
    // ------------------------------------------------------------------

    private static final String[] KEYS = {"F", "G", "H"};

    private void drawPotionInventory(Graphics2D g) {
        int x = 1062, y = 92, w = 193, h = 214;
        drawCard(g, x, y, w, h, new Color(177, 147, 235));

        // Judul
        drawPotionIcon(g, x + 24, y + 27, 20, PotionType.FREEZE);
        drawText(g, "POTIONS", x + 44, y + 31, 16, new Color(120, 95, 170));
        g.setColor(new Color(177, 147, 235, 90));
        g.fillRoundRect(x + 14, y + 44, w - 28, 3, 3, 3);

        PotionType[] types = PotionType.values();
        for (int i = 0; i < types.length; i++) {
            PotionType type = types[i];
            int count = gameSession.getInventoryManager().getPotionCount(type);
            boolean active = gameSession.getPotionSystem().isActive(type);
            drawPotionRow(g, x + 10, y + 54 + i * 50, w - 20, 44, type, count, active, KEYS[i]);
        }
    }

    private void drawPotionRow(Graphics2D g, int x, int y, int w, int h, PotionType type,
                               int count, boolean active, String key) {
        Color color = getPotionColor(type);
        boolean empty = count <= 0;

        Graphics2D r = (Graphics2D) g.create();
        if (empty && !active) {
            r.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
        }

        // Latar baris
        r.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), active ? 70 : 38));
        r.fillRoundRect(x, y, w, h, 18, 18);
        if (active) {
            r.setColor(color);
            r.setStroke(new BasicStroke(2.4f));
            r.drawRoundRect(x + 1, y + 1, w - 2, h - 2, 18, 18);
        }

        // Ikon di lingkaran putih
        r.setColor(Color.WHITE);
        r.fillOval(x + 5, y + 5, h - 10, h - 10);
        drawPotionIcon(r, x + h / 2, y + h / 2 + 2, 22, type);

        // Nama + jumlah
        drawText(r, getPotionName(type), x + h + 2, y + 19, 13, INK);
        if (active) {
            double remaining = gameSession.getPotionSystem().getRemainingTime(type);
            drawText(r, String.format("%.1fs", remaining), x + h + 2, y + 36, 13, color.darker());
        } else {
            drawText(r, "x" + count, x + h + 2, y + 36, 15, color.darker());
        }

        // Keycap
        int kw = 28;
        int kx = x + w - kw - 6, ky = y + (h - kw) / 2 - 1;
        r.setColor(new Color(83, 69, 105, 70));
        r.fillRoundRect(kx, ky + 3, kw, kw, 9, 9);
        r.setColor(Color.WHITE);
        r.fillRoundRect(kx, ky, kw, kw, 9, 9);
        r.setColor(color);
        r.setStroke(new BasicStroke(2.2f));
        r.drawRoundRect(kx + 1, ky + 1, kw - 2, kw - 2, 9, 9);
        r.setFont(new Font(FONT, Font.BOLD, 16));
        FontMetrics fm = r.getFontMetrics();
        r.setColor(INK);
        r.drawString(key, kx + (kw - fm.stringWidth(key)) / 2, ky + (kw - fm.getHeight()) / 2 + fm.getAscent());
        r.dispose();
    }

    // ------------------------------------------------------------------
    // Potion aktif (kiri bawah) dengan bar sisa waktu
    // ------------------------------------------------------------------

    private double potionDuration(PotionType type) {
        return switch (type) {
            case FREEZE -> 5.0;
            case FRENZY -> 10.0;
            case DOUBLE_POINTS -> 15.0;
        };
    }

    private void drawActivePotions(Graphics2D g) {
        int x = 18, y = 648;
        for (PotionType type : PotionType.values()) {
            if (!gameSession.getPotionSystem().isActive(type)) continue;
            double remaining = gameSession.getPotionSystem().getRemainingTime(type);
            Color color = getPotionColor(type);
            int w = 176, h = 56;

            drawCard(g, x, y, w, h, color);
            drawBadge(g, x + 8, y + 8, 40, new Color(255, 255, 255));
            drawPotionIcon(g, x + 28, y + 30, 22, type);
            drawText(g, getPotionName(type), x + 56, y + 23, 14, color.darker());
            drawText(g, String.format("%.1fs", remaining), x + w - 50, y + 23, 14, INK);

            double ratio = Math.max(0, Math.min(1, remaining / potionDuration(type)));
            int bx = x + 56, by = y + 33, bw = w - 70, bh = 10;
            g.setColor(new Color(83, 69, 105, 35));
            g.fillRoundRect(bx, by, bw, bh, bh, bh);
            g.setColor(color);
            g.fillRoundRect(bx, by, Math.max(bh, (int) (bw * ratio)), bh, bh, bh);
            g.setColor(new Color(255, 255, 255, 120));
            g.fillRoundRect(bx + 3, by + 2, Math.max(2, (int) (bw * ratio) - 6), 3, 3, 3);
            x += w + 10;
        }
    }

    // ------------------------------------------------------------------
    // Ikon botol (dipakai juga untuk potion di playfield)
    // ------------------------------------------------------------------

    /** Shared bottle illustration used by inventory and flying potion pickups. */
    public static void drawPotionIcon(Graphics2D g, int cx, int cy, int size, PotionType type) {
        Graphics2D p = (Graphics2D) g.create();
        p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double scale = Math.max(.5, size / 38.0);
        p.translate(cx, cy);
        p.scale(scale, scale);
        Color liquid = getPotionColor(type);

        // Soft glow and bottle shadow
        p.setColor(new Color(liquid.getRed(), liquid.getGreen(), liquid.getBlue(), 48));
        p.fillOval(-19, -18, 38, 40);
        p.setColor(new Color(73,65,89,55));
        p.fillOval(-13, 13, 27, 8);

        // Neck and cork
        p.setColor(new Color(225,239,244));
        p.fillRoundRect(-6, -22, 12, 13, 5, 5);
        p.setColor(new Color(180,139,99));
        p.fillRoundRect(-7, -27, 14, 7, 3, 3);

        // Glass silhouette with a rounded shoulder
        Path2D bottle = new Path2D.Double();
        bottle.moveTo(-6,-12); bottle.lineTo(-12,-5); bottle.quadTo(-16,0,-15,8);
        bottle.quadTo(-14,19,-7,20); bottle.lineTo(7,20);
        bottle.quadTo(14,19,15,8); bottle.quadTo(16,0,12,-5);
        bottle.lineTo(6,-12); bottle.closePath();
        p.setColor(new Color(248,253,255,238));
        p.fill(bottle);
        p.setColor(liquid);
        p.fillRoundRect(-11, 3, 22, 14, 7, 7);
        p.setColor(new Color(255,255,255,220));
        p.setStroke(new BasicStroke(1.5f));
        p.draw(bottle);
        p.setColor(new Color(255,255,255,195));
        p.fillRoundRect(-9,-5,4,14,4,4);

        // Potion-specific ornament
        p.setColor(Color.WHITE);
        p.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (type) {
            case FREEZE -> {
                p.drawLine(0,3,0,15); p.drawLine(-5,6,5,12); p.drawLine(5,6,-5,12);
                p.drawLine(-2,4,0,2); p.drawLine(2,4,0,2);
                p.drawLine(-2,14,0,16); p.drawLine(2,14,0,16);
            }
            case FRENZY -> {
                Path2D flame = new Path2D.Double();
                flame.moveTo(0,15); flame.curveTo(-8,9,-1,6,-2,1);
                flame.curveTo(5,5,8,9,5,13); flame.quadTo(3,17,0,15);
                p.fill(flame);
            }
            case DOUBLE_POINTS -> {
                p.setFont(new Font(FONT,Font.BOLD,13));
                FontMetrics fm = p.getFontMetrics();
                p.drawString("2",-fm.stringWidth("2")/2,14);
                p.fillOval(7,1,3,3);
            }
        }
        p.dispose();
    }

    // ------------------------------------------------------------------
    // Helper gambar
    // ------------------------------------------------------------------

    /** Kartu bulat dengan bayangan, isi krem, dan border berwarna + highlight putih. */
    private void drawCard(Graphics2D g, int x, int y, int w, int h, Color accent) {
        int arc = Math.min(h, 34);
        g.setColor(new Color(83, 69, 105, 45));
        g.fillRoundRect(x + 2, y + 5, w, h, arc, arc);
        g.setColor(CARD_FILL);
        g.fillRoundRect(x, y, w, h, arc, arc);
        g.setColor(new Color(255, 255, 255, 140));
        g.fillRoundRect(x + 8, y + 4, w - 16, Math.max(6, h / 6), arc, arc);
        g.setColor(accent);
        g.setStroke(new BasicStroke(3f));
        g.drawRoundRect(x + 1, y + 1, w - 2, h - 2, arc, arc);
    }

    private void drawBadge(Graphics2D g, int x, int y, int size, Color color) {
        g.setColor(new Color(83, 69, 105, 40));
        g.fillOval(x + 1, y + 3, size, size);
        g.setColor(color);
        g.fillOval(x, y, size, size);
        g.setColor(new Color(255, 255, 255, 200));
        g.setStroke(new BasicStroke(2f));
        g.drawOval(x + 1, y + 1, size - 2, size - 2);
    }

    private void drawLabel(Graphics2D g, String text, int x, int y, Color color) {
        g.setFont(new Font(FONT, Font.BOLD, 13));
        g.setColor(color);
        g.drawString(text, x, y);
    }

    private void drawText(Graphics2D g, String text, int x, int y, int size, Color color) {
        g.setFont(new Font(FONT, Font.BOLD, size));
        g.setColor(new Color(83, 69, 105, 45));
        g.drawString(text, x + 1, y + 2);
        g.setColor(color);
        g.drawString(text, x, y);
    }

    public static Color getPotionColor(PotionType type) {
        return switch (type) {
            case FREEZE -> new Color(100,190,239);
            case FRENZY -> new Color(244,133,104);
            case DOUBLE_POINTS -> new Color(246,195,75);
        };
    }

    private String getPotionName(PotionType type) {
        return switch (type) {
            case FREEZE -> "FREEZE";
            case FRENZY -> "FRENZY";
            case DOUBLE_POINTS -> "DOUBLE";
        };
    }
}
