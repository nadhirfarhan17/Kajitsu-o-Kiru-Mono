package com.nadhirfarhansuseno.kajitsuokirumono.frontend.effects;

import com.nadhirfarhansuseno.kajitsuokirumono.frontend.assets.AssetManager;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class FruitRenderer {

    private static final String FRUIT_FOLDER = "/assets/images/fruits/";

    private static final String[] FRUIT_NAMES = {
            "Apple", "Orange", "Watermelon", "Banana",
            "Grape", "Strawberry", "Pineapple", "Peach",
            "Tough Fruit"
    };

    private final AssetManager assetManager;

    public FruitRenderer(AssetManager assetManager) {
        this.assetManager = assetManager;
    }

    public void preloadAll() {
        for (String name : FRUIT_NAMES) {
            getSprite(name);
        }
    }

    public BufferedImage getSprite(String fruitName) {
        if (fruitName == null || fruitName.isBlank()) {
            return null;
        }

        String fileName = fruitName
                .trim()
                .toLowerCase()
                .replace(' ', '_');

        return assetManager.loadImage(FRUIT_FOLDER + fileName + ".png");
    }

    public boolean draw(
            Graphics2D g2d,
            String fruitName,
            double x,
            double y,
            int radius,
            double rotation
    ) {
        BufferedImage sprite = getSprite(fruitName);

        if (sprite == null) {
            return false;
        }

        Graphics2D graphics = (Graphics2D) g2d.create();

        try {
            graphics.translate(x, y);
            graphics.rotate(rotation);
            drawSprite(graphics, sprite, radius);
        } finally {
            graphics.dispose();
        }

        return true;
    }

    public void drawSprite(
            Graphics2D g2d,
            BufferedImage sprite,
            int radius
    ) {
        double diameter = radius * 2.0;

        double scale = diameter
                / Math.max(sprite.getWidth(), sprite.getHeight());

        int width = (int) Math.round(sprite.getWidth() * scale);
        int height = (int) Math.round(sprite.getHeight() * scale);

        g2d.drawImage(
                sprite,
                -width / 2,
                -height / 2,
                width,
                height,
                null
        );
    }
}
