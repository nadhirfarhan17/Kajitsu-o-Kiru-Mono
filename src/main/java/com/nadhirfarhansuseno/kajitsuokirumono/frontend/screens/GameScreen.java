package com.nadhirfarhansuseno.kajitsuokirumono.frontend.screens;

import com.nadhirfarhansuseno.kajitsuokirumono.core.engine.GameSession;
import com.nadhirfarhansuseno.kajitsuokirumono.core.entities.Bomb;
import com.nadhirfarhansuseno.kajitsuokirumono.core.entities.Fruit;
import com.nadhirfarhansuseno.kajitsuokirumono.core.entities.HeartItem;
import com.nadhirfarhansuseno.kajitsuokirumono.core.entities.NormalFruit;
import com.nadhirfarhansuseno.kajitsuokirumono.core.entities.PotionItem;
import com.nadhirfarhansuseno.kajitsuokirumono.core.entities.ToughFruit;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.audio.GameAudio;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.audio.GameAudio.Sfx;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.AnimatedBackground;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.effects.BladeTrail;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.effects.ExplosionEffectRenderer;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.effects.FloatingRewardRenderer;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.effects.FruitPainter;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.effects.FruitSliceRenderer;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.effects.ParticleSystem;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.effects.PotionEffectRenderer;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.hud.GameHUD;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.input.KeyboardInput;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.input.MouseInput;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.input.PotionInputHandler;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.FruitHitEvent;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.FruitSliceEvent;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameConfig;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameResult;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.RewardEvent;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.List;
import java.util.Random;

public class GameScreen implements Screen {

    private static final double GAME_OVER_DELAY = 0.9;

    private static final Color TOUGH_SHELL = new Color(120, 96, 62);
    private static final Color ARMOR_SPARK = new Color(255, 214, 96);
    private static final Color STEEL_SPARK = new Color(214, 224, 238);

    private final ScreenManager screenManager;
    private final GameSession gameSession;
    private final PotionInputHandler potionInputHandler;
    private final GameHUD gameHUD;
    private final AnimatedBackground background = new AnimatedBackground();
    private final MouseInput mouseInput;

    private final PotionEffectRenderer potionEffectRenderer;
    private final FloatingRewardRenderer floatingRewardRenderer;
    private final ExplosionEffectRenderer explosionEffectRenderer;
    private final ParticleSystem particleSystem;
    private final FruitSliceRenderer fruitSliceRenderer;
    private final BladeTrail bladeTrail;

    private final Random random = new Random();

    private double animationTime;
    private int lastLives;

    private double shakeRemaining;
    private double shakeDuration;
    private double shakeIntensity;
    private int shakeOffsetX;
    private int shakeOffsetY;

    private boolean gameOverHandled;
    private double gameOverCountdown;
    private boolean newRecord;
    private int finalScore;
    private int coinsEarned;

    public GameScreen(
            ScreenManager screenManager,
            KeyboardInput keyboardInput
    ) {
        this.screenManager = screenManager;
        this.mouseInput = screenManager.getMouseInput();

        this.gameSession = new GameSession(
                screenManager.getPlayerStats(),
                screenManager.getCoinManager(),
                screenManager.getInventoryManager()
        );

        this.potionInputHandler = new PotionInputHandler(
                keyboardInput,
                gameSession.getInventoryManager(),
                gameSession.getPotionSystem()
        );

        this.gameHUD = new GameHUD(gameSession);

        this.particleSystem = new ParticleSystem();
        this.potionEffectRenderer = new PotionEffectRenderer();
        this.floatingRewardRenderer = new FloatingRewardRenderer();
        this.explosionEffectRenderer = new ExplosionEffectRenderer();
        this.fruitSliceRenderer = new FruitSliceRenderer();
        this.bladeTrail = new BladeTrail();

        this.lastLives = gameSession.getLives();
    }

    @Override
    public void onEnter() {

        potionInputHandler.clearPending();
        bladeTrail.clearAll();
    }

    @Override
    public void onFocusLost() {

        onEscapePressed();
    }

    @Override
    public void update(double deltaTime) {
        animationTime += deltaTime;

        background.setTheme(gameSession.getDifficultyIndex());
        background.update(deltaTime);

        List<Point> movementPoints = mouseInput.consumeMovementPoints();
        List<Point> hoverMovementPoints = mouseInput.consumeHoverMovementPoints();
        boolean newStroke = mouseInput.consumeNewStroke();
        boolean mousePressed = mouseInput.isMousePressed();

        boolean bombExploded = false;

        if (!gameSession.isGameOver()) {
            gameSession.update(deltaTime);
            updatePotionInput();

            gameSession.processSlicingPoints(movementPoints, newStroke, mousePressed);

            updateBladeTrail(deltaTime, movementPoints, hoverMovementPoints, newStroke);
        } else {
            bladeTrail.update(deltaTime);
        }

        collectFruitSliceEvents();
        collectHitEvents();
        collectRewardEvents();
        bombExploded = createFruitSliceEffects();

        playLifeLostSound(bombExploded);

        particleSystem.update(deltaTime);
        fruitSliceRenderer.update(deltaTime);
        potionEffectRenderer.update(deltaTime);
        floatingRewardRenderer.update(deltaTime);
        explosionEffectRenderer.update(deltaTime);
        updateShake(deltaTime);

        checkGameOverTransition(deltaTime);
    }

    private void updatePotionInput() {
        int before = countActivePotions();
        potionInputHandler.update();

        if (countActivePotions() > before) {
            GameAudio.play(Sfx.POTION);
        }
    }

    private int countActivePotions() {
        int count = 0;

        for (var type : com.nadhirfarhansuseno.kajitsuokirumono.shared.enums.PotionType.values()) {
            if (gameSession.getPotionSystem().isActive(type)) {
                count++;
            }
        }

        return count;
    }

    private void collectFruitSliceEvents() {
        List<FruitSliceEvent> events = gameSession.consumeFruitSliceEvents();

        for (FruitSliceEvent event : events) {
            fruitSliceRenderer.addSlice(event);
        }

        if (!events.isEmpty()) {
            GameAudio.play(Sfx.SLICE);
        }
    }

    private void collectHitEvents() {
        for (FruitHitEvent hit : gameSession.consumeHitEvents()) {
            if (hit.armored()) {
                particleSystem.createEffect(hit.x(), hit.y(), ARMOR_SPARK, 12);
                particleSystem.createEffect(hit.x(), hit.y(), STEEL_SPARK, 8);
                GameAudio.play(Sfx.ARMOR_HIT);
            } else {
                particleSystem.createEffect(hit.x(), hit.y(), Color.WHITE, 7);
                GameAudio.play(Sfx.SLICE);
            }
        }
    }

    private void collectRewardEvents() {
        boolean coinSound = false;

        for (RewardEvent event : gameSession.consumeRewardEvents()) {
            floatingRewardRenderer.addReward(event);

            if (event.getKind() == RewardEvent.Kind.LIFE_GAINED) {
                GameAudio.play(Sfx.HEART);
            } else if (event.getCoins() > 0) {
                coinSound = true;
            }
        }

        if (coinSound) {
            GameAudio.play(Sfx.COIN);
        }
    }

    private void updateBladeTrail(
            double deltaTime,
            List<Point> movementPoints,
            List<Point> hoverMovementPoints,
            boolean newStroke
    ) {
        bladeTrail.update(deltaTime);

        if (newStroke) {

            bladeTrail.clear();
        }

        if (!movementPoints.isEmpty()) {

            bladeTrail.clearHover();

            for (Point point : movementPoints) {
                bladeTrail.addPoint(point.x, point.y);
            }

            return;
        }

        for (Point point : hoverMovementPoints) {
            bladeTrail.addHoverPoint(point.x, point.y);
        }
    }

    private void playLifeLostSound(boolean bombExploded) {
        int lives = gameSession.getLives();

        if (lives < lastLives && !bombExploded) {
            GameAudio.play(Sfx.LIFE_LOST);
        }

        lastLives = lives;
    }

    private void checkGameOverTransition(double deltaTime) {
        if (!gameSession.isGameOver()) {
            return;
        }

        if (!gameOverHandled) {
            gameOverHandled = true;
            gameOverCountdown = GAME_OVER_DELAY;

            finalScore = gameSession.getScoreManager().getScore();
            coinsEarned = gameSession.getCoinsEarned();

            newRecord = screenManager.submitGameResult(
                    new GameResult(
                            finalScore,
                            coinsEarned,
                            (long) gameSession.getElapsedTime()
                    )
            );

            GameAudio.play(Sfx.GAME_OVER);
            return;
        }

        gameOverCountdown -= deltaTime;

        if (gameOverCountdown <= 0) {
            screenManager.setScreen(
                    new GameOverScreen(screenManager, finalScore, coinsEarned, newRecord)
            );
        }
    }

    private boolean createFruitSliceEffects() {
        boolean bombExploded = false;

        for (Fruit fruit : gameSession.getFruits()) {
            if (!fruit.isSliced()) {
                continue;
            }

            double x = fruit.getX();
            double y = fruit.getY();

            if (fruit instanceof NormalFruit normalFruit) {
                particleSystem.createEffect(x, y, normalFruit.getColor(), 15);
                particleSystem.createEffect(x, y, Color.WHITE, 5);

            } else if (fruit instanceof ToughFruit) {
                particleSystem.createEffect(x, y, TOUGH_SHELL, 14);
                particleSystem.createEffect(x, y, ARMOR_SPARK, 14);
                particleSystem.createEffect(x, y, STEEL_SPARK, 6);
                startShake(0.16, 5);

            } else if (fruit instanceof PotionItem potionItem) {
                particleSystem.createEffect(x, y, potionItem.getColor(), 20);
                GameAudio.play(Sfx.POTION);

            } else if (fruit instanceof HeartItem) {
                particleSystem.createEffect(x, y, new Color(255, 105, 150), 22);

            } else if (fruit instanceof Bomb bomb) {
                bombExploded = true;
                GameAudio.play(Sfx.BOMB);

                if (bomb.isInstantGameOver()) {
                    particleSystem.createEffect(x, y, Color.RED, 25);
                    explosionEffectRenderer.addRedBombExplosion(x, y);
                    startShake(0.7, 24);
                } else {
                    particleSystem.createEffect(x, y, Color.DARK_GRAY, 25);
                    explosionEffectRenderer.addBlackBombExplosion(x, y);
                    startShake(0.4, 14);
                }
            }
        }

        gameSession.cleanupSlicedFruits();

        return bombExploded;
    }

    private void startShake(double duration, double intensity) {
        if (intensity >= shakeIntensity * (shakeRemaining / Math.max(0.0001, shakeDuration))) {
            shakeDuration = duration;
            shakeRemaining = duration;
            shakeIntensity = intensity;
        }
    }

    private void updateShake(double deltaTime) {
        if (shakeRemaining <= 0) {
            shakeOffsetX = 0;
            shakeOffsetY = 0;
            return;
        }

        shakeRemaining = Math.max(0, shakeRemaining - deltaTime);

        double strength = shakeIntensity * (shakeRemaining / shakeDuration);
        shakeOffsetX = (int) ((random.nextDouble() * 2 - 1) * strength);
        shakeOffsetY = (int) ((random.nextDouble() * 2 - 1) * strength);
    }

    @Override
    public void render(Graphics2D g2d) {
        Graphics2D graphics = (Graphics2D) g2d.create();

        graphics.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        background.render(graphics);

        graphics.translate(shakeOffsetX, shakeOffsetY);

        for (Fruit fruit : gameSession.getFruits()) {
            if (!fruit.isSliced()) {
                FruitPainter.drawEntity(graphics, fruit, animationTime);
            }
        }

        fruitSliceRenderer.render(graphics);
        bladeTrail.renderHover(graphics);
        bladeTrail.render(graphics);
        particleSystem.render(graphics);
        explosionEffectRenderer.render(graphics);

        graphics.translate(-shakeOffsetX, -shakeOffsetY);

        gameHUD.render(graphics);

        potionEffectRenderer.render(
                graphics,
                GameConfig.VIRTUAL_WIDTH,
                GameConfig.VIRTUAL_HEIGHT,
                gameSession.getPotionSystem()
        );

        floatingRewardRenderer.render(graphics);

        graphics.dispose();
    }

    @Override
    public void onEscapePressed() {
        if (gameSession.isGameOver()) {
            return;
        }

        screenManager.setScreen(
                new PauseScreen(screenManager, this)
        );
    }
}
