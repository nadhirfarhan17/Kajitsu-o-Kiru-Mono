package com.nadhirfarhansuseno.kajitsuokirumono.frontend.screens;

import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.AnimatedBackground;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.Button;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.CuteUI;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class HighScoreScreen implements Screen {

    private final ScreenManager screenManager;
    private final Button backButton;
    private final AnimatedBackground background = new AnimatedBackground();
    private double time;

    public HighScoreScreen(ScreenManager screenManager) {
        this.screenManager = screenManager;
        backButton = new Button(
                40, 40, 160, 54,
                "BACK",
                () -> screenManager.setScreen(new MainMenuScreen(screenManager))
        );
    }

    @Override
    public void update(double deltaTime) {
        background.update(deltaTime);
        time += deltaTime;
    }

    @Override
    public void render(Graphics2D g2d) {
        Graphics2D g = (Graphics2D) g2d.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        background.render(g);

        CuteUI.drawPanel(g, 390, 130, 500, 460);
        CuteUI.drawTitle(g, "HIGH SCORE", 215, new Color(66, 151, 220), 52);

        int best = screenManager.getHighScore();

        // Bintang melayang di atas kartu skor
        double bob = Math.sin(time * 3.0) * 4;
        CuteUI.drawStar(g, 640, 290 + bob, 36, new Color(255, 211, 92), Color.WHITE);
        CuteUI.drawSparkle(g, 592, 276 - bob, 8, new Color(255, 190, 75));
        CuteUI.drawSparkle(g, 692, 300 + bob, 10, new Color(255, 126, 164));

        CuteUI.drawCard(g, 465, 345, 350, 140, new Color(115, 190, 245));
        g.setColor(new Color(232, 247, 255));
        g.fillRoundRect(477, 357, 326, 116, 18, 18);
        CuteUI.drawCentered(g, "BEST SCORE", new Font("SansSerif", Font.BOLD, 17),
                new Color(145, 119, 153), 640, 392);
        CuteUI.drawCentered(g, String.valueOf(best), new Font("SansSerif", Font.BOLD, 58),
                new Color(66, 140, 205), 640, 452);

        String message = best > 0
                ? "Can you beat it? Go slice some fruit!"
                : "No score yet. Play a round to set one!";
        CuteUI.drawCentered(g, message, new Font("SansSerif", Font.BOLD, 16),
                new Color(221, 91, 137), 640, 535);

        backButton.render(g);
        g.dispose();
    }

    @Override
    public void onMouseMoved(int mouseX, int mouseY) {
        backButton.updateHover(mouseX, mouseY);
    }

    @Override
    public void onMouseClicked(int mouseX, int mouseY) {
        backButton.onClick(mouseX, mouseY);
    }
}
