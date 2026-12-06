package com.nadhirfarhansuseno.kajitsuokirumono.frontend.screens;

import com.nadhirfarhansuseno.kajitsuokirumono.backend.GameBackend;
import com.nadhirfarhansuseno.kajitsuokirumono.core.managers.CoinManager;
import com.nadhirfarhansuseno.kajitsuokirumono.core.managers.InventoryManager;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.input.KeyboardInput;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.input.MouseInput;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameResult;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.PlayerStats;

import java.awt.Graphics2D;

public class ScreenManager {

    private Screen currentScreen;

    private KeyboardInput keyboardInput;
    private MouseInput mouseInput;

    private final GameBackend backend;

    public ScreenManager() {
        this(GameBackend.createDefault());
    }

    public ScreenManager(GameBackend backend) {
        this.backend = backend;
    }

    public GameBackend getBackend() {
        return backend;
    }

    public int getHighScore() {
        return backend.scores().getHighScore();
    }

    public boolean submitGameResult(GameResult result) {
        return backend.finishGame(result);
    }

    public PlayerStats getPlayerStats() {
        return backend.getPlayerStats();
    }

    public CoinManager getCoinManager() {
        return backend.getCoinManager();
    }

    public InventoryManager getInventoryManager() {
        return backend.getInventoryManager();
    }

    public void setKeyboardInput(KeyboardInput keyboardInput) {
        this.keyboardInput = keyboardInput;
    }

    public KeyboardInput getKeyboardInput() {
        return keyboardInput;
    }

    public void setMouseInput(MouseInput mouseInput) {
        this.mouseInput = mouseInput;
    }

    public MouseInput getMouseInput() {
        return mouseInput;
    }

    public synchronized void setScreen(Screen newScreen) {
        if (currentScreen != null) {
            currentScreen.onExit();
        }

        if (mouseInput != null) {
            mouseInput.clearBuffers();
        }

        currentScreen = newScreen;

        if (currentScreen != null) {
            currentScreen.onEnter();
        }
    }

    public synchronized Screen getCurrentScreen() {
        return currentScreen;
    }

    public synchronized void update(double deltaTime) {
        if (currentScreen != null) {
            currentScreen.update(deltaTime);
        }
    }

    public synchronized void render(Graphics2D g2d) {
        if (currentScreen != null) {
            currentScreen.render(g2d);
        }
    }

    public synchronized void onMouseMoved(int mouseX, int mouseY) {
        if (currentScreen != null) {
            currentScreen.onMouseMoved(mouseX, mouseY);
        }
    }

    public synchronized void onMouseClicked(int mouseX, int mouseY) {
        if (currentScreen != null) {
            currentScreen.onMouseClicked(mouseX, mouseY);
        }
    }

    public synchronized void onMousePressed(int mouseX, int mouseY) {
        if (currentScreen != null) {
            currentScreen.onMousePressed(mouseX, mouseY);
        }
    }

    public synchronized void onMouseDragged(int mouseX, int mouseY) {
        if (currentScreen != null) {
            currentScreen.onMouseDragged(mouseX, mouseY);
        }
    }

    public synchronized void onMouseReleased(int mouseX, int mouseY) {
        if (currentScreen != null) {
            currentScreen.onMouseReleased(mouseX, mouseY);
        }
    }

    public synchronized void onFocusLost() {
        if (currentScreen != null) {
            currentScreen.onFocusLost();
        }
    }

    public synchronized void saveOnExit() {
        backend.save();
    }

    public synchronized void onEscapePressed() {
        if (currentScreen != null) {
            currentScreen.onEscapePressed();
        }
    }
}
