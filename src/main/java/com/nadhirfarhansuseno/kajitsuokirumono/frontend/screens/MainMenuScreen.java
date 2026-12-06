package com.nadhirfarhansuseno.kajitsuokirumono.frontend.screens;

import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameConfig;

import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.AnimatedBackground;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.Button;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainMenuScreen implements Screen {
    private final ScreenManager screenManager;
    private final List<Button> buttons = new ArrayList<>();
    private final AnimatedBackground background = new AnimatedBackground();

    public MainMenuScreen(ScreenManager screenManager) {
        this.screenManager = screenManager;
        createButtons();
    }

    private void createButtons() {
        int x = 500, width = 280, height = 48;
        buttons.add(new Button(x, 360, width, height, "PLAY", () ->
                screenManager.setScreen(new GameScreen(screenManager, screenManager.getKeyboardInput()))));
        buttons.add(new Button(x, 414, width, height, "SHOP", () ->
                screenManager.setScreen(new ShopScreen(screenManager))));
        buttons.add(new Button(x, 468, width, height, "HIGH SCORE", () ->
                screenManager.setScreen(new HighScoreScreen(screenManager))));
        buttons.add(new Button(x, 522, width, height, "HOW TO PLAY", () ->
                screenManager.setScreen(new HowToPlayScreen(screenManager))));
        buttons.add(new Button(x, 576, width, height, "SETTINGS", () ->
                screenManager.setScreen(new SettingsScreen(screenManager))));
    }

    @Override
    public void update(double deltaTime) {
        background.update(deltaTime);
    }

    @Override
    public void render(Graphics2D g2d) {
        Graphics2D g = (Graphics2D) g2d.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        background.render(g);
        drawTitle(g);
        for (Button button : buttons) button.render(g);
        g.dispose();
    }

    private void drawTitle(Graphics2D g) {
        String title = "Kajitsu o Kiru Mono";
        g.setFont(new Font("Trebuchet MS", Font.BOLD, 64));
        FontMetrics fm = g.getFontMetrics();
        int x = (GameConfig.VIRTUAL_WIDTH - fm.stringWidth(title)) / 2;
        Shape titleShape = g.getFont().createGlyphVector(g.getFontRenderContext(), title)
                .getOutline(x, 215);

        Graphics2D shadow = (Graphics2D) g.create();
        shadow.translate(0, 7);
        shadow.setColor(new Color(91, 64, 112, 95));
        shadow.fill(titleShape);
        shadow.dispose();

        g.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(255, 255, 245));
        g.draw(titleShape);
        g.setPaint(new GradientPaint(x, 150, new Color(255, 83, 135),
                x + fm.stringWidth(title), 220, new Color(255, 171, 54)));
        g.fill(titleShape);

        String subtitle = "THE HAPPY FRUIT-SLICING ADVENTURE";
        g.setFont(new Font("Trebuchet MS", Font.BOLD, 19));
        g.setColor(new Color(255, 255, 255, 245));
        g.drawString(subtitle, (GameConfig.VIRTUAL_WIDTH - g.getFontMetrics().stringWidth(subtitle)) / 2, 260);

        String tagline = "SLICE  •  SCORE  •  COLLECT!";
        g.setFont(new Font("Trebuchet MS", Font.BOLD, 16));
        g.setColor(new Color(255, 250, 220));
        g.drawString(tagline, (GameConfig.VIRTUAL_WIDTH - g.getFontMetrics().stringWidth(tagline)) / 2, 294);

        g.setColor(new Color(255, 255, 255, 82));
        g.fillRoundRect(455, 330, 370, 315, 58, 58);
        g.setColor(new Color(255, 255, 255, 135));
        g.setStroke(new BasicStroke(3f));
        g.drawRoundRect(455, 330, 370, 315, 58, 58);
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
