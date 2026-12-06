package com.nadhirfarhansuseno.kajitsuokirumono.frontend.input;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class MouseInput {

    private static final int MAX_HOVER_POINTS = 50;
    private static final int MAX_STROKE_POINTS = 1024;

    private int mouseX;
    private int mouseY;

    private boolean mousePressed;
    private boolean newStroke;

    private final List<Point> strokePoints = new ArrayList<>();
    private final List<Point> hoverPoints = new ArrayList<>();

    public synchronized void press(int x, int y) {
        mouseX = x;
        mouseY = y;

        mousePressed = true;
        newStroke = true;

        hoverPoints.clear();
        addStrokePoint(x, y);
    }

    public synchronized void release(int x, int y) {
        mouseX = x;
        mouseY = y;

        if (mousePressed) {
            addStrokePoint(x, y);
        }

        mousePressed = false;
    }

    public synchronized void move(int x, int y) {
        boolean changed = mouseX != x || mouseY != y;

        mouseX = x;
        mouseY = y;

        if (!changed) {
            return;
        }

        if (mousePressed) {
            addStrokePoint(x, y);
        } else {
            hoverPoints.add(new Point(x, y));

            while (hoverPoints.size() > MAX_HOVER_POINTS) {
                hoverPoints.remove(0);
            }
        }
    }

    public synchronized void cancelPress() {
        mousePressed = false;
    }

    public synchronized void clearBuffers() {
        strokePoints.clear();
        hoverPoints.clear();
        newStroke = false;
    }

    private void addStrokePoint(int x, int y) {
        strokePoints.add(new Point(x, y));

        while (strokePoints.size() > MAX_STROKE_POINTS) {
            strokePoints.remove(0);
        }
    }

    public synchronized List<Point> consumeMovementPoints() {
        List<Point> points = new ArrayList<>(strokePoints);
        strokePoints.clear();
        return points;
    }

    public synchronized List<Point> consumeHoverMovementPoints() {
        List<Point> points = new ArrayList<>(hoverPoints);
        hoverPoints.clear();
        return points;
    }

    public synchronized boolean consumeNewStroke() {
        boolean value = newStroke;
        newStroke = false;
        return value;
    }

    public synchronized boolean isMousePressed() {
        return mousePressed;
    }
}
