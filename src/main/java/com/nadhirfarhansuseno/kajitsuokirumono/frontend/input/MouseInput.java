package com.nadhirfarhansuseno.kajitsuokirumono.frontend.input;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class MouseInput {

    private static final int MAX_HOVER_POINTS = 50;

       private static final int MAX_MOVEMENT_POINTS = 200;

    private int mouseX;
    private int mouseY;

    private boolean mousePressed;
    private boolean mouseClicked;

    private final List<Point> movementPoints =
            new ArrayList<>();

    private final List<Point> hoverMovementPoints =
            new ArrayList<>();

    public synchronized void press(int x, int y) {
        mouseX = x;
        mouseY = y;

        mousePressed = true;
        mouseClicked = true;

        hoverMovementPoints.clear();

        // Titik awal tebasan.
        addMovementPoint(x, y);
    }

    public synchronized void move(int x, int y) {
        if (mouseX == x && mouseY == y) {
            return;
        }

        mouseX = x;
        mouseY = y;

        if (mousePressed) {
            addMovementPoint(x, y);
        } else {
            addHoverPoint(x, y);
        }
    }

    public synchronized void release(int x, int y) {
        mouseX = x;
        mouseY = y;

        mousePressed = false;
    }

    private void addMovementPoint(int x, int y) {
        movementPoints.add(new Point(x, y));

        while (movementPoints.size() > MAX_MOVEMENT_POINTS) {
            movementPoints.remove(0);
        }
    }

    private void addHoverPoint(int x, int y) {
        hoverMovementPoints.add(new Point(x, y));

        while (hoverMovementPoints.size() > MAX_HOVER_POINTS) {
            hoverMovementPoints.remove(0);
        }
    }

    public synchronized List<Point> consumeMovementPoints() {
        List<Point> points =
                new ArrayList<>(movementPoints);

        movementPoints.clear();

        return points;
    }

    public synchronized List<Point> consumeHoverMovementPoints() {
        List<Point> points =
                new ArrayList<>(hoverMovementPoints);

        hoverMovementPoints.clear();

        return points;
    }

    public synchronized int getMouseX() {
        return mouseX;
    }

    public synchronized int getMouseY() {
        return mouseY;
    }

    public synchronized boolean isMousePressed() {
        return mousePressed;
    }

    public synchronized boolean isMouseClicked() {
        return mouseClicked;
    }

    public synchronized void resetMouseClicked() {
        mouseClicked = false;
    }
}