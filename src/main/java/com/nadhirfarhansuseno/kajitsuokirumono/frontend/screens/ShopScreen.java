package com.nadhirfarhansuseno.kajitsuokirumono.frontend.screens;

import com.nadhirfarhansuseno.kajitsuokirumono.core.managers.InventoryManager;
import com.nadhirfarhansuseno.kajitsuokirumono.core.managers.ShopManager;
import com.nadhirfarhansuseno.kajitsuokirumono.frontend.components.Button;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.enums.PotionType;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.GameConfig;
import com.nadhirfarhansuseno.kajitsuokirumono.shared.models.PlayerStats;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class ShopScreen implements Screen {

    private static final Color BACKGROUND_COLOR =
            new Color(25, 35, 55);

    private static final Color BAR_COLOR =
            new Color(39, 53, 77);

    private static final Color BAR_BORDER =
            new Color(75, 95, 125);

    private static final Color TITLE_COLOR =
            new Color(255, 190, 75);

    private static final Color TEXT_COLOR =
            Color.WHITE;

    private static final Color SECONDARY_COLOR =
            new Color(185, 198, 215);

    private static final Color SUCCESS_COLOR =
            new Color(100, 220, 130);

    private static final Color ERROR_COLOR =
            new Color(255, 100, 100);

    private static final Font TITLE_FONT =
            new Font("SansSerif", Font.BOLD, 44);

    private static final Font SUBTITLE_FONT =
            new Font("SansSerif", Font.PLAIN, 17);

    private static final Font COINS_FONT =
            new Font("SansSerif", Font.BOLD, 22);

    private static final Font ROW_TITLE_FONT =
            new Font("SansSerif", Font.BOLD, 18);

    private static final Font ROW_DESCRIPTION_FONT =
            new Font("SansSerif", Font.PLAIN, 14);

    private static final Font ROW_STOCK_FONT =
            new Font("SansSerif", Font.BOLD, 15);

    private static final Font ROW_PRICE_FONT =
            new Font("SansSerif", Font.BOLD, 15);

    private static final Font MESSAGE_FONT =
            new Font("SansSerif", Font.BOLD, 15);

    private static final double MESSAGE_DURATION = 2.5;
    private static final double MESSAGE_FADE_TIME = 0.5;

    private final ScreenManager screenManager;
    private final ShopManager shopManager;

    private final Button backButton;

    private final Button durabilityButton;
    private final Button speedButton;

    private final Button freezeButton;
    private final Button frenzyButton;
    private final Button doublePointsButton;

    private String purchaseMessage = "";
    private Color messageColor = TEXT_COLOR;
    private double messageTimer = 0;

    public ShopScreen(ScreenManager screenManager) {
        this.screenManager = screenManager;

        this.shopManager = new ShopManager(
                screenManager.getCoinManager(),
                screenManager.getPlayerStats(),
                screenManager.getInventoryManager()
        );

        backButton = new Button(
                40, 35, 140, 45,
                "BACK",
                this::goBack
        );

        durabilityButton = new Button(
                900, 258, 160, 48,
                "UPGRADE",
                this::buyDurability
        );

        speedButton = new Button(
                900, 340, 160, 48,
                "UPGRADE",
                this::buySpeed
        );

        freezeButton = new Button(
                900, 422, 160, 48,
                "BUY",
                () -> buyPotion(PotionType.FREEZE)
        );

        frenzyButton = new Button(
                900, 504, 160, 48,
                "BUY",
                () -> buyPotion(PotionType.FRENZY)
        );

        doublePointsButton = new Button(
                900, 586, 160, 48,
                "BUY",
                () -> buyPotion(PotionType.DOUBLE_POINTS)
        );

        refreshButtons();
    }

    private void goBack() {
        screenManager.setScreen(new MainMenuScreen(screenManager));
    }

    // ------------------------------------------------------------------
    // Pembelian
    // ------------------------------------------------------------------

    private void buyDurability() {
        if (shopManager.buyDurabilityUpgrade()) {
            showMessage("Durability upgraded successfully!", true);
        } else {
            showMessage("Durability upgrade is not available.", false);
        }

        refreshButtons();
    }

    private void buySpeed() {
        if (shopManager.buySpeedUpgrade()) {
            showMessage("Speed upgraded successfully!", true);
        } else {
            showMessage("Speed upgrade is not available.", false);
        }

        refreshButtons();
    }

    private void buyPotion(PotionType type) {
        if (shopManager.buyPotion(type)) {
            showMessage(
                    getPotionDisplayName(type)
                            + " potion purchased successfully!",
                    true
            );
        } else {
            showMessage(
                    getPotionDisplayName(type)
                            + " potion cannot be purchased right now.",
                    false
            );
        }

        refreshButtons();
    }

    private void showMessage(String message, boolean success) {
        purchaseMessage = message;
        messageColor = success ? SUCCESS_COLOR : ERROR_COLOR;
        messageTimer = MESSAGE_DURATION;
    }

    // ------------------------------------------------------------------
    // Status tombol
    // ------------------------------------------------------------------

    private int totalCoins() {
        return screenManager.getCoinManager().getTotalCoins();
    }

    private boolean canBuyUpgrade(int level, int price) {
        return level < PlayerStats.MAX_LEVEL && totalCoins() >= price;
    }

    private boolean canBuyPotion(PotionType type) {
        InventoryManager inventory = screenManager.getInventoryManager();

        return inventory.getPotionCount(type) < inventory.getMaxPotionCapacity()
                && totalCoins() >= shopManager.getPotionPrice(type);
    }

    /**
     * Tombol yang tidak bisa dipakai (koin kurang, level maksimal, stok penuh)
     * dibuat abu-abu supaya pemain langsung tahu tanpa harus klik.
     */
    private void refreshButtons() {
        PlayerStats stats = screenManager.getPlayerStats();

        durabilityButton.setEnabled(
                canBuyUpgrade(
                        stats.getDurability(),
                        shopManager.getDurabilityUpgradePrice()
                )
        );

        speedButton.setEnabled(
                canBuyUpgrade(
                        stats.getSpeed(),
                        shopManager.getSpeedUpgradePrice()
                )
        );

        freezeButton.setEnabled(canBuyPotion(PotionType.FREEZE));
        frenzyButton.setEnabled(canBuyPotion(PotionType.FRENZY));
        doublePointsButton.setEnabled(canBuyPotion(PotionType.DOUBLE_POINTS));
    }

    private String getPotionDisplayName(PotionType type) {
        return switch (type) {
            case FREEZE -> "Freeze";
            case FRENZY -> "Frenzy";
            case DOUBLE_POINTS -> "Double Points";
        };
    }

    // ------------------------------------------------------------------
    // Update & render
    // ------------------------------------------------------------------

    @Override
    public void update(double deltaTime) {
        if (messageTimer > 0) {
            messageTimer = Math.max(0, messageTimer - deltaTime);
        }

        refreshButtons();
    }

    @Override
    public void render(Graphics2D g2d) {
        Graphics2D graphics =
                (Graphics2D) g2d.create();

        graphics.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        drawBackground(graphics);
        drawHeader(graphics);
        drawShopRows(graphics);
        drawPurchaseMessage(graphics);

        backButton.render(graphics);

        durabilityButton.render(graphics);
        speedButton.render(graphics);

        freezeButton.render(graphics);
        frenzyButton.render(graphics);
        doublePointsButton.render(graphics);

        graphics.dispose();
    }

    private void drawBackground(Graphics2D g2d) {
        g2d.setColor(BACKGROUND_COLOR);
        g2d.fillRect(
                0,
                0,
                GameConfig.VIRTUAL_WIDTH,
                GameConfig.VIRTUAL_HEIGHT
        );
    }

    private void drawHeader(Graphics2D g2d) {
        drawCenteredText(g2d, "SHOP", TITLE_FONT, TITLE_COLOR, 95);

        drawCenteredText(
                g2d,
                "Upgrade your abilities and purchase potions",
                SUBTITLE_FONT,
                SECONDARY_COLOR,
                128
        );

        drawCenteredText(
                g2d,
                "Total Coins: " + totalCoins(),
                COINS_FONT,
                TITLE_COLOR,
                185
        );
    }

    private void drawCenteredText(
            Graphics2D g2d,
            String text,
            Font font,
            Color color,
            int y
    ) {
        g2d.setFont(font);
        g2d.setColor(color);

        int textWidth = g2d.getFontMetrics().stringWidth(text);

        g2d.drawString(
                text,
                (GameConfig.VIRTUAL_WIDTH - textWidth) / 2,
                y
        );
    }

    private void drawShopRows(Graphics2D g2d) {
        PlayerStats stats = screenManager.getPlayerStats();
        InventoryManager inventory = screenManager.getInventoryManager();

        int durabilityLevel = stats.getDurability();
        int durabilityPrice = shopManager.getDurabilityUpgradePrice();

        drawRow(g2d, 240, "DURABILITY",
                "Improves fruit resistance",
                "Level: " + durabilityLevel + "/" + PlayerStats.MAX_LEVEL,
                upgradePriceText(durabilityLevel, durabilityPrice),
                upgradePriceColor(durabilityLevel, durabilityPrice));

        int speedLevel = stats.getSpeed();
        int speedPrice = shopManager.getSpeedUpgradePrice();

        drawRow(g2d, 322, "SPEED",
                "Improves blade movement",
                "Level: " + speedLevel + "/" + PlayerStats.MAX_LEVEL,
                upgradePriceText(speedLevel, speedPrice),
                upgradePriceColor(speedLevel, speedPrice));

        int maxStock = inventory.getMaxPotionCapacity();

        drawRow(g2d, 404, "FREEZE POTION",
                "Freezes gameplay for 5 seconds",
                "Stock: " + inventory.getPotionCount(PotionType.FREEZE)
                        + "/" + maxStock,
                potionPriceText(PotionType.FREEZE),
                potionPriceColor(PotionType.FREEZE));

        drawRow(g2d, 486, "FRENZY POTION",
                "Activates frenzy for 10 seconds",
                "Stock: " + inventory.getPotionCount(PotionType.FRENZY)
                        + "/" + maxStock,
                potionPriceText(PotionType.FRENZY),
                potionPriceColor(PotionType.FRENZY));

        drawRow(g2d, 568, "DOUBLE POINTS POTION",
                "Doubles score for 15 seconds",
                "Stock: " + inventory.getPotionCount(PotionType.DOUBLE_POINTS)
                        + "/" + maxStock,
                potionPriceText(PotionType.DOUBLE_POINTS),
                potionPriceColor(PotionType.DOUBLE_POINTS));
    }

    private String upgradePriceText(int level, int price) {
        if (level >= PlayerStats.MAX_LEVEL) {
            return "MAX LEVEL";
        }

        return "Price: " + price;
    }

    // Harga merah = koin belum cukup.
    private Color upgradePriceColor(int level, int price) {
        if (level >= PlayerStats.MAX_LEVEL) {
            return SECONDARY_COLOR;
        }

        return totalCoins() >= price ? TEXT_COLOR : ERROR_COLOR;
    }

    private String potionPriceText(PotionType type) {
        InventoryManager inventory = screenManager.getInventoryManager();

        if (inventory.getPotionCount(type) >= inventory.getMaxPotionCapacity()) {
            return "STOCK FULL";
        }

        return "Price: " + shopManager.getPotionPrice(type);
    }

    private Color potionPriceColor(PotionType type) {
        InventoryManager inventory = screenManager.getInventoryManager();

        if (inventory.getPotionCount(type) >= inventory.getMaxPotionCapacity()) {
            return SECONDARY_COLOR;
        }

        return totalCoins() >= shopManager.getPotionPrice(type)
                ? TEXT_COLOR
                : ERROR_COLOR;
    }

    private void drawRow(
            Graphics2D g2d,
            int y,
            String title,
            String description,
            String stock,
            String price,
            Color priceColor
    ) {
        int x = 210;
        int width = 860;
        int height = 68;

        g2d.setColor(BAR_COLOR);
        g2d.fillRoundRect(x, y, width, height, 14, 14);

        g2d.setColor(BAR_BORDER);
        g2d.drawRoundRect(x, y, width, height, 14, 14);

        g2d.setFont(ROW_TITLE_FONT);
        g2d.setColor(TITLE_COLOR);
        g2d.drawString(title, 235, y + 27);

        g2d.setFont(ROW_DESCRIPTION_FONT);
        g2d.setColor(SECONDARY_COLOR);
        g2d.drawString(description, 235, y + 49);

        g2d.setFont(ROW_STOCK_FONT);
        g2d.setColor(TEXT_COLOR);
        g2d.drawString(stock, 630, y + 27);

        g2d.setFont(ROW_PRICE_FONT);
        g2d.setColor(priceColor);
        g2d.drawString(price, 630, y + 49);
    }

    private void drawPurchaseMessage(Graphics2D g2d) {
        if (messageTimer <= 0 || purchaseMessage.isEmpty()) {
            return;
        }

        // Pesan memudar pada 0,5 detik terakhir.
        double alpha = Math.min(1.0, messageTimer / MESSAGE_FADE_TIME);

        g2d.setFont(MESSAGE_FONT);

        g2d.setColor(
                new Color(
                        messageColor.getRed(),
                        messageColor.getGreen(),
                        messageColor.getBlue(),
                        (int) (255 * alpha)
                )
        );

        int textWidth =
                g2d.getFontMetrics().stringWidth(purchaseMessage);

        g2d.drawString(
                purchaseMessage,
                (GameConfig.VIRTUAL_WIDTH - textWidth) / 2,
                680
        );
    }

    // ------------------------------------------------------------------
    // Input
    // ------------------------------------------------------------------

    @Override
    public void onMouseMoved(int mouseX, int mouseY) {
        backButton.updateHover(mouseX, mouseY);

        durabilityButton.updateHover(mouseX, mouseY);
        speedButton.updateHover(mouseX, mouseY);

        freezeButton.updateHover(mouseX, mouseY);
        frenzyButton.updateHover(mouseX, mouseY);
        doublePointsButton.updateHover(mouseX, mouseY);
    }

    @Override
    public void onMouseClicked(int mouseX, int mouseY) {
        backButton.onClick(mouseX, mouseY);

        durabilityButton.onClick(mouseX, mouseY);
        speedButton.onClick(mouseX, mouseY);

        freezeButton.onClick(mouseX, mouseY);
        frenzyButton.onClick(mouseX, mouseY);
        doublePointsButton.onClick(mouseX, mouseY);
    }

    @Override
    public void onEscapePressed() {
        goBack();
    }
}