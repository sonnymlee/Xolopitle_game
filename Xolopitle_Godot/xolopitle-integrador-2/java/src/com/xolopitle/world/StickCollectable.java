package com.xolopitle.world;

import com.xolopitle.inventory.InvItem;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Port of stick_collectable.gd and scenes/stick_collectable.tscn.
 */
public class StickCollectable {
    private static final double SCALE = 0.5;
    private static final double INTERACT_RADIUS = 19.0 * SCALE;

    private final double x;
    private final double y;
    private final InvItem item;
    private final String hintLabel;

    private boolean collected = false;
    private double collectDelayTimer = -1.0;

    public StickCollectable(double x, double y, InvItem item, String hintLabel) {
        this.x = x;
        this.y = y;
        this.item = item;
        this.hintLabel = hintLabel;
    }

    public boolean isCollected() {
        return collected;
    }

    public void update(double dt, Player player) {
        if (collected) {
            return;
        }
        if (collectDelayTimer >= 0.0) {
            collectDelayTimer -= dt;
            if (collectDelayTimer <= 0.0) {
                collected = true;
            }
            return;
        }

        double dx = player.getCollisionCenterX() - x;
        double dy = player.getCollisionCenterY() - y;
        double sumR = player.getCollisionRadius() + INTERACT_RADIUS;
        if (dx * dx + dy * dy <= sumR * sumR) {
            player.collect(item);
            // Matches `await get_tree().create_timer(0.1).timeout; self.queue_free()`
            collectDelayTimer = 0.1;
        }
    }

    public void render(Graphics2D g) {
        if (!collected && item != null) {
            BufferedImage tex = item.getTexture();
            int w = (int) Math.round(tex.getWidth() * SCALE);
            int h = (int) Math.round(tex.getHeight() * SCALE);
            g.drawImage(tex, (int) Math.round(x - w / 2.0), (int) Math.round(y - h / 2.0), w, h, null);
        }

        // In test.tscn, StickCollectable has a child Label displaying controls even if collected (until freed, or as world sign)
        if (hintLabel != null && !hintLabel.isEmpty() && !collected) {
            Font prev = g.getFont();
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 4));
            g.setColor(Color.BLACK);
            String[] lines = hintLabel.split("\n");
            int baseX = (int) Math.round(x - 27);
            int baseY = (int) Math.round(y + 25);
            for (int i = 0; i < lines.length; i++) {
                g.drawString(lines[i], baseX, baseY + i * 5);
            }
            g.setFont(prev);
        }
    }
}
