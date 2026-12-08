package com.xolopitle.core;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Resolves project asset and data directories and caches images, sprite frames, and tiles.
 */
public final class AssetManager {
    private static final AssetManager INSTANCE = new AssetManager();

    private final Path projectRoot;
    private final Path javaRoot;
    private final Map<String, BufferedImage> imageCache = new HashMap<>();
    private final Map<Long, BufferedImage> tileCache = new HashMap<>();
    private BufferedImage[][] playerFrames;
    private BufferedImage[][] playerFramesFlipped;
    private BufferedImage invPanelBg;
    private BufferedImage invSlotBg;

    private AssetManager() {
        this.projectRoot = detectProjectRoot();
        this.javaRoot = projectRoot.resolve("java");
    }

    public static AssetManager get() {
        return INSTANCE;
    }

    private static Path detectProjectRoot() {
        Path cwd = Paths.get("").toAbsolutePath().normalize();
        if (Files.isDirectory(cwd.resolve("assets")) && Files.isDirectory(cwd.resolve("java"))) {
            return cwd;
        }
        if (cwd.getFileName() != null && cwd.getFileName().toString().equals("java")
                && Files.isDirectory(cwd.getParent().resolve("assets"))) {
            return cwd.getParent();
        }
        Path probe = cwd;
        for (int i = 0; i < 4 && probe != null; i++) {
            if (Files.isDirectory(probe.resolve("assets")) && Files.isDirectory(probe.resolve("java"))) {
                return probe;
            }
            probe = probe.getParent();
        }
        return cwd;
    }

    public Path getProjectRoot() {
        return projectRoot;
    }

    public Path getJavaRoot() {
        return javaRoot;
    }

    public Path resolveAsset(String relativePath) {
        return projectRoot.resolve(relativePath);
    }

    public Path resolveData(String relativePath) {
        return javaRoot.resolve("data").resolve(relativePath);
    }

    public String readTextFile(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    public BufferedImage loadImage(String relativeAssetPath) {
        return imageCache.computeIfAbsent(relativeAssetPath, key -> {
            Path p = resolveAsset(key);
            try {
                BufferedImage img = ImageIO.read(p.toFile());
                if (img == null) {
                    throw new IOException("Unsupported image: " + p);
                }
                return img;
            } catch (IOException e) {
                throw new RuntimeException("Failed to load image: " + p, e);
            }
        });
    }

    public BufferedImage getTile(int ax, int ay) {
        long key = (((long) ax) << 32) | (ay & 0xFFFFFFFFL);
        return tileCache.computeIfAbsent(key, k -> {
            BufferedImage atlas = loadImage("assets/tiles/hyptosis_tile-art-batch-1.png");
            int sx = ax * 16;
            int sy = ay * 16;
            if (sx < 0 || sy < 0 || sx + 16 > atlas.getWidth() || sy + 16 > atlas.getHeight()) {
                return new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            }
            return atlas.getSubimage(sx, sy, 16, 16);
        });
    }

    /**
     * Slices t1.png (56x79) into hframes=3, vframes=4 matching player.tscn.
     */
    public BufferedImage getPlayerFrame(int frameIndex, boolean flipH) {
        ensurePlayerFrames();
        int idx = Math.max(0, Math.min(11, frameIndex));
        int row = idx / 3;
        int col = idx % 3;
        return flipH ? playerFramesFlipped[row][col] : playerFrames[row][col];
    }

    private void ensurePlayerFrames() {
        if (playerFrames != null) {
            return;
        }
        BufferedImage sheet = loadImage("assets/sprite/t1.png");
        int w = sheet.getWidth();
        int h = sheet.getHeight();
        int cols = 3;
        int rows = 4;
        playerFrames = new BufferedImage[rows][cols];
        playerFramesFlipped = new BufferedImage[rows][cols];

        for (int r = 0; r < rows; r++) {
            int y0 = (r * h) / rows;
            int y1 = ((r + 1) * h) / rows;
            for (int c = 0; c < cols; c++) {
                int x0 = (c * w) / cols;
                int x1 = ((c + 1) * w) / cols;
                BufferedImage frame = sheet.getSubimage(x0, y0, x1 - x0, y1 - y0);
                playerFrames[r][c] = frame;

                BufferedImage flipped = new BufferedImage(frame.getWidth(), frame.getHeight(), BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = flipped.createGraphics();
                AffineTransform tx = AffineTransform.getScaleInstance(-1, 1);
                tx.translate(-frame.getWidth(), 0);
                g.drawImage(frame, tx, null);
                g.dispose();
                playerFramesFlipped[r][c] = flipped;
            }
        }
    }

    public BufferedImage getInventoryPanelBg() {
        if (invPanelBg == null) {
            BufferedImage src = loadImage("assets/UiCozyFree.png/Cuadro principal.png");
            // Inv_UI NinePatchRect region_rect = Rect2(3, 4, 87, 80)
            invPanelBg = src.getSubimage(3, 4, 87, 80);
        }
        return invPanelBg;
    }

    public BufferedImage getInventorySlotBg() {
        if (invSlotBg == null) {
            BufferedImage src = loadImage("assets/UiCozyFree.png/UiCozyFree.png");
            // slot_inventario.tscn region_rect = Rect2(164.59, 100.46, 22.85, 24.04)
            invSlotBg = src.getSubimage(164, 100, 23, 24);
        }
        return invSlotBg;
    }
}
