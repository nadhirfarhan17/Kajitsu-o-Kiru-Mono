package com.nadhirfarhansuseno.kajitsuokirumono.core.managers;

import com.nadhirfarhansuseno.kajitsuokirumono.core.entities.Blade;

import java.awt.Point;

public class BladeManager {

    private final Blade blade;

    private double cooldown;
    private double cooldownTimer;

    public BladeManager(int speedLevel) {
        blade = new Blade();
        cooldownTimer = 0;
        cooldown = cooldownFor(speedLevel);
    }

    public void updateCooldown(double deltaTime) {
        if (deltaTime > 0) {
            cooldownTimer = Math.max(0, cooldownTimer - deltaTime);
        }
    }

    public void beginStroke(Point point) {
        blade.startSlicing(point.x, point.y);
    }

    public void moveTo(Point point) {
        if (point == null || !blade.isActive()) {
            return;
        }

        blade.update(point.x, point.y);
    }

    public void endStroke() {
        blade.stopSlicing();
    }

    public boolean canSlice() {
        if (cooldownTimer > 0) {
            return false;
        }

        cooldownTimer = cooldown;
        return true;
    }

    public void setSpeedLevel(int speedLevel) {
        cooldown = cooldownFor(speedLevel);
    }

    private static double cooldownFor(int speedLevel) {
        int safeLevel = Math.max(0, Math.min(10, speedLevel));
        return 0.30 - (safeLevel * 0.02);
    }

    public Blade getBlade() {
        return blade;
    }
}
