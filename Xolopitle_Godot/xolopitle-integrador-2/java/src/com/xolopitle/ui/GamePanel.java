package com.xolopitle.ui;

import com.xolopitle.core.GlobalEnums;
import com.xolopitle.inventory.Inventory;
import com.xolopitle.scene.GameScene;
import com.xolopitle.scene.LocalizacionScene;
import com.xolopitle.scene.PartidaScene;
import com.xolopitle.scene.TestScene;
import com.xolopitle.world.Player;

import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.geom.AffineTransform;
import java.util.HashSet;
import java.util.Set;

/**
 * Main Java2D game canvas implementing Godot's 256x240 viewport, Camera2D (zoom 4x),
 * input actions, HUD, and fixed-rate game loop.
 */
public class GamePanel extends JPanel implements KeyListener {
    public static final int BASE_VIEWPORT_WIDTH = 256;
    public static final int BASE_VIEWPORT_HEIGHT = 240;
    public static final double DEFAULT_CAMERA_ZOOM = 4.0;
    private static final Color GODOT_CLEAR_COLOR = new Color(77, 77, 77);

    private final Inventory sharedInventory;
    private final InventoryUI inventoryUI;
    private final Set<Integer> pressedKeys = new HashSet<>();

    private GameScene currentScene;
    private double cameraZoom = DEFAULT_CAMERA_ZOOM;
    private long lastNanos;
    private String toastMessage = "";
    private double toastTimer = 0.0;

    public GamePanel() {
        this.sharedInventory = Inventory.createDefaultPlayerInventory();
        this.inventoryUI = new InventoryUI(sharedInventory);
        this.currentScene = new TestScene(sharedInventory);

        setPreferredSize(new Dimension(1024, 768));
        setBackground(GODOT_CLEAR_COLOR);
        setFocusable(true);
        addKeyListener(this);

        this.lastNanos = System.nanoTime();
        Timer timer = new Timer(16, e -> tick());
        timer.start();
    }

    private void tick() {
        long now = System.nanoTime();
        double dt = (now - lastNanos) / 1_000_000_000.0;
        lastNanos = now;
        if (dt > 0.05) {
            dt = 0.05;
        }

        if (toastTimer > 0.0) {
            toastTimer = Math.max(0.0, toastTimer - dt);
        }

        boolean up = pressedKeys.contains(KeyEvent.VK_W) || pressedKeys.contains(KeyEvent.VK_UP);
        boolean down = pressedKeys.contains(KeyEvent.VK_S) || pressedKeys.contains(KeyEvent.VK_DOWN);
        boolean left = pressedKeys.contains(KeyEvent.VK_A) || pressedKeys.contains(KeyEvent.VK_LEFT);
        boolean right = pressedKeys.contains(KeyEvent.VK_D) || pressedKeys.contains(KeyEvent.VK_RIGHT);

        currentScene.update(dt, up, down, left, right);
        repaint();
    }

    private void showToast(String msg) {
        if (msg != null && !msg.isEmpty()) {
            this.toastMessage = msg;
            this.toastTimer = 2.5;
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;

        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Godot Camera2D: position=(0,1), offset=(0,-10), zoom=(4,4) over 256x240 viewport scaled to window
        double viewportScale = (double) h / BASE_VIEWPORT_HEIGHT;
        double totalScale = viewportScale * cameraZoom;

        Player player = currentScene.getPlayer();
        double camX = player.getX();
        double camY = player.getY() - 9.0;

        AffineTransform savedTx = g.getTransform();
        g.translate(w / 2.0, h / 2.0);
        g.scale(totalScale, totalScale);
        g.translate(-camX, -camY);

        currentScene.renderWorld(g);

        g.setTransform(savedTx);

        // Screen-space Inventory UI & HUD
        inventoryUI.render(g, w, h);
        renderHud(g, w, h);
    }

    private void renderHud(Graphics2D g, int w, int h) {
        Player p = currentScene.getPlayer();

        g.setColor(new Color(20, 22, 28, 185));
        g.fillRect(0, 0, w, 34);

        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        g.setColor(new Color(240, 240, 245));
        String leftInfo = String.format("%s  |  Estado: %s  |  Dinero: %.0f  |  Crypt: %.0f",
                currentScene.getTitle(), currentScene.getEstado().name(), p.getDinero(), p.getCrypt());
        g.drawString(leftInfo, 12, 22);

        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g.setColor(new Color(195, 210, 225));
        String rightHint = "[1] Test  [2] Localizacion  [3] Partida  |  [I] Inv  [G/C] Guardar/Cargar  [F5/F9] Completo";
        int rw = g.getFontMetrics().stringWidth(rightHint);
        if (w - rw - 12 > g.getFontMetrics().stringWidth(leftInfo) + 40) {
            g.drawString(rightHint, w - rw - 12, 22);
        }

        // Bottom control strip
        g.setColor(new Color(20, 22, 28, 165));
        g.fillRect(0, h - 24, w, 24);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g.setColor(new Color(220, 225, 230));
        String controls = String.format(
                "WASD/Flechas: Mover  |  Enter: Interactuar  |  P: Pausar  |  +/-: Zoom (%.1fx)  R: Reset Zoom",
                cameraZoom);
        g.drawString(controls, 12, h - 8);

        if (currentScene.getEstado() == GlobalEnums.Estado.PAUSADA) {
            g.setColor(new Color(0, 0, 0, 120));
            g.fillRect(0, 34, w, h - 58);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
            String paused = "PAUSA (Pulsa P para continuar)";
            int pw = g.getFontMetrics().stringWidth(paused);
            g.setColor(Color.WHITE);
            g.drawString(paused, (w - pw) / 2, h / 2);
        }

        if (toastTimer > 0.0 && !toastMessage.isEmpty()) {
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
            int tw = g.getFontMetrics().stringWidth(toastMessage) + 24;
            int tx = (w - tw) / 2;
            int ty = 46;
            g.setColor(new Color(32, 110, 82, 230));
            g.fillRoundRect(tx, ty, tw, 30, 8, 8);
            g.setColor(Color.WHITE);
            g.drawString(toastMessage, tx + 12, ty + 20);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        boolean firstPress = pressedKeys.add(code);
        if (!firstPress) {
            return;
        }

        switch (code) {
            case KeyEvent.VK_I -> inventoryUI.toggle();
            case KeyEvent.VK_ENTER, KeyEvent.VK_SPACE -> currentScene.onAcceptPressed();
            case KeyEvent.VK_G -> showToast(currentScene.onQuickSaveKeyG());
            case KeyEvent.VK_C -> showToast(currentScene.onQuickLoadKeyC());
            case KeyEvent.VK_F5 -> showToast(currentScene.onSaveKeyF5());
            case KeyEvent.VK_F9 -> showToast(currentScene.onLoadKeyF9());
            case KeyEvent.VK_P -> {
                if (currentScene.getEstado() == GlobalEnums.Estado.PAUSADA) {
                    currentScene.setEstado(GlobalEnums.Estado.EN_CURSO);
                    showToast("Partida reanudada");
                } else {
                    currentScene.setEstado(GlobalEnums.Estado.PAUSADA);
                    showToast("Partida pausada");
                }
            }
            case KeyEvent.VK_1 -> {
                currentScene = new TestScene(sharedInventory);
                showToast("Escena: test.tscn");
            }
            case KeyEvent.VK_2 -> {
                currentScene = new LocalizacionScene(sharedInventory);
                showToast("Escena: localizacion.tscn");
            }
            case KeyEvent.VK_3 -> {
                currentScene = new PartidaScene(sharedInventory);
                showToast("Escena: Partida.tscn");
            }
            case KeyEvent.VK_PLUS, KeyEvent.VK_EQUALS, KeyEvent.VK_ADD ->
                    cameraZoom = Math.min(8.0, cameraZoom + 0.5);
            case KeyEvent.VK_MINUS, KeyEvent.VK_SUBTRACT ->
                    cameraZoom = Math.max(1.0, cameraZoom - 0.5);
            case KeyEvent.VK_R -> cameraZoom = DEFAULT_CAMERA_ZOOM;
            default -> {}
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        pressedKeys.remove(e.getKeyCode());
    }

    @Override
    public void keyTyped(KeyEvent e) {}
}
