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
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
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

    private static final int CLICK_TOLERANCE = 12;

    private void registerMouseEvents() {
        MouseAdapter adapter = new MouseAdapter() {

            private int pressX;
            private int pressY;
            private boolean pressedOnLeft;

            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();

                if (e.getButton() != MouseEvent.BUTTON1) {
                    return;
                }

                updateCoordinates();
                pressX = toVirtualX(e.getX());
                pressY = toVirtualY(e.getY());
                pressedOnLeft = true;

                mouseInput.press(pressX, pressY);
                screenManager.onMousePressed(pressX, pressY);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (e.getButton() != MouseEvent.BUTTON1) {
                    return;
                }

                updateCoordinates();
                int x = toVirtualX(e.getX());
                int y = toVirtualY(e.getY());

                mouseInput.release(x, y);
                screenManager.onMouseReleased(x, y);

                boolean isClick = pressedOnLeft
                        && Math.abs(x - pressX) <= CLICK_TOLERANCE
                        && Math.abs(y - pressY) <= CLICK_TOLERANCE;

                pressedOnLeft = false;

                if (isClick) {
                    screenManager.onMouseClicked(x, y);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                handleMove(e);
                screenManager.onMouseMoved(
                        toVirtualX(e.getX()),
                        toVirtualY(e.getY())
                );
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                handleMove(e);
                screenManager.onMouseDragged(
                        toVirtualX(e.getX()),
                        toVirtualY(e.getY())
                );
            }

            private void handleMove(MouseEvent e) {
                updateCoordinates();
                mouseInput.move(
                        toVirtualX(e.getX()),
                        toVirtualY(e.getY())
                );
            }
        };

        addMouseListener(adapter);
        addMouseMotionListener(adapter);

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                mouseInput.cancelPress();
                screenManager.onFocusLost();
            }
        });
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

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2d.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);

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

}
