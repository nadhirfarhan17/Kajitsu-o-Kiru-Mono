package com.nadhirfarhansuseno.kajitsuokirumono.frontend.components;

import java.awt.*;

/** Bright, rounded arcade button with no side icon or logo. */
public class Button {
    private final Rectangle bounds;
    private final String text;
    private final Runnable action;
    private final Color backgroundColor;
    private boolean hovered;
    private boolean enabled = true;

    public Button(int x, int y, int width, int height, String text, Runnable action) {
        this.bounds = new Rectangle(x, y, width, height);
        this.text = text;
        this.action = action;
        this.backgroundColor = chooseColor(text);
    }

    private Color chooseColor(String label) {
        String value = label == null ? "" : label.toUpperCase();
        if (value.contains("BACK") || value.contains("MENU")) return new Color(69, 177, 224);
        if (value.contains("PLAY") || value.contains("AGAIN") || value.contains("RESUME")) return new Color(255, 91, 139);
        if (value.contains("SETTING")) return new Color(157, 112, 224);
        if (value.contains("SHOP") || value.contains("COIN")) return new Color(255, 171, 48);
        if (value.contains("HOW")) return new Color(51, 190, 137);
        if (value.contains("SCORE")) return new Color(66, 151, 220);
        if (value.contains("RESTART")) return new Color(255, 142, 66);
        return new Color(246, 179, 65);
    }

    public void render(Graphics2D source) {
        Graphics2D g = (Graphics2D) source.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int lift = hovered && enabled ? -4 : 0;
        if (hovered && enabled) {
            g.translate(bounds.getCenterX(), bounds.getCenterY() + lift);
            g.scale(1.035, 1.035);
            g.translate(-bounds.getCenterX(), -bounds.getCenterY());
        }

        int x = bounds.x, y = bounds.y + lift, w = bounds.width, h = bounds.height;
        Color fill = enabled ? (hovered ? backgroundColor.brighter() : backgroundColor) : new Color(170, 170, 170);

        // Soft shadow and chunky lower edge give the button a toy-like feel.
        g.setColor(new Color(65, 66, 105, 75));
        g.fillRoundRect(x + 5, y + 7, w - 10, h, h, h);
        g.setColor(fill.darker().darker());
        g.fillRoundRect(x, y + 5, w, h - 5, h, h);
        g.setPaint(new GradientPaint(x, y, fill.brighter(), x, y + h, fill));
        g.fillRoundRect(x, y, w, h - 6, h, h);

        g.setStroke(new BasicStroke(3f));
        g.setColor(new Color(255, 255, 255, 225));
        g.drawRoundRect(x + 1, y + 1, w - 3, h - 8, h, h);
        g.setColor(new Color(255, 255, 255, 75));
        g.fillRoundRect(x + 14, y + 5, w - 28, Math.max(7, h / 5), h, h);

        g.setFont(new Font("Trebuchet MS", Font.BOLD, Math.max(16, Math.min(23, h / 2))));
        FontMetrics fm = g.getFontMetrics();
        int tx = x + (w - fm.stringWidth(text)) / 2;
        int ty = y + (h - 6 - fm.getHeight()) / 2 + fm.getAscent();
        g.setColor(new Color(70, 48, 75, 100));
        g.drawString(text, tx + 1, ty + 3);
        g.setColor(Color.WHITE);
        g.drawString(text, tx, ty);

        // Tiny decorative dots stay on the edge, never beside the label.
        g.setColor(new Color(255, 255, 255, hovered ? 235 : 165));
        g.fillOval(x + 13, y + h / 2 - 2, 4, 4);
        g.fillOval(x + w - 17, y + h / 2 - 2, 4, 4);
        g.dispose();
    }

    public void updateHover(int mouseX, int mouseY) { hovered = enabled && bounds.contains(mouseX, mouseY); }
    public void onClick(int mouseX, int mouseY) { if (enabled && bounds.contains(mouseX, mouseY) && action != null) action.run(); }
    public void setEnabled(boolean enabled) { this.enabled = enabled; if (!enabled) hovered = false; }
    public boolean isHovered() { return hovered; }
    public Rectangle getBounds() { return new Rectangle(bounds); }
}
