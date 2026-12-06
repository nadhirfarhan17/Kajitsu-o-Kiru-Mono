package com.nadhirfarhansuseno.kajitsuokirumono.frontend.screens;

import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameConfig;

import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.Button;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.CuteUI;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.AnimatedBackground;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GameOverScreen implements Screen {
    private final AnimatedBackground background = new AnimatedBackground();

    private final ScreenManager screenManager;
    private final int finalScore;
    private final int coinsEarned;
    private final boolean newRecord;
    private final List<Button> buttons = new ArrayList<>();

    public GameOverScreen(ScreenManager screenManager, int finalScore, int coinsEarned) {
        this(screenManager, finalScore, coinsEarned, false);
    }

    public GameOverScreen(ScreenManager screenManager, int finalScore, int coinsEarned, boolean newRecord) {
        this.screenManager = screenManager;
        this.finalScore = finalScore;
        this.coinsEarned = coinsEarned;
        this.newRecord = newRecord;
        createButtons();
    }

    private void createButtons() {
        int width = 250;
        int x = (GameConfig.VIRTUAL_WIDTH - width) / 2;
        buttons.add(new Button(x, 535, width, 52, "PLAY AGAIN", () ->
                screenManager.setScreen(new GameScreen(screenManager, screenManager.getKeyboardInput()))));
        buttons.add(new Button(x, 598, width, 48, "MAIN MENU", () ->
                screenManager.setScreen(new MainMenuScreen(screenManager))));
    }

    @Override
    public void update(double deltaTime) {
        background.update(deltaTime);
    }

    @Override
    public void render(Graphics2D g2d) {
        Graphics2D g = (Graphics2D) g2d.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        background.render(g);
        CuteUI.drawPanel(g, 340, 48, 600, 640);
        CuteUI.drawTitle(g, "GAME OVER!", 145, new Color(255, 105, 145), 55);
        CuteUI.drawCentered(g, "Aww, that was a juicy adventure!", new Font("SansSerif", Font.BOLD, 18),
                new Color(145, 119, 153), 640, 181);

        CuteUI.drawFruit(g, 390, 112, 0.48, new Color(255, 185, 75));
        CuteUI.drawFruit(g, 810, 112, 0.48, new Color(255, 112, 143));

        CuteUI.drawCentered(g, "YOUR FRUITY SCORE", new Font("SansSerif", Font.BOLD, 17),
                new Color(160, 128, 166), 640, 238);
        drawResultCard(g, 390, 270, 225, 112, "FINAL SCORE", String.valueOf(finalScore),
                new Color(115, 190, 245), new Color(232, 247, 255));
        drawResultCard(g, 665, 270, 225, 112, "COINS EARNED", String.valueOf(coinsEarned),
                new Color(255, 183, 72), new Color(255, 246, 218));

        g.setColor(new Color(255, 225, 237));
        g.fillRoundRect(420, 414, 440, 66, 28, 28);
        g.setColor(new Color(255, 160, 190));
        g.setStroke(new BasicStroke(2.5f));
        g.drawRoundRect(420, 414, 440, 66, 28, 28);
        String ribbon = newRecord
                ? "NEW BEST SCORE!"
                : "Best score: " + screenManager.getHighScore();
        CuteUI.drawCentered(g, ribbon, new Font("SansSerif", Font.BOLD, 21),
                new Color(221, 91, 137), 640, 454);

        for (Button button : buttons) button.render(g);
        g.dispose();
    }

    private void drawResultCard(Graphics2D g, int x, int y, int w, int h,
                                String label, String value, Color accent, Color pale) {
        CuteUI.drawCard(g, x, y, w, h, accent);
        g.setColor(pale);
        g.fillRoundRect(x + 12, y + 12, w - 24, h - 24, 18, 18);
        CuteUI.drawCentered(g, label, new Font("SansSerif", Font.BOLD, 14),
                new Color(145, 119, 153), x + w / 2, y + 43);
        CuteUI.drawCentered(g, value, new Font("SansSerif", Font.BOLD, 34),
                accent.darker(), x + w / 2, y + 82);
    }

    @Override
    public void onMouseMoved(int mouseX, int mouseY) {
        for (Button button : buttons) button.updateHover(mouseX, mouseY);
    }

    @Override
    public void onMouseClicked(int mouseX, int mouseY) {
        for (Button button : buttons) button.onClick(mouseX, mouseY);
    }
}
