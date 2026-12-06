package com.nadhirfarhansuseno.kajitsuokirumono.frontend.screens;

import com.nadhirfarhansuseno.kajitsuokirumono.backend.service.SettingsService;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.audio.GameAudio;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.AnimatedBackground;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.Button;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.CuteUI;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

public class SettingsScreen implements Screen {

    private static final int MUSIC = 0;
    private static final int SFX = 1;

    private static final int CARD_X = 365;
    private static final int CARD_W = 550;
    private static final int CARD_H = 125;
    private static final int[] CARD_Y = {275, 425};

    private static final int BAR_X = 670;
    private static final int BAR_W = 210;
    private static final int BAR_H = 13;
    private static final int BAR_OFFSET_Y = 72;

    private final AnimatedBackground background = new AnimatedBackground();
    private final SettingsService settings;
    private final Button backButton;

    private final int[] volume = new int[2];
    private final int[] lastAudible = {35, 70};

    private int dragging = -1;

    public SettingsScreen(ScreenManager screenManager) {
        this.settings = screenManager.getBackend().settings();

        volume[MUSIC] = settings.getMusicVolume();
        volume[SFX] = settings.getSfxVolume();

        if (volume[MUSIC] > 0) lastAudible[MUSIC] = volume[MUSIC];
        if (volume[SFX] > 0) lastAudible[SFX] = volume[SFX];

        backButton = new Button(40, 40, 160, 54, "BACK",
                () -> screenManager.setScreen(new MainMenuScreen(screenManager)));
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
        CuteUI.drawPanel(g, 285, 105, 710, 525);
        CuteUI.drawTitle(g, "SETTINGS", 190, new Color(255, 116, 157), 58);
        CuteUI.drawCentered(g, "Drag the sliders. Tap an icon to mute!", new Font("SansSerif", Font.BOLD, 18),
                new Color(145, 119, 153), 640, 225);

        drawOptionCard(g, MUSIC, "\u266B", "BACKGROUND MUSIC", "BGM Volume: ",
                new Color(255, 164, 190), new Color(255, 116, 157));
        drawOptionCard(g, SFX, "\u266A", "SOUND EFFECTS", "SFX Volume: ",
                new Color(145, 220, 194), new Color(63, 174, 139));

        backButton.render(g);
        g.dispose();
    }

    private void drawOptionCard(Graphics2D g, int index, String symbol, String title,
                                String label, Color pastel, Color accent) {
        int x = CARD_X;
        int y = CARD_Y[index];

        CuteUI.drawCard(g, x, y, CARD_W, CARD_H, pastel);

        boolean muted = volume[index] == 0;
        g.setColor(muted ? new Color(226, 215, 228) : pastel);
        g.fillRoundRect(x + 20, y + 22, 76, 76, 22, 22);
        g.setFont(new Font("SansSerif", Font.BOLD, 43));
        g.setColor(muted ? new Color(160, 150, 168) : accent);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(symbol, x + 58 - fm.stringWidth(symbol) / 2, y + 77);

        if (muted) {
            g.setColor(new Color(221, 70, 90));
            g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(x + 32, y + 86, x + 84, y + 34);
        }

        g.setFont(new Font("SansSerif", Font.BOLD, 21));
        g.setColor(CuteUI.INK);
        g.drawString(title, x + 120, y + 48);

        g.setFont(new Font("SansSerif", Font.PLAIN, 17));
        g.setColor(new Color(145, 126, 157));
        g.drawString(label + volume[index] + "%", x + 120, y + 78);

        drawSlider(g, BAR_X, y + BAR_OFFSET_Y, volume[index], accent);
    }

    private void drawSlider(Graphics2D g, int x, int y, int percent, Color accent) {
        g.setColor(new Color(226, 215, 228));
        g.fillRoundRect(x, y, BAR_W, BAR_H, BAR_H, BAR_H);

        int filled = (int) (BAR_W * percent / 100.0);
        g.setColor(accent);
        g.fillRoundRect(x, y, Math.max(BAR_H, filled), BAR_H, BAR_H, BAR_H);

        int knobX = x + filled - 13;
        g.setColor(Color.WHITE);
        g.fillOval(knobX, y - 7, 27, 27);
        g.setColor(accent.darker());
        g.setStroke(new BasicStroke(2f));
        g.drawOval(knobX, y - 7, 27, 27);
    }

    private Rectangle sliderArea(int index) {
        return new Rectangle(BAR_X - 16, CARD_Y[index] + BAR_OFFSET_Y - 16, BAR_W + 32, 46);
    }

    private Rectangle iconArea(int index) {
        return new Rectangle(CARD_X + 20, CARD_Y[index] + 22, 76, 76);
    }

    private void applyVolume(int index) {
        if (index == MUSIC) {
            GameAudio.setMusicVolume(volume[MUSIC]);
        } else {
            GameAudio.setSfxVolume(volume[SFX]);
        }

        if (volume[index] > 0) {
            lastAudible[index] = volume[index];
        }
    }

    private void setFromMouse(int index, int mouseX) {
        double ratio = (mouseX - BAR_X) / (double) BAR_W;
        volume[index] = Math.max(0, Math.min(100, (int) Math.round(ratio * 100)));
        applyVolume(index);
    }

    private void persist() {
        settings.setVolumes(volume[SFX], volume[MUSIC]);
    }

    @Override
    public void onMousePressed(int mouseX, int mouseY) {
        for (int i = 0; i < 2; i++) {
            if (sliderArea(i).contains(mouseX, mouseY)) {
                dragging = i;
                setFromMouse(i, mouseX);
                return;
            }
        }
    }

    @Override
    public void onMouseDragged(int mouseX, int mouseY) {
        if (dragging >= 0) {
            setFromMouse(dragging, mouseX);
        }
    }

    @Override
    public void onMouseReleased(int mouseX, int mouseY) {
        if (dragging < 0) {
            return;
        }

        int finished = dragging;
        dragging = -1;

        persist();

        if (finished == SFX) {
            GameAudio.play(GameAudio.Sfx.SLICE);
        }
    }

    @Override
    public void onMouseMoved(int mouseX, int mouseY) {
        backButton.updateHover(mouseX, mouseY);
    }

    @Override
    public void onMouseClicked(int mouseX, int mouseY) {
        for (int i = 0; i < 2; i++) {
            if (iconArea(i).contains(mouseX, mouseY)) {
                volume[i] = volume[i] > 0 ? 0 : lastAudible[i];
                applyVolume(i);
                persist();
                GameAudio.play(GameAudio.Sfx.CLICK);
                return;
            }
        }

        backButton.onClick(mouseX, mouseY);
    }
}
