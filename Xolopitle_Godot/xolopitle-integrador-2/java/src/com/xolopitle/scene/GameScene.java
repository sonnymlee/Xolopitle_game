package com.xolopitle.scene;

import com.xolopitle.core.GlobalEnums;
import com.xolopitle.inventory.Inventory;
import com.xolopitle.world.Player;

import java.awt.Graphics2D;

/**
 * Base contract for playable Godot scene ports (test.tscn, localizacion.tscn, Partida.tscn).
 */
public interface GameScene {
    String getTitle();

    Player getPlayer();

    Inventory getInventory();

    GlobalEnums.Estado getEstado();

    void setEstado(GlobalEnums.Estado estado);

    void update(double dt, boolean up, boolean down, boolean left, boolean right);

    void renderWorld(Graphics2D g);

    void onAcceptPressed();

    String onQuickSaveKeyG();

    String onQuickLoadKeyC();

    String onSaveKeyF5();

    String onLoadKeyF9();
}
