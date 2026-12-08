package com.xolopitle.inventory;

import com.xolopitle.core.AssetManager;

import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

/**
 * Registry resolving Godot item resource paths (res://inventory/Items/*.tres) to InvItem objects.
 */
public final class ItemRegistry {
    private static final Map<String, InvItem> CACHE = new HashMap<>();

    static {
        register("stick", "stick", "res://inventory/Items/stick.tres", "assets/items/item988.png");
        register("Capa_Bosque", "Capa del bosque", "res://inventory/Items/Capa_Bosque.tres", "assets/items/item891.png");
        register("Lanza_Cobre", "Lanza de cobre", "res://inventory/Items/Lanza_Cobre.tres", "assets/items/item115.png");
        register("Pinzas", "Pinzas", "res://inventory/Items/Pinzas.tres", "assets/items/item709.png");
        register("Violin", "violin", "res://inventory/Items/Violin.tres", "assets/items/item840.png");
    }

    private ItemRegistry() {}

    private static void register(String id, String name, String resourcePath, String texturePath) {
        CACHE.put(resourcePath, new InvItem(id, name, resourcePath, texturePath));
        CACHE.put(id, CACHE.get(resourcePath));
    }

    public static InvItem get(String keyOrResourcePath) {
        if (keyOrResourcePath == null || keyOrResourcePath.isBlank()) {
            return null;
        }
        InvItem existing = CACHE.get(keyOrResourcePath);
        if (existing != null) {
            return existing;
        }
        String resourcePath = keyOrResourcePath.startsWith("res://")
                ? keyOrResourcePath
                : "res://inventory/Items/" + keyOrResourcePath + ".tres";
        existing = CACHE.get(resourcePath);
        if (existing != null) {
            return existing;
        }

        String fileName = resourcePath.substring(resourcePath.lastIndexOf('/') + 1);
        String id = fileName.endsWith(".tres") ? fileName.substring(0, fileName.length() - 5) : fileName;
        String texturePath = "assets/items/" + id + ".png";
        if (!Files.exists(AssetManager.get().resolveAsset(texturePath))) {
            return null;
        }
        String displayName = capitalizeItemId(id);
        InvItem created = new InvItem(id, displayName, resourcePath, texturePath);
        CACHE.put(resourcePath, created);
        CACHE.put(id, created);
        return created;
    }

    private static String capitalizeItemId(String id) {
        if (id.startsWith("item") && id.length() > 4) {
            return "Item " + id.substring(4);
        }
        return Character.toUpperCase(id.charAt(0)) + id.substring(1).replace('_', ' ');
    }
}
