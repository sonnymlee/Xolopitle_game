package com.xolopitle.ui;

import com.xolopitle.core.AssetManager;
import com.xolopitle.inventory.InvItem;
import com.xolopitle.inventory.InvSlot;
import com.xolopitle.inventory.Inventory;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Port of inventory/inv_ui.gd, inv_ui.tscn, slot_inventario.gd, and slot_inventario.tscn.
 */
public class InventoryUI {
    private static final int COLUMNS = 4;
    private static final int ROWS = 3;
    private static final Color AMOUNT_COLOR = new Color(87, 153, 163);

    private Inventory inventory;
    private boolean open = false;

    public InventoryUI(Inventory inventory) {
        setInventory(inventory);
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public boolean isOpen() {
        return open;
    }

    public void toggle() {
        open = !open;
    }

    public void open() {
        open = true;
    }

    public void close() {
        open = false;
    }

    public void render(Graphics2D g, int panelWidth, int panelHeight) {
        if (!open || inventory == null) {
            return;
        }

        AssetManager assets = AssetManager.get();
        BufferedImage bg = assets.getInventoryPanelBg();
        BufferedImage slotBg = assets.getInventorySlotBg();

        // Scale the 66x64 Inv_UI design cleanly relative to window size
        int scale = Math.max(3, Math.min(panelWidth / 220, panelHeight / 200));
        int boxW = 87 * scale;
        int boxH = 80 * scale;
        int boxX = (panelWidth - boxW) / 2;
        int boxY = (panelHeight - boxH) / 2;

        g.drawImage(bg, boxX, boxY, boxW, boxH, null);

        // Header title inside the top brown tab
        Font prevFont = g.getFont();
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(12, 4 * scale)));
        g.setColor(new Color(245, 232, 215));
        String title = "INVENTARIO";
        int titleW = g.getFontMetrics().stringWidth(title);
        g.drawString(title, boxX + (boxW - titleW) / 2, boxY + (int) (7.5 * scale));

        // 4x3 grid of slots inside the parchment body
        int slotW = 14 * scale;
        int slotH = 15 * scale;
        int gapX = 3 * scale;
        int gapY = 3 * scale;

        int gridW = COLUMNS * slotW + (COLUMNS - 1) * gapX;
        int gridH = ROWS * slotH + (ROWS - 1) * gapY;
        int gridX = boxX + (boxW - gridW) / 2;
        int gridY = boxY + (int) (16 * scale) + ((boxH - (int) (20 * scale)) - gridH) / 2;

        List<InvSlot> slots = inventory.getSlots();
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, Math.max(11, 4 * scale)));

        for (int i = 0; i < Math.min(COLUMNS * ROWS, slots.size()); i++) {
            int col = i % COLUMNS;
            int row = i / COLUMNS;
            int sx = gridX + col * (slotW + gapX);
            int sy = gridY + row * (slotH + gapY);

            g.drawImage(slotBg, sx, sy, slotW, slotH, null);

            InvSlot slot = slots.get(i);
            InvItem item = slot.getItem();
            if (item != null) {
                BufferedImage icon = item.getTexture();
                int pad = Math.max(2, (int) (2.2 * scale));
                int iconSize = Math.min(slotW, slotH) - pad * 2;
                int ix = sx + (slotW - iconSize) / 2;
                int iy = sy + (slotH - iconSize) / 2;
                g.drawImage(icon, ix, iy, iconSize, iconSize, null);

                if (slot.getAmount() > 1) {
                    String amt = String.valueOf(slot.getAmount());
                    int tx = sx + slotW - g.getFontMetrics().stringWidth(amt) - (int) (1.5 * scale);
                    int ty = sy + slotH - (int) (1.5 * scale);
                    g.setColor(new Color(30, 30, 35, 220));
                    g.drawString(amt, tx + 1, ty + 1);
                    g.setColor(AMOUNT_COLOR);
                    g.drawString(amt, tx, ty);
                }
            }
        }
        g.setFont(prevFont);
    }
}
