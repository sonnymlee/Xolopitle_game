package com.xolopitle.scene;

import com.xolopitle.core.GlobalEnums;
import com.xolopitle.inventory.Inventory;
import com.xolopitle.save.SaveManager;
import com.xolopitle.world.Player;
import com.xolopitle.world.TileMapLayer;
import com.xolopitle.world.TileMapLoader;

import java.awt.Graphics2D;
import java.util.List;

/**
 * Port of scenes/localizacion.tscn.
 */
public class LocalizacionScene implements GameScene {
    private final List<TileMapLayer> layers;
    private final Inventory inventory;
    private final Player player;
    private GlobalEnums.Estado estado = GlobalEnums.Estado.EN_CURSO;

    public LocalizacionScene(Inventory sharedInventory) {
        this.layers = TileMapLoader.loadMap("localizacion");
        this.inventory = sharedInventory;
        this.player = new Player(86.0, 194.0, 100, sharedInventory);
    }

    @Override
    public String getTitle() {
        return "Localizacion (localizacion.tscn)";
    }

    @Override
    public Player getPlayer() {
        return player;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    @Override
    public GlobalEnums.Estado getEstado() {
        return estado;
    }

    @Override
    public void setEstado(GlobalEnums.Estado estado) {
        this.estado = estado;
    }

    @Override
    public void update(double dt, boolean up, boolean down, boolean left, boolean right) {
        if (estado == GlobalEnums.Estado.PAUSADA || estado == GlobalEnums.Estado.FINALIZADA) {
            return;
        }
        player.update(dt, up, down, left, right, layers);
    }

    @Override
    public void renderWorld(Graphics2D g) {
        for (TileMapLayer layer : layers) {
            layer.render(g);
        }
        player.render(g);
    }

    @Override
    public void onAcceptPressed() {}

    @Override
    public String onQuickSaveKeyG() {
        return SaveManager.save(inventory, player, estado, false);
    }

    @Override
    public String onQuickLoadKeyC() {
        estado = SaveManager.load(inventory, player, estado, false);
        return "Partida cargada (inventario)";
    }

    @Override
    public String onSaveKeyF5() {
        return SaveManager.save(inventory, player, estado, true);
    }

    @Override
    public String onLoadKeyF9() {
        estado = SaveManager.load(inventory, player, estado, true);
        return "Partida cargada";
    }
}
