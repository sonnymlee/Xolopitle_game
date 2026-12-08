package com.xolopitle.world;

import com.xolopitle.core.AssetManager;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Port of scenes/objetivo.gd and scenes/objetivo.tscn.
 */
public class Objetivo {
    private static final double RADIUS = 10.0;

    private final String nombre;
    private final String dificultad;
    private final int valor;
    private final double x;
    private final double y;

    private boolean completado = false;
    private boolean jugadorCerca = false;
    private boolean infoVisible = false;
    private String infoText = "";

    public Objetivo(String nombre, String dificultad, int valor, double x, double y) {
        this.nombre = nombre;
        this.dificultad = dificultad;
        this.valor = valor;
        this.x = x;
        this.y = y;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDificultad() {
        return dificultad;
    }

    public int getValor() {
        return valor;
    }

    public boolean isCompletado() {
        return completado;
    }

    public void update(Player player) {
        double dx = player.getCollisionCenterX() - x;
        double dy = player.getCollisionCenterY() - y;
        double sumR = player.getCollisionRadius() + RADIUS;
        boolean inside = (dx * dx + dy * dy) <= (sumR * sumR);

        if (inside && !jugadorCerca) {
            jugadorCerca = true;
            infoText = "Presiona Enter para interactuar";
            infoVisible = true;
        } else if (!inside && jugadorCerca) {
            jugadorCerca = false;
            infoVisible = false;
        }
    }

    public void onAcceptPressed() {
        if (jugadorCerca) {
            infoText = "Objetivo: " + nombre + "\nDificultad: " + dificultad;
            infoVisible = true;
        }
    }

    public void render(Graphics2D g) {
        BufferedImage icon = AssetManager.get().loadImage("assets/sprite/EXCLAMACIÓN.png");
        g.drawImage(icon, (int) Math.round(x - icon.getWidth() / 2.0), (int) Math.round(y - icon.getHeight() / 2.0), null);

        if (infoVisible && !infoText.isEmpty()) {
            Font prev = g.getFont();
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 4));
            String[] lines = infoText.split("\n");
            int baseX = (int) Math.round(x - 16);
            int baseY = (int) Math.round(y - 16);

            // Subtle translucent pill behind label for legibility
            g.setColor(new Color(255, 255, 240, 210));
            int boxW = 0;
            for (String line : lines) {
                boxW = Math.max(boxW, g.getFontMetrics().stringWidth(line) + 4);
            }
            int boxH = lines.length * 5 + 3;
            g.fillRoundRect(baseX - 2, baseY - 4, boxW, boxH, 2, 2);

            g.setColor(Color.BLACK);
            for (int i = 0; i < lines.length; i++) {
                g.drawString(lines[i], baseX, baseY + i * 5);
            }
            g.setFont(prev);
        }
    }
}
