package uvm.juego;

import uvm.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class PantallaJuego extends JPanel implements ActionListener {
    public enum Escena { MENU_INICIO, OPCIONES, INTRO, JUGANDO, GAME_OVER, LEADERBOARD }

    private static final String[] LEYENDAS_INTRO = {
            "Eres uno de muchos hackers en esta ciudad.",
            "Muévete lo más ágil posible con WASD para que los guardias no te atrapen.",
            "Tu objetivo es hackear información de suma importancia con la tecla ESPACIO lo más rápido que puedas.",
            "Buena suerte ahí afuera, hacker >;)"
    };

    private final VentanaJuego ventana;
    private final GestorPuntajes gestorPuntajes = new GestorPuntajes();
    private final MapaNivel mapa = new MapaNivel();
    private final Random rng = new Random();

    // Assets de interfaz
    private final BufferedImage imgMain = GestorRecursos.cargarImagen("Main.jpeg");
    private final BufferedImage imgOpciones = GestorRecursos.cargarImagen("Imgs/aaaaaa.jpg");
    private final BufferedImage imgLeaderboard = GestorRecursos.cargarImagen("LeaderBoard.jpeg");
    private final BufferedImage imgGameOver = GestorRecursos.cargarImagen("gameover.jpeg");
    private final BufferedImage imgInvMarco = GestorRecursos.cargarImagen("ui/Cuadro principal.png");
    private final BufferedImage imgInvSlot = GestorRecursos.cargarImagen("ui/UiCozyFree.png");
    private final BufferedImage[] iconosItems = new BufferedImage[]{
            GestorRecursos.cargarImagen("items/item10.png"),
            GestorRecursos.cargarImagen("items/item73.png"),
            GestorRecursos.cargarImagen("items/item147.png")
    };

    // Estado de escena
    private Escena escena = Escena.MENU_INICIO;
    private int indiceIntro = 0;
    private float fadeIntro = 0.0f;

    // Modelo OOP de uvm + entidades activas
    private Partida partidaModelo;
    private EntidadJugador jugador;
    private final List<EntidadEnemigo> enemigos = new ArrayList<>();
    private final List<EntidadObjetivo> objetivos = new ArrayList<>();
    private int siguienteIdEntidad = 1;

    private int puntajeActual = 0;
    private double timerSpawn = 4.0;
    private boolean inventarioAbierto = false;
    private String mensajeToast = "";
    private double timerToast = 0.0;

    // Game Over input
    private String nombreInput = "";
    private double timerCursor = 0.0;

    // Controles
    private boolean teclaArriba, teclaAbajo, teclaIzq, teclaDer;
    private int mouseX = -1, mouseY = -1;
    private boolean arrastrandoMusica = false;
    private boolean arrastrandoSfx = false;

    // Rectángulos en coordenadas virtuales 256x240 (idénticos a los de Godot)
    private final Rectangle btnMenuJugar = new Rectangle(92, 134, 72, 19);
    private final Rectangle btnMenuMarcadores = new Rectangle(92, 158, 72, 19);
    private final Rectangle btnMenuOpciones = new Rectangle(92, 182, 72, 19);
    private final Rectangle btnMenuSalir = new Rectangle(92, 206, 72, 19);

    private final Rectangle sliderMusicaRect = new Rectangle(58, 92, 140, 12);
    private final Rectangle sliderSfxRect = new Rectangle(58, 132, 140, 12);
    private final Rectangle btnOpcionesVolver = new Rectangle(78, 160, 100, 22);

    private final Rectangle btnIntroSaltar = new Rectangle(14, 204, 108, 24);
    private final Rectangle btnIntroSiguiente = new Rectangle(134, 204, 108, 24);

    private final Rectangle btnGameOverReintentar = new Rectangle(44, 182, 74, 24);
    private final Rectangle btnGameOverSalir = new Rectangle(138, 182, 73, 24);

    private final Rectangle btnLeaderboardReintentar = new Rectangle(44, 201, 74, 25);
    private final Rectangle btnLeaderboardSalir = new Rectangle(138, 201, 74, 25);

    private final Timer gameLoop;
    private long ultimoNanos;

    // Rectángulo de proyección en pantalla real (para mapear clics con exactitud)
    private int projX, projY, projW = ConfigJuego.BASE_WIDTH, projH = ConfigJuego.BASE_HEIGHT;

    public PantallaJuego(VentanaJuego ventana) {
        this.ventana = ventana;
        setPreferredSize(new Dimension(
                ConfigJuego.BASE_WIDTH * ConfigJuego.ESCALA_VENTANA_INICIAL,
                ConfigJuego.BASE_HEIGHT * ConfigJuego.ESCALA_VENTANA_INICIAL));
        setBackground(Color.BLACK);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);

        configurarEntradas();

        GestorAudio.get().reproducirMusica("menu");
        ultimoNanos = System.nanoTime();
        gameLoop = new Timer(16, this);
        gameLoop.start();
    }

    private void configurarEntradas() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_F11) {
                    ventana.alternarPantallaCompleta();
                    return;
                }

                if (escena == Escena.INTRO) {
                    if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE) {
                        avanzarIntro();
                    } else if (code == KeyEvent.VK_ESCAPE) {
                        iniciarNuevaPartida();
                    }
                    return;
                }

                if (escena == Escena.GAME_OVER) {
                    if (code == KeyEvent.VK_BACK_SPACE && !nombreInput.isEmpty()) {
                        nombreInput = nombreInput.substring(0, nombreInput.length() - 1);
                    } else if (code == KeyEvent.VK_ENTER) {
                        guardarPuntajeActual();
                        iniciarNuevaPartida();
                    } else {
                        char ch = e.getKeyChar();
                        if (Character.isLetterOrDigit(ch) && nombreInput.length() < 3) {
                            nombreInput += Character.toUpperCase(ch);
                        }
                    }
                    return;
                }

                if (escena == Escena.OPCIONES && code == KeyEvent.VK_ESCAPE) {
                    irAMenuInicio();
                    return;
                }

                if (escena == Escena.LEADERBOARD && code == KeyEvent.VK_ESCAPE) {
                    irAMenuInicio();
                    return;
                }

                if (escena == Escena.JUGANDO) {
                    if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) teclaArriba = true;
                    if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) teclaAbajo = true;
                    if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) teclaIzq = true;
                    if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) teclaDer = true;

                    if (code == KeyEvent.VK_I) {
                        inventarioAbierto = !inventarioAbierto;
                    } else if (code == KeyEvent.VK_G) {
                        guardarPartidaActual();
                    } else if (code == KeyEvent.VK_C) {
                        cargarPartidaGuardada();
                    } else if (code == KeyEvent.VK_ENTER) {
                        for (EntidadObjetivo obj : objetivos) {
                            obj.presionarEnter();
                        }
                    } else if (code == KeyEvent.VK_SPACE) {
                        for (EntidadObjetivo obj : objetivos) {
                            obj.presionarEspacio();
                        }
                    } else if (code == KeyEvent.VK_ESCAPE) {
                        irAMenuInicio();
                    }
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                int code = e.getKeyCode();
                if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) teclaArriba = false;
                if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) teclaAbajo = false;
                if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) teclaIzq = false;
                if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) teclaDer = false;
            }
        });

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                actualizarMouseVirtual(e.getX(), e.getY());
            }

            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                actualizarMouseVirtual(e.getX(), e.getY());
                if (e.getButton() != MouseEvent.BUTTON1) return;

                switch (escena) {
                    case MENU_INICIO -> manejarClicMenu();
                    case OPCIONES -> manejarClicOpciones();
                    case INTRO -> manejarClicIntro();
                    case GAME_OVER -> manejarClicGameOver();
                    case LEADERBOARD -> manejarClicLeaderboard();
                    default -> {}
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                actualizarMouseVirtual(e.getX(), e.getY());
                if (escena == Escena.OPCIONES) {
                    if (arrastrandoMusica) actualizarSliderMusica();
                    if (arrastrandoSfx) actualizarSliderSfx();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                arrastrandoMusica = false;
                arrastrandoSfx = false;
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    private void actualizarMouseVirtual(int sx, int sy) {
        if (projW <= 0 || projH <= 0) return;
        mouseX = (int) Math.floor(((sx - projX) / (double) projW) * ConfigJuego.BASE_WIDTH);
        mouseY = (int) Math.floor(((sy - projY) / (double) projH) * ConfigJuego.BASE_HEIGHT);
    }

    private void manejarClicMenu() {
        if (btnMenuJugar.contains(mouseX, mouseY)) {
            escena = Escena.INTRO;
            indiceIntro = 0;
            fadeIntro = 0.0f;
        } else if (btnMenuMarcadores.contains(mouseX, mouseY)) {
            irALeaderboard();
        } else if (btnMenuOpciones.contains(mouseX, mouseY)) {
            escena = Escena.OPCIONES;
        } else if (btnMenuSalir.contains(mouseX, mouseY)) {
            GestorAudio.get().cerrar();
            System.exit(0);
        }
    }

    private void manejarClicOpciones() {
        if (sliderMusicaRect.contains(mouseX, mouseY)) {
            arrastrandoMusica = true;
            actualizarSliderMusica();
        } else if (sliderSfxRect.contains(mouseX, mouseY)) {
            arrastrandoSfx = true;
            actualizarSliderSfx();
        } else if (btnOpcionesVolver.contains(mouseX, mouseY)) {
            irAMenuInicio();
        }
    }

    private void actualizarSliderMusica() {
        float val = (float) (mouseX - sliderMusicaRect.x) / sliderMusicaRect.width;
        GestorAudio.get().setSliderMusica(val);
    }

    private void actualizarSliderSfx() {
        float val = (float) (mouseX - sliderSfxRect.x) / sliderSfxRect.width;
        GestorAudio.get().setSliderSfx(val);
    }

    private void manejarClicIntro() {
        if (btnIntroSaltar.contains(mouseX, mouseY)) {
            iniciarNuevaPartida();
        } else if (btnIntroSiguiente.contains(mouseX, mouseY)) {
            avanzarIntro();
        } else {
            avanzarIntro();
        }
    }

    private void avanzarIntro() {
        indiceIntro++;
        if (indiceIntro >= LEYENDAS_INTRO.length) {
            iniciarNuevaPartida();
        } else {
            fadeIntro = 0.0f;
        }
    }

    private void manejarClicGameOver() {
        if (btnGameOverReintentar.contains(mouseX, mouseY)) {
            guardarPuntajeActual();
            iniciarNuevaPartida();
        } else if (btnGameOverSalir.contains(mouseX, mouseY)) {
            guardarPuntajeActual();
            irAMenuInicio();
        }
    }

    private void manejarClicLeaderboard() {
        if (btnLeaderboardReintentar.contains(mouseX, mouseY)) {
            iniciarNuevaPartida();
        } else if (btnLeaderboardSalir.contains(mouseX, mouseY)) {
            irAMenuInicio();
        }
    }

    private void irAMenuInicio() {
        GestorAudio.get().detenerTodosSfx();
        escena = Escena.MENU_INICIO;
        GestorAudio.get().reproducirMusica("menu");
    }

    private void irALeaderboard() {
        GestorAudio.get().detenerTodosSfx();
        gestorPuntajes.cargarPuntajes();
        escena = Escena.LEADERBOARD;
        GestorAudio.get().reproducirMusica("victoria");
    }

    private void irAGameOver() {
        GestorAudio.get().detenerTodosSfx();
        if (partidaModelo != null) {
            partidaModelo.setEstadoActual(Estado.FINALIZADA);
            partidaModelo.getJugador().setSalud(0);
            partidaModelo.getJugador().actualizarEstado();
        }
        nombreInput = "";
        escena = Escena.GAME_OVER;
        GestorAudio.get().reproducirMusica("derrota");
    }

    private void guardarPuntajeActual() {
        gestorPuntajes.guardarPuntaje(nombreInput, puntajeActual);
        puntajeActual = 0;
    }

    private void iniciarNuevaPartida() {
        GestorAudio.get().detenerTodosSfx();
        teclaArriba = teclaAbajo = teclaIzq = teclaDer = false;
        inventarioAbierto = false;
        puntajeActual = 0;
        siguienteIdEntidad = 1;
        timerSpawn = 4.0;
        mensajeToast = "";
        timerToast = 0.0;

        // Integración real con las clases OOP de package uvm
        EstadoJugadorActual estadoJugador = new EstadoJugadorActual("ACTIVO", 100, 50, 1, true);
        Localizacion ciudad = new Localizacion(1, "Ciudad Cibernética", Tipol.ZONA_RIESGO, 60, false);
        partidaModelo = new Partida(1, "Time To Ransom", estadoJugador, ciudad);
        partidaModelo.iniciarPartida();

        jugador = new EntidadJugador(
                ConfigJuego.JUGADOR_INICIO_X,
                ConfigJuego.JUGADOR_INICIO_Y,
                estadoJugador,
                partidaModelo.getRecursos()
        );

        enemigos.clear();
        objetivos.clear();

        EntidadEnemigo enemigoInicial = new EntidadEnemigo(siguienteIdEntidad++, ConfigJuego.ENEMIGO_INICIO_X, ConfigJuego.ENEMIGO_INICIO_Y);
        enemigos.add(enemigoInicial);
        partidaModelo.agregarPersonaje(enemigoInicial.getModelo());

        EntidadObjetivo objetivoInicial = new EntidadObjetivo(siguienteIdEntidad++, ConfigJuego.OBJETIVO_INICIO_X, ConfigJuego.OBJETIVO_INICIO_Y);
        objetivos.add(objetivoInicial);
        partidaModelo.agregarObjetivo(objetivoInicial.getModelo());

        escena = Escena.JUGANDO;
        GestorAudio.get().reproducirMusica("partida");
    }

    private void guardarPartidaActual() {
        if (jugador == null) return;
        GestorPuntajes.DatosGuardado d = new GestorPuntajes.DatosGuardado();
        d.jugadorX = jugador.x;
        d.jugadorY = jugador.y;
        d.puntaje = puntajeActual;
        d.dinero = (int) jugador.getInventario().consultar(Tipor.DINERO);
        d.cripto = (int) jugador.getInventario().consultar(Tipor.CRIPTO);
        if (gestorPuntajes.guardarPartida(d)) {
            mostrarToast("Partida guardada");
        }
    }

    private void cargarPartidaGuardada() {
        if (jugador == null) return;
        GestorPuntajes.DatosGuardado d = gestorPuntajes.cargarPartida();
        if (d == null) {
            mostrarToast("Sin partida guardada");
            return;
        }
        jugador.x = d.jugadorX;
        jugador.y = d.jugadorY;
        puntajeActual = d.puntaje;
        mostrarToast("Partida cargada");
    }

    private void mostrarToast(String texto) {
        mensajeToast = texto;
        timerToast = 2.0;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        long ahora = System.nanoTime();
        double dt = Math.min(0.05, (ahora - ultimoNanos) / 1_000_000_000.0);
        ultimoNanos = ahora;

        actualizar(dt);
        repaint();
    }

    private void actualizar(double dt) {
        if (escena == Escena.INTRO) {
            fadeIntro = Math.min(1.0f, fadeIntro + (float) (dt * 4.0));
            return;
        }
        if (escena == Escena.GAME_OVER) {
            timerCursor += dt;
            return;
        }
        if (escena != Escena.JUGANDO) {
            return;
        }

        if (timerToast > 0) {
            timerToast -= dt;
        }

        jugador.actualizar(dt, teclaArriba, teclaAbajo, teclaIzq, teclaDer, mapa);

        // Actualizar objetivos
        Iterator<EntidadObjetivo> itObj = objetivos.iterator();
        boolean algunoHackeando = false;
        while (itObj.hasNext()) {
            EntidadObjetivo obj = itObj.next();
            int ganados = obj.actualizar(dt, jugador);
            if (ganados > 0) {
                puntajeActual += ganados;
                jugador.getInventario().agregar(Tipor.CRIPTO, ganados / 10.0);
                mostrarToast("+" + ganados + " PTS!");
                itObj.remove();
            } else if (obj.estaHackeando()) {
                algunoHackeando = true;
            }
        }
        if (!algunoHackeando) {
            GestorAudio.get().setTecladoHackeo(false);
        }

        // Actualizar enemigos y calcular el más cercano moviéndose para SFX direccional
        double menorDistMov = Double.MAX_VALUE;
        EntidadEnemigo enemigoMasCercano = null;
        for (EntidadEnemigo en : enemigos) {
            en.actualizar(dt, jugador, mapa);
            if (en.tocaJugador(jugador)) {
                irAGameOver();
                return;
            }
            if (en.estaMoviendose()) {
                double d = en.distanciaA(jugador.x, jugador.y);
                if (d < menorDistMov) {
                    menorDistMov = d;
                    enemigoMasCercano = en;
                }
            }
        }

        if (enemigoMasCercano != null && menorDistMov < ConfigJuego.DIST_MAX_SONIDO_ENEMIGO) {
            double cercania = Math.max(0.0, Math.min(1.0, 1.0 - (menorDistMov / ConfigJuego.DIST_MAX_SONIDO_ENEMIGO)));
            float volDb = (float) (ConfigJuego.VOL_ENEMIGO_MIN + (ConfigJuego.VOL_ENEMIGO_MAX - ConfigJuego.VOL_ENEMIGO_MIN) * Math.sqrt(cercania));
            float pan = (float) Math.max(-1.0, Math.min(1.0, (enemigoMasCercano.x - jugador.x) / 140.0));
            GestorAudio.get().actualizarPasosEnemigo(true, volDb, pan);
        } else {
            GestorAudio.get().actualizarPasosEnemigo(false, ConfigJuego.VOL_ENEMIGO_MIN, 0.0f);
        }

        // Spawner dinámico (equivalente a spawner.gd)
        timerSpawn -= dt;
        if (timerSpawn <= 0.0) {
            double nivelDificultad = puntajeActual / 500.0;
            timerSpawn = Math.max(1.5, 4.0 - (nivelDificultad * 0.5));
            if (rng.nextDouble() > 0.5) {
                spawnearEnemigo();
            } else {
                spawnearObjetivo();
            }
        }
    }

    private void spawnearEnemigo() {
        if (enemigos.size() >= ConfigJuego.MAX_ENEMIGOS) return;
        double[] punto = null;
        for (int intento = 0; intento < 6; intento++) {
            double ang = rng.nextDouble() * Math.PI * 2.0;
            double tx = jugador.x + Math.cos(ang) * ConfigJuego.RADIO_SPAWN;
            double ty = jugador.y + Math.sin(ang) * ConfigJuego.RADIO_SPAWN;
            punto = mapa.obtenerPuntoCaminableCercano(tx, ty);
            boolean muyCerca = false;
            for (EntidadEnemigo otro : enemigos) {
                if (Math.hypot(otro.x - punto[0], otro.y - punto[1]) < 200.0) {
                    muyCerca = true;
                    break;
                }
            }
            if (!muyCerca) break;
        }
        if (punto != null) {
            EntidadEnemigo nuevo = new EntidadEnemigo(siguienteIdEntidad++, punto[0], punto[1]);
            enemigos.add(nuevo);
            partidaModelo.agregarPersonaje(nuevo.getModelo());
        }
    }

    private void spawnearObjetivo() {
        if (objetivos.size() >= 10) return;
        double ang = rng.nextDouble() * Math.PI * 2.0;
        double tx = jugador.x + Math.cos(ang) * ConfigJuego.RADIO_SPAWN;
        double ty = jugador.y + Math.sin(ang) * ConfigJuego.RADIO_SPAWN;
        double[] punto = mapa.obtenerPuntoCaminableCercano(tx, ty);
        EntidadObjetivo nuevo = new EntidadObjetivo(siguienteIdEntidad++, punto[0], punto[1]);
        objetivos.add(nuevo);
        partidaModelo.agregarObjetivo(nuevo.getModelo());
    }

    private void renderizarEscena(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, ConfigJuego.BASE_WIDTH, ConfigJuego.BASE_HEIGHT);

        switch (escena) {
            case MENU_INICIO -> dibujarMenuInicio(g);
            case OPCIONES -> dibujarOpciones(g);
            case INTRO -> dibujarIntro(g);
            case JUGANDO -> dibujarPartida(g);
            case GAME_OVER -> dibujarGameOver(g);
            case LEADERBOARD -> dibujarLeaderboard(g);
        }
    }

    private void dibujarMenuInicio(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (imgMain != null) {
            g.drawImage(imgMain, 0, 0, ConfigJuego.BASE_WIDTH, ConfigJuego.BASE_HEIGHT, null);
        }
        dibujarHoverBoton(g, btnMenuJugar, new Color(56, 242, 255, 55));
        dibujarHoverBoton(g, btnMenuMarcadores, new Color(56, 242, 255, 55));
        dibujarHoverBoton(g, btnMenuOpciones, new Color(255, 190, 70, 55));
        dibujarHoverBoton(g, btnMenuSalir, new Color(255, 95, 140, 55));
    }

    private void dibujarOpciones(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (imgOpciones != null) {
            g.drawImage(imgOpciones, 0, 0, ConfigJuego.BASE_WIDTH, ConfigJuego.BASE_HEIGHT, null);
        }
        // Panel centrado semitransparente
        g.setColor(new Color(8, 14, 24, 210));
        g.fillRoundRect(42, 54, 172, 140, 6, 6);
        g.setColor(new Color(56, 220, 245, 220));
        g.drawRoundRect(42, 54, 172, 140, 6, 6);

        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(Color.WHITE);
        dibujarTextoCentrado(g, "Volumen Musica", ConfigJuego.BASE_WIDTH / 2, 82);
        dibujarSlider(g, sliderMusicaRect, GestorAudio.get().getSliderMusica());

        dibujarTextoCentrado(g, "Volumen Efectos", ConfigJuego.BASE_WIDTH / 2, 122);
        dibujarSlider(g, sliderSfxRect, GestorAudio.get().getSliderSfx());

        boolean hoverVolver = btnOpcionesVolver.contains(mouseX, mouseY);
        g.setColor(hoverVolver ? new Color(40, 120, 150) : new Color(24, 52, 74));
        g.fillRoundRect(btnOpcionesVolver.x, btnOpcionesVolver.y, btnOpcionesVolver.width, btnOpcionesVolver.height, 4, 4);
        g.setColor(new Color(56, 220, 245));
        g.drawRoundRect(btnOpcionesVolver.x, btnOpcionesVolver.y, btnOpcionesVolver.width, btnOpcionesVolver.height, 4, 4);
        g.setColor(Color.WHITE);
        dibujarTextoCentrado(g, "Volver", btnOpcionesVolver.x + btnOpcionesVolver.width / 2, btnOpcionesVolver.y + 15);
    }

    private void dibujarSlider(Graphics2D g, Rectangle r, float valor) {
        g.setColor(new Color(30, 45, 65));
        g.fillRoundRect(r.x, r.y + 3, r.width, 6, 3, 3);
        int fillW = Math.round(r.width * valor);
        g.setColor(new Color(56, 235, 255));
        g.fillRoundRect(r.x, r.y + 3, fillW, 6, 3, 3);
        int knobX = r.x + fillW - 3;
        g.setColor(Color.WHITE);
        g.fillOval(knobX, r.y + 1, 8, 10);
    }

    private void dibujarIntro(Graphics2D g) {
        g.setColor(new Color(8, 14, 24));
        g.fillRect(0, 0, ConfigJuego.BASE_WIDTH, ConfigJuego.BASE_HEIGHT);

        g.setColor(new Color(13, 23, 36, 245));
        g.fillRoundRect(14, 18, 228, 176, 6, 6);
        g.setColor(new Color(46, 217, 242, 220));
        g.drawRoundRect(14, 18, 228, 176, 6, 6);

        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(new Color(64, 235, 255));
        dibujarTextoCentrado(g, "[ TERMINAL // " + (indiceIntro + 1) + " / " + LEYENDAS_INTRO.length + " ]", 128, 48);

        int alpha = Math.max(0, Math.min(255, Math.round(fadeIntro * 255)));
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(new Color(217, 255, 235, alpha));
        dibujarTextoMultilineaCentrado(g, LEYENDAS_INTRO[indiceIntro], 128, 86, 200, 14);

        boolean esUltima = indiceIntro == LEYENDAS_INTRO.length - 1;
        g.setFont(new Font("Monospaced", Font.PLAIN, 8));
        g.setColor(new Color(115, 184, 199, 220));
        dibujarTextoCentrado(g, esUltima ? "ESPACIO / ENTER / CLIC para iniciar" : "ESPACIO / ENTER / CLIC para continuar", 128, 178);

        dibujarBotonTerminal(g, btnIntroSaltar, "Saltar");
        dibujarBotonTerminal(g, btnIntroSiguiente, esUltima ? "Jugar" : "Siguiente >");
    }

    private void dibujarBotonTerminal(Graphics2D g, Rectangle r, String texto) {
        boolean hover = r.contains(mouseX, mouseY);
        g.setColor(hover ? new Color(36, 98, 122) : new Color(18, 36, 52));
        g.fillRoundRect(r.x, r.y, r.width, r.height, 4, 4);
        g.setColor(new Color(46, 217, 242));
        g.drawRoundRect(r.x, r.y, r.width, r.height, 4, 4);
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(Color.WHITE);
        dibujarTextoCentrado(g, texto, r.x + r.width / 2, r.y + 15);
    }

    private void dibujarPartida(Graphics2D g) {
        AffineTransform old = g.getTransform();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        // Cámara centrada en el jugador con zoom 4x y offset (0, -10) igual que Camera2D en Godot
        double camX = jugador.x;
        double camY = jugador.y - 9.0;
        g.translate(ConfigJuego.BASE_WIDTH / 2.0, ConfigJuego.BASE_HEIGHT / 2.0);
        g.scale(ConfigJuego.CAMARA_ZOOM, ConfigJuego.CAMARA_ZOOM);
        g.translate(-camX, -camY);

        mapa.dibujar(g);

        for (EntidadObjetivo obj : objetivos) {
            obj.dibujar(g);
        }
        jugador.dibujar(g);
        for (EntidadEnemigo en : enemigos) {
            en.dibujar(g);
        }

        g.setTransform(old);

        // HUD ligero encima del mundo (puntaje y controles)
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRoundRect(4, 4, 96, 16, 4, 4);
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(new Color(70, 255, 140));
        g.drawString("PTS: " + puntajeActual, 9, 15);

        g.setColor(new Color(0, 0, 0, 140));
        g.fillRoundRect(156, 4, 96, 16, 4, 4);
        g.setFont(new Font("Monospaced", Font.PLAIN, 7));
        g.setColor(new Color(180, 235, 255));
        g.drawString("I:Inv G:Save C:Load", 160, 14);

        // Cartel de hackeo del objetivo activo
        for (EntidadObjetivo obj : objetivos) {
            if (obj.isJugadorCerca() && !obj.getTextoInfo().isEmpty()) {
                dibujarCartelHackeo(g, obj);
                break;
            }
        }

        // Inventario visual (tecla I)
        if (inventarioAbierto) {
            dibujarInventarioOverlay(g);
        }

        // Notificación temporal (guardado / puntaje ganado)
        if (timerToast > 0 && !mensajeToast.isEmpty()) {
            g.setColor(new Color(0, 0, 0, 195));
            g.fillRoundRect(68, 26, 120, 16, 4, 4);
            g.setColor(new Color(56, 245, 160));
            g.setFont(new Font("Monospaced", Font.BOLD, 9));
            dibujarTextoCentrado(g, mensajeToast, 128, 37);
        }
    }

    private void dibujarCartelHackeo(Graphics2D g, EntidadObjetivo obj) {
        g.setColor(new Color(0, 0, 0, 220));
        g.fillRoundRect(18, 178, 220, 50, 5, 5);
        g.setColor(new Color(0, 255, 90));
        g.drawRoundRect(18, 178, 220, 50, 5, 5);

        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        String[] lineas = obj.getTextoInfo().split("\n");
        int y = 193;
        for (String l : lineas) {
            dibujarTextoCentrado(g, l, 128, y);
            y += 12;
        }

        if (obj.estaHackeando()) {
            int barW = 196;
            int fillW = (int) Math.round(barW * obj.getProgresoHackeo());
            g.setColor(new Color(20, 50, 30));
            g.fillRect(30, 218, barW, 5);
            g.setColor(new Color(0, 255, 100));
            g.fillRect(30, 218, fillW, 5);
        }
    }

    private void dibujarInventarioOverlay(Graphics2D g) {
        int panelW = 132;
        int panelH = 128;
        int px = (ConfigJuego.BASE_WIDTH - panelW) / 2;
        int py = (ConfigJuego.BASE_HEIGHT - panelH) / 2;
        if (imgInvMarco != null) {
            g.drawImage(imgInvMarco, px, py, panelW, panelH, null);
        } else {
            g.setColor(new Color(20, 30, 44, 230));
            g.fillRoundRect(px, py, panelW, panelH, 6, 6);
        }

        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        g.setColor(new Color(40, 25, 15));
        dibujarTextoCentrado(g, "INVENTARIO", px + panelW / 2, py + 17);

        int startX = px + 14;
        int startY = py + 26;
        int slotSize = 24;
        int gap = 3;
        int[] cantidades = {
                (int) jugador.getInventario().consultar(Tipor.DINERO),
                (int) jugador.getInventario().consultar(Tipor.CRIPTO),
                objetivos.size()
        };

        for (int i = 0; i < 12; i++) {
            int col = i % 4;
            int row = i / 4;
            int sx = startX + col * (slotSize + gap);
            int sy = startY + row * (slotSize + gap);
            if (imgInvSlot != null) {
                g.drawImage(imgInvSlot, sx, sy, sx + slotSize, sy + slotSize, 165, 100, 188, 124, null);
            } else {
                g.setColor(new Color(60, 50, 40));
                g.fillRect(sx, sy, slotSize, slotSize);
            }
            if (i < iconosItems.length && iconosItems[i] != null) {
                g.drawImage(iconosItems[i], sx + 4, sy + 4, 16, 16, null);
                g.setFont(new Font("Monospaced", Font.BOLD, 7));
                g.setColor(new Color(40, 140, 160));
                g.drawString(String.valueOf(cantidades[i]), sx + 3, sy + slotSize - 2);
            }
        }
    }

    private void dibujarGameOver(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (imgGameOver != null) {
            g.drawImage(imgGameOver, 0, 0, ConfigJuego.BASE_WIDTH, ConfigJuego.BASE_HEIGHT, null);
        }

        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        g.setColor(new Color(120, 255, 140));
        dibujarTextoCentrado(g, String.valueOf(puntajeActual), 128, 126);

        // Input de nombre (3 iniciales)
        String mostrar = nombreInput.isEmpty() ? "AAA" : nombreInput;
        g.setFont(new Font("Monospaced", Font.BOLD, 10));
        g.setColor(nombreInput.isEmpty() ? new Color(130, 160, 175) : Color.WHITE);
        String cursor = ((int) (timerCursor * 2.5) % 2 == 0) ? "_" : "";
        dibujarTextoCentrado(g, nombreInput.isEmpty() ? mostrar : (nombreInput + cursor), 128, 163);

        dibujarHoverBoton(g, btnGameOverReintentar, new Color(56, 242, 255, 55));
        dibujarHoverBoton(g, btnGameOverSalir, new Color(255, 130, 95, 55));
    }

    private void dibujarLeaderboard(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (imgLeaderboard != null) {
            g.drawImage(imgLeaderboard, 0, 0, ConfigJuego.BASE_WIDTH, ConfigJuego.BASE_HEIGHT, null);
        }

        List<GestorPuntajes.RegistroPuntaje> lista = gestorPuntajes.getListaPuntajes();
        g.setFont(new Font("Monospaced", Font.BOLD, 9));
        g.setColor(Color.GREEN);

        if (lista.isEmpty()) {
            dibujarTextoCentrado(g, "Aun no hay puntajes guardados.", 128, 125);
        } else {
            int y = 100;
            for (int i = 0; i < lista.size(); i++) {
                GestorPuntajes.RegistroPuntaje r = lista.get(i);
                dibujarTextoCentrado(g, String.valueOf(i + 1), 54, y);
                dibujarTextoCentrado(g, r.nombre, 102, y);
                dibujarTextoCentrado(g, String.valueOf(r.puntos), 192, y);
                y += 15;
            }
        }

        dibujarHoverBoton(g, btnLeaderboardReintentar, new Color(56, 242, 255, 55));
        dibujarHoverBoton(g, btnLeaderboardSalir, new Color(255, 130, 95, 55));
    }

    private void dibujarHoverBoton(Graphics2D g, Rectangle r, Color color) {
        if (r.contains(mouseX, mouseY)) {
            g.setColor(color);
            g.fillRoundRect(r.x, r.y, r.width, r.height, 3, 3);
        }
    }

    private void dibujarTextoCentrado(Graphics2D g, String texto, int cx, int y) {
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(texto);
        g.drawString(texto, cx - w / 2, y);
    }

    private void dibujarTextoMultilineaCentrado(Graphics2D g, String texto, int cx, int yInicio, int anchoMax, int interlineado) {
        FontMetrics fm = g.getFontMetrics();
        String[] palabras = texto.split(" ");
        List<String> lineas = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        for (String p : palabras) {
            String prueba = actual.isEmpty() ? p : actual + " " + p;
            if (fm.stringWidth(prueba) > anchoMax && !actual.isEmpty()) {
                lineas.add(actual.toString());
                actual = new StringBuilder(p);
            } else {
                actual = new StringBuilder(prueba);
            }
        }
        if (!actual.isEmpty()) lineas.add(actual.toString());

        int y = yInicio;
        for (String linea : lineas) {
            dibujarTextoCentrado(g, linea, cx, y);
            y += interlineado;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // Escalado exacto manteniendo siempre la relación de aspecto 256x240 centrada (como canvas_items + keep)
        double escala = Math.min(
                getWidth() / (double) ConfigJuego.BASE_WIDTH,
                getHeight() / (double) ConfigJuego.BASE_HEIGHT
        );
        projW = Math.max(1, (int) Math.round(ConfigJuego.BASE_WIDTH * escala));
        projH = Math.max(1, (int) Math.round(ConfigJuego.BASE_HEIGHT * escala));
        projX = (getWidth() - projW) / 2;
        projY = (getHeight() - projH) / 2;

        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, getWidth(), getHeight());

        Graphics2D escenaG = (Graphics2D) g2.create();
        escenaG.setClip(projX, projY, projW, projH);
        escenaG.translate(projX, projY);
        escenaG.scale(projW / (double) ConfigJuego.BASE_WIDTH, projH / (double) ConfigJuego.BASE_HEIGHT);
        escenaG.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        escenaG.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        renderizarEscena(escenaG);
        escenaG.dispose();
    }
}
