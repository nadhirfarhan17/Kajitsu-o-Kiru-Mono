package com.nadhirfarhansuseno.kajitsuokirumono;

import com.nadhirfarhansuseno.kajitsuokirumono.core.engine.GameEngine;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.screens.MainMenuScreen;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.screens.ScreenManager;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.window.GameFrame;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.window.GamePanel;

import com.nadhirfarhansuseno.kajitsuokirumono.frontend.audio.GameAudio;

import javax.swing.SwingUtilities;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::initializeGame);
    }

    private static void initializeGame() {
        ScreenManager screenManager = new ScreenManager();

        GameAudio.init();
        GameAudio.setSfxVolume(screenManager.getBackend().settings().getSfxVolume());
        GameAudio.setMusicVolume(screenManager.getBackend().settings().getMusicVolume());
        GameAudio.startMusic();

        screenManager.setScreen(new MainMenuScreen(screenManager));

        GamePanel gamePanel = new GamePanel(screenManager);
        GameFrame gameFrame = new GameFrame();

        gameFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                screenManager.saveOnExit();
                GameAudio.shutdown();
            }
        });

        gameFrame.setContentPane(gamePanel);
        gameFrame.pack();
        gameFrame.setLocationRelativeTo(null);
        gameFrame.setVisible(true);
        gamePanel.requestFocusInWindow();

        GameEngine gameEngine = new GameEngine(gamePanel, screenManager);
        gameEngine.start();
    }
}
