package uvm.juego;

import uvm.Objetivo;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

public class EntidadObjetivo {
    private static final String[] COMANDOS_FALSOS = {
            "sudo apt-get install hack_tools",
            "Bypassing firewall...",
            "Decrypting AES-256 keys...",
            "Injecting payload...",
            "Accessing mainframe...",
            "Extracting sensitive data..."
    };

    private static final Random RNG = new Random();

    public double x;
    public double y;

    private final Objetivo modelo;
    private final BufferedImage sprite;

    private final double tiempoHackeo = 4.0;
    private double tiempoRestante = 0.0;
    private boolean jugadorCerca = false;
    private boolean estaHackeando = false;
    private int puntosHackeo = 0;
    private String textoInfo = "";

    public EntidadObjetivo(int id, double x, double y) {
        this.x = x;
        this.y = y;
        this.modelo = new Objetivo(id, "Cadena de suministros", "Terminal", 500, 10, false);
        this.sprite = GestorRecursos.cargarImagen("sprite/pc.png");
    }

    public Objetivo getModelo() { return modelo; }
    public boolean estaCompletado() { return modelo.isCompletado(); }
    public boolean estaHackeando() { return estaHackeando; }
    public boolean isJugadorCerca() { return jugadorCerca; }
    public String getTextoInfo() { return textoInfo; }
    public double getProgresoHackeo() {
        if (!estaHackeando) return 0.0;
        return Math.max(0.0, Math.min(1.0, 1.0 - (tiempoRestante / tiempoHackeo)));
    }

    /**
     * Retorna puntos ganados si se completó en este tick, 0 en caso contrario.
     */
    public int actualizar(double dt, EntidadJugador jugador) {
        if (modelo.isCompletado()) return 0;

        double dist = Math.hypot(x - jugador.x, (y + 2.0) - (jugador.y - 4.0));
        boolean cercaAhora = dist <= 18.0;

        if (cercaAhora && !jugadorCerca) {
            jugadorCerca = true;
            textoInfo = "Presiona ENTER para hackear";
        } else if (!cercaAhora && jugadorCerca) {
            jugadorCerca = false;
            if (estaHackeando) {
                cancelarHackeo();
            }
            textoInfo = "";
        }

        if (estaHackeando) {
            tiempoRestante -= dt;
            if (tiempoRestante <= 0.0) {
                estaHackeando = false;
                modelo.marcarCompletado();
                GestorAudio.get().setTecladoHackeo(false);
                return modelo.getValor() + puntosHackeo;
            }
        }
        return 0;
    }

    public void presionarEnter() {
        if (jugadorCerca && !modelo.isCompletado() && !estaHackeando) {
            estaHackeando = true;
            puntosHackeo = 0;
            tiempoRestante = tiempoHackeo;
            textoInfo = "Iniciando hackeo...\nPresiona ESPACIO rapido!";
            GestorAudio.get().setTecladoHackeo(true);
        }
    }

    public void presionarEspacio() {
        if (jugadorCerca && !modelo.isCompletado() && estaHackeando) {
            puntosHackeo += 10;
            String cmd = COMANDOS_FALSOS[RNG.nextInt(COMANDOS_FALSOS.length)];
            textoInfo = "[HACKEANDO...] " + cmd + "\nESPACIO: " + puntosHackeo + " pts";
        }
    }

    public void cancelarHackeo() {
        estaHackeando = false;
        tiempoRestante = 0.0;
        puntosHackeo = 0;
        textoInfo = "Hackeo cancelado.\nENTER para reintentar";
        GestorAudio.get().setTecladoHackeo(false);
    }

    public void dibujar(Graphics2D g) {
        if (sprite == null) return;
        int w = Math.max(8, (int) Math.round(sprite.getWidth() * 0.019));
        int h = Math.max(8, (int) Math.round(sprite.getHeight() * 0.019));
        g.drawImage(sprite, (int) Math.round(x - w / 2.0), (int) Math.round(y - h / 2.0), w, h, null);
    }
}
