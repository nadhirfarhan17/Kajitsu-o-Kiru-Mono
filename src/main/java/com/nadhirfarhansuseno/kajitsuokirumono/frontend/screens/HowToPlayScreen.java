package com.nadhirfarhansuseno.kajitsuokirumono.frontend.screens;

import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.Button;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.CuteUI;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.AnimatedBackground;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.hud.GameHUD;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.enums.PotionType;

import java.awt.*;

public class HowToPlayScreen implements Screen {
    private final AnimatedBackground background = new AnimatedBackground();

    private final Button backButton;

    private static final String[] INSTRUCTIONS = {
            "Move the mouse to guide your blade. Hold the left button and drag to slice!",
            "Slice fruits to earn points and coins. Chain slices quickly for COMBOS!",
            "You start with 3 lives. A missed fruit or a black bomb costs 1 life.",
            "Slice a red bomb and the game ends immediately. Watch out!",
            "Slice the pink hearts to get +1 life (maximum 5 lives).",
            "Slice potions to collect them. They wait in your potion pouch.",
            "Drink a potion:",
            "Visit the Shop to upgrade your abilities."
    };
    private static final Color[] ACCENTS = {
            new Color(255, 142, 173), new Color(255, 194, 91),
            new Color(255, 120, 130), new Color(220, 70, 70),
            new Color(255, 105, 150), new Color(177, 147, 235),
            new Color(111, 202, 246), new Color(104, 205, 166)
    };
    /** Index baris yang menampilkan tombol potion (keycap). */
    private static final int POTION_KEYS_ROW = 6;

    public HowToPlayScreen(ScreenManager screenManager) {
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
        CuteUI.drawPanel(g, 235, 82, 810, 590);
        CuteUI.drawTitle(g, "HOW TO PLAY", 158, new Color(255, 151, 91), 52);
        CuteUI.drawCentered(g, "A little guide for your fruity adventure!",
                new Font("SansSerif", Font.BOLD, 17), new Color(145, 119, 153), 640, 193);

        int startY = 210;
        int step = 55;
        int cardH = 46;
        for (int i = 0; i < INSTRUCTIONS.length; i++) {
            int y = startY + i * step;
            CuteUI.drawCard(g, 300, y, 680, cardH, new Color(238, 224, 235));
            g.setColor(ACCENTS[i]);
            g.fillOval(313, y + 4, 38, 38);
            g.setFont(new Font("SansSerif", Font.BOLD, 18));
            g.setColor(Color.WHITE);
            String number = String.valueOf(i + 1);
            g.drawString(number, 332 - g.getFontMetrics().stringWidth(number) / 2, y + 30);
            g.setFont(new Font("SansSerif", Font.BOLD, 15));
            g.setColor(CuteUI.INK);
            g.drawString(INSTRUCTIONS[i], 368, y + 29);
            if (i == POTION_KEYS_ROW) {
                int labelWidth = g.getFontMetrics().stringWidth(INSTRUCTIONS[i]);
                drawPotionKeys(g, 368 + labelWidth + 18, y, cardH);
            }
        }

        CuteUI.drawCentered(g, "Ready, set, SLICE!", new Font("SansSerif", Font.BOLD, 19),
                new Color(255, 116, 157), 640, 662);
        backButton.render(g);
        g.dispose();
    }

    private void drawPotionKeys(Graphics2D g, int x, int y, int cardH) {
        PotionType[] types = PotionType.values();
        String[] keys = {"F", "G", "H"};
        String[] names = {"Freeze", "Frenzy", "Double Points"};

        int cx = x;
        for (int i = 0; i < types.length; i++) {
            Color color = GameHUD.getPotionColor(types[i]);
            int kw = 32;
            int ky = y + (cardH - kw) / 2 - 1;

            g.setColor(new Color(83, 69, 105, 70));
            g.fillRoundRect(cx, ky + 3, kw, kw, 10, 10);
            g.setColor(Color.WHITE);
            g.fillRoundRect(cx, ky, kw, kw, 10, 10);
            g.setColor(color);
            g.setStroke(new BasicStroke(2.6f));
            g.drawRoundRect(cx + 1, ky + 1, kw - 2, kw - 2, 10, 10);
            g.setFont(new Font("SansSerif", Font.BOLD, 19));
            g.setColor(CuteUI.INK);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(keys[i], cx + (kw - fm.stringWidth(keys[i])) / 2,
                    ky + (kw - fm.getHeight()) / 2 + fm.getAscent());

            GameHUD.drawPotionIcon(g, cx + kw + 16, y + cardH / 2 + 2, 22, types[i]);

            g.setFont(new Font("SansSerif", Font.BOLD, 15));
            g.setColor(color.darker());
            g.drawString(names[i], cx + kw + 32, y + 29);
            cx += kw + 32 + g.getFontMetrics().stringWidth(names[i]) + 20;
        }
    }

    @Override public void onMouseMoved(int mouseX, int mouseY) { backButton.updateHover(mouseX, mouseY); }
    @Override public void onMouseClicked(int mouseX, int mouseY) { backButton.onClick(mouseX, mouseY); }
}
