package uvm.juego;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class GestorAudio {
    private static final GestorAudio INSTANCIA = new GestorAudio();

    private final Map<String, String> rutasMusica = new HashMap<>();
    private final Map<String, Float> volumenesBaseMusica = new HashMap<>();

    private Clip clipMusica;
    private String musicaActual = "";

    private Clip clipPasosJugador;
    private Clip clipPasosEnemigo;
    private Clip clipTeclado;

    private float sliderMusica = 1.0f;
    private float sliderSfx = 1.0f;
    private float ultimoVolumenEnemigoDb = ConfigJuego.VOL_ENEMIGO_MIN;
    private float ultimoPanEnemigo = 0.0f;

    private GestorAudio() {
        rutasMusica.put("menu", "/assets/Audio/Music/MusMenu.wav");
        rutasMusica.put("partida", "/assets/Audio/Music/MusPartida.wav");
        rutasMusica.put("victoria", "/assets/Audio/Music/MusVictoria.wav");
        rutasMusica.put("derrota", "/assets/Audio/Music/MusDerrota.wav");

        volumenesBaseMusica.put("menu", ConfigJuego.VOL_MUSICA_MENU);
        volumenesBaseMusica.put("partida", ConfigJuego.VOL_MUSICA_PARTIDA);
        volumenesBaseMusica.put("victoria", ConfigJuego.VOL_MUSICA_VICTORIA);
        volumenesBaseMusica.put("derrota", ConfigJuego.VOL_MUSICA_DERROTA);

        clipPasosJugador = cargarClip("/assets/Audio/SFX/FootStepsPlayer.wav", 1.0f);
        // Pre-amplificación 2.0x (+6 dB) para superar el límite +6 dB de MASTER_GAIN en Windows sin distorsión
        clipPasosEnemigo = cargarClip("/assets/Audio/SFX/FootStepsEnemy.wav", 2.0f);
        clipTeclado = cargarClip("/assets/Audio/SFX/Teclado.wav", 1.0f);

        actualizarVolumenesSfx();
    }

    public static GestorAudio get() {
        return INSTANCIA;
    }

    private Clip cargarClip(String ruta, float preGainLinear) {
        try (InputStream raw = GestorAudio.class.getResourceAsStream(ruta)) {
            if (raw == null) {
                System.err.println("Audio no encontrado: " + ruta);
                return null;
            }
            try (AudioInputStream ais = AudioSystem.getAudioInputStream(new BufferedInputStream(raw))) {
                AudioFormat baseFormat = ais.getFormat();
                AudioFormat decodedFormat = new AudioFormat(
                        AudioFormat.Encoding.PCM_SIGNED,
                        baseFormat.getSampleRate(),
                        16,
                        baseFormat.getChannels(),
                        baseFormat.getChannels() * 2,
                        baseFormat.getSampleRate(),
                        false
                );
                try (AudioInputStream decoded = AudioSystem.getAudioInputStream(decodedFormat, ais)) {
                    byte[] pcm = decoded.readAllBytes();
                    if (Math.abs(preGainLinear - 1.0f) > 0.01f) {
                        aplicarGananciaPcm16(pcm, preGainLinear);
                    }
                    Clip clip = AudioSystem.getClip();
                    clip.open(decodedFormat, pcm, 0, pcm.length);
                    return clip;
                }
            }
        } catch (Exception e) {
            System.err.println("Error cargando audio " + ruta + ": " + e.getMessage());
            return null;
        }
    }

    private void aplicarGananciaPcm16(byte[] pcm, float gain) {
        for (int i = 0; i < pcm.length - 1; i += 2) {
            int low = pcm[i] & 0xFF;
            int high = pcm[i + 1];
            short sample = (short) ((high << 8) | low);
            int scaled = Math.round(sample * gain);
            if (scaled > 32767) scaled = 32767;
            else if (scaled < -32768) scaled = -32768;
            pcm[i] = (byte) (scaled & 0xFF);
            pcm[i + 1] = (byte) ((scaled >> 8) & 0xFF);
        }
    }

    public void reproducirMusica(String nombre) {
        if (!rutasMusica.containsKey(nombre)) return;
        if (nombre.equals(musicaActual) && clipMusica != null && clipMusica.isRunning()) {
            return;
        }
        detenerMusica();
        musicaActual = nombre;
        clipMusica = cargarClip(rutasMusica.get(nombre), 1.0f);
        if (clipMusica != null) {
            aplicarGanancia(clipMusica, volumenesBaseMusica.getOrDefault(nombre, -18.0f), sliderMusica);
            clipMusica.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public void detenerMusica() {
        if (clipMusica != null) {
            clipMusica.stop();
            clipMusica.close();
            clipMusica = null;
        }
        musicaActual = "";
    }

    public void setPasosJugador(boolean caminando) {
        if (clipPasosJugador == null) return;
        if (caminando && sliderSfx > 0.001f) {
            if (!clipPasosJugador.isRunning()) {
                aplicarGanancia(clipPasosJugador, ConfigJuego.VOL_PASOS_JUGADOR, sliderSfx);
                clipPasosJugador.setFramePosition(0);
                clipPasosJugador.loop(Clip.LOOP_CONTINUOUSLY);
            }
        } else {
            if (clipPasosJugador.isRunning()) {
                clipPasosJugador.stop();
            }
        }
    }

    public void actualizarPasosEnemigo(boolean activo, float volumenDb, float pan) {
        if (clipPasosEnemigo == null) return;
        ultimoVolumenEnemigoDb = volumenDb;
        ultimoPanEnemigo = pan;
        if (activo && sliderSfx > 0.001f) {
            // Restamos 6 dB porque el buffer ya está pre-amplificado +6 dB
            aplicarGanancia(clipPasosEnemigo, volumenDb - 6.0f, sliderSfx);
            aplicarPan(clipPasosEnemigo, pan);
            if (!clipPasosEnemigo.isRunning()) {
                clipPasosEnemigo.loop(Clip.LOOP_CONTINUOUSLY);
            }
        } else {
            if (clipPasosEnemigo.isRunning()) {
                clipPasosEnemigo.stop();
            }
        }
    }

    public void setTecladoHackeo(boolean hackeando) {
        if (clipTeclado == null) return;
        if (hackeando && sliderSfx > 0.001f) {
            if (!clipTeclado.isRunning()) {
                aplicarGanancia(clipTeclado, ConfigJuego.VOL_TECLADO, sliderSfx);
                clipTeclado.setFramePosition(0);
                clipTeclado.loop(Clip.LOOP_CONTINUOUSLY);
            }
        } else {
            if (clipTeclado.isRunning()) {
                clipTeclado.stop();
            }
        }
    }

    public void detenerTodosSfx() {
        setPasosJugador(false);
        actualizarPasosEnemigo(false, ConfigJuego.VOL_ENEMIGO_MIN, 0.0f);
        setTecladoHackeo(false);
    }

    public float getSliderMusica() {
        return sliderMusica;
    }

    public void setSliderMusica(float valor) {
        sliderMusica = Math.max(0.0f, Math.min(1.0f, valor));
        if (clipMusica != null) {
            float base = volumenesBaseMusica.getOrDefault(musicaActual, -18.0f);
            aplicarGanancia(clipMusica, base, sliderMusica);
        }
    }

    public float getSliderSfx() {
        return sliderSfx;
    }

    public void setSliderSfx(float valor) {
        sliderSfx = Math.max(0.0f, Math.min(1.0f, valor));
        actualizarVolumenesSfx();
    }

    private void actualizarVolumenesSfx() {
        if (clipPasosJugador != null) {
            aplicarGanancia(clipPasosJugador, ConfigJuego.VOL_PASOS_JUGADOR, sliderSfx);
        }
        if (clipPasosEnemigo != null) {
            aplicarGanancia(clipPasosEnemigo, ultimoVolumenEnemigoDb - 6.0f, sliderSfx);
            aplicarPan(clipPasosEnemigo, ultimoPanEnemigo);
        }
        if (clipTeclado != null) {
            aplicarGanancia(clipTeclado, ConfigJuego.VOL_TECLADO, sliderSfx);
        }
    }

    private void aplicarGanancia(Clip clip, float baseDb, float sliderLinear) {
        if (clip == null) return;
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float db;
            if (sliderLinear <= 0.001f) {
                db = gain.getMinimum();
            } else {
                float sliderDb = (float) (20.0 * Math.log10(sliderLinear));
                db = baseDb + sliderDb;
            }
            db = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db));
            gain.setValue(db);
        }
    }

    private void aplicarPan(Clip clip, float pan) {
        if (clip == null) return;
        if (clip.isControlSupported(FloatControl.Type.PAN)) {
            FloatControl panCtrl = (FloatControl) clip.getControl(FloatControl.Type.PAN);
            float clamped = Math.max(-1.0f, Math.min(1.0f, pan));
            panCtrl.setValue(clamped);
        }
    }

    public void cerrar() {
        detenerTodosSfx();
        detenerMusica();
        if (clipPasosJugador != null) clipPasosJugador.close();
        if (clipPasosEnemigo != null) clipPasosEnemigo.close();
        if (clipTeclado != null) clipTeclado.close();
    }
}
