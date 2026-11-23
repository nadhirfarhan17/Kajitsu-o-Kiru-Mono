package com.nadhirfarhansuseno.kajitsuokirumono.frontend.window;

import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameConfig;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class GameFrame extends JFrame {

    private static final String TOGGLE_MAXIMIZE_ACTION = "toggleMaximize";

    public GameFrame() {
        initializeWindow();
        registerMaximizeShortcut();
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

    /**
     * F11 untuk maximize / restore window.
     * Tampilan tetap proporsional karena CoordinateScaler melakukan letterbox.
     */
    private void registerMaximizeShortcut() {
        getRootPane()
                .getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(
                        KeyStroke.getKeyStroke(KeyEvent.VK_F11, 0),
                        TOGGLE_MAXIMIZE_ACTION
                );

        getRootPane()
                .getActionMap()
                .put(TOGGLE_MAXIMIZE_ACTION, new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        boolean maximized =
                                (getExtendedState() & MAXIMIZED_BOTH) != 0;

                        setExtendedState(
                                maximized ? NORMAL : MAXIMIZED_BOTH
                        );
                    }
                });
    }

    /**
     * Sesuaikan ukuran window dengan area kerja layar (layar dikurangi taskbar),
     * pertahankan rasio 16:9, lalu taruh di tengah area kerja tersebut.
     *
     * Panggil SETELAH pack() dan SEBELUM setVisible(true).
     */
    public void fitToScreen() {
        GraphicsConfiguration configuration = getGraphicsConfiguration();

        Rectangle screen = configuration.getBounds();
        Insets screenInsets =
                Toolkit.getDefaultToolkit().getScreenInsets(configuration);

        Rectangle usable = new Rectangle(
                screen.x + screenInsets.left,
                screen.y + screenInsets.top,
                screen.width - screenInsets.left - screenInsets.right,
                screen.height - screenInsets.top - screenInsets.bottom
        );

        Insets frameInsets = getInsets();

        int decorationWidth = frameInsets.left + frameInsets.right;
        int decorationHeight = frameInsets.top + frameInsets.bottom;

        double scale = Math.min(
                (usable.width - decorationWidth)
                        / (double) GameConfig.VIRTUAL_WIDTH,
                (usable.height - decorationHeight)
                        / (double) GameConfig.VIRTUAL_HEIGHT
        );

        // Hanya mengecilkan window. Tidak pernah membesarkan di atas 1280x720.
        if (scale < 1.0) {
            setSize(
                    (int) (GameConfig.VIRTUAL_WIDTH * scale) + decorationWidth,
                    (int) (GameConfig.VIRTUAL_HEIGHT * scale) + decorationHeight
            );
        }

        // Center di area kerja, bukan di seluruh layar,
        // supaya bagian bawah tidak tertutup taskbar.
        setLocation(
                usable.x + (usable.width - getWidth()) / 2,
                usable.y + (usable.height - getHeight()) / 2
        );
    }
}