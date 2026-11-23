package com.nadhirfarhansuseno.kajitsuokirumono.frontend.hud;

import com.nadhirfarhansuseno.kajitsuokirumono.core.engine.GameSession;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.enums.PotionType;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameConfig;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

public class GameHUD {

    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color DIM_TEXT_COLOR = new Color(150, 160, 178);
    private static final Color ACCENT_COLOR = new Color(255, 190, 75);

    // Font dibuat sekali, bukan setiap frame.
    private static final Font SCORE_FONT = new Font("SansSerif", Font.BOLD, 26);
    private static final Font INFO_FONT = new Font("SansSerif", Font.BOLD, 22);
    private static final Font COINS_FONT = new Font("SansSerif", Font.BOLD, 24);
    private static final Font POTION_FONT = new Font("SansSerif", Font.BOLD, 18);

    private static final int LEFT_MARGIN = 40;
    private static final int RIGHT_MARGIN = GameConfig.VIRTUAL_WIDTH - 40;

    private static final int POTION_ICON_SIZE = 25;
    private static final int POTION_ICON_GAP = 10;
    private static final int POTION_ROW_HEIGHT = 45;

    private final GameSession gameSession;

    public GameHUD(GameSession gameSession) {
        this.gameSession = gameSession;
    }

    public void render(Graphics2D g2d) {
        drawScore(g2d);
        drawLives(g2d);
        drawTime(g2d);
        drawCoins(g2d);
        drawPotionInventory(g2d);
        drawActivePotions(g2d);
    }

    private void drawScore(Graphics2D g2d) {
        g2d.setFont(SCORE_FONT);
        g2d.setColor(TEXT_COLOR);

        g2d.drawString(
                "SCORE: " + gameSession.getScoreManager().getScore(),
                LEFT_MARGIN,
                50
        );
    }

    private void drawLives(Graphics2D g2d) {
        g2d.setFont(INFO_FONT);
        g2d.setColor(TEXT_COLOR);

        g2d.drawString(
                "LIVES: " + gameSession.getLives(),
                LEFT_MARGIN,
                85
        );
    }

    private void drawTime(Graphics2D g2d) {
        int totalSeconds = (int) gameSession.getElapsedTime();

        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;

        g2d.setFont(INFO_FONT);
        g2d.setColor(TEXT_COLOR);

        g2d.drawString(
                String.format("TIME: %02d:%02d", minutes, seconds),
                LEFT_MARGIN,
                120
        );
    }

    private void drawCoins(Graphics2D g2d) {
        g2d.setFont(COINS_FONT);
        g2d.setColor(ACCENT_COLOR);

        drawRightAligned(
                g2d,
                "COINS: " + gameSession.getCoinManager().getCurrentCoins(),
                RIGHT_MARGIN,
                50
        );
    }

    private void drawPotionInventory(Graphics2D g2d) {
        g2d.setFont(POTION_FONT);

        FontMetrics metrics = g2d.getFontMetrics();

        PotionType[] types = PotionType.values();

              String[] labels = new String[types.length];
        int widestLabel = metrics.stringWidth("POTIONS");

        for (int i = 0; i < types.length; i++) {
            int count = gameSession
                    .getInventoryManager()
                    .getPotionCount(types[i]);

            labels[i] = "[" + getPotionKey(types[i]) + "] "
                    + getPotionName(types[i]) + ": " + count;

            widestLabel = Math.max(
                    widestLabel,
                    metrics.stringWidth(labels[i])
            );
        }

        int textX = RIGHT_MARGIN - widestLabel;
        int iconX = textX - POTION_ICON_SIZE - POTION_ICON_GAP;

        int headerY = 120;
        int startY = 150;

        g2d.setColor(TEXT_COLOR);
        g2d.drawString("POTIONS", iconX, headerY);

        for (int i = 0; i < types.length; i++) {
            PotionType type = types[i];

            int count = gameSession
                    .getInventoryManager()
                    .getPotionCount(type);

            int rowY = startY + i * POTION_ROW_HEIGHT;

            g2d.setColor(getPotionColor(type));
            g2d.fillOval(iconX, rowY - 15, POTION_ICON_SIZE, POTION_ICON_SIZE);

            // Potion yang habis ditampilkan redup.
            g2d.setColor(count > 0 ? TEXT_COLOR : DIM_TEXT_COLOR);
            g2d.drawString(labels[i], textX, rowY + 5);
        }
    }

    private void drawActivePotions(Graphics2D g2d) {
        int y = 600;

        for (PotionType type : PotionType.values()) {
            if (!gameSession.getPotionSystem().isActive(type)) {
                continue;
            }

            double remainingTime = gameSession
                    .getPotionSystem()
                    .getRemainingTime(type);

            g2d.setFont(POTION_FONT);
            g2d.setColor(getPotionColor(type));

            g2d.drawString(
                    getPotionName(type) + ": "
                            + String.format("%.1f", remainingTime) + "s",
                    LEFT_MARGIN,
                    y
            );

            y += 30;
        }
    }

    private void drawRightAligned(
            Graphics2D g2d,
            String text,
            int rightX,
            int y
    ) {
        int width = g2d.getFontMetrics().stringWidth(text);

        g2d.drawString(text, rightX - width, y);
    }

    private Color getPotionColor(PotionType type) {
        return switch (type) {
            case FREEZE -> new Color(80, 190, 255);
            case FRENZY -> new Color(255, 90, 70);
            case DOUBLE_POINTS -> new Color(255, 210, 60);
        };
    }

    private String getPotionName(PotionType type) {
        return switch (type) {
            case FREEZE -> "FREEZE";
            case FRENZY -> "FRENZY";
            case DOUBLE_POINTS -> "DOUBLE POINTS";
        };
    }

       private String getPotionKey(PotionType type) {
        return switch (type) {
            case FREEZE -> "F";
            case FRENZY -> "G";
            case DOUBLE_POINTS -> "H";
        };
    }
}