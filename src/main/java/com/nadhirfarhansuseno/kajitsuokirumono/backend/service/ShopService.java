package com.nadhirfarhansuseno.kajitsuokirumono.backend.service;

import com.nadhirfarhansuseno.kajitsuokirumono.backend.model.PurchaseResult;
import com.nadhirfarhansuseno.kajitsuokirumono.core.managers.CoinManager;
import com.nadhirfarhansuseno.kajitsuokirumono.core.managers.InventoryManager;
import com.nadhirfarhansuseno.kajitsuokirumono.core.managers.ShopManager;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.enums.PotionType;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.PlayerStats;

public class ShopService {

    private final ShopManager shopManager;
    private final CoinManager coinManager;
    private final PlayerStats playerStats;
    private final InventoryManager inventoryManager;
    private final ProfileService profileService;

    public ShopService(
            CoinManager coinManager,
            PlayerStats playerStats,
            InventoryManager inventoryManager,
            ProfileService profileService
    ) {
        this.coinManager = coinManager;
        this.playerStats = playerStats;
        this.inventoryManager = inventoryManager;
        this.profileService = profileService;
        this.shopManager = new ShopManager(coinManager, playerStats, inventoryManager);
    }

    public synchronized PurchaseResult buyDurabilityUpgrade() {
        if (playerStats.getDurability() >= PlayerStats.MAX_LEVEL) {
            return PurchaseResult.MAX_LEVEL_REACHED;
        }

        if (coinManager.getTotalCoins() < shopManager.getDurabilityUpgradePrice()) {
            return PurchaseResult.INSUFFICIENT_COINS;
        }

        return finish(shopManager.buyDurabilityUpgrade());
    }

    public synchronized PurchaseResult buySpeedUpgrade() {
        if (playerStats.getSpeed() >= PlayerStats.MAX_LEVEL) {
            return PurchaseResult.MAX_LEVEL_REACHED;
        }

        if (coinManager.getTotalCoins() < shopManager.getSpeedUpgradePrice()) {
            return PurchaseResult.INSUFFICIENT_COINS;
        }

        return finish(shopManager.buySpeedUpgrade());
    }

    public synchronized PurchaseResult buyPotion(PotionType type) {
        if (type == null) {
            return PurchaseResult.INVALID_ITEM;
        }

        if (inventoryManager.getPotionCount(type) >= inventoryManager.getMaxPotionCapacity()) {
            return PurchaseResult.INVENTORY_FULL;
        }

        if (coinManager.getTotalCoins() < shopManager.getPotionPrice(type)) {
            return PurchaseResult.INSUFFICIENT_COINS;
        }

        return finish(shopManager.buyPotion(type));
    }

    private PurchaseResult finish(boolean purchased) {
        if (!purchased) {

            return PurchaseResult.INVALID_ITEM;
        }

        profileService.save();
        return PurchaseResult.SUCCESS;
    }

    public synchronized int getDurabilityUpgradePrice() {
        return shopManager.getDurabilityUpgradePrice();
    }

    public synchronized int getSpeedUpgradePrice() {
        return shopManager.getSpeedUpgradePrice();
    }

    public synchronized int getPotionPrice(PotionType type) {
        return shopManager.getPotionPrice(type);
    }
}
