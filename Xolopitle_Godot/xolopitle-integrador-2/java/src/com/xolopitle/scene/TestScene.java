package com.xolopitle.scene;

import com.xolopitle.core.GlobalEnums;
import com.xolopitle.inventory.InvItem;
import com.xolopitle.inventory.Inventory;
import com.xolopitle.inventory.ItemRegistry;
import com.xolopitle.save.SaveManager;
import com.xolopitle.world.Objetivo;
import com.xolopitle.world.Player;
import com.xolopitle.world.StickCollectable;
import com.xolopitle.world.TileMapLayer;
import com.xolopitle.world.TileMapLoader;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Port of scenes/test.tscn (Main Scene).
 */
public class TestScene implements GameScene {
    private final List<TileMapLayer> layers;
    private final Inventory inventory;
    private final Player player;
    private final List<StickCollectable> sticks = new ArrayList<>();
    private final Objetivo objetivo;
    private GlobalEnums.Estado estado = GlobalEnums.Estado.EN_CURSO;

    public TestScene(Inventory sharedInventory) {
        this.layers = TileMapLoader.loadMap("test");
        this.inventory = sharedInventory;
        this.player = new Player(49.0, -35.0, 90, sharedInventory);

        InvItem stick = ItemRegistry.get("res://inventory/Items/stick.tres");
        sticks.add(new StickCollectable(
                68.0, -90.0, stick,
                "i inventario\ng guardar partida\nc cargar partida"));
        sticks.add(new StickCollectable(124.0, -106.0, stick, null));
        sticks.add(new StickCollectable(93.0, -154.0, stick, null));

        this.objetivo = new Objetivo("Cadena de suministros", "Alta", 500, 125.0, -59.0);
    }

    @Override
    public String getTitle() {
        return "Escena Principal (test.tscn)";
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
        for (StickCollectable stick : sticks) {
            stick.update(dt, player);
        }
        objetivo.update(player);
    }

    @Override
    public void renderWorld(Graphics2D g) {
        for (TileMapLayer layer : layers) {
            layer.render(g);
        }
        for (StickCollectable stick : sticks) {
            stick.render(g);
        }
        objetivo.render(g);
        player.render(g);
    }

    @Override
    public void onAcceptPressed() {
        objetivo.onAcceptPressed();
    }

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
