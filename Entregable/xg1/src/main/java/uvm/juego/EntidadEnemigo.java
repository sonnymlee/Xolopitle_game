package uvm.juego;

import uvm.Bando;
import uvm.Personaje;

import java.awt.*;
import java.awt.image.BufferedImage;

public class EntidadEnemigo {
    public enum EstadoIA { IDLE, CHASE, RETURN }

    public double x;
    public double y;
    public double spawnX;
    public double spawnY;

    private final Personaje modelo;
    private final BufferedImage[] frames;

    private EstadoIA estado = EstadoIA.IDLE;
    private double tiempoAnim = 0.0;
    private boolean flipH = true;
    private boolean moviendose = false;

    private double timerRuta = 0.0;
    private double objetivoPasoX;
    private double objetivoPasoY;

    private static final int[] FRAMES_IDLE = {1};
    private static final int[] FRAMES_AB = {1, 2, 0, 1, 2, 0};
    private static final int[] FRAMES_X = {6, 7, 8, 6, 7, 6};

    public EntidadEnemigo(int id, double startX, double startY) {
        this.x = startX;
        this.y = startY;
        this.spawnX = startX;
        this.spawnY = startY;
        this.objetivoPasoX = startX;
        this.objetivoPasoY = startY;
        this.modelo = new Personaje(id, "Guardia " + id, "Patrulla", Bando.ENEMIGO, 0, 80, true);
        this.frames = GestorRecursos.cortarSpritesheet(GestorRecursos.cargarImagen("sprite/e1.png"), 3, 4);
    }

    public Personaje getModelo() { return modelo; }
    public boolean estaMoviendose() { return moviendose; }

    public double distanciaA(double px, double py) {
        return Math.hypot(x - px, y - py);
    }

    public boolean tocaJugador(EntidadJugador jugador) {
        // Hitbox equivalente a la cápsula de enemigo + jugador en Godot
        double dx = x - jugador.x;
        double dy = (y - 8.0) - (jugador.y - 7.0);
        return (dx * dx + dy * dy) <= (12.0 * 12.0);
    }

    public void actualizar(double dt, EntidadJugador jugador, MapaNivel mapa) {
        moviendose = false;
        double distJugador = distanciaA(jugador.x, jugador.y);
        double distJugadorSpawn = Math.hypot(jugador.x - spawnX, jugador.y - spawnY);
        double distPropiaSpawn = Math.hypot(x - spawnX, y - spawnY);

        boolean jugadorEnTerritorio = distJugadorSpawn <= ConfigJuego.RADIO_TERRITORIO_ENEMIGO;
        boolean enemigoEnTerritorio = distPropiaSpawn <= ConfigJuego.RADIO_TERRITORIO_ENEMIGO;

        if (distJugador <= ConfigJuego.RANGO_AGGRO_ENEMIGO && (jugadorEnTerritorio || enemigoEnTerritorio)) {
            estado = EstadoIA.CHASE;
            moverHacia(dt, jugador.x, jugador.y, mapa);
            moviendose = true;
        } else if (distPropiaSpawn > 32.0) {
            estado = EstadoIA.RETURN;
            moverHacia(dt, spawnX, spawnY, mapa);
            moviendose = true;
        } else {
            estado = EstadoIA.IDLE;
        }

        tiempoAnim = (tiempoAnim + dt) % 0.6;
    }

    private void moverHacia(double dt, double targetX, double targetY, MapaNivel mapa) {
        timerRuta -= dt;
        if (timerRuta <= 0.0) {
            timerRuta = 0.18;
            double[] paso = mapa.calcularSiguientePaso(x, y - 4.0, targetX, targetY - 4.0);
            objetivoPasoX = paso[0];
            objetivoPasoY = paso[1] + 4.0;
        }

        double dx = objetivoPasoX - x;
        double dy = objetivoPasoY - y;
        double dist = Math.hypot(dx, dy);
        if (dist < 2.0) {
            dx = targetX - x;
            dy = targetY - y;
            dist = Math.hypot(dx, dy);
        }
        if (dist > 0.01) {
            double vx = (dx / dist) * ConfigJuego.VELOCIDAD_ENEMIGO;
            double vy = (dy / dist) * ConfigJuego.VELOCIDAD_ENEMIGO;
            double radio = 5.5;
            double nx = x + vx * dt;
            if (!mapa.colisionaCirculo(nx, y - 4.0, radio)) {
                x = nx;
            }
            double ny = y + vy * dt;
            if (!mapa.colisionaCirculo(x, ny - 4.0, radio)) {
                y = ny;
            }
            if (vx < -0.5) flipH = true;
            else if (vx > 0.5) flipH = false;
        }
    }

    public void dibujar(Graphics2D g) {
        if (frames.length == 0) return;
        int[] seq;
        switch (estado) {
            case CHASE -> seq = FRAMES_X;
            case RETURN -> seq = FRAMES_AB;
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
