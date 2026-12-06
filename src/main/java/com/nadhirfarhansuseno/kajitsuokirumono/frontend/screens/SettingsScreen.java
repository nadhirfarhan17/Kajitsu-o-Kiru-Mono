package com.nadhirfarhansuseno.kajitsuokirumono.frontend.screens;

import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.Button;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.CuteUI;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.AnimatedBackground;

import java.awt.*;

public class SettingsScreen implements Screen {
    private final AnimatedBackground background = new AnimatedBackground();

    private final Button backButton;

    public SettingsScreen(ScreenManager screenManager) {
        backButton = new Button(40, 40, 160, 54, "BACK",
                () -> screenManager.setScreen(new MainMenuScreen(screenManager)));
    }

    @Override public void update(double deltaTime) { background.update(deltaTime); }

    @Override
    public void render(Graphics2D g2d) {
        Graphics2D g = (Graphics2D) g2d.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        background.render(g);
        CuteUI.drawPanel(g, 285, 105, 710, 525);
        CuteUI.drawTitle(g, "SETTINGS", 190, new Color(255, 116, 157), 58);
        CuteUI.drawCentered(g, "Make your game feel just right!", new Font("SansSerif", Font.BOLD, 18),
                new Color(145, 119, 153), 640, 225);

        drawOptionCard(g, 365, 275, 550, 125, "♫", "BACKGROUND MUSIC",
                "BGM Volume: 100%", new Color(255, 164, 190), new Color(255, 116, 157));
        drawOptionCard(g, 365, 425, 550, 125, "♪", "SOUND EFFECTS",
                "SFX Volume: 100%", new Color(145, 220, 194), new Color(63, 174, 139));

        // Decorative volume bars matching the playful UI.
        drawVolumeBar(g, 690, 350, new Color(255, 137, 174));
        drawVolumeBar(g, 690, 500, new Color(89, 195, 158));

        backButton.render(g);
        g.dispose();
    }

    private void drawOptionCard(Graphics2D g, int x, int y, int w, int h,
                                String symbol, String title, String subtitle, Color pastel, Color accent) {
        CuteUI.drawCard(g, x, y, w, h, pastel);
        g.setColor(pastel);
        g.fillRoundRect(x + 20, y + 22, 76, 76, 22, 22);
        g.setFont(new Font("SansSerif", Font.BOLD, 43));
        g.setColor(accent);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(symbol, x + 58 - fm.stringWidth(symbol) / 2, y + 77);

        g.setFont(new Font("SansSerif", Font.BOLD, 21));
        g.setColor(CuteUI.INK);
        g.drawString(title, x + 120, y + 48);
        g.setFont(new Font("SansSerif", Font.PLAIN, 17));
        g.setColor(new Color(145, 126, 157));
        g.drawString(subtitle, x + 120, y + 78);
    }

    private void drawVolumeBar(Graphics2D g, int x, int y, Color accent) {
        g.setColor(new Color(226, 215, 228));
        g.fillRoundRect(x, y, 175, 13, 13, 13);
        g.setColor(accent);
        g.fillRoundRect(x, y, 175, 13, 13, 13);
        g.setColor(Color.WHITE);
        g.fillOval(x + 157, y - 7, 27, 27);
        g.setColor(accent.darker());
        g.setStroke(new BasicStroke(2f));
        g.drawOval(x + 157, y - 7, 27, 27);
    }

    @Override public void onMouseMoved(int mouseX, int mouseY) { backButton.updateHover(mouseX, mouseY); }
    @Override public void onMouseClicked(int mouseX, int mouseY) { backButton.onClick(mouseX, mouseY); }
}
