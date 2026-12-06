package com.nadhirfarhansuseno.kajitsuokirumono.frontend.window;

import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameConfig;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.WindowConstants;
import java.awt.Dimension;
import java.awt.Image;
import java.io.IOException;
import java.io.InputStream;

public class GameFrame extends JFrame {

    private static final String ICON_PATH = "/assets/images/ui/app_icon.png";

    public GameFrame() {
        initializeWindow();
        loadWindowIcon();
    }

    private void initializeWindow() {
        setTitle(GameConfig.WINDOW_TITLE);

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        setSize(
                GameConfig.VIRTUAL_WIDTH,
                GameConfig.VIRTUAL_HEIGHT
        );

        setMinimumSize(
                new Dimension(
                        GameConfig.MIN_WIDTH,
                        GameConfig.MIN_HEIGHT
                )
        );

        setResizable(GameConfig.RESIZABLE);

        setLocationRelativeTo(null);
    }

    private void loadWindowIcon() {
        try (InputStream in = GameFrame.class.getResourceAsStream(ICON_PATH)) {
            if (in == null) {
                System.err.println("Icon tidak ditemukan: " + ICON_PATH);
                return;
            }
            Image icon = ImageIO.read(in);
            setIconImage(icon);
        } catch (IOException e) {
            System.err.println("Gagal memuat icon: " + e.getMessage());
        }
    }
}