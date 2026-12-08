package com.xolopitle.world;

import com.xolopitle.core.AssetManager;
import com.xolopitle.core.SimpleJson;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Loads exported Godot TileMapLayer JSON files from java/data/maps/.
 */
public final class TileMapLoader {
    private TileMapLoader() {}

    @SuppressWarnings("unchecked")
    public static List<TileMapLayer> loadMap(String mapName) {
        Path path = AssetManager.get().resolveData("maps/" + mapName + ".json");
        try {
            String raw = AssetManager.get().readTextFile(path);
            Map<String, Object> root = SimpleJson.parseObject(raw);
            int tileSize = ((Number) root.getOrDefault("tileSize", 16)).intValue();
            List<Object> layerObjs = (List<Object>) root.get("layers");
            List<TileMapLayer> result = new ArrayList<>();
            if (layerObjs == null) {
                return result;
            }
            for (Object lo : layerObjs) {
                Map<String, Object> layerMap = (Map<String, Object>) lo;
                String name = String.valueOf(layerMap.getOrDefault("name", "layer"));
                Set<Long> solidAtlas = new HashSet<>();
                Object solidObj = layerMap.get("solidAtlas");
                if (solidObj instanceof List<?> solidList) {
                    for (Object pairObj : solidList) {
                        if (pairObj instanceof List<?> pair && pair.size() >= 2) {
                            int ax = ((Number) pair.get(0)).intValue();
                            int ay = ((Number) pair.get(1)).intValue();
                            solidAtlas.add((((long) ax) << 32) | (ay & 0xFFFFFFFFL));
                        }
                    }
                }
                TileMapLayer layer = new TileMapLayer(name, tileSize);
                Object cellsObj = layerMap.get("cells");
                if (cellsObj instanceof List<?> cells) {
                    for (Object cellObj : cells) {
                        Map<String, Object> c = (Map<String, Object>) cellObj;
                        int x = ((Number) c.get("x")).intValue();
                        int y = ((Number) c.get("y")).intValue();
                        int ax = ((Number) c.get("ax")).intValue();
                        int ay = ((Number) c.get("ay")).intValue();
                        long key = (((long) ax) << 32) | (ay & 0xFFFFFFFFL);
                        layer.addCell(x, y, ax, ay, solidAtlas.contains(key));
                    }
                }
                result.add(layer);
            }
            return result;
        } catch (IOException e) {
            throw new RuntimeException("Failed to load map: " + path, e);
        }
    }
}
