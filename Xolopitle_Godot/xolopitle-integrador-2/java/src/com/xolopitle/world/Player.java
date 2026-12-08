package com.xolopitle.world;

import com.xolopitle.core.AssetManager;
import com.xolopitle.core.GlobalEnums;
import com.xolopitle.inventory.InvItem;
import com.xolopitle.inventory.Inventory;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Port of scenes/player.gd and scenes/player.tscn.
 */
public class Player {
    public enum State {
        IDLE,
        MOVERAB,
        MOVERAR,
        MOVERX
    }

    private static final int[] FRAMES_IDLE = {1, 1};
    private static final int[] FRAMES_MOVERAB = {1, 2, 0, 1, 2, 0};
    private static final int[] FRAMES_MOVERAR = {4, 5, 3, 4, 5, 3};
    private static final int[] FRAMES_MOVERX = {6, 7, 8, 6, 7, 6};
    private static final double ANIM_STEP = 0.1;
    private static final double COLLISION_RADIUS = 6.0;
    private static final double COLLISION_OFFSET_Y = -4.0;

    private double x;
    private double y;
    private int velocidad = 300;
    private double dinero = 100.0;
    private double crypt = 100.0;
    private GlobalEnums.Bando bando = GlobalEnums.Bando.NEUTRAL;
    private final Inventory inventory;

    private State state = State.IDLE;
    private boolean flipH = true;
    private double animTime = 0.0;

    public Player(double x, double y, int velocidad, Inventory inventory) {
        this.x = x;
        this.y = y;
        this.velocidad = velocidad;
        this.inventory = inventory;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getCollisionCenterX() {
        return x;
    }

    public double getCollisionCenterY() {
        return y + COLLISION_OFFSET_Y;
    }

    public double getCollisionRadius() {
        return COLLISION_RADIUS;
    }

    public int getVelocidad() {
        return velocidad;
    }

    public void setVelocidad(int velocidad) {
        this.velocidad = velocidad;
    }

    public double getDinero() {
        return dinero;
    }

    public void setDinero(double dinero) {
        this.dinero = dinero;
    }

    public double getCrypt() {
        return crypt;
    }

    public void setCrypt(double crypt) {
        this.crypt = crypt;
    }

    public GlobalEnums.Bando getBando() {
        return bando;
    }

    public void setBando(GlobalEnums.Bando bando) {
        this.bando = bando;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public State getState() {
        return state;
    }

    public void update(double dt, boolean up, boolean down, boolean left, boolean right, List<TileMapLayer> layers) {
        double dirX = (right ? 1.0 : 0.0) - (left ? 1.0 : 0.0);
        double dirY = (down ? 1.0 : 0.0) - (up ? 1.0 : 0.0);

        double len = Math.hypot(dirX, dirY);
        double vx = 0.0;
        double vy = 0.0;
        if (len > 0.0) {
            vx = (dirX / len) * velocidad;
            vy = (dirY / len) * velocidad;
        }

        // Slide collision along X then Y (matching CharacterBody2D.move_and_slide)
        double nextX = x + vx * dt;
        if (!collides(nextX, y, layers)) {
            x = nextX;
        }
        double nextY = y + vy * dt;
        if (!collides(x, nextY, layers)) {
            y = nextY;
        }

        if (dirX < -0.1) {
            flipH = true;
        } else if (dirX > 0.1) {
            flipH = false;
        }

        State prevState = state;
        if (dirX != 0.0 && state == State.IDLE) {
            state = State.MOVERX;
        } else if (vx == 0.0 && vy == 0.0 && state != State.IDLE) {
            state = State.IDLE;
        }
        if (dirY > 0.0 && state != State.MOVERAB) {
            state = State.MOVERAB;
        }
        if (dirY < 0.0 && state != State.MOVERAR) {
            state = State.MOVERAR;
        }

        if (state != prevState) {
            animTime = 0.0;
        } else {
            animTime = (animTime + dt) % 0.6;
        }
    }

    private boolean collides(double testX, double testY, List<TileMapLayer> layers) {
        if (layers == null) {
            return false;
        }
        for (TileMapLayer layer : layers) {
            if (layer.collidesWithCircle(testX, testY + COLLISION_OFFSET_Y, COLLISION_RADIUS)) {
                return true;
            }
        }
        return false;
    }

    public void collect(InvItem item) {
        inventory.insert(item);
    }

    private int currentFrameIndex() {
        int[] seq = switch (state) {
            case IDLE -> FRAMES_IDLE;
            case MOVERAB -> FRAMES_MOVERAB;
            case MOVERAR -> FRAMES_MOVERAR;
            case MOVERX -> FRAMES_MOVERX;
        };
        int idx = Math.min(seq.length - 1, (int) (animTime / ANIM_STEP));
        return seq[idx];
    }

    public void render(Graphics2D g) {
        BufferedImage frame = AssetManager.get().getPlayerFrame(currentFrameIndex(), flipH);
        int drawX = (int) Math.round(x - frame.getWidth() / 2.0);
        int drawY = (int) Math.round((y - 8.0) - frame.getHeight() / 2.0);
        g.drawImage(frame, drawX, drawY, null);
    }
}
