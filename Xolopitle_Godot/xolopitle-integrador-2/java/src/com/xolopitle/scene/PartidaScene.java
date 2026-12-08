package com.xolopitle.scene;

import com.xolopitle.core.GlobalEnums;
import com.xolopitle.inventory.InvItem;
import com.xolopitle.inventory.Inventory;
import com.xolopitle.inventory.ItemRegistry;
import com.xolopitle.save.SaveManager;
import com.xolopitle.world.Objetivo;
import com.xolopitle.world.Player;
import com.xolopitle.world.StickCollectable;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Port of scenes/Partida.tscn and scenes/partida.gd.
 */
public class PartidaScene implements GameScene {
    private final Inventory inventory;
    private final Player player;
    private final StickCollectable stickCollectable;
    private final List<Objetivo> objetivos = new ArrayList<>();
    private GlobalEnums.Estado estado = GlobalEnums.Estado.NO_INICIADA;

    public PartidaScene(Inventory sharedInventory) {
        this.inventory = sharedInventory;
        this.player = new Player(100.0, 100.0, 300, sharedInventory);
        InvItem stick = ItemRegistry.get("res://inventory/Items/stick.tres");
        this.stickCollectable = new StickCollectable(150.0, 100.0, stick, null);

        iniciarPartida();
    }

    private void iniciarPartida() {
        objetivos.clear();
        objetivos.add(new Objetivo("Banco", "Alta", 500, 200.0, 50.0));
        objetivos.add(new Objetivo("Hospital", "Media", 500, 50.0, 180.0));
        objetivos.add(new Objetivo("Cadena de suministros", "Alta", 500, 200.0, 180.0));
        estado = GlobalEnums.Estado.EN_CURSO;
    }

    @Override
    public String getTitle() {
        return "Partida (Partida.tscn)";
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
        player.update(dt, up, down, left, right, Collections.emptyList());
        stickCollectable.update(dt, player);
        for (Objetivo o : objetivos) {
            o.update(player);
        }
    }

    @Override
    public void renderWorld(Graphics2D g) {
        // Subtle grid ground for Partida.tscn (which has no TileMapLayer)
        g.setColor(new Color(44, 62, 56));
        g.fillRect(-100, -100, 500, 500);
        g.setColor(new Color(54, 74, 68));
        for (int gx = 0; gx <= 256; gx += 16) {
            g.drawLine(gx, 0, gx, 240);
        }
        for (int gy = 0; gy <= 240; gy += 16) {
            g.drawLine(0, gy, 256, gy);
        }

        stickCollectable.render(g);
        for (Objetivo o : objetivos) {
            o.render(g);
        }
        player.render(g);
    }

    @Override
    public void onAcceptPressed() {
        for (Objetivo o : objetivos) {
            o.onAcceptPressed();
        }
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
