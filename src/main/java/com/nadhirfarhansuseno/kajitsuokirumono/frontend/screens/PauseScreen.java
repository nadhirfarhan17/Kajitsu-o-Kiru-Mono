package com.nadhirfarhansuseno.kajitsuokirumono.frontend.screens;

import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.Button;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameConfig;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

public class PauseScreen implements Screen {

    private static final Color OVERLAY_COLOR =
            new Color(15, 20, 35, 185);

    private static final Color TITLE_COLOR =
            new Color(255, 190, 75);

    private static final Color TEXT_COLOR = Color.WHITE;

    private static final Color HINT_COLOR =
            new Color(185, 198, 215);

    private static final Font TITLE_FONT =
            new Font("SansSerif", Font.BOLD, 56);

    private static final Font SUBTITLE_FONT =
            new Font("SansSerif", Font.PLAIN, 20);

    private static final Font HINT_FONT =
            new Font("SansSerif", Font.PLAIN, 16);

    private final ScreenManager screenManager;
    private final GameScreen gameScreen;

    private final List<Button> buttons = new ArrayList<>();

    public PauseScreen(
            ScreenManager screenManager,
            GameScreen gameScreen
    ) {
        this.screenManager = screenManager;
        this.gameScreen = gameScreen;

        createButtons();
    }

    private void createButtons() {
        int buttonWidth = 280;
        int buttonHeight = 50;
        int centerX = (GameConfig.VIRTUAL_WIDTH - buttonWidth) / 2;

        buttons.add(new Button(
                centerX, 350, buttonWidth, buttonHeight,
                "RESUME",
                this::resume
        ));

        buttons.add(new Button(
                centerX, 410, buttonWidth, buttonHeight,
                "RESTART",
                () -> {
                    screenManager.getCoinManager()
                            .resetCurrentCoins();

                    screenManager.setScreen(
                            new GameScreen(
                                    screenManager,
                                    screenManager.getKeyboardInput()
                            )
                    );
                }
        ));

        buttons.add(new Button(
                centerX, 470, buttonWidth, buttonHeight,
                "MAIN MENU",
                () -> {
                    screenManager.getCoinManager()
                            .resetCurrentCoins();

                    screenManager.setScreen(
                            new MainMenuScreen(screenManager)
                    );
                }
        ));
    }

    private void resume() {
        screenManager.setScreen(gameScreen);
    }

    @Override
    public void update(double deltaTime) {
    }

    @Override
    public void render(Graphics2D g2d) {
        // Gambar game yang sedang berhenti sebagai latar belakang,
        // lalu redupkan dengan overlay.
        gameScreen.render(g2d);

        Graphics2D graphics =
                (Graphics2D) g2d.create();

        graphics.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        graphics.setColor(OVERLAY_COLOR);
        graphics.fillRect(
                0,
                0,
                GameConfig.VIRTUAL_WIDTH,
                GameConfig.VIRTUAL_HEIGHT
        );

        drawCenteredText(graphics, "PAUSED", TITLE_FONT, TITLE_COLOR, 270);
        drawCenteredText(
                graphics,
                "Game is currently paused",
                SUBTITLE_FONT,
                TEXT_COLOR,
                310
        );

        for (Button button : buttons) {
            button.render(graphics);
        }

        drawCenteredText(
                graphics,
                "Press ESC to resume",
                HINT_FONT,
                HINT_COLOR,
                560
        );

        graphics.dispose();
    }

    private void drawCenteredText(
            Graphics2D g2d,
            String text,
            Font font,
            Color color,
            int y
    ) {
        g2d.setFont(font);
        g2d.setColor(color);

        int textWidth = g2d.getFontMetrics().stringWidth(text);

        g2d.drawString(
                text,
                (GameConfig.VIRTUAL_WIDTH - textWidth) / 2,
                y
        );
    }

    @Override
    public void onMouseMoved(int mouseX, int mouseY) {
        for (Button button : buttons) {
            button.updateHover(mouseX, mouseY);
        }
    }

    @Override
    public void onMouseClicked(int mouseX, int mouseY) {
        for (Button button : buttons) {
            button.onClick(mouseX, mouseY);
        }
    }

    @Override
    public void onEscapePressed() {
        resume();
    }
}