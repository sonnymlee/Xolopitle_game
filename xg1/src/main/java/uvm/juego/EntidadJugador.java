package uvm.juego;

import uvm.EstadoJugadorActual;
import uvm.InventarioRecursos;
import uvm.Tipor;

import java.awt.*;
import java.awt.image.BufferedImage;

public class EntidadJugador {
    public enum EstadoAnim { IDLE, MOVERAB, MOVERAR, MOVERX }

    public double x;
    public double y;
    public double vx;
    public double vy;

    private final EstadoJugadorActual estadoModelo;
    private final InventarioRecursos inventario;
    private final BufferedImage[] frames;

    private EstadoAnim anim = EstadoAnim.IDLE;
    private double tiempoAnim = 0.0;
    private boolean flipH = true;

    private static final int[] FRAMES_IDLE = {1};
    private static final int[] FRAMES_AB = {1, 2, 0, 1, 2, 0};
    private static final int[] FRAMES_AR = {4, 5, 3, 4, 5, 3};
    private static final int[] FRAMES_X = {6, 7, 8, 6, 7, 6};

    public EntidadJugador(double startX, double startY, EstadoJugadorActual estadoModelo, InventarioRecursos inventario) {
        this.x = startX;
        this.y = startY;
        this.estadoModelo = estadoModelo;
        this.inventario = inventario;
        this.inventario.agregar(Tipor.DINERO, 100);
        this.inventario.agregar(Tipor.CRIPTO, 100);
        this.frames = GestorRecursos.cortarSpritesheet(GestorRecursos.cargarImagen("sprite/t1.png"), 3, 4);
    }

    public EstadoJugadorActual getEstadoModelo() { return estadoModelo; }
    public InventarioRecursos getInventario() { return inventario; }

    public void actualizar(double dt, boolean arriba, boolean abajo, boolean izq, boolean der, MapaNivel mapa) {
        double dx = (der ? 1 : 0) - (izq ? 1 : 0);
        double dy = (abajo ? 1 : 0) - (arriba ? 1 : 0);
        double len = Math.hypot(dx, dy);
        if (len > 0) {
            dx /= len;
            dy /= len;
        }

        vx = dx * ConfigJuego.VELOCIDAD_JUGADOR;
        vy = dy * ConfigJuego.VELOCIDAD_JUGADOR;

        double radio = 5.5;
        double nextX = x + vx * dt;
        if (!mapa.colisionaCirculo(nextX, y - 4.0, radio)) {
            x = nextX;
        }
        double nextY = y + vy * dt;
        if (!mapa.colisionaCirculo(x, nextY - 4.0, radio)) {
            y = nextY;
        }

        boolean moviendose = len > 0.01;
        GestorAudio.get().setPasosJugador(moviendose);

        if (dx < -0.1) flipH = true;
        else if (dx > 0.1) flipH = false;

        if (!moviendose) {
            anim = EstadoAnim.IDLE;
        } else if (dy > 0.1) {
            anim = EstadoAnim.MOVERAB;
        } else if (dy < -0.1) {
            anim = EstadoAnim.MOVERAR;
        } else {
            anim = EstadoAnim.MOVERX;
        }

        tiempoAnim = (tiempoAnim + dt) % 0.6;
    }

    public void dibujar(Graphics2D g) {
        if (frames.length == 0) return;
        int[] seq;
        switch (anim) {
            case MOVERAB -> seq = FRAMES_AB;
            case MOVERAR -> seq = FRAMES_AR;
            case MOVERX -> seq = FRAMES_X;
            default -> seq = FRAMES_IDLE;
        }
        int idx = seq[Math.min(seq.length - 1, (int) (tiempoAnim / 0.1))];
        BufferedImage img = frames[idx];
        int w = img.getWidth();
        int h = img.getHeight();
        int drawX = (int) Math.round(x - w / 2.0);
        int drawY = (int) Math.round(y - 8.0 - h / 2.0);
        if (flipH) {
            g.drawImage(img, drawX + w, drawY, -w, h, null);
        } else {
            g.drawImage(img, drawX, drawY, w, h, null);
        }
    }
}
