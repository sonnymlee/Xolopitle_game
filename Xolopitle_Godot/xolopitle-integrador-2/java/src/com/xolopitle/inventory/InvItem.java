package com.xolopitle.inventory;

import com.xolopitle.core.AssetManager;

import java.awt.image.BufferedImage;
import java.util.Objects;

/**
 * Port of inventory/inventory_item.gd (InvItem).
 */
public class InvItem {
    private final String id;
    private final String name;
    private final String resourcePath;
    private final String textureAssetPath;

    public InvItem(String id, String name, String resourcePath, String textureAssetPath) {
        this.id = id;
        this.name = name;
        this.resourcePath = resourcePath;
        this.textureAssetPath = textureAssetPath;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getResourcePath() {
        return resourcePath;
    }

    public String getTextureAssetPath() {
        return textureAssetPath;
    }

    public BufferedImage getTexture() {
        return AssetManager.get().loadImage(textureAssetPath);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof InvItem other)) return false;
        return Objects.equals(resourcePath, other.resourcePath);
    }

    @Override
    public int hashCode() {
        return Objects.hash(resourcePath);
    }
}
