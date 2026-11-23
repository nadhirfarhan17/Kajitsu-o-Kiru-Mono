package com.nadhirfarhansuseno.kajitsuokirumono.frontend.window;

import com.nadhirfarhansuseno.kajitsuokirumono.frontend.input.KeyboardInput;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.input.MouseInput;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.screens.ScreenManager;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.utils.CoordinateScaler;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameConfig;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GamePanel extends JPanel {

    private final ScreenManager screenManager;
    private final MouseInput mouseInput;
    private final KeyboardInput keyboardInput;
    private final CoordinateScaler coordinateScaler;

    public GamePanel(ScreenManager screenManager) {
        this.screenManager = screenManager;
        this.mouseInput = new MouseInput();
        this.keyboardInput = new KeyboardInput();
        this.coordinateScaler = new CoordinateScaler();

        this.screenManager.setKeyboardInput(keyboardInput);
        this.screenManager.setMouseInput(mouseInput);

        initializePanel();
        registerMouseEvents();
        registerKeyboardEvents();
    }

    private void initializePanel() {
        setPreferredSize(
                new Dimension(
                        GameConfig.VIRTUAL_WIDTH,
                        GameConfig.VIRTUAL_HEIGHT
                )
        );

        setBackground(Color.BLACK);

        setFocusable(true);
        setDoubleBuffered(true);
    }

    private void updateCoordinates() {
        coordinateScaler.update(
                getWidth(),
                getHeight()
        );
    }

    private int toVirtualX(int x) {
        return coordinateScaler.toVirtualX(x);
    }

    private int toVirtualY(int y) {
        return coordinateScaler.toVirtualY(y);
    }

    private void registerMouseEvents() {

        MouseAdapter adapter = new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() != MouseEvent.BUTTON1) {
                    return;
                }

                updateCoordinates();

                mouseInput.press(
                        toVirtualX(e.getX()),
                        toVirtualY(e.getY())
                );
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                updateCoordinates();

                int virtualX = toVirtualX(e.getX());
                int virtualY = toVirtualY(e.getY());

                if (e.getButton() == MouseEvent.BUTTON1) {
                    mouseInput.release(virtualX, virtualY);

                    screenManager.onMouseClicked(virtualX, virtualY);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                handleMove(e);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                handleMove(e);
            }

            private void handleMove(MouseEvent e) {
                updateCoordinates();

                int virtualX = toVirtualX(e.getX());
                int virtualY = toVirtualY(e.getY());

                mouseInput.move(virtualX, virtualY);
                screenManager.onMouseMoved(virtualX, virtualY);
            }
        };

        addMouseListener(adapter);
        addMouseMotionListener(adapter);
    }

    private void registerKeyboardEvents() {
        addKeyListener(keyboardInput);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        updateCoordinates();

        Graphics2D g2d = (Graphics2D) graphics.create();

        g2d.setColor(Color.BLACK);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        g2d.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );


        g2d.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );
        g2d.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );
        g2d.setRenderingHint(
                RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY
        );

        coordinateScaler.apply(g2d);

        screenManager.render(g2d);

        g2d.dispose();
    }

    public MouseInput getMouseInput() {
        return mouseInput;
    }

    public KeyboardInput getKeyboardInput() {
        return keyboardInput;
    }

    public CoordinateScaler getCoordinateScaler() {
        return coordinateScaler;
    }
}