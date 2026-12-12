package uvm.juego;

public final class ConfigJuego {
    public static final String TITULO = "TIME TO RANSOM - Xolopitle";
    public static final int BASE_WIDTH = 256;
    public static final int BASE_HEIGHT = 240;
    public static final int ESCALA_VENTANA_INICIAL = 1; // 256x240 exactos igual que en Godot (F11 para pantalla completa)

    public static final int TILE_SIZE = 16;
    public static final double CAMARA_ZOOM = 4.0;

    // Estadísticas equivalentes a Godot
    public static final double VELOCIDAD_JUGADOR = 90.0;
    public static final double VELOCIDAD_ENEMIGO = 100.0;
    public static final double RANGO_AGGRO_ENEMIGO = 200.0;
    public static final double RADIO_TERRITORIO_ENEMIGO = 240.0;

    // Audio calibrado en dB
    public static final float VOL_MUSICA_MENU = -18.0f;
    public static final float VOL_MUSICA_PARTIDA = -24.0f;
    public static final float VOL_MUSICA_VICTORIA = -17.0f;
    public static final float VOL_MUSICA_DERROTA = -19.5f;

    public static final float VOL_PASOS_JUGADOR = -12.0f;
    public static final double DIST_MAX_SONIDO_ENEMIGO = 320.0;
    public static final float VOL_ENEMIGO_MIN = -6.0f;
    public static final float VOL_ENEMIGO_MAX = 12.0f;
    public static final float VOL_TECLADO = -11.0f;

    // Spawner
    public static final double RADIO_SPAWN = 400.0;
    public static final int MAX_ENEMIGOS = 5;

    // Posiciones iniciales exactas de test.tscn
    public static final double JUGADOR_INICIO_X = 331.0;
    public static final double JUGADOR_INICIO_Y = -56.0;
    public static final double ENEMIGO_INICIO_X = 326.0;
    public static final double ENEMIGO_INICIO_Y = -705.0;
    public static final double OBJETIVO_INICIO_X = 383.0;
    public static final double OBJETIVO_INICIO_Y = -56.0;

    private ConfigJuego() {}
}
