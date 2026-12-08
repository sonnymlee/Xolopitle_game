package com.xolopitle.world;

import com.xolopitle.core.AssetManager;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Port of Godot TileMapLayer with atlas rendering and 16x16 tile collision polygons.
 */
public class TileMapLayer {
    public record Cell(int x, int y, int ax, int ay) {}

    private final String name;
    private final int tileSize;
    private final List<Cell> cells = new ArrayList<>();
    private final Set<Long> solidCells = new HashSet<>();

    public TileMapLayer(String name, int tileSize) {
        this.name = name;
        this.tileSize = tileSize;
    }

    public String getName() {
        return name;
    }

    public int getTileSize() {
        return tileSize;
    }

    public void addCell(int x, int y, int ax, int ay, boolean solid) {
        cells.add(new Cell(x, y, ax, ay));
        if (solid) {
            solidCells.add(packCoord(x, y));
        }
    }

    public boolean isSolidCell(int cellX, int cellY) {
        return solidCells.contains(packCoord(cellX, cellY));
    }

    public boolean collidesWithCircle(double cx, double cy, double radius) {
        if (solidCells.isEmpty()) {
            return false;
        }
        int minCellX = (int) Math.floor((cx - radius) / tileSize);
        int maxCellX = (int) Math.floor((cx + radius) / tileSize);
        int minCellY = (int) Math.floor((cy - radius) / tileSize);
        int maxCellY = (int) Math.floor((cy + radius) / tileSize);

        for (int ty = minCellY; ty <= maxCellY; ty++) {
            for (int tx = minCellX; tx <= maxCellX; tx++) {
                if (!isSolidCell(tx, ty)) {
                    continue;
                }
                double rx0 = tx * (double) tileSize;
                double ry0 = ty * (double) tileSize;
                double rx1 = rx0 + tileSize;
                double ry1 = ry0 + tileSize;

                double closestX = Math.max(rx0, Math.min(cx, rx1));
                double closestY = Math.max(ry0, Math.min(cy, ry1));
                double dx = cx - closestX;
                double dy = cy - closestY;
                if (dx * dx + dy * dy < radius * radius) {
                    return true;
                }
            }
        }
        return false;
    }

    public void render(Graphics2D g) {
        AssetManager assets = AssetManager.get();
        for (Cell cell : cells) {
            BufferedImage tile = assets.getTile(cell.ax(), cell.ay());
            g.drawImage(tile, cell.x() * tileSize, cell.y() * tileSize, tileSize, tileSize, null);
        }
    }

    private static long packCoord(int x, int y) {
        return (((long) x) << 32) | (y & 0xFFFFFFFFL);
    }
}
