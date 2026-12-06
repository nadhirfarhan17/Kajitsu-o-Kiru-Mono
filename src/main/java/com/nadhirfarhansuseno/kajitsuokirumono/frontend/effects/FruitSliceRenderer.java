package com.nadhirfarhansuseno.kajitsuokirumono.frontend.effects;

import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.FruitSliceEvent;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class FruitSliceRenderer {

    private static final double DURATION = 0.55;

    private final List<SliceAnimation> animations = new ArrayList<>();

    public void addSlice(FruitSliceEvent event) {
        if (event == null) {
            return;
        }

        animations.add(new SliceAnimation(event));
    }

    public void update(double deltaTime) {
        Iterator<SliceAnimation> iterator = animations.iterator();

        while (iterator.hasNext()) {
            SliceAnimation animation = iterator.next();

            animation.elapsed += deltaTime;

            if (animation.elapsed >= DURATION) {
                iterator.remove();
            }
        }
    }

    public void render(Graphics2D g2d) {
        for (SliceAnimation animation : animations) {
            renderAnimation(g2d, animation);
        }
    }

    private void renderAnimation(
            Graphics2D g2d,
            SliceAnimation animation
    ) {
        double progress = Math.min(
                animation.elapsed / DURATION,
                1.0
        );

        double alpha = 1.0 - progress;

        double distance = animation.radius
                * 0.85
                * progress;

        double rotation = 0.65 * progress;

        double directionAngle = Math.atan2(
                animation.directionY,
                animation.directionX
        );

        drawHalf(
                g2d,
                animation,
                directionAngle,
                distance,
                rotation,
                alpha,
                1
        );

        drawHalf(
                g2d,
                animation,
                directionAngle,
                distance,
                rotation,
                alpha,
                -1
        );
    }

    private void drawHalf(
            Graphics2D original,
            SliceAnimation animation,
            double directionAngle,
            double distance,
            double rotation,
            double alpha,
            int side
    ) {
        Graphics2D g2d = (Graphics2D) original.create();

        try {
            g2d.setComposite(
                    AlphaComposite.getInstance(
                            AlphaComposite.SRC_OVER,
                            (float) Math.max(0, Math.min(1, alpha))
                    )
            );

            g2d.translate(animation.x, animation.y);

            g2d.rotate(directionAngle);

            g2d.translate(side * distance, 0);

            g2d.rotate(side * rotation);

            double radius = animation.radius;

            Ellipse2D circle = new Ellipse2D.Double(
                    -radius,
                    -radius,
                    radius * 2,
                    radius * 2
            );

            Rectangle2D halfRectangle;

            if (side > 0) {
                halfRectangle = new Rectangle2D.Double(
                        0,
                        -radius,
                        radius,
                        radius * 2
                );
            } else {
                halfRectangle = new Rectangle2D.Double(
                        -radius,
                        -radius,
                        radius,
                        radius * 2
                );
            }

            Area halfShape = new Area(circle);
            halfShape.intersect(new Area(halfRectangle));

            g2d.clip(halfShape);

            Color baseColor = animation.color;

            Color brighter = baseColor.brighter();
            Color darker = baseColor.darker();

            g2d.setPaint(
                    new GradientPaint(
                            0f,
                            (float) -radius,
                            brighter,
                            0f,
                            (float) radius,
                            darker
                    )
            );

            g2d.fill(circle);

            drawFlesh(g2d, animation, radius);

            g2d.setColor(new Color(
                    255,
                    255,
                    255,
                    65
            ));

            g2d.fillOval(
                    (int) (-radius * 0.55),
                    (int) (-radius * 0.65),
                    (int) (radius * 0.65),
                    (int) (radius * 0.55)
            );

            g2d.setColor(new Color(
                    255,
                    245,
                    220,
                    180
            ));

            g2d.setStroke(new BasicStroke(3f));

            g2d.drawLine(
                    0,
                    (int) -radius,
                    0,
                    (int) radius
            );

            g2d.setColor(darker);
            g2d.setStroke(new BasicStroke(2f));
            g2d.draw(circle);

        } finally {
            g2d.dispose();
        }
    }

    private void drawFlesh(Graphics2D g2d, SliceAnimation animation, double radius) {
        double scale = animation.armored ? 0.74 : 0.84;
        double inner = radius * scale;
        String name = animation.fruitName == null ? "" : animation.fruitName;

        Color flesh = animation.armored ? new Color(255, 214, 96) : fleshColor(name);

        g2d.setPaint(
                new GradientPaint(0f, (float) -inner, flesh.brighter(), 0f, (float) inner, flesh)
        );
        g2d.fill(new Ellipse2D.Double(-inner, -inner, inner * 2, inner * 2));

        g2d.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (name) {
            case "Watermelon" -> {
                g2d.setColor(new Color(40, 25, 30));
                for (int i = -1; i <= 1; i++) {
                    g2d.fillOval((int) (-radius * 0.34), (int) (i * radius * 0.3 - 3), 5, 8);
                    g2d.fillOval((int) (radius * 0.2), (int) (i * radius * 0.3 + 4), 5, 8);
                }
            }
            case "Orange" -> {
                g2d.setColor(new Color(255, 245, 205, 200));
                for (int i = 0; i < 4; i++) {
                    double a = i * Math.PI / 4;
                    g2d.drawLine(
                            (int) (Math.cos(a) * -inner * 0.9), (int) (Math.sin(a) * -inner * 0.9),
                            (int) (Math.cos(a) * inner * 0.9), (int) (Math.sin(a) * inner * 0.9)
                    );
                }
            }
            case "Strawberry", "Peach", "Apple" -> {
                g2d.setColor(new Color(255, 255, 255, 150));
                g2d.fillOval((int) (-radius * 0.12), (int) (-radius * 0.12), (int) (radius * 0.24), (int) (radius * 0.24));
            }
            default -> {
                if (animation.armored) {
                    g2d.setColor(new Color(150, 95, 20, 190));
                    Path2D star = new Path2D.Double();
                    for (int i = 0; i < 5; i++) {
                        double a = -Math.PI / 2 + i * Math.PI * 2 / 5;
                        double a2 = a + Math.PI / 5;
                        star.moveTo(0, 0);
                        star.lineTo(Math.cos(a) * inner * 0.6, Math.sin(a) * inner * 0.6);
                        star.moveTo(0, 0);
                        star.lineTo(Math.cos(a2) * inner * 0.28, Math.sin(a2) * inner * 0.28);
                    }
                    g2d.draw(star);
                }
            }
        }
    }

    private static Color fleshColor(String name) {
        return switch (name) {
            case "Apple" -> new Color(255, 246, 205);
            case "Orange" -> new Color(255, 190, 70);
            case "Watermelon" -> new Color(255, 84, 108);
            case "Banana" -> new Color(255, 249, 205);
            case "Grape" -> new Color(205, 165, 235);
            case "Strawberry" -> new Color(255, 140, 155);
            case "Pineapple" -> new Color(255, 240, 118);
            case "Peach" -> new Color(255, 205, 140);
            default -> new Color(255, 240, 215);
        };
    }

    public void clear() {
        animations.clear();
    }

    private static class SliceAnimation {

        private final double x;
        private final double y;

        private final int radius;

        private final Color color;
        private final String fruitName;
        private final boolean armored;

        private final double directionX;
        private final double directionY;

        private double elapsed;

        private SliceAnimation(FruitSliceEvent event) {
            this.x = event.getX();
            this.y = event.getY();

            this.radius = event.getRadius();
            this.color = event.getColor();
            this.fruitName = event.getFruitName();
            this.armored = event.isArmored();

            this.directionX = event.getDirectionX();
            this.directionY = event.getDirectionY();

            this.elapsed = 0;
        }
    }
}
